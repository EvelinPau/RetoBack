package com.retoback.api.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;
import java.util.List;

/**
 * Propiedades de configuración para datos iniciales.
 * Mapea automáticamente desde application.yml: app.initial-data
 */
@Component
@ConfigurationProperties(prefix = "app.initial-data")
public class InitialDataProperties {

    private List<ClientePassword> clientes;

    public static class ClientePassword {
        private Integer id;
        private String password;

        public Integer getId() {
            return id;
        }

        public void setId(Integer id) {
            this.id = id;
        }

        public String getPassword() {
            return password;
        }

        public void setPassword(String password) {
            this.password = password;
        }
    }

    public List<ClientePassword> getClientes() {
        return clientes;
    }

    public void setClientes(List<ClientePassword> clientes) {
        this.clientes = clientes;
    }
}

