# 设计审查报告（v5 r6）

## 审查结果
APPROVED

## 发现

- **[轻微]** — `/doc.html` 的具体 UI 静态资源来源仍留给实现阶段选择。当前设计已经限定不得引入 Knife4j WebMVC starter，并允许使用 WebFlux 兼容 UI 或 classpath 静态资源，因此不影响本轮编码可行性。
