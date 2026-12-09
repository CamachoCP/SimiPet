# Reglas permanentes del proyecto SimiPet

## Alcance

Aplicación web de gestión para el hospital veterinario SimiPet. Etapa 1: backend Spring Boot,
frontend Thymeleaf e integración real con Oracle. No incluye login, cuentas, contraseñas de
usuario ni roles.

## Stack

- Java 17.
- Spring Boot 3.5.16 (Spring MVC, Thymeleaf, Spring JDBC).
- Oracle Database 21c, driver `ojdbc11` 23.9.0.25.07.
- Maven 3.9.9.
- No usar JPA/Hibernate salvo autorización explícita.

## Base de datos

- El esquema existente es `SIMIPET_NUEVO`. La base ya está instalada.
- **Nunca** ejecutar `SimiPet_BD_Corregida.sql`, su limpieza, sus INSERT, sus pruebas, ni modificar
  tablas, columnas, constraints, triggers, procedimientos, vistas o registros. Ese archivo es
  únicamente referencia.
- No recrear ni inicializar la base de datos desde la aplicación.
- Conexión: `jdbc:oracle:thin:@//localhost:1521/ORCLPDB`, usuario `SIMIPET_NUEVO`.
- La contraseña se lee exclusivamente de la variable de entorno `SIMIPET_DB_PASSWORD`.
  Nunca escribirla en archivos, código, logs, commits ni documentación.
- La comprobación de conexión es de solo lectura (`SELECT 1 FROM DUAL`).

## Procedimientos almacenados obligatorios

Usar los seis procedimientos con parámetros reales, sin duplicar en Java las reglas que Oracle ya valida:

- `SP_REGISTRAR_CLIENTE_MASCOTA`
- `SP_AGENDAR_CITA`
- `SP_ASIGNAR_PERSONAL_CITA`
- `SP_REGISTRAR_DIAGNOSTICO`
- `SP_AGREGAR_DETALLE_SERVICIO`
- `SP_CANCELAR_CITA`

Los procedimientos hacen COMMIT/ROLLBACK interno; no envolverlos en transacciones adicionales.

## Reglas de negocio

- Validar nombres, correo y teléfono; no duplicar correo ni teléfono de cliente.
- Sexo de mascota solo `M` o `H`; edad mayor o igual a 0.
- Cargo de personal solo `Veterinario` o `Asistente`.
- Desactivar personal no elimina citas pendientes: el trigger reasigna el mismo cargo cuando puede y
  las citas sin personal deben quedar identificables.
- Estados de cita: `Pendiente`, `Completada`, `Cancelada`; conservar historial.
- No permitir dos citas activas para la misma mascota en la misma fecha y hora; validar
  disponibilidad del personal.
- Un diagnóstico se asocia a una cita existente y marca esa cita como `Completada`.
- La columna de servicio es `servicio_nombre`.
- Desactivar un servicio solo desactiva detalles de citas pendientes; el historial completado se conserva.
- Las vistas de reportes usan las siete vistas existentes; el historial y los servicios aplicados
  consultan tablas base para conservar registros históricos.

## Arquitectura

- Capas: `controllers`, `services`, `repositories`, `models`, `dto`, `config`, `util`.
- Vistas: `src/main/resources/templates`; estáticos: `static/css`, `static/js`, `static/images`.
- El navegador nunca se conecta a Oracle; todo pasa por el backend.
- SQL siempre parametrizado.
- Errores centralizados en `GlobalExceptionHandler` y mensajes claros para el usuario.
- Fechas de presentación formateadas en los DTO (`dd/MM/yyyy`).

## Interfaz

- Idioma de la interfaz: español.
- Paleta: fondo `#202A33`, paneles `#293640`, superficies `#35434D`, acento `#48B9A3`,
  texto principal `#E7EDF0`, texto secundario `#AAB8C1`.
- Sidebar con iconos y nombres, barra superior, tablas legibles, formularios limpios, modales de
  confirmación, mensajes claros y diseño responsive.
- Evitar colores fluorescentes, negro puro, animaciones excesivas y decoración innecesaria.

## Comandos

Maven requiere `JAVA_HOME`:

```powershell
$env:JAVA_HOME='C:\Program Files\Eclipse Adoptium\jdk-17.0.19.10-hotspot'
& "C:\Users\camac\.m2\wrapper\dists\apache-maven-3.9.9-bin\33b4b2b4\apache-maven-3.9.9\bin\mvn.cmd" -B package
```

Para ejecutar:

```powershell
$env:SIMIPET_DB_PASSWORD='<contraseña>'
java -jar target/simipet-1.0.0.jar
```

Abrir `http://localhost:8080`.

## Calidad

- No declarar una funcionalidad como terminada sin implementarla y comprobarla.
- Reportar con honestidad lo que falta o está bloqueado.
- No crear un repositorio Git ni hacer commits salvo que el usuario lo pida.
