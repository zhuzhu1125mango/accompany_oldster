"""订单核心链路冒烟测试：

覆盖订单状态全生命周期（待确认 -> 待服务 -> 服务中 -> 已完成）、
取消流程，以及越权操作与非法参数两类异常场景。
"""

from datetime import datetime, timedelta

import requests

from config import REQUEST_TIMEOUT

CANCEL_REASON = "冒烟测试自动取消"


def create_order(base_url, headers, first_service, **overrides):
    """以老人用户身份创建订单，支持字段级覆盖用于异常场景构造。"""
    payload = {
        "serviceId": first_service["id"],
        "appointmentTime": (datetime.now() + timedelta(days=2)).strftime("%Y-%m-%dT%H:%M:%S"),
        "patientName": "张大爷",
        "patientPhone": "13900139001",
        "notes": "接口冒烟测试订单",
    }
    payload.update(overrides)
    return requests.post(
        f"{base_url}/api/orders", json=payload, headers=headers, timeout=REQUEST_TIMEOUT
    )


class TestOrderLifecycle:

    def test_full_lifecycle(self, base_url, elderly_headers, companion_headers, first_service):
        """正向主链路：创建 -> 陪诊员接单 -> 开始服务 -> 完成服务。"""
        resp = create_order(base_url, elderly_headers, first_service)
        assert resp.status_code == 201, f"创建订单失败: {resp.text}"
        order = resp.json()
        order_id = order["id"]
        assert order["orderStatusName"] == "待确认"

        resp = requests.put(
            f"{base_url}/api/orders/{order_id}/confirm", headers=companion_headers, timeout=REQUEST_TIMEOUT
        )
        assert resp.status_code == 200
        assert resp.json()["orderStatusName"] == "待服务"

        resp = requests.put(
            f"{base_url}/api/orders/{order_id}/start", headers=companion_headers, timeout=REQUEST_TIMEOUT
        )
        assert resp.status_code == 200
        assert resp.json()["orderStatusName"] == "服务中"

        resp = requests.put(
            f"{base_url}/api/orders/{order_id}/complete", headers=companion_headers, timeout=REQUEST_TIMEOUT
        )
        assert resp.status_code == 200
        assert resp.json()["orderStatusName"] == "已完成"

    def test_owner_can_query_order_detail(self, base_url, elderly_headers, first_service):
        """下单用户可查询自己的订单详情。"""
        resp = create_order(base_url, elderly_headers, first_service)
        assert resp.status_code == 201
        order_id = resp.json()["id"]

        resp = requests.get(
            f"{base_url}/api/orders/{order_id}", headers=elderly_headers, timeout=REQUEST_TIMEOUT
        )

        assert resp.status_code == 200
        assert resp.json()["id"] == order_id

    def test_cancel_order(self, base_url, elderly_headers, first_service):
        """下单用户可取消待确认订单，状态流转为已取消。"""
        resp = create_order(base_url, elderly_headers, first_service)
        assert resp.status_code == 201
        order_id = resp.json()["id"]

        resp = requests.put(
            f"{base_url}/api/orders/{order_id}/cancel",
            json={"cancelReason": CANCEL_REASON},
            headers=elderly_headers,
            timeout=REQUEST_TIMEOUT,
        )

        assert resp.status_code == 200
        assert resp.json()["orderStatusName"] == "已取消"


class TestOrderNegativeCases:

    def test_elderly_cannot_confirm_order(self, base_url, elderly_headers, first_service):
        """越权场景：老人用户不能执行陪诊员的接单操作。"""
        resp = create_order(base_url, elderly_headers, first_service)
        assert resp.status_code == 201
        order_id = resp.json()["id"]

        resp = requests.put(
            f"{base_url}/api/orders/{order_id}/confirm", headers=elderly_headers, timeout=REQUEST_TIMEOUT
        )

        assert resp.status_code == 403

    def test_elderly_cannot_reject_order(self, base_url, elderly_headers, first_service):
        """越权场景：老人用户不能执行拒单操作。"""
        resp = create_order(base_url, elderly_headers, first_service)
        assert resp.status_code == 201
        order_id = resp.json()["id"]

        resp = requests.put(
            f"{base_url}/api/orders/{order_id}/reject", headers=elderly_headers, timeout=REQUEST_TIMEOUT
        )

        assert resp.status_code == 403

    def test_create_order_invalid_phone(self, base_url, elderly_headers, first_service):
        """参数校验：就诊人手机号格式非法时创建订单返回 400。"""
        resp = create_order(base_url, elderly_headers, first_service, patientPhone="123")

        assert resp.status_code == 400

    def test_create_order_without_auth(self, base_url, first_service):
        """未认证用户创建订单应被拒绝。"""
        resp = create_order(base_url, {}, first_service)

        assert resp.status_code in (401, 403)
