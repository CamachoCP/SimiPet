package com.simipet.repositories;

import com.simipet.dto.CitaListadoView;
import com.simipet.dto.Opcion;
import com.simipet.models.Cita;
import com.simipet.util.Fechas;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

@Repository
public class CitaRepository {

    private static final String SELECT = """
            SELECT c.cita_id, c.mascota_id, c.cita_fecha, c.cita_hora, c.cita_motivo, c.cita_estado,
                   c.is_active, c.created_at,
                   m.mascota_nombre, m.mascota_especie,
                   cl.cliente_id AS cliente_id,
                   cl.cliente_nombre || ' ' || cl.cliente_apellido_p
                       || NVL(' ' || cl.cliente_apellido_m, '') AS cliente_nombre_completo,
                   cl.cliente_telefono,
                   (SELECT LISTAGG(p.personal_nombre || ' ' || p.personal_apellido_p
                                   || NVL(' ' || p.personal_apellido_m, ''), ', ')
                           WITHIN GROUP (ORDER BY p.personal_nombre)
                    FROM cita_personal cp
                    JOIN personal p ON cp.personal_id = p.personal_id
                    WHERE cp.cita_id = c.cita_id AND cp.is_active = 1 AND p.is_active = 1) AS personal_asignado
            FROM cita c
            JOIN mascota m ON c.mascota_id = m.mascota_id
            JOIN cliente cl ON m.cliente_id = cl.cliente_id
            """;

    private final JdbcTemplate jdbc;
    private final NamedParameterJdbcTemplate named;

    public CitaRepository(JdbcTemplate jdbc, NamedParameterJdbcTemplate named) {
        this.jdbc = jdbc;
        this.named = named;
    }

    public List<CitaListadoView> listar(String estado, LocalDate fecha, String q, boolean soloSinPersonal) {
        StringBuilder sql = new StringBuilder(SELECT).append(" WHERE c.is_active = 1");
        MapSqlParameterSource params = new MapSqlParameterSource();
        if (estado != null && !estado.isBlank() && !"todas".equals(estado)) {
            sql.append(" AND c.cita_estado = :estado");
            params.addValue("estado", estado);
        }
        if (fecha != null) {
            sql.append(" AND TRUNC(c.cita_fecha) = :fecha");
            params.addValue("fecha", fecha);
        }
        if (q != null && !q.isBlank()) {
            sql.append("""
                     AND (LOWER(m.mascota_nombre) LIKE :q
                          OR LOWER(cl.cliente_nombre || ' ' || cl.cliente_apellido_p
                                   || ' ' || NVL(cl.cliente_apellido_m, '')) LIKE :q
                          OR LOWER(c.cita_motivo) LIKE :q)
                    """);
            params.addValue("q", "%" + q.trim().toLowerCase() + "%");
        }
        if (soloSinPersonal) {
            sql.append("""
                     AND NOT EXISTS (
                         SELECT 1 FROM cita_personal cp
                         WHERE cp.cita_id = c.cita_id AND cp.is_active = 1
                     )
                    """);
        }
        sql.append(" ORDER BY c.cita_fecha DESC, c.cita_hora DESC");
        return named.query(sql.toString(), params, (rs, rowNum) -> RowMappers.citaListado(rs));
    }

    public List<CitaListadoView> listarPendientes(String filtro) {
        StringBuilder sql = new StringBuilder(SELECT)
                .append(" WHERE c.is_active = 1 AND c.cita_estado = 'Pendiente'");
        if ("sin".equals(filtro)) {
            sql.append("""
                     AND NOT EXISTS (
                         SELECT 1 FROM cita_personal cp
                         WHERE cp.cita_id = c.cita_id AND cp.is_active = 1
                     )
                    """);
        } else if ("con".equals(filtro)) {
            sql.append("""
                     AND EXISTS (
                         SELECT 1 FROM cita_personal cp
                         WHERE cp.cita_id = c.cita_id AND cp.is_active = 1
                     )
                    """);
        }
        sql.append(" ORDER BY c.cita_fecha ASC, c.cita_hora ASC");
        return jdbc.query(sql.toString(), (rs, rowNum) -> RowMappers.citaListado(rs));
    }

    public List<CitaListadoView> listarPorMascota(Long mascotaId) {
        return jdbc.query(SELECT + " WHERE c.is_active = 1 AND c.mascota_id = ? "
                        + "ORDER BY c.cita_fecha DESC, c.cita_hora DESC",
                (rs, rowNum) -> RowMappers.citaListado(rs), mascotaId);
    }

    public Cita buscarPorId(Long id) {
        List<Cita> resultados = jdbc.query(SELECT + " WHERE c.cita_id = ?",
                (rs, rowNum) -> RowMappers.cita(rs), id);
        return resultados.isEmpty() ? null : resultados.get(0);
    }

