# AI Bug Auto Detection and Fix Tool

param(
    [switch]$All,
    [switch]$Static,
    [switch]$Test,
    [switch]$Pattern,
    [switch]$AutoFix,
    [switch]$Report
)

$ErrorActionPreference = "Continue"
$ProjectRoot = "c:\Users\ZTS\Desktop\novel-system\backend"

function Write-Step {
    param([string]$Message)
    Write-Host "`n========================================" -ForegroundColor Cyan
    Write-Host " $Message" -ForegroundColor Cyan
    Write-Host "========================================`n" -ForegroundColor Cyan
}

function Write-Success {
    param([string]$Message)
    Write-Host "[OK] $Message" -ForegroundColor Green
}

function Write-ErrorMsg {
    param([string]$Message)
    Write-Host "[ERROR] $Message" -ForegroundColor Red
}

function Write-Warn {
    param([string]$Message)
    Write-Host "[WARN] $Message" -ForegroundColor Yellow
}

function Run-StaticAnalysis {
    Write-Step "Static Code Analysis (SpotBugs)"

    Set-Location $ProjectRoot
    $mvnCmd = "C:\Work\apachemaven3.9.14bin\apachemaven3.9.14\bin\mvn.cmd"

    Write-Host "Running SpotBugs analysis..." -ForegroundColor Yellow
    & $mvnCmd spotbugs:check -DskipTests 2>$null

    if ($LASTEXITCODE -eq 0) {
        Write-Success "SpotBugs analysis completed"
    } else {
        Write-ErrorMsg "SpotBugs found issues (ignored, continuing)"
    }

    Write-Host "Running compile check..." -ForegroundColor Yellow
    & $mvnCmd compile -q 2>$null

    if ($LASTEXITCODE -eq 0) {
        Write-Success "Compile check passed"
    } else {
        Write-ErrorMsg "Compile failed, please check code"
    }
}

function Run-UnitTests {
    Write-Step "Running Unit Tests"

    Set-Location $ProjectRoot
    $mvnCmd = "C:\Work\apachemaven3.9.14bin\apachemaven3.9.14\bin\mvn.cmd"

    Write-Host "Executing tests..." -ForegroundColor Yellow
    & $mvnCmd test -Dtest=*Test 2>$null

    if ($LASTEXITCODE -eq 0) {
        Write-Success "All tests passed"
    } else {
        Write-ErrorMsg "Some tests failed"
    }
}

function Get-FileContent {
    param([string]$Path, [string]$Pattern)
    $results = @()
    Get-ChildItem -Path $Path -Filter "*.java" -Recurse | ForEach-Object {
        $content = Get-Content $_.FullName -Raw -ErrorAction SilentlyContinue
        if ($content -match $Pattern) {
            $lines = $content -split "`n"
            for ($i = 0; $i -lt $lines.Count; $i++) {
                if ($lines[$i] -match $Pattern) {
                    $results += [PSCustomObject]@{
                        File = $_.FullName
                        LineNumber = $i + 1
                        Line = $lines[$i].Trim()
                    }
                }
            }
        }
    }
    return $results
}

function Scan-PatternBugs {
    Write-Step "Pattern-based Bug Detection"

    $bugs = @()
    $javaPath = "$ProjectRoot\src\main\java\com\novel"

    Write-Host "`n[1] Checking null pointer risks..." -ForegroundColor Yellow
    $nullChecks = Get-FileContent -Path $javaPath -Pattern "\.(get|selectById)\("
    if ($nullChecks -and $nullChecks.Count -gt 0) {
        $bugs += "Potential null pointer: $($nullChecks.Count) locations"
        $nullChecks | Select-Object -First 5 | ForEach-Object { Write-Host "  - $($_.File):$($_.LineNumber)" -ForegroundColor Red }
    } else {
        Write-Success "No obvious null pointer risks found"
    }

    Write-Host "`n[2] Checking SQL injection risks..." -ForegroundColor Yellow
    $mapperPath = "$ProjectRoot\src\main\java\com\novel\mapper"
    $sqlRisks = Get-FileContent -Path $mapperPath -Pattern "@Query.*\+"
    if ($sqlRisks -and $sqlRisks.Count -gt 0) {
        $bugs += "Potential SQL injection: $($sqlRisks.Count) locations"
        $sqlRisks | Select-Object -First 5 | ForEach-Object { Write-Host "  - $($_.File):$($_.LineNumber)" -ForegroundColor Red }
    } else {
        Write-Success "No SQL injection risks found"
    }

    Write-Host "`n[3] Checking transaction annotations..." -ForegroundColor Yellow
    $servicePath = "$ProjectRoot\src\main\java\com\novel\service\impl"
    $transactionChecks = Get-FileContent -Path $servicePath -Pattern "@Transactional"
    if ($transactionChecks -and $transactionChecks.Count -gt 0) {
        Write-Success "Transaction annotations found: $($transactionChecks.Count) locations"
    } else {
        Write-Warn "No @Transactional annotations found in service layer"
    }

    Write-Host "`n[4] Checking exception handling..." -ForegroundColor Yellow
    $controllerPath = "$ProjectRoot\src\main\java\com\novel\controller"
    $exceptionChecks = Get-FileContent -Path $controllerPath -Pattern "catch\s*\(\s*Exception"
    if ($exceptionChecks -and $exceptionChecks.Count -gt 0) {
        Write-Success "Exception handling exists: $($exceptionChecks.Count) locations"
    } else {
        Write-Warn "No exception handling found in controllers"
    }

    Write-Host "`n[5] Checking logging..." -ForegroundColor Yellow
    $logChecks = Get-FileContent -Path $servicePath -Pattern "log\.(info|error|debug|warn)"
    if ($logChecks -and $logChecks.Count -gt 0) {
        Write-Success "Logging found: $($logChecks.Count) locations"
    } else {
        Write-Warn "Service layer lacks logging"
    }

    Write-Host "`n[6] Checking hardcoded sensitive info..." -ForegroundColor Yellow
    $ymlPath = "$ProjectRoot\src\main\resources\application.yml"
    if (Test-Path $ymlPath) {
        $content = Get-Content $ymlPath -Raw
        if ($content -match "password:\s*\w+") {
            Write-Warn "Password configuration detected in config file"
        }
    }

    Write-Host "`n[7] Checking JWT secret..." -ForegroundColor Yellow
    $securityPath = "$ProjectRoot\src\main\java\com\novel\security"
    $jwtChecks = Get-FileContent -Path $securityPath -Pattern "secret\s*="
    if ($jwtChecks -and $jwtChecks.Count -gt 0) {
        Write-Warn "JWT secret configuration found"
    } else {
        Write-Success "JWT configuration looks OK"
    }

    Write-Host "`n[8] Checking N+1 query risks..." -ForegroundColor Yellow
    $nPlus1Checks = Get-FileContent -Path $servicePath -Pattern "forEach.*selectById"
    if ($nPlus1Checks -and $nPlus1Checks.Count -gt 0) {
        Write-Warn "Potential N+1 query detected"
    } else {
        Write-Success "No obvious N+1 query patterns found"
    }

    return $bugs
}

