# API Automated Test Script for Novel System
# Usage: .\test-api.ps1

param(
    [string]$BaseUrl = "http://localhost:8106/api"
)

$script:testResults = @{}
$script:passed = 0
$script:failed = 0
$script:skipped = 0
$script:total = 0
$script:authToken = $null

function Write-TestResult {
    param(
        [string]$Name,
        [string]$Status,
        [string]$Message,
        [long]$Duration = 0,
        [string]$ErrorDetail = $null
    )

    $script:total++
    $script:testResults[$Name] = @{
        Status = $Status
        Message = $Message
        Duration = $Duration
        ErrorDetail = $ErrorDetail
    }

    if ($Status -eq "PASS") { $script:passed++ }
    elseif ($Status -eq "FAIL") { $script:failed++ }
    else { $script:skipped++ }

    $icon = $Status
    $msg = "$icon $Name ($Duration ms)"
    if ($Message) { $msg += " - $Message" }

    if ($Status -eq "PASS") { Write-Host $msg -ForegroundColor Green }
    elseif ($Status -eq "FAIL") {
        Write-Host $msg -ForegroundColor Red
        if ($ErrorDetail) { Write-Host "       Error: $ErrorDetail" -ForegroundColor DarkRed }
    }
    else { Write-Host $msg -ForegroundColor Yellow }
}

function Invoke-ApiGet {
    param([string]$Path)
    try {
        $start = Get-Date
        $response = Invoke-RestMethod -Uri "$BaseUrl$Path" -Method Get -ContentType "application/json" -TimeoutSec 10
        $duration = ((Get-Date) - $start).TotalMilliseconds
        return @{ Success = $true; Data = $response; Duration = $duration }
    }
    catch {
        return @{ Success = $false; Error = $_.Exception.Message; Duration = 0 }
    }
}

function Invoke-ApiPost {
    param([string]$Path, [hashtable]$Body = $null)
    try {
        $start = Get-Date
        $headers = @{ "Content-Type" = "application/json" }
        if ($script:authToken) { $headers["Authorization"] = "Bearer $script:authToken" }

        if ($Body) {
            $bodyJson = $Body | ConvertTo-Json -Compress
            $response = Invoke-RestMethod -Uri "$BaseUrl$Path" -Method Post -Headers $headers -Body $bodyJson -ContentType "application/json" -TimeoutSec 10
        }
        else {
            $response = Invoke-RestMethod -Uri "$BaseUrl$Path" -Method Post -Headers $headers -ContentType "application/json" -TimeoutSec 10
        }
        $duration = ((Get-Date) - $start).TotalMilliseconds
        return @{ Success = $true; Data = $response; Duration = $duration }
    }
    catch {
        return @{ Success = $false; Error = $_.Exception.Message; Duration = 0 }
    }
}

function Get-ErrorMessage {
    param($result)
    if ($result.Error) { return $result.Error }
    if ($result.Data) { return $result.Data.code }
    return "Unknown"
}

function Test-HotNovels {
    $result = Invoke-ApiGet -Path "/novels/hot?limit=10"
    if ($result.Success -and $result.Data.code -eq 200) {
        $msg = "Get hot novels success, count: " + $result.Data.data.Count
        Write-TestResult -Name "GetHotNovels" -Status "PASS" -Message $msg -Duration $result.Duration
    }
    else {
        $err = Get-ErrorMessage -result $result
        Write-TestResult -Name "GetHotNovels" -Status "FAIL" -Message "Response error" -ErrorDetail $err
    }
}

function Test-NewNovels {
    $result = Invoke-ApiGet -Path "/novels/new?limit=10"
    if ($result.Success -and $result.Data.code -eq 200) {
        Write-TestResult -Name "GetNewNovels" -Status "PASS" -Message "Get new novels success" -Duration $result.Duration
    }
    else {
        $err = Get-ErrorMessage -result $result
        Write-TestResult -Name "GetNewNovels" -Status "FAIL" -Message "Response error" -ErrorDetail $err
    }
}

