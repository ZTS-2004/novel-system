# 小说系统全面功能测试脚本
$BASE_URL = "http://localhost:8109/api"
$ADMIN_TOKEN = "eyJhbGciOiJIUzUxMiJ9.eyJzdWIiOiIxIiwicm9sZSI6IkFETUlOIiwiaWF0IjoxNzc2MzQ2NDUyLCJleHAiOjE3NzYzNzUyNTJ9.gNObvdnx5D3PS_hu-ChBOx-66_guGTy62XdxXRzaPmIIbOqWejxz37D2yuVurFxXM82ngp0TWx4Kt-kfT_NROg"

$testResults = @()
$testCount = 0
$passCount = 0
$failCount = 0

function Test-Api {
    param(
        [string]$TestName,
        [string]$Method,
        [string]$Url,
        [string]$Body = $null,
        [string]$Token = $null,
        [int]$ExpectedStatus = 200
    )
    
    $script:testCount++
    Write-Host "`n[测试$script:testCount] $TestName" -ForegroundColor Cyan
    Write-Host "URL: $Method $Url" -ForegroundColor Gray
    
    $headers = @{}
    if ($Token) {
        $headers["Authorization"] = "Bearer $Token"
    }
    if ($Body) {
        $headers["Content-Type"] = "application/json"
    }
    
    try {
        $params = @{
            Uri = $Url
            Method = $Method
            Headers = $headers
            UseBasicParsing = $true
        }
        
        if ($Body) {
            $params["Body"] = $Body
        }
        
        $response = Invoke-WebRequest @params
        $statusCode = $response.StatusCode
        $content = $response.Content
        
        if ($statusCode -eq $ExpectedStatus) {
            Write-Host "[PASS] 状态码: $statusCode" -ForegroundColor Green
            $script:passCount++
            $script:testResults += @{
                Test = "测试$script:testCount: $TestName"
                Status = "PASS"
                Expected = $ExpectedStatus
                Actual = $statusCode
            }
        } else {
            Write-Host "[FAIL] 预期: $ExpectedStatus, 实际: $statusCode" -ForegroundColor Red
            $script:failCount++
            $script:testResults += @{
                Test = "测试$script:testCount: $TestName"
                Status = "FAIL"
                Expected = $ExpectedStatus
                Actual = $statusCode
            }
        }
        
        if ($content.Length -gt 200) {
            Write-Host "响应: $($content.Substring(0, 200))..." -ForegroundColor DarkGray
        } else {
            Write-Host "响应: $content" -ForegroundColor DarkGray
        }
        
        return $content
    } catch {
        $statusCode = 0
        if ($_.Exception.Response) {
            $statusCode = $_.Exception.Response.StatusCode.value__
        }
        
        if ($statusCode -eq $ExpectedStatus) {
            Write-Host "[PASS] 状态码: $statusCode (预期错误)" -ForegroundColor Green
            $script:passCount++
            $script:testResults += @{
                Test = "测试$script:testCount: $TestName"
                Status = "PASS"
                Expected = $ExpectedStatus
                Actual = $statusCode
            }
        } else {
            Write-Host "[FAIL] 预期: $ExpectedStatus, 实际: $statusCode" -ForegroundColor Red
            $script:failCount++
            $script:testResults += @{
                Test = "测试$script:testCount: $TestName"
                Status = "FAIL"
                Expected = $ExpectedStatus
                Actual = $statusCode
            }
        }
        
        return $null
    }
}

Write-Host "========================================" -ForegroundColor Yellow
Write-Host "小说系统全面功能测试" -ForegroundColor Yellow
Write-Host "========================================" -ForegroundColor Yellow

# ========== 用户认证模块测试 ==========
Write-Host "`n========== 用户认证模块测试 ==========" -ForegroundColor Yellow

Test-Api -TestName "用户注册-正常" -Method POST -Url "$BASE_URL/users/register" -Body '{"username":"testuser999","password":"Test123456","email":"test999@example.com"}' -ExpectedStatus 201

