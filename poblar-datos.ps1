$baseUrl = "http://localhost:8080"

# PASO 1: CREAR CLIENTES
Write-Host "Creando clientes..." -ForegroundColor Green

$client1 = @{
    nombre = "Jose Lema"
    genero = "MASCULINO"
    edad = 25
    identificacion = "0950576609-7"
    direccion = "Otavalo sn y principal"
    telefono = "098254785"
    contrasena = "1234"
} | ConvertTo-Json

$response1 = Invoke-WebRequest -Uri "$baseUrl/clientes" -Method POST -Body $client1 -ContentType "application/json"
$cliente1 = $response1.Content | ConvertFrom-Json
Write-Host "Cliente Jose Lema creado con ID: $($cliente1.clienteId)" -ForegroundColor Yellow

$client2 = @{
    nombre = "Marianela Montalvo"
    genero = "FEMENINO"
    edad = 28
    identificacion = "1754969541-1"
    direccion = "Amazonas y NNUU"
    telefono = "097548965"
    contrasena = "5678"
} | ConvertTo-Json

$response2 = Invoke-WebRequest -Uri "$baseUrl/clientes" -Method POST -Body $client2 -ContentType "application/json"
$cliente2 = $response2.Content | ConvertFrom-Json
Write-Host "Cliente Marianela Montalvo creado con ID: $($cliente2.clienteId)" -ForegroundColor Yellow

$client3 = @{
    nombre = "Juan Osorio"
    genero = "MASCULINO"
    edad = 30
    identificacion = "1547489617-8"
    direccion = "13 junio y Equinoccial"
    telefono = "098874587"
    contrasena = "1245"
} | ConvertTo-Json

$response3 = Invoke-WebRequest -Uri "$baseUrl/clientes" -Method POST -Body $client3 -ContentType "application/json"
$cliente3 = $response3.Content | ConvertFrom-Json
Write-Host "Cliente Juan Osorio creado con ID: $($cliente3.clienteId)" -ForegroundColor Yellow

# PASO 2: CREAR CUENTAS
Write-Host "`nCreando cuentas..." -ForegroundColor Green

$cuenta1 = @{
    numeroCuenta = "478758"
    tipoCuenta = "AHORROS"
    saldoInicial = 2000.00
    clienteId = $cliente1.clienteId
} | ConvertTo-Json

$responseCuenta1 = Invoke-WebRequest -Uri "$baseUrl/cuentas" -Method POST -Body $cuenta1 -ContentType "application/json"
$cuentaObj1 = $responseCuenta1.Content | ConvertFrom-Json
Write-Host "Cuenta 478758 creada con ID: $($cuentaObj1.cuentaId)" -ForegroundColor Yellow

$cuenta2 = @{
    numeroCuenta = "225487"
    tipoCuenta = "CORRIENTE"
    saldoInicial = 100.00
    clienteId = $cliente2.clienteId
} | ConvertTo-Json

$responseCuenta2 = Invoke-WebRequest -Uri "$baseUrl/cuentas" -Method POST -Body $cuenta2 -ContentType "application/json"
$cuentaObj2 = $responseCuenta2.Content | ConvertFrom-Json
Write-Host "Cuenta 225487 creada con ID: $($cuentaObj2.cuentaId)" -ForegroundColor Yellow

$cuenta3 = @{
    numeroCuenta = "495878"
    tipoCuenta = "AHORROS"
    saldoInicial = 0.00
    clienteId = $cliente3.clienteId
} | ConvertTo-Json

$responseCuenta3 = Invoke-WebRequest -Uri "$baseUrl/cuentas" -Method POST -Body $cuenta3 -ContentType "application/json"
$cuentaObj3 = $responseCuenta3.Content | ConvertFrom-Json
Write-Host "Cuenta 495878 creada con ID: $($cuentaObj3.cuentaId)" -ForegroundColor Yellow

$cuenta4 = @{
    numeroCuenta = "496825"
    tipoCuenta = "AHORROS"
    saldoInicial = 540.00
    clienteId = $cliente2.clienteId
} | ConvertTo-Json

$responseCuenta4 = Invoke-WebRequest -Uri "$baseUrl/cuentas" -Method POST -Body $cuenta4 -ContentType "application/json"
$cuentaObj4 = $responseCuenta4.Content | ConvertFrom-Json
Write-Host "Cuenta 496825 creada con ID: $($cuentaObj4.cuentaId)" -ForegroundColor Yellow

# PASO 3: CREAR NUEVA CUENTA CORRIENTE PARA JOSE LEMA
$cuenta5 = @{
    numeroCuenta = "585545"
    tipoCuenta = "CORRIENTE"
    saldoInicial = 1000.00
    clienteId = $cliente1.clienteId
} | ConvertTo-Json

$responseCuenta5 = Invoke-WebRequest -Uri "$baseUrl/cuentas" -Method POST -Body $cuenta5 -ContentType "application/json"
$cuentaObj5 = $responseCuenta5.Content | ConvertFrom-Json
Write-Host "Cuenta 585545 creada con ID: $($cuentaObj5.cuentaId)" -ForegroundColor Yellow

# PASO 4: REALIZAR MOVIMIENTOS
Write-Host "`nRealizando movimientos..." -ForegroundColor Green

# Retiro de 575 de cuenta 478758
$movimiento1 = @{
    cuentaId = $cuentaObj1.cuentaId
    tipoMovimiento = "RETIRO"
    valor = 575.00
} | ConvertTo-Json

$responseMovimiento1 = Invoke-WebRequest -Uri "$baseUrl/movimientos" -Method POST -Body $movimiento1 -ContentType "application/json"
Write-Host "Retiro de 575 de cuenta 478758 realizado" -ForegroundColor Yellow

# Depósito de 600 en cuenta 225487
$movimiento2 = @{
    cuentaId = $cuentaObj2.cuentaId
    tipoMovimiento = "DEPOSITO"
    valor = 600.00
} | ConvertTo-Json

$responseMovimiento2 = Invoke-WebRequest -Uri "$baseUrl/movimientos" -Method POST -Body $movimiento2 -ContentType "application/json"
Write-Host "Depósito de 600 en cuenta 225487 realizado" -ForegroundColor Yellow

# Depósito de 150 en cuenta 495878
$movimiento3 = @{
    cuentaId = $cuentaObj3.cuentaId
    tipoMovimiento = "DEPOSITO"
    valor = 150.00
} | ConvertTo-Json

$responseMovimiento3 = Invoke-WebRequest -Uri "$baseUrl/movimientos" -Method POST -Body $movimiento3 -ContentType "application/json"
Write-Host "Depósito de 150 en cuenta 495878 realizado" -ForegroundColor Yellow

# Retiro de 540 de cuenta 496825
$movimiento4 = @{
    cuentaId = $cuentaObj4.cuentaId
    tipoMovimiento = "RETIRO"
    valor = 540.00
} | ConvertTo-Json

$responseMovimiento4 = Invoke-WebRequest -Uri "$baseUrl/movimientos" -Method POST -Body $movimiento4 -ContentType "application/json"
Write-Host "Retiro de 540 de cuenta 496825 realizado" -ForegroundColor Yellow

Write-Host "`n✅ Base de datos poblada exitosamente" -ForegroundColor Green

