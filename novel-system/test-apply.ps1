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
Write-Host "Step 2: Check author apply status" -ForegroundColor Cyan
try {
    $r = Invoke-RestMethod -Uri "$baseUrl/authors/apply/status" -Method GET -ContentType "application/json" -Headers @{Authorization="Bearer $token"}
    Write-Host "[$($r.code)] $($r.message)" -ForegroundColor Green
    if ($r.data) { Write-Host "Data: $($r.data | ConvertTo-Json -Compress)" -ForegroundColor Gray }
} catch {
    $statusCode = [int]$_.Exception.Response.StatusCode
    $err = [System.IO.StreamReader]::new($_.Exception.Response.GetResponseStream()).ReadToEnd()
    Write-Host "[$statusCode] Response: $err" -ForegroundColor Red
}

Write-Host ""
Write-Host "Step 3: Apply author with valid penName" -ForegroundColor Cyan
$body = @{penName="TestAuthor";reason="I want to be an author"} | ConvertTo-Json -Compress
try {
    $r = Invoke-RestMethod -Uri "$baseUrl/authors/apply" -Method POST -ContentType "application/json" -Headers @{Authorization="Bearer $token"} -Body $body
    Write-Host "[$($r.code)] $($r.message)" -ForegroundColor Green
} catch {
    $statusCode = [int]$_.Exception.Response.StatusCode
    $err = [System.IO.StreamReader]::new($_.Exception.Response.GetResponseStream()).ReadToEnd()
    Write-Host "[$statusCode] Response: $err" -ForegroundColor Red
}

Write-Host ""
Write-Host "Step 4: Apply author WITHOUT penName (should return 400)" -ForegroundColor Cyan
$body = @{reason="No penName provided"} | ConvertTo-Json -Compress
try {
    $r = Invoke-RestMethod -Uri "$baseUrl/authors/apply" -Method POST -ContentType "application/json" -Headers @{Authorization="Bearer $token"} -Body $body
    Write-Host "[$($r.code)] $($r.message)" -ForegroundColor Green
} catch {
    $statusCode = [int]$_.Exception.Response.StatusCode
    $err = [System.IO.StreamReader]::new($_.Exception.Response.GetResponseStream()).ReadToEnd()
    Write-Host "[$statusCode] Response: $err" -ForegroundColor Red
}