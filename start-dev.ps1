param(
  [switch]$SkipDocker,
  [switch]$NoNewWindows
)

$ErrorActionPreference = "Stop"

$Root = Split-Path -Parent $MyInvocation.MyCommand.Path
$BackendDir = Join-Path $Root "backend"
$FrontendDir = Join-Path $Root "frontend"
$LogDir = Join-Path $Root "logs"

New-Item -ItemType Directory -Force -Path $LogDir | Out-Null

function Test-Command($Name) {
  return [bool](Get-Command $Name -ErrorAction SilentlyContinue)
}

function Start-DevProcess($Name, $WorkingDirectory, $Command, $LogFile) {
  $logPath = Join-Path $LogDir $LogFile
  if ($NoNewWindows) {
    Write-Host "Starting $Name in current terminal..."
    Start-Process powershell -WindowStyle Hidden -WorkingDirectory $WorkingDirectory -ArgumentList @(
      "-NoExit",
      "-ExecutionPolicy", "Bypass",
      "-Command",
      $Command
    ) | Out-Null
  } else {
    Write-Host "Starting $Name. Log: $logPath"
    Start-Process powershell -WindowStyle Hidden -WorkingDirectory $WorkingDirectory -ArgumentList @(
      "-NoExit",
      "-ExecutionPolicy", "Bypass",
      "-Command",
      "$Command *>&1 | Tee-Object -FilePath '$logPath'"
    ) | Out-Null
  }
}

function Test-PortListening($Port) {
  return [bool](Get-NetTCPConnection -LocalPort $Port -State Listen -ErrorAction SilentlyContinue)
}

if (-not (Test-Command "mvn")) {
  throw "Maven command 'mvn' was not found in PATH."
}

if (-not (Test-Command "npm")) {
  throw "npm was not found in PATH."
}

if (-not $SkipDocker) {
  if (-not (Test-Command "docker")) {
    throw "Docker command 'docker' was not found in PATH. Re-run with -SkipDocker if MySQL and Redis are already running."
  }

  Write-Host "Starting MySQL and Redis with Docker Compose..."
  Push-Location $Root
  try {
    docker compose up -d
    if ($LASTEXITCODE -ne 0) {
      throw "Docker Compose failed with exit code $LASTEXITCODE. Start Docker Desktop, then re-run this script."
    }
  } finally {
    Pop-Location
  }
}

if (Test-PortListening 8080) {
  Write-Host "Backend port 8080 is already listening; skipping backend start."
} else {
  Start-DevProcess -Name "backend" -WorkingDirectory $BackendDir -Command "mvn spring-boot:run" -LogFile "backend-dev.log"
}

if (Test-PortListening 5173) {
  Write-Host "Frontend port 5173 is already listening; skipping frontend start."
} else {
  Start-DevProcess -Name "frontend" -WorkingDirectory $FrontendDir -Command "npm run dev:h5" -LogFile "frontend-dev.log"
}

Write-Host ""
Write-Host "SubTrack dev services are starting."
Write-Host "Backend:  http://localhost:8080/api"
Write-Host "Frontend: http://localhost:5173"
Write-Host "Logs:     $LogDir"
Write-Host ""
Write-Host "To run next time:"
Write-Host "  powershell -ExecutionPolicy Bypass -File .\start-dev.ps1"
