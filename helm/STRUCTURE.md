# Estructura Helm Charts - Reto Back

## Archivos Creados

```
C:\retoBack\
├── helm/
│   ├── .helmignore                          # Archivos a ignorar en el chart
│   ├── deploy.sh                            # Script de despliegue para Linux/Mac
│   ├── deploy.bat                           # Script de despliegue para Windows
│   ├── secrets-example.yaml                 # Ejemplo de archivo de secretos
│   ├── README.md                            # Documentación completa
│   ├── QUICKSTART.md                        # Guía rápida de comandos
│   │
│   └── reto-back/                          # Chart de Helm
│       ├── Chart.yaml                       # Metadata del chart
│       ├── values.yaml                      # Valores por defecto
│       ├── values-dev.yaml                  # Valores para desarrollo
│       ├── values-prod.yaml                 # Valores para producción
│       │
│       └── templates/                       # Templates de Kubernetes
│           ├── _helpers.tpl                 # Helpers y funciones reutilizables
│           ├── configmap.yaml               # ConfigMap con configuración de la app
│           ├── secret.yaml                  # Secret con contraseñas y tokens
│           ├── deployment.yaml              # Deployment de la aplicación
│           ├── service.yaml                 # Service para la aplicación
│           ├── serviceaccount.yaml          # ServiceAccount de la aplicación
│           ├── hpa.yaml                     # HorizontalPodAutoscaler
│           ├── ingress.yaml                 # Ingress (opcional)
│           ├── postgresql-deployment.yaml   # Deployment de PostgreSQL
│           ├── postgresql-service.yaml      # Service de PostgreSQL
│           └── postgresql-pvc.yaml          # PersistentVolumeClaim para PostgreSQL
```

## Parámetros Principales Configurables

### 1. **Aplicación** (values.yaml)
- `replicaCount`: Número de réplicas (default: 2)
- `image.repository`: Repositorio de la imagen
- `image.tag`: Tag de la imagen
- `image.pullPolicy`: Política de pull de imagen
- `app.javaOpts`: Opciones de JVM
- `app.profile`: Perfil de Spring (dev/prod)
- `app.logLevel`: Nivel de logs

### 2. **Recursos**
- `resources.limits.cpu`: Límite de CPU (default: 1000m)
- `resources.limits.memory`: Límite de memoria (default: 1Gi)
- `resources.requests.cpu`: Request de CPU (default: 500m)
- `resources.requests.memory`: Request de memoria (default: 512Mi)

### 3. **Autoscaling**
- `autoscaling.enabled`: Habilitar HPA (default: true)
- `autoscaling.minReplicas`: Mínimo de réplicas (default: 2)
- `autoscaling.maxReplicas`: Máximo de réplicas (default: 10)
- `autoscaling.targetCPUUtilizationPercentage`: CPU objetivo (default: 80)
- `autoscaling.targetMemoryUtilizationPercentage`: Memoria objetivo (default: 80)

### 4. **PostgreSQL**
- `postgresql.enabled`: Habilitar PostgreSQL interno (default: true)
- `postgresql.host`: Host de PostgreSQL
- `postgresql.port`: Puerto (default: 5432)
- `postgresql.database`: Nombre de la BD (default: reto_db)
- `postgresql.username`: Usuario de la BD (default: reto_user)
- `postgresql.persistence.enabled`: Habilitar persistencia (default: true)
- `postgresql.persistence.size`: Tamaño del volumen (default: 10Gi)
- `postgresql.persistence.storageClass`: Clase de storage

### 5. **Secretos** (secrets.yaml / secrets-prod.yaml)
- `secrets.postgresql.password`: Contraseña de PostgreSQL
- `secrets.jwt.secret`: Secret para JWT

### 6. **Service**
- `service.type`: Tipo de servicio (default: ClusterIP)
- `service.port`: Puerto del servicio (default: 8080)
- `service.targetPort`: Puerto del contenedor (default: 8080)

### 7. **Ingress**
- `ingress.enabled`: Habilitar Ingress (default: false)
- `ingress.className`: Clase de Ingress (default: nginx)
- `ingress.hosts`: Lista de hosts
- `ingress.tls`: Configuración TLS

### 8. **Health Checks**
- `livenessProbe`: Configuración de liveness probe
- `readinessProbe`: Configuración de readiness probe

