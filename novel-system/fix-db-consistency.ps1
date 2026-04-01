$ErrorActionPreference = "Stop"
$Host.UI.RawUI.WindowTitle = "Database Consistency Fix"

$MySQLUser = "root"
$MySQLPassword = "123456"
$MySQLDatabase = "novel_system"
$MySQLHost = "localhost"

function Invoke-MySQLQuery {
    param(
        [string]$Query,
        [string]$Database = $MySQLDatabase
    )
    
    $mysqlPath = "mysql"
    $arguments = "-h$MySQLHost", "-u$MySQLUser", "-p$MySQLPassword", "-D$Database", "-e", $Query, "-N", "-s"
    
    try {
        $output = & $mysqlPath $arguments 2>&1
        $result = $output | Where-Object { $_ -notmatch "Warning" -and $_ -notmatch "insecure" }
        if ($LASTEXITCODE -eq 0) {
            return $result
        } else {
            return $null
        }
    } catch {
        return $null
    }
}

function Invoke-MySQLUpdate {
    param(
        [string]$Query,
        [string]$Description
    )
    
    $mysqlPath = "mysql"
    $arguments = "-h$MySQLHost", "-u$MySQLUser", "-p$MySQLPassword", "-D$MySQLDatabase", "-e", $Query
    
    try {
        $output = & $mysqlPath $arguments 2>&1
        $errors = $output | Where-Object { $_ -match "ERROR" }
        if ($LASTEXITCODE -eq 0 -and [string]::IsNullOrEmpty($errors)) {
            Write-Host "[FIXED] $Description" -ForegroundColor Green
            return $true
        } else {
            Write-Host "[FAILED] $Description" -ForegroundColor Red
            return $false
        }
    } catch {
        Write-Host "[FAILED] $Description" -ForegroundColor Red
        return $false
    }
}

Write-Host "========================================" -ForegroundColor Cyan
Write-Host "  Database Consistency Fix" -ForegroundColor Cyan
Write-Host "========================================" -ForegroundColor Cyan
Write-Host "Database: $MySQLDatabase" -ForegroundColor Gray
Write-Host "Time: $(Get-Date -Format 'yyyy-MM-dd HH:mm:ss')" -ForegroundColor Gray

Write-Host "`n[1] Fixing Monthly Tickets with Missing Novel" -ForegroundColor Yellow
Invoke-MySQLUpdate -Query "DELETE FROM monthly_ticket WHERE novel_id NOT IN (SELECT id FROM novel)" -Description "Deleted monthly tickets with missing novel"

Write-Host "`n[2] Fixing Ratings Outside Valid Range" -ForegroundColor Yellow
Invoke-MySQLUpdate -Query "UPDATE rating SET score = 1 WHERE score < 1" -Description "Fixed ratings below 1"
Invoke-MySQLUpdate -Query "UPDATE rating SET score = 5 WHERE score > 5" -Description "Fixed ratings above 5"

Write-Host "`n[3] Fixing Duplicate User Purchases" -ForegroundColor Yellow
Invoke-MySQLUpdate -Query "DELETE p1 FROM purchase p1 INNER JOIN purchase p2 WHERE p1.id > p2.id AND p1.user_id = p2.user_id AND p1.novel_id = p2.novel_id" -Description "Removed duplicate purchase records"

Write-Host "`n[4] Checking Novels Without Chapters" -ForegroundColor Yellow
$novelsWithoutChapters = Invoke-MySQLQuery -Query "SELECT GROUP_CONCAT(id) FROM novel WHERE status = 1 AND NOT EXISTS (SELECT 1 FROM chapter c WHERE c.novel_id = novel.id AND c.status = 1)"
if ($novelsWithoutChapters) {
    Write-Host "Novels without chapters (IDs): $novelsWithoutChapters" -ForegroundColor Yellow
}
Write-Host "Note: These novels are approved but have no approved chapters. This may be intentional for new novels." -ForegroundColor Gray

Write-Host "`n[5] Checking Authors Without Novels" -ForegroundColor Yellow
$authorsWithoutNovels = Invoke-MySQLQuery -Query "SELECT COUNT(*) FROM user u WHERE u.role = 'AUTHOR' AND NOT EXISTS (SELECT 1 FROM novel n WHERE n.author_id = u.id)"
if ($authorsWithoutNovels) {
    Write-Host "Authors without novels: $authorsWithoutNovels" -ForegroundColor Yellow
}
Write-Host "Note: These are authors who haven't published any novels yet. This is normal for new authors." -ForegroundColor Gray

Write-Host "`n========================================" -ForegroundColor Cyan
Write-Host "  Fix Summary" -ForegroundColor Cyan
Write-Host "========================================" -ForegroundColor Cyan
Write-Host "Fixed issues:" -ForegroundColor Green
Write-Host "  - Monthly tickets with missing novel" -ForegroundColor White
Write-Host "  - Ratings outside valid range" -ForegroundColor White
Write-Host "  - Duplicate user purchases" -ForegroundColor White
Write-Host "`nInformational (no fix required):" -ForegroundColor Yellow
Write-Host "  - Novels without chapters (may be new novels)" -ForegroundColor White
Write-Host "  - Authors without novels (may be new authors)" -ForegroundColor White
