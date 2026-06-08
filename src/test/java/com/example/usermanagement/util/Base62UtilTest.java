package com.example.usermanagement.util;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.junit.jupiter.params.provider.CsvSource;

import static org.assertj.core.api.Assertions.*;

/**
 * Base62Util 工具类测试
 * 
 * @author System
 * @since 1.0.0
 */
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
@DisplayName("Base62Util 工具类测试")
class Base62UtilTest {

    @Nested
    @DisplayName("字符串编码解码测试")
    class StringEncodingDecodingTest {

        @Test
        @DisplayName("应该成功编码和解码普通字符串")
        void shouldEncodeAndDecodeString() {
            // given
            String original = "Hello World";
            
            // when
            String encoded = Base62Util.encode(original);
            String decoded = Base62Util.decode(encoded);
            
            // then
            assertThat(encoded).isNotNull().isNotEmpty();
            assertThat(decoded).isEqualTo(original);
        }

        @Test
        @DisplayName("应该成功编码和解码中文字符串")
        void shouldEncodeAndDecodeChineseString() {
            // given
            String original = "你好世界";
            
            // when
            String encoded = Base62Util.encode(original);
            String decoded = Base62Util.decode(encoded);
            
            // then
            assertThat(encoded).isNotNull().isNotEmpty();
            assertThat(decoded).isEqualTo(original);
        }

        @Test
        @DisplayName("应该成功编码和解码特殊字符")
        void shouldEncodeAndDecodeSpecialCharacters() {
            // given
            String original = "!@#$%^&*()_+-=[]{}|;':\",./<>?";
            
            // when
            String encoded = Base62Util.encode(original);
            String decoded = Base62Util.decode(encoded);
            
            // then
            assertThat(encoded).isNotNull().isNotEmpty();
            assertThat(decoded).isEqualTo(original);
        }

        @Test
        @DisplayName("应该成功编码和解码空字符串")
        void shouldEncodeAndDecodeEmptyString() {
            // given
            String original = "";
            
            // when
            String encoded = Base62Util.encode(original);
            String decoded = Base62Util.decode(encoded);
            
            // then
            assertThat(encoded).isNotNull();
            assertThat(decoded).isEqualTo(original);
        }

        @Test
        @DisplayName("编码null字符串应该抛出异常")
        void shouldThrowExceptionWhenEncodingNullString() {
            // when & then
            assertThatThrownBy(() -> Base62Util.encode(null))
                    .isInstanceOf(IllegalArgumentException.class)
                    .hasMessageContaining("输入字符串不能为 null");
        }

        @Test
        @DisplayName("解码null字符串应该抛出异常")
        void shouldThrowExceptionWhenDecodingNullString() {
            // when & then
            assertThatThrownBy(() -> Base62Util.decode(null))
                    .isInstanceOf(IllegalArgumentException.class)
                    .hasMessageContaining("编码字符串不能为 null");
        }
    }

    @Nested
    @DisplayName("数字编码解码测试")
    class NumberEncodingDecodingTest {

        @ParameterizedTest
        @ValueSource(longs = {0, 1, 10, 100, 1000, 10000, 100000, 1000000, Long.MAX_VALUE})
        @DisplayName("应该成功编码和解码正数")
        void shouldEncodeAndDecodePositiveNumbers(long number) {
            // when
            String encoded = Base62Util.encodeNumber(number);
            long decoded = Base62Util.decodeNumber(encoded);
            
            // then
            assertThat(encoded).isNotNull().isNotEmpty();
            assertThat(decoded).isEqualTo(number);
        }

        @ParameterizedTest
        @ValueSource(longs = {-1, -10, -100, -1000, -10000, -100000, -1000000, Long.MIN_VALUE})
        @DisplayName("应该成功编码和解码负数")
        void shouldEncodeAndDecodeNegativeNumbers(long number) {
            // when
            String encoded = Base62Util.encodeNumber(number);
            long decoded = Base62Util.decodeNumber(encoded);
            
            // then
            assertThat(encoded).isNotNull().isNotEmpty();
            assertThat(decoded).isEqualTo(number);
        }

        @Test
        @DisplayName("编码0应该返回'0'")
        void shouldEncodeZeroAsZero() {
            // when
            String encoded = Base62Util.encodeNumber(0);
            
            // then
            assertThat(encoded).isEqualTo("0");
        }

        @Test
        @DisplayName("解码空字符串应该抛出异常")
        void shouldThrowExceptionWhenDecodingEmptyString() {
            // when & then
            assertThatThrownBy(() -> Base62Util.decodeNumber(""))
                    .isInstanceOf(IllegalArgumentException.class)
                    .hasMessageContaining("编码数字字符串不能为空");
        }

