package com.simipet.repositories;

import com.simipet.dto.CitaListadoView;
import com.simipet.dto.CitaPersonalView;
import com.simipet.dto.ClienteMascotaView;
import com.simipet.dto.DetalleServicioView;
import com.simipet.dto.DiagnosticoFrecuenteView;
import com.simipet.dto.DiagnosticoListadoView;
import com.simipet.dto.HistorialClinicoView;
import com.simipet.dto.MascotaClienteView;
import com.simipet.dto.ResumenPersonalView;
import com.simipet.dto.TratamientoDiagnosticoView;
import com.simipet.models.Cita;
import com.simipet.models.Cliente;
import com.simipet.models.Diagnostico;
import com.simipet.models.Mascota;
import com.simipet.models.Personal;
import com.simipet.models.Servicio;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.LocalDate;
import java.time.LocalDateTime;

final class RowMappers {

    private RowMappers() {
    }

    static Cliente cliente(ResultSet rs) throws SQLException {
        Cliente c = new Cliente();
        c.setClienteId(rs.getLong("cliente_id"));
        c.setClienteNombre(rs.getString("cliente_nombre"));
        c.setClienteApellidoP(rs.getString("cliente_apellido_p"));
        c.setClienteApellidoM(rs.getString("cliente_apellido_m"));
        c.setClienteTelefono(rs.getString("cliente_telefono"));
        c.setClienteDireccion(rs.getString("cliente_direccion"));
        c.setClienteCorreo(rs.getString("cliente_correo"));
        c.setActiva(rs.getInt("is_active") == 1);
        c.setCreatedAt(timestamp(rs, "created_at"));
        return c;
    }

    static Mascota mascota(ResultSet rs) throws SQLException {
        Mascota m = new Mascota();
        m.setMascotaId(rs.getLong("mascota_id"));
        m.setClienteId(rs.getLong("cliente_id"));
        m.setClienteNombre(rs.getString("cliente_nombre_completo"));
        m.setMascotaNombre(rs.getString("mascota_nombre"));
        m.setMascotaEspecie(rs.getString("mascota_especie"));
        m.setMascotaSexo(rs.getString("mascota_sexo"));
        m.setMascotaEdad(rs.getInt("mascota_edad"));
        m.setActiva(rs.getInt("is_active") == 1);
        m.setCreatedAt(timestamp(rs, "created_at"));
        return m;
    }

    static Personal personal(ResultSet rs) throws SQLException {
        Personal p = new Personal();
        p.setPersonalId(rs.getLong("personal_id"));
        p.setPersonalNombre(rs.getString("personal_nombre"));
        p.setPersonalApellidoP(rs.getString("personal_apellido_p"));
        p.setPersonalApellidoM(rs.getString("personal_apellido_m"));
        p.setPersonalCargo(rs.getString("personal_cargo"));
        p.setPersonalTelefono(rs.getString("personal_telefono"));
        p.setPersonalCorreo(rs.getString("personal_correo"));
        p.setActiva(rs.getInt("is_active") == 1);
        p.setCreatedAt(timestamp(rs, "created_at"));
        return p;
    }

    static Cita cita(ResultSet rs) throws SQLException {
        Cita c = new Cita();
        c.setCitaId(rs.getLong("cita_id"));
        c.setMascotaId(rs.getLong("mascota_id"));
        c.setMascotaNombre(rs.getString("mascota_nombre"));
        c.setClienteId(rs.getLong("cliente_id"));
        c.setClienteNombre(rs.getString("cliente_nombre_completo"));
        c.setCitaFecha(date(rs, "cita_fecha"));
        c.setCitaHora(rs.getString("cita_hora"));
        c.setCitaMotivo(rs.getString("cita_motivo"));
        c.setCitaEstado(rs.getString("cita_estado"));
        c.setActiva(rs.getInt("is_active") == 1);
        c.setCreatedAt(timestamp(rs, "created_at"));
        c.setPersonalAsignado(rs.getString("personal_asignado"));
        return c;
    }

    static CitaListadoView citaListado(ResultSet rs) throws SQLException {
        CitaListadoView c = new CitaListadoView();
        c.setCitaId(rs.getLong("cita_id"));
        c.setMascotaId(rs.getLong("mascota_id"));
        c.setMascotaNombre(rs.getString("mascota_nombre"));
        c.setEspecie(rs.getString("mascota_especie"));
        c.setClienteId(rs.getLong("cliente_id"));
        c.setClienteNombre(rs.getString("cliente_nombre_completo"));
        c.setTelefonoCliente(rs.getString("cliente_telefono"));
        c.setFecha(date(rs, "cita_fecha"));
        c.setHora(rs.getString("cita_hora"));
        c.setMotivo(rs.getString("cita_motivo"));
        c.setEstado(rs.getString("cita_estado"));
        c.setPersonalAsignado(rs.getString("personal_asignado"));
        c.setConPersonal(c.getPersonalAsignado() != null && !c.getPersonalAsignado().isBlank());
        return c;
    }

