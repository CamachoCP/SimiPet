package com.simipet.repositories;

import com.simipet.dto.HistorialClinicoView;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * Historial clinico consultado sobre las tablas base. No se filtra por
 * is_active del servicio para no perder tratamientos historicos de servicios
 * que luego se desactivaron del catalogo.
 */
@Repository
public class HistorialRepository {

    private static final String SELECT = """
            SELECT m.mascota_id AS id_mascota,
                   m.mascota_nombre AS nombre_mascota,
                   m.mascota_especie AS especie,
                   cl.cliente_id AS id_cliente,
                   cl.cliente_nombre || ' ' || cl.cliente_apellido_p
                       || NVL(' ' || cl.cliente_apellido_m, '') AS nombre_dueno,
                   c.cita_id AS id_cita,
                   c.cita_fecha AS fecha_cita,
                   c.cita_hora AS hora_cita,
                   c.cita_motivo AS motivo_cita,
                   c.cita_estado AS estado_cita,
                   d.diagnostico_id AS id_diagnostico,
                   d.diagnostico_fecha AS fecha_diagnostico,
                   d.diagnostico_descripcion AS diagnostico,
                   s.servicio_id AS id_servicio,
                   s.servicio_nombre AS servicio_aplicado,
                   ds.detalle_servicio_indicacion AS indicacion,
                   ds.detalle_servicio_dosis AS dosis
            FROM mascota m
            JOIN cliente cl ON m.cliente_id = cl.cliente_id
            JOIN cita c ON c.mascota_id = m.mascota_id
            LEFT JOIN diagnostico d ON d.cita_id = c.cita_id AND d.is_active = 1
            LEFT JOIN detalle_servicio ds ON ds.diagnostico_id = d.diagnostico_id AND ds.is_active = 1
            LEFT JOIN servicio s ON ds.servicio_id = s.servicio_id
            WHERE c.is_active = 1
            """;

    private final JdbcTemplate jdbc;
    private final NamedParameterJdbcTemplate named;

    public HistorialRepository(JdbcTemplate jdbc, NamedParameterJdbcTemplate named) {
        this.jdbc = jdbc;
        this.named = named;
    }

    public List<HistorialClinicoView> listar(String q, Long mascotaId, String estado) {
        StringBuilder sql = new StringBuilder(SELECT);
        MapSqlParameterSource params = new MapSqlParameterSource();
        if (q != null && !q.isBlank()) {
            sql.append("""
                     AND (LOWER(m.mascota_nombre) LIKE :q
                          OR LOWER(cl.cliente_nombre || ' ' || cl.cliente_apellido_p
                                   || ' ' || NVL(cl.cliente_apellido_m, '')) LIKE :q
                          OR LOWER(c.cita_motivo) LIKE :q
                          OR LOWER(NVL(d.diagnostico_descripcion, '')) LIKE :q
                          OR LOWER(NVL(s.servicio_nombre, '')) LIKE :q)
                    """);
            params.addValue("q", "%" + q.trim().toLowerCase() + "%");
        }
        if (mascotaId != null) {
            sql.append(" AND m.mascota_id = :mascotaId");
            params.addValue("mascotaId", mascotaId);
        }
        if (estado != null && !estado.isBlank() && !"todas".equals(estado)) {
            sql.append(" AND c.cita_estado = :estado");
            params.addValue("estado", estado);
        }
        sql.append(" ORDER BY m.mascota_nombre, c.cita_fecha DESC, c.cita_hora DESC");
        return named.query(sql.toString(), params, (rs, rowNum) -> RowMappers.historialClinicoView(rs));
    }
}
