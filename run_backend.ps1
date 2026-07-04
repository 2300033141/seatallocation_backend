# Cinema Seat Allocation System - Backend Start Utility
$ErrorActionPreference = "Stop"

$mvnCmd = "mvn"
# Check if mvn is available in the system PATH
$mvnExists = Get-Command mvn -ErrorAction SilentlyContinue
if (-not $mvnExists) {
    Write-Host "==========================================================" -ForegroundColor Cyan
    Write-Host "Maven not found in PATH. Setting up portable Maven..." -ForegroundColor Yellow
    Write-Host "==========================================================" -ForegroundColor Cyan
    
    $toolsDir = Join-Path $PSScriptRoot ".tools"
    $mavenDir = Join-Path $toolsDir "apache-maven-3.9.6"
    $mvnCmd = Join-Path $mavenDir "bin\mvn.cmd"
    
    if (-not (Test-Path $mvnCmd)) {
        Write-Host "Downloading Apache Maven 3.9.6 zip from archive..." -ForegroundColor Gray
        if (-not (Test-Path $toolsDir)) {
            New-Item -ItemType Directory -Path $toolsDir -Force | Out-Null
        }
        $zipPath = Join-Path $toolsDir "maven.zip"
        
        # Download Maven
        [Net.ServicePointManager]::SecurityProtocol = [Net.SecurityProtocolType]::Tls12
        Invoke-WebRequest -Uri "https://archive.apache.org/dist/maven/maven-3/3.9.6/binaries/apache-maven-3.9.6-bin.zip" -OutFile $zipPath
        
        Write-Host "Extracting Maven archive..." -ForegroundColor Gray
        Expand-Archive -Path $zipPath -DestinationPath $toolsDir -Force
        
        # Cleanup zip file
        Remove-Item -Path $zipPath -Force
        Write-Host "Portable Maven setup completed successfully." -ForegroundColor Green
    } else {
        Write-Host "Portable Maven found in .tools directory." -ForegroundColor Green
    }
} else {
    Write-Host "Found global Maven installation in PATH." -ForegroundColor Green
}

Write-Host "`nStarting Spring Boot backend server..." -ForegroundColor Cyan
Write-Host "Please make sure your MySQL database 'cinema_db' is running." -ForegroundColor Yellow
Write-Host "----------------------------------------------------------"

# Compile and run spring-boot project
& $mvnCmd spring-boot:run
