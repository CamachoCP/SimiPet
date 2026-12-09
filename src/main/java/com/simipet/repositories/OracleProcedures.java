package com.simipet.repositories;

import com.simipet.dto.MascotaNuevaForm;
import com.simipet.dto.ResultadoProcedimiento;
import com.simipet.util.MensajesOracle;
import org.springframework.dao.DataAccessException;
import org.springframework.jdbc.core.SqlOutParameter;
import org.springframework.jdbc.core.SqlParameter;
import org.springframework.jdbc.core.simple.SimpleJdbcCall;
import org.springframework.stereotype.Repository;

import javax.sql.DataSource;
import java.sql.Types;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.Map;

/**
 * Envoltorio de los seis procedimientos almacenados de Oracle. Los
 * procedimientos hacen COMMIT/ROLLBACK internamente, por eso NO se envuelven
 * en transacciones de Spring.
 */
@Repository
public class OracleProcedures {

    private final SimpleJdbcCall registrarClienteMascota;
    private final SimpleJdbcCall agendarCita;
    private final SimpleJdbcCall asignarPersonalCita;
    private final SimpleJdbcCall registrarDiagnostico;
    private final SimpleJdbcCall agregarDetalleServicio;
    private final SimpleJdbcCall cancelarCita;

    public OracleProcedures(DataSource dataSource) {
        this.registrarClienteMascota = new SimpleJdbcCall(dataSource)
                .withProcedureName("SP_REGISTRAR_CLIENTE_MASCOTA")
                .withoutProcedureColumnMetaDataAccess()
                .declareParameters(
                        new SqlParameter("in_nombre", Types.VARCHAR),
                        new SqlParameter("in_apellido_p", Types.VARCHAR),
                        new SqlParameter("in_apellido_m", Types.VARCHAR),
                        new SqlParameter("in_telefono", Types.VARCHAR),
                        new SqlParameter("in_direccion", Types.VARCHAR),
                        new SqlParameter("in_correo", Types.VARCHAR),
                        new SqlParameter("in_mascota_nombre", Types.VARCHAR),
                        new SqlParameter("in_especie", Types.VARCHAR),
                        new SqlParameter("in_sexo", Types.CHAR),
                        new SqlParameter("in_edad", Types.INTEGER),
                        new SqlOutParameter("out_success", Types.NUMERIC),
                        new SqlOutParameter("out_message", Types.VARCHAR),
                        new SqlOutParameter("out_cliente_id", Types.NUMERIC),
                        new SqlOutParameter("out_mascota_id", Types.NUMERIC));

        this.agendarCita = new SimpleJdbcCall(dataSource)
                .withProcedureName("SP_AGENDAR_CITA")
                .withoutProcedureColumnMetaDataAccess()
                .declareParameters(
                        new SqlParameter("in_id_mascota", Types.NUMERIC),
                        new SqlParameter("in_id_personal", Types.NUMERIC),
                        new SqlParameter("in_fecha_cita", Types.DATE),
                        new SqlParameter("in_hora_cita", Types.VARCHAR),
                        new SqlParameter("in_motivo", Types.VARCHAR),
                        new SqlOutParameter("out_success", Types.NUMERIC),
                        new SqlOutParameter("out_message", Types.VARCHAR),
                        new SqlOutParameter("out_cita_id", Types.NUMERIC));

        this.asignarPersonalCita = new SimpleJdbcCall(dataSource)
                .withProcedureName("SP_ASIGNAR_PERSONAL_CITA")
                .withoutProcedureColumnMetaDataAccess()
                .declareParameters(
                        new SqlParameter("in_id_cita", Types.NUMERIC),
                        new SqlParameter("in_id_personal", Types.NUMERIC),
                        new SqlOutParameter("out_success", Types.NUMERIC),
                        new SqlOutParameter("out_message", Types.VARCHAR));

        this.registrarDiagnostico = new SimpleJdbcCall(dataSource)
                .withProcedureName("SP_REGISTRAR_DIAGNOSTICO")
                .withoutProcedureColumnMetaDataAccess()
                .declareParameters(
                        new SqlParameter("in_id_cita", Types.NUMERIC),
                        new SqlParameter("in_descripcion", Types.VARCHAR),
                        new SqlOutParameter("out_success", Types.NUMERIC),
                        new SqlOutParameter("out_message", Types.VARCHAR),
                        new SqlOutParameter("out_diagnostico_id", Types.NUMERIC));

        this.agregarDetalleServicio = new SimpleJdbcCall(dataSource)
                .withProcedureName("SP_AGREGAR_DETALLE_SERVICIO")
                .withoutProcedureColumnMetaDataAccess()
                .declareParameters(
                        new SqlParameter("in_id_diagnostico", Types.NUMERIC),
                        new SqlParameter("in_id_servicio", Types.NUMERIC),
                        new SqlParameter("in_indicacion", Types.VARCHAR),
                        new SqlParameter("in_dosis", Types.VARCHAR),
                        new SqlOutParameter("out_success", Types.NUMERIC),
                        new SqlOutParameter("out_message", Types.VARCHAR));

        this.cancelarCita = new SimpleJdbcCall(dataSource)
                .withProcedureName("SP_CANCELAR_CITA")
                .withoutProcedureColumnMetaDataAccess()
                .declareParameters(
                        new SqlParameter("in_id_cita", Types.NUMERIC),
                        new SqlOutParameter("out_success", Types.NUMERIC),
                        new SqlOutParameter("out_message", Types.VARCHAR));
    }