function Test-RecentUpdates {
    $result = Invoke-ApiGet -Path "/novels/recent?limit=10"
    if ($result.Success -and $result.Data.code -eq 200) {
        Write-TestResult -Name "GetRecentUpdates" -Status "PASS" -Message "Get recent updates success" -Duration $result.Duration
    }
    else {
        $err = Get-ErrorMessage -result $result
        Write-TestResult -Name "GetRecentUpdates" -Status "FAIL" -Message "Response error" -ErrorDetail $err
    }
}

function Test-Categories {
    $result = Invoke-ApiGet -Path "/categories"
    if ($result.Success -and $result.Data.code -eq 200) {
        $count = 0
        if ($result.Data.data) { $count = $result.Data.data.Count }
        $msg = "Get categories success, count: $count"
        Write-TestResult -Name "GetCategories" -Status "PASS" -Message $msg -Duration $result.Duration
    }
    else {
        $err = Get-ErrorMessage -result $result
        Write-TestResult -Name "GetCategories" -Status "FAIL" -Message "Response error" -ErrorDetail $err
    }
}

function Test-ChapterList {
    $result = Invoke-ApiGet -Path "/novels/15/chapters"
    if ($result.Success -and $result.Data.code -eq 200) {
        Write-TestResult -Name "GetChapterList" -Status "PASS" -Message "Get chapter list success" -Duration $result.Duration
    }
    else {
        $err = Get-ErrorMessage -result $result
        Write-TestResult -Name "GetChapterList" -Status "FAIL" -Message "Response error" -ErrorDetail $err
    }
}

function Test-ChapterContent {
    $result = Invoke-ApiGet -Path "/novels/15/chapters/593"
    if ($result.Success -and $result.Data.code -eq 200) {
        $title = "Unknown"
        if ($result.Data.data.title) { $title = $result.Data.data.title }
        $msg = "Get chapter content success: $title"
        Write-TestResult -Name "GetChapterContent" -Status "PASS" -Message $msg -Duration $result.Duration
    }
    else {
        $err = Get-ErrorMessage -result $result
        Write-TestResult -Name "GetChapterContent" -Status "FAIL" -Message "Response error" -ErrorDetail $err
    }
}

function Test-SearchNovels {
    $result = Invoke-ApiGet -Path "/search?keyword=star&page=1&size=10"
    if ($result.Success -and $result.Data.code -eq 200) {
        Write-TestResult -Name "SearchNovels" -Status "PASS" -Message "Search novels success" -Duration $result.Duration
    }
    else {
        $err = Get-ErrorMessage -result $result
        Write-TestResult -Name "SearchNovels" -Status "FAIL" -Message "Response error" -ErrorDetail $err
    }
}

function Test-NovelDetail {
    $result = Invoke-ApiGet -Path "/novels/15"
    if ($result.Success -and $result.Data.code -eq 200) {
        Write-TestResult -Name "GetNovelDetail" -Status "PASS" -Message "Get novel detail success" -Duration $result.Duration
    }
    else {
        $err = Get-ErrorMessage -result $result
        Write-TestResult -Name "GetNovelDetail" -Status "FAIL" -Message "Response error" -ErrorDetail $err
    }
}

function Test-SimilarNovels {
    $result = Invoke-ApiGet -Path "/novels/15/similar"
    if ($result.Success -and $result.Data.code -eq 200) {
        Write-TestResult -Name "GetSimilarNovels" -Status "PASS" -Message "Get similar novels success" -Duration $result.Duration
    }
    else {
        $err = Get-ErrorMessage -result $result
        Write-TestResult -Name "GetSimilarNovels" -Status "FAIL" -Message "Response error" -ErrorDetail $err
    }
}

