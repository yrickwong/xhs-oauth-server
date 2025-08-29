#!/bin/bash

echo "=== 小红书 OAuth 服务端测试脚本 ==="

BASE_URL="http://localhost:8080"

echo
echo "1. 检查服务状态..."
curl -s "$BASE_URL/health" | jq '.'

echo
echo "2. 查看默认应用和用户..."
echo "默认应用:"
curl -s "$BASE_URL/admin/apps" | jq '.'

echo
echo "默认用户:"
curl -s "$BASE_URL/admin/users" | jq '.'

echo
echo "3. 获取授权码 (模拟用户授权)..."
# 使用测试的 PKCE 参数
CODE_CHALLENGE="dBjftJeZ4CVP-mB92K27uhbUJU1p1r_wW1gFWFOEjXk"
CODE_VERIFIER="dBjftJeZ4CVP-mB92K27uhbUJU1p1r_wW1gFWFOEjXk"
STATE="test_state_123"

AUTH_RESPONSE=$(curl -s "$BASE_URL/oauth/authorize?client_id=test_app_id&scope=basic_info,user_profile&code_challenge=$CODE_CHALLENGE&code_challenge_method=S256&state=$STATE")
echo "授权响应:"
echo "$AUTH_RESPONSE" | jq '.'

AUTH_CODE=$(echo "$AUTH_RESPONSE" | jq -r '.code')
echo "授权码: $AUTH_CODE"

echo
echo "4. 使用授权码获取访问令牌..."
TOKEN_RESPONSE=$(curl -s -X POST "$BASE_URL/oauth/token" \
  -H "Content-Type: application/x-www-form-urlencoded" \
  -d "grant_type=authorization_code&code=$AUTH_CODE&client_id=test_app_id&client_secret=test_app_secret&code_verifier=$CODE_VERIFIER")

echo "令牌响应:"
echo "$TOKEN_RESPONSE" | jq '.'

ACCESS_TOKEN=$(echo "$TOKEN_RESPONSE" | jq -r '.access_token')
REFRESH_TOKEN=$(echo "$TOKEN_RESPONSE" | jq -r '.refresh_token')
echo "访问令牌: $ACCESS_TOKEN"
echo "刷新令牌: $REFRESH_TOKEN"

echo
echo "5. 使用访问令牌获取用户信息..."
USER_INFO=$(curl -s "$BASE_URL/oauth/userinfo" \
  -H "Authorization: Bearer $ACCESS_TOKEN")

echo "用户信息:"
echo "$USER_INFO" | jq '.'

echo
echo "6. 使用刷新令牌获取新的访问令牌..."
NEW_TOKEN_RESPONSE=$(curl -s -X POST "$BASE_URL/oauth/refresh_token" \
  -H "Content-Type: application/x-www-form-urlencoded" \
  -d "grant_type=refresh_token&refresh_token=$REFRESH_TOKEN&client_id=test_app_id&client_secret=test_app_secret")

echo "新令牌响应:"
echo "$NEW_TOKEN_RESPONSE" | jq '.'

NEW_ACCESS_TOKEN=$(echo "$NEW_TOKEN_RESPONSE" | jq -r '.access_token')

echo
echo "7. 使用新的访问令牌获取用户信息..."
NEW_USER_INFO=$(curl -s "$BASE_URL/oauth/userinfo" \
  -H "Authorization: Bearer $NEW_ACCESS_TOKEN")

echo "用户信息 (使用新令牌):"
echo "$NEW_USER_INFO" | jq '.'

echo
echo "8. 查看系统统计信息..."
curl -s "$BASE_URL/admin/stats" | jq '.'

echo
echo "=== 测试完成 ==="