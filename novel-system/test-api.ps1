# Novel System API Test Script
$baseUrl = "http://localhost:8098/api"
$adminToken = ""
$userToken = ""
$csrfToken = "test-csrf-token"

Write-Host "========================================" -ForegroundColor Cyan
Write-Host "   Novel System API Test" -ForegroundColor Cyan
Write-Host "========================================" -ForegroundColor Cyan
Write-Host ""

# Test 1: Health Check
Write-Host "[Test 1] Health Check" -ForegroundColor Yellow
try {
    $response = Invoke-WebRequest -Uri "$baseUrl/health" -Method GET -UseBasicParsing
    Write-Host "PASS - Health Check OK" -ForegroundColor Green
} catch {
    Write-Host "FAIL - $($_.Exception.Message)" -ForegroundColor Red
}
Write-Host ""

# Test 2: Admin Login
Write-Host "[Test 2] Admin Login (admin/111111)" -ForegroundColor Yellow
try {
    $body = @{username='admin';password='111111'} | ConvertTo-Json
    $headers = @{'X-CSRF-Token'=$csrfToken}
    $response = Invoke-WebRequest -Uri "$baseUrl/auth/login" -Method POST -Body $body -ContentType "application/json" -Headers $headers -UseBasicParsing
    $data = $response.Content | ConvertFrom-Json
    $adminToken = $data.data.token
    Write-Host "PASS - Admin Login Success" -ForegroundColor Green
} catch {
    Write-Host "FAIL - $($_.Exception.Message)" -ForegroundColor Red
}
Write-Host ""

# Test 3: User Login
Write-Host "[Test 3] User Login (reader01/111111)" -ForegroundColor Yellow
try {
    $body = @{username='reader01';password='111111'} | ConvertTo-Json
    $headers = @{'X-CSRF-Token'=$csrfToken}
    $response = Invoke-WebRequest -Uri "$baseUrl/auth/login" -Method POST -Body $body -ContentType "application/json" -Headers $headers -UseBasicParsing
    $data = $response.Content | ConvertFrom-Json
    $userToken = $data.data.token
    Write-Host "PASS - User Login Success" -ForegroundColor Green
} catch {
    Write-Host "FAIL - $($_.Exception.Message)" -ForegroundColor Red
}
Write-Host ""

# Test 4: Get Novel List
Write-Host "[Test 4] Get Novel List" -ForegroundColor Yellow
try {
    $response = Invoke-WebRequest -Uri "$baseUrl/novels?page=1&size=10" -Method GET -UseBasicParsing
    $data = $response.Content | ConvertFrom-Json
    Write-Host "PASS - Total: $($data.data.total), Count: $($data.data.records.Count)" -ForegroundColor Green
} catch {
    Write-Host "FAIL - $($_.Exception.Message)" -ForegroundColor Red
}
Write-Host ""

# Test 5: Get Novel Detail
Write-Host "[Test 5] Get Novel Detail (ID: 1)" -ForegroundColor Yellow
try {
    $response = Invoke-WebRequest -Uri "$baseUrl/novels/1" -Method GET -UseBasicParsing
    $data = $response.Content | ConvertFrom-Json
    Write-Host "PASS - Title: $($data.data.title)" -ForegroundColor Green
} catch {
    Write-Host "FAIL - $($_.Exception.Message)" -ForegroundColor Red
}
Write-Host ""

# Test 6: Get Chapter List
Write-Host "[Test 6] Get Chapter List (Novel ID: 1)" -ForegroundColor Yellow
try {
    $response = Invoke-WebRequest -Uri "$baseUrl/novels/1/chapters?page=1&size=5" -Method GET -UseBasicParsing
    $data = $response.Content | ConvertFrom-Json
    Write-Host "PASS - Total: $($data.data.total)" -ForegroundColor Green
} catch {
    Write-Host "FAIL - $($_.Exception.Message)" -ForegroundColor Red
}
Write-Host ""

# Test 7: Get Chapter Content
Write-Host "[Test 7] Get Chapter Content (Chapter ID: 1)" -ForegroundColor Yellow
try {
    $headers = @{'Authorization'="Bearer $userToken"}
    $response = Invoke-WebRequest -Uri "$baseUrl/chapters/1" -Method GET -Headers $headers -UseBasicParsing
    $data = $response.Content | ConvertFrom-Json
    Write-Host "PASS - Chapter: $($data.data.title)" -ForegroundColor Green
} catch {
    Write-Host "FAIL - $($_.Exception.Message)" -ForegroundColor Red
}
Write-Host ""

