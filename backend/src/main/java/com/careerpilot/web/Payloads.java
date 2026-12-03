package com.careerpilot.web;

import java.util.List;
import java.util.Map;

public final class Payloads {

    private Payloads() {
    }

    public record RegisterRequest(String studentNo, String password) {
    }

    public record LoginRequest(String studentNo, String password) {
    }

    public record ProfileSaveRequest(String name, String grade, String major, String preference, String rankBand,
                                     String gender, String className, String phone, String email, String city,
                                     String intro) {
    }

    public record SubmitRequest(Map<String, String> answers) {
    }

    public record TitleRequest(String title) {
    }

    public record MessageRequest(String content) {
    }

    public record GenerateRequest(Long sessionId, String content) {
    }

    public record CommentRequest(String content, Boolean confirm) {
    }

    public record QuestionBody(String stem, String optionA, String optionB, String typeA, String typeB,
                               Integer sortNo) {
    }

    public record EnabledBody(Integer enabled) {
    }

    public record DirectionBody(String name, String category, String hollandTags, String summary, List<String> actions) {
    }

    public record StatusBody(Integer status) {
    }

    public record AnnouncementBody(String title, String content, Integer pinned, Integer offline) {
    }

    public record ConfigUpdate(String apiUrl, String modelName, Integer timeoutSeconds, Boolean assistantOn,
                               Boolean mockOn, String disclaimer) {
    }
}
