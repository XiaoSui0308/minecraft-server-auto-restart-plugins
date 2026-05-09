# AutoStop Plugin Auto-Build Script (PowerShell Version)
$ErrorActionPreference = "Continue"

# 關鍵修正：切換到腳本所在的目錄，確保 Maven 能找到 pom.xml
Set-Location -Path $PSScriptRoot

Write-Host "========================================" -ForegroundColor Cyan
Write-Host "   AutoStop Plugin Build Tool" -ForegroundColor Cyan
Write-Host "   Current Dir: $PSScriptRoot" -ForegroundColor Gray
Write-Host "========================================" -ForegroundColor Cyan

# 1. Check Java Environment
Write-Host "--- [1/3] Checking Java Environment ---" -ForegroundColor Yellow
java -version 2>$null
if ($LASTEXITCODE -eq 0) {
    Write-Host "SUCCESS: Java is installed." -ForegroundColor Green
} else {
    Write-Host "ERROR: Java not found!" -ForegroundColor Red
    Read-Host "Press Enter to exit..."
    exit
}

# 2. Check or Download Maven
$mavenDir = Join-Path $PSScriptRoot ".maven_portable"
$mvnExe = ""

$mvnCommand = Get-Command mvn -ErrorAction SilentlyContinue
if ($mvnCommand) {
    $mvnExe = "mvn"
    Write-Host "SUCCESS: System Maven detected." -ForegroundColor Green
} else {
    Write-Host "--- [2/3] Preparing Portable Maven ---" -ForegroundColor Yellow
    if (!(Test-Path $mavenDir)) {
        try {
            New-Item -ItemType Directory -Path $mavenDir -Force | Out-Null
            $zipFile = Join-Path $mavenDir "maven.zip"
            Write-Host "Downloading Maven..." -ForegroundColor Gray
            Invoke-WebRequest -Uri "https://archive.apache.org/dist/maven/maven-3/3.9.6/binaries/apache-maven-3.9.6-bin.zip" -OutFile $zipFile
            Expand-Archive -Path $zipFile -DestinationPath $mavenDir
            Remove-Item $zipFile
        } catch {
            Write-Host "ERROR: Failed to prepare Maven: $($_.Exception.Message)" -ForegroundColor Red
            Read-Host "Press Enter to exit..."
            exit
        }
    }
    $mvnFile = Get-ChildItem -Path $mavenDir -Filter "mvn.cmd" -Recurse | Select-Object -First 1
    if ($mvnFile) {
        $mvnExe = $mvnFile.FullName
        Write-Host "SUCCESS: Using portable Maven." -ForegroundColor Green
    } else {
        Write-Host "ERROR: Could not find mvn.cmd!" -ForegroundColor Red
        Read-Host "Press Enter to exit..."
        exit
    }
}

# 3. Execution of Build Process
Write-Host "--- [3/3] Compiling Project (mvn clean package) ---" -ForegroundColor Yellow
Write-Host "----------------------------------------" -ForegroundColor Gray

# 執行編譯
& $mvnExe clean package

if ($LASTEXITCODE -eq 0) {
    Write-Host "----------------------------------------" -ForegroundColor Gray
    Write-Host "   BUILD SUCCESSFUL!" -ForegroundColor Green
    Write-Host "   Check the 'target' folder for your .jar file." -ForegroundColor Green
    Write-Host "========================================" -ForegroundColor Green
} else {
    Write-Host "----------------------------------------" -ForegroundColor Gray
    Write-Host "   BUILD FAILED!" -ForegroundColor Red
}

Write-Host ""
Read-Host "Press Enter to close this window..."