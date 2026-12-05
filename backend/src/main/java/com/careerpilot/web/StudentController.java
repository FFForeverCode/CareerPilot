package com.careerpilot.web;

import com.careerpilot.common.ApiException;
import com.careerpilot.common.ApiResponse;
import com.careerpilot.security.CurrentUser;
import com.careerpilot.security.UserPrincipal;
import com.careerpilot.service.AssessmentService;
import com.careerpilot.service.CatalogService;
import com.careerpilot.service.ChatService;
import com.careerpilot.service.PlanService;
import com.careerpilot.service.ProfileService;
import com.careerpilot.web.Payloads.CommentRequest;
import com.careerpilot.web.Payloads.GenerateRequest;
import com.careerpilot.web.Payloads.MessageRequest;
import com.careerpilot.web.Payloads.ProfileSaveRequest;
import com.careerpilot.web.Payloads.SubmitRequest;
import com.careerpilot.web.Payloads.TitleRequest;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
public class StudentController {

    private final ProfileService profileService;
    private final AssessmentService assessmentService;
    private final ChatService chatService;
    private final PlanService planService;
    private final CatalogService catalogService;

    public StudentController(ProfileService profileService, AssessmentService assessmentService, ChatService chatService,
                             PlanService planService, CatalogService catalogService) {
        this.profileService = profileService;
        this.assessmentService = assessmentService;
        this.chatService = chatService;
        this.planService = planService;
        this.catalogService = catalogService;
    }

    @GetMapping("/api/profile")
    public ApiResponse<?> profile() {
        Map<String, Object> data = profileService.get(CurrentUser.require().id());
        return ApiResponse.ok(String.valueOf(data.remove("message")), data);
    }

    @PutMapping("/api/profile")
    public ApiResponse<?> saveProfile(@RequestBody ProfileSaveRequest request) {
        Map<String, Object> data = profileService.save(CurrentUser.require().id(), request);
        return ApiResponse.ok(String.valueOf(data.remove("message")), data);
    }

    @GetMapping("/api/assessment/questions")
    public ApiResponse<?> questions() {
        CurrentUser.require();
        Map<String, Object> data = assessmentService.studentQuestions();
        String message = Boolean.FALSE.equals(data.get("available")) ? "题目维护中" : "已获取题目。";
        return ApiResponse.ok(message, data);
    }

    @PostMapping("/api/assessment/submit")
    public ApiResponse<?> submit(@RequestBody SubmitRequest request) {
        return ApiResponse.ok("提交成功。", assessmentService.submit(CurrentUser.require().id(), request.answers()));
    }

    @GetMapping("/api/assessment/results")
    public ApiResponse<?> results() {
        return ApiResponse.ok("已获取测评结果。", assessmentService.myResults(CurrentUser.require().id()));
    }

    @GetMapping("/api/chat/page")
    public ApiResponse<?> chatPage() {
        return ApiResponse.ok("已获取对话页。", chatService.page(CurrentUser.require().id()));
    }

    @PostMapping("/api/chat/sessions")
    public ApiResponse<?> createSession(@RequestBody(required = false) TitleRequest request) {
        String title = request == null ? null : request.title();
        return ApiResponse.ok("已新建会话。", chatService.create(CurrentUser.require().id(), title));
    }

    @PatchMapping("/api/chat/sessions/{id}")
    public ApiResponse<?> rename(@PathVariable Long id, @RequestBody TitleRequest request) {
        return ApiResponse.ok("会话标题已更新。", chatService.rename(CurrentUser.require().id(), id, request.title()));
    }

    @DeleteMapping("/api/chat/sessions/{id}")
    public ApiResponse<Void> deleteSession(@PathVariable Long id) {
        chatService.delete(CurrentUser.require().id(), id);
        return ApiResponse.ok("会话已删除。", null);
    }

    @GetMapping("/api/chat/sessions/{id}/messages")
    public ApiResponse<?> messages(@PathVariable Long id) {
        return ApiResponse.ok("已获取消息。", chatService.history(CurrentUser.require().id(), id));
    }

    @PostMapping("/api/chat/sessions/{id}/messages")
    public ApiResponse<?> send(@PathVariable Long id, @RequestBody MessageRequest request) {
        return ApiResponse.ok("已收到回复。", chatService.send(CurrentUser.require().id(), id, request.content()));
    }

    @GetMapping("/api/directions/recommend")
    public ApiResponse<?> recommend() {
        Map<String, Object> data = catalogService.directionPage(CurrentUser.require().id());
        @SuppressWarnings("unchecked")
        Map<String, Object> recommendation = (Map<String, Object>) data.get("recommendation");
        String message = Boolean.TRUE.equals(recommendation.get("needAssessment")) ? "请先完成测评。" : "已生成推荐。";
        return ApiResponse.ok(message, recommendation);
    }

    @GetMapping("/api/directions")
    public ApiResponse<?> directions() {
        return ApiResponse.ok("已获取方向。", catalogService.directionPage(CurrentUser.require().id()));
    }

    @PostMapping("/api/directions/{id}/favorite")
    public ApiResponse<?> favorite(@PathVariable Long id) {
        Map<String, Object> data = catalogService.toggleFavorite(CurrentUser.require().id(), id);
        String message = Boolean.TRUE.equals(data.get("favorite")) ? "已收藏。" : "已取消收藏。";
        return ApiResponse.ok(message, data);
    }

    @GetMapping("/api/plans/readiness")
    public ApiResponse<?> readiness() {
        return ApiResponse.ok("已检查生成条件。", planService.readiness(CurrentUser.require().id()));
    }

    @PostMapping("/api/plans")
    public ApiResponse<?> generate(@RequestBody(required = false) GenerateRequest request) {
        Long sessionId = request == null ? null : request.sessionId();
        if (request != null && request.content() != null) {
            throw new ApiException("方案正文由系统生成，请勿提交正文。");
        }
        return ApiResponse.ok("方案已生成并保存。", planService.generate(CurrentUser.require().id(), sessionId));
    }

    @GetMapping("/api/plans")
    public ApiResponse<?> plans() {
        return ApiResponse.ok("已获取方案。", planService.list(CurrentUser.require().id()));
    }

    @GetMapping("/api/plans/{id}")
    public ApiResponse<?> plan(@PathVariable Long id) {
        return ApiResponse.ok("已获取方案详情。", planService.detail(CurrentUser.require(), id));
    }

    @DeleteMapping("/api/plans/{id}")
    public ApiResponse<Void> deletePlan(@PathVariable Long id) {
        planService.delete(CurrentUser.require().id(), id);
        return ApiResponse.ok("方案已删除。", null);
    }

    @PutMapping("/api/plans/{id}/comment")
    public ApiResponse<?> comment(@PathVariable Long id, @RequestBody CommentRequest request) {
        UserPrincipal principal = CurrentUser.require();
        if (!"teacher".equals(principal.role())) {
            throw ApiException.forbidden("没有权限写评语。");
        }
        boolean confirm = request.confirm() != null && request.confirm();
        return ApiResponse.ok("评语已保存。", planService.comment(principal.id(), id, request.content(), confirm));
    }

    @GetMapping("/api/announcements")
    public ApiResponse<?> announcements() {
        CurrentUser.require();
        return ApiResponse.ok("已获取公告。", catalogService.visibleAnnouncements());
    }
}