    static DiagnosticoListadoView diagnosticoListado(ResultSet rs) throws SQLException {
        DiagnosticoListadoView d = new DiagnosticoListadoView();
        d.setDiagnosticoId(rs.getLong("diagnostico_id"));
        d.setCitaId(rs.getLong("cita_id"));
        d.setFecha(date(rs, "diagnostico_fecha"));
        d.setDescripcion(rs.getString("diagnostico_descripcion"));
        d.setMascotaNombre(rs.getString("mascota_nombre"));
        d.setClienteNombre(rs.getString("cliente_nombre_completo"));
        d.setEstadoCita(rs.getString("cita_estado"));
        return d;
    }

    static Diagnostico diagnostico(ResultSet rs) throws SQLException {
        Diagnostico d = new Diagnostico();
        d.setDiagnosticoId(rs.getLong("diagnostico_id"));
        d.setCitaId(rs.getLong("cita_id"));
        d.setDiagnosticoFecha(date(rs, "diagnostico_fecha"));
        d.setDiagnosticoDescripcion(rs.getString("diagnostico_descripcion"));
        d.setMascotaNombre(rs.getString("mascota_nombre"));
        d.setClienteNombre(rs.getString("cliente_nombre_completo"));
        d.setEstadoCita(rs.getString("cita_estado"));
        d.setActiva(rs.getInt("is_active") == 1);
        return d;
    }

    static Servicio servicio(ResultSet rs) throws SQLException {
        Servicio s = new Servicio();
        s.setServicioId(rs.getLong("servicio_id"));
        s.setServicioNombre(rs.getString("servicio_nombre"));
        s.setActiva(rs.getInt("is_active") == 1);
        s.setCreatedAt(timestamp(rs, "created_at"));
        return s;
    }

    static ClienteMascotaView clienteMascotaView(ResultSet rs) throws SQLException {
        ClienteMascotaView v = new ClienteMascotaView();
        v.setIdCliente(rs.getLong("id_cliente"));
        v.setNombreCompleto(rs.getString("nombre_completo"));
        v.setTelefono(rs.getString("telefono"));
        v.setDireccion(rs.getString("direccion"));
        v.setCorreo(rs.getString("correo"));
        v.setFechaRegistro(timestamp(rs, "fecha_registro"));
        v.setTotalMascotas(rs.getInt("total_mascotas"));
        return v;
    }

    static MascotaClienteView mascotaClienteView(ResultSet rs) throws SQLException {
        MascotaClienteView v = new MascotaClienteView();
        v.setIdMascota(rs.getLong("id_mascota"));
        v.setNombreMascota(rs.getString("nombre_mascota"));
        v.setEspecie(rs.getString("especie"));
        v.setSexoDescripcion(rs.getString("sexo_descripcion"));
        v.setSexoCodigo(rs.getString("sexo_codigo"));
        v.setEdad(rs.getInt("edad"));
        v.setIdCliente(rs.getLong("id_cliente"));
        v.setNombreDueno(rs.getString("nombre_dueno"));
        v.setTelefonoDueno(rs.getString("telefono_dueno"));
        v.setCorreoDueno(rs.getString("correo_dueno"));
        return v;
    }

    static HistorialClinicoView historialClinicoView(ResultSet rs) throws SQLException {
        HistorialClinicoView v = new HistorialClinicoView();
        v.setIdMascota(rs.getLong("id_mascota"));
        v.setNombreMascota(rs.getString("nombre_mascota"));
        v.setEspecie(rs.getString("especie"));
        v.setIdCliente(rs.getLong("id_cliente"));
        v.setNombreDueno(rs.getString("nombre_dueno"));
        v.setIdCita(rs.getLong("id_cita"));
        v.setFechaCita(date(rs, "fecha_cita"));
        v.setHoraCita(rs.getString("hora_cita"));
        v.setMotivoCita(rs.getString("motivo_cita"));
        v.setEstadoCita(rs.getString("estado_cita"));
        v.setIdDiagnostico(longOrNull(rs, "id_diagnostico"));
        v.setFechaDiagnostico(date(rs, "fecha_diagnostico"));
        v.setDiagnostico(rs.getString("diagnostico"));
        v.setIdServicio(longOrNull(rs, "id_servicio"));
        v.setServicioAplicado(rs.getString("servicio_aplicado"));
        v.setIndicacion(rs.getString("indicacion"));
        v.setDosis(rs.getString("dosis"));
        return v;
    }

