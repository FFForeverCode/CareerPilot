package com.careerpilot.web;

import com.careerpilot.ai.CareerModelClient;
import com.careerpilot.common.ApiException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.context.bean.override.mockito.MockitoSpyBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class ApiFlowTest {

    private static final AtomicInteger SEQ = new AtomicInteger(100);
    private static final Path database = Path.of("target", "career-it.db").toAbsolutePath();

    static {
        try {
            Files.deleteIfExists(database);
            Files.deleteIfExists(Path.of(database + "-wal"));
            Files.deleteIfExists(Path.of(database + "-shm"));
        } catch (Exception ex) {
            throw new ExceptionInInitializerError(ex);
        }
    }

    @Autowired
    private MockMvc mvc;

    @Autowired
    private ObjectMapper json;

    @MockitoSpyBean
    private CareerModelClient modelClient;

    @DynamicPropertySource
    static void database(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", () -> "jdbc:sqlite:" + database.toString().replace('\\', '/'));
    }

    @Test
    void adminCanLoginAndConfigHasNoSecret() throws Exception {
        String token = login("20230000001", "Admin123456");
        MvcResult result = mvc.perform(get("/api/admin/config").header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.timeoutSeconds").value(30))
                .andReturn();
        String body = result.getResponse().getContentAsString();
        assertFalse(body.contains("apiKey"));
        assertFalse(body.contains("secret"));
        assertFalse(body.contains("password"));
        assertFalse(body.toLowerCase().contains("exception"));
    }

    @Test
    void registerProfileAssessmentRecommendPlanAndIsolation() throws Exception {
        String studentNo = nextNo();
        mvc.perform(post("/api/auth/register").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"studentNo\":\"" + studentNo + "\",\"password\":\"Stu123456\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true));
        mvc.perform(post("/api/auth/register").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"studentNo\":\"123\",\"password\":\"Stu123456\"}"))
                .andExpect(jsonPath("$.success").value(false))
                .andExpect(jsonPath("$.message").value("学号必须是 11 位数字。"));

        String token = login(studentNo, "Stu123456");
        mvc.perform(put("/api/profile").header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"grade\":\"大三\",\"major\":\"\",\"preference\":\"考研\"}"))
                .andExpect(jsonPath("$.data.completeFlag").value(0))
                .andExpect(jsonPath("$.message").value(org.hamcrest.Matchers.containsString("专业")));

        mvc.perform(put("/api/profile").header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"preference\":\"留学\"}"))
                .andExpect(jsonPath("$.success").value(false));

        String intro = "甲".repeat(301);
        mvc.perform(put("/api/profile").header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"intro\":\"" + intro + "\"}"))
                .andExpect(jsonPath("$.message").value("自我说明最多 300 字。"));

        mvc.perform(put("/api/profile").header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"李华\",\"grade\":\"大三\",\"major\":\"软件工程\",\"preference\":\"考研\",\"phone\":\"13800001234\"}"))
                .andExpect(jsonPath("$.data.completeFlag").value(1))
                .andExpect(jsonPath("$.data.phoneMasked").value("138****1234"));
        String profile = mvc.perform(get("/api/profile").header("Authorization", "Bearer " + token))
                .andReturn().getResponse().getContentAsString();
        assertFalse(profile.contains("13800001234"));

        JsonNode questions = read(mvc.perform(get("/api/assessment/questions").header("Authorization", "Bearer " + token))
                .andReturn()).path("data").path("questions");
        Map<String, String> answers = new HashMap<>();
        for (JsonNode question : questions) {
            answers.put(question.get("id").asText(), "A");
        }
        mvc.perform(post("/api/assessment/submit").header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json.writeValueAsString(Map.of("answers", answers))))
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.disclaimer").value("本结果只反映本次作答倾向，不能作为心理诊断、保研或录用依据。"));
        for (int i = 0; i < 3; i++) {
            mvc.perform(post("/api/assessment/submit").header("Authorization", "Bearer " + token)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(json.writeValueAsString(Map.of("answers", answers))))
                    .andExpect(jsonPath("$.success").value(true));
        }
        mvc.perform(get("/api/assessment/results").header("Authorization", "Bearer " + token))
                .andExpect(jsonPath("$.data.list.length()").value(3));
        verifyNoInteractions(modelClient);

        mvc.perform(get("/api/directions/recommend").header("Authorization", "Bearer " + token))
                .andExpect(jsonPath("$.data.needAssessment").value(false))
                .andExpect(jsonPath("$.data.list[0].reason").value("与你本次测评靠前的类型以及档案里的去向偏好更接近"));

        String good = "【当前情况】李华【可选方向】《计算机升学》【在校安排】核对考试科目【待确认问题】每周几小时";
        mvc.perform(post("/api/plans").header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json.writeValueAsString(Map.of("content", good))))
                .andExpect(jsonPath("$.success").value(false))
                .andExpect(jsonPath("$.message").value("方案正文由系统生成，请勿提交正文。"));
        verifyNoInteractions(modelClient);

        String incomplete = "【当前情况】只有这一段";
        String headingsOnly = "【当前情况】\n【可选方向】\n【在校安排】\n【待确认问题】";
        String unknown = good.replace("计算机升学", "库外方向");
        String unquoted = unknown.replace("《库外方向》", "库外方向");
        String mixed = good.replace("《计算机升学》", "《计算机升学》、库外方向");
        doReturn(incomplete, headingsOnly, unknown, unquoted, mixed, good)
                .when(modelClient).complete(anyString(), anyString(), anyInt(), anyString());
        MockHttpServletRequestBuilder generation = post("/api/plans").header("Authorization", "Bearer " + token)
                .contentType(MediaType.APPLICATION_JSON).content("{}");
        mvc.perform(generation)
                .andExpect(jsonPath("$.success").value(false));
        mvc.perform(generation)
                .andExpect(jsonPath("$.message").value("方案正文为空，没有保存。"));
        mvc.perform(generation)
                .andExpect(jsonPath("$.message").value("方案里的方向名称不在方向库：库外方向，没有保存。"));
        for (int attempt = 0; attempt < 2; attempt++) {
            mvc.perform(generation)
                    .andExpect(jsonPath("$.success").value(false))
                    .andExpect(jsonPath("$.message").value("【可选方向】必须只列方向库里的《方向名》，没有保存。"));
        }
        mvc.perform(get("/api/plans").header("Authorization", "Bearer " + token))
                .andExpect(jsonPath("$.data.count").value(0));

        JsonNode saved = read(mvc.perform(generation)
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.source").value("model"))
                .andReturn());
        long planId = saved.path("data").path("id").asLong();

        String otherNo = nextNo();
        mvc.perform(post("/api/auth/register").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"studentNo\":\"" + otherNo + "\",\"password\":\"Stu123456\"}"))
                .andExpect(jsonPath("$.success").value(true));
        String other = login(otherNo, "Stu123456");
        mvc.perform(get("/api/plans/" + planId).header("Authorization", "Bearer " + other))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.success").value(false));

        String teacher = login("20230009001", "Teacher123456");
        mvc.perform(get("/api/plans/" + planId).header("Authorization", "Bearer " + teacher))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.editable").value(false))
                .andExpect(jsonPath("$.data.disclaimer").value("内容仅供规划参考，不代表学校官方意见。"));
        mvc.perform(post("/api/chat/sessions").header("Authorization", "Bearer " + teacher)
                        .contentType(MediaType.APPLICATION_JSON).content("{\"title\":\"偷看\"}"))
                .andExpect(status().isForbidden());
    }

    @Test
    void mockChatRejectsOverlongAndResumeAndFailureDoesNotSave() throws Exception {
        String token = login(registerStudent(), "Stu123456");
        JsonNode session = read(mvc.perform(post("/api/chat/sessions").header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON).content("{\"title\":\"\"}"))
                .andExpect(jsonPath("$.data.title").value("新的规划对话"))
                .andReturn());
        long sessionId = session.path("data").path("id").asLong();
        String other = login(registerStudent(), "Stu123456");
        mvc.perform(get("/api/chat/sessions/" + sessionId + "/messages").header("Authorization", "Bearer " + other))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.success").value(false));
        String tooLong = "字".repeat(501);
        mvc.perform(post("/api/chat/sessions/" + sessionId + "/messages").header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json.writeValueAsString(Map.of("content", tooLong))))
                .andExpect(jsonPath("$.success").value(false));
        mvc.perform(get("/api/chat/sessions/" + sessionId + "/messages").header("Authorization", "Bearer " + token))
                .andExpect(jsonPath("$.data.length()").value(0));

        mvc.perform(post("/api/chat/sessions/" + sessionId + "/messages").header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"content\":\"帮我写一份简历并打分\"}"))
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.reply").value(org.hamcrest.Matchers.containsString("不能帮你写简历")));

        String admin = login("20230000001", "Admin123456");
        mvc.perform(put("/api/admin/config").header("Authorization", "Bearer " + admin)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"apiUrl\":\"https://api.example.com/v1/chat\",\"modelName\":\"demo-chat-model\",\"timeoutSeconds\":30,\"assistantOn\":true,\"mockOn\":true,\"disclaimer\":\"内容仅供规划参考，不代表学校官方意见。\"}"))
                .andExpect(jsonPath("$.success").value(true));
        mvc.perform(post("/api/chat/sessions/" + sessionId + "/messages").header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"content\":\"我想了解方向\"}"))
                .andExpect(jsonPath("$.data.mock").value(true))
                .andExpect(jsonPath("$.data.mockBanner").value("当前为模拟回复，不是模型生成。"));
        mvc.perform(put("/api/admin/config").header("Authorization", "Bearer " + admin)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"apiUrl\":\"https://api.example.com/v1/chat\",\"modelName\":\"demo-chat-model\",\"timeoutSeconds\":30,\"assistantOn\":true,\"mockOn\":false,\"disclaimer\":\"内容仅供规划参考，不代表学校官方意见。\"}"))
                .andExpect(jsonPath("$.data.mockOn").value(false));
    }

    @Test
    void modelFailuresDoNotBlockOtherRequestsOrSavePartialData() throws Exception {
        String token = login(registerStudent(), "Stu123456");
        String auth = "Bearer " + token;
        mvc.perform(put("/api/profile").header("Authorization", auth)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"测试学生\",\"grade\":\"大三\",\"major\":\"软件工程\",\"preference\":\"考研\"}"))
                .andExpect(jsonPath("$.data.completeFlag").value(1));
        JsonNode questions = read(mvc.perform(get("/api/assessment/questions").header("Authorization", auth))
                .andReturn()).path("data").path("questions");
        Map<String, String> answers = new HashMap<>();
        questions.forEach(q -> answers.put(q.path("id").asText(), "A"));
        mvc.perform(post("/api/assessment/submit").header("Authorization", auth)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json.writeValueAsString(Map.of("answers", answers))))
                .andExpect(jsonPath("$.success").value(true));
        mvc.perform(get("/api/plans/readiness").header("Authorization", auth))
                .andExpect(jsonPath("$.data.ready").value(true));
        long sessionId = read(mvc.perform(post("/api/chat/sessions").header("Authorization", auth))
                .andExpect(jsonPath("$.success").value(true)).andReturn()).path("data").path("id").asLong();
        String messages = "/api/chat/sessions/" + sessionId + "/messages";

        ExecutorService requests = Executors.newFixedThreadPool(2);
        try {
            for (MockHttpServletRequestBuilder modelRequest : List.of(
                    post(messages).content("{\"content\":\"我想了解发展方向\"}"),
                    post("/api/plans").content(json.writeValueAsString(Map.of("sessionId", sessionId))))) {
                CountDownLatch called = new CountDownLatch(1);
                CountDownLatch failModel = new CountDownLatch(1);
                doAnswer(invocation -> {
                    called.countDown();
                    assertTrue(failModel.await(10, TimeUnit.SECONDS));
                    throw new ApiException("模型暂时没有回应，本轮内容没有保存。");
                }).when(modelClient).complete(anyString(), anyString(), anyInt(), anyString());

                Future<MvcResult> pending = requests.submit(() ->
                        mvc.perform(modelRequest.header("Authorization", auth).contentType(MediaType.APPLICATION_JSON))
                                .andExpect(status().isOk())
                                .andExpect(jsonPath("$.success").value(false))
                                .andExpect(jsonPath("$.message").value("模型暂时没有回应，本轮内容没有保存。"))
                                .andReturn());
                try {
                    assertTrue(called.await(5, TimeUnit.SECONDS), "request must reach the model");
                    requests.submit(this::registerStudent).get(5, TimeUnit.SECONDS);
                } finally {
                    failModel.countDown();
                }
                pending.get(5, TimeUnit.SECONDS);
            }
        } finally {
            requests.shutdownNow();
        }
        mvc.perform(get(messages).header("Authorization", auth))
                .andExpect(jsonPath("$.data.length()").value(0));
        mvc.perform(get("/api/plans").header("Authorization", auth))
                .andExpect(jsonPath("$.data.count").value(0));
    }

    @Test
    void logoutInvalidatesTokenAndLockCanBeReset() throws Exception {
        String studentNo = registerStudent();
        String token = login(studentNo, "Stu123456");
        mvc.perform(post("/api/auth/logout").header("Authorization", "Bearer " + token))
                .andExpect(jsonPath("$.success").value(true));
        mvc.perform(get("/api/auth/me").header("Authorization", "Bearer " + token))
                .andExpect(status().isUnauthorized());

        for (int i = 0; i < 5; i++) {
            mvc.perform(post("/api/auth/login").contentType(MediaType.APPLICATION_JSON)
                            .content("{\"studentNo\":\"" + studentNo + "\",\"password\":\"Wrong1234\"}"))
                    .andExpect(jsonPath("$.success").value(false));
        }
        mvc.perform(post("/api/auth/login").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"studentNo\":\"" + studentNo + "\",\"password\":\"Stu123456\"}"))
                .andExpect(jsonPath("$.message").value(org.hamcrest.Matchers.containsString("锁定")));

        String admin = login("20230000001", "Admin123456");
        long userId = findUserId(studentNo);
        assertTrue(userId > 0);
        JsonNode reset = read(mvc.perform(post("/api/admin/users/" + userId + "/reset-password")
                        .header("Authorization", "Bearer " + admin))
                .andExpect(jsonPath("$.success").value(true))
                .andReturn());
        String fresh = reset.path("data").path("newPassword").asText();
        mvc.perform(post("/api/auth/login").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"studentNo\":\"" + studentNo + "\",\"password\":\"" + fresh + "\"}"))
                .andExpect(jsonPath("$.success").value(true));
        mvc.perform(get("/api/admin/stats").header("Authorization", "Bearer " + login(studentNo, fresh)))
                .andExpect(status().isForbidden());
    }

    @Test
    void questionUpdatesKeepTheOrderAndOnlyUnansweredQuestionsCanBeEdited() throws Exception {
        String admin = "Bearer " + login("20230000001", "Admin123456");
        String draft = """
                {"stem":"原题干","optionA":"选项一","typeA":"R","optionB":"选项二","typeB":"I"}
                """;
        String newQuestion = draft.replace("\"stem\":", "\"sortNo\":50,\"stem\":");
        long id = read(mvc.perform(post("/api/admin/questions").header("Authorization", admin)
                        .contentType(MediaType.APPLICATION_JSON).content(newQuestion))
                .andExpect(jsonPath("$.success").value(true)).andReturn()).path("data").path("id").asLong();
        String questionUrl = "/api/admin/questions/" + id;
        try {
            String edited = draft.replace("原题干", "修改后的题干");
            mvc.perform(put(questionUrl).header("Authorization", admin)
                            .contentType(MediaType.APPLICATION_JSON).content(edited))
                    .andExpect(jsonPath("$.data.stem").value("修改后的题干"))
                    .andExpect(jsonPath("$.data.sortNo").value(50));

            String student = "Bearer " + login(registerStudent(), "Stu123456");
            JsonNode questions = read(mvc.perform(get("/api/assessment/questions").header("Authorization", student))
                    .andReturn()).path("data").path("questions");
            Map<String, String> answers = new HashMap<>();
            for (JsonNode question : questions) {
                answers.put(question.get("id").asText(), "A");
            }
            mvc.perform(post("/api/assessment/submit").header("Authorization", student)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(json.writeValueAsString(Map.of("answers", answers))))
                    .andExpect(jsonPath("$.success").value(true));
            mvc.perform(patch(questionUrl + "/enabled").header("Authorization", admin)
                            .contentType(MediaType.APPLICATION_JSON).content("{\"enabled\":0}"))
                    .andExpect(jsonPath("$.data.enabled").value(0));
            answers.remove(Long.toString(id));
            for (int i = 0; i < 3; i++) {
                mvc.perform(post("/api/assessment/submit").header("Authorization", student)
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(json.writeValueAsString(Map.of("answers", answers))))
                        .andExpect(jsonPath("$.success").value(true));
            }
            mvc.perform(put(questionUrl).header("Authorization", admin)
                            .contentType(MediaType.APPLICATION_JSON).content(draft))
                    .andExpect(jsonPath("$.success").value(false))
                    .andExpect(jsonPath("$.message").value("这道题已有人作答，不能修改题干或选项。"));
        } finally {
            mvc.perform(patch(questionUrl + "/enabled").header("Authorization", admin)
                            .contentType(MediaType.APPLICATION_JSON).content("{\"enabled\":0}"))
                    .andExpect(jsonPath("$.data.enabled").value(0));
        }
    }

    @Test
    void directionEditsKeepStatusAndExistingFavorites() throws Exception {
        String admin = "Bearer " + login("20230000001", "Admin123456");
        String student = "Bearer " + login(registerStudent(), "Stu123456");
        String draft = """
                {"name":"方向编辑测试","category":"就业","hollandTags":"I,C",
                 "summary":"原简介","actions":["完成实践","核对计划"]}
                """;
        long id = read(mvc.perform(post("/api/admin/directions").header("Authorization", admin)
                        .contentType(MediaType.APPLICATION_JSON).content(draft))
                .andExpect(jsonPath("$.success").value(true)).andReturn()).path("data").path("id").asLong();
        String directionUrl = "/api/admin/directions/" + id;
        mvc.perform(post("/api/directions/" + id + "/favorite").header("Authorization", student))
                .andExpect(jsonPath("$.data.favorite").value(true));
        mvc.perform(put(directionUrl).header("Authorization", admin).contentType(MediaType.APPLICATION_JSON)
                        .content(draft.replace("方向编辑测试", "计算机升学")))
                .andExpect(jsonPath("$.success").value(false));
        mvc.perform(patch(directionUrl + "/status").header("Authorization", admin)
                        .contentType(MediaType.APPLICATION_JSON).content("{\"status\":0}"))
                .andExpect(jsonPath("$.data.status").value(0));
        String edited = draft.replace("原简介", "新简介");
        mvc.perform(put(directionUrl).header("Authorization", student).contentType(MediaType.APPLICATION_JSON).content(edited))
                .andExpect(status().isForbidden());
        mvc.perform(put(directionUrl).header("Authorization", admin).contentType(MediaType.APPLICATION_JSON).content(edited))
                .andExpect(jsonPath("$.data.summary").value("新简介"))
                .andExpect(jsonPath("$.data.status").value(0));
        mvc.perform(get("/api/directions").header("Authorization", student))
                .andExpect(jsonPath("$.data.favorites[0].offline").value(true))
                .andExpect(jsonPath("$.data.favorites[0].summary").value("新简介"));
    }

    @Test
    void announcementStatusUpdatesKeepTheOriginalTitleAndContent() throws Exception {
        String admin = "Bearer " + login("20230000001", "Admin123456");
        String student = "Bearer " + login(registerStudent(), "Stu123456");
        String teacher = "Bearer " + login("20230009001", "Teacher123456");
        String title = "演示公告";
        String content = "公告正文";
        long id = read(mvc.perform(post("/api/admin/announcements").header("Authorization", admin)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json.writeValueAsString(Map.of("title", title, "content", content))))
                .andExpect(jsonPath("$.success").value(true)).andReturn()).path("data").path("id").asLong();
        String url = "/api/admin/announcements/" + id;
        mvc.perform(patch(url).header("Authorization", admin).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"pinned\":1}"))
                .andExpect(jsonPath("$.data.pinned").value(1))
                .andExpect(jsonPath("$.data.title").value(title))
                .andExpect(jsonPath("$.data.content").value(content));
        for (String viewer : List.of(student, teacher)) {
            mvc.perform(get("/api/announcements").header("Authorization", viewer))
                    .andExpect(jsonPath("$.data[0].id").value(id));
        }
        mvc.perform(patch(url).header("Authorization", admin).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"offline\":1}"))
                .andExpect(jsonPath("$.data.offline").value(1))
                .andExpect(jsonPath("$.data.pinned").value(1))
                .andExpect(jsonPath("$.data.content").value(content));
        for (String viewer : List.of(student, teacher)) {
            mvc.perform(get("/api/announcements").header("Authorization", viewer))
                    .andExpect(jsonPath("$.data[?(@.title == '演示公告')]").isEmpty());
        }
    }

    private long findUserId(String studentNo) throws Exception {
        JsonNode list = read(mvc.perform(get("/api/teacher/students").header("Authorization", "Bearer " + login("20230009001", "Teacher123456"))
                        .param("keyword", studentNo))
                .andReturn());
        for (JsonNode node : list.path("data")) {
            if (studentNo.equals(node.path("studentNo").asText())) {
                return node.path("id").asLong();
            }
        }
        return 0;
    }

    private String registerStudent() throws Exception {
        String studentNo = nextNo();
        mvc.perform(post("/api/auth/register").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"studentNo\":\"" + studentNo + "\",\"password\":\"Stu123456\"}"))
                .andExpect(jsonPath("$.success").value(true));
        return studentNo;
    }

    private String login(String studentNo, String password) throws Exception {
        MvcResult result = mvc.perform(post("/api/auth/login").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"studentNo\":\"" + studentNo + "\",\"password\":\"" + password + "\"}"))
                .andExpect(jsonPath("$.success").value(true))
                .andReturn();
        return read(result).path("data").path("token").asText();
    }

    private JsonNode read(MvcResult result) throws Exception {
        return json.readTree(result.getResponse().getContentAsString());
    }

    private static String nextNo() {
        return "20231" + String.format("%06d", SEQ.incrementAndGet());
    }
}
