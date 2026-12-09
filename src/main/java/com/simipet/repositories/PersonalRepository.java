package com.simipet.repositories;

import com.simipet.dto.Opcion;
import com.simipet.dto.PersonalForm;
import com.simipet.models.Personal;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.jdbc.core.simple.SimpleJdbcInsert;
import org.springframework.stereotype.Repository;

import javax.sql.DataSource;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Repository
public class PersonalRepository {

    private static final String SELECT = """
            SELECT personal_id, personal_nombre, personal_apellido_p, personal_apellido_m, personal_cargo,
                   personal_telefono, personal_correo, is_active, created_at
            FROM personal
            """;

    private final JdbcTemplate jdbc;
    private final NamedParameterJdbcTemplate named;
    private final SimpleJdbcInsert insert;

    public PersonalRepository(JdbcTemplate jdbc, NamedParameterJdbcTemplate named, DataSource dataSource) {
        this.jdbc = jdbc;
        this.named = named;
        this.insert = new SimpleJdbcInsert(dataSource)
                .withTableName("personal")
                .usingGeneratedKeyColumns("personal_id")
                .usingColumns("personal_nombre", "personal_apellido_p", "personal_apellido_m",
                        "personal_cargo", "personal_telefono", "personal_correo");
    }

    public List<Personal> listar(String q, String cargo, String estado) {
        StringBuilder sql = new StringBuilder(SELECT).append(" WHERE 1 = 1");
        MapSqlParameterSource params = new MapSqlParameterSource();
        if (q != null && !q.isBlank()) {
            sql.append("""
                     AND (LOWER(personal_nombre || ' ' || personal_apellido_p || ' ' || NVL(personal_apellido_m, '')) LIKE :q
                          OR LOWER(personal_correo) LIKE :q
                          OR personal_telefono LIKE :q)
                    """);
            params.addValue("q", "%" + q.trim().toLowerCase() + "%");
        }
        if (cargo != null && !cargo.isBlank() && !"todos".equals(cargo)) {
            sql.append(" AND personal_cargo = :cargo");
            params.addValue("cargo", cargo);
        }
        if ("activos".equals(estado)) {
            sql.append(" AND is_active = 1");
        } else if ("inactivos".equals(estado)) {
            sql.append(" AND is_active = 0");
        }
        sql.append(" ORDER BY personal_cargo, personal_apellido_p, personal_nombre");
        return named.query(sql.toString(), params, (rs, rowNum) -> RowMappers.personal(rs));
    }

    public Personal buscarPorId(Long id) {
        List<Personal> resultados = jdbc.query(SELECT + " WHERE personal_id = ?",
                (rs, rowNum) -> RowMappers.personal(rs), id);
        return resultados.isEmpty() ? null : resultados.get(0);
    }

    public long insertar(PersonalForm form) {
        MapSqlParameterSource params = new MapSqlParameterSource()
                .addValue("personal_nombre", form.getNombre().trim())
                .addValue("personal_apellido_p", form.getApellidoP().trim())
                .addValue("personal_apellido_m", limpiar(form.getApellidoM()))
                .addValue("personal_cargo", form.getCargo())
                .addValue("personal_telefono", form.getTelefono().trim())
                .addValue("personal_correo", form.getCorreo().trim().toLowerCase());
        Number clave = insert.executeAndReturnKey(params);
        if (clave != null) {
            return clave.longValue();
        }
        Long id = jdbc.queryForObject("SELECT personal_id FROM personal WHERE LOWER(personal_correo) = LOWER(?)",
                Long.class, form.getCorreo().trim());
        return id == null ? 0L : id;
    }

    public void actualizar(Long id, PersonalForm form) {
        jdbc.update("""
                        UPDATE personal
                        SET personal_nombre = ?, personal_apellido_p = ?, personal_apellido_m = ?,
                            personal_cargo = ?, personal_telefono = ?, personal_correo = ?
                        WHERE personal_id = ?
                        """,
                form.getNombre().trim(), form.getApellidoP().trim(), limpiar(form.getApellidoM()),
                form.getCargo(), form.getTelefono().trim(), form.getCorreo().trim().toLowerCase(), id);
    }