    public List<CitaListadoView> proximas(int limite) {
        String sql = "SELECT * FROM (" + SELECT + """
                 WHERE c.is_active = 1 AND c.cita_estado = 'Pendiente'
                   AND TRUNC(c.cita_fecha) >= TRUNC(SYSDATE)
                 ORDER BY c.cita_fecha ASC, c.cita_hora ASC
                ) WHERE ROWNUM <= ?
                """;
        return jdbc.query(sql, (rs, rowNum) -> RowMappers.citaListado(rs), limite);
    }

    public long contarPendientes() {
        Long total = jdbc.queryForObject(
                "SELECT COUNT(*) FROM cita WHERE is_active = 1 AND cita_estado = 'Pendiente'", Long.class);
        return total == null ? 0 : total;
    }

    public long contarCompletadas() {
        Long total = jdbc.queryForObject(
                "SELECT COUNT(*) FROM cita WHERE is_active = 1 AND cita_estado = 'Completada'", Long.class);
        return total == null ? 0 : total;
    }

    public long contarTotal() {
        Long total = jdbc.queryForObject("SELECT COUNT(*) FROM cita WHERE is_active = 1", Long.class);
        return total == null ? 0 : total;
    }

    public long contarCanceladas() {
        Long total = jdbc.queryForObject(
                "SELECT COUNT(*) FROM cita WHERE is_active = 1 AND cita_estado = 'Cancelada'", Long.class);
        return total == null ? 0 : total;
    }

    /**
     * Citas pendientes para los formularios de diagnostico.
     */
    public List<Opcion> opcionesPendientes() {
        String sql = """
                SELECT c.cita_id, c.cita_fecha, c.cita_hora, c.cita_motivo, m.mascota_nombre
                FROM cita c
                JOIN mascota m ON c.mascota_id = m.mascota_id
                WHERE c.is_active = 1 AND c.cita_estado = 'Pendiente'
                ORDER BY c.cita_fecha ASC, c.cita_hora ASC
                """;
        return jdbc.query(sql, (rs, rowNum) -> new Opcion(
                rs.getLong("cita_id"),
                rs.getString("mascota_nombre") + " · "
                        + Fechas.fecha(rs.getDate("cita_fecha").toLocalDate()) + " "
                        + rs.getString("cita_hora"),
                rs.getString("cita_motivo")));
    }

    public long contarPendientesSinPersonal() {
        Long total = jdbc.queryForObject("""
                SELECT COUNT(*)
                FROM cita c
                WHERE c.is_active = 1
                  AND c.cita_estado = 'Pendiente'
                  AND NOT EXISTS (
                      SELECT 1 FROM cita_personal cp
                      WHERE cp.cita_id = c.cita_id AND cp.is_active = 1
                  )
                """, Long.class);
        return total == null ? 0 : total;
    }

    public boolean existeDuplicada(Long mascotaId, LocalDate fecha, String hora, Long excluirCitaId) {
        String sql = """
                SELECT COUNT(*) FROM cita
                WHERE mascota_id = ?
                  AND TRUNC(cita_fecha) = TRUNC(?)
                  AND cita_hora = ?
                  AND cita_estado != 'Cancelada'
                  AND is_active = 1
                """;
        List<Object> args = new java.util.ArrayList<>();
        args.add(mascotaId);
        args.add(fecha);
        args.add(hora);
        if (excluirCitaId != null) {
            sql += " AND cita_id != ?";
            args.add(excluirCitaId);
        }
        Long total = jdbc.queryForObject(sql, Long.class, args.toArray());
        return total != null && total > 0;
    }

    public boolean personalOcupado(Long personalId, LocalDate fecha, String hora, Long excluirCitaId) {
        String sql = """
                SELECT COUNT(*)
                FROM cita c
                JOIN cita_personal cp ON c.cita_id = cp.cita_id
                WHERE cp.personal_id = ?
                  AND cp.is_active = 1
                  AND c.is_active = 1
                  AND c.cita_estado = 'Pendiente'
                  AND TRUNC(c.cita_fecha) = TRUNC(?)
                  AND c.cita_hora = ?
                """;
        List<Object> args = new java.util.ArrayList<>();
        args.add(personalId);
        args.add(fecha);
        args.add(hora);
        if (excluirCitaId != null) {
            sql += " AND c.cita_id != ?";
            args.add(excluirCitaId);
        }
        Long total = jdbc.queryForObject(sql, Long.class, args.toArray());
        return total != null && total > 0;
    }

    public List<Long> personalIdsDeCita(Long citaId) {
        return jdbc.queryForList("""
                SELECT personal_id FROM cita_personal
                WHERE cita_id = ? AND is_active = 1
                """, Long.class, citaId);
    }

    public void actualizarProgramacion(Long citaId, LocalDate fecha, String hora, String motivo) {
        jdbc.update("""
                UPDATE cita
                SET cita_fecha = ?, cita_hora = ?, cita_motivo = ?
                WHERE cita_id = ? AND cita_estado = 'Pendiente' AND is_active = 1
                """, fecha, hora, motivo.trim(), citaId);
    }
}
