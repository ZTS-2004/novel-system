# Novel System API Comprehensive Test Script
$baseUrl = "http://localhost:8124/api"
$script:passCount = 0
$script:failCount = 0
$script:totalCount = 0

function Test-Api {
    param(
        [string]$Name,
        [string]$Method,
        [string]$Url,
        [string]$Token = "",
        [string]$Body = "",
        [int]$ExpectedStatus = 200
    )
    
    $script:totalCount++
    $headers = @{}
    if ($Token) {
        $headers["Authorization"] = "Bearer $Token"
    }
    
    $params = @{
        Uri = $Url
        Method = $Method
        Headers = $headers
        ContentType = "application/json"
        UseBasicParsing = $true
        TimeoutSec = 5
    }
    
    if ($Body) {
        $params["Body"] = $Body
    }
    
    try {
        $response = Invoke-WebRequest @params
        $statusCode = $response.StatusCode
        $content = $response.Content
    } catch {
        $statusCode = $_.Exception.Response.StatusCode.value__
        $reader = New-Object System.IO.StreamReader($_.Exception.Response.GetResponseStream())
        $content = $reader.ReadToEnd()
    }
    
    if ($statusCode -eq $ExpectedStatus) {
        $script:passCount++
        Write-Host "[PASS] $Name (Expected: $ExpectedStatus, Actual: $statusCode)" -ForegroundColor Green
    } else {
        $script:failCount++
        Write-Host "[FAIL] $Name (Expected: $ExpectedStatus, Actual: $statusCode)" -ForegroundColor Red
        Write-Host "       Response: $content" -ForegroundColor DarkYellow
    }
    
    return $content
}

Write-Host "========================================" -ForegroundColor Cyan
Write-Host "Novel System API Test Suite" -ForegroundColor Cyan
Write-Host "========================================" -ForegroundColor Cyan
Write-Host ""

# Step 1: Login
Write-Host "--- Authentication ---" -ForegroundColor Yellow
$loginBody = '{"username":"test_api_user","password":"Test123456"}'
$loginContent = Test-Api -Name "User Login" -Method POST -Url "$baseUrl/users/login" -Body $loginBody -ExpectedStatus 200
$token = ($loginContent | ConvertFrom-Json).data.token

if (-not $token) {
    Write-Host "ERROR: Failed to get token. Cannot continue." -ForegroundColor Red
    exit 1
}

Write-Host ""
Write-Host "--- User Profile APIs ---" -ForegroundColor Yellow
Test-Api -Name "Get Current User" -Method GET -Url "$baseUrl/users/me" -Token $token -ExpectedStatus 200
Test-Api -Name "Get User with Invalid Token" -Method GET -Url "$baseUrl/users/me" -Token "invalid_token" -ExpectedStatus 401
Test-Api -Name "Get User without Token" -Method GET -Url "$baseUrl/users/me" -ExpectedStatus 401

Write-Host ""
Write-Host "--- Novel APIs ---" -ForegroundColor Yellow
Test-Api -Name "Get Novel List" -Method GET -Url "$baseUrl/novels?page=1&size=10" -Token $token -ExpectedStatus 200
Test-Api -Name "Get Novel List (No Auth)" -Method GET -Url "$baseUrl/novels?page=1&size=10" -ExpectedStatus 200
Test-Api -Name "Get Novel Detail (ID=2)" -Method GET -Url "$baseUrl/novels/2" -Token $token -ExpectedStatus 200

Write-Host ""
Write-Host "--- Chapter APIs ---" -ForegroundColor Yellow
Test-Api -Name "Get Chapter List (Novel ID=2)" -Method GET -Url "$baseUrl/novels/2/chapters?page=1&size=10" -Token $token -ExpectedStatus 200
# Chapter detail requires the chapter to belong to an online novel, use novel ID=5 (庆余年)
Test-Api -Name "Get Chapter Detail (Novel ID=5, Chapter ID=217)" -Method GET -Url "$baseUrl/novels/5/chapters/217" -Token $token -ExpectedStatus 200

Write-Host ""
Write-Host "--- Comment APIs ---" -ForegroundColor Yellow
Test-Api -Name "Get Comments (Novel ID=2)" -Method GET -Url "$baseUrl/novels/2/comments?page=1&size=10" -Token $token -ExpectedStatus 200
$commentBody = '{"content":"Test comment content"}'
Test-Api -Name "Create Comment" -Method POST -Url "$baseUrl/novels/2/comments" -Token $token -Body $commentBody -ExpectedStatus 200

Write-Host ""
Write-Host "--- Category APIs ---" -ForegroundColor Yellow
Test-Api -Name "Get Category List" -Method GET -Url "$baseUrl/categories" -Token $token -ExpectedStatus 200

