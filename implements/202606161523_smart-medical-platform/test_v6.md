# 测试报告（v6）

## 概述
基于详细设计 v6 与实现报告 v6，本轮补强 `catalog-service` 员工/医生账号绑定的返回时序契约测试，重点验证 `createStaff/createDoctor/updateStaff/updateDoctor` 在返回前已反映最终 `accountBindingStatus` 与 `bindingFailureReason`。

## 输入

- 详细设计：`/root/work/implements/202606161523_smart-medical-platform/detail_v6.md`
- 实现报告：`/root/work/implements/202606161523_smart-medical-platform/code_v6.md`
- 项目根目录：`/root/work`

## 测试编写范围

修订测试文件：

- `backend-services/catalog-service/src/test/java/com/neusoft/cloudclinic/catalog/application/StaffApplicationServiceTest.java`

## 覆盖契约

- `createStaff` 绑定成功时，`AuthServiceClient.bindAccountRoles(...)` 被调用后，返回的 `StaffResponse` 已包含 `authAccountId`、`accountBindingStatus=BOUND`，且 `bindingFailureReason` 为空。
- `createStaff` 下游不可用时，返回的 `StaffResponse` 已包含 `accountBindingStatus=AUTH_TIMEOUT_RETRYABLE`，且 `bindingFailureReason` 非空。
- `createDoctor` 绑定成功时，`bindAccountRoles(...)` 使用正确的 `staffId/departmentId/profileId` 参数，且保存后的 `StaffProfile` 已同步写入 `authAccountId=9001`、`accountBindingStatus=BOUND`、`bindingFailureReason=null`。
- `updateStaff` 继续覆盖绑定成功与下游不可用的返回状态契约。
- `updateDoctor` 继续覆盖绑定成功、账号冲突、角色校验失败和下游不可用路径。

## 设计偏差处理

无偏差。

## 运行结果

本轮仅编写/修订测试文件，未执行验证命令。
