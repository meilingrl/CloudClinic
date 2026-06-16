# 实现计划

任务描述：在 `/root/work/medicalhealth` 中实现东软智慧云脑诊疗平台，覆盖 Spring Boot 3 后端、Vue 3 前端、统一认证、门诊主流程、AI 辅助节点、支付发药、病历病案和可演示联调闭环。
项目根目录：/root/work/medicalhealth

---

## R1 NEW 项目基础工程与统一运行骨架
任务：初始化前后端分离工程骨架，在 `/root/work/medicalhealth/backend` 创建 Spring Boot 3 后端基础项目，在 `/root/work/medicalhealth/frontend` 创建 Vue 3 + TypeScript 前端基础项目，并补充根目录运行说明与基础配置。
选择理由：当前项目根目录为空，后续所有业务模块、状态机、AI 服务封装、接口文档和前后端联调都依赖稳定的工程骨架、统一响应、异常处理、JWT/CORS 预留、路由状态管理和本地运行脚本。先完成可启动的基础工程可以降低后续迭代风险。
上下文：需求要求后端使用 Spring Boot 3、Spring MVC、Spring Data JPA、MySQL、Validation、Lombok、Knife4j、JWT、统一响应、全局异常和跨域配置；前端使用 Vue 3、TypeScript、Vite、Element Plus、Axios、Vue Router、Pinia，并配置开发代理和登录态基础结构。项目应最终支持 `mvn spring-boot:run` 与 `npm run dev` 启动。
