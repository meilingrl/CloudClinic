package com.neusoft.cloudclinic.gateway;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.File;
import java.io.StringReader;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.regex.Pattern;
import javax.xml.parsers.DocumentBuilderFactory;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.util.ClassUtils;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.Node;
import org.xml.sax.InputSource;

class ApiGatewayDependencyIsolationTest {

    private static final List<String> BANNED_ARTIFACT_IDS = List.of(
            "spring-boot-starter-web",
            "spring-webmvc",
            "spring-boot-starter-tomcat",
            "spring-boot-starter-data-jpa",
            "hibernate-core",
            "flyway-core",
            "mysql-connector-j",
            "knife4j-openapi3-jakarta-spring-boot-starter",
            "springdoc-openapi-starter-webmvc-ui");

    private static final List<String> BANNED_ARTIFACT_PREFIXES = List.of("tomcat-embed-");

    private static final List<String> BANNED_CLASSES = List.of(
            "org.springframework.web.servlet.DispatcherServlet",
            "org.springframework.web.servlet.config.annotation.WebMvcConfigurer",
            "org.apache.catalina.startup.Tomcat",
            "jakarta.persistence.EntityManager",
            "org.hibernate.Session",
            "org.flywaydb.core.Flyway",
            "com.mysql.cj.jdbc.Driver",
            "com.github.xiaoymin.knife4j.spring.extension.OpenApiExtensionResolver");

    @Test
    @DisplayName("api-gateway pom 不直接声明 Servlet MVC Tomcat JPA Flyway DB 依赖")
    void pomDoesNotDeclareBannedDependencies() throws Exception {
        String pom = Files.readString(Path.of("pom.xml"));
        assertThat(hasDirectDependency(pom, "common-lib")).isFalse();
        assertThat(hasDirectDependency(pom, "spring-boot-starter-web")).isFalse();
        assertThat(hasDirectDependency(pom, "spring-webmvc")).isFalse();
        assertThat(hasDirectDependency(pom, "spring-boot-starter-tomcat")).isFalse();
        assertThat(hasDirectDependency(pom, "spring-boot-starter-data-jpa")).isFalse();
        assertThat(hasDirectDependency(pom, "hibernate-core")).isFalse();
        assertThat(hasDirectDependency(pom, "flyway-core")).isFalse();
        assertThat(hasDirectDependency(pom, "mysql-connector-j")).isFalse();
        assertThat(hasDirectDependency(pom, "knife4j-openapi3-jakarta-spring-boot-starter")).isFalse();
        assertThat(hasDirectDependency(pom, "springdoc-openapi-starter-webmvc-ui")).isFalse();
        assertThat(hasDirectDependency(pom, "swagger-ui")).isTrue();
        assertThat(pom).contains("<artifactId>common-lib-core</artifactId>");
    }

    @Test
    @DisplayName("api-gateway 从 common-lib-core 子树排除 Servlet MVC Tomcat Knife4j Springdoc 和重复 Swagger UI")
    void commonLibCoreDependencyExcludesBannedTransitiveDependencies() throws Exception {
        Element commonLibCore = directDependency(modulePom(), "com.neusoft", "common-lib-core").orElseThrow();

        assertThat(exclusionsOf(commonLibCore))
                .containsExactlyInAnyOrder(
                        "org.springframework.boot:spring-boot-starter-web",
                        "org.springframework:spring-webmvc",
                        "org.springframework.boot:spring-boot-starter-tomcat",
                        "org.apache.tomcat.embed:tomcat-embed-core",
                        "org.apache.tomcat.embed:tomcat-embed-websocket",
                        "org.apache.tomcat.embed:tomcat-embed-el",
                        "com.github.xiaoymin:knife4j-openapi3-jakarta-spring-boot-starter",
                        "org.springdoc:springdoc-openapi-starter-webmvc-ui",
                        "org.webjars:swagger-ui");
    }

    @Test
    @DisplayName("api-gateway 直接声明唯一 Swagger UI WebJar 且使用父 POM 版本属性")
    void swaggerUiComesOnlyFromDirectDependencyWithParentManagedVersion() throws Exception {
        Document pom = modulePom();
        Element swaggerUi = directDependency(pom, "org.webjars", "swagger-ui").orElseThrow();
        String expectedVersion = childElements(parentPom().getDocumentElement(), "properties").stream()
                .findFirst()
                .flatMap(properties -> childText(properties, "swagger-ui.version"))
                .orElseThrow();

        assertThat(childText(swaggerUi, "version")).contains("${swagger-ui.version}");
        assertThat(expectedVersion).isEqualTo("5.32.2");

        List<String> swaggerUiArtifacts = effectiveClasspathArtifacts().stream()
                .filter(artifact -> artifact.startsWith("swagger-ui-"))
                .toList();
        assertThat(swaggerUiArtifacts).containsExactly("swagger-ui-" + expectedVersion + ".jar");
    }

