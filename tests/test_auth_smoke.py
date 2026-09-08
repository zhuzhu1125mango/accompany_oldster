"""认证模块冒烟测试：登录成功/失败场景、个人信息接口鉴权。"""

import requests

import pytest

from config import ACCOUNTS, REQUEST_TIMEOUT


class TestLogin:

    @pytest.mark.parametrize(
        "role",
        ["elderly", "companion", "admin"],
        ids=["老人用户", "陪诊员", "管理员"],
    )
    def test_login_success(self, base_url, role):
        """各角色使用正确账号密码登录成功，返回用户信息并下发 JWT Cookie。"""
        username, password, role_name = ACCOUNTS[role]
        resp = requests.post(
            f"{base_url}/api/auth/login",
            json={"username": username, "password": password, "role": role_name},
            timeout=REQUEST_TIMEOUT,
        )

        assert resp.status_code == 200
        body = resp.json()
        assert body["user"]["username"] == username
        assert body["user"]["role"] == role_name
        assert resp.cookies.get("JWT-TOKEN"), "登录成功应下发 JWT-TOKEN Cookie"

    def test_login_wrong_password(self, base_url):
        """密码错误登录失败，返回 401。"""
        username, _, role_name = ACCOUNTS["elderly"]
        resp = requests.post(
            f"{base_url}/api/auth/login",
            json={"username": username, "password": "wrong-password", "role": role_name},
            timeout=REQUEST_TIMEOUT,
        )

        assert resp.status_code == 401
        assert "error" in resp.json()

    def test_login_missing_role(self, base_url):
        """缺少角色参数触发参数校验，返回 400。"""
        username, password, _ = ACCOUNTS["elderly"]
        resp = requests.post(
            f"{base_url}/api/auth/login",
            json={"username": username, "password": password},
            timeout=REQUEST_TIMEOUT,
        )

        assert resp.status_code == 400


class TestProfile:

    def test_profile_requires_auth(self, base_url):
        """未携带凭证访问个人信息接口应被拒绝。"""
        resp = requests.get(f"{base_url}/api/auth/profile", timeout=REQUEST_TIMEOUT)

        assert resp.status_code in (401, 403)

    def test_profile_with_token(self, base_url, elderly_headers):
        """携带有效 Token 可获取个人信息，且身份与登录账号一致。"""
        resp = requests.get(
            f"{base_url}/api/auth/profile", headers=elderly_headers, timeout=REQUEST_TIMEOUT
        )

        assert resp.status_code == 200
        assert resp.json()["username"] == ACCOUNTS["elderly"][0]
