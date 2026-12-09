package com.simipet.repositories;

import com.simipet.dto.MascotaForm;
import com.simipet.dto.Opcion;
import com.simipet.models.Mascota;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.jdbc.core.simple.SimpleJdbcInsert;
import org.springframework.stereotype.Repository;

import javax.sql.DataSource;
import java.util.List;

@Repository
public class MascotaRepository {

    private static final String SELECT = """
            SELECT m.mascota_id, m.cliente_id, m.mascota_nombre, m.mascota_especie, m.mascota_sexo,
                   m.mascota_edad, m.is_active, m.created_at,
                   c.cliente_nombre || ' ' || c.cliente_apellido_p
                       || NVL(' ' || c.cliente_apellido_m, '') AS cliente_nombre_completo
            FROM mascota m
            JOIN cliente c ON m.cliente_id = c.cliente_id
            """;

    private final JdbcTemplate jdbc;
    private final NamedParameterJdbcTemplate named;
    private final SimpleJdbcInsert insert;

    public MascotaRepository(JdbcTemplate jdbc, NamedParameterJdbcTemplate named, DataSource dataSource) {
        this.jdbc = jdbc;
        this.named = named;
        this.insert = new SimpleJdbcInsert(dataSource)
                .withTableName("mascota")
                .usingGeneratedKeyColumns("mascota_id")
                .usingColumns("cliente_id", "mascota_nombre", "mascota_especie", "mascota_sexo", "mascota_edad");
    }

    public List<Mascota> listar(String q, Long clienteId, String estado) {
        StringBuilder sql = new StringBuilder(SELECT).append(" WHERE 1 = 1");
        MapSqlParameterSource params = new MapSqlParameterSource();
        if (q != null && !q.isBlank()) {
            sql.append("""
                     AND (LOWER(m.mascota_nombre) LIKE :q
                          OR LOWER(m.mascota_especie) LIKE :q
                          OR LOWER(c.cliente_nombre || ' ' || c.cliente_apellido_p
                                   || ' ' || NVL(c.cliente_apellido_m, '')) LIKE :q)
                    """);
            params.addValue("q", "%" + q.trim().toLowerCase() + "%");
        }
        if (clienteId != null) {
            sql.append(" AND m.cliente_id = :clienteId");
            params.addValue("clienteId", clienteId);
        }
        if ("activos".equals(estado)) {
            sql.append(" AND m.is_active = 1");
        } else if ("inactivos".equals(estado)) {
            sql.append(" AND m.is_active = 0");
        }
        sql.append(" ORDER BY m.mascota_nombre");
        return named.query(sql.toString(), params, (rs, rowNum) -> RowMappers.mascota(rs));
    }

    public Mascota buscarPorId(Long id) {
        List<Mascota> resultados = jdbc.query(SELECT + " WHERE m.mascota_id = ?",
                (rs, rowNum) -> RowMappers.mascota(rs), id);
        return resultados.isEmpty() ? null : resultados.get(0);
    }

    public List<Mascota> listarPorCliente(Long clienteId) {
        return jdbc.query(SELECT + " WHERE m.cliente_id = ? ORDER BY m.mascota_nombre",
                (rs, rowNum) -> RowMappers.mascota(rs), clienteId);
    }

    public List<Mascota> listarActivas() {
        return jdbc.query(SELECT + " WHERE m.is_active = 1 ORDER BY m.mascota_nombre",
                (rs, rowNum) -> RowMappers.mascota(rs));
    }

    public long insertar(MascotaForm form) {
        MapSqlParameterSource params = new MapSqlParameterSource()
                .addValue("cliente_id", form.getClienteId())
                .addValue("mascota_nombre", form.getMascotaNombre().trim())
                .addValue("mascota_especie", form.getMascotaEspecie().trim())
                .addValue("mascota_sexo", form.getMascotaSexo().toUpperCase())
                .addValue("mascota_edad", form.getMascotaEdad());
        Number clave = insert.executeAndReturnKey(params);
        if (clave != null) {
            return clave.longValue();
        }
        Long id = jdbc.queryForObject("""
                SELECT MAX(mascota_id) FROM mascota
                WHERE cliente_id = ? AND LOWER(mascota_nombre) = LOWER(?) AND LOWER(mascota_especie) = LOWER(?)
                """, Long.class, form.getClienteId(), form.getMascotaNombre().trim(), form.getMascotaEspecie().trim());
        return id == null ? 0L : id;
    }

    public void actualizar(Long id, MascotaForm form) {
        jdbc.update("""
                        UPDATE mascota
                        SET cliente_id = ?, mascota_nombre = ?, mascota_especie = ?,
                            mascota_sexo = ?, mascota_edad = ?
                        WHERE mascota_id = ?
                        """,
                form.getClienteId(), form.getMascotaNombre().trim(), form.getMascotaEspecie().trim(),
                form.getMascotaSexo().toUpperCase(), form.getMascotaEdad(), id);
    }

    public void cambiarEstado(Long id, boolean activo) {
        jdbc.update("UPDATE mascota SET is_active = ? WHERE mascota_id = ?", activo ? 1 : 0, id);
    }

    public long contarActivas() {
        Long total = jdbc.queryForObject("SELECT COUNT(*) FROM mascota WHERE is_active = 1", Long.class);
        return total == null ? 0 : total;
    }

    public boolean existeDuplicada(Long clienteId, String nombre, String especie, Long excluirId) {
        String sql = """
                SELECT COUNT(*) FROM mascota
                WHERE cliente_id = ? AND is_active = 1
                  AND LOWER(mascota_nombre) = LOWER(?) AND LOWER(mascota_especie) = LOWER(?)
                """;
        List<Object> args = new java.util.ArrayList<>();
        args.add(clienteId);
        args.add(nombre.trim());
        args.add(especie.trim());
        if (excluirId != null) {
            sql += " AND mascota_id != ?";
            args.add(excluirId);
        }
        Long total = jdbc.queryForObject(sql, Long.class, args.toArray());
        return total != null && total > 0;
    }

    public List<Opcion> opcionesActivas() {
        return jdbc.query(SELECT + " WHERE m.is_active = 1 ORDER BY m.mascota_nombre",
                (rs, rowNum) -> {
                    Mascota m = RowMappers.mascota(rs);
                    return new Opcion(m.getMascotaId(), m.getMascotaNombre(),
                            m.getClienteNombre() + " · " + m.getMascotaEspecie(), m.getClienteNombre());
                });
    }
}
