# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## Project Overview

This is a Xiaohongshu (小红书) OAuth 2.0 + PKCE server implementation built with Ktor framework in Kotlin. It provides OAuth authentication services compatible with the Xiaohongshu Android SDK.

## Development Commands

### Build and Run
- `./gradlew run` - Start the server in development mode
- `./gradlew run -Pdevelopment` - Start with development features enabled
- `./gradlew build` - Build the project and create JAR
- `java -jar build/libs/xhs-oauth-server-1.0.0-all.jar` - Run built JAR

### Testing
- `./test-oauth-flow.sh` - Complete OAuth flow integration test (requires jq)
- Test server health: `curl http://localhost:8080/health`

### Docker
- `docker-compose up` - Start with Docker Compose

## Architecture

### Core Components

**Application Entry Point**: `src/main/kotlin/com/xiaohongshu/oauth/Application.kt:6-17`
- Main application configuration using Ktor plugins
- Configures serialization, database, security, HTTP, monitoring, and routing

**OAuth Service**: `src/main/kotlin/com/xiaohongshu/oauth/services/OAuthService.kt`
- Core OAuth 2.0 + PKCE implementation
- Handles authorization code generation, token exchange, and refresh
- Integrates JWT utilities and crypto validation

**Database Models**: `src/main/kotlin/com/xiaohongshu/oauth/models/database/`
- `Applications.kt` - OAuth client applications
- `Users.kt` - User accounts
- `AuthCodes.kt` - Authorization codes with PKCE support
- `AccessTokens.kt` - JWT access tokens

**Routes**: 
- `OAuthRoutes.kt` - OAuth 2.0 endpoints (/oauth/*)
- `ManagementRoutes.kt` - Admin endpoints (/admin/*)

### Security Implementation

**JWT Integration**: Uses Auth0 JWT library with custom utilities in `JWTUtils.kt`
- Access tokens: 1 hour expiration
- Refresh tokens: 30 days expiration

**PKCE Support**: Implemented in `CryptoUtils.kt` using SHA256
- Prevents authorization code interception attacks

**Database**: Uses H2 in-memory database with Exposed ORM
- Configuration in `src/main/resources/application.conf:20-31`

### Default Test Data

Server automatically creates on startup:
- Default app: `test_app_id` / `test_app_secret`
- Default user: `test_user_123`

## Configuration

Key configuration in `src/main/resources/application.conf`:
- Server runs on port 8080
- JWT secret (change for production)
- Token expiration settings
- Database connection settings

## API Endpoints

**OAuth Flow**:
- `POST /oauth/token` - Exchange auth code for access token
- `POST /oauth/refresh_token` - Refresh access token  
- `GET /oauth/userinfo` - Get user profile with access token
- `GET /oauth/authorize` - Authorization endpoint (test only)

**Admin Management**:
- `GET /admin/apps` - List applications
- `POST /admin/apps` - Create application
- `GET /admin/users` - List users  
- `POST /admin/users` - Create user
- `GET /admin/tokens/{appId}` - View token status
- `GET /admin/stats` - System statistics

## Testing Integration

The `test-oauth-flow.sh` script performs a complete OAuth flow test covering all endpoints and validates the entire authentication process including PKCE verification.