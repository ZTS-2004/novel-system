$baseUrl = "http://localhost:8107/api"

Write-Host "========================================" -ForegroundColor Cyan
Write-Host "全面验证测试" -ForegroundColor Cyan
Write-Host "========================================" -ForegroundColor Cyan

$pass = 0
$fail = 0

function Test-It {
    param($Name, $Code, $ExpectedCode)
    if ($Code -eq $ExpectedCode) {
        Write-Host "[PASS] $Name" -ForegroundColor Green
        $script:pass++
    } else {
        Write-Host "[FAIL] $Name (期望$ExpectedCode, 实际$Code)" -ForegroundColor Red
        $script:fail++
    }
}

Write-Host "`n--- 1. 普通用户登录 ---" -ForegroundColor Yellow
$login = Invoke-RestMethod -Uri "$baseUrl/users/login" -Method POST -ContentType "application/json" -Body (@{username="reader01";password="111111"} | ConvertTo-Json -Compress)
$userToken = $login.data.token
Test-It -Name "用户登录" -Code $login.code -ExpectedCode 200

Write-Host "`n--- 2. 作者端权限控制 ---" -ForegroundColor Yellow
$r = Invoke-RestMethod -Uri "$baseUrl/authors/stats" -Method GET -Headers @{Authorization="Bearer $userToken"} -ContentType "application/json" -ErrorAction SilentlyContinue
Test-It -Name "普通用户访问authors/stats应403" -Code $r.code -ExpectedCode 403

$r = Invoke-RestMethod -Uri "$baseUrl/authors/novels" -Method GET -Headers @{Authorization="Bearer $userToken"} -ContentType "application/json" -ErrorAction SilentlyContinue
Test-It -Name "普通用户访问authors/novels应403" -Code $r.code -ExpectedCode 403

Write-Host "`n--- 3. 作者申请功能 ---" -ForegroundColor Yellow
$r = Invoke-RestMethod -Uri "$baseUrl/authors/apply" -Method POST -ContentType "application/json" -Headers @{Authorization="Bearer $userToken"} -Body (@{penName="NewPenName";reason="Test"} | ConvertTo-Json -Compress) -ErrorAction SilentlyContinue
Test-It -Name "申请作者(新申请)" -Code $r.code -ExpectedCode 201

$r = Invoke-RestMethod -Uri "$baseUrl/authors/apply/status" -Method GET -Headers @{Authorization="Bearer $userToken"} -ContentType "application/json" -ErrorAction SilentlyContinue
Test-It -Name "查询申请状态" -Code $r.code -ExpectedCode 200

Write-Host "`n--- 4. 用户收藏功能 ---" -ForegroundColor Yellow
$r = Invoke-RestMethod -Uri "$baseUrl/users/me/favorites/2" -Method POST -ContentType "application/json" -Headers @{Authorization="Bearer $userToken"} -ErrorAction SilentlyContinue
if ($r.code -eq 201 -or $r.code -eq 4008) {
    Write-Host "[PASS] 收藏/已收藏功能正常" -ForegroundColor Green; $pass++
} else {
    Write-Host "[FAIL] 收藏功能异常: $($r.code)" -ForegroundColor Red; $fail++
}

Write-Host "`n--- 5. 评论功能 ---" -ForegroundColor Yellow
$r = Invoke-RestMethod -Uri "$baseUrl/novels/1/comments" -Method POST -ContentType "application/json" -Headers @{Authorization="Bearer $userToken"} -Body (@{content="Test comment"} | ConvertTo-Json -Compress) -ErrorAction SilentlyContinue
Test-It -Name "发表评论" -Code $r.code -ExpectedCode 201

Write-Host "`n--- 6. 评分功能 ---" -ForegroundColor Yellow
$r = Invoke-RestMethod -Uri "$baseUrl/novels/2/rating" -Method POST -ContentType "application/json" -Headers @{Authorization="Bearer $userToken"} -Body (@{score=5} | ConvertTo-Json -Compress) -ErrorAction SilentlyContinue
Test-It -Name "评分" -Code $r.code -ExpectedCode 200

Write-Host "`n========================================" -ForegroundColor Cyan
Write-Host "验证结果: PASS=$pass, FAIL=$fail" -ForegroundColor $(if($fail -eq 0){"Green"}else{"Red"})
Write-Host "========================================" -ForegroundColor Cyan