    @Test
    @DisplayName("api-gateway test/runtime classpath 不包含 Servlet MVC Tomcat JPA Flyway DB 依赖")
    void testRuntimeClasspathDoesNotContainBannedDependencies() {
        List<String> classpathArtifacts = effectiveClasspathArtifacts();
        assertThat(classpathArtifacts).anyMatch(artifact -> artifact.startsWith("spring-cloud-gateway-server-webflux-"));
        assertThat(classpathArtifacts).anyMatch(artifact -> artifact.startsWith("common-lib-core-")
                || artifact.equals("classes"));
        BANNED_ARTIFACT_IDS.forEach(artifactId -> assertThat(classpathArtifacts)
                .noneMatch(artifact -> artifact.startsWith(artifactId + "-")));
        BANNED_ARTIFACT_PREFIXES.forEach(prefix -> assertThat(classpathArtifacts)
                .noneMatch(artifact -> artifact.startsWith(prefix)));
        BANNED_CLASSES.forEach(className ->
                assertThat(ClassUtils.isPresent(className, getClass().getClassLoader()))
                        .as(className + " should be absent")
                        .isFalse());
    }

    private boolean hasDirectDependency(String pom, String artifactId) {
        return Pattern.compile("<dependency>\\s*(?:(?!<exclusions>).)*<artifactId>" + artifactId + "</artifactId>",
                        Pattern.DOTALL)
                .matcher(pom)
                .find();
    }

    private List<String> effectiveClasspathArtifacts() {
        String surefireClasspath = System.getProperty("surefire.test.class.path", "");
        String classpath = surefireClasspath.isBlank()
                ? System.getProperty("java.class.path", "")
                : surefireClasspath;

        return List.of(classpath.split(Pattern.quote(File.pathSeparator))).stream()
                .filter(entry -> !entry.isBlank())
                .map(entry -> Path.of(entry).toAbsolutePath().normalize())
                .collect(java.util.stream.Collectors.toCollection(LinkedHashSet::new))
                .stream()
                .map(entry -> entry.getFileName().toString())
                .toList();
    }

    private Document modulePom() throws Exception {
        return parseXml(Files.readString(Path.of("pom.xml")));
    }

    private Document parentPom() throws Exception {
        return parseXml(Files.readString(Path.of("../pom.xml")));
    }

    private Document parseXml(String xml) throws Exception {
        DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
        factory.setFeature("http://apache.org/xml/features/disallow-doctype-decl", true);
        factory.setFeature("http://xml.org/sax/features/external-general-entities", false);
        factory.setFeature("http://xml.org/sax/features/external-parameter-entities", false);
        factory.setNamespaceAware(false);
        return factory.newDocumentBuilder().parse(new InputSource(new StringReader(xml)));
    }

    private Optional<Element> directDependency(Document pom, String groupId, String artifactId) {
        return childElements(pom.getDocumentElement(), "dependencies").stream()
                .flatMap(dependencies -> childElements(dependencies, "dependency").stream())
                .filter(dependency -> childText(dependency, "groupId").filter(groupId::equals).isPresent())
                .filter(dependency -> childText(dependency, "artifactId").filter(artifactId::equals).isPresent())
                .findFirst();
    }

    private Set<String> exclusionsOf(Element dependency) {
        Set<String> exclusions = new LinkedHashSet<>();
        childElements(dependency, "exclusions").stream()
                .flatMap(exclusionsElement -> childElements(exclusionsElement, "exclusion").stream())
                .map(exclusion -> childText(exclusion, "groupId").orElseThrow()
                        + ":"
                        + childText(exclusion, "artifactId").orElseThrow())
                .forEach(exclusions::add);
        return exclusions;
    }

    private List<Element> childElements(Element parent, String tagName) {
        return java.util.stream.IntStream.range(0, parent.getChildNodes().getLength())
                .mapToObj(parent.getChildNodes()::item)
                .filter(node -> node.getNodeType() == Node.ELEMENT_NODE)
                .map(Element.class::cast)
                .filter(element -> element.getTagName().equals(tagName))
                .toList();
    }

    private Optional<String> childText(Element parent, String tagName) {
        return childElements(parent, tagName).stream()
                .findFirst()
                .map(Element::getTextContent)
                .map(String::trim);
    }
}
