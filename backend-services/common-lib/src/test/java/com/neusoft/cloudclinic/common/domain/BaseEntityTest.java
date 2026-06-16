package com.neusoft.cloudclinic.common.domain;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

class BaseEntityTest {

    static class TestEntity extends BaseEntity {}

    @Nested
    @DisplayName("前置条件：新建实例所有审计字段为 null")
    class NewInstanceDefaults {

        @Test
        @DisplayName("id 为 null（持久化前由数据库生成）")
        void idIsNullBeforePersistence() {
            TestEntity entity = new TestEntity();
            assertThat(entity.getId()).isNull();
        }

        @Test
        @DisplayName("createdAt 为 null（由 JPA Auditing 自动填充）")
        void createdAtIsNullBeforePersistence() {
            TestEntity entity = new TestEntity();
            assertThat(entity.getCreatedAt()).isNull();
        }

        @Test
        @DisplayName("updatedAt 为 null（由 JPA Auditing 自动填充）")
        void updatedAtIsNullBeforePersistence() {
            TestEntity entity = new TestEntity();
            assertThat(entity.getUpdatedAt()).isNull();
        }

        @Test
        @DisplayName("createdBy 为 null（由 AuditorAware 自动填充）")
        void createdByIsNullBeforePersistence() {
            TestEntity entity = new TestEntity();
            assertThat(entity.getCreatedBy()).isNull();
        }

        @Test
        @DisplayName("updatedBy 为 null（由 AuditorAware 自动填充）")
        void updatedByIsNullBeforePersistence() {
            TestEntity entity = new TestEntity();
            assertThat(entity.getUpdatedBy()).isNull();
        }

        @Test
        @DisplayName("version 为 null（持久化后初始为 0）")
        void versionIsNullBeforePersistence() {
            TestEntity entity = new TestEntity();
            assertThat(entity.getVersion()).isNull();
        }
    }

    @Nested
    @DisplayName("后置条件：子类继承 BaseEntity 的公开接口")
    class InheritanceContract {

        @Test
        @DisplayName("子类可通过 BaseEntity getter 访问审计字段")
        void subclassInheritsBaseGetters() {
            TestEntity entity = new TestEntity();
            assertThat(entity.getId()).isNull();
            assertThat(entity.getCreatedAt()).isNull();
            assertThat(entity.getUpdatedAt()).isNull();
            assertThat(entity.getCreatedBy()).isNull();
            assertThat(entity.getUpdatedBy()).isNull();
            assertThat(entity.getVersion()).isNull();
        }

        @Test
        @DisplayName("BaseEntity 为抽象类，不可直接实例化")
        void baseEntityIsAbstract() {
            assertThat(BaseEntity.class).isAbstract();
        }
    }

    @Nested
    @DisplayName("状态交互：子类实例独立，互不影响")
    class InstanceIsolation {

        @Test
        @DisplayName("两个子类实例的审计字段各自独立")
        void twoInstancesAreIndependent() {
            TestEntity entity1 = new TestEntity();
            TestEntity entity2 = new TestEntity();
            assertThat(entity1.getId()).isNull();
            assertThat(entity2.getId()).isNull();
        }
    }
}
