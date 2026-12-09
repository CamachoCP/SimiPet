package com.simipet.repositories;

import com.simipet.dto.CitaPersonalView;
import com.simipet.dto.ClienteMascotaView;
import com.simipet.dto.DiagnosticoFrecuenteView;
import com.simipet.dto.HistorialClinicoView;
import com.simipet.dto.MascotaClienteView;
import com.simipet.dto.ResumenPersonalView;
import com.simipet.dto.TratamientoDiagnosticoView;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.List;

/**
 * Consultas de solo lectura sobre las siete vistas existentes en Oracle.
 * Alimentan el modulo de Reportes.
 */
@Repository
public class ReporteRepository {

    private final JdbcTemplate jdbc;

    public ReporteRepository(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    public List<ClienteMascotaView> clientesMascotas(String q) {
        StringBuilder sql = new StringBuilder("SELECT * FROM vw_clientes_mascotas");
        List<Object> args = new ArrayList<>();
        if (q != null && !q.isBlank()) {
            sql.append(" WHERE LOWER(nombre_completo) LIKE ? OR LOWER(correo) LIKE ? OR telefono LIKE ?");
            String patron = "%" + q.trim().toLowerCase() + "%";
            args.add(patron);
            args.add(patron);
            args.add(patron);
        }
        sql.append(" ORDER BY nombre_completo");
        return jdbc.query(sql.toString(), (rs, rowNum) -> RowMappers.clienteMascotaView(rs), args.toArray());
    }

    public List<MascotaClienteView> mascotasClientes(String q) {
        StringBuilder sql = new StringBuilder("SELECT * FROM vw_mascotas_clientes");
        List<Object> args = new ArrayList<>();
        if (q != null && !q.isBlank()) {
            sql.append(" WHERE LOWER(nombre_mascota) LIKE ? OR LOWER(especie) LIKE ? OR LOWER(nombre_dueno) LIKE ?");
            String patron = "%" + q.trim().toLowerCase() + "%";
            args.add(patron);
            args.add(patron);
            args.add(patron);
        }
        sql.append(" ORDER BY nombre_mascota");
        return jdbc.query(sql.toString(), (rs, rowNum) -> RowMappers.mascotaClienteView(rs), args.toArray());
    }

    public List<HistorialClinicoView> historialClinico(String q) {
        StringBuilder sql = new StringBuilder("SELECT * FROM vw_historial_clinico");
        List<Object> args = new ArrayList<>();
        if (q != null && !q.isBlank()) {
            sql.append(" WHERE LOWER(nombre_mascota) LIKE ? OR LOWER(nombre_dueno) LIKE ?")
                    .append(" OR LOWER(NVL(diagnostico, '')) LIKE ? OR LOWER(NVL(servicio_aplicado, '')) LIKE ?");
            String patron = "%" + q.trim().toLowerCase() + "%";
            args.add(patron);
            args.add(patron);
            args.add(patron);
            args.add(patron);
        }
        sql.append(" ORDER BY nombre_mascota, fecha_cita DESC, hora_cita DESC");
        return jdbc.query(sql.toString(), (rs, rowNum) -> RowMappers.historialClinicoView(rs), args.toArray());
    }

    public List<CitaPersonalView> citasPersonal(String q, String estado) {
        StringBuilder sql = new StringBuilder("SELECT * FROM vw_citas_personal WHERE 1 = 1");
        List<Object> args = new ArrayList<>();
        if (q != null && !q.isBlank()) {
            sql.append(" AND (LOWER(nombre_mascota) LIKE ? OR LOWER(nombre_dueno) LIKE ?")
                    .append(" OR LOWER(NVL(nombre_personal, '')) LIKE ? OR LOWER(motivo) LIKE ?)");
            String patron = "%" + q.trim().toLowerCase() + "%";
            args.add(patron);
            args.add(patron);
            args.add(patron);
            args.add(patron);
        }
        if (estado != null && !estado.isBlank() && !"todas".equals(estado)) {
            sql.append(" AND estado = ?");
            args.add(estado);
        }
        sql.append(" ORDER BY fecha_cita DESC, hora_cita DESC");
        return jdbc.query(sql.toString(), (rs, rowNum) -> RowMappers.citaPersonalView(rs), args.toArray());
    }

    public List<DiagnosticoFrecuenteView> diagnosticosFrecuentes(String q) {
        StringBuilder sql = new StringBuilder("SELECT * FROM vw_diagnosticos_frecuentes");
        List<Object> args = new ArrayList<>();
        if (q != null && !q.isBlank()) {
            sql.append(" WHERE LOWER(diagnostico) LIKE ?");
            args.add("%" + q.trim().toLowerCase() + "%");
        }
        sql.append(" ORDER BY total_casos DESC");
        return jdbc.query(sql.toString(), (rs, rowNum) -> RowMappers.diagnosticoFrecuenteView(rs), args.toArray());
    }

    public List<TratamientoDiagnosticoView> tratamientosPorDiagnostico(String q) {
        StringBuilder sql = new StringBuilder("SELECT * FROM vw_tratamientos_por_diagnostico");
        List<Object> args = new ArrayList<>();
        if (q != null && !q.isBlank()) {
            sql.append(" WHERE LOWER(diagnostico) LIKE ? OR LOWER(nombre_mascota) LIKE ? OR LOWER(servicio) LIKE ?");
            String patron = "%" + q.trim().toLowerCase() + "%";
            args.add(patron);
            args.add(patron);
            args.add(patron);
        }
        sql.append(" ORDER BY fecha_diagnostico DESC, nombre_mascota");
        return jdbc.query(sql.toString(), (rs, rowNum) -> RowMappers.tratamientoDiagnosticoView(rs), args.toArray());
    }

    public List<ResumenPersonalView> resumenPersonal(String q) {
        StringBuilder sql = new StringBuilder("SELECT * FROM vw_resumen_personal");
        List<Object> args = new ArrayList<>();
        if (q != null && !q.isBlank()) {
            sql.append(" WHERE LOWER(nombre_personal) LIKE ? OR LOWER(cargo) LIKE ? OR LOWER(correo) LIKE ?");
            String patron = "%" + q.trim().toLowerCase() + "%";
            args.add(patron);
            args.add(patron);
            args.add(patron);
        }
        sql.append(" ORDER BY nombre_personal");
        return jdbc.query(sql.toString(), (rs, rowNum) -> RowMappers.resumenPersonalView(rs), args.toArray());
    }
}