    public ResultadoProcedimiento registrarClienteMascota(MascotaNuevaForm form) {
        Map<String, Object> params = new HashMap<>();
        params.put("in_nombre", form.getClienteNombre());
        params.put("in_apellido_p", form.getClienteApellidoP());
        params.put("in_apellido_m", vacioANull(form.getClienteApellidoM()));
        params.put("in_telefono", form.getClienteTelefono());
        params.put("in_direccion", form.getClienteDireccion());
        params.put("in_correo", form.getClienteCorreo());
        params.put("in_mascota_nombre", form.getMascotaNombre());
        params.put("in_especie", form.getMascotaEspecie());
        params.put("in_sexo", form.getMascotaSexo() == null ? null : form.getMascotaSexo().toUpperCase());
        params.put("in_edad", form.getMascotaEdad());
        try {
            Map<String, Object> out = registrarClienteMascota.execute(params);
            ResultadoProcedimiento resultado = interpretar(out);
            if (resultado.isExito()) {
                resultado.conClienteId(numeroLargo(out.get("out_cliente_id")));
                resultado.conMascotaId(numeroLargo(out.get("out_mascota_id")));
            }
            return resultado;
        } catch (DataAccessException ex) {
            return errorTecnico(ex);
        }
    }

    public ResultadoProcedimiento agendarCita(Long mascotaId, Long personalId, LocalDate fecha,
                                              String hora, String motivo) {
        Map<String, Object> params = new HashMap<>();
        params.put("in_id_mascota", mascotaId);
        params.put("in_id_personal", personalId);
        params.put("in_fecha_cita", fecha == null ? null : java.sql.Date.valueOf(fecha));
        params.put("in_hora_cita", hora);
        params.put("in_motivo", motivo);
        try {
            Map<String, Object> out = agendarCita.execute(params);
            ResultadoProcedimiento resultado = interpretar(out);
            if (resultado.isExito()) {
                resultado.conCitaId(numeroLargo(out.get("out_cita_id")));
            }
            return resultado;
        } catch (DataAccessException ex) {
            return errorTecnico(ex);
        }
    }

    public ResultadoProcedimiento asignarPersonalCita(Long citaId, Long personalId) {
        Map<String, Object> params = new HashMap<>();
        params.put("in_id_cita", citaId);
        params.put("in_id_personal", personalId);
        try {
            return interpretar(asignarPersonalCita.execute(params));
        } catch (DataAccessException ex) {
            return errorTecnico(ex);
        }
    }

    public ResultadoProcedimiento registrarDiagnostico(Long citaId, String descripcion) {
        Map<String, Object> params = new HashMap<>();
        params.put("in_id_cita", citaId);
        params.put("in_descripcion", descripcion);
        try {
            Map<String, Object> out = registrarDiagnostico.execute(params);
            ResultadoProcedimiento resultado = interpretar(out);
            if (resultado.isExito()) {
                resultado.conDiagnosticoId(numeroLargo(out.get("out_diagnostico_id")));
            }
            return resultado;
        } catch (DataAccessException ex) {
            return errorTecnico(ex);
        }
    }

    public ResultadoProcedimiento agregarDetalleServicio(Long diagnosticoId, Long servicioId,
                                                        String indicacion, String dosis) {
        Map<String, Object> params = new HashMap<>();
        params.put("in_id_diagnostico", diagnosticoId);
        params.put("in_id_servicio", servicioId);
        params.put("in_indicacion", indicacion);
        params.put("in_dosis", dosis);
        try {
            return interpretar(agregarDetalleServicio.execute(params));
        } catch (DataAccessException ex) {
            return errorTecnico(ex);
        }
    }

    public ResultadoProcedimiento cancelarCita(Long citaId) {
        Map<String, Object> params = new HashMap<>();
        params.put("in_id_cita", citaId);
        try {
            return interpretar(cancelarCita.execute(params));
        } catch (DataAccessException ex) {
            return errorTecnico(ex);
        }
    }

    private ResultadoProcedimiento interpretar(Map<String, Object> out) {
        boolean exito = numero(out.get("out_success")) == 1;
        String mensaje = MensajesOracle.limpiar(texto(out.get("out_message")));
        if (mensaje == null || mensaje.isBlank()) {
            mensaje = exito ? "Operacion realizada correctamente."
                    : "La base de datos rechazo la operacion.";
        }
        return exito ? ResultadoProcedimiento.exito(mensaje) : ResultadoProcedimiento.error(mensaje);
    }

    private ResultadoProcedimiento errorTecnico(DataAccessException ex) {
        return ResultadoProcedimiento.error(MensajesOracle.mensajeFriendly(ex));
    }

    private int numero(Object valor) {
        return valor instanceof Number numero ? numero.intValue() : 0;
    }

    private Long numeroLargo(Object valor) {
        return valor instanceof Number numero ? numero.longValue() : null;
    }

    private String texto(Object valor) {
        return valor == null ? null : valor.toString();
    }

    private String vacioANull(String valor) {
        return valor == null || valor.isBlank() ? null : valor.trim();
    }
}
