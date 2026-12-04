package com.careerpilot.service;

import com.careerpilot.ai.CareerModelClient;
import com.careerpilot.common.ApiException;
import com.careerpilot.common.Texts;
import com.careerpilot.domain.Rules;
import com.careerpilot.domain.Rules.Recommendation;
import com.careerpilot.persistence.AssessmentResult;
import com.careerpilot.persistence.AssessmentResultRepository;
import com.careerpilot.persistence.ChatMessage;
import com.careerpilot.persistence.ChatMessageRepository;
import com.careerpilot.persistence.ChatSession;
import com.careerpilot.persistence.ChatSessionRepository;
import com.careerpilot.persistence.StudentProfile;
import com.careerpilot.persistence.SysConfig;
import com.careerpilot.persistence.SysConfigRepository;
import com.careerpilot.persistence.SysUser;
import com.careerpilot.persistence.SysUserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionTemplate;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
public class ChatService {

    private final ChatSessionRepository sessions;
    private final ChatMessageRepository messages;
    private final SysUserRepository users;
    private final SysConfigRepository configs;
    private final AssessmentResultRepository results;
    private final RecommendService recommendService;
    private final CareerModelClient modelClient;
    private final TransactionTemplate transactions;

    public ChatService(ChatSessionRepository sessions, ChatMessageRepository messages, SysUserRepository users,
                       SysConfigRepository configs, AssessmentResultRepository results,
                       RecommendService recommendService, CareerModelClient modelClient, TransactionTemplate transactions) {
        this.sessions = sessions;
        this.messages = messages;
        this.users = users;
        this.configs = configs;
        this.results = results;
        this.recommendService = recommendService;
        this.modelClient = modelClient;
        this.transactions = transactions;
    }

    @Transactional(readOnly = true)
    public Map<String, Object> page(Long userId) {
        SysConfig config = config();
        boolean assessed = results.findFirstByUserIdOrderByCreatedAtDescIdDesc(userId).isPresent();
        Map<String, Object> data = new LinkedHashMap<>();
        data.put("sessions", sessions.findByUserIdAndDeletedFlagOrderByIdDesc(userId, 0).stream().map(this::sessionView).toList());
        data.put("needAssessment", !assessed);
        data.put("assistantOn", config.assistantOn != null && config.assistantOn == 1);
        data.put("mockOn", config.mockOn != null && config.mockOn == 1);
        data.put("disclaimer", Texts.T01);
        data.put("notAssessedText", assessed ? null : Texts.T04);
        data.put("mockBanner", config.mockOn != null && config.mockOn == 1 ? Texts.T05 : null);
        data.put("maintenanceText", config.assistantOn != null && config.assistantOn == 1 ? null : Texts.T08);
        return data;
    }

    @Transactional
    public Map<String, Object> create(Long userId, String title) {
        String stored = normalizeTitle(title);
        ChatSession session = new ChatSession();
        session.userId = userId;
        session.title = stored;
        session.deletedFlag = 0;
        sessions.save(session);
        return sessionView(session);
    }

    @Transactional
    public Map<String, Object> rename(Long userId, Long sessionId, String title) {
        ChatSession session = own(userId, sessionId);
        session.title = normalizeTitle(title);
        sessions.save(session);
        return sessionView(session);
    }

    @Transactional
    public void delete(Long userId, Long sessionId) {
        ChatSession session = own(userId, sessionId);
        session.deletedFlag = 1;
        sessions.save(session);
    }

    @Transactional(readOnly = true)
    public List<Map<String, Object>> history(Long userId, Long sessionId) {
        own(userId, sessionId);
        return messages.findBySessionIdOrderByIdAsc(sessionId).stream().map(this::messageView).toList();
    }

    public Map<String, Object> send(Long userId, Long sessionId, String content) {
        PreparedReply prepared = transactions.execute(status -> prepareReply(userId, sessionId, content));
        String reply = prepared.reply();
        if (prepared.prompt() != null) {
            SysConfig config = prepared.config();
            // Release the SQLite connection before waiting for the model.
            reply = modelClient.complete(config.apiUrl, config.modelName, config.timeoutSeconds, prepared.prompt());
        }
        String storedReply = reply.length() > 500 ? reply.substring(0, 500) : reply;
        return transactions.execute(status -> {
            own(userId, sessionId);
            activeConfig();
            if (prepared.prompt() != null && messages.countBySessionId(sessionId) != prepared.historySize()) {
                throw new ApiException("会话已有新消息，请确认后重新发送。");
            }
            saveMessage(sessionId, "user", prepared.text(), false);
            saveMessage(sessionId, "assistant", storedReply, prepared.mock());
            Map<String, Object> data = new LinkedHashMap<>();
            data.put("reply", storedReply);
            data.put("mock", prepared.mock());
            data.put("mockBanner", prepared.mock() ? Texts.T05 : null);
            return data;
        });
    }

    private record PreparedReply(String text, String reply, boolean mock, SysConfig config, String prompt,
                                 int historySize) {
    }

    private PreparedReply prepareReply(Long userId, Long sessionId, String content) {
        own(userId, sessionId);
        SysConfig config = activeConfig();
        String text = content == null ? "" : content.trim();
        if (text.isEmpty()) {
            throw new ApiException("请输入内容再发送。");
        }
        if (text.length() > 500) {
            throw new ApiException("每条消息最多 500 字，请删减后再发送。");
        }
        if (Rules.asksForResumeOrScore(text)) {
            return new PreparedReply(text, Texts.REFUSAL, false, config, null, 0);
        }
        if (config.mockOn != null && config.mockOn == 1) {
            return new PreparedReply(text, mockReply(userId, text), true, config, null, 0);
        }
        List<ChatMessage> history = messages.findBySessionIdOrderByIdAsc(sessionId);
        String prompt = chatPrompt(userId, Rules.last(history, 20), text);
        return new PreparedReply(text, null, false, config, prompt, history.size());
    }