# Test 8: User Recharge
Write-Host "[Test 8] User Recharge (100 yuan)" -ForegroundColor Yellow
try {
    $headers = @{'Authorization'="Bearer $userToken";'X-CSRF-Token'=$csrfToken}
    $body = @{amount=100} | ConvertTo-Json
    $response = Invoke-WebRequest -Uri "$baseUrl/users/me/recharge" -Method POST -Body $body -ContentType "application/json" -Headers $headers -UseBasicParsing
    $data = $response.Content | ConvertFrom-Json
    Write-Host "PASS - New Balance: $($data.data.balance)" -ForegroundColor Green
} catch {
    Write-Host "FAIL - $($_.Exception.Message)" -ForegroundColor Red
}
Write-Host ""

# Test 9: Get User Wallet
Write-Host "[Test 9] Get User Wallet" -ForegroundColor Yellow
try {
    $headers = @{'Authorization'="Bearer $userToken"}
    $response = Invoke-WebRequest -Uri "$baseUrl/users/me/wallet" -Method GET -Headers $headers -UseBasicParsing
    $data = $response.Content | ConvertFrom-Json
    Write-Host "PASS - Balance: $($data.data.balance)" -ForegroundColor Green
} catch {
    Write-Host "FAIL - $($_.Exception.Message)" -ForegroundColor Red
}
Write-Host ""

# Test 10: Purchase Chapter
Write-Host "[Test 10] Purchase Chapter (Chapter ID: 2)" -ForegroundColor Yellow
try {
    $headers = @{'Authorization'="Bearer $userToken";'X-CSRF-Token'=$csrfToken}
    $body = @{chapterId=2} | ConvertTo-Json
    $response = Invoke-WebRequest -Uri "$baseUrl/users/me/purchase" -Method POST -Body $body -ContentType "application/json" -Headers $headers -UseBasicParsing
    $data = $response.Content | ConvertFrom-Json
    Write-Host "PASS - Remaining Balance: $($data.data.balance)" -ForegroundColor Green
} catch {
    Write-Host "FAIL - $($_.Exception.Message)" -ForegroundColor Red
}
Write-Host ""

# Test 11: Add Comment
Write-Host "[Test 11] Add Comment (Novel ID: 1)" -ForegroundColor Yellow
try {
    $headers = @{'Authorization'="Bearer $userToken";'X-CSRF-Token'=$csrfToken}
    $body = @{novelId=1;content='Great novel! Highly recommended!';rating=5} | ConvertTo-Json
    $response = Invoke-WebRequest -Uri "$baseUrl/comments" -Method POST -Body $body -ContentType "application/json" -Headers $headers -UseBasicParsing
    $data = $response.Content | ConvertFrom-Json
    Write-Host "PASS - Comment ID: $($data.data.id)" -ForegroundColor Green
} catch {
    Write-Host "FAIL - $($_.Exception.Message)" -ForegroundColor Red
}
Write-Host ""

# Test 12: Get Novel Comments
Write-Host "[Test 12] Get Novel Comments (Novel ID: 1)" -ForegroundColor Yellow
try {
    $response = Invoke-WebRequest -Uri "$baseUrl/novels/1/comments?page=1&size=5" -Method GET -UseBasicParsing
    $data = $response.Content | ConvertFrom-Json
    Write-Host "PASS - Total: $($data.data.total)" -ForegroundColor Green
} catch {
    Write-Host "FAIL - $($_.Exception.Message)" -ForegroundColor Red
}
Write-Host ""

# Test 13: Add Rating
Write-Host "[Test 13] Add Rating (Novel ID: 2)" -ForegroundColor Yellow
try {
    $headers = @{'Authorization'="Bearer $userToken";'X-CSRF-Token'=$csrfToken}
    $body = @{score=4} | ConvertTo-Json
    $response = Invoke-WebRequest -Uri "$baseUrl/novels/2/rating" -Method POST -Body $body -ContentType "application/json" -Headers $headers -UseBasicParsing
    $data = $response.Content | ConvertFrom-Json
    Write-Host "PASS - Average Score: $($data.data.averageScore)" -ForegroundColor Green
} catch {
    Write-Host "FAIL - $($_.Exception.Message)" -ForegroundColor Red
}
Write-Host ""

