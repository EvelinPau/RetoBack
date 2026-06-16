package com.retoback.api.integration;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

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

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class MovimientoIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private ClienteRepository clienteRepository;

    @Autowired
    private CuentaRepository cuentaRepository;

    private Long cuentaId;

    @BeforeEach
    void setup() {
        cuentaRepository.deleteAll();
        clienteRepository.deleteAll();

        Cliente cliente = new Cliente();
        cliente.setNombre("Jose Lema");
        cliente.setGenero(Genero.MASCULINO);
        cliente.setEdad(34);
        cliente.setIdentificacion("0102030405");
        cliente.setDireccion("Otavalo sn y principal");
        cliente.setTelefono("0987654321");
        cliente.setContrasena("1234");
        cliente.setEstado(true);
        cliente = clienteRepository.save(cliente);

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

    @Test
    void debeRetornarSaldoNoDisponibleCuandoRetiroExcedeSaldo() throws Exception {
        Map<String, Object> body = Map.of(
                "tipoMovimiento", "RETIRO",
                "valor", 3000.00,
                "cuentaId", cuentaId
        );

        mockMvc.perform(post("/movimientos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(body)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Saldo no disponible"));
    }
}

