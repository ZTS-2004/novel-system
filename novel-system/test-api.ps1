$ErrorActionPreference = "Continue"
$BaseUrl = "http://localhost:8122/api"
$script:PassCount = 0
$script:FailCount = 0

function Test-Api {
    param(
        [string]$Name,
        [string]$Method,
        [string]$Url,
        [object]$Body = $null,
        [hashtable]$Headers = @{}
    )
    
    try {
        $params = @{
            Uri = $Url
            Method = $Method
            ContentType = "application/json"
            Headers = $Headers
        }
        
        if ($Body -and $Method -ne "GET") {
            $params.Body = ($Body | ConvertTo-Json -Depth 10)
        }
        
        $response = Invoke-RestMethod @params
        
        if ($response.code -eq 200 -or $response.code -eq 201 -or $response.code -eq 0) {
            $script:PassCount++
            Write-Host "[PASS] $Name" -ForegroundColor Green
            return $response
        } else {
            $script:FailCount++
            Write-Host "[FAIL] $Name - Code: $($response.code), Msg: $($response.message)" -ForegroundColor Red
            return $response
        }
    } catch {
        $script:FailCount++
        Write-Host "[ERROR] $Name - $($_.Exception.Message)" -ForegroundColor Red
        return $null
    }
}

Write-Host "========================================" -ForegroundColor Cyan
Write-Host "  Backend API Automated Test" -ForegroundColor Cyan
Write-Host "========================================" -ForegroundColor Cyan
Write-Host "Server: $BaseUrl" -ForegroundColor Gray
Write-Host "Time: $(Get-Date -Format 'yyyy-MM-dd HH:mm:ss')" -ForegroundColor Gray

Write-Host "`n[1] Authentication Tests" -ForegroundColor Yellow
$readerLogin = Test-Api -Name "User Login" -Method "POST" -Url "$BaseUrl/users/login" -Body @{username="reader01";password="111111"}
$readerToken = if ($readerLogin -and $readerLogin.data.token) { "Bearer $($readerLogin.data.token)" } else { "" }

$adminLogin = Test-Api -Name "Admin Login" -Method "POST" -Url "$BaseUrl/admin/login" -Body @{username="admin";password="111111"}
$adminToken = if ($adminLogin -and $adminLogin.data.token) { "Bearer $($adminLogin.data.token)" } else { "" }

Test-Api -Name "Get Current User" -Method "GET" -Url "$BaseUrl/users/me" -Headers @{Authorization=$readerToken}

Write-Host "`n[2] Novel Tests" -ForegroundColor Yellow
$novelsList = Test-Api -Name "Get Novel List" -Method "GET" -Url "$BaseUrl/novels?page=1&size=10"
$novelId = if ($novelsList -and $novelsList.data.records) { $novelsList.data.records[0].id } else { 1 }

Test-Api -Name "Get Novel Detail" -Method "GET" -Url "$BaseUrl/novels/$novelId"
Test-Api -Name "Get Novel Chapters" -Method "GET" -Url "$BaseUrl/novels/$novelId/chapters"
Test-Api -Name "Get Novel Comments" -Method "GET" -Url "$BaseUrl/novels/$novelId/comments?page=1&size=10" -Headers @{Authorization=$readerToken}
Test-Api -Name "Get Hot Novels" -Method "GET" -Url "$BaseUrl/novels/hot"
Test-Api -Name "Get New Novels" -Method "GET" -Url "$BaseUrl/novels/new"

