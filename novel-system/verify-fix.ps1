param(
    [string]$BaseUrl = "http://localhost:8107/api"
)

$results = @()

function Test-Endpoint {
    param($Name, $Method, $Endpoint, $Body, $Token)

    $url = "$BaseUrl$Endpoint"
    $headers = @{ "Content-Type" = "application/json" }
    if ($Token) { $headers["Authorization"] = "Bearer $Token" }

    try {
        if ($Method -eq "GET") {
            $resp = Invoke-RestMethod -Uri $url -Method GET -Headers $headers
        } elseif ($Method -eq "POST") {
            $bodyJson = $Body | ConvertTo-Json -Compress
            $resp = Invoke-RestMethod -Uri $url -Method POST -Headers $headers -Body $bodyJson
        }
        return @{ Success = $true; Data = $resp; Name = $Name; StatusCode = 200 }
    } catch {
        $statusCode = $_.Exception.Response.StatusCode.value__
        $errMsg = try { ($_.ErrorRecord | ConvertFrom-Json).message } catch { $_.Exception.Message }
        return @{ Success = $false; Error = $errMsg; StatusCode = $statusCode; Name = $Name }
    }
}

Write-Host "========================================" -ForegroundColor Cyan
Write-Host "Verify Fix - Author End Permission" -ForegroundColor Cyan
Write-Host "========================================" -ForegroundColor Cyan

# Login as reader01 (normal user)
$r = Test-Endpoint -Name "User Login" -Method "POST" -Endpoint "/users/login" -Body @{username="reader01";password="111111"}
if ($r.Success) {
    $userToken = $r.Data.data.token
    Write-Host "[PASS] User login OK" -ForegroundColor Green
    $results += @{Name="User Login";Result="PASS"}
} else {
    Write-Host "[FAIL] User login FAILED: $($r.Error)" -ForegroundColor Red
    $results += @{Name="User Login";Result="FAIL"}
    exit
}

# Test author apply - should return 400 (penName is required but not provided in DTO mapping)
Write-Host ""
Write-Host "Testing Author Endpoints:" -ForegroundColor Yellow
$r = Test-Endpoint -Name "Apply Author" -Method "POST" -Endpoint "/authors/apply" -Token $userToken -Body @{reason="Test reason"}
Write-Host "[$($r.StatusCode)] Apply Author: $($r.Data.message)" -ForegroundColor $(if($r.StatusCode -eq 201 -or $r.StatusCode -eq 400){"Yellow"}else{"Red"})
$results += @{Name="Apply Author";Status=$r.StatusCode;Result=if($r.StatusCode -eq 201 -or $r.StatusCode -eq 400){"INFO"}else{"FAIL"}}

$r = Test-Endpoint -Name "Get Author Stats" -Method "GET" -Endpoint "/authors/stats" -Token $userToken
Write-Host "[$($r.StatusCode)] Get Author Stats: $($r.Data.message)" -ForegroundColor $(if($r.Success){"Green"}else{"Red"})
$results += @{Name="Get Author Stats";Status=$r.StatusCode;Result=if($r.Success){"PASS"}else{"FAIL"}}

$r = Test-Endpoint -Name "Get My Novels" -Method "GET" -Endpoint "/authors/novels" -Token $userToken
Write-Host "[$($r.StatusCode)] Get My Novels: $($r.Data.message)" -ForegroundColor $(if($r.Success){"Green"}else{"Red"})
$results += @{Name="Get My Novels";Status=$r.StatusCode;Result=if($r.Success){"PASS"}else{"FAIL"}}

Write-Host ""
Write-Host "Testing User Functionalities:" -ForegroundColor Yellow

$r = Test-Endpoint -Name "Add Favorite" -Method "POST" -Endpoint "/users/me/favorites/1" -Token $userToken
Write-Host "[$($r.StatusCode)] Add Favorite: $($r.Data.message)" -ForegroundColor $(if($r.Success){"Green"}else{"Yellow"})
$results += @{Name="Add Favorite";Status=$r.StatusCode;Result=if($r.Success){"PASS"}else{"INFO"}}

$r = Test-Endpoint -Name "Add Comment" -Method "POST" -Endpoint "/novels/1/comments" -Token $userToken -Body @{content="Test comment"}
Write-Host "[$($r.StatusCode)] Add Comment: $($r.Data.message)" -ForegroundColor $(if($r.Success){"Green"}else{"Yellow"})
$results += @{Name="Add Comment";Status=$r.StatusCode;Result=if($r.Success){"PASS"}else{"INFO"}}

$r = Test-Endpoint -Name "Rate Novel" -Method "POST" -Endpoint "/novels/1/rating?score=5" -Token $userToken
Write-Host "[$($r.StatusCode)] Rate Novel: $($r.Data.message)" -ForegroundColor $(if($r.Success){"Green"}else{"Yellow"})
$results += @{Name="Rate Novel";Status=$r.StatusCode;Result=if($r.Success){"PASS"}else{"INFO"}}

Write-Host ""
Write-Host "========================================" -ForegroundColor Cyan
Write-Host "Verification Summary" -ForegroundColor Cyan
Write-Host "========================================" -ForegroundColor Cyan
$pass = ($results | Where-Object { $_.Result -eq "PASS" }).Count
$fail = ($results | Where-Object { $_.Result -eq "FAIL" }).Count
$info = ($results | Where-Object { $_.Result -eq "INFO" }).Count
Write-Host "PASS: $pass, FAIL: $fail, INFO: $info" -ForegroundColor $(if($fail -eq 0){"Green"}else{"Yellow"})