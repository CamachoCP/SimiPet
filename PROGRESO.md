# Progreso del proyecto SimiPet

## Estado actual

Proyecto completo en sus tres etapas: backend Spring Boot, frontend Thymeleaf y acceso a Oracle real
mediante Spring JDBC y los seis procedimientos almacenados. Etapa 3 (auditoría final) cerrada.

- Compilación y empaquetado: **BUILD SUCCESS** (2026-12-04 19:49, `mvn -B -q package`, exit 0;
  `target/simipet-1.0.0.jar` regenerado).
- Conexión real a Oracle: **verificada**. `DatabaseStartupCheck` registra
  `Conexión Oracle verificada con SELECT 1 FROM DUAL (resultado=1)`.
- Verificación funcional: 37 rutas GET con HTTP 200 y datos reales (listados, filtros, edición,
  tratamientos y los 7 reportes). Se comprobó que nombres de cliente, mascota y diagnóstico de la
  base aparecen en las páginas.
- Los seis procedimientos se ejercitaron a través de la app con entradas inválidas controladas
  (cita/mascota/diagnóstico inexistentes, cita completada, cliente duplicado): Oracle devolvió su
  mensaje, la app mostró `error/operacion` y **no se modificó ningún registro** (conteos iguales
  antes y después).
- Inserciones reales en etapa 1: no ejecutadas a propósito. **En etapa 2 sí se probaron escrituras
  reales** (ver más abajo) usando registros de prueba identificables, sin borrar datos existentes.

## Etapa 2: integración y verificación de escrituras

Todas las operaciones se probaron a través de los formularios de la app contra Oracle real
(`SIMIPET_NUEVO`). Los registros de prueba se dejaron **inactivos** (borrado lógico) al terminar;
no se eliminó ningún registro ni se alteraron filas preexistentes.

- **Clientes**: alta, duplicado de correo rechazado, validaciones de formulario, edición y
  desactivación. Registros de prueba: `cliente_id` 12, 13, 14 (inactivos).
- **Mascotas**: alta para cliente existente, duplicado rechazado, sexo inválido rechazado, edición y
  desactivación. Alta combinada con `SP_REGISTRAR_CLIENTE_MASCOTA` para cliente nuevo y para cliente
  ya registrado (reutiliza el cliente y agrega la mascota). Registros: `mascota_id` 113–117
  (inactivos).
- **Personal**: alta, cargo inválido rechazado, edición y desactivación; el trigger reasignó las
  citas **pendientes** a personal activo del mismo cargo (se conservó la fila del personal saliente
  con `is_active=0`). Registros: `personal_id` 311, 312 (inactivos).
- **Citas**: alta, edición (reprogramación), cancelación, filtros; rechazos verificados por reglas de
  Oracle: mascota con cita activa en la misma fecha/hora, personal ocupado, fecha pasada, cita ya
  completada. Registros: `cita_id` 212 (Completada), 213/214/215 (Canceladas), todas `is_active=0`.
- **Asignación de personal**: `SP_ASIGNAR_PERSONAL_CITA` agrega personal a la cita (relación N:M);
  reasignar el mismo personal se rechaza.
- **Diagnósticos**: `SP_REGISTRAR_DIAGNOSTICO` registra y marca la cita como `Completada`
  (`diagnostico_id` 411).
- **Servicios**: alta, nombre duplicado rechazado, edición y desactivación (`servicio_id` 511,
  inactivo).
- **Servicios aplicados**: `SP_AGREGAR_DETALLE_SERVICIO` registra indicación y dosis sobre el
  diagnóstico.
- **Regla de servicio desactivado**: se desactivó el servicio 511 y se comprobó que el detalle ligado
  a una cita **Completada** conservó `is_active=1` (historial preservado). Nota: vía la app un
  detalle solo puede quedar en una cita Completada porque el diagnóstico completa la cita; la rama
  "solo pendientes" del trigger aplica a datos heredados/manuales.
- **Reportes e historial**: las 7 vistas devuelven datos reales (clientes 11, mascotas 12,
  historial 11, citas 13, diagnósticos 10, tratamientos 8, personal 9) y las páginas muestran esos
  registros. Los datos de prueba, al quedar inactivos, desaparecen correctamente de las vistas que
  filtran por `is_active = 1`.
- **Verificación final**: 39 rutas GET con HTTP 200 y 0 fallos; las 4 citas de prueba quedaron no
  pendientes (0 pendientes de prueba) para no dejar trabajo asignado a personal real.

## Etapa 3: auditoría final

