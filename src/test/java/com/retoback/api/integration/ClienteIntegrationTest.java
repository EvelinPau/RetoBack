package com.retoback.api.integration;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.retoback.api.dto.cliente.ClienteRequest;
import com.retoback.api.entity.Cliente;
import com.retoback.api.entity.Genero;
import com.retoback.api.repository.ClienteRepository;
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
 * Pruebas de integración para el controlador de Clientes (Endpoints)
 * Validación de funcionalidad CRUD en los endpoints REST
 */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class ClienteIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private ClienteRepository clienteRepository;

    private Long clienteIdExistente;

    @BeforeEach
    void setup() {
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
        clienteIdExistente = cliente.getPersonaId();
    }

    /**
     * ENDPOINT 1: GET /clientes
     * Prueba que verifica que el listado de clientes retorna los clientes correctamente
     */
    @Test
    void debeListarTodosLosClientes() throws Exception {
        mockMvc.perform(get("/clientes")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].nombre").value("Jose Lema"))
                .andExpect(jsonPath("$[0].identificacion").value("0102030405"))
                .andExpect(jsonPath("$[0].estado").value(true));
    }

    /**
     * ENDPOINT 2: GET /clientes/{id}
     * Prueba que verifica que se obtiene un cliente por ID correctamente
     */
    @Test
    void debeObtenerClientePorId() throws Exception {
        mockMvc.perform(get("/clientes/" + clienteIdExistente)
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.clienteId").value(clienteIdExistente))
                .andExpect(jsonPath("$.nombre").value("Jose Lema"))
                .andExpect(jsonPath("$.genero").value("MASCULINO"))
                .andExpect(jsonPath("$.edad").value(34))
                .andExpect(jsonPath("$.identificacion").value("0102030405"))
                .andExpect(jsonPath("$.estado").value(true));
    }

    /**
     * ENDPOINT 3: POST /clientes
     * Prueba que verifica la creación exitosa de un nuevo cliente
     */
    @Test
    void debeCrearNuevoCliente() throws Exception {
        Map<String, Object> nuevoCliente = Map.of(
                "nombre", "Maria Garcia",
                "genero", "FEMENINO",
                "edad", 28,
                "identificacion", "1234567890-1",
                "direccion", "Calle Principal 123",
                "telefono", "0998887766",
                "contrasena", "securePass123"
        );

        mockMvc.perform(post("/clientes")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(nuevoCliente)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.nombre").value("Maria Garcia"))
                .andExpect(jsonPath("$.genero").value("FEMENINO"))
                .andExpect(jsonPath("$.edad").value(28))
                .andExpect(jsonPath("$.identificacion").value("1234567890-1"))
                .andExpect(jsonPath("$.estado").value(true));
    }

    /**
     * ENDPOINT 4: PUT /clientes/{id}
     * Prueba que verifica la actualización completa de un cliente
     */
    @Test
    void debeActualizarClienteCompleto() throws Exception {
        Map<String, Object> clienteActualizado = Map.of(
                "nombre", "Jose Lema Actualizado",
                "genero", "MASCULINO",
                "edad", 35,
                "identificacion", "0102030405",
                "direccion", "Nueva dirección",
                "telefono", "0987654320",
                "contrasena", "newPassword456"
        );

        mockMvc.perform(put("/clientes/" + clienteIdExistente)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(clienteActualizado)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nombre").value("Jose Lema Actualizado"))
                .andExpect(jsonPath("$.edad").value(35))
                .andExpect(jsonPath("$.direccion").value("Nueva dirección"))
                .andExpect(jsonPath("$.telefono").value("0987654320"));
    }

    /**
     * ENDPOINT 5: DELETE /clientes/{id}
     * Prueba que verifica la eliminación (soft delete) de un cliente
     */
    @Test
    void debeEliminarCliente() throws Exception {
        mockMvc.perform(delete("/clientes/" + clienteIdExistente)
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isNoContent());

        // Verificar que el cliente ya no aparece en el listado
        mockMvc.perform(get("/clientes")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(0));
    }

    /**
     * ENDPOINT 6: GET /clientes/{id} - Error 404
     * Prueba que verifica que se retorna 404 cuando el cliente no existe
     */
    @Test
    void debeRetornar404CuandoClienteNoExiste() throws Exception {
        mockMvc.perform(get("/clientes/99999")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.message").exists());
    }

    /**
     * ENDPOINT 7: POST /clientes - Error 400 (Identificación duplicada)
     * Prueba que verifica la validación de identificación única
     */
    @Test
    void debeRetornarErrorAlCrearClienteConIdentificacionDuplicada() throws Exception {
        Map<String, Object> clienteDuplicado = Map.of(
                "nombre", "Otro Cliente",
                "genero", "MASCULINO",
                "edad", 25,
                "identificacion", "0102030405",  // ← Identificación duplicada
                "direccion", "Otra dirección",
                "telefono", "0999999999",
                "contrasena", "pass123"
        );

        mockMvc.perform(post("/clientes")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(clienteDuplicado)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.message").exists());
    }
}

