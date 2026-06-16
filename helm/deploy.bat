@echo off
REM Script de ayuda para desplegar Reto Back con Helm en Windows
REM Uso: deploy.bat [dev|prod] [install|upgrade|uninstall]

setlocal EnableDelayedExpansion

set ENVIRONMENT=%1
set ACTION=%2
set RELEASE_NAME=reto-back
set CHART_PATH=.\helm\reto-back

if "%ENVIRONMENT%"=="" set ENVIRONMENT=dev
if "%ACTION%"=="" set ACTION=install

echo === Reto Back Helm Deployment ===
echo Environment: %ENVIRONMENT%
echo Action: %ACTION%
echo.

REM Validar ambiente
if not "%ENVIRONMENT%"=="dev" if not "%ENVIRONMENT%"=="prod" (
    echo Error: Environment must be 'dev' or 'prod'
    exit /b 1
)

REM Configurar valores según ambiente
if "%ENVIRONMENT%"=="dev" (
    set VALUES_FILE=%CHART_PATH%\values-dev.yaml
    set NAMESPACE=development
) else (
    set VALUES_FILE=%CHART_PATH%\values-prod.yaml
    set NAMESPACE=production

    REM Verificar si existe archivo de secretos
    set SECRETS_FILE=.\helm\secrets-prod.yaml
    if exist "!SECRETS_FILE!" (
        set VALUES_EXTRA=-f !SECRETS_FILE!
    ) else (
        echo Warning: !SECRETS_FILE! not found
        echo Using default secrets from values file (NOT RECOMMENDED FOR PRODUCTION)
        set /p confirm="Continue? (yes/no): "
        if not "!confirm!"=="yes" (
            echo Deployment cancelled
            exit /b 1
        )
    )
)

REM Crear namespace si no existe
kubectl get namespace %NAMESPACE% >nul 2>&1
if errorlevel 1 kubectl create namespace %NAMESPACE%

if "%ACTION%"=="install" (
    echo Installing %RELEASE_NAME% in %NAMESPACE% namespace...
    helm install %RELEASE_NAME% %CHART_PATH% ^
        -f %VALUES_FILE% ^
        %VALUES_EXTRA% ^
        --namespace %NAMESPACE% ^
        --create-namespace
) else if "%ACTION%"=="upgrade" (
    echo Upgrading %RELEASE_NAME% in %NAMESPACE% namespace...
    helm upgrade %RELEASE_NAME% %CHART_PATH% ^
        -f %VALUES_FILE% ^
        %VALUES_EXTRA% ^
        --namespace %NAMESPACE% ^
        --install
) else if "%ACTION%"=="uninstall" (
    echo Uninstalling %RELEASE_NAME% from %NAMESPACE% namespace...
    set /p confirm="Are you sure? (yes/no): "
    if "!confirm!"=="yes" (
        helm uninstall %RELEASE_NAME% --namespace %NAMESPACE%
        echo Uninstalled successfully
    ) else (
        echo Uninstall cancelled
    )
) else if "%ACTION%"=="status" (
    echo Status of %RELEASE_NAME% in %NAMESPACE% namespace:
    helm status %RELEASE_NAME% --namespace %NAMESPACE%
    echo.
    kubectl get pods -n %NAMESPACE% -l app.kubernetes.io/name=reto-back
) else if "%ACTION%"=="logs" (
    echo Logs from %RELEASE_NAME% pods:
    kubectl logs -n %NAMESPACE% -l app.kubernetes.io/name=reto-back --tail=100 -f
) else (
    echo Error: Action must be 'install', 'upgrade', 'uninstall', 'status', or 'logs'
    exit /b 1
)

echo.
echo Done!

if "%ACTION%"=="install" (
    echo.
    echo Useful commands:
    echo   Check status: deploy.bat %ENVIRONMENT% status
    echo   View logs:    deploy.bat %ENVIRONMENT% logs
    echo   Port forward: kubectl port-forward -n %NAMESPACE% svc/%RELEASE_NAME% 8080:8080
)
if "%ACTION%"=="upgrade" (
    echo.
    echo Useful commands:
    echo   Check status: deploy.bat %ENVIRONMENT% status
    echo   View logs:    deploy.bat %ENVIRONMENT% logs
    echo   Port forward: kubectl port-forward -n %NAMESPACE% svc/%RELEASE_NAME% 8080:8080
)

endlocal

