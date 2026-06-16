请基于 `/root/work/TODO/todo1.md` 的待办事项，迭代更新 `/root/work/docs/1_requirements.md`。

现有需求文档基线：`/root/work/docs/1_requirements.md`
本轮待办输入：`/root/work/TODO/todo1.md`

本轮待办包含：

- 拓展功能必须全部实现
- 把 HTTP API 改成 Spring AI

请在忠实保留现有需求文档主体、项目定位和已澄清业务范围的前提下，吸收上述待办：

1. 将原先“拓展任务可选 / 能力较强小组可做”的定位调整为本项目必须全部实现的交付范围，并同步更新相关范围边界、交付成果、答辩要求和非功能要求中的表述，避免继续保留“可选”“不强制”“按周期裁剪”的旧结论。
2. 将 AI 集成方式从“后端通过 HTTP API 调用 AI 能力 / 大模型接口”调整为使用 Spring AI 作为后端 AI 集成框架。需求文档应明确 Spring Boot 3 后端通过 Spring AI 封装大模型调用、Prompt 模板、RAG/向量检索和流式输出等能力；不再把裸 HTTP API 作为主要集成方式。若需要保留降级或替换能力，应表达为 Spring AI 适配的模型提供商可替换或可模拟，而不是直接要求业务层调用外部 HTTP API。

输出应是一份可直接作为 `/root/work/docs/1_requirements.md` 新版本的完整需求澄清文档。
