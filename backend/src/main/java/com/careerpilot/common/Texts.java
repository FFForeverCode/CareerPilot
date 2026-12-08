package com.careerpilot.common;

/** 测试按原文核对的固定句子，不要同义改写。 */
public final class Texts {

    public static final String T01 = "内容仅供规划参考，不代表学校官方意见。";
    public static final String T02 = "教学演示";
    public static final String T03 = "本结果只反映本次作答倾向，不能作为心理诊断、保研或录用依据。";
    public static final String T04 = "尚未测评，生成方案前需要先完成测评。";
    public static final String T05 = "当前为模拟回复，不是模型生成。";
    public static final String T06 = "新的规划对话";
    public static final String T07 = "题目维护中";
    public static final String T08 = "助手维护中";
    public static final String T10 = "与你本次测评靠前的类型以及档案里的去向偏好更接近";
    public static final String REFUSAL =
            "抱歉，我不能帮你写简历，也不能给简历打分。我可以陪你梳理职业方向、在校安排和还没想好的问题。";

    public static final String PLAN_DIRECTION_TITLE = "【可选方向】";
    public static final String[] PLAN_TITLES = {"【当前情况】", PLAN_DIRECTION_TITLE, "【在校安排】", "【待确认问题】"};
    public static final String[] HOLLAND = {"R", "I", "A", "S", "E", "C"};
    public static final String[] PREFERENCES = {"就业", "考研", "考公", "创业", "还没想好"};
    public static final String[] CATEGORIES = {"就业", "考研", "考公", "创业"};
    public static final String[] RANK_BANDS = {"前 30%", "中游", "后 30%", "未填"};

    private Texts() {
    }

    public static String typeName(String code) {
        return switch (code) {
            case "R" -> "现实型";
            case "I" -> "研究型";
            case "A" -> "艺术型";
            case "S" -> "社会型";
            case "E" -> "企业型";
            case "C" -> "常规型";
            default -> code;
        };
    }
}
