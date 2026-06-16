package com.retoback.api.config;

import com.retoback.api.entity.Cliente;
import com.retoback.api.entity.Cuenta;
import com.retoback.api.entity.Genero;
import com.retoback.api.entity.Movimiento;
import com.retoback.api.entity.TipoCuenta;
import com.retoback.api.entity.TipoMovimiento;
import com.retoback.api.repository.ClienteRepository;
import com.retoback.api.repository.CuentaRepository;
import com.retoback.api.repository.MovimientoRepository;
import jakarta.annotation.PostConstruct;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

@Component
@ConditionalOnProperty(name = "spring.profiles.active", havingValue = "dev")
public class DataInitializer {

    @Autowired
    private ClienteRepository clienteRepository;

    @Autowired
    private CuentaRepository cuentaRepository;

    @Autowired
    private MovimientoRepository movimientoRepository;

    @PostConstruct
    public void initializeData() {
        // Verificar si ya existen datos
        if (clienteRepository.count() > 0) {
            return;
        }

        // Crear clientes
        Cliente cliente1 = new Cliente();
        cliente1.setNombre("Jose Lema");
        cliente1.setGenero(Genero.MASCULINO);
        cliente1.setEdad(25);
        cliente1.setIdentificacion("0950576609-7");
        cliente1.setDireccion("Otavalo sn y principal");
        cliente1.setTelefono("098254785");
        cliente1.setEstado(true);
        cliente1.setContrasena("1234");
        clienteRepository.save(cliente1);

        Cliente cliente2 = new Cliente();
        cliente2.setNombre("Marianela Montalvo");
        cliente2.setGenero(Genero.FEMENINO);
        cliente2.setEdad(28);
        cliente2.setIdentificacion("1754969541-1");
        cliente2.setDireccion("Amazonas y NNUU");
        cliente2.setTelefono("097548965");
        cliente2.setEstado(true);
        cliente2.setContrasena("5678");
        clienteRepository.save(cliente2);

        Cliente cliente3 = new Cliente();
        cliente3.setNombre("Juan Osorio");
        cliente3.setGenero(Genero.MASCULINO);
        cliente3.setEdad(30);
        cliente3.setIdentificacion("1547489617-8");
        cliente3.setDireccion("13 junio y Equinoccial");
        cliente3.setTelefono("098874587");
        cliente3.setEstado(true);
        cliente3.setContrasena("1245");
        clienteRepository.save(cliente3);

        // Crear cuentas
        Cuenta cuenta1 = new Cuenta();
        cuenta1.setNumeroCuenta("478758");
        cuenta1.setTipoCuenta(TipoCuenta.AHORROS);
        cuenta1.setSaldoInicial(new BigDecimal("2000.00"));
        cuenta1.setSaldoDisponible(new BigDecimal("2000.00"));
        cuenta1.setEstado(true);
        cuenta1.setCliente(cliente1);
        cuentaRepository.save(cuenta1);

        Cuenta cuenta2 = new Cuenta();
        cuenta2.setNumeroCuenta("225487");
        cuenta2.setTipoCuenta(TipoCuenta.CORRIENTE);
        cuenta2.setSaldoInicial(new BigDecimal("100.00"));
        cuenta2.setSaldoDisponible(new BigDecimal("100.00"));
        cuenta2.setEstado(true);
        cuenta2.setCliente(cliente2);
        cuentaRepository.save(cuenta2);

        Cuenta cuenta3 = new Cuenta();
        cuenta3.setNumeroCuenta("495878");
        cuenta3.setTipoCuenta(TipoCuenta.AHORROS);
        cuenta3.setSaldoInicial(new BigDecimal("0.00"));
        cuenta3.setSaldoDisponible(new BigDecimal("0.00"));
        cuenta3.setEstado(true);
        cuenta3.setCliente(cliente3);
        cuentaRepository.save(cuenta3);

        Cuenta cuenta4 = new Cuenta();
        cuenta4.setNumeroCuenta("496825");
        cuenta4.setTipoCuenta(TipoCuenta.AHORROS);
        cuenta4.setSaldoInicial(new BigDecimal("540.00"));
        cuenta4.setSaldoDisponible(new BigDecimal("540.00"));
        cuenta4.setEstado(true);
        cuenta4.setCliente(cliente2);
        cuentaRepository.save(cuenta4);

        Cuenta cuenta5 = new Cuenta();
        cuenta5.setNumeroCuenta("585545");
        cuenta5.setTipoCuenta(TipoCuenta.CORRIENTE);
        cuenta5.setSaldoInicial(new BigDecimal("1000.00"));
        cuenta5.setSaldoDisponible(new BigDecimal("1000.00"));
        cuenta5.setEstado(true);
        cuenta5.setCliente(cliente1);
        cuentaRepository.save(cuenta5);

        // Crear movimientos
        Movimiento mov1 = new Movimiento();
        mov1.setCuenta(cuenta1);
        mov1.setFecha(LocalDateTime.now());
        mov1.setTipoMovimiento(TipoMovimiento.RETIRO);
        mov1.setValor(new BigDecimal("575.00"));
        mov1.setSaldo(new BigDecimal("1425.00"));
        mov1.setEliminado(false);
        movimientoRepository.save(mov1);

        // Actualizar saldo de cuenta1
        cuenta1.setSaldoDisponible(new BigDecimal("1425.00"));
        cuentaRepository.save(cuenta1);

        Movimiento mov2 = new Movimiento();
        mov2.setCuenta(cuenta2);
        mov2.setFecha(LocalDateTime.now());
        mov2.setTipoMovimiento(TipoMovimiento.DEPOSITO);
        mov2.setValor(new BigDecimal("600.00"));
        mov2.setSaldo(new BigDecimal("700.00"));
        mov2.setEliminado(false);
        movimientoRepository.save(mov2);

        // Actualizar saldo de cuenta2
        cuenta2.setSaldoDisponible(new BigDecimal("700.00"));
        cuentaRepository.save(cuenta2);

        Movimiento mov3 = new Movimiento();
        mov3.setCuenta(cuenta3);
        mov3.setFecha(LocalDateTime.now());
        mov3.setTipoMovimiento(TipoMovimiento.DEPOSITO);
        mov3.setValor(new BigDecimal("150.00"));
        mov3.setSaldo(new BigDecimal("150.00"));
        mov3.setEliminado(false);
        movimientoRepository.save(mov3);

        // Actualizar saldo de cuenta3
        cuenta3.setSaldoDisponible(new BigDecimal("150.00"));
        cuentaRepository.save(cuenta3);

        Movimiento mov4 = new Movimiento();
        mov4.setCuenta(cuenta4);
        mov4.setFecha(LocalDateTime.now());
        mov4.setTipoMovimiento(TipoMovimiento.RETIRO);
        mov4.setValor(new BigDecimal("540.00"));
        mov4.setSaldo(new BigDecimal("0.00"));
        mov4.setEliminado(false);
        movimientoRepository.save(mov4);

        // Actualizar saldo de cuenta4
        cuenta4.setSaldoDisponible(new BigDecimal("0.00"));
        cuentaRepository.save(cuenta4);
    }
}





