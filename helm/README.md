# Helm Charts - Reto Back

Configuración de Helm para desplegar la aplicación Reto Back en Kubernetes con todas las configuraciones y secretos parametrizables.

## Estructura

```
helm/
└── reto-back/
    ├── Chart.yaml                      # Metadata del chart
    ├── values.yaml                     # Valores por defecto
    ├── values-dev.yaml                 # Valores para desarrollo
    ├── values-prod.yaml                # Valores para producción
    └── templates/
        ├── _helpers.tpl                # Plantillas helper
        ├── configmap.yaml              # Configuraciones de la app
        ├── secret.yaml                 # Secretos (contraseñas, tokens)
        ├── deployment.yaml             # Deployment de la aplicación
        ├── service.yaml                # Service de la aplicación
        ├── serviceaccount.yaml         # Service Account
        ├── hpa.yaml                    # Horizontal Pod Autoscaler
        ├── ingress.yaml                # Ingress (opcional)
        ├── postgresql-deployment.yaml  # Deployment de PostgreSQL
        ├── postgresql-service.yaml     # Service de PostgreSQL
        └── postgresql-pvc.yaml         # PersistentVolumeClaim para PostgreSQL
```

## Parámetros Principales

### Aplicación

| Parámetro | Descripción | Valor por defecto |
|-----------|-------------|-------------------|
| `replicaCount` | Número de réplicas | `2` |
| `image.repository` | Repositorio de la imagen | `reto-back` |
| `image.tag` | Tag de la imagen | `1.0.0` |
| `app.profile` | Perfil de Spring Boot | `prod` |
| `app.logLevel` | Nivel de log | `INFO` |

### PostgreSQL

| Parámetro | Descripción | Valor por defecto |
|-----------|-------------|-------------------|
| `postgresql.enabled` | Habilitar PostgreSQL | `true` |
| `postgresql.host` | Host de PostgreSQL | `reto-back-postgresql` |
| `postgresql.database` | Nombre de la base de datos | `reto_db` |
| `postgresql.username` | Usuario de la base de datos | `reto_user` |
| `postgresql.persistence.enabled` | Habilitar persistencia | `true` |
| `postgresql.persistence.size` | Tamaño del volumen | `10Gi` |

### Secretos

| Parámetro | Descripción | Valor por defecto |
|-----------|-------------|-------------------|
| `secrets.postgresql.password` | Contraseña de PostgreSQL | `changeme_reto_pass` |
| `secrets.jwt.secret` | Secret para JWT | `changeme_jwt_secret...` |

### Recursos

| Parámetro | Descripción | Valor por defecto |
|-----------|-------------|-------------------|
| `resources.limits.cpu` | Límite de CPU | `1000m` |
| `resources.limits.memory` | Límite de memoria | `1Gi` |
| `resources.requests.cpu` | Request de CPU | `500m` |
| `resources.requests.memory` | Request de memoria | `512Mi` |

### Autoscaling

| Parámetro | Descripción | Valor por defecto |
|-----------|-------------|-------------------|
| `autoscaling.enabled` | Habilitar HPA | `true` |
| `autoscaling.minReplicas` | Mínimo de réplicas | `2` |
| `autoscaling.maxReplicas` | Máximo de réplicas | `10` |
| `autoscaling.targetCPUUtilizationPercentage` | CPU objetivo | `80` |

## Uso

### Instalación en Desarrollo

```bash
# Instalar con valores de desarrollo
helm install reto-back ./helm/reto-back -f ./helm/reto-back/values-dev.yaml

# O con valores personalizados
helm install reto-back ./helm/reto-back \
  --set image.tag=dev-latest \
  --set secrets.postgresql.password=mi_password_dev
```

### Instalación en Producción

```bash
# IMPORTANTE: Cambiar los secretos antes de desplegar
helm install reto-back ./helm/reto-back \
  -f ./helm/reto-back/values-prod.yaml \
  --set secrets.postgresql.password=SUPER_SECRET_PASSWORD \
  --set secrets.jwt.secret=SUPER_SECRET_JWT_KEY \
  --namespace production \
  --create-namespace
```

### Actualización

