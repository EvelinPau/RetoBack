package com.retoback.api.integration;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.retoback.api.entity.Cliente;
import com.retoback.api.entity.Cuenta;
import com.retoback.api.entity.Genero;
import com.retoback.api.entity.TipoCuenta;
import com.retoback.api.repository.ClienteRepository;
import com.retoback.api.repository.CuentaRepository;
import java.math.BigDecimal;
import java.util.Map;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

/**
 * Pruebas de integración para el controlador de Cuentas (Endpoints)
 * Validación de funcionalidad CRUD en los endpoints REST
 */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class CuentaIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private ClienteRepository clienteRepository;

    @Autowired
    private CuentaRepository cuentaRepository;

    private Long clienteId;
    private Long cuentaId;

    @BeforeEach
    void setup() {
        cuentaRepository.deleteAll();
        clienteRepository.deleteAll();

        // Crear cliente de prueba
        Cliente cliente = new Cliente();
        cliente.setNombre("Jose Lema");
        cliente.setGenero(Genero.MASCULINO);
        cliente.setEdad(34);
        cliente.setIdentificacion("0102030405");
        cliente.setDireccion("Otavalo sn y principal");
        cliente.setTelefono("0987654321");
        cliente.setContrasena("password123");
        cliente.setEstado(true);
        cliente = clienteRepository.save(cliente);
        clienteId = cliente.getPersonaId();

        // Crear cuenta de prueba
        Cuenta cuenta = new Cuenta();
        cuenta.setNumeroCuenta("478758");
        cuenta.setTipoCuenta(TipoCuenta.AHORROS);
        cuenta.setSaldoInicial(new BigDecimal("2000.00"));
        cuenta.setSaldoDisponible(new BigDecimal("2000.00"));
        cuenta.setEstado(true);
        cuenta.setCliente(cliente);
        cuenta = cuentaRepository.save(cuenta);
        cuentaId = cuenta.getCuentaId();
    }

    /**
     * ENDPOINT 1: GET /cuentas
     * Prueba que verifica que el listado de cuentas retorna las cuentas correctamente
     */
    @Test
    void debeListarTodasLasCuentas() throws Exception {
        mockMvc.perform(get("/cuentas")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].numeroCuenta").value("478758"))
                .andExpect(jsonPath("$[0].tipoCuenta").value("AHORROS"))
                .andExpect(jsonPath("$[0].saldoDisponible").value(2000.00))
                .andExpect(jsonPath("$[0].estado").value(true));
    }

    /**
     * ENDPOINT 2: GET /cuentas/{id}
     * Prueba que verifica que se obtiene una cuenta por ID correctamente
     */
    @Test
    void debeObtenerCuentaPorId() throws Exception {
        mockMvc.perform(get("/cuentas/" + cuentaId)
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.cuentaId").value(cuentaId))
                .andExpect(jsonPath("$.numeroCuenta").value("478758"))
                .andExpect(jsonPath("$.tipoCuenta").value("AHORROS"))
                .andExpect(jsonPath("$.saldoInicial").value(2000.00))
                .andExpect(jsonPath("$.saldoDisponible").value(2000.00))
                .andExpect(jsonPath("$.estado").value(true));
    }

    /**
     * ENDPOINT 3: POST /cuentas
     * Prueba que verifica la creación exitosa de una nueva cuenta
     */
    @Test
    void debeCrearNuevaCuenta() throws Exception {
        Map<String, Object> nuevaCuenta = Map.of(
                "numeroCuenta", "999888",
                "tipoCuenta", "CORRIENTE",
                "saldoInicial", 5000.00,
                "clienteId", clienteId
        );

        mockMvc.perform(post("/cuentas")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(nuevaCuenta)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.numeroCuenta").value("999888"))
                .andExpect(jsonPath("$.tipoCuenta").value("CORRIENTE"))
                .andExpect(jsonPath("$.saldoInicial").value(5000.00))
                .andExpect(jsonPath("$.saldoDisponible").value(5000.00))
                .andExpect(jsonPath("$.estado").value(true));
    }

    /**
     * ENDPOINT 4: PUT /cuentas/{id}
     * Prueba que verifica la actualización de una cuenta
     */
    @Test
    void debeActualizarCuenta() throws Exception {
        Map<String, Object> cuentaActualizada = Map.of(
                "numeroCuenta", "478758",
                "tipoCuenta", "CORRIENTE",
                "saldoInicial", 3000.00,
                "clienteId", clienteId
        );

        mockMvc.perform(put("/cuentas/" + cuentaId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(cuentaActualizada)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.tipoCuenta").value("CORRIENTE"));
    }

    /**
     * ENDPOINT 5: POST /cuentas - Error 400 (Número de cuenta duplicado)
     * Prueba que verifica la validación de número de cuenta único
     */
    @Test
    void debeRetornarErrorAlCrearCuentaConNumeroDuplicado() throws Exception {
        Map<String, Object> cuentaDuplicada = Map.of(
                "numeroCuenta", "478758",  // ← Número duplicado
                "tipoCuenta", "AHORROS",
                "saldoInicial", 1000.00,
                "clienteId", clienteId
        );

        mockMvc.perform(post("/cuentas")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(cuentaDuplicada)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400));
    }

    /**
     * ENDPOINT 6: GET /cuentas/{id} - Error 404
     * Prueba que verifica que se retorna 404 cuando la cuenta no existe
     */
    @Test
    void debeRetornar404CuandoCuentaNoExiste() throws Exception {
        mockMvc.perform(get("/cuentas/99999")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404));
    }
}