    public void cambiarEstado(Long id, boolean activo) {
        jdbc.update("UPDATE personal SET is_active = ? WHERE personal_id = ?", activo ? 1 : 0, id);
    }

    public long contarActivos() {
        Long total = jdbc.queryForObject("SELECT COUNT(*) FROM personal WHERE is_active = 1", Long.class);
        return total == null ? 0 : total;
    }

    public boolean existeCorreo(String correo, Long excluirId) {
        String sql = "SELECT COUNT(*) FROM personal WHERE LOWER(personal_correo) = LOWER(?)";
        List<Object> args = new ArrayList<>();
        args.add(correo.trim());
        if (excluirId != null) {
            sql += " AND personal_id != ?";
            args.add(excluirId);
        }
        Long total = jdbc.queryForObject(sql, Long.class, args.toArray());
        return total != null && total > 0;
    }

    public boolean existeTelefono(String telefono, Long excluirId) {
        String sql = "SELECT COUNT(*) FROM personal WHERE personal_telefono = ?";
        List<Object> args = new ArrayList<>();
        args.add(telefono.trim());
        if (excluirId != null) {
            sql += " AND personal_id != ?";
            args.add(excluirId);
        }
        Long total = jdbc.queryForObject(sql, Long.class, args.toArray());
        return total != null && total > 0;
    }

    public List<Opcion> opcionesActivas() {
        return jdbc.query(SELECT + " WHERE is_active = 1 ORDER BY personal_cargo, personal_apellido_p",
                (rs, rowNum) -> {
                    Personal p = RowMappers.personal(rs);
                    return new Opcion(p.getPersonalId(), p.getNombreCompleto(), p.getPersonalCargo(),
                            p.getPersonalCargo());
                });
    }

    /**
     * Personal activo que no tiene otra cita pendiente en la fecha y hora
     * indicadas. Si se recibe una cita, también excluye al personal que ya
     * está asignado a ella.
     */
    public List<Opcion> disponibles(LocalDate fecha, String hora, String cargo, Long excluirCitaId) {
        StringBuilder sql = new StringBuilder(SELECT).append(" WHERE is_active = 1");
        MapSqlParameterSource params = new MapSqlParameterSource();
        if (fecha != null && hora != null && !hora.isBlank()) {
            sql.append("""
                     AND NOT EXISTS (
                         SELECT 1
                         FROM cita_personal cp
                         JOIN cita c ON cp.cita_id = c.cita_id
                         WHERE cp.personal_id = personal.personal_id
                           AND cp.is_active = 1
                           AND c.is_active = 1
                           AND c.cita_estado = 'Pendiente'
                           AND TRUNC(c.cita_fecha) = TRUNC(:fecha)
                           AND c.cita_hora = :hora
                     )
                    """);
            params.addValue("fecha", fecha);
            params.addValue("hora", hora);
        }
        if (excluirCitaId != null) {
            sql.append("""
                     AND NOT EXISTS (
                         SELECT 1 FROM cita_personal cp2
                         WHERE cp2.cita_id = :citaId
                           AND cp2.personal_id = personal.personal_id
                           AND cp2.is_active = 1
                     )
                    """);
            params.addValue("citaId", excluirCitaId);
        }
        if (cargo != null && !cargo.isBlank() && !"todos".equals(cargo)) {
            sql.append(" AND personal_cargo = :cargo");
            params.addValue("cargo", cargo);
        }
        sql.append(" ORDER BY personal_cargo, personal_apellido_p, personal_nombre");
        return named.query(sql.toString(), params, (rs, rowNum) -> {
            Personal p = RowMappers.personal(rs);
            return new Opcion(p.getPersonalId(), p.getNombreCompleto(), p.getPersonalCargo(), p.getPersonalCargo());
        });
    }

    private String limpiar(String valor) {
        return valor == null || valor.isBlank() ? null : valor.trim();
    }
}
