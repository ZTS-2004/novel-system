$baseUrl = "http://localhost:8107/api"

Write-Host "=== Debug: Comment Issue ===" -ForegroundColor Cyan
$login = Invoke-RestMethod -Uri "$baseUrl/users/login" -Method POST -ContentType "application/json" -Body (@{username="reader01";password="111111"} | ConvertTo-Json -Compress)
$token = $login.data.token
Write-Host "Token obtained`n"

Write-Host "Test 1: GET /novels/1/comments (public)" -ForegroundColor Yellow
try {
    $r = Invoke-RestMethod -Uri "$baseUrl/novels/1/comments" -Method GET
    Write-Host "[$($r.code)] SUCCESS" -ForegroundColor Green
} catch {
    Write-Host "[ERROR] $($_.Exception.Message)" -ForegroundColor Red
}

Write-Host "`nTest 2: POST /novels/1/comments (authenticated)" -ForegroundColor Yellow
try {
    $body = @{content="Test"} | ConvertTo-Json -Compress
    $r = Invoke-RestMethod -Uri "$baseUrl/novels/1/comments" -Method POST -ContentType "application/json" -Headers @{Authorization="Bearer $token"} -Body $body
    Write-Host "[$($r.code)] $($r.message)" -ForegroundColor Green
} catch {
    Write-Host "[ERROR] Status: $([int]$_.Exception.Response.StatusCode)" -ForegroundColor Red
}

Write-Host "`nTest 3: POST /novels/1/rating (authenticated)" -ForegroundColor Yellow
try {
    $body = @{score=5} | ConvertTo-Json -Compress
    $r = Invoke-RestMethod -Uri "$baseUrl/novels/1/rating" -Method POST -ContentType "application/json" -Headers @{Authorization="Bearer $token"} -Body $body
    Write-Host "[$($r.code)] $($r.message)" -ForegroundColor Green
} catch {
    Write-Host "[ERROR] Status: $([int]$_.Exception.Response.StatusCode)" -ForegroundColor Red
}