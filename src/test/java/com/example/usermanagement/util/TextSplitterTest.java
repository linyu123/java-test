package com.example.usermanagement.util;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@DisplayName("TextSplitter 单元测试")
class TextSplitterTest {

    @Test
    @DisplayName("基本拆分功能 - 按句号拆分并拼接")
    void split_Basic() {
        String text = "第一句话。第二句话。第三句话。";
        List<String> result = TextSplitter.split(text);

        assertThat(result).hasSize(1);
        assertThat(result.get(0)).isEqualTo("第一句话。第二句话。第三句话。");
    }

    @Test
    @DisplayName("空字符串返回空列表")
    void split_EmptyString_ReturnsEmptyList() {
        assertThat(TextSplitter.split("")).isEmpty();
    }

    @Test
    @DisplayName("null返回空列表")
    void split_Null_ReturnsEmptyList() {
        assertThat(TextSplitter.split(null)).isEmpty();
    }

    @Test
    @DisplayName("无句号时作为整体返回")
    void split_NoDelimiters_ReturnsOriginal() {
        String text = "这是一段很长的文字";
        List<String> result = TextSplitter.split(text);

        assertThat(result).hasSize(1);
        assertThat(result.get(0)).isEqualTo("这是一段很长的文字");
    }

    @Test
    @DisplayName("拼接后超过150字时分段")
    void split_Exceeds150_Splits() {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < 20; i++) {
            sb.append("这是一段测试文字。");
        }
        sb.append("这是一段测试文字！。。。");
        String text = sb.toString();

        List<String> result = TextSplitter.split(text);

        System.out.println(result);

        assertThat(result).hasSizeGreaterThan(1);
        for (String segment : result) {
            assertThat(segment.length()).isLessThanOrEqualTo(150);
        }
        assertThat(result.get(result.size() - 1)).endsWith("。");
    }

    @Test
    @DisplayName("单句超长时不拆分，直接保留")
    void split_SingleOversizedSentence_KeptAsIs() {
        String text = "测".repeat(200);

        List<String> result = TextSplitter.split(text);

        assertThat(result).hasSize(1);
        assertThat(result.get(0).length()).isEqualTo(200);
    }

    @Test
    @DisplayName("连续句号保留")
    void split_ConsecutiveDelimiters() {
        String text = "第一句。。第二句。";
        List<String> result = TextSplitter.split(text);

        assertThat(result).hasSize(1);
        assertThat(result.get(0)).isEqualTo("第一句。。第二句。");
    }

    @Test
    @DisplayName("最后一句无句号时正常处理")
    void split_NoTrailingPeriod() {
        String text = "第一句话。第二句话。第三句话（无句号）";
        List<String> result = TextSplitter.split(text);

        assertThat(result).hasSize(1);
        assertThat(result.get(0)).isEqualTo("第一句话。第二句话。第三句话（无句号）");
    }

    @Test
    @DisplayName("仅句号字符串保留")
    void split_OnlyDelimiters() {
        String text = "。。。。。";
        List<String> result = TextSplitter.split(text);

        // 仅句号字符串也要保留
        assertThat(result).hasSize(1);
        assertThat(result.get(0)).isEqualTo("。。。。。");
    }

    @Test
    @DisplayName("边界 - 正好150字")
    void split_Exactly150() {
        String text = "字".repeat(149) + "。";

        List<String> result = TextSplitter.split(text);

        assertThat(result).hasSize(1);
        assertThat(result.get(0).length()).isEqualTo(150);
    }

    @Test
    @DisplayName("最后一段超长不拆分")
    void split_LastSegmentOversized_KeptAsIs() {
        String text = "第一句话。" + "测".repeat(200);

        List<String> result = TextSplitter.split(text);

        assertThat(result).hasSize(2);
        assertThat(result.get(0)).isEqualTo("第一句话。");
        assertThat(result.get(1).length()).isEqualTo(200);
    }


    @Test
    @DisplayName("前短-后长")
    void split_beforeShortAfterLong() {
        String text = "第一句话。" + "天津热门景点推荐：五大道文化旅游区，拥有“万国建筑博览会”之称，可骑行或乘马车游览；天津之眼摩天轮，建在永乐桥上，是观赏城市夜景的地标；意大利风情区，保存完好的意式建筑，充满浪漫氛围；古文化街，感受津味民俗，有天后宫等历史建筑；国家海洋博物馆，展示海洋生态与文化的现代化展馆；盘山风景区，有“京东第一山”美誉，自然与人文景观兼具；瓷房子，用古瓷装饰的法式建筑，独具特色；海河风光带，沿岸桥梁风格各异，可乘船游览；黄崖关长城，明代长城重要关隘，山势险峻；石家大院，杨柳青古镇的清代建筑群，展现津门民俗。";

        List<String> result = TextSplitter.split(text);

        System.out.println(result);

    }
}