Test-Api -TestName "用户注册-重复用户名" -Method POST -Url "$BASE_URL/users/register" -Body '{"username":"testuser999","password":"Test123456","email":"test998@example.com"}' -ExpectedStatus 400

Test-Api -TestName "用户注册-空用户名" -Method POST -Url "$BASE_URL/users/register" -Body '{"username":"","password":"Test123456","email":"test997@example.com"}' -ExpectedStatus 422

Test-Api -TestName "用户注册-密码过短" -Method POST -Url "$BASE_URL/users/register" -Body '{"username":"testuser998","password":"123","email":"test997@example.com"}' -ExpectedStatus 422

Test-Api -TestName "用户登录-正常" -Method POST -Url "$BASE_URL/users/login" -Body '{"username":"reader01","password":"reader01"}' -ExpectedStatus 200

Test-Api -TestName "用户登录-错误密码" -Method POST -Url "$BASE_URL/users/login" -Body '{"username":"reader01","password":"WrongPassword"}' -ExpectedStatus 400

Test-Api -TestName "用户登录-不存在的用户" -Method POST -Url "$BASE_URL/users/login" -Body '{"username":"nonexistentuser","password":"Test123456"}' -ExpectedStatus 400

Test-Api -TestName "获取当前用户信息-无Token" -Method GET -Url "$BASE_URL/users/me" -ExpectedStatus 401

Test-Api -TestName "管理员登录" -Method POST -Url "$BASE_URL/admin/login" -Body '{"username":"admin","password":"admin123"}' -ExpectedStatus 200

# ========== 管理员功能测试 ==========
Write-Host "`n========== 管理员功能测试 ==========" -ForegroundColor Yellow

Test-Api -TestName "管理员获取Dashboard统计" -Method GET -Url "$BASE_URL/admin/stats" -Token $ADMIN_TOKEN -ExpectedStatus 200

Test-Api -TestName "管理员获取待审核小说" -Method GET -Url "$BASE_URL/admin/reviews/novels?page=1&size=10" -Token $ADMIN_TOKEN -ExpectedStatus 200

Test-Api -TestName "管理员获取用户列表" -Method GET -Url "$BASE_URL/admin/users?page=1&size=10" -Token $ADMIN_TOKEN -ExpectedStatus 200

Test-Api -TestName "管理员获取所有小说" -Method GET -Url "$BASE_URL/admin/novels?page=1&size=10" -Token $ADMIN_TOKEN -ExpectedStatus 200

Test-Api -TestName "管理员获取评论列表" -Method GET -Url "$BASE_URL/admin/comments?page=1&size=10" -Token $ADMIN_TOKEN -ExpectedStatus 200

Test-Api -TestName "管理员获取作者申请" -Method GET -Url "$BASE_URL/admin/author-applies?page=1&size=10" -Token $ADMIN_TOKEN -ExpectedStatus 200

Test-Api -TestName "管理员获取充值订单" -Method GET -Url "$BASE_URL/admin/recharges?page=1&size=10" -Token $ADMIN_TOKEN -ExpectedStatus 200

Test-Api -TestName "管理员获取购买记录" -Method GET -Url "$BASE_URL/admin/purchases?page=1&size=10" -Token $ADMIN_TOKEN -ExpectedStatus 200

Test-Api -TestName "管理员获取菜单未读数" -Method GET -Url "$BASE_URL/admin/menu/unread-count" -Token $ADMIN_TOKEN -ExpectedStatus 200

Test-Api -TestName "无Token访问管理员接口" -Method GET -Url "$BASE_URL/admin/stats" -ExpectedStatus 401

# ========== 小说浏览功能测试 ==========
Write-Host "`n========== 小说浏览功能测试 ==========" -ForegroundColor Yellow

Test-Api -TestName "获取热门小说" -Method GET -Url "$BASE_URL/novels/hot?limit=5" -ExpectedStatus 200

