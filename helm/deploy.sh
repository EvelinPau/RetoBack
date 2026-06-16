#!/bin/bash
# Script de ayuda para desplegar Reto Back con Helm
# Uso: ./deploy.sh [dev|prod] [install|upgrade|uninstall]

set -e

ENVIRONMENT=${1:-dev}
ACTION=${2:-install}
RELEASE_NAME="reto-back"
CHART_PATH="./helm/reto-back"

# Colores
RED='\033[0;31m'
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
NC='\033[0m' # No Color

echo -e "${GREEN}=== Reto Back Helm Deployment ===${NC}"
echo "Environment: $ENVIRONMENT"
echo "Action: $ACTION"
echo ""

# Validar ambiente
if [ "$ENVIRONMENT" != "dev" ] && [ "$ENVIRONMENT" != "prod" ]; then
    echo -e "${RED}Error: Environment must be 'dev' or 'prod'${NC}"
    exit 1
fi

# Configurar valores según ambiente
if [ "$ENVIRONMENT" = "dev" ]; then
    VALUES_FILE="$CHART_PATH/values-dev.yaml"
    NAMESPACE="development"
elif [ "$ENVIRONMENT" = "prod" ]; then
    VALUES_FILE="$CHART_PATH/values-prod.yaml"
    NAMESPACE="production"

    # Verificar si existe archivo de secretos
    SECRETS_FILE="./helm/secrets-prod.yaml"
    if [ ! -f "$SECRETS_FILE" ]; then
        echo -e "${YELLOW}Warning: $SECRETS_FILE not found${NC}"
        echo -e "${YELLOW}Using default secrets from values file (NOT RECOMMENDED FOR PRODUCTION)${NC}"
        read -p "Continue? (yes/no): " confirm
        if [ "$confirm" != "yes" ]; then
            echo "Deployment cancelled"
            exit 1
        fi
    else
        VALUES_EXTRA="-f $SECRETS_FILE"
    fi
fi

# Crear namespace si no existe
kubectl get namespace $NAMESPACE > /dev/null 2>&1 || kubectl create namespace $NAMESPACE

case $ACTION in
    install)
        echo -e "${GREEN}Installing $RELEASE_NAME in $NAMESPACE namespace...${NC}"
        helm install $RELEASE_NAME $CHART_PATH \
            -f $VALUES_FILE \
            $VALUES_EXTRA \
            --namespace $NAMESPACE \
            --create-namespace
        ;;

    upgrade)
        echo -e "${GREEN}Upgrading $RELEASE_NAME in $NAMESPACE namespace...${NC}"
        helm upgrade $RELEASE_NAME $CHART_PATH \
            -f $VALUES_FILE \
            $VALUES_EXTRA \
            --namespace $NAMESPACE \
            --install
        ;;

    uninstall)
        echo -e "${YELLOW}Uninstalling $RELEASE_NAME from $NAMESPACE namespace...${NC}"
        read -p "Are you sure? (yes/no): " confirm
        if [ "$confirm" = "yes" ]; then
            helm uninstall $RELEASE_NAME --namespace $NAMESPACE
            echo -e "${GREEN}Uninstalled successfully${NC}"
        else
            echo "Uninstall cancelled"
        fi
        ;;

    status)
        echo -e "${GREEN}Status of $RELEASE_NAME in $NAMESPACE namespace:${NC}"
        helm status $RELEASE_NAME --namespace $NAMESPACE
        echo ""
        kubectl get pods -n $NAMESPACE -l app.kubernetes.io/name=reto-back
        ;;

    logs)
        echo -e "${GREEN}Logs from $RELEASE_NAME pods:${NC}"
        kubectl logs -n $NAMESPACE -l app.kubernetes.io/name=reto-back --tail=100 -f
        ;;

    *)
        echo -e "${RED}Error: Action must be 'install', 'upgrade', 'uninstall', 'status', or 'logs'${NC}"
        exit 1
        ;;
esac

echo ""
echo -e "${GREEN}Done!${NC}"

if [ "$ACTION" = "install" ] || [ "$ACTION" = "upgrade" ]; then
    echo ""
    echo "Useful commands:"
    echo "  Check status: ./deploy.sh $ENVIRONMENT status"
    echo "  View logs:    ./deploy.sh $ENVIRONMENT logs"
    echo "  Port forward: kubectl port-forward -n $NAMESPACE svc/$RELEASE_NAME 8080:8080"
fi

