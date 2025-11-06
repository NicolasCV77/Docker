#!/usr/bin/env bash
set -euo pipefail

# Permitir docker-compose si no existe 'docker compose'
DC="docker compose"
if ! $DC version >/dev/null 2>&1; then
  DC="docker-compose"
fi

echo "🧪 SMOKE TESTS - Restaurant Manager"
echo "===================================="
echo ""

# Test 1: Contenedores corriendo
echo "Test 1: Verificar contenedores..."
if $DC ps | grep -q "Up"; then
  echo "✅ Contenedores están corriendo"
else
  echo "❌ Contenedores no están corriendo"
  echo "Sugerencia: ejecuta '$DC up -d' antes del smoke test"
  exit 1
fi

# Test 2: Backend healthy
echo ""
echo "Test 2: Health check backend..."
if docker inspect restaurant-backend --format='{{.State.Health.Status}}' | grep -q "healthy"; then
  echo "✅ Backend está healthy"
else
  echo "❌ Backend no está healthy"
  echo "Últimas líneas de logs del backend:"
  $DC logs --tail=50 backend || true
  exit 1
fi

# Test 3: Database healthy
echo ""
echo "Test 3: Health check database..."
if docker inspect restaurant-db --format='{{.State.Health.Status}}' | grep -q "healthy"; then
  echo "✅ Database está healthy"
else
  echo "❌ Database no está healthy"
  echo "Últimas líneas de logs de la base de datos:"
  $DC logs --tail=50 database || true
  exit 1
fi

# Test 4: Conexión a DB
echo ""
echo "Test 4: Conectividad a base de datos..."
if $DC exec -T database psql -U postgres -d restaurant -c "SELECT 1;" >/dev/null 2>&1; then
  echo "✅ Conexión a DB exitosa"
else
  echo "❌ No se pudo conectar a DB"
  echo "Verifica credenciales y variables de entorno en el servicio 'database'"
  exit 1
fi

# Test 5: Tablas existen
echo ""
echo "Test 5: Verificar tablas..."
TABLES=$($DC exec -T database psql -U postgres -d restaurant -c "\dt" | grep -c "restaurants" || true)
if [ "${TABLES}" -gt 0 ]; then
  echo "✅ Tablas existen"
else
  echo "❌ Tablas no encontradas"
  echo "Asegúrate de montar init-db.sql o de haber creado las tablas"
  exit 1
fi

echo ""
echo "===================================="
echo "✅ TODOS LOS TESTS PASARON"
echo "===================================="
