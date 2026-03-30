$baseUrl = "http://localhost:8107/api"

Write-Host "=== 验证章节购买后是否可读 ===" -ForegroundColor Cyan

Write-Host "`n--- 1. 登录 ---" -ForegroundColor Yellow
$login = Invoke-RestMethod -Uri "$baseUrl/users/login" -Method POST -ContentType "application/json" -Body (@{username="reader01";password="111111"} | ConvertTo-Json -Compress)
$token = $login.data.token
Write-Host "OK" -ForegroundColor Green

Write-Host "`n--- 2. 购买小说ID=1 ---" -ForegroundColor Yellow
$r = Invoke-RestMethod -Uri "$baseUrl/users/me/purchases" -Method POST -ContentType "application/json" -Headers @{Authorization="Bearer $token"} -Body (@{novelId=1} | ConvertTo-Json -Compress) -ErrorAction SilentlyContinue
Write-Host "[$($r.code)] $($r.message)" -ForegroundColor $(if($r.code -eq 201){"Green"}else{"Yellow"})

Write-Host "`n--- 3. 购买后读取章节内容 ---" -ForegroundColor Yellow
try {
    $r = Invoke-RestMethod -Uri "$baseUrl/novels/1/chapters/1" -Method GET -ContentType "application/json" -Headers @{Authorization="Bearer $token"}
    Write-Host "[$($r.code)] $($r.message)" -ForegroundColor Green
    if ($r.data -and $r.data.content) {
        Write-Host "Content preview: $($r.data.content.Substring(0, [Math]::Min(80, $r.data.content.Length)))..." -ForegroundColor Gray
    }
} catch {
    $statusCode = [int]$_.Exception.Response.StatusCode
    $stream = [System.IO.StreamReader]::new($_.Exception.Response.GetResponseStream())
    $stream.BaseStream.Position = 0
    $err = $stream.ReadToEnd()
    $stream.Close()
    Write-Host "[$statusCode] $err" -ForegroundColor Red
}

Write-Host "`n--- 4. 测试免费小说章节 ---" -ForegroundColor Yellow
$r = Invoke-RestMethod -Uri "$baseUrl/novels" -Method GET -ContentType "application/json" -ErrorAction SilentlyContinue
if ($r.code -eq 200 -and $r.data.records.Count -gt 0) {
    $freeNovel = $r.data.records | Where-Object { $_.price -eq 0 } | Select-Object -First 1
    if ($freeNovel) {
        Write-Host "Found free novel ID: $($freeNovel.id), Title: $($freeNovel.title)" -ForegroundColor Cyan
        try {
            $r = Invoke-RestMethod -Uri "$baseUrl/novels/$($freeNovel.id)/chapters/1" -Method GET -ContentType "application/json" -Headers @{Authorization="Bearer $token"}
            Write-Host "[$($r.code)] 获取免费章节: $($r.message)" -ForegroundColor Green
        } catch {
            Write-Host "免费章节访问异常" -ForegroundColor Red
        }
    } else {
        Write-Host "没有找到免费小说" -ForegroundColor Yellow
    }
}