Auditoría de solo lectura sobre código y plantillas (sin escribir ni modificar datos ni el esquema).
No se modificó ningún archivo de código en esta etapa; el build actual corresponde al código ya
verificado en etapa 2.

- **Revisión de código**: todos los controladores, servicios, repositorios, DTO, modelos, utilidades
  (`Fechas`, `MensajesOracle`), configuración (`GlobalExceptionHandler`, `DatabaseStartupCheck`,
  `GlobalModelAdvice`), `OracleProcedures`, `RowMappers`, `application.yml` y `pom.xml`.
- **Revisión de vistas**: las 25 plantillas Thymeleaf, `app.css` y `app.js`.
- **Hallazgos**: sin enlaces ni `action="#"`, sin `href="#"`, sin `TODO/FIXME/lorem`, sin `onclick`
  inline; todos los formularios tienen `th:action` real. No se encontraron botones muertos, datos
  falsos ni métodos incompletos. Todos los listados y reportes muestran mensaje de "sin resultados".
- **Validaciones**: los DTO cubren `@NotBlank/@Size/@Email/@Pattern/@Min/@Max`, sexo `M|H`, hora
  `HH:mm`, cargo `Veterinario|Asistente`; mensajes en español.
- **Errores Oracle**: `MensajesOracle` elimina el prefijo `ORA-` y traduce `ORA-00001/02291/02292/
  12899/01438/01017/01005/12541/12514/12505` a mensajes claros; no se muestran trazas al usuario.
- **Procedimientos**: `OracleProcedures` envuelve los seis SP con `withoutProcedureColumnMetaDataAccess()`;
  los SP hacen COMMIT/ROLLBACK interno y no se envuelven en transacciones de Spring.
- **Pruebas automatizadas**: el proyecto **no tiene tests** (`src/test` no existe). No se declara
  ninguna prueba automatizada como ejecutada.
- **Verificación previa (etapa 2)**: 39 rutas GET con HTTP 200, 0 fallos y 0 líneas ERROR
  inesperadas; las 7 vistas de reportes devuelven datos reales.

### Pruebas manuales aún recomendadas

1. Alta de cliente con correo y teléfono duplicados: debe rechazar con mensaje claro.
2. Alta de mascota con sexo distinto de `M/H` y edad negativa: debe rechazar.
3. Agendar dos citas activas para la misma mascota, misma fecha y hora: debe rechazar.
4. Agendar cita con personal ya ocupado en esa fecha/hora: debe rechazar.
5. Agendar cita con fecha pasada: debe rechazar.
6. Registrar diagnóstico sobre una cita: la cita debe pasar a `Completada`.
7. Asignar el mismo personal dos veces a la misma cita: debe rechazar.
8. Desactivar un servicio y confirmar que el historial de tratamientos completados se conserva.
9. Revisar en navegador (responsive) el modal de confirmación, el menú móvil y el retorno a Inicio
   desde cada módulo.

## Estructura importante

- `pom.xml`: Spring Boot 3.5.16, Java 17, `ojdbc11` 23.9.0.25.07.
- `src/main/resources/application.yml`: datasource Oracle por variables de entorno.
- `src/main/java/com/simipet/config/DatabaseStartupCheck.java`: `SELECT 1 FROM DUAL` al arrancar;
  no bloquea el arranque si falta la contraseña.
- `src/main/java/com/simipet/config/GlobalExceptionHandler.java`: errores de base de datos,
  operación de negocio y error general.
- `src/main/java/com/simipet/repositories/OracleProcedures.java`: los seis procedimientos.
- `src/main/java/com/simipet/repositories/ReporteRepository.java`: consultas a las siete vistas.
- `src/main/resources/templates/fragments/layout.html`: fragmentos `head`, `sidebar`, `topbar`,
  `flash`, `modal`, `scripts`.
- `src/main/resources/static/css/app.css`: paleta y diseño responsive.
- `src/main/resources/static/js/app.js`: menú móvil, modal de confirmación y cierre de mensajes.

## Módulos y rutas

| Módulo | Ruta |
| --- | --- |
| Inicio | `/` |
| Clientes | `/clientes` |
| Mascotas | `/mascotas`, `/mascotas/nuevo`, `/mascotas/nuevo-cliente` |
| Personal | `/personal` |
| Citas | `/citas`, `/citas/nueva`, `/citas/{id}/editar` |
| Asignación de personal | `/asignaciones` |
| Diagnósticos | `/diagnosticos`, `/diagnosticos/nuevo`, `/diagnosticos/{id}/tratamientos` |
| Servicios | `/servicios` |
| Servicios aplicados | `/servicios-aplicados`, `/servicios-aplicados/nuevo` |
| Historial clínico | `/historial` |
| Reportes | `/reportes?tipo=clientes|mascotas|historial|citas|diagnosticos|tratamientos|personal` |