        @Test
        @DisplayName("解码null应该抛出异常")
        void shouldThrowExceptionWhenDecodingNullNumber() {
            // when & then
            assertThatThrownBy(() -> Base62Util.decodeNumber(null))
                    .isInstanceOf(IllegalArgumentException.class)
                    .hasMessageContaining("编码数字字符串不能为 null");
        }

        @Test
        @DisplayName("解码无效字符应该抛出异常")
        void shouldThrowExceptionWhenDecodingInvalidCharacter() {
            // when & then
            assertThatThrownBy(() -> Base62Util.decodeNumber("123@"))
                    .isInstanceOf(IllegalArgumentException.class)
                    .hasMessageContaining("无效的 Base62 字符");
        }
    }

    @Nested
    @DisplayName("随机Base62字符串生成测试")
    class RandomBase62GenerationTest {

        @ParameterizedTest
        @ValueSource(ints = {1, 5, 10, 20, 50, 100})
        @DisplayName("应该生成指定长度的随机Base62字符串")
        void shouldGenerateRandomBase62WithSpecifiedLength(int length) {
            // when
            String result = Base62Util.generateRandomBase62(length);
            
            // then
            assertThat(result).hasSize(length);
            assertThat(Base62Util.isValidBase62(result)).isTrue();
        }

        @Test
        @DisplayName("生成的随机字符串应该不重复")
        void shouldGenerateDifferentRandomStrings() {
            // when
            String first = Base62Util.generateRandomBase62(10);
            String second = Base62Util.generateRandomBase62(10);
            
            // then
            assertThat(first).isNotEqualTo(second);
        }

        @Test
        @DisplayName("生成长度为0的字符串应该抛出异常")
        void shouldThrowExceptionWhenGeneratingZeroLengthString() {
            // when & then
            assertThatThrownBy(() -> Base62Util.generateRandomBase62(0))
                    .isInstanceOf(IllegalArgumentException.class)
                    .hasMessageContaining("长度必须大于 0");
        }

        @Test
        @DisplayName("生成负长度的字符串应该抛出异常")
        void shouldThrowExceptionWhenGeneratingNegativeLengthString() {
            // when & then
            assertThatThrownBy(() -> Base62Util.generateRandomBase62(-1))
                    .isInstanceOf(IllegalArgumentException.class)
                    .hasMessageContaining("长度必须大于 0");
        }
    }

    @Nested
    @DisplayName("Base62格式验证测试")
    class Base62ValidationTest {

        @ParameterizedTest
        @CsvSource({
                "0, true",
                "1, true", 
                "a, true",
                "Z, true",
                "abc123XYZ, true",
                "-123, true",
                "Hello123, true"
        })
        @DisplayName("应该正确验证有效的Base62字符串")
        void shouldValidateValidBase62Strings(String input, boolean expected) {
            // when
            boolean result = Base62Util.isValidBase62(input);
            
            // then
            assertThat(result).isEqualTo(expected);
        }

        @ParameterizedTest
        @CsvSource({
                "'', false",
                "@, false",
                "#, false",
                "123@456, false",
                "Hello@World, false"
        })
        @DisplayName("应该正确识别无效的Base62字符串")
        void shouldValidateInvalidBase62Strings(String input, boolean expected) {
            // when
            boolean result = Base62Util.isValidBase62(input);
            
            // then
            assertThat(result).isEqualTo(expected);
        }

        @Test
        @DisplayName("验证null字符串应该返回false")
        void shouldReturnFalseForNullString() {
            // when
            boolean result = Base62Util.isValidBase62(null);
            
            // then
            assertThat(result).isFalse();
        }
    }

    @Nested
    @DisplayName("性能和边界测试")
    class PerformanceAndBoundaryTest {

        @Test
        @DisplayName("应该处理长字符串")
        void shouldHandleLongStrings() {
            // given
            StringBuilder longString = new StringBuilder();
            for (int i = 0; i < 1000; i++) {
                longString.append("这是一个很长的测试字符串");
            }
            String original = longString.toString();
            
            // when
            String encoded = Base62Util.encode(original);
            String decoded = Base62Util.decode(encoded);
            
            // then
            assertThat(decoded).isEqualTo(original);
        }

        @Test
        @DisplayName("应该处理边界数值")
        void shouldHandleBoundaryNumbers() {
            // given
            long[] boundaryNumbers = {
                Long.MIN_VALUE, 
                Long.MIN_VALUE + 1,
                -1, 
                0, 
                1, 
                Long.MAX_VALUE - 1, 
                Long.MAX_VALUE
            };
            
            // when & then
            for (long number : boundaryNumbers) {
                String encoded = Base62Util.encodeNumber(number);
                long decoded = Base62Util.decodeNumber(encoded);
                assertThat(decoded).isEqualTo(number);
            }
        }
    }
}