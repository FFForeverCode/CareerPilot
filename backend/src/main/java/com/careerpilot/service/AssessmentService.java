package com.careerpilot.service;

import com.careerpilot.common.ApiException;
import com.careerpilot.common.Texts;
import com.careerpilot.domain.Rules;
import com.careerpilot.domain.Rules.Score;
import com.careerpilot.persistence.AssessmentAnswer;
import com.careerpilot.persistence.AssessmentAnswerRepository;
import com.careerpilot.persistence.AssessmentQuestion;
import com.careerpilot.persistence.AssessmentQuestionRepository;
import com.careerpilot.persistence.AssessmentResult;
import com.careerpilot.persistence.AssessmentResultRepository;
import com.careerpilot.persistence.SysUser;
import com.careerpilot.persistence.SysUserRepository;
import com.careerpilot.web.Payloads.QuestionBody;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
public class AssessmentService {

    private final AssessmentQuestionRepository questions;
    private final AssessmentResultRepository results;
    private final AssessmentAnswerRepository answers;
    private final SysUserRepository users;
    private final AuditService auditService;

    public AssessmentService(AssessmentQuestionRepository questions, AssessmentResultRepository results,
                             AssessmentAnswerRepository answers, SysUserRepository users, AuditService auditService) {
        this.questions = questions;
        this.results = results;
        this.answers = answers;
        this.users = users;
        this.auditService = auditService;
    }

    @Transactional(readOnly = true)
    public Map<String, Object> studentQuestions() {
        long enabled = questions.countByEnabled(1);
        Map<String, Object> data = new LinkedHashMap<>();
        if (enabled < 18) {
            data.put("available", false);
            data.put("text", Texts.T07);
            data.put("questions", List.of());
            data.put("enabledCount", enabled);
            return data;
        }
        data.put("available", true);
        data.put("text", null);
        data.put("enabledCount", enabled);
        data.put("questions", questions.findByEnabledOrderBySortNoAscIdAsc(1).stream().map(this::studentQuestion).toList());
        return data;
    }

    @Transactional
    public Map<String, Object> submit(Long userId, Map<String, String> rawAnswers) {
        List<AssessmentQuestion> enabled = questions.findByEnabledOrderBySortNoAscIdAsc(1);
        if (enabled.size() < 18) {
            throw new ApiException(Texts.T07 + "，暂时不能作答。");
        }
        Map<String, String> picks = rawAnswers == null ? Map.of() : rawAnswers;
        int missing = 0;
        for (AssessmentQuestion question : enabled) {
            String pick = picks.get(String.valueOf(question.id));
            if (!"A".equals(pick) && !"B".equals(pick)) {
                missing++;
            }
        }
        if (missing > 0) {
            throw new ApiException("还有 " + missing + " 道题没有选择，全部答完才能提交。");
        }
        int r = 0, i = 0, a = 0, s = 0, e = 0, c = 0;
        List<AssessmentAnswer> rows = new ArrayList<>();
        for (AssessmentQuestion question : enabled) {
            String pick = picks.get(String.valueOf(question.id));
            String type = "A".equals(pick) ? question.typeA : question.typeB;
            switch (type) {
                case "R" -> r++;
                case "I" -> i++;
                case "A" -> a++;
                case "S" -> s++;
                case "E" -> e++;
                case "C" -> c++;
                default -> throw new ApiException("题目类型不正确，暂时不能计分。");
            }
            AssessmentAnswer row = new AssessmentAnswer();
            row.questionId = question.id;
            row.chosenOption = pick;
            rows.add(row);
        }
        Score score = Rules.score(r, i, a, s, e, c);
        AssessmentResult result = new AssessmentResult();
        result.userId = userId;
        result.scoreR = score.r();
        result.scoreI = score.i();
        result.scoreA = score.a();
        result.scoreS = score.s();
        result.scoreE = score.e();
        result.scoreC = score.c();
        result.top1 = score.top1();
        result.top2 = score.top2();
        result.tieFlag = score.tie() ? 1 : 0;
        results.save(result);
        for (AssessmentAnswer row : rows) {
            row.resultId = result.id;
            answers.save(row);
        }
        List<AssessmentResult> kept = results.findByUserIdOrderByCreatedAtAscIdAsc(userId);
        while (kept.size() > 3) {
            AssessmentResult oldest = kept.remove(0);
            answers.deleteByResultId(oldest.id);
            results.delete(oldest);
        }
        return resultView(result);
    }

    @Transactional(readOnly = true)
    public Map<String, Object> myResults(Long userId) {
        List<AssessmentResult> list = results.findByUserIdOrderByCreatedAtAscIdAsc(userId);
        List<Map<String, Object>> views = new ArrayList<>();
        for (int index = list.size() - 1; index >= 0; index--) {
            views.add(resultView(list.get(index)));
        }
        Map<String, Object> data = new LinkedHashMap<>();
        data.put("latest", views.isEmpty() ? null : views.get(0));
        data.put("list", views);
        data.put("disclaimer", Texts.T03);
        return data;
    }

    @Transactional(readOnly = true)
    public Map<String, Object> teacherSummary(Long userId) {
        users.findById(userId).filter(user -> "student".equals(user.role))
                .orElseThrow(() -> new ApiException("学生不存在。"));
        AssessmentResult latest = results.findFirstByUserIdOrderByCreatedAtDescIdDesc(userId).orElse(null);
        Map<String, Object> data = new LinkedHashMap<>();
        if (latest == null) {
            data.put("assessed", false);
            return data;
        }
        data.put("assessed", true);
        data.put("top1", latest.top1);
        data.put("top1Name", Texts.typeName(latest.top1));
        data.put("top2", latest.top2);
        data.put("top2Name", Texts.typeName(latest.top2));
        data.put("tie", latest.tieFlag != null && latest.tieFlag == 1);
        data.put("scores", Rules.score(latest.scoreR, latest.scoreI, latest.scoreA, latest.scoreS, latest.scoreE, latest.scoreC).asMap());
        data.put("createdAt", latest.createdAt);
        return data;
    }

