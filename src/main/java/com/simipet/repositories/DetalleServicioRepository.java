package com.simipet.repositories;

import com.simipet.dto.DetalleServicioView;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public class DetalleServicioRepository {

    private static final String SELECT = """
            SELECT ds.diagnostico_id, ds.servicio_id,
                   ds.detalle_servicio_indicacion, ds.detalle_servicio_dosis, ds.is_active,
                   d.diagnostico_fecha, d.diagnostico_descripcion,
                   c.cita_id, c.cita_fecha, c.cita_estado,
                   m.mascota_nombre,
                   cl.cliente_nombre || ' ' || cl.cliente_apellido_p
                       || NVL(' ' || cl.cliente_apellido_m, '') AS cliente_nombre_completo,
                   s.servicio_nombre
            FROM detalle_servicio ds
            JOIN diagnostico d ON ds.diagnostico_id = d.diagnostico_id
            JOIN cita c ON d.cita_id = c.cita_id
            JOIN mascota m ON c.mascota_id = m.mascota_id
            JOIN cliente cl ON m.cliente_id = cl.cliente_id
            JOIN servicio s ON ds.servicio_id = s.servicio_id
            """;

    private final JdbcTemplate jdbc;
    private final NamedParameterJdbcTemplate named;

    public DetalleServicioRepository(JdbcTemplate jdbc, NamedParameterJdbcTemplate named) {
        this.jdbc = jdbc;
        this.named = named;
    }

    public List<DetalleServicioView> listar(String q, Long diagnosticoId, Long servicioId) {
        StringBuilder sql = new StringBuilder(SELECT).append(" WHERE ds.is_active = 1");
        MapSqlParameterSource params = new MapSqlParameterSource();
        if (q != null && !q.isBlank()) {
            sql.append("""
                     AND (LOWER(m.mascota_nombre) LIKE :q
                          OR LOWER(s.servicio_nombre) LIKE :q
                          OR LOWER(d.diagnostico_descripcion) LIKE :q
                          OR LOWER(ds.detalle_servicio_indicacion) LIKE :q)
                    """);
            params.addValue("q", "%" + q.trim().toLowerCase() + "%");
        }
        if (diagnosticoId != null) {
            sql.append(" AND ds.diagnostico_id = :diagnosticoId");
            params.addValue("diagnosticoId", diagnosticoId);
        }
        if (servicioId != null) {
            sql.append(" AND ds.servicio_id = :servicioId");
            params.addValue("servicioId", servicioId);
        }
        sql.append(" ORDER BY d.diagnostico_fecha DESC, m.mascota_nombre, s.servicio_nombre");
        return named.query(sql.toString(), params, (rs, rowNum) -> RowMappers.detalleServicioView(rs));
    }

    public List<DetalleServicioView> listarPorDiagnostico(Long diagnosticoId) {
        return jdbc.query(SELECT + " WHERE ds.is_active = 1 AND ds.diagnostico_id = ? "
                        + "ORDER BY s.servicio_nombre",
                (rs, rowNum) -> RowMappers.detalleServicioView(rs), diagnosticoId);
    }
}
