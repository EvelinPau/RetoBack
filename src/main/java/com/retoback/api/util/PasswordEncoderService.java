package com.retoback.api.util;

import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

/**
 * Servicio para encriptar y validar contraseñas usando BCrypt.
 */
@Service
public class PasswordEncoderService {

    private final BCryptPasswordEncoder passwordEncoder;

    public PasswordEncoderService() {
        this.passwordEncoder = new BCryptPasswordEncoder();
    }

    /**
     * Encripta una contraseña en texto plano.
     *
     * @param rawPassword la contraseña en texto plano
     * @return la contraseña encriptada
     */
    public String encode(String rawPassword) {
        if (rawPassword == null || rawPassword.isBlank()) {
            return null;
        }
        return passwordEncoder.encode(rawPassword);
    }

    /**
     * Valida una contraseña en texto plano contra una contraseña encriptada.
     *
     * @param rawPassword la contraseña en texto plano
     * @param encodedPassword la contraseña encriptada
     * @return true si coinciden, false si no
     */
    public boolean matches(String rawPassword, String encodedPassword) {
        if (rawPassword == null || encodedPassword == null) {
            return false;
        }
        return passwordEncoder.matches(rawPassword, encodedPassword);
    }
}

