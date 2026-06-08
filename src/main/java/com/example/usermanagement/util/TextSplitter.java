package com.example.usermanagement.util;

import java.util.ArrayList;
import java.util.List;

/**
 * 文本拆分工具类
 */
public class TextSplitter {

    private static final int MAX_LENGTH = 150;

    /**
     * 拆分文本
     *
     * @param text 待拆分的文本
     * @return 拆分后的文本列表
     */
    public static List<String> split(String text) {
        List<String> result = new ArrayList<>();

        if (text == null || text.isEmpty()) {
            return result;
        }

        // 检查原文是否以句号结尾
        boolean endsWithPeriod = text.endsWith("。");

        // 按中文句号分割成句子（使用limit参数保留尾部空字符串）
        String[] sentences = text.split("。", -1);

        StringBuilder currentSegment = new StringBuilder();

        for (int i = 0; i < sentences.length; i++) {
            String sentence = sentences[i];
            boolean isLast = (i == sentences.length - 1);

            // 重建句子
            String currentSentence;
            if (isLast) {
                currentSentence = endsWithPeriod && !sentence.isEmpty()
                    ? sentence + "。"
                    : sentence;
            } else {
                currentSentence = sentence.isEmpty() ? "。" : sentence + "。";
            }

            // 关键逻辑：如果加上当前句子会超过150，才拆分
            // 否则继续往后累加，直到下一个句子加不进去为止
            if (currentSegment.length() + currentSentence.length() > MAX_LENGTH) {
                // 当前分段已凑够（或无法继续凑），保存
                if (currentSegment.length() > 0) {
                    result.add(currentSegment.toString());
                }
                currentSegment = new StringBuilder(currentSentence);
            } else {
                currentSegment.append(currentSentence);
            }
        }

        // 处理最后一段
        if (currentSegment.length() > 0) {
            result.add(currentSegment.toString());
        }

        return result;
    }
}