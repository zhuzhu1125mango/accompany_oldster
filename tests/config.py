"""冒烟测试全局配置：目标地址与测试账号。

测试账号来自 TestUserDataInitializer（app.init.test-users.enabled=true 时自动初始化）。
"""

import os

# 被测后端地址，CI 或远程环境通过环境变量覆盖
BASE_URL = os.getenv("SMOKE_BASE_URL", "http://localhost:8080")

# 角色 -> (用户名, 密码, 登录接口的 role 参数)
ACCOUNTS = {
    "elderly": ("elderly1", "password123", "elderly_user"),
    "companion": ("companion1", "password123", "companion"),
    "admin": ("admin", "password123", "system_admin"),
}

REQUEST_TIMEOUT = 15