    @Transactional(readOnly = true)
    public Map<String, Object> adminQuestions() {
        List<AssessmentQuestion> all = questions.findAllByOrderBySortNoAscIdAsc();
        Map<String, Object> data = new LinkedHashMap<>();
        data.put("enabledCount", questions.countByEnabled(1));
        data.put("questions", all.stream().map(this::adminQuestion).toList());
        return data;
    }

    @Transactional
    public Map<String, Object> createQuestion(Long adminId, QuestionBody body) {
        checkQuestion(body);
        AssessmentQuestion question = new AssessmentQuestion();
        fill(question, body);
        question.enabled = 1;
        questions.save(question);
        auditService.write(adminId, "改题目", "assessment_question", String.valueOf(question.id));
        return adminQuestion(question);
    }

    @Transactional
    public Map<String, Object> updateQuestion(Long adminId, Long id, QuestionBody body) {
        AssessmentQuestion question = questions.findById(id).orElseThrow(() -> new ApiException("题目不存在。"));
        checkQuestion(body);
        boolean optionsChanged = !question.optionA.equals(body.optionA().trim())
                || !question.optionB.equals(body.optionB().trim())
                || !question.typeA.equals(body.typeA().trim())
                || !question.typeB.equals(body.typeB().trim());
        if (optionsChanged && answers.existsByQuestionId(id)) {
            throw new ApiException("这道题已有人作答，不能修改选项。");
        }
        fill(question, body);
        questions.save(question);
        auditService.write(adminId, "改题目", "assessment_question", String.valueOf(id));
        return adminQuestion(question);
    }

    @Transactional
    public Map<String, Object> setEnabled(Long adminId, Long id, Integer enabled) {
        if (enabled == null || (enabled != 0 && enabled != 1)) {
            throw new ApiException("启用状态只能是 0 或 1。");
        }
        AssessmentQuestion question = questions.findById(id).orElseThrow(() -> new ApiException("题目不存在。"));
        question.enabled = enabled;
        questions.save(question);
        auditService.write(adminId, "改题目", "assessment_question", String.valueOf(id));
        return adminQuestion(question);
    }

    private void checkQuestion(QuestionBody body) {
        if (body == null || blank(body.stem()) || blank(body.optionA()) || blank(body.optionB())) {
            throw new ApiException("题干和两个选项都要填写。");
        }
        if (body.stem().trim().length() > 200 || body.optionA().trim().length() > 100 || body.optionB().trim().length() > 100) {
            throw new ApiException("题干最多 200 字，每个选项最多 100 字。");
        }
        String typeA = body.typeA() == null ? "" : body.typeA().trim();
        String typeB = body.typeB() == null ? "" : body.typeB().trim();
        if (!isHolland(typeA) || !isHolland(typeB)) {
            throw new ApiException("选项类型只能是 R、I、A、S、E、C。");
        }
        if (typeA.equals(typeB)) {
            throw new ApiException("两个选项的类型不能相同。");
        }
    }

    private void fill(AssessmentQuestion question, QuestionBody body) {
        question.stem = body.stem().trim();
        question.optionA = body.optionA().trim();
        question.optionB = body.optionB().trim();
        question.typeA = body.typeA().trim();
        question.typeB = body.typeB().trim();
        question.sortNo = body.sortNo() == null ? 0 : body.sortNo();
    }

    private Map<String, Object> studentQuestion(AssessmentQuestion question) {
        Map<String, Object> row = new LinkedHashMap<>();
        row.put("id", question.id);
        row.put("stem", question.stem);
        row.put("optionA", question.optionA);
        row.put("optionB", question.optionB);
        row.put("sortNo", question.sortNo);
        return row;
    }

    private Map<String, Object> adminQuestion(AssessmentQuestion question) {
        Map<String, Object> row = studentQuestion(question);
        row.put("typeA", question.typeA);
        row.put("typeB", question.typeB);
        row.put("enabled", question.enabled);
        row.put("answered", answers.existsByQuestionId(question.id));
        return row;
    }

    private Map<String, Object> resultView(AssessmentResult result) {
        Map<String, Object> row = new LinkedHashMap<>();
        row.put("id", result.id);
        row.put("scores", Map.of(
                "R", result.scoreR, "I", result.scoreI, "A", result.scoreA,
                "S", result.scoreS, "E", result.scoreE, "C", result.scoreC));
        row.put("top1", result.top1);
        row.put("top2", result.top2);
        row.put("top1Name", Texts.typeName(result.top1));
        row.put("top2Name", Texts.typeName(result.top2));
        row.put("tie", result.tieFlag != null && result.tieFlag == 1);
        row.put("createdAt", result.createdAt);
        row.put("disclaimer", Texts.T03);
        return row;
    }

    private static boolean isHolland(String code) {
        for (String item : Texts.HOLLAND) {
            if (item.equals(code)) {
                return true;
            }
        }
        return false;
    }

    private static boolean blank(String value) {
        return value == null || value.isBlank();
    }

    @Transactional(readOnly = true)
    public SysUser student(Long userId) {
        return users.findById(userId).orElse(null);
    }
}
