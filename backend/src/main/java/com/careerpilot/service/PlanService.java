package com.careerpilot.service;

import com.careerpilot.ai.CareerModelClient;
import com.careerpilot.common.ApiException;
import com.careerpilot.common.Texts;
import com.careerpilot.domain.Rules;
import com.careerpilot.domain.Rules.Recommendation;
import com.careerpilot.persistence.AssessmentResult;
import com.careerpilot.persistence.AssessmentResultRepository;
import com.careerpilot.persistence.CareerPlan;
import com.careerpilot.persistence.CareerPlanRepository;
import com.careerpilot.persistence.ChatSessionRepository;
import com.careerpilot.persistence.DirectionItemRepository;
import com.careerpilot.persistence.PlanComment;
import com.careerpilot.persistence.PlanCommentRepository;
import com.careerpilot.persistence.StudentProfile;
import com.careerpilot.persistence.SysConfig;
import com.careerpilot.persistence.SysConfigRepository;
import com.careerpilot.persistence.SysUser;
import com.careerpilot.persistence.SysUserRepository;
import com.careerpilot.security.UserPrincipal;
import com.careerpilot.common.Times;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionTemplate;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

@Service
public class PlanService {

    private final CareerPlanRepository plans;
    private final PlanCommentRepository comments;
    private final SysUserRepository users;
    private final com.careerpilot.persistence.StudentProfileRepository profileRepository;
    private final AssessmentResultRepository results;
    private final DirectionItemRepository directions;
    private final ChatSessionRepository sessions;
    private final SysConfigRepository configs;
    private final RecommendService recommendService;
    private final CareerModelClient modelClient;
    private final AuditService auditService;
    private final TransactionTemplate transactions;

    public PlanService(CareerPlanRepository plans, PlanCommentRepository comments, SysUserRepository users,
                       com.careerpilot.persistence.StudentProfileRepository profileRepository,
                       AssessmentResultRepository results, DirectionItemRepository directions,
                       ChatSessionRepository sessions, SysConfigRepository configs, RecommendService recommendService,
                       CareerModelClient modelClient, AuditService auditService, TransactionTemplate transactions) {
        this.plans = plans;
        this.comments = comments;
        this.users = users;
        this.profileRepository = profileRepository;
        this.results = results;
        this.directions = directions;
        this.sessions = sessions;
        this.configs = configs;
        this.recommendService = recommendService;
        this.modelClient = modelClient;
        this.auditService = auditService;
        this.transactions = transactions;
    }

    @Transactional(readOnly = true)
    public Map<String, Object> readiness(Long userId) {
        List<String> missing = missing(userId);
        Map<String, Object> data = new LinkedHashMap<>();
        data.put("missing", missing);
        data.put("ready", missing.isEmpty());
        data.put("count", plans.countByUserId(userId));
        data.put("limit", 5);
        return data;
    }

    public Map<String, Object> generate(Long userId, Long sessionId) {
        PreparedPlan prepared = transactions.execute(status -> preparePlan(userId, sessionId));
        String content = prepared.content();
        if (prepared.prompt() != null) {
            SysConfig config = prepared.config();
            // Keep the SQLite connection free while the upstream service responds.
            content = modelClient.complete(config.apiUrl, config.modelName, config.timeoutSeconds, prepared.prompt());
        }
        String generatedContent = content;
        return transactions.execute(status -> {
            generationConfig(userId, sessionId);
            return savePlan(userId, sessionId, generatedContent, prepared.mock());
        });
    }

    private record PreparedPlan(String content, boolean mock, SysConfig config, String prompt) {
    }

    private PreparedPlan preparePlan(Long userId, Long sessionId) {
        SysConfig config = generationConfig(userId, sessionId);
        if (Integer.valueOf(1).equals(config.mockOn)) {
            return new PreparedPlan(buildMockPlan(userId), true, config, null);
        }
        return new PreparedPlan(null, false, config, planPrompt(userId));
    }

    private SysConfig generationConfig(Long userId, Long sessionId) {
        SysConfig config = configs.findById(1L).orElseThrow(() -> new ApiException("系统参数不存在。"));
        if (config.assistantOn == null || config.assistantOn != 1) {
            throw new ApiException(Texts.T08 + "，暂时不能生成方案。");
        }
        List<String> missing = missing(userId);
        if (!missing.isEmpty()) {
            throw new ApiException(readinessMessage(missing));
        }
        if (sessionId != null) {
            sessions.findByIdAndUserIdAndDeletedFlag(sessionId, userId, 0)
                    .orElseThrow(() -> new ApiException("会话不存在或已删除。"));
        }
        return config;
    }