Write-Host "`n[3] User Center Tests" -ForegroundColor Yellow
Test-Api -Name "Get Wallet Balance" -Method "GET" -Url "$BaseUrl/users/me/wallet/balance" -Headers @{Authorization=$readerToken}
Test-Api -Name "Get Orders" -Method "GET" -Url "$BaseUrl/users/me/orders?page=1&size=10" -Headers @{Authorization=$readerToken}
Test-Api -Name "Get Favorites" -Method "GET" -Url "$BaseUrl/users/me/favorites?page=1&size=10" -Headers @{Authorization=$readerToken}
Test-Api -Name "Get History" -Method "GET" -Url "$BaseUrl/users/me/history?page=1&size=10" -Headers @{Authorization=$readerToken}
Test-Api -Name "Get Purchases" -Method "GET" -Url "$BaseUrl/users/me/purchases?page=1&size=10" -Headers @{Authorization=$readerToken}
Test-Api -Name "Get Notifications" -Method "GET" -Url "$BaseUrl/users/me/notifications?page=1&size=10" -Headers @{Authorization=$readerToken}

Write-Host "`n[4] Author Center Tests" -ForegroundColor Yellow
Test-Api -Name "Get Author Info" -Method "GET" -Url "$BaseUrl/authors/me" -Headers @{Authorization=$readerToken}
Test-Api -Name "Get Author Novels" -Method "GET" -Url "$BaseUrl/authors/novels?page=1&size=10" -Headers @{Authorization=$readerToken}

Write-Host "`n[5] Admin Tests" -ForegroundColor Yellow
Test-Api -Name "Get Dashboard Stats" -Method "GET" -Url "$BaseUrl/admin/stats" -Headers @{Authorization=$adminToken}
Test-Api -Name "Get User List" -Method "GET" -Url "$BaseUrl/admin/users?page=1&size=10" -Headers @{Authorization=$adminToken}
Test-Api -Name "Get Novel Management" -Method "GET" -Url "$BaseUrl/admin/novels?page=1&size=10" -Headers @{Authorization=$adminToken}
Test-Api -Name "Get Pending Chapters" -Method "GET" -Url "$BaseUrl/admin/reviews/chapters?page=1&size=10" -Headers @{Authorization=$adminToken}
Test-Api -Name "Get Recharge Records" -Method "GET" -Url "$BaseUrl/admin/recharges?page=1&size=10" -Headers @{Authorization=$adminToken}
Test-Api -Name "Get Purchase Records" -Method "GET" -Url "$BaseUrl/admin/purchases?page=1&size=10" -Headers @{Authorization=$adminToken}
Test-Api -Name "Get Comment Management" -Method "GET" -Url "$BaseUrl/admin/comments?page=1&size=10" -Headers @{Authorization=$adminToken}
Test-Api -Name "Get Author Applies" -Method "GET" -Url "$BaseUrl/admin/author-applies?page=1&size=10" -Headers @{Authorization=$adminToken}
Test-Api -Name "Get News Management" -Method "GET" -Url "$BaseUrl/admin/news?page=1&size=10" -Headers @{Authorization=$adminToken}

Write-Host "`n[6] Public API Tests" -ForegroundColor Yellow
Test-Api -Name "Get Categories" -Method "GET" -Url "$BaseUrl/categories"
Test-Api -Name "Search Novels" -Method "GET" -Url "$BaseUrl/search?keyword=test&page=1&size=10"
Test-Api -Name "Get Public News" -Method "GET" -Url "$BaseUrl/news?page=1&size=10"

Write-Host "`n========================================" -ForegroundColor Cyan
Write-Host "  Test Summary" -ForegroundColor Cyan
Write-Host "========================================" -ForegroundColor Cyan
$totalTests = $script:PassCount + $script:FailCount
$passRate = if ($totalTests -gt 0) { [math]::Round(($script:PassCount / $totalTests) * 100, 2) } else { 0 }

Write-Host "Total Tests: $totalTests" -ForegroundColor White
Write-Host "Passed: $($script:PassCount)" -ForegroundColor Green
Write-Host "Failed: $($script:FailCount)" -ForegroundColor Red
Write-Host "Pass Rate: $passRate%" -ForegroundColor $(if ($passRate -ge 80) { "Green" } elseif ($passRate -ge 60) { "Yellow" } else { "Red" })
Write-Host ""