# Test 14: Add Favorite
Write-Host "[Test 14] Add Favorite (Novel ID: 3)" -ForegroundColor Yellow
try {
    $headers = @{'Authorization'="Bearer $userToken";'X-CSRF-Token'=$csrfToken}
    $body = @{novelId=3} | ConvertTo-Json
    $response = Invoke-WebRequest -Uri "$baseUrl/users/me/favorites" -Method POST -Body $body -ContentType "application/json" -Headers $headers -UseBasicParsing
    $data = $response.Content | ConvertFrom-Json
    Write-Host "PASS - Favorite added" -ForegroundColor Green
} catch {
    Write-Host "FAIL - $($_.Exception.Message)" -ForegroundColor Red
}
Write-Host ""

# Test 15: Get User Favorites
Write-Host "[Test 15] Get User Favorites" -ForegroundColor Yellow
try {
    $headers = @{'Authorization'="Bearer $userToken"}
    $response = Invoke-WebRequest -Uri "$baseUrl/users/me/favorites?page=1&size=10" -Method GET -Headers $headers -UseBasicParsing
    $data = $response.Content | ConvertFrom-Json
    Write-Host "PASS - Total: $($data.data.total)" -ForegroundColor Green
} catch {
    Write-Host "FAIL - $($_.Exception.Message)" -ForegroundColor Red
}
Write-Host ""

# Test 16: Get Hot Ranking
Write-Host "[Test 16] Get Hot Ranking" -ForegroundColor Yellow
try {
    $response = Invoke-WebRequest -Uri "$baseUrl/ranking/hot" -Method GET -UseBasicParsing
    $data = $response.Content | ConvertFrom-Json
    Write-Host "PASS - Hot Novels: $($data.data.Count)" -ForegroundColor Green
} catch {
    Write-Host "FAIL - $($_.Exception.Message)" -ForegroundColor Red
}
Write-Host ""

# Test 17: Get New Recommend
Write-Host "[Test 17] Get New Recommend" -ForegroundColor Yellow
try {
    $response = Invoke-WebRequest -Uri "$baseUrl/recommend/new" -Method GET -UseBasicParsing
    $data = $response.Content | ConvertFrom-Json
    Write-Host "PASS - Recommended: $($data.data.Count)" -ForegroundColor Green
} catch {
    Write-Host "FAIL - $($_.Exception.Message)" -ForegroundColor Red
}
Write-Host ""

# Test 18: Admin - Get Review List
Write-Host "[Test 18] Admin - Get Novel Review List" -ForegroundColor Yellow
try {
    $headers = @{'Authorization'="Bearer $adminToken"}
    $response = Invoke-WebRequest -Uri "$baseUrl/admin/novels/review?page=1&size=10" -Method GET -Headers $headers -UseBasicParsing
    $data = $response.Content | ConvertFrom-Json
    Write-Host "PASS - Pending Reviews: $($data.data.total)" -ForegroundColor Green
} catch {
    Write-Host "FAIL - $($_.Exception.Message)" -ForegroundColor Red
}
Write-Host ""

# Test 19: Admin - Get Stats
Write-Host "[Test 19] Admin - Get Platform Stats" -ForegroundColor Yellow
try {
    $headers = @{'Authorization'="Bearer $adminToken"}
    $response = Invoke-WebRequest -Uri "$baseUrl/admin/stats" -Method GET -Headers $headers -UseBasicParsing
    $data = $response.Content | ConvertFrom-Json
    Write-Host "PASS - Users: $($data.data.userCount), Novels: $($data.data.novelCount)" -ForegroundColor Green
} catch {
    Write-Host "FAIL - $($_.Exception.Message)" -ForegroundColor Red
}
Write-Host ""

# Test 20: Search Novels
Write-Host "[Test 20] Search Novels (keyword: 斗破)" -ForegroundColor Yellow
try {
    $response = Invoke-WebRequest -Uri "$baseUrl/search?keyword=斗破&page=1&size=10" -Method GET -UseBasicParsing
    $data = $response.Content | ConvertFrom-Json
    Write-Host "PASS - Results: $($data.data.total)" -ForegroundColor Green
} catch {
    Write-Host "FAIL - $($_.Exception.Message)" -ForegroundColor Red
}
Write-Host ""

Write-Host "========================================" -ForegroundColor Cyan
Write-Host "   Test Complete" -ForegroundColor Cyan
Write-Host "========================================" -ForegroundColor Cyan
