# 任务指令（v1）

## 动作
NEW

## 任务描述
在 `/root/work/medicalhealth` 中创建基础 Python 源码包与测试，优先实现 MedicalHealth 的核心身份领域模型：

- 创建 `medicalhealth/` 包及必要的 `__init__.py`。
- 实现用户角色、账号状态、患者状态、医生资质状态等枚举。
- 实现 `User`、`Patient`、`Doctor` 3 个核心实体，字段以 `docs/2_design.md` 与 `docs/3_technical_design.md` 中的核心领域模型和数据表为依据。
- 为实体提供基础校验，至少覆盖必填字段、角色边界、患者/医生与 user_id 的关联、医生执业编号/资质状态等。
- 为敏感字段提供脱敏或安全导出能力，避免完整手机号、邮箱、姓名、执业编号等直接出现在普通展示结构中。
- 增加聚焦单元测试，验证枚举值、实体创建、非法状态/角色拒绝、脱敏导出行为。
- 更新或调整现有测试，使项目允许新增生产源码文件，同时继续保留设计文档验收。

## 选择理由
身份主体是所有后续模块的基础依赖。认证授权、患者健康档案、医生排班、预约问诊、电子病历、处方审核、随访通知和审计都需要稳定的用户、患者、医生身份边界。当前项目根目录只有设计文档和文档测试，尚未实现任何源码，因此第一轮应先建立包结构与最小核心领域模型。

## 任务上下文
业务设计中的核心约束：

- 用户角色包含患者、医生、运营管理员、系统管理员。
- 患者只能访问本人及被授权家庭成员数据。
- 医生只能访问与本人接诊或被分派任务相关的患者资料。
- 运营管理员和系统管理员必须遵循最小权限，敏感字段默认脱敏。
- 患者健康档案、电子病历、处方、附件和审计日志为高敏感数据。

核心领域模型字段参考：

- `User`：id、phone、email、password_hash、role、status、last_login_at；状态 active、locked、disabled。
- `Patient`：id、user_id、name、gender、birth_date、id_verified、emergency_contact；状态 draft、verified、archived。
- `Doctor`：id、user_id、name、department、title、license_no、verification_status；状态 pending、verified、suspended。

技术设计中的数据表字段参考：

- `users`：phone、email、password_hash、role、status、mfa_enabled、last_login_at；敏感字段包括 phone、email、password_hash。
- `patients`：user_id、name、gender、birth_date、id_card_hash、id_verified、emergency_contact；敏感字段包括 name、birth_date、id_card_hash、emergency_contact。
- `doctors`：user_id、name、department_id、title、license_no、verification_status；敏感字段包括 name、license_no。

## 已有代码上下文
当前项目已有文件：

- `docs/2_design.md`：业务设计文档，已定义角色权限、业务模块、核心领域模型、状态流转、安全合规和验收标准。
- `docs/3_technical_design.md`：技术设计文档，已定义架构、模块划分、数据表、API、错误处理、安全、测试、部署运维。
- `tests/test_design_docs.py`：现有测试只验证设计文档存在和内容，并且当前限制生产文件只能是两个 docs 文件。实现源码时需要同步调整该限制，避免新增 `medicalhealth/` 源码后测试失败。
