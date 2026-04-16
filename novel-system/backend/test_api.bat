@echo off
echo ========================================
echo 开始执行小说系统功能测试
echo ========================================
echo.

set BASE_URL=http://localhost:8109/api
set TOKEN=
set ADMIN_TOKEN=
set USER_ID=
set NOVEL_ID=
set CHAPTER_ID=

echo [测试1] 用户注册 - 正常情况
echo ----------------------------------------
curl -s -X POST "%BASE_URL%/users/register" -H "Content-Type: application/json" -d "{\"username\":\"testuser001\",\"password\":\"Test123456\",\"email\":\"test001@example.com\"}"
echo.
echo.

echo [测试2] 用户注册 - 重复用户名
echo ----------------------------------------
curl -s -X POST "%BASE_URL%/users/register" -H "Content-Type: application/json" -d "{\"username\":\"testuser001\",\"password\":\"Test123456\",\"email\":\"test002@example.com\"}"
echo.
echo.

echo [测试3] 用户注册 - 空用户名
echo ----------------------------------------
curl -s -X POST "%BASE_URL%/users/register" -H "Content-Type: application/json" -d "{\"username\":\"\",\"password\":\"Test123456\",\"email\":\"test003@example.com\"}"
echo.
echo.

echo [测试4] 用户注册 - 密码过短
echo ----------------------------------------
curl -s -X POST "%BASE_URL%/users/register" -H "Content-Type: application/json" -d "{\"username\":\"testuser002\",\"password\":\"123\",\"email\":\"test003@example.com\"}"
echo.
echo.

echo [测试5] 用户登录 - 正常情况
echo ----------------------------------------
for /f "tokens=*" %%i in ('curl -s -X POST "%BASE_URL%/users/login" -H "Content-Type: application/json" -d "{\"username\":\"testuser001\",\"password\":\"Test123456\"}"') do set LOGIN_RESULT=%%i
echo %LOGIN_RESULT%
echo.
echo.

echo [测试6] 用户登录 - 错误密码
echo ----------------------------------------
curl -s -X POST "%BASE_URL%/users/login" -H "Content-Type: application/json" -d "{\"username\":\"testuser001\",\"password\":\"WrongPassword\"}"
echo.
echo.

echo [测试7] 用户登录 - 不存在的用户
echo ----------------------------------------
curl -s -X POST "%BASE_URL%/users/login" -H "Content-Type: application/json" -d "{\"username\":\"nonexistentuser\",\"password\":\"Test123456\"}"
echo.
echo.

echo [测试8] 管理员登录
echo ----------------------------------------
for /f "tokens=*" %%i in ('curl -s -X POST "%BASE_URL%/admin/login" -H "Content-Type: application/json" -d "{\"username\":\"admin\",\"password\":\"admin123\"}"') do set ADMIN_LOGIN_RESULT=%%i
echo %ADMIN_LOGIN_RESULT%
echo.
echo.

echo [测试9] 获取当前用户信息（无Token）
echo ----------------------------------------
curl -s -X GET "%BASE_URL%/users/me"
echo.
echo.

echo ========================================
echo 基础认证测试完成
echo ========================================
pause
