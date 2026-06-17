# 审议式实现任务：R20 影像AI、医技AI报告、AI排班补齐

## 用户目标

继续使用审议式通用流程 skills，把项目推进到交付完整项目。每完成一个轮次都必须提交并推送。子 agent 只能调用 `gpt-5.5`。

## 当前状态

- R8-R19 已完成并推送，最近一轮 R19 提交：`8d58bba feat: complete refund settlement returns`
- R19 审查记录已推送：`fd406d0 docs: record refund settlement approval`

## 本轮入口

从 `implements/202606161523_smart-medical-platform/plan.md` 的 `R20 NEW 影像AI、医技AI报告、AI排班补齐` 开始。

R20 计划摘要：

- 在 `ai-service` 和 `medical-tech-service` 补齐：
  - `EXAMINATION_REPORT_ASSIST`
  - `LAB_REPORT_ASSIST`
  - `IMAGE_ANALYSIS`
- 在 `catalog-service` 补齐 AI 排班草案生成和应用
- 第三阶段能力，影像 AI 分析和 AI 排班是完整交付必做

## 必读资料

- `docs/1_requirements.md`
- `docs/2_design.md`
- `docs/3_technical_design.md`
- `implements/202606161523_smart-medical-platform/plan.md`
- R6 catalog-service：`task_v6.md`、`detail_v6.md`、`code_v6.md`
- R12 medical-tech-service：`task_v12.md`、`detail_v12.md`、`code_v12.md`
- R17 ai-service：`task_v17.md`、`detail_v17.md`、`code_v17.md`

## 执行要求

1. 新增 `implements/202606161523_smart-medical-platform/task_v20.md`、`detail_v20.md`、`code_v20.md`、`test_v20.md`、`verify_v20.md`。
2. 补齐 R20 所需代码和测试，保持既有各服务架构和接口风格。
3. `ai-service` 至少实现：
   - `EXAMINATION_REPORT_ASSIST`
   - `LAB_REPORT_ASSIST`
   - `IMAGE_ANALYSIS`
   - 三类场景的 request/response DTO、prompt template、mock/degraded 结果、AI 调用记录
4. `medical-tech-service` 至少实现：
   - 请求 AI 初步检查/检验报告
   - 保存 AI 初步报告快照
   - 人工复核后进入最终报告流程
   - AI 初步报告不直接改变任务最终完成状态
5. `catalog-service` 至少实现：
   - AI 排班草案生成入口
   - 排班草案保存与查询
   - 应用草案为正式排班，遵守医生+科室+日期+时段唯一约束
   - 草案应用写入 Outbox 或操作审计
6. 不要把 R21 的完整知识库管理提前混入本轮；R20 只需要使用已有 mock/RAG metadata 边界。
7. 至少覆盖以下行为测试：
   - ai-service 三类新增场景生成稳定 mock/degraded 结果
   - medical-tech-service AI 初步报告保存与人工复核
   - catalog-service AI 排班草案生成、查询、应用、唯一约束冲突
   - 相关 service token guard / 用户权限边界（按服务既有模式）
8. 更新 `plan.md`，追加或修正 `R20 PASSED` 状态摘要，确保后续 agent 能从 R21 继续。
9. 运行必要验证，至少包括：
   - `mvn -pl ai-service,medical-tech-service,catalog-service -am test -DskipITs`
   - 如改动网关，覆盖网关相关测试
10. 提交并推送，提交信息符合规范。
11. 不提交 `target/` 等构建产物，不回退其他已有改动。

## 输出要求

将执行结果摘要写入指定 `output_vN.md`，包含完成轮次、关键变更、验证结果、提交哈希与推送状态、下一轮入口。
