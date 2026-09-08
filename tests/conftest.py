"""pytest fixtures：按角色登录并缓存 Token，提供认证请求头。"""

import requests
import pytest

from config import ACCOUNTS, BASE_URL, REQUEST_TIMEOUT

# 会话级 Token 缓存，避免重复登录触发登录接口限流（login-max-requests）
_token_cache = {}


def login(role: str) -> str:
    """登录指定角色，返回 JWT Token（来自登录响应的 JWT-TOKEN Cookie）。"""
    if role in _token_cache:
        return _token_cache[role]

    username, password, role_name = ACCOUNTS[role]
    resp = requests.post(
        f"{BASE_URL}/api/auth/login",
        json={"username": username, "password": password, "role": role_name},
        timeout=REQUEST_TIMEOUT,
    )
    assert resp.status_code == 200, f"测试账号 {username} 登录失败: {resp.status_code} {resp.text}"

    token = resp.cookies.get("JWT-TOKEN")
    assert token, "登录响应未返回 JWT-TOKEN Cookie"

    _token_cache[role] = token
    return token


def auth_headers(role: str) -> dict:
    return {"Authorization": f"Bearer {login(role)}"}


@pytest.fixture(scope="session")
def base_url():
    return BASE_URL


@pytest.fixture(scope="session")
def elderly_headers():
    return auth_headers("elderly")


@pytest.fixture(scope="session")
def companion_headers():
    return auth_headers("companion")


@pytest.fixture(scope="session")
def admin_headers():
    return auth_headers("admin")


@pytest.fixture(scope="session")
def first_service(base_url):
    """返回初始化数据中的第一个服务，作为下单依据。"""
    resp = requests.get(f"{base_url}/api/services", timeout=REQUEST_TIMEOUT)
    resp.raise_for_status()
    services = resp.json()
    assert services, "服务列表为空，请确认后端初始化数据已完成"
    return services[0]
