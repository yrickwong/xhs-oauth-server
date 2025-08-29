# 小红书 OAuth 服务端

基于 Ktor 框架实现的小红书 OAuth 2.0 + PKCE 服务端，完全兼容小红书 Android SDK。

## 功能特性

- ✅ **完整的 OAuth 2.0 + PKCE 流程**
  - 授权码生成和验证
  - 访问令牌和刷新令牌管理
  - PKCE 安全验证
  - JWT 令牌签名和验证

- ✅ **与 Android SDK 完全兼容**
  - 相同的 API 端点和数据格式
  - 支持 JSON 和 Form-UrlEncoded 请求
  - 兼容的错误码和响应结构

- ✅ **安全特性**
  - PKCE (Proof Key for Code Exchange) 防止授权码拦截
  - JWT 访问令牌和刷新令牌
  - 令牌自动过期和撤销机制
  - CORS 和安全头配置

- ✅ **管理功能**
  - 应用注册和管理
  - 测试用户创建
  - 令牌状态监控
  - 系统统计信息

## 快速开始

### 1. 环境要求

- JDK 17 或更高版本
- Gradle 8.0 或更高版本

### 2. 启动服务

```bash
# 克隆项目
cd /Users/wangyi19/workspace/xhs-oauth-server

# 构建并启动
./gradlew run

# 或者构建 JAR 包
./gradlew build
java -jar build/libs/xhs-oauth-server-1.0.0-all.jar
```

服务启动后将运行在 `http://localhost:8080`

### 3. 验证安装

```bash
# 健康检查
curl http://localhost:8080/health

# 查看默认应用和用户
curl http://localhost:8080/admin/apps
curl http://localhost:8080/admin/users
```

## API 文档

### OAuth 端点

#### 1. 获取访问令牌
```http
POST /oauth/token
Content-Type: application/x-www-form-urlencoded

grant_type=authorization_code&
code=AUTH_CODE&
client_id=test_app_id&
client_secret=test_app_secret&
code_verifier=PKCE_CODE_VERIFIER
```

响应：
```json
{
  "access_token": "JWT_ACCESS_TOKEN",
  "token_type": "Bearer",
  "expires_in": 3600,
  "refresh_token": "JWT_REFRESH_TOKEN",
  "scope": "basic_info,user_profile",
  "open_id": "open_id_123456",
  "union_id": "union_id_123456"
}
```

#### 2. 刷新令牌
```http
POST /oauth/refresh_token
Content-Type: application/x-www-form-urlencoded

grant_type=refresh_token&
refresh_token=JWT_REFRESH_TOKEN&
client_id=test_app_id&
client_secret=test_app_secret
```

#### 3. 获取用户信息
```http
GET /oauth/userinfo
Authorization: Bearer JWT_ACCESS_TOKEN
```

响应：
```json
{
  "open_id": "open_id_123456",
  "union_id": "union_id_123456",
  "nickname": "测试用户",
  "avatar": "https://avatars.githubusercontent.com/u/1?v=4",
  "user_id": "test_user_123",
  "is_verified": true,
  "gender": "male",
  "location": "上海市"
}
```

#### 4. 授权端点（测试用）
```http
GET /oauth/authorize?client_id=test_app_id&scope=basic_info,user_profile&code_challenge=PKCE_CHALLENGE&code_challenge_method=S256&state=RANDOM_STATE
```

### 管理端点

#### 1. 创建应用
```http
POST /admin/apps
Content-Type: application/json

{
  "name": "我的应用",
  "description": "测试应用描述",
  "redirectUris": ["http://localhost:3000/callback"],
  "scopes": ["basic_info", "user_profile"]
}
```

#### 2. 创建测试用户
```http
POST /admin/users
Content-Type: application/json

{
  "nickname": "新用户",
  "avatar": "https://example.com/avatar.jpg",
  "gender": "female",
  "location": "北京市",
  "isVerified": true
}
```

#### 3. 查看令牌状态
```http
GET /admin/tokens/{appId}
```

#### 4. 系统统计
```http
GET /admin/stats
```

## 测试流程

### 1. 完整的 OAuth 流程测试

