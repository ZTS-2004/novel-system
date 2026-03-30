$baseUrl = "http://localhost:8107/api"

Write-Host "=== Detailed Test with Response Headers ===" -ForegroundColor Cyan
$login = Invoke-RestMethod -Uri "$baseUrl/users/login" -Method POST -ContentType "application/json" -Body (@{username="reader01";password="111111"} | ConvertTo-Json -Compress)
$token = $login.data.token
Write-Host "Token: $($token.Substring(0, 50))..." -ForegroundColor Green

Write-Host "`n=== Test: Comment POST ===" -ForegroundColor Yellow
$body = @{content="Test comment"} | ConvertTo-Json -Compress
try {
    $response = Invoke-WebRequest -Uri "$baseUrl/novels/1/comments" -Method POST -ContentType "application/json" -Headers @{Authorization="Bearer $token"} -Body $body
    Write-Host "Status: $($response.StatusCode)" -ForegroundColor Green
    Write-Host "Headers: $($response.Headers | Out-String)" -ForegroundColor Gray
    Write-Host "Content: $($response.Content)" -ForegroundColor Gray
} catch {
    $statusCode = [int]$_.Exception.Response.StatusCode
    Write-Host "Status: $statusCode" -ForegroundColor Red
    $stream = [System.IO.StreamReader]::new($_.Exception.Response.GetResponseStream())
    $stream.BaseStream.Position = 0
    $err = $stream.ReadToEnd()
    $stream.Close()
    Write-Host "Response: $err" -ForegroundColor Red
}

Write-Host "`n=== Test: Rating POST ===" -ForegroundColor Yellow
$body = @{score=5} | ConvertTo-Json -Compress
try {
    $response = Invoke-WebRequest -Uri "$baseUrl/novels/1/rating" -Method POST -ContentType "application/json" -Headers @{Authorization="Bearer $token"} -Body $body
    Write-Host "Status: $($response.StatusCode)" -ForegroundColor Green
    Write-Host "Content: $($response.Content)" -ForegroundColor Gray
} catch {
    $statusCode = [int]$_.Exception.Response.StatusCode
    Write-Host "Status: $statusCode" -ForegroundColor Red
    $stream = [System.IO.StreamReader]::new($_.Exception.Response.GetResponseStream())
    $stream.BaseStream.Position = 0
    $err = $stream.ReadToEnd()
    $stream.Close()
    Write-Host "Response: $err" -ForegroundColor Red
}