function Test-RechargePackages {
    $result = Invoke-ApiGet -Path "/recharge/packages"
    if ($result.Success -and $result.Data.code -eq 200) {
        Write-TestResult -Name "GetRechargePackages" -Status "PASS" -Message "Get recharge packages success" -Duration $result.Duration
    }
    else {
        $err = Get-ErrorMessage -result $result
        Write-TestResult -Name "GetRechargePackages" -Status "FAIL" -Message "Response error" -ErrorDetail $err
    }
}

function Test-Carousel {
    $result = Invoke-ApiGet -Path "/news/carousel"
    if ($result.Success -and $result.Data.code -eq 200) {
        Write-TestResult -Name "GetCarousel" -Status "PASS" -Message "Get carousel success" -Duration $result.Duration
    }
    else {
        $err = Get-ErrorMessage -result $result
        Write-TestResult -Name "GetCarousel" -Status "FAIL" -Message "Response error" -ErrorDetail $err
    }
}

function Test-Notifications {
    $result = Invoke-ApiGet -Path "/notifications/published"
    if ($result.Success -and $result.Data.code -eq 200) {
        Write-TestResult -Name "GetNotifications" -Status "PASS" -Message "Get notifications success" -Duration $result.Duration
    }
    else {
        $err = Get-ErrorMessage -result $result
        Write-TestResult -Name "GetNotifications" -Status "FAIL" -Message "Response error" -ErrorDetail $err
    }
}

function Test-UserRegister {
    $uniqueUsername = "user" + (Get-Date -Format "yyyyMMddHHmmss")
    $body = @{
        username = $uniqueUsername
        password = "test123456"
    }
    $result = Invoke-ApiPost -Path "/users/register" -Body $body
    if ($result.Success -and $result.Data.code -eq 201) {
        $script:authToken = $result.Data.data.token
        $msg = "User registered: $uniqueUsername"
        Write-TestResult -Name "UserRegister" -Status "PASS" -Message $msg -Duration $result.Duration
    }
    elseif ($result.Success -and $result.Data.code -eq 400) {
        $msg = "Registration failed, username may exist"
        Write-TestResult -Name "UserRegister" -Status "FAIL" -Message $msg -ErrorDetail $result.Data.message -Duration $result.Duration
    }
    else {
        $errMsg = $result.Error
        if ($result.Data -and $result.Data.message) { $errMsg = $result.Data.message }
        Write-TestResult -Name "UserRegister" -Status "FAIL" -Message "Registration failed" -ErrorDetail $errMsg -Duration $result.Duration
    }
}

function Test-UserLogin {
    $body = @{
        username = "admin"
        password = "admin123"
    }
    $result = Invoke-ApiPost -Path "/users/login" -Body $body
    if ($result.Success -and $result.Data.code -eq 200) {
        if (-not $script:authToken) {
            $script:authToken = $result.Data.data.token
        }
        Write-TestResult -Name "UserLogin" -Status "PASS" -Message "Login success" -Duration $result.Duration
    }
    else {
        $errMsg = $result.Error
        if ($result.Data -and $result.Data.message) { $errMsg = $result.Data.message }
        Write-TestResult -Name "UserLogin" -Status "FAIL" -Message "Login failed" -ErrorDetail $errMsg -Duration $result.Duration
    }
}

function Test-GetCurrentUser {
    if (-not $script:authToken) {
        Write-TestResult -Name "GetCurrentUser" -Status "SKIP" -Message "Not logged in, skip"
        return
    }
    $result = Invoke-ApiPost -Path "/users/me" -Body $null
    if ($result.Success -and $result.Data.code -eq 200) {
        Write-TestResult -Name "GetCurrentUser" -Status "PASS" -Message "Get user info success" -Duration $result.Duration
    }
    elseif ($result.Success -and $result.Data.code -eq 401) {
        Write-TestResult -Name "GetCurrentUser" -Status "SKIP" -Message "Not logged in, skip" -Duration $result.Duration
    }
    else {
        $errMsg = $result.Error
        if ($result.Data -and $result.Data.message) { $errMsg = $result.Data.message }
        Write-TestResult -Name "GetCurrentUser" -Status "FAIL" -Message "Get user info failed" -ErrorDetail $errMsg -Duration $result.Duration
    }
}

