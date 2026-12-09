package com.simipet.repositories;

import com.simipet.dto.Opcion;
import com.simipet.dto.ServicioForm;
import com.simipet.models.Servicio;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.jdbc.core.simple.SimpleJdbcInsert;
import org.springframework.stereotype.Repository;

import javax.sql.DataSource;
import java.util.ArrayList;
import java.util.List;

@Repository
public class ServicioRepository {

    private static final String SELECT = """
            SELECT servicio_id, servicio_nombre, is_active, created_at
            FROM servicio
            """;

    private final JdbcTemplate jdbc;
    private final NamedParameterJdbcTemplate named;
    private final SimpleJdbcInsert insert;

    public ServicioRepository(JdbcTemplate jdbc, NamedParameterJdbcTemplate named, DataSource dataSource) {
        this.jdbc = jdbc;
        this.named = named;
        this.insert = new SimpleJdbcInsert(dataSource)
                .withTableName("servicio")
                .usingGeneratedKeyColumns("servicio_id")
                .usingColumns("servicio_nombre");
    }

    public List<Servicio> listar(String q, String estado) {
        StringBuilder sql = new StringBuilder(SELECT).append(" WHERE 1 = 1");
        MapSqlParameterSource params = new MapSqlParameterSource();
        if (q != null && !q.isBlank()) {
            sql.append(" AND LOWER(servicio_nombre) LIKE :q");
            params.addValue("q", "%" + q.trim().toLowerCase() + "%");
        }
        if ("activos".equals(estado)) {
            sql.append(" AND is_active = 1");
        } else if ("inactivos".equals(estado)) {
            sql.append(" AND is_active = 0");
        }
        sql.append(" ORDER BY servicio_nombre");
        return named.query(sql.toString(), params, (rs, rowNum) -> RowMappers.servicio(rs));
    }

    public Servicio buscarPorId(Long id) {
        List<Servicio> resultados = jdbc.query(SELECT + " WHERE servicio_id = ?",
                (rs, rowNum) -> RowMappers.servicio(rs), id);
        return resultados.isEmpty() ? null : resultados.get(0);
    }

    public boolean existeNombre(String nombre, Long excluirId) {
        String sql = "SELECT COUNT(*) FROM servicio WHERE LOWER(servicio_nombre) = LOWER(?)";
        List<Object> args = new ArrayList<>();
        args.add(nombre.trim());
        if (excluirId != null) {
            sql += " AND servicio_id != ?";
            args.add(excluirId);
        }
        Long total = jdbc.queryForObject(sql, Long.class, args.toArray());
        return total != null && total > 0;
    }

    public long insertar(ServicioForm form) {
        MapSqlParameterSource params = new MapSqlParameterSource()
                .addValue("servicio_nombre", form.getNombre().trim());
        Number clave = insert.executeAndReturnKey(params);
        if (clave != null) {
            return clave.longValue();
        }
        Long id = jdbc.queryForObject("SELECT servicio_id FROM servicio WHERE LOWER(servicio_nombre) = LOWER(?)",
                Long.class, form.getNombre().trim());
        return id == null ? 0L : id;
    }

    public void actualizar(Long id, ServicioForm form) {
        jdbc.update("UPDATE servicio SET servicio_nombre = ? WHERE servicio_id = ?",
                form.getNombre().trim(), id);
    }

    public void cambiarEstado(Long id, boolean activo) {
        jdbc.update("UPDATE servicio SET is_active = ? WHERE servicio_id = ?", activo ? 1 : 0, id);
    }

    public long contarActivos() {
        Long total = jdbc.queryForObject("SELECT COUNT(*) FROM servicio WHERE is_active = 1", Long.class);
        return total == null ? 0 : total;
    }

    public List<Opcion> opcionesActivas() {
        return jdbc.query(SELECT + " WHERE is_active = 1 ORDER BY servicio_nombre",
                (rs, rowNum) -> {
                    Servicio s = RowMappers.servicio(rs);
                    return new Opcion(s.getServicioId(), s.getServicioNombre());
                });
    }
}
