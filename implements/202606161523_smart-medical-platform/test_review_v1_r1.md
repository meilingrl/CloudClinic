# 测试审查报告（v1 r1）

## 审查结果
REJECTED

## 发现

- **[严重]** `common-lib-core/src/test/java/com/neusoft/cloudclinic/common/exception/GlobalExceptionHandlerTest.java` — 缺少对空字段错误回退路径的测试。实现中 `handleMethodArgumentNotValid` 有 `if (message.isBlank())` 分支（GlobalExceptionHandler.java:37-38），`handleConstraintViolation` 同样有空消息回退分支（GlobalExceptionHandler.java:51-52），这两个防御性分支完全未被测试覆盖。测试报告声称"字段错误为空时回退到默认消息"已覆盖，但实际测试代码中无对应用例，属于虚假覆盖声明。

- **[一般]** `common-lib-core/src/test/java/com/neusoft/cloudclinic/common/exception/GlobalExceptionHandlerTest.java` — ConstraintViolation 多违反格式的测试仅用 `contains` 验证子串存在，未验证 `; ` 分隔符。行为契约明确要求"多个用 `; ` 连接"，但 `contains` 无法区分 `"name: 不能为空; age: 必须为正数"` 与 `"name: 不能为空age: 必须为正数"`，分隔符是否正确无法得到保证。应构造有序集合（如 `LinkedHashSet`）或用 `matchesRegex` 验证完整格式。

- **[轻微]** `test_v1.md` — GlobalExceptionHandler 用例数报告为 8，实际为 9，与代码不一致。

## 修改要求

1. **GlobalExceptionHandlerTest.java** — 在 `HandleMethodArgumentNotValid` 嵌套类中新增测试：构造一个 `MethodArgumentNotValidException`，其 `BindingResult` 不含任何 `FieldError`（仅含 `ObjectError` 或为空），验证返回的 `Result.message` 等于 `ErrorCode.VALIDATION_FAILED.message()`（即"参数校验失败"），且 HTTP 状态码为 400。同理在 `HandleConstraintViolation` 嵌套类中新增测试：构造一个包含空 `Set` 的 `ConstraintViolationException`，验证回退到默认消息。

2. **GlobalExceptionHandlerTest.java** — 修改 `constraintViolationFormat` 测试：将 `Set.of(cv1, cv2)` 改为 `new LinkedHashSet<>(List.of(cv1, cv2))` 以保证顺序确定性，并将断言从 `contains` 改为 `isEqualTo("name: 不能为空; age: 必须为正数")`，从而精确验证分隔符 `; `。