Write-Host ""
Write-Host "--- Recharge Package APIs ---" -ForegroundColor Yellow
Test-Api -Name "Get Recharge Packages (Pricing API)" -Method GET -Url "$baseUrl/pricing/recharge-packages" -Token $token -ExpectedStatus 200

Write-Host ""
Write-Host "--- News APIs ---" -ForegroundColor Yellow
Test-Api -Name "Get News List" -Method GET -Url "$baseUrl/news" -Token $token -ExpectedStatus 200

Write-Host ""
Write-Host "--- Author APIs (requires author role) ---" -ForegroundColor Yellow
Test-Api -Name "Get Author Novels (Should Fail for Non-Author)" -Method GET -Url "$baseUrl/authors/novels?page=1&size=10" -Token $token -ExpectedStatus 403

Write-Host ""
Write-Host "--- Admin APIs (should fail for normal user) ---" -ForegroundColor Yellow
Test-Api -Name "Admin Get Users (Should Fail)" -Method GET -Url "$baseUrl/admin/users?page=1&size=10" -Token $token -ExpectedStatus 403

Write-Host ""
Write-Host "--- Reader APIs ---" -ForegroundColor Yellow
Test-Api -Name "Get Reading History" -Method GET -Url "$baseUrl/users/me/history?page=1&size=10" -Token $token -ExpectedStatus 200
Test-Api -Name "Get Favorites" -Method GET -Url "$baseUrl/users/me/favorites?page=1&size=10" -Token $token -ExpectedStatus 200

Write-Host ""
Write-Host "--- Wallet APIs ---" -ForegroundColor Yellow
Test-Api -Name "Get Wallet Balance" -Method GET -Url "$baseUrl/users/me/wallet/balance" -Token $token -ExpectedStatus 200
Test-Api -Name "Get Wallet Recharge Records" -Method GET -Url "$baseUrl/users/me/wallet/recharges?page=1&size=10" -Token $token -ExpectedStatus 200

Write-Host ""
Write-Host "--- Order APIs ---" -ForegroundColor Yellow
Test-Api -Name "Get Order List" -Method GET -Url "$baseUrl/users/me/orders?page=1&size=10" -Token $token -ExpectedStatus 200

Write-Host ""
Write-Host "--- Purchase APIs ---" -ForegroundColor Yellow
Test-Api -Name "Get Purchase History" -Method GET -Url "$baseUrl/users/me/purchases/history?page=1&size=10" -Token $token -ExpectedStatus 200
Test-Api -Name "Get Purchased Novels" -Method GET -Url "$baseUrl/users/me/purchases" -Token $token -ExpectedStatus 200

Write-Host ""
Write-Host "--- Feedback APIs ---" -ForegroundColor Yellow
Test-Api -Name "Get My Feedback List" -Method GET -Url "$baseUrl/feedbacks/my?page=1&size=10" -Token $token -ExpectedStatus 200

Write-Host ""
Write-Host "--- Notification APIs ---" -ForegroundColor Yellow
Test-Api -Name "Get Notifications" -Method GET -Url "$baseUrl/users/me/notifications?page=1&size=10" -Token $token -ExpectedStatus 200

Write-Host ""
Write-Host "--- Recommend APIs ---" -ForegroundColor Yellow
Test-Api -Name "Get Recommendations" -Method GET -Url "$baseUrl/users/me/recommendations?page=1&size=10" -Token $token -ExpectedStatus 200

Write-Host ""
Write-Host "--- Search APIs ---" -ForegroundColor Yellow
Test-Api -Name "Search Novels" -Method GET -Url "$baseUrl/search?keyword=玄幻&page=1&size=10" -Token $token -ExpectedStatus 200

Write-Host ""
Write-Host "--- Hot/New Novels APIs ---" -ForegroundColor Yellow
Test-Api -Name "Get Hot Novels" -Method GET -Url "$baseUrl/novels/hot?limit=10" -Token $token -ExpectedStatus 200
Test-Api -Name "Get New Novels" -Method GET -Url "$baseUrl/novels/new?limit=10" -Token $token -ExpectedStatus 200
Test-Api -Name "Get Recent Updates" -Method GET -Url "$baseUrl/novels/recent?limit=10" -Token $token -ExpectedStatus 200

Write-Host ""
Write-Host "========================================" -ForegroundColor Cyan
Write-Host "Test Summary" -ForegroundColor Cyan
Write-Host "========================================" -ForegroundColor Cyan
Write-Host "Total Tests: $($script:totalCount)" -ForegroundColor White
Write-Host "Passed: $($script:passCount)" -ForegroundColor Green
Write-Host "Failed: $($script:failCount)" -ForegroundColor $(if ($script:failCount -gt 0) { "Red" } else { "Green" })
