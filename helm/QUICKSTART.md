# Guía Rápida de Helm Charts

## Comandos Esenciales

### Validar el chart
```bash
# Validar sintaxis
helm lint ./helm/reto-back

# Ver templates renderizados (desarrollo)
helm template reto-back ./helm/reto-back -f ./helm/reto-back/values-dev.yaml

# Ver templates renderizados (producción)
helm template reto-back ./helm/reto-back -f ./helm/reto-back/values-prod.yaml
```

### Instalación

#### Desarrollo
```bash
# Usando script
./helm/deploy.bat dev install

# Manualmente
helm install reto-back ./helm/reto-back \
  -f ./helm/reto-back/values-dev.yaml \
  --namespace development \
  --create-namespace
```

#### Producción
```bash
# 1. Crear archivo de secretos
cp ./helm/secrets-example.yaml ./helm/secrets-prod.yaml

# 2. Editar secrets-prod.yaml con valores reales
# Generar contraseña segura: openssl rand -base64 32
# Generar JWT secret: openssl rand -base64 64

# 3. Desplegar
helm install reto-back ./helm/reto-back \
  -f ./helm/reto-back/values-prod.yaml \
  -f ./helm/secrets-prod.yaml \
  --namespace production \
  --create-namespace
```

### Actualización
```bash
# Desarrollo
./helm/deploy.bat dev upgrade

# Producción
helm upgrade reto-back ./helm/reto-back \
  -f ./helm/reto-back/values-prod.yaml \
  -f ./helm/secrets-prod.yaml \
  --namespace production
```

### Verificación
```bash
# Ver status
helm status reto-back -n production

# Ver pods
kubectl get pods -n production -l app.kubernetes.io/name=reto-back

# Ver logs
kubectl logs -n production -l app.kubernetes.io/name=reto-back --tail=100

# Describir pod
kubectl describe pod -n production <pod-name>
```

### Port Forward (para pruebas locales)
```bash
kubectl port-forward -n production svc/reto-back 8080:8080
```

### Desinstalación
```bash
# Usando script
./helm/deploy.bat prod uninstall

# Manualmente
helm uninstall reto-back -n production
```

## Parámetros más comunes

### Cambiar imagen
```bash
helm upgrade reto-back ./helm/reto-back \
  --set image.tag=1.0.1 \
  -f ./helm/reto-back/values-prod.yaml
```

### Escalar réplicas
```bash
helm upgrade reto-back ./helm/reto-back \
  --set replicaCount=5 \
  -f ./helm/reto-back/values-prod.yaml
```

### Cambiar recursos
```bash
helm upgrade reto-back ./helm/reto-back \
  --set resources.limits.cpu=2000m \
  --set resources.limits.memory=2Gi \
  -f ./helm/reto-back/values-prod.yaml
```

### Usar base de datos externa
```bash
helm upgrade reto-back ./helm/reto-back \
  --set postgresql.enabled=false \
  --set postgresql.host=external-db.example.com \
  --set postgresql.port=5432 \
  -f ./helm/reto-back/values-prod.yaml
```

## Gestión de Secretos

### Opción 1: Archivo separado (Recomendado)
```bash
# Crear secrets-prod.yaml (NO commitear)
cat > ./helm/secrets-prod.yaml <<EOF
secrets:
  postgresql:
    password: "$(openssl rand -base64 32)"
  jwt:
    secret: "$(openssl rand -base64 64)"
EOF

# Usar en instalación
helm install reto-back ./helm/reto-back \
  -f ./helm/reto-back/values-prod.yaml \
  -f ./helm/secrets-prod.yaml
```

### Opción 2: Variables de entorno
```bash
export DB_PASSWORD=$(openssl rand -base64 32)
export JWT_SECRET=$(openssl rand -base64 64)

helm install reto-back ./helm/reto-back \
  -f ./helm/reto-back/values-prod.yaml \
  --set secrets.postgresql.password=$DB_PASSWORD \
  --set secrets.jwt.secret=$JWT_SECRET
```

### Opción 3: Sealed Secrets (Producción)
```bash
# Instalar kubeseal
# https://github.com/bitnami-labs/sealed-secrets

# Crear secret encriptado
kubectl create secret generic reto-back-secret \
  --from-literal=DB_PASSWORD=xxx \
  --from-literal=JWT_SECRET=xxx \
  --dry-run=client -o yaml | \
  kubeseal -o yaml > sealed-secret.yaml

# Aplicar
kubectl apply -f sealed-secret.yaml
```

## Troubleshooting

### Pods no inician
```bash
# Ver eventos
kubectl get events -n production --sort-by='.lastTimestamp'

# Ver logs de pods
kubectl logs -n production <pod-name>

# Describir pod
kubectl describe pod -n production <pod-name>
```

### Problemas de conexión a base de datos
```bash
# Verificar servicio de PostgreSQL
kubectl get svc -n production

# Probar conexión desde pod
kubectl exec -it -n production <pod-name> -- /bin/sh
# Dentro del pod:
nc -zv reto-back-postgresql 5432
```

### Ver secretos (base64 encoded)
```bash
kubectl get secret -n production reto-back-secret -o yaml
```

### Reiniciar pods
```bash
kubectl rollout restart deployment/reto-back -n production
```

## Mejores Prácticas

1. **Nunca** commitear archivos `secrets-*.yaml` (excepto `secrets-example.yaml`)
2. Usar diferentes namespaces para diferentes ambientes
3. Limitar recursos con `limits` y `requests`
4. Configurar health checks apropiados
5. Usar network policies para aislar componentes
6. Habilitar autoscaling en producción
7. Configurar backups para PostgreSQL
8. Monitorear con Prometheus/Grafana
9. Usar sealed-secrets o Vault en producción
10. Implementar CI/CD para deploys automatizados

## Referencias

- [Helm Documentation](https://helm.sh/docs/)
- [Kubernetes Best Practices](https://kubernetes.io/docs/concepts/configuration/overview/)
- [Sealed Secrets](https://github.com/bitnami-labs/sealed-secrets)
- [HashiCorp Vault](https://www.vaultproject.io/docs/platform/k8s)

