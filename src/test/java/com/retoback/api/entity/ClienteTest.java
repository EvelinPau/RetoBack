package com.retoback.api.entity;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class ClienteTest {

    @Test
    void debePersistirEstadoActivoPorDefecto() {
        Cliente cliente = new Cliente();
        cliente.setNombre("Ana");
        cliente.setGenero(Genero.FEMENINO);
        cliente.setEdad(30);
        cliente.setIdentificacion("ABC123");
        cliente.setDireccion("Quito");
        cliente.setTelefono("0999999999");
        cliente.setContrasena("1234");

        assertTrue(cliente.getEstado());
        assertEquals("Ana", cliente.getNombre());
        assertEquals("ABC123", cliente.getIdentificacion());
    }
}

