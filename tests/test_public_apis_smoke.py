"""公开接口与鉴权冒烟测试：服务、服务类型、医院列表及订单接口的访问控制。"""

import requests

from config import REQUEST_TIMEOUT


class TestPublicApis:

    def test_get_services(self, base_url):
        """服务列表可匿名访问，且初始化数据不为空。"""
        resp = requests.get(f"{base_url}/api/services", timeout=REQUEST_TIMEOUT)

        assert resp.status_code == 200
        services = resp.json()
        assert isinstance(services, list) and services
        assert "name" in services[0]

    def test_get_service_types(self, base_url):
        """服务类型列表可匿名访问。"""
        resp = requests.get(f"{base_url}/api/service-types", timeout=REQUEST_TIMEOUT)

        assert resp.status_code == 200
        assert isinstance(resp.json(), list)

    def test_get_hospitals(self, base_url):
        """医院列表可匿名访问，且初始化数据不为空。"""
        resp = requests.get(f"{base_url}/api/hospitals", timeout=REQUEST_TIMEOUT)

        assert resp.status_code == 200
        hospitals = resp.json()
        assert isinstance(hospitals, list) and hospitals

    def test_get_hospital_by_id(self, base_url):
        """可按 ID 查询医院详情。"""
        resp = requests.get(f"{base_url}/api/hospitals", timeout=REQUEST_TIMEOUT)
        assert resp.status_code == 200
        hospital_id = resp.json()[0]["id"]

        resp = requests.get(f"{base_url}/api/hospitals/{hospital_id}", timeout=REQUEST_TIMEOUT)

        assert resp.status_code == 200
        assert resp.json()["id"] == hospital_id


class TestAccessControl:

    def test_orders_require_auth(self, base_url):
        """订单接口受保护，未认证访问应被拒绝。"""
        resp = requests.get(f"{base_url}/api/orders", timeout=REQUEST_TIMEOUT)

        assert resp.status_code in (401, 403)

    def test_invalid_token_rejected(self, base_url):
        """无效 Token 访问受保护接口应被拒绝。"""
        resp = requests.get(
            f"{base_url}/api/orders",
            headers={"Authorization": "Bearer invalid-token"},
            timeout=REQUEST_TIMEOUT,
        )

        assert resp.status_code in (401, 403)
