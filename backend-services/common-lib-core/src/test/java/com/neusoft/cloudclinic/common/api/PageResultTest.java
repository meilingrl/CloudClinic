package com.neusoft.cloudclinic.common.api;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

class PageResultTest {

    @Nested
    @DisplayName("静态工厂方法 of()")
    class StaticFactory {

        @Test
        @DisplayName("正常参数全部正确赋值")
        void normalParameters() {
            List<String> items = List.of("a", "b", "c");
            PageResult<String> result = PageResult.of(items, 100L, 1, 20);
            assertThat(result.getItems()).isEqualTo(items);
            assertThat(result.getTotal()).isEqualTo(100L);
            assertThat(result.getPage()).isEqualTo(1);
            assertThat(result.getSize()).isEqualTo(20);
        }

        @Test
        @DisplayName("items 为 null 时转为空 List")
        void nullItemsBecomesEmptyList() {
            PageResult<String> result = PageResult.of(null, 0L, 1, 10);
            assertThat(result.getItems()).isEmpty();
        }

        @Test
        @DisplayName("page 小于 1 时下界保护为 1")
        void pageLowerBound() {
            PageResult<String> result = PageResult.of(List.of(), 0L, 0, 10);
            assertThat(result.getPage()).isEqualTo(1);
        }

        @Test
        @DisplayName("page 为负数时下界保护为 1")
        void pageNegativeLowerBound() {
            PageResult<String> result = PageResult.of(List.of(), 0L, -5, 10);
            assertThat(result.getPage()).isEqualTo(1);
        }

        @Test
        @DisplayName("size 小于 1 时下界保护为 1")
        void sizeLowerBound() {
            PageResult<String> result = PageResult.of(List.of(), 0L, 1, 0);
            assertThat(result.getSize()).isEqualTo(1);
        }

        @Test
        @DisplayName("size 为负数时下界保护为 1")
        void sizeNegativeLowerBound() {
            PageResult<String> result = PageResult.of(List.of(), 0L, 1, -3);
            assertThat(result.getSize()).isEqualTo(1);
        }

        @Test
        @DisplayName("total 小于 0 时下界保护为 0")
        void totalLowerBound() {
            PageResult<String> result = PageResult.of(List.of(), -1L, 1, 10);
            assertThat(result.getTotal()).isEqualTo(0L);
        }

        @Test
        @DisplayName("page 为 1 时保持原值")
        void pageExactly1() {
            PageResult<String> result = PageResult.of(List.of(), 0L, 1, 10);
            assertThat(result.getPage()).isEqualTo(1);
        }

        @Test
        @DisplayName("size 为 1 时保持原值")
        void sizeExactly1() {
            PageResult<String> result = PageResult.of(List.of(), 0L, 1, 1);
            assertThat(result.getSize()).isEqualTo(1);
        }

        @Test
        @DisplayName("total 为 0 时保持原值")
        void totalExactly0() {
            PageResult<String> result = PageResult.of(List.of(), 0L, 1, 10);
            assertThat(result.getTotal()).isEqualTo(0L);
        }
    }
}
