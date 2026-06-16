package com.neusoft.cloudclinic.common.config;

import static org.assertj.core.api.Assertions.assertThat;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

class JacksonConfigTest {

    private final ObjectMapper objectMapper = new JacksonConfig().objectMapper();

    @Nested
    @DisplayName("JavaTimeModule 注册")
    class JavaTimeModule {

        @Test
        @DisplayName("LocalDateTime 序列化格式为 yyyy-MM-dd'T'HH:mm:ss")
        void localDateTimeFormat() throws Exception {
            LocalDateTime dateTime = LocalDateTime.of(2026, 6, 16, 15, 30, 45);
            String json = objectMapper.writeValueAsString(dateTime);
            assertThat(json).isEqualTo("\"2026-06-16T15:30:45\"");
        }

        @Test
        @DisplayName("LocalDate 序列化格式为 yyyy-MM-dd")
        void localDateFormat() throws Exception {
            LocalDate date = LocalDate.of(2026, 6, 16);
            String json = objectMapper.writeValueAsString(date);
            assertThat(json).isEqualTo("\"2026-06-16\"");
        }
    }

    @Test
    @DisplayName("WRITE_DATES_AS_TIMESTAMPS 已禁用")
    void writeDatesAsTimestampsDisabled() {
        assertThat(objectMapper.getSerializationConfig().isEnabled(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS)).isFalse();
    }

    @Test
    @DisplayName("FAIL_ON_EMPTY_BEANS 已禁用")
    void failOnEmptyBeansDisabled() {
        assertThat(objectMapper.getSerializationConfig().isEnabled(SerializationFeature.FAIL_ON_EMPTY_BEANS)).isFalse();
    }

    @Test
    @DisplayName("NON_NULL 空值策略生效")
    void nonNullInclusion() throws Exception {
        TestDto dto = new TestDto();
        dto.setName("test");
        dto.setValue(null);
        String json = objectMapper.writeValueAsString(dto);
        assertThat(json).contains("\"name\"");
        assertThat(json).doesNotContain("\"value\"");
    }

    @Test
    @DisplayName("bean 方法标注 @Primary")
    void beanIsPrimary() throws NoSuchMethodException {
        assertThat(JacksonConfig.class.getMethod("objectMapper").getAnnotation(org.springframework.context.annotation.Primary.class)).isNotNull();
    }

    static class TestDto {
        private String name;
        private String value;

        public String getName() { return name; }
        public void setName(String name) { this.name = name; }
        public String getValue() { return value; }
        public void setValue(String value) { this.value = value; }
    }
}
