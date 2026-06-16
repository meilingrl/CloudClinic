package com.neusoft.cloudclinic.common.security;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Set;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

class CurrentUserHolderTest {

    @AfterEach
    void tearDown() {
        CurrentUserHolder.clear();
    }

    @Nested
    @DisplayName("set/get 行为契约")
    class SetAndGet {

        @Test
        @DisplayName("正常路径：set 后 get 返回设置值")
        void getReturnsSetValue() {
            CurrentUserInfo userInfo = new CurrentUserInfo(1L, "DOCTOR", Set.of("DOCTOR"),
                    10L, 20L, 30L, 40L, "tenant1", 1L, 0L);
            CurrentUserHolder.set(userInfo);
            assertThat(CurrentUserHolder.get()).isSameAs(userInfo);
        }

        @Test
        @DisplayName("前置条件：未 set 时 get 返回 null")
        void getReturnsNullBeforeSet() {
            assertThat(CurrentUserHolder.get()).isNull();
        }

        @Test
        @DisplayName("状态交互：多次 set 覆盖旧值")
        void setOverwritesPreviousValue() {
            CurrentUserInfo first = new CurrentUserInfo(1L, "DOCTOR", Set.of("DOCTOR"),
                    null, null, null, null, "t1", 1L, 0L);
            CurrentUserInfo second = new CurrentUserInfo(2L, "NURSE", Set.of("NURSE"),
                    null, null, null, null, "t2", 2L, 1L);

            CurrentUserHolder.set(first);
            assertThat(CurrentUserHolder.get()).isSameAs(first);

            CurrentUserHolder.set(second);
            assertThat(CurrentUserHolder.get()).isSameAs(second);
        }

        @Test
        @DisplayName("状态交互：set null 后 get 返回 null")
        void setNullClearsValue() {
            CurrentUserInfo userInfo = new CurrentUserInfo(1L, "DOCTOR", Set.of("DOCTOR"),
                    null, null, null, null, "t1", 1L, 0L);
            CurrentUserHolder.set(userInfo);
            CurrentUserHolder.set(null);
            assertThat(CurrentUserHolder.get()).isNull();
        }
    }

    @Nested
    @DisplayName("clear 行为契约")
    class Clear {

        @Test
        @DisplayName("后置条件：clear 后 get 返回 null")
        void clearResetsToNull() {
            CurrentUserInfo userInfo = new CurrentUserInfo(1L, "DOCTOR", Set.of("DOCTOR"),
                    null, null, null, null, "t1", 1L, 0L);
            CurrentUserHolder.set(userInfo);
            CurrentUserHolder.clear();
            assertThat(CurrentUserHolder.get()).isNull();
        }

        @Test
        @DisplayName("幂等性：未 set 时 clear 不抛异常")
        void clearIsIdempotent() {
            CurrentUserHolder.clear();
            assertThat(CurrentUserHolder.get()).isNull();
        }

        @Test
        @DisplayName("幂等性：多次 clear 不抛异常")
        void multipleClearsNoException() {
            CurrentUserInfo userInfo = new CurrentUserInfo(1L, "DOCTOR", Set.of("DOCTOR"),
                    null, null, null, null, "t1", 1L, 0L);
            CurrentUserHolder.set(userInfo);
            CurrentUserHolder.clear();
            CurrentUserHolder.clear();
            assertThat(CurrentUserHolder.get()).isNull();
        }
    }

    @Nested
    @DisplayName("线程隔离行为契约")
    class ThreadIsolation {

        @Test
        @DisplayName("不同线程间 CurrentUserHolder 互不影响")
        void threadLocalIsolation() throws Exception {
            CurrentUserInfo mainInfo = new CurrentUserInfo(1L, "DOCTOR", Set.of("DOCTOR"),
                    null, null, null, null, "t1", 1L, 0L);
            CurrentUserHolder.set(mainInfo);

            Thread t = new Thread(() -> {
                assertThat(CurrentUserHolder.get()).isNull();
                CurrentUserInfo threadInfo = new CurrentUserInfo(2L, "NURSE", Set.of("NURSE"),
                        null, null, null, null, "t2", 2L, 1L);
                CurrentUserHolder.set(threadInfo);
                assertThat(CurrentUserHolder.get().getAccountId()).isEqualTo(2L);
                CurrentUserHolder.clear();
            });
            t.start();
            t.join(5000);

            assertThat(CurrentUserHolder.get()).isSameAs(mainInfo);
        }
    }
}
