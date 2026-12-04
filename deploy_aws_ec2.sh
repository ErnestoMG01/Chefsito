#!/usr/bin/env bash
# ==============================================================================
# SCRIPT DE APROVISIONAMIENTO AUTOMÁTICO EN AWS EC2 (Ubuntu 22.04 / 24.04)
# Proyecto: Chefsito (Rama main / v26.1.1)
# ==============================================================================
set -e

echo "=== [1/4] Actualizando paquetes del sistema e instalando Docker ==="
sudo apt-get update -y
sudo apt-get install -y ca-certificates curl gnupg git ufw openssl

if ! command -v docker &> /dev/null; then
    curl -fsSL https://get.docker.com | sudo sh
    sudo usermod -aG docker "$USER" || true
fi

echo "=== [2/4] Configurando Firewall UFW en EC2 (Medidas de Seguridad AWS) ==="
sudo ufw default deny incoming
sudo ufw default allow outgoing
sudo ufw allow 22/tcp
sudo ufw allow 80/tcp
sudo ufw allow 443/tcp
sudo ufw allow 8000/tcp
sudo ufw --force enable

echo "=== [3/4] Preparando archivo .env de producción ==="
if [ ! -f .env ]; then
    cp backend/.env.example .env
    echo "Archivo .env creado desde backend/.env.example."
fi

# Generar secretos seguros automáticamente si el .env conserva los placeholders de plantilla
if grep -q "<GENERAR_CLAVE_JWT_SEGURA_MIN_32_CHARS>" .env; then
    JWT_GEN=$(openssl rand -hex 32)
    sed -i "s|<GENERAR_CLAVE_JWT_SEGURA_MIN_32_CHARS>|${JWT_GEN}|g" .env
    echo "JWT_SECRET_KEY generado automáticamente."
fi

if grep -q "<GENERAR_ADMIN_API_KEY_SEGURA>" .env; then
    ADMIN_GEN=$(openssl rand -hex 24)
    sed -i "s|<GENERAR_ADMIN_API_KEY_SEGURA>|${ADMIN_GEN}|g" .env
    echo "ADMIN_API_KEY generado automáticamente."
fi

if grep -q "<TU_ENDPOINT_RDS>" .env || grep -q "<TU_DB_PASSWORD>" .env; then
    DB_PASS_GEN=$(openssl rand -hex 16)
    sed -i "s|<TU_DB_PASSWORD>|${DB_PASS_GEN}|g" .env
    sed -i "s|@<TU_ENDPOINT_RDS>:5432/|@db:5432/|g" .env
    echo "DATABASE_URL configurado por defecto hacia el contenedor PostgreSQL local (db)."
    echo "Si usas Amazon RDS externo, reemplaza DATABASE_URL en .env con el Endpoint de tu RDS."
fi

echo "=== [4/4] Construyendo y levantando servicios de Chefsito Cloud ==="
sudo docker compose up -d --build

echo ""
echo "=================================================================="
echo " DESPLIEGUE COMPLETADO EXITOSAMENTE"
echo " - Healthcheck API: http://$(curl -s ifconfig.me):8000/health"
echo " - Panel Swagger / Admin Recetas: http://$(curl -s ifconfig.me):8000/docs"
echo "=================================================================="