    static CitaPersonalView citaPersonalView(ResultSet rs) throws SQLException {
        CitaPersonalView v = new CitaPersonalView();
        v.setIdCita(rs.getLong("id_cita"));
        v.setFechaCita(date(rs, "fecha_cita"));
        v.setHoraCita(rs.getString("hora_cita"));
        v.setMotivo(rs.getString("motivo"));
        v.setEstado(rs.getString("estado"));
        v.setIdMascota(rs.getLong("id_mascota"));
        v.setNombreMascota(rs.getString("nombre_mascota"));
        v.setEspecie(rs.getString("especie"));
        v.setNombreDueno(rs.getString("nombre_dueno"));
        v.setTelefonoDueno(rs.getString("telefono_dueno"));
        v.setIdPersonal(longOrNull(rs, "id_personal"));
        v.setNombrePersonal(rs.getString("nombre_personal"));
        v.setCargo(rs.getString("cargo"));
        return v;
    }

    static DiagnosticoFrecuenteView diagnosticoFrecuenteView(ResultSet rs) throws SQLException {
        DiagnosticoFrecuenteView v = new DiagnosticoFrecuenteView();
        v.setDiagnostico(rs.getString("diagnostico"));
        v.setTotalCasos(rs.getInt("total_casos"));
        v.setPrimerRegistro(date(rs, "primer_registro"));
        v.setUltimoRegistro(date(rs, "ultimo_registro"));
        return v;
    }

    static TratamientoDiagnosticoView tratamientoDiagnosticoView(ResultSet rs) throws SQLException {
        TratamientoDiagnosticoView v = new TratamientoDiagnosticoView();
        v.setIdDiagnostico(rs.getLong("id_diagnostico"));
        v.setFechaDiagnostico(date(rs, "fecha_diagnostico"));
        v.setDiagnostico(rs.getString("diagnostico"));
        v.setIdCita(rs.getLong("id_cita"));
        v.setNombreMascota(rs.getString("nombre_mascota"));
        v.setIdServicio(rs.getLong("id_servicio"));
        v.setServicio(rs.getString("servicio"));
        v.setIndicacion(rs.getString("indicacion"));
        v.setDosis(rs.getString("dosis"));
        return v;
    }

    static DetalleServicioView detalleServicioView(ResultSet rs) throws SQLException {
        DetalleServicioView v = new DetalleServicioView();
        v.setIdDiagnostico(rs.getLong("diagnostico_id"));
        v.setFechaDiagnostico(date(rs, "diagnostico_fecha"));
        v.setDiagnostico(rs.getString("diagnostico_descripcion"));
        v.setIdCita(rs.getLong("cita_id"));
        v.setFechaCita(date(rs, "cita_fecha"));
        v.setEstadoCita(rs.getString("cita_estado"));
        v.setNombreMascota(rs.getString("mascota_nombre"));
        v.setNombreDueno(rs.getString("cliente_nombre_completo"));
        v.setIdServicio(rs.getLong("servicio_id"));
        v.setServicio(rs.getString("servicio_nombre"));
        v.setIndicacion(rs.getString("detalle_servicio_indicacion"));
        v.setDosis(rs.getString("detalle_servicio_dosis"));
        v.setActivo(rs.getInt("is_active") == 1);
        return v;
    }

    static ResumenPersonalView resumenPersonalView(ResultSet rs) throws SQLException {
        ResumenPersonalView v = new ResumenPersonalView();
        v.setIdPersonal(rs.getLong("id_personal"));
        v.setNombrePersonal(rs.getString("nombre_personal"));
        v.setCargo(rs.getString("cargo"));
        v.setTelefono(rs.getString("telefono"));
        v.setCorreo(rs.getString("correo"));
        v.setTotalCitasAsignadas(rs.getInt("total_citas_asignadas"));
        v.setCitasCompletadas(rs.getInt("citas_completadas"));
        v.setCitasPendientes(rs.getInt("citas_pendientes"));
        return v;
    }

    private static LocalDateTime timestamp(ResultSet rs, String columna) throws SQLException {
        Timestamp valor = rs.getTimestamp(columna);
        return valor == null ? null : valor.toLocalDateTime();
    }

    private static LocalDate date(ResultSet rs, String columna) throws SQLException {
        java.sql.Date valor = rs.getDate(columna);
        return valor == null ? null : valor.toLocalDate();
    }

    private static Long longOrNull(ResultSet rs, String columna) throws SQLException {
        long valor = rs.getLong(columna);
        return rs.wasNull() ? null : valor;
    }
}