function Auto-Fix {
    Write-Step "Auto Fix Validation"

    Write-Host "Checking known issues..." -ForegroundColor Yellow

    $novelFile = "$ProjectRoot\src\main\java\com\novel\entity\Novel.java"
    if (Test-Path $novelFile) {
        $content = Get-Content $novelFile -Raw
        if ($content -match "authorName") {
            Write-Success "Novel entity has authorName field"
        } else {
            Write-ErrorMsg "Novel entity missing authorName field"
        }
    }

    $readerService = "$ProjectRoot\src\main\java\com\novel\service\impl\ReaderServiceImpl.java"
    if (Test-Path $readerService) {
        $content = Get-Content $readerService -Raw
        if ($content -match "getAuthorName") {
            Write-Success "ReaderService search uses authorName"
        } else {
            Write-ErrorMsg "ReaderService search logic may have issues"
        }

        if ($content -match "toReadingHistoryVO") {
            if ($content -match "novel\.getAuthorName\(\)") {
                Write-Success "ReadingHistoryVO correctly uses authorName"
            } else {
                Write-ErrorMsg "ReadingHistoryVO may show wrong author name"
            }
        }
    }
}

function Generate-Report {
    Write-Step "Generating Bug Report"

    $reportPath = "$ProjectRoot\target\bug-report.txt"
    $timestamp = Get-Date -Format "yyyy-MM-dd HH:mm:ss"

    $report = @"
======================================
AI Bug Auto Detection Report
Generated: $timestamp
======================================

Detection Items:
1. Compile Check
2. Unit Tests
3. Static Code Analysis (SpotBugs)
4. Pattern Matching Detection
5. Auto Fix Validation

======================================
"@

    $report | Out-File -FilePath $reportPath -Encoding UTF8
    Write-Success "Report generated: $reportPath"
}

Write-Host "`n======================================" -ForegroundColor Cyan
Write-Host "  AI Bug Auto Detection Tool v1.0" -ForegroundColor Cyan
Write-Host "======================================`n" -ForegroundColor Cyan

if (-not $All -and -not $Static -and -not $Test -and -not $Pattern -and -not $AutoFix -and -not $Report) {
    Write-Host "Usage:" -ForegroundColor Yellow
    Write-Host "  -All       Run all detections" -ForegroundColor White
    Write-Host "  -Static    Static code analysis" -ForegroundColor White
    Write-Host "  -Test      Run unit tests" -ForegroundColor White
    Write-Host "  -Pattern   Pattern matching detection" -ForegroundColor White
    Write-Host "  -AutoFix   Auto fix validation" -ForegroundColor White
    Write-Host "  -Report    Generate report" -ForegroundColor White
    Write-Host "`nExample:" -ForegroundColor Yellow
    Write-Host "  .\bug-scanner.ps1 -All" -ForegroundColor White
    Write-Host "  .\bug-scanner.ps1 -Static -Pattern" -ForegroundColor White
    exit 0
}

if ($All -or $Static) { Run-StaticAnalysis }
if ($All -or $Test) { Run-UnitTests }
if ($All -or $Pattern) { Scan-PatternBugs }
if ($All -or $AutoFix) { Auto-Fix }
if ($All -or $Report) { Generate-Report }

Write-Step "Detection Complete"
