$ErrorActionPreference = "Stop"

$services = @(
  @{ Name = "gateway"; Url = "http://localhost:8080/actuator/health" },
  @{ Name = "auth-service"; Url = "http://localhost:8081/actuator/health" },
  @{ Name = "product-service"; Url = "http://localhost:8082/actuator/health" },
  @{ Name = "cart-service"; Url = "http://localhost:8083/actuator/health" },
  @{ Name = "billing-service"; Url = "http://localhost:8084/actuator/health" }
)

Write-Host "Checking Docker daemon..."
try {
  docker version | Out-Null
  Write-Host "[OK] Docker daemon is reachable"
} catch {
  Write-Host "[FAIL] Docker daemon is not reachable."
  Write-Host "Open Docker Desktop, wait until it says running, then retry."
  Write-Host "If Docker Desktop is open, restart it from Troubleshoot > Restart."
  exit 1
}

Write-Host "`nChecking Docker containers..."
try {
  docker compose ps
} catch {
  Write-Host "[FAIL] Docker Compose could not list containers."
  Write-Host $_.Exception.Message
  Write-Host "Try: docker compose down --remove-orphans"
  Write-Host "Then: docker compose up --build"
  exit 1
}

Write-Host "`nChecking Spring health endpoints..."
foreach ($service in $services) {
  try {
    $response = Invoke-RestMethod -Uri $service.Url -Method Get -TimeoutSec 20
    Write-Host ("[OK] {0}: {1}" -f $service.Name, $response.status)
  } catch {
    Write-Host ("[FAIL] {0}: {1}" -f $service.Name, $_.Exception.Message)
  }
}

Write-Host "`nChecking Redis..."
try {
  docker compose exec -T redis redis-cli ping
} catch {
  Write-Host "[FAIL] redis ping failed"
}

Write-Host "`nChecking PostgreSQL..."
try {
  docker compose exec -T postgres pg_isready -U retail_user -d retail_db
} catch {
  Write-Host "[FAIL] postgres readiness check failed"
}
