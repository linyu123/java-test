package com.example.usermanagement.util;

import org.junit.jupiter.api.Test;

import java.util.List;

/**
 * @ClassName PercentageRoundingTest
 * @Description todo
 * @Author xinfazhang
 * @Date 2026/1/27 16:57
 * @Version 1.0
 */
public class PercentageRoundingTest {

    @Test
    public void test() {

        List<Long> counts = List.of(1L, 2L, 3L, 4L, 5L);

        System.out.println(PercentageRounding.calculatePercentages(counts));

        counts = List.of(3L, 3L, 3L);

        System.out.println(PercentageRounding.calculatePercentages(counts));

        counts = List.of(1L, 1L, 1L);

        System.out.println(PercentageRounding.calculatePercentages(counts));


    }
}