```bash
# 1. 获取授权码
curl "http://localhost:8080/oauth/authorize?client_id=test_app_id&scope=basic_info,user_profile&code_challenge=dBjftJeZ4CVP-mB92K27uhbUJU1p1r_wW1gFWFOEjXk&code_challenge_method=S256&state=xyz"

# 2. 使用授权码获取令牌
curl -X POST http://localhost:8080/oauth/token \
  -H "Content-Type: application/x-www-form-urlencoded" \
  -d "grant_type=authorization_code&code=YOUR_AUTH_CODE&client_id=test_app_id&client_secret=test_app_secret&code_verifier=dBjftJeZ4CVP-mB92K27uhbUJU1p1r_wW1gFWFOEjXk"

# 3. 使用访问令牌获取用户信息
curl http://localhost:8080/oauth/userinfo \
  -H "Authorization: Bearer YOUR_ACCESS_TOKEN"

# 4. 使用刷新令牌获取新的访问令牌
curl -X POST http://localhost:8080/oauth/refresh_token \
  -H "Content-Type: application/x-www-form-urlencoded" \
  -d "grant_type=refresh_token&refresh_token=YOUR_REFRESH_TOKEN&client_id=test_app_id&client_secret=test_app_secret"
```

### 2. Android SDK 兼容性测试

将 Android SDK 的 `BASE_URL` 修改为 `http://10.0.2.2:8080`（Android 模拟器访问宿主机）或服务器实际 IP，即可直接使用现有的 Android SDK 进行测试。

## 配置说明

### 应用配置 (application.conf)

```hocon
oauth {
  jwt {
    secret = "your-jwt-secret-key-change-this-in-production"
    issuer = "https://oauth.xiaohongshu.com"
    audience = "xhs-oauth-client"
    expiration = 3600  # 访问令牌有效期（秒）
  }
  
  security {
    auth-code-expiration = 600      # 授权码有效期（秒）
    refresh-token-expiration = 2592000  # 刷新令牌有效期（秒）
  }
}
```

### 默认测试数据

启动时会自动创建：
- 默认应用：`test_app_id` / `test_app_secret`
- 默认用户：`test_user_123`

## 项目结构

```
src/main/kotlin/com/xiaohongshu/oauth/
├── Application.kt              # 主入口
├── plugins/                    # Ktor 插件配置
│   ├── Database.kt            # 数据库配置
│   ├── Security.kt            # JWT 认证配置
│   ├── Serialization.kt       # JSON 序列化配置
│   ├── HTTP.kt                # CORS 和压缩配置
│   └── Routing.kt             # 路由配置
├── models/                     # 数据模型
│   ├── database/              # 数据库实体
│   ├── request/               # 请求模型
│   └── response/              # 响应模型
├── services/                   # 业务服务
│   └── OAuthService.kt        # OAuth 核心服务
├── routes/                     # API 路由
│   ├── OAuthRoutes.kt         # OAuth API
│   └── ManagementRoutes.kt    # 管理 API
└── utils/                      # 工具类
    ├── JWTUtils.kt            # JWT 工具
    ├── CryptoUtils.kt         # 加密工具
    └── ValidationUtils.kt     # 验证工具
```

## 安全注意事项

1. **生产环境配置**
   - 修改 JWT 密钥
   - 配置 HTTPS
   - 限制 CORS 域名
   - 使用生产级数据库

2. **密钥管理**
   - 应用密钥应安全存储
   - JWT 密钥应定期轮换
   - 避免在日志中输出敏感信息

3. **令牌安全**
   - 访问令牌使用较短有效期
   - 刷新令牌应安全存储
   - 实现令牌撤销机制

## 开发和调试

### 开发模式启动
```bash
./gradlew run -Pdevelopment
```

### 查看日志
日志级别可在 `src/main/resources/logback.xml` 中配置。

### 数据库管理
使用内存数据库 H2，数据在服务重启时清空。如需持久化，可修改数据库配置。

## 扩展功能

- [ ] 应用权限管理
- [ ] 用户授权记录
- [ ] API 调用限流
- [ ] 监控和告警
- [ ] 数据库持久化
- [ ] 分布式部署支持

## 许可证

MIT License