package com.careerpilot.domain;

import com.careerpilot.common.Texts;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** 不依赖数据库的业务规则，计分和推荐都不调用模型。 */
public final class Rules {

    private static final Pattern BOOK = Pattern.compile("《([^《》]*)》");
    private static final Pattern TAGS = Pattern.compile("^[RIASEC](,[RIASEC])?$");
    private static final Pattern PLAN_HEADING = Pattern.compile(
            "(?m)(?:^[\\t ]*#{1,6}[\\t ]+)?((?:\\*\\*|__)?)(?<title>" + String.join("|", Texts.PLAN_TITLES) + ")\\1");
    private static final Pattern DIRECTION_LIST_MARKER = Pattern.compile(
            "(?m)^[\\t ]*(?:[-+*•]|\\d+[.)、）])[\\t ]*(?=(?:\\*\\*|__)?《)");
    private static final Pattern EMPHASIZED_DIRECTION = Pattern.compile("(\\*\\*|__)(《[^《》]*》)\\1");
    private static final Pattern DIRECTION_SEPARATORS = Pattern.compile("[\\p{javaWhitespace}、，,；;]*");

    private Rules() {
    }

    public static String studentNoError(String studentNo) {
        if (studentNo == null || !studentNo.matches("\\d{11}")) {
            return "学号必须是 11 位数字。";
        }
        return null;
    }

    public static String passwordError(String password) {
        if (password == null || !password.matches("^(?=.*[A-Za-z])(?=.*\\d).{8,16}$")) {
            return "密码必须是 8～16 位，并且同时包含字母和数字。";
        }
        return null;
    }

    public static String placeholderName(String studentNo) {
        return "学生" + studentNo.substring(studentNo.length() - 4);
    }

    public static boolean isPlaceholderName(String studentNo, String realName) {
        return realName != null && realName.equals(placeholderName(studentNo));
    }

    public static String maskPhone(String phone) {
        if (phone == null || phone.isBlank()) {
            return "";
        }
        String value = phone.trim();
        if (value.length() < 8) {
            return value;
        }
        int start = (value.length() - 4) / 2;
        return value.substring(0, start) + "****" + value.substring(start + 4);
    }

    public static List<String> missingProfile(String name, String grade, String major, String preference) {
        List<String> missing = new ArrayList<>();
        if (name == null || name.isBlank()) {
            missing.add("姓名");
        }
        if (grade == null || grade.isBlank()) {
            missing.add("年级");
        }
        if (major == null || major.isBlank()) {
            missing.add("专业");
        }
        if (preference == null || preference.isBlank()) {
            missing.add("去向偏好");
        }
        return missing;
    }

    public static boolean allowed(String value, String[] options) {
        if (value == null || value.isBlank()) {
            return true;
        }
        return Arrays.asList(options).contains(value);
    }

    public record Score(int r, int i, int a, int s, int e, int c, String top1, String top2, boolean tie) {
        public Map<String, Integer> asMap() {
            Map<String, Integer> map = new LinkedHashMap<>();
            map.put("R", r);
            map.put("I", i);
            map.put("A", a);
            map.put("S", s);
            map.put("E", e);
            map.put("C", c);
            return map;
        }
    }

    public static Score score(int r, int i, int a, int s, int e, int c) {
        Map<String, Integer> scores = new LinkedHashMap<>();
        scores.put("R", r);
        scores.put("I", i);
        scores.put("A", a);
        scores.put("S", s);
        scores.put("E", e);
        scores.put("C", c);
        List<String> order = Arrays.asList(Texts.HOLLAND);
        List<String> sorted = new ArrayList<>(order);
        sorted.sort(Comparator
                .comparingInt((String code) -> scores.get(code)).reversed()
                .thenComparingInt(order::indexOf));
        boolean tie = scores.get(sorted.get(1)).equals(scores.get(sorted.get(2)));
        return new Score(r, i, a, s, e, c, sorted.get(0), sorted.get(1), tie);
    }

    public record DirectionSeed(long id, String name, String category, String tags, String summary, String actionText) {
    }

    public record Recommendation(long id, String name, String category, List<String> tags, String summary,
                                 List<String> actions, int score, String reason) {
    }