    private String chatPrompt(Long userId, List<ChatMessage> history, String text) {
        StringBuilder prompt = new StringBuilder();
        prompt.append("你是大学生职业生涯规划助手。请用简体中文回答。只依据下面给出的材料，不确定就说不确定。");
        prompt.append("不要承诺录取、考上或薪资。不要写简历，不要打分，不要做心理诊断。回答不超过 400 字。\n");
        appendContext(prompt, userId);
        prompt.append("【最近对话】\n");
        for (ChatMessage message : history) {
            prompt.append("user".equals(message.sender) ? "学生：" : "助手：").append(message.content).append('\n');
        }
        prompt.append("【学生本轮】\n").append(text);
        return prompt.toString();
    }

    public void appendContext(StringBuilder prompt, Long userId) {
        SysUser user = users.findById(userId).orElse(null);
        StudentProfile profile = recommendService.profile(userId);
        AssessmentResult latest = results.findFirstByUserIdOrderByCreatedAtDescIdDesc(userId).orElse(null);
        prompt.append("【档案】\n");
        if (user != null && profile != null && profile.completeFlag != null && profile.completeFlag == 1) {
            prompt.append("姓名").append(user.realName).append("，年级").append(profile.grade)
                    .append("，专业").append(profile.major).append("，去向偏好").append(profile.preference).append("。\n");
        } else {
            prompt.append("档案未完成。\n");
        }
        prompt.append("【最近测评】\n");
        if (latest == null) {
            prompt.append("尚未测评。\n");
        } else {
            prompt.append("前两型是").append(Texts.typeName(latest.top1)).append("、")
                    .append(Texts.typeName(latest.top2)).append("。\n");
        }
        prompt.append("【推荐方向】\n");
        if (latest == null) {
            prompt.append("无。\n");
            return;
        }
        List<Recommendation> list = recommendService.score(latest, profile == null ? null : profile.preference);
        if (list.isEmpty()) {
            prompt.append("无。\n");
            return;
        }
        for (Recommendation item : list) {
            prompt.append("《").append(item.name()).append("》类别").append(item.category()).append("。\n");
        }
    }

    private String mockReply(Long userId, String text) {
        StringBuilder reply = new StringBuilder();
        SysUser user = users.findById(userId).orElseThrow();
        StudentProfile profile = recommendService.profile(userId);
        AssessmentResult latest = results.findFirstByUserIdOrderByCreatedAtDescIdDesc(userId).orElse(null);
        if (profile != null && profile.completeFlag != null && profile.completeFlag == 1) {
            reply.append("档案已完成：").append(profile.major).append("专业，去向偏好是").append(profile.preference).append("。");
        } else {
            reply.append("档案还没填完，请先补齐姓名、年级、专业和去向偏好。");
        }
        if (latest == null) {
            reply.append("你还没有完成测评。");
        } else {
            reply.append("最近一次测评前两型是").append(Texts.typeName(latest.top1)).append("、")
                    .append(Texts.typeName(latest.top2)).append("。");
            List<Recommendation> list = recommendService.score(latest, profile == null ? null : profile.preference);
            if (!list.isEmpty()) {
                reply.append("当前参考方向：");
                for (Recommendation item : list) {
                    reply.append("《").append(item.name()).append("》");
                }
                reply.append("。");
            }
        }
        reply.append("这些只供规划参考，不能保证录取、考上或薪资。");
        if (text.length() > 0) {
            reply.append("你刚才说的情况我记下了。");
        }
        String value = reply.toString();
        return value.length() > 500 ? value.substring(0, 500) : value;
    }

    private void saveMessage(Long sessionId, String sender, String content, boolean mock) {
        ChatMessage message = new ChatMessage();
        message.sessionId = sessionId;
        message.sender = sender;
        message.content = content;
        message.mockFlag = mock ? 1 : 0;
        messages.save(message);
    }

    private ChatSession own(Long userId, Long sessionId) {
        return sessions.findByIdAndUserIdAndDeletedFlag(sessionId, userId, 0)
                .orElseThrow(() -> ApiException.forbidden("没有权限访问此会话，或会话已删除。"));
    }

    private SysConfig config() {
        return configs.findById(1L).orElseThrow(() -> new ApiException("系统参数不存在。"));
    }

    private SysConfig activeConfig() {
        SysConfig config = config();
        if (config.assistantOn == null || config.assistantOn != 1) {
            throw new ApiException(Texts.T08 + "，暂时不能发送消息。");
        }
        return config;
    }

    private Map<String, Object> sessionView(ChatSession session) {
        Map<String, Object> row = new LinkedHashMap<>();
        row.put("id", session.id);
        row.put("title", session.title);
        row.put("createdAt", session.createdAt);
        return row;
    }

    private Map<String, Object> messageView(ChatMessage message) {
        Map<String, Object> row = new LinkedHashMap<>();
        row.put("id", message.id);
        row.put("sender", message.sender);
        row.put("content", message.content);
        row.put("mock", message.mockFlag != null && message.mockFlag == 1);
        row.put("createdAt", message.createdAt);
        return row;
    }

    private String normalizeTitle(String title) {
        String value = title == null ? "" : title.trim();
        if (value.length() > 20) {
            throw new ApiException("会话标题最多 20 个字。");
        }
        return value.isEmpty() ? Texts.T06 : value;
    }

    @Transactional(readOnly = true)
    public long messageCount(Long sessionId) {
        return messages.countBySessionId(sessionId);
    }
}