    private Map<String, Object> savePlan(Long userId, Long sessionId, String content, boolean mock) {
        if (content != null && content.length() > 5000) {
            throw new ApiException("方案正文过长，没有保存。");
        }
        String contentError = Rules.planContentError(content);
        if (contentError != null) {
            throw new ApiException(contentError);
        }
        String directionError = Rules.planDirectionError(content, libraryNames());
        if (directionError != null) {
            throw new ApiException(directionError);
        }
        CareerPlan plan = new CareerPlan();
        plan.userId = userId;
        plan.sessionId = sessionId;
        plan.content = content;
        plan.source = mock ? "mock" : "model";
        plans.save(plan);
        auditService.write(userId, "生成方案", "career_plan", String.valueOf(plan.id));
        Map<String, Object> data = new LinkedHashMap<>();
        data.put("id", plan.id);
        data.put("source", plan.source);
        return data;
    }

    @Transactional(readOnly = true)
    public Map<String, Object> list(Long userId) {
        Map<String, Object> data = new LinkedHashMap<>();
        data.put("plans", plans.findByUserIdOrderByIdDesc(userId).stream().map(plan -> row(plan, false)).toList());
        data.put("limit", 5);
        data.put("count", plans.countByUserId(userId));
        return data;
    }

    @Transactional(readOnly = true)
    public Map<String, Object> detail(UserPrincipal actor, Long planId) {
        CareerPlan plan = plans.findById(planId).orElseThrow(() -> new ApiException("方案不存在。"));
        if ("student".equals(actor.role()) && !plan.userId.equals(actor.id())) {
            throw ApiException.forbidden("没有权限查看别人的方案。");
        }
        if (!"student".equals(actor.role()) && !"teacher".equals(actor.role())) {
            throw ApiException.forbidden("没有权限查看方案。");
        }
        Map<String, Object> detail = row(plan, true);
        users.findById(plan.userId).ifPresent(owner -> detail.put("ownerName", owner.realName));
        return detail;
    }

    @Transactional
    public void delete(Long userId, Long planId) {
        CareerPlan plan = plans.findById(planId).orElseThrow(() -> new ApiException("方案不存在。"));
        if (!plan.userId.equals(userId)) {
            throw ApiException.forbidden("没有权限删除别人的方案。");
        }
        comments.findByPlanId(planId).ifPresent(comments::delete);
        plans.delete(plan);
        auditService.write(userId, "删除方案", "career_plan", String.valueOf(planId));
    }

    @Transactional
    public Map<String, Object> comment(Long teacherId, Long planId, String content, boolean confirm) {
        plans.findById(planId).orElseThrow(() -> new ApiException("方案不存在。"));
        String text = content == null ? "" : content.trim();
        if (text.isEmpty() || text.length() > 200) {
            throw new ApiException("评语需要 1～200 字。");
        }
        PlanComment existing = comments.findByPlanId(planId).orElse(null);
        if (existing != null && !confirm) {
            throw new ApiException("已有评语，覆盖前需要确认。");
        }
        PlanComment comment = existing == null ? new PlanComment() : existing;
        comment.planId = planId;
        comment.teacherId = teacherId;
        comment.content = text;
        if (existing != null) {
            comment.createdAt = Times.now();
        }
        comments.save(comment);
        return commentView(comment);
    }

    @Transactional(readOnly = true)
    public List<Map<String, Object>> plansOf(Long studentId) {
        return plans.findByUserIdOrderByIdDesc(studentId).stream().map(plan -> row(plan, false)).toList();
    }

    private List<String> missing(Long userId) {
        List<String> missing = new ArrayList<>();
        StudentProfile profile = profileRepository.findByUserId(userId).orElse(null);
        if (profile == null || profile.completeFlag == null || profile.completeFlag != 1) {
            missing.add("档案");
        }
        AssessmentResult latest = results.findFirstByUserIdOrderByCreatedAtDescIdDesc(userId).orElse(null);
        if (latest == null) {
            missing.add("测评");
        }
        boolean hasRecommend = false;
        if (latest != null) {
            hasRecommend = !recommendService.score(latest, profile == null ? null : profile.preference).isEmpty();
        }
        if (!hasRecommend) {
            missing.add("推荐");
        }
        if (plans.countByUserId(userId) >= 5) {
            missing.add("份数");
        }
        return missing;
    }

    private String readinessMessage(List<String> missing) {
        if (missing.size() == 1 && "份数".equals(missing.get(0))) {
            return "已有 5 份方案，请先删除后再生成。";
        }
        return "还不能生成方案，缺：" + String.join("、", missing) + "。";
    }

