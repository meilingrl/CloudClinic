package com.neusoft.cloudclinic.common.security;

import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.util.List;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.FactoryBean;
import org.springframework.util.ClassUtils;

public final class CurrentUserWebMvcConfigurerFactoryBean implements FactoryBean<Object> {

    private static final String WEB_MVC_CONFIGURER_CLASS_NAME =
            "org.springframework.web.servlet.config.annotation.WebMvcConfigurer";

    private final CurrentUserArgumentResolver resolver;
    private final ObjectProvider<CurrentUserArgumentResolver> resolverProvider;
    private final Class<?> webMvcConfigurerType;
    private final Object proxy;

    public CurrentUserWebMvcConfigurerFactoryBean(CurrentUserArgumentResolver resolver) {
        this.resolver = resolver;
        this.resolverProvider = null;
        this.webMvcConfigurerType = resolveType(WEB_MVC_CONFIGURER_CLASS_NAME);
        this.proxy = createProxy();
    }

    CurrentUserWebMvcConfigurerFactoryBean(CurrentUserArgumentResolver resolver, String webMvcConfigurerClassName) {
        this.resolver = resolver;
        this.resolverProvider = null;
        this.webMvcConfigurerType = resolveType(webMvcConfigurerClassName);
        this.proxy = createProxy();
    }

    CurrentUserWebMvcConfigurerFactoryBean(ObjectProvider<CurrentUserArgumentResolver> resolverProvider,
            String webMvcConfigurerClassName) {
        this.resolver = null;
        this.resolverProvider = resolverProvider;
        this.webMvcConfigurerType = resolveType(webMvcConfigurerClassName);
        this.proxy = createProxy();
    }

    private Class<?> resolveType(String webMvcConfigurerClassName) {
        try {
            return ClassUtils.forName(webMvcConfigurerClassName, getClass().getClassLoader());
        } catch (ClassNotFoundException ex) {
            throw new IllegalStateException("Spring MVC WebMvcConfigurer class is not available", ex);
        }
    }

    private Object createProxy() {
        return Proxy.newProxyInstance(
                webMvcConfigurerType.getClassLoader(),
                new Class<?>[] {webMvcConfigurerType},
                new CurrentUserWebMvcConfigurerInvocationHandler());
    }

    @Override
    public Object getObject() {
        return proxy;
    }

    @Override
    public Class<?> getObjectType() {
        return webMvcConfigurerType;
    }

    @Override
    public boolean isSingleton() {
        return true;
    }

    private final class CurrentUserWebMvcConfigurerInvocationHandler implements InvocationHandler {

        @Override
        public Object invoke(Object proxy, Method method, Object[] args) {
            if (method.getDeclaringClass().equals(Object.class)) {
                return invokeObjectMethod(proxy, method, args);
            }
            if ("addArgumentResolvers".equals(method.getName())
                    && args != null
                    && args.length == 1
                    && args[0] instanceof List<?> resolvers) {
                @SuppressWarnings("unchecked")
                List<Object> mutableResolvers = (List<Object>) resolvers;
                mutableResolvers.add(currentResolver());
                return null;
            }
            return defaultValue(method.getReturnType());
        }

        private Object invokeObjectMethod(Object proxy, Method method, Object[] args) {
            return switch (method.getName()) {
                case "toString" -> "CurrentUserWebMvcConfigurerProxy";
                case "hashCode" -> System.identityHashCode(proxy);
                case "equals" -> proxy == args[0];
                default -> null;
            };
        }

        private Object defaultValue(Class<?> returnType) {
            if (Void.TYPE.equals(returnType)) {
                return null;
            }
            if (!returnType.isPrimitive()) {
                return null;
            }
            if (Boolean.TYPE.equals(returnType)) {
                return false;
            }
            if (Character.TYPE.equals(returnType)) {
                return '\0';
            }
            if (Byte.TYPE.equals(returnType)) {
                return (byte) 0;
            }
            if (Short.TYPE.equals(returnType)) {
                return (short) 0;
            }
            if (Integer.TYPE.equals(returnType)) {
                return 0;
            }
            if (Long.TYPE.equals(returnType)) {
                return 0L;
            }
            if (Float.TYPE.equals(returnType)) {
                return 0F;
            }
            if (Double.TYPE.equals(returnType)) {
                return 0D;
            }
            return null;
        }

        private CurrentUserArgumentResolver currentResolver() {
            if (resolver != null) {
                return resolver;
            }
            return resolverProvider.getObject();
        }
    }
}
