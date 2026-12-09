package com.simipet.repositories;

import com.simipet.dto.DiagnosticoListadoView;
import com.simipet.dto.Opcion;
import com.simipet.models.Diagnostico;
import com.simipet.util.Fechas;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public class DiagnosticoRepository {

    private static final String SELECT = """
            SELECT d.diagnostico_id, d.cita_id, d.diagnostico_fecha, d.diagnostico_descripcion,
                   d.is_active, m.mascota_nombre,
                   cl.cliente_nombre || ' ' || cl.cliente_apellido_p
                       || NVL(' ' || cl.cliente_apellido_m, '') AS cliente_nombre_completo,
                   c.cita_estado
            FROM diagnostico d
            JOIN cita c ON d.cita_id = c.cita_id
            JOIN mascota m ON c.mascota_id = m.mascota_id
            JOIN cliente cl ON m.cliente_id = cl.cliente_id
            """;

    private final JdbcTemplate jdbc;
    private final NamedParameterJdbcTemplate named;

    public DiagnosticoRepository(JdbcTemplate jdbc, NamedParameterJdbcTemplate named) {
        this.jdbc = jdbc;
        this.named = named;
    }

    public List<DiagnosticoListadoView> listar(String q, String estado, Long mascotaId) {
        StringBuilder sql = new StringBuilder(SELECT).append(" WHERE d.is_active = 1");
        MapSqlParameterSource params = new MapSqlParameterSource();
        if (q != null && !q.isBlank()) {
            sql.append("""
                     AND (LOWER(d.diagnostico_descripcion) LIKE :q
                          OR LOWER(m.mascota_nombre) LIKE :q
                          OR LOWER(cl.cliente_nombre || ' ' || cl.cliente_apellido_p
                                   || ' ' || NVL(cl.cliente_apellido_m, '')) LIKE :q)
                    """);
            params.addValue("q", "%" + q.trim().toLowerCase() + "%");
        }
        if (estado != null && !estado.isBlank() && !"todas".equals(estado)) {
            sql.append(" AND c.cita_estado = :estado");
            params.addValue("estado", estado);
        }
        if (mascotaId != null) {
            sql.append(" AND c.mascota_id = :mascotaId");
            params.addValue("mascotaId", mascotaId);
        }
        sql.append(" ORDER BY d.diagnostico_fecha DESC, d.diagnostico_id DESC");
        return named.query(sql.toString(), params, (rs, rowNum) -> RowMappers.diagnosticoListado(rs));
    }

    public List<Diagnostico> listarPorCita(Long citaId) {
        return jdbc.query(SELECT + " WHERE d.is_active = 1 AND d.cita_id = ? "
                        + "ORDER BY d.diagnostico_fecha DESC, d.diagnostico_id DESC",
                (rs, rowNum) -> RowMappers.diagnostico(rs), citaId);
    }

    public Diagnostico buscarPorId(Long id) {
        List<Diagnostico> resultados = jdbc.query(SELECT + " WHERE d.diagnostico_id = ?",
                (rs, rowNum) -> RowMappers.diagnostico(rs), id);
        return resultados.isEmpty() ? null : resultados.get(0);
    }

    public long contar() {
        Long total = jdbc.queryForObject("SELECT COUNT(*) FROM diagnostico WHERE is_active = 1", Long.class);
        return total == null ? 0 : total;
    }

    /**
     * Opciones para los formularios de servicios aplicados. Se muestran los
     * diagnosticos activos mas recientes junto con la mascota y la fecha.
     */
    public List<Opcion> opcionesRecientes() {
        String sql = """
                SELECT d.diagnostico_id, d.diagnostico_fecha, d.diagnostico_descripcion, m.mascota_nombre
                FROM diagnostico d
                JOIN cita c ON d.cita_id = c.cita_id
                JOIN mascota m ON c.mascota_id = m.mascota_id
                WHERE d.is_active = 1
                ORDER BY d.diagnostico_fecha DESC, d.diagnostico_id DESC
                """;
        return jdbc.query(sql, (rs, rowNum) -> new Opcion(
                rs.getLong("diagnostico_id"),
                rs.getString("mascota_nombre") + " · "
                        + Fechas.fecha(rs.getDate("diagnostico_fecha").toLocalDate()),
                rs.getString("diagnostico_descripcion")));
    }
}
