package com.simipet.config;

import com.simipet.util.MensajesOracle;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

/**
 * Verificación de solo lectura contra Oracle al arrancar la aplicación.
 * Nunca detiene el arranque: si falta la variable de entorno o la base no
 * responde, deja un mensaje claro en el log y la app sigue disponible para
 * mostrar el error en pantalla.
 */
@Component
public class DatabaseStartupCheck {

    private static final Logger log = LoggerFactory.getLogger(DatabaseStartupCheck.class);

    private final JdbcTemplate jdbcTemplate;

    public DatabaseStartupCheck(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @EventListener(ApplicationReadyEvent.class)
    public void verificarConexion() {
        String password = System.getenv("SIMIPET_DB_PASSWORD");
        if (password == null || password.isBlank()) {
            log.warn("SIMIPET_DB_PASSWORD no está definida. La configuración de Oracle quedó preparada, "
                    + "pero no se pudo comprobar la conexión.");
            return;
        }
        try {
            Integer resultado = jdbcTemplate.queryForObject("SELECT 1 FROM DUAL", Integer.class);
            log.info("Conexión Oracle verificada con SELECT 1 FROM DUAL (resultado={}).", resultado);
        } catch (Exception ex) {
            log.error("No se pudo verificar la conexión con Oracle: {}", MensajesOracle.mensajeFriendly(ex));
        }
    }
}
