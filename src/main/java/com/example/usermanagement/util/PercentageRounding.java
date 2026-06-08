package com.example.usermanagement.util;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.*;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

public class PercentageRounding {

    public static List<Integer> calculatePercentages(List<Long> counts) {
        long total = counts.stream().mapToLong(Long::longValue).sum();
        if (total == 0) {
            return Collections.nCopies(counts.size(), 0);
        }

        int n = counts.size();
        int[] percentages = new int[n];
        double[] exact = new double[n];
        double[] remainders = new double[n];

        // 1. 计算精确百分比（保留小数）
        for (int i = 0; i < n; i++) {
            exact[i] = (counts.get(i) * 100.0) / total;
            // 2. 先向下取整（floor）
            percentages[i] = (int) Math.floor(exact[i]);
            // 3. 记录小数部分（余数）
            remainders[i] = exact[i] - percentages[i];
        }

        // 4. 计算当前总和与 100 的差值
        int currentSum = Arrays.stream(percentages).sum();
        int diff = 100 - currentSum; // 需要再分配 diff 个百分点

        // 5. 按余数从大到小排序，给余数最大的前 diff 项 +1
        Integer[] indices = IntStream.range(0, n).boxed().toArray(Integer[]::new);
        Arrays.sort(indices, (i, j) -> Double.compare(remainders[j], remainders[i]));

        for (int i = 0; i < diff; i++) {
            percentages[indices[i]]++;
        }

        return Arrays.stream(percentages).boxed().collect(Collectors.toList());
    }
}
