@echo off
setlocal enabledelayedexpansion
chcp 65001 >nul
echo ========================================
echo 小说系统全面功能测试 - 第二部分
echo ========================================
echo.

set BASE_URL=http://localhost:8109/api
set ADMIN_TOKEN=eyJhbGciOiJIUzUxMiJ9.eyJzdWIiOiIxIiwicm9sZSI6IkFETUlOIiwiaWF0IjoxNzc2MzQ2NDUyLCJleHAiOjE3NzYzNzUyNTJ9.gNObvdnx5D3PS_hu-ChBOx-66_guGTy62XdxXRzaPmIIbOqWejxz37D2yuVurFxXM82ngp0TWx4Kt-kfT_NROg

echo [测试10] 管理员获取Dashboard统计
echo ----------------------------------------
curl -s -X GET "%BASE_URL%/admin/stats" -H "Authorization: Bearer %ADMIN_TOKEN%"
echo.
echo.

echo [测试11] 管理员获取待审核小说列表
echo ----------------------------------------
curl -s -X GET "%BASE_URL%/admin/reviews/novels?page=1^&size=10" -H "Authorization: Bearer %ADMIN_TOKEN%"
echo.
echo.

echo [测试12] 管理员获取用户列表
echo ----------------------------------------
curl -s -X GET "%BASE_URL%/admin/users?page=1^&size=10" -H "Authorization: Bearer %ADMIN_TOKEN%"
echo.
echo.

echo [测试13] 管理员获取所有小说列表
echo ----------------------------------------
curl -s -X GET "%BASE_URL%/admin/novels?page=1^&size=10" -H "Authorization: Bearer %ADMIN_TOKEN%"
echo.
echo.

echo [测试14] 获取热门小说（无需认证）
echo ----------------------------------------
curl -s -X GET "%BASE_URL%/novels/hot?limit=5"
echo.
echo.

echo [测试15] 获取最新小说（无需认证）
echo ----------------------------------------
curl -s -X GET "%BASE_URL%/novels/new?limit=5"
echo.
echo.

echo [测试16] 搜索小说
echo ----------------------------------------
curl -s -X GET "%BASE_URL%/search?keyword=测试^&page=1^&size=10"
echo.
echo.

echo [测试17] 获取分类列表
echo ----------------------------------------
curl -s -X GET "%BASE_URL%/categories"
echo.
echo.

echo [测试18] 获取充值套餐列表（无需认证）
echo ----------------------------------------
curl -s -X GET "%BASE_URL%/admin/recharge-packages/active"
echo.
echo.

echo [测试19] 管理员获取充值订单列表
echo ----------------------------------------
curl -s -X GET "%BASE_URL%/admin/recharges?page=1^&size=10" -H "Authorization: Bearer %ADMIN_TOKEN%"
echo.
echo.

echo [测试20] 管理员获取购买记录列表
echo ----------------------------------------
curl -s -X GET "%BASE_URL%/admin/purchases?page=1^&size=10" -H "Authorization: Bearer %ADMIN_TOKEN%"
echo.
echo.

echo [测试21] 管理员获取作者申请列表
echo ----------------------------------------
curl -s -X GET "%BASE_URL%/admin/author-applies?page=1^&size=10" -H "Authorization: Bearer %ADMIN_TOKEN%"
echo.
echo.

echo [测试22] 管理员获取评论列表
echo ----------------------------------------
curl -s -X GET "%BASE_URL%/admin/comments?page=1^&size=10" -H "Authorization: Bearer %ADMIN_TOKEN%"
echo.
echo.

echo [测试23] 管理员获取菜单未读数量
echo ----------------------------------------
curl -s -X GET "%BASE_URL%/admin/menu/unread-count" -H "Authorization: Bearer %ADMIN_TOKEN%"
echo.
echo.

echo [测试24] 无Token访问管理员接口（应返回401）
echo ----------------------------------------
curl -s -X GET "%BASE_URL%/admin/stats"
echo.
echo.

echo [测试25] 获取支付渠道列表
echo ----------------------------------------
curl -s -X GET "%BASE_URL%/users/me/wallet/payment/channels" -H "Authorization: Bearer %ADMIN_TOKEN%"
echo.
echo.

echo ========================================
echo 第二部分测试完成
echo ========================================
pause