### 9. **Seguridad**
- `podSecurityContext`: Contexto de seguridad del pod
- `securityContext`: Contexto de seguridad del contenedor
- `serviceAccount.create`: Crear ServiceAccount
- `serviceAccount.name`: Nombre del ServiceAccount

## Archivos de Configuración por Ambiente

### Development (values-dev.yaml)
- 1 réplica
- Autoscaling deshabilitado
- PostgreSQL sin persistencia
- DDL auto: update
- Logs en DEBUG
- Secretos de desarrollo

### Production (values-prod.yaml)
- 3 réplicas (mínimo)
- Autoscaling habilitado (3-20 réplicas)
- PostgreSQL con persistencia 50Gi
- DDL auto: validate
- Logs en WARN
- Ingress habilitado
- Anti-affinity requerida
- Secretos deben ser sobrescritos

## Scripts de Despliegue

### deploy.bat (Windows)
```batch
deploy.bat [dev|prod] [install|upgrade|uninstall|status|logs]
```

### deploy.sh (Linux/Mac)
```bash
./deploy.sh [dev|prod] [install|upgrade|uninstall|status|logs]
```

## Gestión de Secretos

### Archivos
- `secrets-example.yaml`: Plantilla de ejemplo (SÍ commitear)
- `secrets-dev.yaml`: Secretos de desarrollo (opcional, NO commitear)
- `secrets-prod.yaml`: Secretos de producción (NO commitear)

### .gitignore
```
helm/secrets-*.yaml
!helm/secrets-example.yaml
```

## Variables de Entorno Inyectadas

El deployment.yaml inyecta las siguientes variables al contenedor:

- `JAVA_OPTS`: Opciones de JVM
- `SPRING_PROFILES_ACTIVE`: Perfil activo de Spring
- `DB_HOST`: Host de PostgreSQL
- `DB_PORT`: Puerto de PostgreSQL
- `DB_NAME`: Nombre de la base de datos
- `DB_USER`: Usuario de la base de datos
- `DB_PASSWORD`: Contraseña de PostgreSQL (desde secret)
- `JWT_SECRET`: Secret para JWT (desde secret)

## ConfigMap

El configmap.yaml contiene `application.yml` con:
- Configuración de Spring Boot
- Configuración de JPA/Hibernate
- Configuración de logging
- Endpoints de actuator (health, metrics, prometheus)

## Recursos de Kubernetes Creados

Al desplegar, se crean los siguientes recursos:

### Aplicación
- Deployment: `reto-back`
- Service: `reto-back`
- ServiceAccount: `reto-back-sa`
- ConfigMap: `reto-back-config`
- Secret: `reto-back-secret`
- HorizontalPodAutoscaler: `reto-back` (si está habilitado)
- Ingress: `reto-back` (si está habilitado)

### PostgreSQL (si postgresql.enabled=true)
- Deployment: `reto-back-postgresql`
- Service: `reto-back-postgresql`
- PersistentVolumeClaim: `reto-back-postgresql-pvc` (si persistence está habilitado)

## Comandos de Validación

### Antes de desplegar
```bash
# Validar sintaxis
helm lint ./helm/reto-back

# Ver templates renderizados
helm template reto-back ./helm/reto-back -f ./helm/reto-back/values-dev.yaml

# Dry-run
helm install reto-back ./helm/reto-back -f ./helm/reto-back/values-dev.yaml --dry-run --debug
```

### Después de desplegar
```bash
# Ver status
helm status reto-back -n development

# Ver recursos
kubectl get all -n development -l app.kubernetes.io/name=reto-back

# Ver logs
kubectl logs -n development -l app.kubernetes.io/name=reto-back --tail=100

# Port forward
kubectl port-forward -n development svc/reto-back 8080:8080
```

## Notas Importantes

1. **NUNCA** commitear archivos `secrets-*.yaml` con valores reales
2. En producción, usar sistema de gestión de secretos (Vault, Sealed Secrets)
3. Cambiar `ddl-auto` a `validate` en producción
4. Configurar backups para PostgreSQL en producción
5. Configurar monitoreo y alertas
6. Revisar y ajustar límites de recursos según carga real
7. Implementar network policies para mayor seguridad

## Referencias

- Documentación completa: `helm/README.md`
- Guía rápida: `helm/QUICKSTART.md`
- Ejemplo de secretos: `helm/secrets-example.yaml`

