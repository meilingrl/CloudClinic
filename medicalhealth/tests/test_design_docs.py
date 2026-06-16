from pathlib import Path
import unittest


PROJECT_ROOT = Path(__file__).resolve().parents[1]
BUSINESS_DOC = PROJECT_ROOT / "docs" / "2_design.md"
TECHNICAL_DOC = PROJECT_ROOT / "docs" / "3_technical_design.md"
ALLOWED_PRODUCTION_FILES = {
    Path("docs/2_design.md"),
    Path("docs/3_technical_design.md"),
}


def read_doc(test_case: unittest.TestCase, path: Path) -> str:
    test_case.assertTrue(path.exists(), f"{path} should exist")
    content = path.read_text(encoding="utf-8")
    test_case.assertTrue(content.strip(), f"{path} should not be empty")
    return content


def assert_contains_all(test_case: unittest.TestCase, content: str, expected: list[str]) -> None:
    missing = [item for item in expected if item not in content]
    test_case.assertFalse(missing, "missing expected content: " + ", ".join(missing))


class DesignDocumentTests(unittest.TestCase):
    def test_project_contains_only_design_document_deliverables(self) -> None:
        production_files = {
            path.relative_to(PROJECT_ROOT)
            for path in PROJECT_ROOT.rglob("*")
            if path.is_file()
            and "__pycache__" not in path.parts
            and path.relative_to(PROJECT_ROOT).parts[0] != "tests"
        }

        self.assertEqual(ALLOWED_PRODUCTION_FILES, production_files)

    def test_business_design_document_structure_and_role_contracts(self) -> None:
        content = read_doc(self, BUSINESS_DOC)

        self.assertTrue(content.startswith("# MedicalHealth 设计说明"))
        assert_contains_all(
            self,
            content,
            [
                "## 1. 背景与目标",
                "## 2. 用户角色与权限边界",
                "## 3. 业务模块设计",
                "## 4. 核心领域模型",
                "## 5. 关键业务流程",
                "## 6. 页面与交互边界",
                "## 7. 数据流与状态流转",
                "## 8. 安全、隐私与合规要求",
                "## 9. 非功能性要求",
                "## 10. 验收标准",
                "## 11. 待确认事项",
                "患者",
                "医生",
                "运营管理员",
                "系统管理员",
                "权限边界",
            ],
        )

    def test_business_design_document_covers_required_modules_and_flows(self) -> None:
        content = read_doc(self, BUSINESS_DOC)

        assert_contains_all(
            self,
            content,
            [
                "身份认证",
                "患者健康档案",
                "预约问诊",
                "电子病历",
                "处方与医嘱",
                "随访计划",
                "通知中心",
                "后台运营",
                "审计合规",
                "注册登录",
                "预约",
                "问诊",
                "病历归档",
                "处方审核",
                "随访提醒",
            ],
        )

    def test_business_design_document_defines_domain_entities_and_states(self) -> None:
        content = read_doc(self, BUSINESS_DOC)

        assert_contains_all(
            self,
            content,
            [
                "User",
                "Patient",
                "Doctor",
                "HealthProfile",
                "Appointment",
                "Consultation",
                "MedicalRecord",
                "Prescription",
                "FollowUpPlan",
                "Notification",
                "AuditLog",
                "状态枚举",
                "pending",
                "confirmed",
                "archived",
                "approved",
            ],
        )

    def test_business_design_document_treats_privacy_as_a_first_class_constraint(self) -> None:
        content = read_doc(self, BUSINESS_DOC)

        assert_contains_all(
            self,
            content,
            [
                "隐私保护",
                "权限边界",
                "审计追踪",
                "数据加密",
                "日志脱敏",
                "最小权限",
                "敏感数据",
                "授权撤回",
            ],
        )

    def test_technical_design_document_structure_and_architecture_contracts(self) -> None:
        content = read_doc(self, TECHNICAL_DOC)

        self.assertTrue(content.startswith("# MedicalHealth 技术设计说明"))
        assert_contains_all(
            self,
            content,
            [
                "## 1. 技术目标与约束",
                "## 2. 总体架构",
                "## 3. 服务与模块划分",
                "## 4. 数据模型与存储设计",
                "## 5. API 设计",
                "## 6. 核心数据流",
                "## 7. 安全与隐私保护",
                "## 8. 错误处理与审计",
                "## 9. 测试策略",
                "## 10. 部署与运维",
                "## 11. 可观测性",
                "## 12. 风险与演进计划",
                "Web 前端",
                "后端 API",
                "关系型数据库",
                "缓存",
                "对象存储",
                "消息队列",
                "通知服务",
            ],
        )

    def test_technical_design_document_defines_required_storage_tables(self) -> None:
        content = read_doc(self, TECHNICAL_DOC)

        assert_contains_all(
            self,
            content,
            [
                "users",
                "patients",
                "doctors",
                "appointments",
                "consultations",
                "medical_records",
                "prescriptions",
                "follow_up_plans",
                "notifications",
                "audit_logs",
                "主键",
                "索引",
                "敏感字段",
                "留存策略",
            ],
        )

    def test_technical_design_document_api_contracts_include_methods_paths_auth_and_errors(self) -> None:
        content = read_doc(self, TECHNICAL_DOC)

        assert_contains_all(
            self,
            content,
            [
                "POST",
                "GET",
                "PATCH",
                "/api/v1/auth/register",
                "/api/v1/appointments",
                "/api/v1/consultations",
                "/api/v1/medical-records",
                "/api/v1/prescriptions",
                "/api/v1/follow-up-plans",
                "/api/v1/notifications",
                "/api/v1/admin/audit-logs",
                "权限",
                "AUTH_UNAUTHORIZED",
                "AUTH_FORBIDDEN",
                "VALIDATION_FAILED",
                "APPOINTMENT_SLOT_UNAVAILABLE",
            ],
        )

    def test_technical_design_document_covers_security_testing_and_operations(self) -> None:
        content = read_doc(self, TECHNICAL_DOC)

        assert_contains_all(
            self,
            content,
            [
                "认证授权",
                "敏感数据加密",
                "最小权限",
                "审计",
                "日志脱敏",
                "备份恢复",
                "单元测试",
                "接口测试",
                "集成测试",
                "端到端测试",
                "安全测试",
                "性能测试",
                "数据迁移验证",
                "环境划分",
                "配置管理",
                "迁移发布",
                "回滚",
                "健康检查",
            ],
        )


if __name__ == "__main__":
    unittest.main()