    public static List<Recommendation> recommend(String top1, String top2, String preference, List<DirectionSeed> online) {
        List<Recommendation> scored = new ArrayList<>();
        for (DirectionSeed item : online) {
            List<String> tags = splitTags(item.tags());
            int hits = 0;
            for (String tag : tags) {
                if (tag.equals(top1) || tag.equals(top2)) {
                    hits++;
                }
            }
            int score = hits * 2;
            if (preference != null && !"还没想好".equals(preference) && preference.equals(item.category())) {
                score += 3;
            }
            if (score <= 0) {
                continue;
            }
            scored.add(new Recommendation(item.id(), item.name(), item.category(), tags, item.summary(),
                    splitActions(item.actionText()), score, Texts.T10));
        }
        scored.sort(Comparator.comparingInt(Recommendation::score).reversed().thenComparingLong(Recommendation::id));
        return scored.size() > 3 ? scored.subList(0, 3) : scored;
    }

    public static List<String> splitTags(String tags) {
        if (tags == null || tags.isBlank()) {
            return List.of();
        }
        return Arrays.asList(tags.split(","));
    }

    public static List<String> splitActions(String actionText) {
        if (actionText == null || actionText.isBlank()) {
            return List.of();
        }
        return Arrays.asList(actionText.split("\n", -1));
    }

    public static String joinActions(List<String> actions) {
        return String.join("\n", actions);
    }

    public static String tagsError(String tags) {
        if (tags == null || !TAGS.matcher(tags).matches()) {
            return "类型标签只能是 RIASEC 字母，例如 I,C。";
        }
        if (tags.length() == 3 && tags.charAt(0) == tags.charAt(2)) {
            return "两个类型标签不能相同。";
        }
        return null;
    }

    public static String planContentError(String content) {
        List<String> missing = new ArrayList<>();
        for (String title : Texts.PLAN_TITLES) {
            if (content == null || !content.contains(title)) {
                missing.add(title);
            }
        }
        if (!missing.isEmpty()) {
            return "方案缺少标题：" + String.join("、", missing) + "，没有保存。";
        }
        String body = PLAN_HEADING.matcher(content).replaceAll("");
        return body.isBlank() ? "方案正文为空，没有保存。" : null;
    }

    public static List<String> bookNames(String content) {
        List<String> names = new ArrayList<>();
        if (content == null) {
            return names;
        }
        Matcher matcher = BOOK.matcher(content);
        while (matcher.find()) {
            names.add(matcher.group(1));
        }
        return names;
    }

    public static String planDirectionError(String content, Set<String> libraryNames) {
        List<String> unknown = new ArrayList<>();
        for (String name : bookNames(content)) {
            if (name.isBlank() || !libraryNames.contains(name)) {
                unknown.add(name.isBlank() ? "（空名称）" : name);
            }
        }
        if (!unknown.isEmpty()) {
            return "方案里的方向名称不在方向库：" + String.join("、", unknown) + "，没有保存。";
        }

        String section = directionSection(content);
        String list = DIRECTION_LIST_MARKER.matcher(section).replaceAll("");
        list = EMPHASIZED_DIRECTION.matcher(list).replaceAll("$2");
        Matcher names = BOOK.matcher(list);
        if (names.find() && DIRECTION_SEPARATORS.matcher(names.replaceAll("")).matches()) {
            return null;
        }
        return "【可选方向】必须只列方向库里的《方向名》，没有保存。";
    }

    private static String directionSection(String content) {
        Matcher headings = PLAN_HEADING.matcher(content);
        while (headings.find()) {
            if (Texts.PLAN_DIRECTION_TITLE.equals(headings.group("title"))) {
                int start = headings.end();
                if (content.indexOf(Texts.PLAN_DIRECTION_TITLE, start) >= 0) {
                    return "";
                }
                int end = headings.find() ? headings.start() : content.length();
                return content.substring(start, end);
            }
        }
        return "";
    }

    public static <T> List<T> last(List<T> items, int limit) {
        if (items.size() <= limit) {
            return items;
        }
        return items.subList(items.size() - limit, items.size());
    }

    public static String normalizeModelBase(String apiUrl) {
        if (apiUrl == null || apiUrl.isBlank()) {
            return "https://api.openai.com/v1";
        }
        String value = apiUrl.trim();
        while (value.endsWith("/")) {
            value = value.substring(0, value.length() - 1);
        }
        if (value.endsWith("/chat/completions")) {
            return value.substring(0, value.length() - "/chat/completions".length());
        }
        if (value.endsWith("/chat")) {
            return value.substring(0, value.length() - "/chat".length());
        }
        return value;
    }

    public static boolean asksForResumeOrScore(String text) {
        return text != null && (text.contains("简历") || text.contains("打分"));
    }
}
