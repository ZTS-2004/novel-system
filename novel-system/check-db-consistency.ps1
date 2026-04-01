$ErrorActionPreference = "Continue"
$Host.UI.RawUI.WindowTitle = "Database Consistency Check"

$MySQLUser = "root"
$MySQLPassword = "123456"
$MySQLDatabase = "novel_system"
$MySQLHost = "localhost"

$PassCount = 0
$FailCount = 0
$WarningCount = 0

function Invoke-MySQLQuery {
    param(
        [string]$Query,
        [string]$Database = $MySQLDatabase
    )
    
    $mysqlPath = "mysql"
    $arguments = "-h$MySQLHost", "-u$MySQLUser", "-p$MySQLPassword", "-D$Database", "-e", $Query, "-N", "-s"
    
    try {
        $result = & $mysqlPath $arguments 2>&1 | Where-Object { $_ -notmatch "Warning" }
        if ($LASTEXITCODE -eq 0) {
            return $result
        } else {
            Write-Host "[SQL ERROR] $result" -ForegroundColor Red
            return $null
        }
    } catch {
        Write-Host "[SQL ERROR] $($_.Exception.Message)" -ForegroundColor Red
        return $null
    }
}

function Test-Consistency {
    param(
        [string]$Name,
        [string]$Query,
        [string]$ExpectedResult = "0"
    )
    
    $result = Invoke-MySQLQuery -Query $Query
    if ($null -eq $result) {
        $script:FailCount++
        Write-Host "[ERROR] $Name - Query failed" -ForegroundColor Red
        return
    }
    
    $count = ($result | Select-Object -First 1).ToString().Trim()
    if ($count -eq $ExpectedResult -or [string]::IsNullOrWhiteSpace($count)) {
        $script:PassCount++
        Write-Host "[PASS] $Name" -ForegroundColor Green
    } else {
        $script:WarningCount++
        Write-Host "[WARN] $Name - Found $count records" -ForegroundColor Yellow
    }
}

Write-Host "========================================" -ForegroundColor Cyan
Write-Host "  Database Consistency Check" -ForegroundColor Cyan
Write-Host "========================================" -ForegroundColor Cyan
Write-Host "Database: $MySQLDatabase" -ForegroundColor Gray
Write-Host "Time: $(Get-Date -Format 'yyyy-MM-dd HH:mm:ss')" -ForegroundColor Gray

Write-Host "`n[1] Foreign Key Consistency" -ForegroundColor Yellow

Test-Consistency -Name "Chapters with missing novel" -Query "SELECT COUNT(*) FROM chapter c WHERE NOT EXISTS (SELECT 1 FROM novel n WHERE n.id = c.novel_id)"
Test-Consistency -Name "Comments with missing user" -Query "SELECT COUNT(*) FROM comment c WHERE NOT EXISTS (SELECT 1 FROM user u WHERE u.id = c.user_id)"
Test-Consistency -Name "Comments with missing novel" -Query "SELECT COUNT(*) FROM comment c WHERE NOT EXISTS (SELECT 1 FROM novel n WHERE n.id = c.novel_id)"
Test-Consistency -Name "Favorites with missing user" -Query "SELECT COUNT(*) FROM favorite f WHERE NOT EXISTS (SELECT 1 FROM user u WHERE u.id = f.user_id)"
Test-Consistency -Name "Favorites with missing novel" -Query "SELECT COUNT(*) FROM favorite f WHERE NOT EXISTS (SELECT 1 FROM novel n WHERE n.id = f.novel_id)"
Test-Consistency -Name "Purchases with missing user" -Query "SELECT COUNT(*) FROM purchase p WHERE NOT EXISTS (SELECT 1 FROM user u WHERE u.id = p.user_id)"
Test-Consistency -Name "Purchases with missing novel" -Query "SELECT COUNT(*) FROM purchase p WHERE NOT EXISTS (SELECT 1 FROM novel n WHERE n.id = p.novel_id)"
Test-Consistency -Name "Recharges with missing user" -Query "SELECT COUNT(*) FROM recharge r WHERE NOT EXISTS (SELECT 1 FROM user u WHERE u.id = r.user_id)"
Test-Consistency -Name "Author applies with missing user" -Query "SELECT COUNT(*) FROM author_apply a WHERE NOT EXISTS (SELECT 1 FROM user u WHERE u.id = a.user_id)"
Test-Consistency -Name "Novels with missing author" -Query "SELECT COUNT(*) FROM novel n WHERE n.author_id IS NOT NULL AND NOT EXISTS (SELECT 1 FROM user u WHERE u.id = n.author_id)"
Test-Consistency -Name "Monthly tickets with missing user" -Query "SELECT COUNT(*) FROM monthly_ticket m WHERE NOT EXISTS (SELECT 1 FROM user u WHERE u.id = m.user_id)"
Test-Consistency -Name "Monthly tickets with missing novel" -Query "SELECT COUNT(*) FROM monthly_ticket m WHERE NOT EXISTS (SELECT 1 FROM novel n WHERE n.id = m.novel_id)"
Test-Consistency -Name "Ratings with missing user" -Query "SELECT COUNT(*) FROM rating r WHERE NOT EXISTS (SELECT 1 FROM user u WHERE u.id = r.user_id)"
Test-Consistency -Name "Ratings with missing novel" -Query "SELECT COUNT(*) FROM rating r WHERE NOT EXISTS (SELECT 1 FROM novel n WHERE n.id = r.novel_id)"
Test-Consistency -Name "Reading history with missing user" -Query "SELECT COUNT(*) FROM reading_history r WHERE NOT EXISTS (SELECT 1 FROM user u WHERE u.id = r.user_id)"
Test-Consistency -Name "Reading history with missing novel" -Query "SELECT COUNT(*) FROM reading_history r WHERE NOT EXISTS (SELECT 1 FROM novel n WHERE n.id = r.novel_id)"
Test-Consistency -Name "Notifications with missing user" -Query "SELECT COUNT(*) FROM notification n WHERE NOT EXISTS (SELECT 1 FROM user u WHERE u.id = n.user_id)"

