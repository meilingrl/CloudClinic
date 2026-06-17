package com.neusoft.cloudclinic.common.security;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class CurrentUserWebMvcConfigurerFactoryBeanTest {

    @Test
    @DisplayName("getObjectType 返回运行期解析到的 MVC 配置器接口类型")
    void objectTypeReturnsConfigurerInterface() {
        CurrentUserWebMvcConfigurerFactoryBean factoryBean = factoryBean();
        assertThat(factoryBean.getObjectType()).isEqualTo(TestWebMvcConfigurer.class);
    }

    @Test
    @DisplayName("getObject 返回单例代理")
    void objectIsSingletonProxy() {
        CurrentUserWebMvcConfigurerFactoryBean factoryBean = factoryBean();
        assertThat(factoryBean.isSingleton()).isTrue();
        assertThat(factoryBean.getObject()).isSameAs(factoryBean.getObject());
        assertThat(TestWebMvcConfigurer.class.isInstance(factoryBean.getObject())).isTrue();
    }

    @Test
    @DisplayName("addArgumentResolvers 委托注册 CurrentUserArgumentResolver")
    void addArgumentResolversAddsResolver() {
        CurrentUserArgumentResolver resolver = resolver();
        CurrentUserWebMvcConfigurerFactoryBean factoryBean = new CurrentUserWebMvcConfigurerFactoryBean(
                resolver, TestWebMvcConfigurer.class.getName());
        TestWebMvcConfigurer configurer = (TestWebMvcConfigurer) factoryBean.getObject();
        List<Object> resolvers = new ArrayList<>();

        configurer.addArgumentResolvers(resolvers);

        assertThat(resolvers).containsExactly(resolver);
    }

    @Test
    @DisplayName("代理处理 Object 方法与默认返回值")
    void proxyHandlesObjectMethodsAndDefaults() {
        TestWebMvcConfigurer configurer = (TestWebMvcConfigurer) factoryBean().getObject();
        assertThat(configurer.toString()).isEqualTo("CurrentUserWebMvcConfigurerProxy");
        assertThat(configurer.equals(configurer)).isTrue();
        assertThat(configurer.hashCode()).isNotZero();
        assertThat(configurer.integerValue()).isZero();
        assertThat(configurer.enabled()).isFalse();
        assertThat(configurer.name()).isNull();
    }

    private CurrentUserWebMvcConfigurerFactoryBean factoryBean() {
        return new CurrentUserWebMvcConfigurerFactoryBean(resolver(), TestWebMvcConfigurer.class.getName());
    }

    private CurrentUserArgumentResolver resolver() {
        JwtProperties properties = new JwtProperties();
        properties.setSigningSecret("default-dev-secret-key-at-least-256-bits-long-for-hmac-sha256");
        return new CurrentUserArgumentResolver(new JwtTokenProvider(properties));
    }

    interface TestWebMvcConfigurer {
        void addArgumentResolvers(List<?> resolvers);

        int integerValue();

        boolean enabled();

        String name();
    }
}
