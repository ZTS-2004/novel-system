$baseUrl = "http://localhost:8107/api"

Write-Host "Step 1: Login as reader01 (normal user)" -ForegroundColor Cyan
$login = Invoke-RestMethod -Uri "$baseUrl/users/login" -Method POST -ContentType "application/json" -Body (@{username="reader01";password="111111"} | ConvertTo-Json -Compress)
if ($login.code -eq 200) {
    $token = $login.data.token
    Write-Host "Token: $($token.Substring(0, [Math]::Min(50, $token.Length)))..." -ForegroundColor Green
} else {
    Write-Host "Login failed: $($login.message)" -ForegroundColor Red
    exit
}

Write-Host ""
Write-Host "Step 2: Test /authors/stats (should be 403 for normal user)" -ForegroundColor Cyan
try {
    $r = Invoke-RestMethod -Uri "$baseUrl/authors/stats" -Method GET -ContentType "application/json" -Headers @{Authorization="Bearer $token"}
    Write-Host "[$($r.code)] $($r.message)" -ForegroundColor Green
} catch {
    $statusCode = [int]$_.Exception.Response.StatusCode
    Write-Host "[$statusCode] ERROR" -ForegroundColor Red
}

Write-Host ""
Write-Host "Step 3: Test /authors/novels (should be 403 for normal user)" -ForegroundColor Cyan
try {
    $r = Invoke-RestMethod -Uri "$baseUrl/authors/novels" -Method GET -ContentType "application/json" -Headers @{Authorization="Bearer $token"}
    Write-Host "[$($r.code)] $($r.message)" -ForegroundColor Green
} catch {
    $statusCode = [int]$_.Exception.Response.StatusCode
    Write-Host "[$statusCode] ERROR" -ForegroundColor Red
}

Write-Host ""
Write-Host "Step 4: Test /users/me/favorites/1 (should work)" -ForegroundColor Cyan
try {
    $r = Invoke-RestMethod -Uri "$baseUrl/users/me/favorites/1" -Method POST -ContentType "application/json" -Headers @{Authorization="Bearer $token"}
    Write-Host "[$($r.code)] $($r.message)" -ForegroundColor Green
} catch {
    $statusCode = [int]$_.Exception.Response.StatusCode
    Write-Host "[$statusCode] ERROR" -ForegroundColor Red
}