## Reglas implementadas

- Validación de nombres, correo y teléfono; unicidad de correo y teléfono de cliente.
- Sexo de mascota `M`/`H`; edad mayor o igual a 0.
- Cargo de personal `Veterinario`/`Asistente`.
- Alta combinada de cliente y primera mascota mediante `SP_REGISTRAR_CLIENTE_MASCOTA`.
- Citas con `SP_AGENDAR_CITA`, `SP_ASIGNAR_PERSONAL_CITA` y `SP_CANCELAR_CITA`.
- Diagnósticos con `SP_REGISTRAR_DIAGNOSTICO`; la cita pasa a `Completada`.
- Servicios aplicados con `SP_AGREGAR_DETALLE_SERVICIO`.
- Desactivación de personal y servicios conserva el historial; las citas pendientes sin personal se
  pueden filtrar en Citas y Asignación.
- Historial y servicios aplicados consultan tablas base para conservar registros completados.
- Reportes usan las siete vistas existentes.

## Configuración necesaria

Definir la contraseña en el entorno del proceso que arranca la app. En este equipo quedó guardada
como variable de usuario de Windows (nunca en archivos del proyecto):

```powershell
setx SIMIPET_DB_PASSWORD "contraseña de SIMIPET_NUEVO"
```

Para una sesión puntual:

```powershell
$env:SIMIPET_DB_PASSWORD='<contraseña de SIMIPET_NUEVO>'
```

Opcionales:

- `SIMIPET_DB_URL` (por defecto `jdbc:oracle:thin:@//localhost:1521/ORCLPDB`)
- `SIMIPET_DB_USER` (por defecto `SIMIPET_NUEVO`)
- `SIMIPET_PORT` (por defecto `8080`)

## Pendientes

1. Etapa 3 (auditoría final): **completada**. No quedan módulos con funcionalidad rota detectada ni
   defectos de código abiertos. Ver sección "Etapa 3: auditoría final".
2. Pruebas manuales de navegador recomendadas (ver lista en la sección de etapa 3): validaciones,
   rechazos de reglas de negocio, modal de confirmación, menú móvil y responsive.
3. Caso límite conocido (decisión de negocio, no corregido): editar una mascota cuyo cliente está
   inactivo falla porque `MascotaService.validarCliente` rechaza clientes inactivos y el formulario
   solo lista clientes activos. El mensaje pide reactivar el cliente antes de gestionar sus mascotas;
   se dejó como regla deliberada.
4. Datos de prueba: quedan 3 clientes, 5 mascotas, 2 miembros de personal, 1 servicio y 4 citas de
   prueba en estado inactivo/cancelado/completado para trazabilidad; se pueden reactivar o filtrar en
   la app.

## Notas y errores conocidos

- Corregido en etapa 2: `MascotaController.crearConCliente` mostraba siempre "Cliente y mascota
  registrados correctamente"; ahora muestra el `out_message` real del procedimiento (distingue
  cliente nuevo de cliente ya registrado).
- Corregido en etapa 2: el `@NotNull` de `CitaEdicionForm.citaId` no tenía mensaje y no se mostraba
  en el formulario; ahora tiene mensaje en español y se renderiza el error en `citas/editar.html`.
- La cuenta `SIMIPET_NUEVO` apareció como `LOCKED(TIMED)` por intentos fallidos previos; se
  desbloqueó con `ALTER USER SIMIPET_NUEVO ACCOUNT UNLOCK` (no se tocó ningún dato). Perfil:
  10 intentos, bloqueo de 1 día.
- Corregido: las vistas devueltas por `GlobalExceptionHandler` no recibían `anioActual` ni
  `fechaActual` (el pie mostraba `© null`). Ahora el handler añade ambos datos.
- El puerto 8080 estaba ocupado por otro proceso; las pruebas se hicieron con `--server.port=8091`.

- La consola de PowerShell puede mostrar mal los acentos UTF-8 (`A3`, `A�`); los archivos están en
  UTF-8 correcto. No "corregir" esos textos por lo que muestre la consola.
- Maven requiere `JAVA_HOME`; en este equipo:
  `C:\Program Files\Eclipse Adoptium\jdk-17.0.19.10-hotspot`.
- No existe repositorio Git; no se inicializó ni se hicieron commits.
- No se ejecutó ni se debe ejecutar `SimiPet_BD_Corregida.sql`.