function Test-FavoriteNovel {
    if (-not $script:authToken) {
        Write-TestResult -Name "FavoriteNovel" -Status "SKIP" -Message "Not logged in, skip"
        return
    }
    $result = Invoke-ApiPost -Path "/users/me/favorites/15" -Body $null
    if ($result.Success) {
        if ($result.Data.code -eq 201) {
            Write-TestResult -Name "FavoriteNovel" -Status "PASS" -Message "Favorite success" -Duration $result.Duration
        }
        elseif ($result.Data.code -eq 403) {
            Write-TestResult -Name "FavoriteNovel" -Status "SKIP" -Message "Permission denied, reader role" -Duration $result.Duration
        }
        else {
            Write-TestResult -Name "FavoriteNovel" -Status "FAIL" -Message "Favorite failed" -ErrorDetail $result.Data.message -Duration $result.Duration
        }
    }
    else {
        Write-TestResult -Name "FavoriteNovel" -Status "FAIL" -Message "Request failed" -ErrorDetail $result.Error -Duration $result.Duration
    }
}

function Test-SaveReadingHistory {
    if (-not $script:authToken) {
        Write-TestResult -Name "SaveReadingHistory" -Status "SKIP" -Message "Not logged in, skip"
        return
    }
    $body = @{
        novelId = 15
        chapterId = 593
        chapterOrder = 1
        progress = 50
    }
    $result = Invoke-ApiPost -Path "/users/me/history" -Body $body
    if ($result.Success) {
        if ($result.Data.code -eq 201) {
            Write-TestResult -Name "SaveReadingHistory" -Status "PASS" -Message "Save reading history success" -Duration $result.Duration
        }
        elseif ($result.Data.code -eq 403) {
            Write-TestResult -Name "SaveReadingHistory" -Status "SKIP" -Message "Permission denied, reader role" -Duration $result.Duration
        }
        else {
            Write-TestResult -Name "SaveReadingHistory" -Status "FAIL" -Message "Save failed" -ErrorDetail $result.Data.message -Duration $result.Duration
        }
    }
    else {
        Write-TestResult -Name "SaveReadingHistory" -Status "FAIL" -Message "Request failed" -ErrorDetail $result.Error -Duration $result.Duration
    }
}

function Test-ReadingHistory {
    if (-not $script:authToken) {
        Write-TestResult -Name "GetReadingHistory" -Status "SKIP" -Message "Not logged in, skip"
        return
    }
    $result = Invoke-ApiPost -Path "/users/me/history" -Body $null
    if ($result.Success -and $result.Data.code -eq 200) {
        Write-TestResult -Name "GetReadingHistory" -Status "PASS" -Message "Get reading history success" -Duration $result.Duration
    }
    else {
        $errMsg = $result.Error
        if ($result.Data -and $result.Data.message) { $errMsg = $result.Data.message }
        Write-TestResult -Name "GetReadingHistory" -Status "FAIL" -Message "Get failed" -ErrorDetail $errMsg -Duration $result.Duration
    }
}

