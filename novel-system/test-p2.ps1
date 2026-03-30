$baseUrl = "http://localhost:8107/api"

Write-Host "Login as reader01" -ForegroundColor Cyan
$login = Invoke-RestMethod -Uri "$baseUrl/users/login" -Method POST -ContentType "application/json" -Body (@{username="reader01";password="111111"} | ConvertTo-Json -Compress)
if ($login.code -ne 200) { Write-Host "Login failed"; exit }
$token = $login.data.token
Write-Host "OK" -ForegroundColor Green

Write-Host ""
Write-Host "Test 1: Add Favorite /users/me/favorites/1" -ForegroundColor Cyan
try {
    $r = Invoke-RestMethod -Uri "$baseUrl/users/me/favorites/1" -Method POST -ContentType "application/json" -Headers @{Authorization="Bearer $token"}
    Write-Host "[$($r.code)] $($r.message)" -ForegroundColor Green
} catch {
    $statusCode = [int]$_.Exception.Response.StatusCode
    $err = [System.IO.StreamReader]::new($_.Exception.Response.GetResponseStream()).ReadToEnd()
    Write-Host "[$statusCode] $err" -ForegroundColor Red
}

Write-Host ""
Write-Host "Test 2: Add Comment /novels/1/comments" -ForegroundColor Cyan
try {
    $body = @{content="Great novel!"} | ConvertTo-Json -Compress
    $r = Invoke-RestMethod -Uri "$baseUrl/novels/1/comments" -Method POST -ContentType "application/json" -Headers @{Authorization="Bearer $token"} -Body $body
    Write-Host "[$($r.code)] $($r.message)" -ForegroundColor Green
} catch {
    $statusCode = [int]$_.Exception.Response.StatusCode
    $err = [System.IO.StreamReader]::new($_.Exception.Response.GetResponseStream()).ReadToEnd()
    Write-Host "[$statusCode] $err" -ForegroundColor Red
}

Write-Host ""
Write-Host "Test 3: Rate Novel /novels/1/rating?score=5" -ForegroundColor Cyan
try {
    $r = Invoke-RestMethod -Uri "$baseUrl/novels/1/rating?score=5" -Method POST -ContentType "application/json" -Headers @{Authorization="Bearer $token"}
    Write-Host "[$($r.code)] $($r.message)" -ForegroundColor Green
} catch {
    $statusCode = [int]$_.Exception.Response.StatusCode
    $err = [System.IO.StreamReader]::new($_.Exception.Response.GetResponseStream()).ReadToEnd()
    Write-Host "[$statusCode] $err" -ForegroundColor Red
}