package com.careerpilot.domain;

import com.careerpilot.common.Texts;
import com.careerpilot.domain.Rules.DirectionSeed;
import com.careerpilot.domain.Rules.Recommendation;
import com.careerpilot.domain.Rules.Score;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class RulesTest {

    @Test
    void rejectsBadStudentNoAndPassword() {
        assertEquals("学号必须是 11 位数字。", Rules.studentNoError("123"));
        assertNull(Rules.studentNoError("20230001001"));
        assertEquals("密码必须是 8～16 位，并且同时包含字母和数字。", Rules.passwordError("1234567"));
        assertEquals("密码必须是 8～16 位，并且同时包含字母和数字。", Rules.passwordError("12345678"));
        assertEquals("密码必须是 8～16 位，并且同时包含字母和数字。", Rules.passwordError("abcdefgh"));
        assertNull(Rules.passwordError("Stu123456"));
    }

    @Test
    void masksMiddleFourDigits() {
        assertEquals("138****1234", Rules.maskPhone("13800001234"));
        assertEquals("", Rules.maskPhone(" "));
    }

    @Test
    void standardScoresPickResearchThenConventional() {
        Score score = Rules.score(4, 6, 2, 4, 3, 5);
        assertEquals("I", score.top1());
        assertEquals("C", score.top2());
        assertFalse(score.tie());
        assertEquals("研究型", Texts.typeName(score.top1()));
        assertEquals("常规型", Texts.typeName(score.top2()));
    }

    @Test
    void tieBreaksByRiasecOrder() {
        Score score = Rules.score(4, 5, 1, 4, 2, 0);
        assertEquals("I", score.top1());
        assertEquals("R", score.top2());
        assertTrue(score.tie());
    }

    @Test
    void recommendPutsMatchingPostgraduateFirstAndSkipsZero() {
        List<DirectionSeed> items = List.of(
                new DirectionSeed(1, "软件开发", "就业", "I,R", "写软件", "做项目\n复盘"),
                new DirectionSeed(4, "计算机升学", "考研", "I", "继续读", "对科目\n列计划"),
                new DirectionSeed(5, "考公计算机岗", "考公", "C", "考公", "看目录\n做模考"),
                new DirectionSeed(8, "先补基础", "就业", "R,C", "补基础", "定计划\n做复盘"));
        List<Recommendation> list = Rules.recommend("I", "C", "考研", items);
        assertEquals("计算机升学", list.get(0).name());
        assertEquals(5, list.get(0).score());
        assertEquals(Texts.T10, list.get(0).reason());
        assertTrue(list.stream().noneMatch(item -> item.score() <= 0));
        assertTrue(list.stream().noneMatch(item -> item.reason().contains("薪资") || item.reason().contains("录取")));

        List<Recommendation> unsure = Rules.recommend("I", "C", "还没想好", items);
        assertEquals(2, unsure.stream().filter(item -> item.name().equals("计算机升学")).findFirst().orElseThrow().score());
    }

    @Test
    void planTextRequiresTitlesAndKnownBookNames() {
        String bad = "【当前情况】只有一段";
        assertTrue(Rules.planContentError(bad).contains("【可选方向】"));
        String headingsOnly = "【当前情况】\n【可选方向】\n【在校安排】\n【待确认问题】";
        assertTrue(Rules.planContentError(headingsOnly).contains("正文为空"));
        String markdownHeadings = "## **" + headingsOnly.replace("\n", "**\n## **") + "**";
        assertTrue(Rules.planContentError(markdownHeadings).contains("正文为空"));
        Set<String> libraryNames = Set.of("软件开发", "软件测试");
        String unknown = "【当前情况】甲【可选方向】《不存在的岗位》【在校安排】乙【待确认问题】丙";
        assertTrue(Rules.planDirectionError(unknown, libraryNames).contains("不存在的岗位"));
        String ok = "【当前情况】甲【可选方向】《软件开发》【在校安排】乙【待确认问题】丙";
        assertNull(Rules.planContentError(ok));
        assertNull(Rules.planDirectionError(ok, libraryNames));
        assertNull(Rules.planDirectionError(ok.replace("《软件开发》", "《软件开发》《软件测试》"), libraryNames));

        String markdown = "## 【当前情况】\r\n甲\r\n## **【可选方向】**\r\n- **《软件开发》**\r\n"
                + "2. 《软件测试》\r\n## 【在校安排】\r\n乙\r\n## 【待确认问题】\r\n丙";
        assertNull(Rules.planDirectionError(markdown, libraryNames));

        assertNotNull(Rules.planDirectionError(ok.replace("《软件开发》", "软件开发"), libraryNames));
        assertNotNull(Rules.planDirectionError(ok.replace("《软件开发》", "《软件开发》、未收录方向"), libraryNames));
        assertNotNull(Rules.planDirectionError(ok.replace("《软件开发》", "《软件开发》《软件测试"), libraryNames));
        assertNotNull(Rules.planDirectionError(ok.replace("《软件开发》", "").replace("乙", "《软件开发》"), libraryNames));
    }

    @Test
    void historyKeepsLastTwenty() {
        List<Integer> all = java.util.stream.IntStream.rangeClosed(1, 25).boxed().toList();
        assertEquals(20, Rules.last(all, 20).size());
        assertEquals(6, Rules.last(all, 20).get(0));
    }

    @Test
    void modelBaseDropsChatSuffix() {
        assertEquals("https://api.example.com/v1", Rules.normalizeModelBase("https://api.example.com/v1/chat"));
    }
}