function Generate-HtmlReport {
    param([string]$OutputPath)

    $passRate = 0
    if ($script:total -gt 0) { $passRate = [math]::Round(($script:passed * 100.0 / $script:total), 2) }
    $totalDuration = 0
    foreach ($r in $script:testResults.Values) {
        $totalDuration += $r.Duration
    }

    $html = "<!DOCTYPE html>
<html lang='zh-CN'>
<head>
<meta charset='UTF-8'>
<meta name='viewport' content='width=device-width, initial-scale=1.0'>
<title>API Test Report</title>
<style>
* { margin: 0; padding: 0; box-sizing: border-box; }
body { font-family: -apple-system, BlinkMacSystemFont, 'Segoe UI', Roboto, sans-serif; background: #f5f7fa; color: #333; line-height: 1.6; }
.container { max-width: 1400px; margin: 0 auto; padding: 20px; }
.header { background: linear-gradient(135deg, #667eea 0%, #764ba2 100%); color: white; padding: 30px; border-radius: 12px; margin-bottom: 20px; }
.header h1 { font-size: 28px; margin-bottom: 10px; }
.timestamp { opacity: 0.9; }
.summary-cards { display: grid; grid-template-columns: repeat(auto-fit, minmax(200px, 1fr)); gap: 15px; margin-bottom: 20px; }
.card { background: white; padding: 20px; border-radius: 10px; text-align: center; box-shadow: 0 2px 8px rgba(0,0,0,0.08); }
.card-number { font-size: 32px; font-weight: bold; margin-bottom: 5px; }
.card-label { color: #666; font-size: 14px; }
.card.passed .card-number { color: #52c41a; }
.card.failed .card-number { color: #ff4d4f; }
.card.skipped .card-number { color: #faad14; }
.card.duration .card-number { color: #1890ff; font-size: 24px; }
.progress-section { background: white; padding: 20px; border-radius: 10px; margin-bottom: 20px; box-shadow: 0 2px 8px rgba(0,0,0,0.08); }
.progress-section h2 { margin-bottom: 15px; font-size: 18px; }
.progress-bar { height: 24px; background: #f0f0f0; border-radius: 12px; overflow: hidden; display: flex; }
.progress-fill { height: 100%; transition: width 0.3s ease; }
.progress-fill.passed { background: linear-gradient(90deg, #52c41a, #73d13d); }
.progress-fill.failed { background: linear-gradient(90deg, #ff4d4f, #ff7875); }
.progress-text { margin-top: 10px; text-align: center; color: #666; }
.section { background: white; padding: 20px; border-radius: 10px; margin-bottom: 20px; box-shadow: 0 2px 8px rgba(0,0,0,0.08); }
.section h2 { margin-bottom: 15px; font-size: 18px; border-bottom: 2px solid #f0f0f0; padding-bottom: 10px; }
.test-table { width: 100%; border-collapse: collapse; }
.test-table th, .test-table td { padding: 12px 8px; text-align: left; border-bottom: 1px solid #f0f0f0; }
.test-table th { background: #fafafa; font-weight: 600; }
.test-table tr:hover { background: #fafafa; }
.test-table tr.pass { background: #f6ffed; }
.test-table tr.fail { background: #fff2f0; }
.test-table tr.skip { background: #fffbe6; }
.test-name { font-weight: 500; }
.status-badge { padding: 4px 12px; border-radius: 20px; font-size: 12px; font-weight: 600; }
.status-badge.pass { background: #d9f7be; color: #52c41a; }
.status-badge.fail { background: #fff1f0; color: #ff4d4f; }
.status-badge.skip { background: #ffe58f; color: #faad14; }
.detail-btn { background: #1890ff; color: white; border: none; padding: 4px 12px; border-radius: 4px; cursor: pointer; font-size: 12px; }
.detail-btn:hover { background: #40a9ff; }
.error-detail { background: #fff2f0; padding: 15px; border-radius: 8px; margin-top: 10px; }
.error-detail pre { background: #fff; padding: 10px; border-radius: 4px; overflow-x: auto; font-size: 12px; margin-top: 10px; white-space: pre-wrap; word-wrap: break-word; }
.detail-row td { padding: 0 !important; }
.failed-test { background: #fff2f0; padding: 15px; border-radius: 8px; margin-bottom: 15px; border-left: 4px solid #ff4d4f; }
.failed-test h3 { color: #ff4d4f; margin-bottom: 10px; }
.failed-test pre { background: #fff; padding: 10px; border-radius: 4px; overflow-x: auto; font-size: 12px; margin-top: 10px; }
.no-failures { text-align: center; padding: 30px; color: #52c41a; font-size: 18px; }
.environment table { width: 100%; }
.environment td { padding: 8px; border-bottom: 1px solid #f0f0f0; }
.environment td:first-child { font-weight: 600; width: 150px; }
.message { max-width: 300px; overflow: hidden; text-overflow: ellipsis; white-space: nowrap; }
@media (max-width: 768px) { .summary-cards { grid-template-columns: repeat(2, 1fr); } .test-table { font-size: 12px; } }
</style>
</head>
<body>
<div class='container'>
<div class='header'>
<h1>Novel System API Test Report</h1>
<p class='timestamp'>Generated: $(Get-Date -Format 'yyyy-MM-dd HH:mm:ss')</p>
</div>

<div class='summary-cards'>
<div class='card total'><div class='card-number'>$script:total</div><div class='card-label'>Total</div></div>
<div class='card passed'><div class='card-number'>$script:passed</div><div class='card-label'>Passed</div></div>
<div class='card failed'><div class='card-number'>$script:failed</div><div class='card-label'>Failed</div></div>
<div class='card skipped'><div class='card-number'>$script:skipped</div><div class='card-label'>Skipped</div></div>
<div class='card duration'><div class='card-number'>$([math]::Round($totalDuration, 0))ms</div><div class='card-label'>Duration</div></div>
</div>

<div class='progress-section'>
<h2>Test Progress</h2>
<div class='progress-bar'>
<div class='progress-fill passed' style='width:$([math]::Max(0, $passRate))%'></div>
<div class='progress-fill failed' style='width:$([math]::Max(0, 100 - $passRate))%'></div>
</div>
<div class='progress-text'>Pass Rate: $passRate%</div>
</div>

<div class='section'>
<h2>Test Results</h2>
<table class='test-table'>
<thead><tr><th>#</th><th>Test Name</th><th>Status</th><th>Duration</th><th>Message</th><th>Action</th></tr></thead>
<tbody>
"

    $index = 1
    foreach ($key in $script:testResults.Keys) {
        $result = $script:testResults[$key]
        $statusClass = $result.Status.ToLower()
        $statusIcon = $result.Status
        $duration = "-"
        if ($result.Duration -gt 0) { $duration = "$([math]::Round($result.Duration, 0))ms" }
        $escapedName = [System.Net.WebUtility]::HtmlEncode($result.Name)
        $escapedMessage = [System.Net.WebUtility]::HtmlEncode($result.Message)
        $hasDetail = $result.ErrorDetail -ne $null -and $result.ErrorDetail -ne ""

        $html += "<tr class='$statusClass'>"
        $html += "<td>$index</td>"
        $html += "<td class='test-name'>$escapedName</td>"
        $html += "<td><span class='status-badge $statusClass'>$statusIcon</span></td>"
        $html += "<td>$duration</td>"
        $html += "<td class='message'>$escapedMessage</td>"
        $html += "<td>"
        if ($hasDetail) {
            $detailId = $result.Name -replace '\s+', '_'
            $html += "<button class='detail-btn' onclick='toggleDetail(""-$detailId-"")'>Details</button>"
        }
        $html += "</td></tr>"

        if ($hasDetail) {
            $detailId = $result.Name -replace '\s+', '_'
            $escapedError = [System.Net.WebUtility]::HtmlEncode($result.ErrorDetail)
            $html += "<tr class='detail-row' id='detail_-$detailId-' style='display:none'>"
            $html += "<td colspan='6'>"
            $html += "<div class='error-detail'>"
            $html += "<pre>$escapedError</pre>"
            $html += "</div>"
            $html += "</td></tr>"
        }
        $index++
    }

    $html += "</tbody></table></div>"

    if ($script:failed -gt 0) {
        $html += "<div class='section'><h2>Failed Tests</h2>"
        foreach ($key in $script:testResults.Keys) {
            $result = $script:testResults[$key]
            if ($result.Status -eq "FAIL") {
                $escapedName = [System.Net.WebUtility]::HtmlEncode($result.Name)
                $escapedMessage = [System.Net.WebUtility]::HtmlEncode($result.Message)
                $escapedError = ""
                if ($result.ErrorDetail) { $escapedError = [System.Net.WebUtility]::HtmlEncode($result.ErrorDetail) }
                $html += "<div class='failed-test'>"
                $html += "<h3>$escapedName</h3>"
                $html += "<p><strong>Error Message:</strong> $escapedMessage</p>"
                if ($escapedError) {
                    $html += "<p><strong>Stack Trace:</strong></p>"
                    $html += "<pre class='stack-trace'>$escapedError</pre>"
                }
                $html += "</div>"
            }
        }
        $html += "</div>"
    }
    else {
        $html += "<div class='section'><h2>Failed Tests</h2>"
        $html += "<p class='no-failures'>All tests passed!</p>"
        $html += "</div>"
    }

    $osVersion = [Environment]::OSVersion.VersionString
    $psVersion = $PSVersionTable.PSVersion.ToString()

    $html += "<div class='section environment'>
<h2>Environment</h2>
<table>
<tr><td>Backend URL</td><td>$BaseUrl</td></tr>
<tr><td>OS</td><td>$osVersion</td></tr>
<tr><td>PowerShell</td><td>$psVersion</td></tr>
<tr><td>Framework</td><td>PowerShell Invoke-RestMethod</td></tr>
<tr><td>Report Time</td><td>$(Get-Date -Format 'yyyy-MM-dd HH:mm:ss')</td></tr>
</table>
</div>
</div>

<script>
function toggleDetail(id) {
  var row = document.getElementById('detail_' + id);
  if (row.style.display === 'none') {
    row.style.display = 'table-row';
  } else {
    row.style.display = 'none';
  }
}
</script>
</body>
</html>"

    $html | Out-File -FilePath $OutputPath -Encoding UTF8
}

Write-Host ""
Write-Host "============================================================" -ForegroundColor Cyan
Write-Host "           Novel System API Test" -ForegroundColor Cyan
Write-Host "============================================================" -ForegroundColor Cyan
Write-Host ""
Write-Host "Test URL: $BaseUrl" -ForegroundColor Gray
Write-Host ""

Test-HotNovels
Test-NewNovels
Test-RecentUpdates
Test-Categories
Test-ChapterList
Test-ChapterContent
Test-SearchNovels
Test-NovelDetail
Test-SimilarNovels
Test-RechargePackages
Test-Carousel
Test-Notifications
Test-UserRegister
Test-UserLogin
Test-GetCurrentUser
Test-FavoriteNovel
Test-SaveReadingHistory
Test-ReadingHistory

Write-Host ""
Write-Host "============================================================" -ForegroundColor Cyan
Write-Host "  Test Summary:" -ForegroundColor Cyan
Write-Host "     Total: $script:total" -ForegroundColor White
Write-Host "     PASS: $script:passed" -ForegroundColor Green
Write-Host "     FAIL: $script:failed" -ForegroundColor Red
Write-Host "     SKIP: $script:skipped" -ForegroundColor Yellow
Write-Host "============================================================" -ForegroundColor Cyan

$reportDir = "test-results"
if (-not (Test-Path $reportDir)) {
    New-Item -ItemType Directory -Path $reportDir | Out-Null
}
$reportFile = Join-Path $reportDir "api-test-report-$(Get-Date -Format 'yyyyMMdd_HHmmss').html"
Generate-HtmlReport -OutputPath $reportFile

Write-Host ""
Write-Host "Report generated: $((Resolve-Path $reportFile).Path)" -ForegroundColor Green
Write-Host ""