Write-Host "`n[2] Data Integrity Check" -ForegroundColor Yellow

Test-Consistency -Name "Users with negative balance" -Query "SELECT COUNT(*) FROM user WHERE balance < 0"
Test-Consistency -Name "Novels with negative price" -Query "SELECT COUNT(*) FROM novel WHERE price < 0"
Test-Consistency -Name "Chapters with negative word count" -Query "SELECT COUNT(*) FROM chapter WHERE word_count < 0"
Test-Consistency -Name "Recharges with negative amount" -Query "SELECT COUNT(*) FROM recharge WHERE amount < 0"
Test-Consistency -Name "Purchases with negative amount" -Query "SELECT COUNT(*) FROM purchase WHERE amount < 0"
Test-Consistency -Name "Ratings outside valid range" -Query "SELECT COUNT(*) FROM rating WHERE score < 1 OR score > 5"

Write-Host "`n[3] Status Consistency Check" -ForegroundColor Yellow

Test-Consistency -Name "Novels with invalid status" -Query "SELECT COUNT(*) FROM novel WHERE status NOT IN (0, 1, 2)"
Test-Consistency -Name "Chapters with invalid status" -Query "SELECT COUNT(*) FROM chapter WHERE status NOT IN (0, 1, 2)"
Test-Consistency -Name "Users with invalid status" -Query "SELECT COUNT(*) FROM user WHERE status NOT IN (0, 1)"
Test-Consistency -Name "Comments with invalid status" -Query "SELECT COUNT(*) FROM comment WHERE status NOT IN (0, 1)"
Test-Consistency -Name "Author applies with invalid status" -Query "SELECT COUNT(*) FROM author_apply WHERE status NOT IN (0, 1, 2)"
Test-Consistency -Name "Recharges with invalid status" -Query "SELECT COUNT(*) FROM recharge WHERE status NOT IN (0, 1, 2)"

Write-Host "`n[4] Business Logic Consistency" -ForegroundColor Yellow

Test-Consistency -Name "Novels without chapters" -Query "SELECT COUNT(*) FROM novel n WHERE n.status = 1 AND NOT EXISTS (SELECT 1 FROM chapter c WHERE c.novel_id = n.id AND c.status = 1)"
Test-Consistency -Name "Duplicate user favorites" -Query "SELECT COUNT(*) - COUNT(DISTINCT CONCAT(user_id, '_', novel_id)) FROM favorite"
Test-Consistency -Name "Duplicate user purchases" -Query "SELECT COUNT(*) - COUNT(DISTINCT CONCAT(user_id, '_', novel_id)) FROM purchase"
Test-Consistency -Name "Duplicate user ratings" -Query "SELECT COUNT(*) - COUNT(DISTINCT CONCAT(user_id, '_', novel_id)) FROM rating"
Test-Consistency -Name "Authors without novels" -Query "SELECT COUNT(*) FROM user u WHERE u.role = 'AUTHOR' AND NOT EXISTS (SELECT 1 FROM novel n WHERE n.author_id = u.id)"

Write-Host "`n[5] Data Statistics" -ForegroundColor Yellow

$totalUsers = Invoke-MySQLQuery -Query "SELECT COUNT(*) FROM user"
$totalNovels = Invoke-MySQLQuery -Query "SELECT COUNT(*) FROM novel"
$totalChapters = Invoke-MySQLQuery -Query "SELECT COUNT(*) FROM chapter"
$totalComments = Invoke-MySQLQuery -Query "SELECT COUNT(*) FROM comment"
$totalPurchases = Invoke-MySQLQuery -Query "SELECT COUNT(*) FROM purchase"
$totalRecharges = Invoke-MySQLQuery -Query "SELECT COUNT(*) FROM recharge"

Write-Host "Total Users: $totalUsers" -ForegroundColor White
Write-Host "Total Novels: $totalNovels" -ForegroundColor White
Write-Host "Total Chapters: $totalChapters" -ForegroundColor White
Write-Host "Total Comments: $totalComments" -ForegroundColor White
Write-Host "Total Purchases: $totalPurchases" -ForegroundColor White
Write-Host "Total Recharges: $totalRecharges" -ForegroundColor White

Write-Host "`n========================================" -ForegroundColor Cyan
Write-Host "  Check Summary" -ForegroundColor Cyan
Write-Host "========================================" -ForegroundColor Cyan
$totalChecks = $PassCount + $WarningCount + $FailCount

Write-Host "Total Checks: $totalChecks" -ForegroundColor White
Write-Host "Passed: $PassCount" -ForegroundColor Green
Write-Host "Warnings: $WarningCount" -ForegroundColor Yellow
Write-Host "Failed: $FailCount" -ForegroundColor Red

if ($FailCount -eq 0 -and $WarningCount -eq 0) {
    Write-Host "`nDatabase consistency check passed!" -ForegroundColor Green
} elseif ($FailCount -eq 0) {
    Write-Host "`nDatabase consistency check completed with warnings." -ForegroundColor Yellow
} else {
    Write-Host "`nDatabase consistency check failed!" -ForegroundColor Red
}