Test-Api -TestName "获取最新小说" -Method GET -Url "$BASE_URL/novels/new?limit=5" -ExpectedStatus 200

Test-Api -TestName "搜索小说" -Method GET -Url "$BASE_URL/search?keyword=测试&page=1&size=10" -ExpectedStatus 200

Test-Api -TestName "获取分类列表" -Method GET -Url "$BASE_URL/categories" -ExpectedStatus 200

Test-Api -TestName "获取小说列表-分页" -Method GET -Url "$BASE_URL/novels?page=1&size=10" -Token $ADMIN_TOKEN -ExpectedStatus 200

Test-Api -TestName "获取小说详情" -Method GET -Url "$BASE_URL/novels/1" -Token $ADMIN_TOKEN -ExpectedStatus 200

Test-Api -TestName "获取章节列表" -Method GET -Url "$BASE_URL/novels/1/chapters?page=1&size=10" -Token $ADMIN_TOKEN -ExpectedStatus 200

Test-Api -TestName "获取章节内容" -Method GET -Url "$BASE_URL/novels/1/chapters/1" -Token $ADMIN_TOKEN -ExpectedStatus 200

# ========== 钱包与支付功能测试 ==========
Write-Host "`n========== 钱包与支付功能测试 ==========" -ForegroundColor Yellow

Test-Api -TestName "获取支付渠道" -Method GET -Url "$BASE_URL/users/me/wallet/payment/channels" -Token $ADMIN_TOKEN -ExpectedStatus 200

Test-Api -TestName "获取用户余额" -Method GET -Url "$BASE_URL/users/me/wallet/balance" -Token $ADMIN_TOKEN -ExpectedStatus 200

Test-Api -TestName "获取余额详情" -Method GET -Url "$BASE_URL/users/me/wallet/balance/detail" -Token $ADMIN_TOKEN -ExpectedStatus 200

Test-Api -TestName "获取充值套餐" -Method GET -Url "$BASE_URL/admin/recharge-packages/active" -Token $ADMIN_TOKEN -ExpectedStatus 200

Test-Api -TestName "获取推荐套餐" -Method GET -Url "$BASE_URL/admin/recharge-packages/recommended" -Token $ADMIN_TOKEN -ExpectedStatus 200

# ========== 权限控制测试 ==========
Write-Host "`n========== 权限控制测试 ==========" -ForegroundColor Yellow

Test-Api -TestName "未登录访问需认证接口" -Method GET -Url "$BASE_URL/users/me/favorites" -ExpectedStatus 401

# ========== 边界条件测试 ==========
Write-Host "`n========== 边界条件测试 ==========" -ForegroundColor Yellow

Test-Api -TestName "访问不存在的小说" -Method GET -Url "$BASE_URL/novels/999999" -Token $ADMIN_TOKEN -ExpectedStatus 404

Test-Api -TestName "访问不存在的章节" -Method GET -Url "$BASE_URL/novels/1/chapters/999999" -Token $ADMIN_TOKEN -ExpectedStatus 404

# ========== 输出测试报告 ==========
Write-Host "`n========================================" -ForegroundColor Yellow
Write-Host "测试报告" -ForegroundColor Yellow
Write-Host "========================================" -ForegroundColor Yellow
Write-Host "总测试数: $testCount" -ForegroundColor White
Write-Host "通过: $passCount" -ForegroundColor Green
Write-Host "失败: $failCount" -ForegroundColor Red
Write-Host "通过率: $([math]::Round($passCount/$testCount*100, 2))%" -ForegroundColor White

Write-Host "`n详细测试结果:" -ForegroundColor Yellow
foreach ($result in $testResults) {
    if ($result.Status -eq "PASS") {
        Write-Host "[PASS] $($result.Test)" -ForegroundColor Green
    } else {
        Write-Host "[FAIL] $($result.Test) (预期: $($result.Expected), 实际: $($result.Actual))" -ForegroundColor Red
    }
}

Write-Host "`n测试完成!" -ForegroundColor Yellow