```bash
# Actualizar con nuevos valores
helm upgrade reto-back ./helm/reto-back \
  -f ./helm/reto-back/values-prod.yaml \
  --set image.tag=1.0.1

# Ver diferencias antes de aplicar
helm diff upgrade reto-back ./helm/reto-back -f ./helm/reto-back/values-prod.yaml
```

### Desinstalación

```bash
helm uninstall reto-back
```

### Ver valores actuales

```bash
helm get values reto-back
```

### Probar la plantilla localmente

```bash
# Renderizar templates sin instalar
helm template reto-back ./helm/reto-back -f ./helm/reto-back/values-dev.yaml

# Validar sintaxis
helm lint ./helm/reto-back
```

## Gestión de Secretos en Producción

⚠️ **IMPORTANTE**: Los valores de secretos en `values.yaml` son solo para desarrollo. En producción usa una de estas estrategias:

### Opción 1: Pasar secretos en la instalación

```bash
helm install reto-back ./helm/reto-back \
  --set secrets.postgresql.password=${DB_PASSWORD} \
  --set secrets.jwt.secret=${JWT_SECRET}
```

### Opción 2: Archivo de secretos separado (NO commitear)

```bash
# secrets.yaml (añadir a .gitignore)
secrets:
  postgresql:
    password: "production_password"
  jwt:
    secret: "production_jwt_secret"

# Instalar
helm install reto-back ./helm/reto-back \
  -f ./helm/reto-back/values-prod.yaml \
  -f ./secrets.yaml
```

### Opción 3: Usar Sealed Secrets

```bash
# Encriptar secretos con kubeseal
kubectl create secret generic reto-back-secret \
  --from-literal=DB_PASSWORD=xxx \
  --from-literal=JWT_SECRET=xxx \
  --dry-run=client -o yaml | kubeseal -o yaml > sealed-secret.yaml
```

### Opción 4: Usar HashiCorp Vault

```bash
# Configurar con Vault Injector o External Secrets Operator
# Ver documentación: https://www.vaultproject.io/docs/platform/k8s
```

## Monitoreo

La aplicación expone métricas de Prometheus en `/actuator/prometheus`. Los pods están anotados para scraping automático:

```yaml
podAnnotations:
  prometheus.io/scrape: "true"
  prometheus.io/port: "8080"
  prometheus.io/path: "/actuator/prometheus"
```

## Health Checks

- **Liveness**: `/actuator/health/liveness`
- **Readiness**: `/actuator/health/readiness`

## Ejemplos de Configuración Personalizada

### Desactivar PostgreSQL interno (usar BD externa)

```bash
helm install reto-back ./helm/reto-back \
  --set postgresql.enabled=false \
  --set postgresql.host=external-postgres.example.com \
  --set postgresql.port=5432
```

### Cambiar recursos

```bash
helm install reto-back ./helm/reto-back \
  --set resources.limits.cpu=2000m \
  --set resources.limits.memory=2Gi
```

### Habilitar Ingress

```bash
helm install reto-back ./helm/reto-back \
  --set ingress.enabled=true \
  --set ingress.hosts[0].host=api.example.com
```

## Troubleshooting

### Ver logs de los pods

```bash
kubectl logs -l app.kubernetes.io/name=reto-back --tail=100 -f
```

### Verificar estado de los pods

```bash
kubectl get pods -l app.kubernetes.io/name=reto-back
```

### Describir un pod con problemas

```bash
kubectl describe pod <pod-name>
```

### Acceder al pod

```bash
kubectl exec -it <pod-name> -- /bin/sh
```

### Verificar secretos

```bash
kubectl get secret reto-back-secret -o yaml
```

## Notas de Seguridad

1. **Nunca** commitear secretos reales en el repositorio
2. Usar RBAC apropiado para limitar acceso a secretos
3. Rotar secretos regularmente
4. Usar TLS para todas las comunicaciones externas
5. Habilitar Network Policies para aislar la aplicación
6. Revisar y actualizar imágenes base regularmente

## Próximos Pasos

- [ ] Configurar Network Policies
- [ ] Integrar con sistema de secrets management (Vault/Sealed Secrets)
- [ ] Configurar backups automáticos de PostgreSQL
- [ ] Añadir PodDisruptionBudget
- [ ] Configurar service mesh (Istio/Linkerd) si es necesario

