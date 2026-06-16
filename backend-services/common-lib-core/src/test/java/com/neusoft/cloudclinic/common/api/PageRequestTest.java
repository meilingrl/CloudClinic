package com.neusoft.cloudclinic.common.api;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

class PageRequestTest {

    @Nested
    @DisplayName("默认值")
    class Defaults {

        @Test
        @DisplayName("默认 page=1")
        void defaultPage() {
            assertThat(new PageRequest().getPage()).isEqualTo(1);
        }

        @Test
        @DisplayName("默认 size=20")
        void defaultSize() {
            assertThat(new PageRequest().getSize()).isEqualTo(20);
        }

        @Test
        @DisplayName("默认 sortBy=null")
        void defaultSortBy() {
            assertThat(new PageRequest().getSortBy()).isNull();
        }

        @Test
        @DisplayName("默认 sortDirection=ASC")
        void defaultSortDirection() {
            assertThat(new PageRequest().getSortDirection()).isEqualTo("ASC");
        }
    }

    @Nested
    @DisplayName("getter/setter")
    class GetterSetter {

        @Test
        @DisplayName("setPage/getPage 正常工作")
        void pageSetterGetter() {
            PageRequest req = new PageRequest();
            req.setPage(5);
            assertThat(req.getPage()).isEqualTo(5);
        }

        @Test
        @DisplayName("setSize/getSize 正常工作")
        void sizeSetterGetter() {
            PageRequest req = new PageRequest();
            req.setSize(50);
            assertThat(req.getSize()).isEqualTo(50);
        }

        @Test
        @DisplayName("setSortBy/getSortBy 正常工作")
        void sortBySetterGetter() {
            PageRequest req = new PageRequest();
            req.setSortBy("name");
            assertThat(req.getSortBy()).isEqualTo("name");
        }

        @Test
        @DisplayName("setSortDirection/getSortDirection 正常工作")
        void sortDirectionSetterGetter() {
            PageRequest req = new PageRequest();
            req.setSortDirection("DESC");
            assertThat(req.getSortDirection()).isEqualTo("DESC");
        }
    }
}
