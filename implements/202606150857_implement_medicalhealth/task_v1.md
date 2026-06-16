# 任务指令（v1）

## 动作
NEW

## 任务描述
初始化项目基础工程与统一运行骨架：

1. 在 `/root/work/medicalhealth/backend` 创建 Spring Boot 3 后端 Maven 项目，包名建议为 `com.neusoft.cloudclinic`，至少包含 Spring Web、Spring Data JPA、Validation、MySQL Driver、Lombok、Knife4j OpenAPI3 Jakarta、JWT 相关依赖。
2. 后端补齐基础目录和可编译代码：启动类、`application.yml`、统一响应 `Result<T>`、分页结构、全局异常处理、基础业务异常、CORS 配置、Knife4j/OpenAPI 配置、JWT 配置占位、当前用户上下文占位。
3. 后端预留模块化单体包结构：`common`、`auth`、`catalog`、`patient`、`registration`、`consultation`、`visit`、`order`、`treatment`、`payment`、`refund`、`medicaltech`、`prescription`、`pharmacy`、`medicalrecord`、`archive`、`ai`、`quality`。
4. 在 `/root/work/medicalhealth/frontend` 创建 Vue 3 + TypeScript + Vite 前端项目，安装并配置 Element Plus、Axios、Vue Router、Pinia。
5. 前端补齐基础代码：路由、Pinia 登录态 store、Axios 实例及拦截器、Element Plus 注册、基础布局、登录页占位、角色工作台占位、开发代理配置。
6. 在项目根目录补充 `README.md`，说明后端和前端本地启动命令、端口、环境变量或配置项。
7. 保证后端 `mvn test` 或至少 `mvn -q -DskipTests package` 可通过，前端 `npm run build` 或 `npm run type-check` 可通过。若当前环境缺少外部服务，使用 dev profile 和占位配置保证不连接真实 MySQL 也能完成编译。

## 选择理由
项目根目录当前为空，必须先建立可运行、可扩展、可联调的前后端基础工程。统一响应、异常处理、API 文档、CORS、JWT 上下文、Axios、路由和状态管理是后续患者、医生、医技、药房、管理端、AI 能力与支付状态流转的共同依赖。

## 任务上下文
需求要求实现基于 Spring Boot 3 + Vue 3 的前后端分离智能诊疗教学平台。后端采用 Spring MVC、Spring Data JPA、MySQL、JWT、Knife4j、统一响应、全局异常、跨域配置和模块化单体。前端采用 Vue 3、TypeScript、Vite、Element Plus、Axios、Vue Router、Pinia。AI 能力需要后端独立 Service 封装，后续可接入真实大模型或模拟服务。当前轮次只实现工程骨架和基础设施，不实现具体门诊业务闭环。

## 已有代码上下文
`/root/work/medicalhealth` 目前为空目录，没有现成的后端、前端或构建配置。相关需求和设计文档位于 `/root/work/docs/1_requirements.md`、`/root/work/docs/2_design.md`、`/root/work/docs/3_technical_design.md`，其中技术方案建议后端包结构为 `com.neusoft.cloudclinic` 下按 `common`、`auth`、`catalog`、`patient`、`registration`、`consultation`、`visit`、`order`、`treatment`、`payment`、`refund`、`medicaltech`、`prescription`、`pharmacy`、`medicalrecord`、`archive`、`ai`、`quality` 分包组织。
