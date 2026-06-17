# R22 任务：完整前端页面

从 `plan.md` 的 `R22 NEW 完整前端页面` 继续，创建 `frontend/` Vue 3 前端工程，覆盖患者、医生、医技、处置、药房、收费员和管理端工作台。

## 范围

- Vue 3 + TypeScript + Vite + Element Plus + Pinia + Vue Router + Axios。
- 登录和角色切换基础界面。
- 各角色业务工作台：患者预问诊/挂号/缴费/通知；医生候诊/VisitCase/诊断/医嘱/处方/病历；医技检查检验/AI 初报/最终结果；处置任务/执行记录/闭合；药房待发药/配药/发药/退药；收费单/支付/退款/发票/日结；管理基础资料/AI 排班/知识库/运维事件。
- API client 保留真实网关路径，后端不可用时允许 mock fallback。
- WebSocket `/ws/notifications`、游标补拉、已读。
- AI 流式会话和 mock 降级展示。
- 更新计划、执行验证、提交并推送。