    private String buildMockPlan(Long userId) {
        SysUser user = users.findById(userId).orElseThrow();
        StudentProfile profile = profileRepository.findByUserId(userId).orElseThrow();
        AssessmentResult latest = results.findFirstByUserIdOrderByCreatedAtDescIdDesc(userId).orElseThrow();
        List<Recommendation> list = recommendService.score(latest, profile.preference);
        StringBuilder books = new StringBuilder();
        StringBuilder actions = new StringBuilder();
        int index = 1;
        for (Recommendation item : list) {
            if (index > 2) {
                break;
            }
            books.append("《").append(item.name()).append("》");
            if (!item.actions().isEmpty()) {
                actions.append(index).append(". ").append(item.actions().get(0)).append("\n");
            }
            index++;
        }
        if (books.isEmpty()) {
            books.append("《先补基础》");
        }
        if (actions.isEmpty()) {
            actions.append("1. 先把基础补齐，再确定方向。\n");
        }
        String name = ProfileService.displayName(user);
        if (name.isBlank()) {
            name = "同学";
        }
        return "【当前情况】\n" + name + "，" + profile.grade + "，" + profile.major
                + "专业，成绩档位为" + profile.rankBand + "；最近一次测评的前两型是"
                + Texts.typeName(latest.top1) + "、" + Texts.typeName(latest.top2)
                + "；档案里的去向偏好是" + profile.preference + "。\n\n"
                + "【可选方向】\n" + books + "\n\n"
                + "【在校安排】\n" + actions + "\n"
                + "【待确认问题】\n1. 目标是否已经确定？\n2. 每周能稳定投入多少小时？\n";
    }

    private String planPrompt(Long userId) {
        StringBuilder prompt = new StringBuilder();
        prompt.append("请写一份职业生涯规划方案，必须原样包含这四个标题：【当前情况】【可选方向】【在校安排】【待确认问题】。");
        prompt.append("请输出纯文本，四个标题分别单独一行，不添加 Markdown 标记。");
        prompt.append("【可选方向】只列出至少一个给出的推荐方向，每行一个，统一写成《方向名》。");
        prompt.append("【在校安排】将计划写成按时间先后排列的 3 至 4 行，每行严格使用“阶段｜重点任务｜阶段成果”格式。");
        prompt.append("阶段结合学生年级和去向，任务写具体行动，成果写便于检查的交付物或里程碑。");
        prompt.append("不要输出表头、编号或额外段落，行内只用两个全角竖线分隔字段。");
        prompt.append("请把方向说明放在其他小节。不要写薪资，不要承诺录取。\n");
        SysUser user = users.findById(userId).orElseThrow();
        StudentProfile profile = profileRepository.findByUserId(userId).orElse(null);
        AssessmentResult latest = results.findFirstByUserIdOrderByCreatedAtDescIdDesc(userId).orElse(null);
        if (profile != null) {
            prompt.append("档案：").append(user.realName).append("，").append(profile.grade).append("，")
                    .append(profile.major).append("，去向").append(profile.preference).append("。\n");
        }
        if (latest != null) {
            prompt.append("测评前两型：").append(Texts.typeName(latest.top1)).append("、")
                    .append(Texts.typeName(latest.top2)).append("。\n");
            for (Recommendation item : recommendService.score(latest, profile == null ? null : profile.preference)) {
                prompt.append("推荐《").append(item.name()).append("》\n");
            }
        }
        return prompt.toString();
    }

    private Set<String> libraryNames() {
        Set<String> names = new LinkedHashSet<>();
        directions.findAll().forEach(item -> names.add(item.name));
        return names;
    }

    private Map<String, Object> row(CareerPlan plan, boolean withContent) {
        PlanComment comment = comments.findByPlanId(plan.id).orElse(null);
        Map<String, Object> row = new LinkedHashMap<>();
        row.put("id", plan.id);
        row.put("userId", plan.userId);
        row.put("sessionId", plan.sessionId);
        row.put("source", plan.source);
        row.put("createdAt", plan.createdAt);
        row.put("hasComment", comment != null);
        row.put("editable", false);
        row.put("demo", Texts.T02);
        row.put("disclaimer", Texts.T01);
        if (withContent) {
            row.put("content", plan.content);
            row.put("comment", comment == null ? null : commentView(comment));
        }
        return row;
    }

    private Map<String, Object> commentView(PlanComment comment) {
        Map<String, Object> row = new LinkedHashMap<>();
        row.put("content", comment.content);
        row.put("createdAt", comment.createdAt);
        row.put("teacherId", comment.teacherId);
        users.findById(comment.teacherId).ifPresent(teacher -> row.put("teacherName", teacher.realName));
        return row;
    }
}
