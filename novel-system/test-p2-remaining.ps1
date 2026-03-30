$baseUrl = "http://localhost:8107/api"

Write-Host "=== 测试待修复的P2问题 ===" -ForegroundColor Cyan

Write-Host "`n--- 1. 登录 ---" -ForegroundColor Yellow
$login = Invoke-RestMethod -Uri "$baseUrl/users/login" -Method POST -ContentType "application/json" -Body (@{username="reader01";password="111111"} | ConvertTo-Json -Compress)
$token = $login.data.token
Write-Host "Token: $($token.Substring(0, 50))..." -ForegroundColor Green

Write-Host "`n--- P2-3: 获取章节内容 GET /novels/1/chapters/1 ---" -ForegroundColor Yellow
try {
    $r = Invoke-RestMethod -Uri "$baseUrl/novels/1/chapters/1" -Method GET -ContentType "application/json"
    Write-Host "[$($r.code)] $($r.message)" -ForegroundColor Green
    if ($r.data) { Write-Host "Content: $($r.data.content.Substring(0, [Math]::Min(50, $r.data.content.Length)))..." -ForegroundColor Gray }
} catch {
    $statusCode = [int]$_.Exception.Response.StatusCode
    $stream = [System.IO.StreamReader]::new($_.Exception.Response.GetResponseStream())
    $stream.BaseStream.Position = 0
    $err = $stream.ReadToEnd()
    $stream.Close()
    Write-Host "[$statusCode] $err" -ForegroundColor Red
}

Write-Host "`n--- P2-5: 购买小说 POST /users/me/purchases ---" -ForegroundColor Yellow
try {
    $r = Invoke-RestMethod -Uri "$baseUrl/users/me/purchases" -Method POST -ContentType "application/json" -Headers @{Authorization="Bearer $token"} -Body (@{novelId=1} | ConvertTo-Json -Compress) -ErrorAction SilentlyContinue
    Write-Host "[$($r.code)] $($r.message)" -ForegroundColor Green
} catch {
    $statusCode = [int]$_.Exception.Response.StatusCode
    $stream = [System.IO.StreamReader]::new($_.Exception.Response.GetResponseStream())
    $stream.BaseStream.Position = 0
    $err = $stream.ReadToEnd()
    $stream.Close()
    Write-Host "[$statusCode] $err" -ForegroundColor Red
}

Write-Host "`n--- P3-8: XSS特殊字符 POST /novels/1/comments ---" -ForegroundColor Yellow
try {
    $body = @{content="<script>alert(1)</script> test"} | ConvertTo-Json -Compress
    $r = Invoke-RestMethod -Uri "$baseUrl/novels/1/comments" -Method POST -ContentType "application/json" -Headers @{Authorization="Bearer $token"} -Body $body -ErrorAction SilentlyContinue
    Write-Host "[$($r.code)] $($r.message)" -ForegroundColor Green
} catch {
    $statusCode = [int]$_.Exception.Response.StatusCode
    $stream = [System.IO.StreamReader]::new($_.Exception.Response.GetResponseStream())
    $stream.BaseStream.Position = 0
    $err = $stream.ReadToEnd()
    $stream.Close()
    Write-Host "[$statusCode] $err" -ForegroundColor Red
}