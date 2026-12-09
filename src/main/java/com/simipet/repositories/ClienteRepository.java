package com.simipet.repositories;

import com.simipet.dto.ClienteForm;
import com.simipet.dto.Opcion;
import com.simipet.models.Cliente;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.jdbc.core.simple.SimpleJdbcInsert;
import org.springframework.stereotype.Repository;

import javax.sql.DataSource;
import java.util.ArrayList;
import java.util.List;

@Repository
public class ClienteRepository {

    private static final String SELECT = """
            SELECT cliente_id, cliente_nombre, cliente_apellido_p, cliente_apellido_m,
                   cliente_telefono, cliente_direccion, cliente_correo, is_active, created_at
            FROM cliente
            """;

    private final JdbcTemplate jdbc;
    private final NamedParameterJdbcTemplate named;
    private final SimpleJdbcInsert insert;

    public ClienteRepository(JdbcTemplate jdbc, NamedParameterJdbcTemplate named, DataSource dataSource) {
        this.jdbc = jdbc;
        this.named = named;
        this.insert = new SimpleJdbcInsert(dataSource)
                .withTableName("cliente")
                .usingGeneratedKeyColumns("cliente_id")
                .usingColumns("cliente_nombre", "cliente_apellido_p", "cliente_apellido_m",
                        "cliente_telefono", "cliente_direccion", "cliente_correo");
    }

    public List<Cliente> listar(String q, String estado) {
        StringBuilder sql = new StringBuilder(SELECT).append(" WHERE 1 = 1");
        MapSqlParameterSource params = new MapSqlParameterSource();
        if (q != null && !q.isBlank()) {
            sql.append("""
                     AND (LOWER(cliente_nombre || ' ' || cliente_apellido_p || ' ' || NVL(cliente_apellido_m, '')) LIKE :q
                          OR LOWER(cliente_correo) LIKE :q
                          OR cliente_telefono LIKE :q)
                    """);
            params.addValue("q", "%" + q.trim().toLowerCase() + "%");
        }
        if ("activos".equals(estado)) {
            sql.append(" AND is_active = 1");
        } else if ("inactivos".equals(estado)) {
            sql.append(" AND is_active = 0");
        }
        sql.append(" ORDER BY cliente_apellido_p, cliente_nombre");
        return named.query(sql.toString(), params, (rs, rowNum) -> RowMappers.cliente(rs));
    }

    public List<Cliente> listarActivos() {
        return jdbc.query(SELECT + " WHERE is_active = 1 ORDER BY cliente_apellido_p, cliente_nombre",
                (rs, rowNum) -> RowMappers.cliente(rs));
    }

    public Cliente buscarPorId(Long id) {
        List<Cliente> resultados = jdbc.query(SELECT + " WHERE cliente_id = ?",
                (rs, rowNum) -> RowMappers.cliente(rs), id);
        return resultados.isEmpty() ? null : resultados.get(0);
    }

    public boolean existeCorreo(String correo, Long excluirId) {
        String sql = "SELECT COUNT(*) FROM cliente WHERE LOWER(cliente_correo) = LOWER(?)";
        List<Object> args = new ArrayList<>();
        args.add(correo.trim());
        if (excluirId != null) {
            sql += " AND cliente_id != ?";
            args.add(excluirId);
        }
        Long total = jdbc.queryForObject(sql, Long.class, args.toArray());
        return total != null && total > 0;
    }

    public boolean existeTelefono(String telefono, Long excluirId) {
        String sql = "SELECT COUNT(*) FROM cliente WHERE cliente_telefono = ?";
        List<Object> args = new ArrayList<>();
        args.add(telefono.trim());
        if (excluirId != null) {
            sql += " AND cliente_id != ?";
            args.add(excluirId);
        }
        Long total = jdbc.queryForObject(sql, Long.class, args.toArray());
        return total != null && total > 0;
    }

    public long insertar(ClienteForm form) {
        MapSqlParameterSource params = new MapSqlParameterSource()
                .addValue("cliente_nombre", form.getNombre().trim())
                .addValue("cliente_apellido_p", form.getApellidoP().trim())
                .addValue("cliente_apellido_m", limpiar(form.getApellidoM()))
                .addValue("cliente_telefono", form.getTelefono().trim())
                .addValue("cliente_direccion", form.getDireccion().trim())
                .addValue("cliente_correo", form.getCorreo().trim().toLowerCase());
        Number clave = insert.executeAndReturnKey(params);
        if (clave != null) {
            return clave.longValue();
        }
        Long id = jdbc.queryForObject("SELECT cliente_id FROM cliente WHERE LOWER(cliente_correo) = LOWER(?)",
                Long.class, form.getCorreo().trim());
        return id == null ? 0L : id;
    }

    public void actualizar(Long id, ClienteForm form) {
        jdbc.update("""
                        UPDATE cliente
                        SET cliente_nombre = ?, cliente_apellido_p = ?, cliente_apellido_m = ?,
                            cliente_telefono = ?, cliente_direccion = ?, cliente_correo = ?
                        WHERE cliente_id = ?
                        """,
                form.getNombre().trim(), form.getApellidoP().trim(), limpiar(form.getApellidoM()),
                form.getTelefono().trim(), form.getDireccion().trim(), form.getCorreo().trim().toLowerCase(), id);
    }

    public void cambiarEstado(Long id, boolean activo) {
        jdbc.update("UPDATE cliente SET is_active = ? WHERE cliente_id = ?", activo ? 1 : 0, id);
    }

    public long contarActivos() {
        Long total = jdbc.queryForObject("SELECT COUNT(*) FROM cliente WHERE is_active = 1", Long.class);
        return total == null ? 0 : total;
    }

    public List<Opcion> opcionesActivos() {
        return jdbc.query(SELECT + " WHERE is_active = 1 ORDER BY cliente_apellido_p, cliente_nombre",
                (rs, rowNum) -> {
                    Cliente c = RowMappers.cliente(rs);
                    return new Opcion(c.getClienteId(), c.getNombreCompleto(),
                            c.getClienteCorreo() + " · " + c.getClienteTelefono());
                });
    }

    private String limpiar(String valor) {
        return valor == null || valor.isBlank() ? null : valor.trim();
    }
}
