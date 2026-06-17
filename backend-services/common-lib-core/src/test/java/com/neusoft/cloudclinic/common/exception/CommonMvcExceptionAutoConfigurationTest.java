package com.neusoft.cloudclinic.common.exception;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.boot.autoconfigure.AutoConfigurations;
import org.springframework.boot.test.context.runner.ApplicationContextRunner;

class CommonMvcExceptionAutoConfigurationTest {

    private final ApplicationContextRunner contextRunner = new ApplicationContextRunner()
            .withConfiguration(AutoConfigurations.of(CommonMvcExceptionAutoConfiguration.class));

    @Test
    @DisplayName("非 Servlet MVC 上下文中不创建 GlobalExceptionHandler")
    void doesNotCreateGlobalExceptionHandlerWithoutServletMvc() {
        contextRunner.run(context -> assertThat(context).doesNotHaveBean(GlobalExceptionHandler.class));
    }
}
