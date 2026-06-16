package com.retoback.api.config;

import com.retoback.api.entity.Cliente;
import com.retoback.api.repository.ClienteRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;
import java.util.Optional;

/**
 * Inicializador de datos que carga contraseñas desde la configuración
 * en lugar de tenerlas quemadas en archivos SQL.
 * Se ejecuta automáticamente al iniciar la aplicación.
 */
@Component
public class InitialDataLoader implements CommandLineRunner {

    private static final Logger logger = LoggerFactory.getLogger(InitialDataLoader.class);

    private final ClienteRepository clienteRepository;
    private final InitialDataProperties initialDataProperties;

    public InitialDataLoader(ClienteRepository clienteRepository, InitialDataProperties initialDataProperties) {
        this.clienteRepository = clienteRepository;
        this.initialDataProperties = initialDataProperties;
    }

    @Override
    public void run(String... args) throws Exception {
        logger.info("Iniciando carga de contraseñas desde configuración...");

        if (initialDataProperties.getClientes() != null) {
            for (InitialDataProperties.ClientePassword clientePassword : initialDataProperties.getClientes()) {
                Optional<Cliente> clienteOpt = clienteRepository.findById(clientePassword.getId().longValue());

                if (clienteOpt.isPresent()) {
                    Cliente cliente = clienteOpt.get();

                    // Solo actualizar si la contraseña es NULL
                    if (cliente.getContrasena() == null || cliente.getContrasena().isBlank()) {
                        cliente.setContrasena(clientePassword.getPassword());
                        clienteRepository.save(cliente);
                        logger.info("Contraseña cargada para cliente ID: {}", clientePassword.getId());
                    }
                } else {
                    logger.warn("Cliente con ID {} no encontrado", clientePassword.getId());
                }
            }
        }

        logger.info("Carga de contraseñas completada");
    }
}

