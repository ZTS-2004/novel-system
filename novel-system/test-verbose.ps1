$baseUrl = "http://localhost:8107/api"

Write-Host "Login as reader01" -ForegroundColor Cyan
$login = Invoke-RestMethod -Uri "$baseUrl/users/login" -Method POST -ContentType "application/json" -Body (@{username="reader01";password="111111"} | ConvertTo-Json -Compress)
if ($login.code -ne 200) { Write-Host "Login failed"; exit }
$token = $login.data.token
Write-Host "Token: $($token.Substring(0, 50))..." -ForegroundColor Green

Write-Host ""
Write-Host "=== Test: Comment with verbose output ===" -ForegroundColor Yellow
try {
    $body = @{content="Test comment";parentId=$null} | ConvertTo-Json -Compress
    $headers = @{Authorization="Bearer $token"; "Content-Type"="application/json"}
    $r = Invoke-WebRequest -Uri "$baseUrl/novels/1/comments" -Method POST -ContentType "application/json" -Headers $headers -Body $body
    Write-Host "Status: $($r.StatusCode)" -ForegroundColor Green
    Write-Host "Content: $($r.Content)" -ForegroundColor Gray
} catch {
    $statusCode = [int]$_.Exception.Response.StatusCode
    $err = [System.IO.StreamReader]::new($_.Exception.Response.GetResponseStream()).ReadToEnd()
    Write-Host "Status: $statusCode" -ForegroundColor Red
    Write-Host "Response: $err" -ForegroundColor Red
}

Write-Host ""
Write-Host "=== Test: Rating with verbose output ===" -ForegroundColor Yellow
try {
    $body = @{score=5} | ConvertTo-Json -Compress
    $headers = @{Authorization="Bearer $token"; "Content-Type"="application/json"}
    $r = Invoke-WebRequest -Uri "$baseUrl/novels/1/rating" -Method POST -ContentType "application/json" -Headers $headers -Body $body
    Write-Host "Status: $($r.StatusCode)" -ForegroundColor Green
    Write-Host "Content: $($r.Content)" -ForegroundColor Gray
} catch {
    $statusCode = [int]$_.Exception.Response.StatusCode
    $err = [System.IO.StreamReader]::new($_.Exception.Response.GetResponseStream()).ReadToEnd()
    Write-Host "Status: $statusCode" -ForegroundColor Red
    Write-Host "Response: $err" -ForegroundColor Red
}