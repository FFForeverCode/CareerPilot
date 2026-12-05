package com.careerpilot.web;

import com.careerpilot.common.ApiResponse;
import com.careerpilot.security.CurrentUser;
import com.careerpilot.security.UserPrincipal;
import com.careerpilot.service.AdminService;
import com.careerpilot.service.AssessmentService;
import com.careerpilot.service.CatalogService;
import com.careerpilot.service.PlanService;
import com.careerpilot.web.Payloads.AnnouncementBody;
import com.careerpilot.web.Payloads.ConfigUpdate;
import com.careerpilot.web.Payloads.DirectionBody;
import com.careerpilot.web.Payloads.EnabledBody;
import com.careerpilot.web.Payloads.QuestionBody;
import com.careerpilot.web.Payloads.StatusBody;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class ManageController {

    private final AdminService adminService;
    private final AssessmentService assessmentService;
    private final CatalogService catalogService;
    private final PlanService planService;

    public ManageController(AdminService adminService, AssessmentService assessmentService,
                            CatalogService catalogService, PlanService planService) {
        this.adminService = adminService;
        this.assessmentService = assessmentService;
        this.catalogService = catalogService;
        this.planService = planService;
    }

    @GetMapping("/api/teacher/students")
    public ApiResponse<?> students(@RequestParam(required = false) String keyword) {
        CurrentUser.require();
        return ApiResponse.ok("已获取学生。", adminService.students(keyword));
    }

    @GetMapping("/api/teacher/students/{id}/assessment-summary")
    public ApiResponse<?> summary(@PathVariable Long id) {
        CurrentUser.require();
        return ApiResponse.ok("已获取测评摘要。", assessmentService.teacherSummary(id));
    }

    @GetMapping("/api/teacher/students/{id}/plans")
    public ApiResponse<?> studentPlans(@PathVariable Long id) {
        CurrentUser.require();
        return ApiResponse.ok("已获取学生方案。", planService.plansOf(id));
    }

    @GetMapping("/api/admin/students")
    public ApiResponse<?> studentOptions() {
        CurrentUser.require();
        return ApiResponse.ok("已获取学生名单。", adminService.studentOptions());
    }

    @PostMapping("/api/admin/users/{id}/reset-password")
    public ApiResponse<?> reset(@PathVariable Long id) {
        UserPrincipal principal = CurrentUser.require();
        return ApiResponse.ok("已重置密码并解锁。新密码只在本次响应中出现。", adminService.resetPassword(principal.id(), id));
    }

    @GetMapping("/api/admin/questions")
    public ApiResponse<?> questions() {
        CurrentUser.require();
        return ApiResponse.ok("已获取题目。", assessmentService.adminQuestions());
    }

    @PostMapping("/api/admin/questions")
    public ApiResponse<?> createQuestion(@RequestBody QuestionBody body) {
        return ApiResponse.ok("题目已新增。", assessmentService.createQuestion(CurrentUser.require().id(), body));
    }

    @PutMapping("/api/admin/questions/{id}")
    public ApiResponse<?> updateQuestion(@PathVariable Long id, @RequestBody QuestionBody body) {
        return ApiResponse.ok("题目已保存。", assessmentService.updateQuestion(CurrentUser.require().id(), id, body));
    }

    @PatchMapping("/api/admin/questions/{id}/enabled")
    public ApiResponse<?> enableQuestion(@PathVariable Long id, @RequestBody EnabledBody body) {
        return ApiResponse.ok("题目状态已更新。", assessmentService.setEnabled(CurrentUser.require().id(), id, body.enabled()));
    }

    @GetMapping("/api/admin/directions")
    public ApiResponse<?> directions() {
        CurrentUser.require();
        return ApiResponse.ok("已获取方向库。", catalogService.adminDirections());
    }

    @PostMapping("/api/admin/directions")
    public ApiResponse<?> createDirection(@RequestBody DirectionBody body) {
        return ApiResponse.ok("方向已新增。", catalogService.createDirection(CurrentUser.require().id(), body));
    }

    @PutMapping("/api/admin/directions/{id}")
    public ApiResponse<?> updateDirection(@PathVariable Long id, @RequestBody DirectionBody body) {
        return ApiResponse.ok("方向已保存。", catalogService.updateDirection(CurrentUser.require().id(), id, body));
    }

    @PatchMapping("/api/admin/directions/{id}/status")
    public ApiResponse<?> directionStatus(@PathVariable Long id, @RequestBody StatusBody body) {
        return ApiResponse.ok("方向状态已更新。", catalogService.setDirectionStatus(CurrentUser.require().id(), id, body.status()));
    }

    @GetMapping("/api/admin/announcements")
    public ApiResponse<?> announcements() {
        CurrentUser.require();
        return ApiResponse.ok("已获取公告。", catalogService.adminAnnouncements());
    }

    @PostMapping("/api/admin/announcements")
    public ApiResponse<?> createAnnouncement(@RequestBody AnnouncementBody body) {
        return ApiResponse.ok("公告已保存。", catalogService.saveAnnouncement(null, body));
    }

    @PatchMapping("/api/admin/announcements/{id}")
    public ApiResponse<?> patchAnnouncement(@PathVariable Long id, @RequestBody AnnouncementBody body) {
        return ApiResponse.ok("公告已更新。", catalogService.saveAnnouncement(id, body));
    }

    @GetMapping("/api/admin/config")
    public ApiResponse<?> config() {
        CurrentUser.require();
        return ApiResponse.ok("已获取参数。", adminService.config());
    }

    @PutMapping("/api/admin/config")
    public ApiResponse<?> updateConfig(@RequestBody ConfigUpdate body) {
        return ApiResponse.ok("参数已保存。", adminService.updateConfig(CurrentUser.require().id(), body));
    }

    @GetMapping("/api/admin/stats")
    public ApiResponse<?> stats() {
        CurrentUser.require();
        return ApiResponse.ok("已获取统计。", adminService.stats());
    }

    @GetMapping("/api/admin/logs")
    public ApiResponse<?> logs(@RequestParam(required = false) Long userId, @RequestParam(required = false) String action) {
        CurrentUser.require();
        return ApiResponse.ok("已获取日志。", adminService.logs(userId, action));
    }
}
