# Sistema de Reservas de Asesorías ICPNA

Aplicación web para gestionar asesorías de Speaking, Writing y atención administrativa del
Instituto Cultural Peruano Norteamericano. La interfaz está orientada al servicio institucional;
los detalles técnicos se mantienen únicamente en el código y en esta documentación.

## Funcionalidades incluidas

- Registro de estudiantes con información personal e institucional.
- Consulta de horarios por fecha, sede, especialidad y modalidad.
- Reserva de cupos con validación de disponibilidad y cruces de horario.
- Confirmación visual, cancelación dentro del plazo y reprogramación de citas.
- Creación, edición, cancelación y eliminación controlada de horarios.
- Registro, edición, asignación, desactivación y eliminación controlada de asesores.
- Registro de asistencia, tardanza e inasistencia.
- Reportes CSV de uso, demanda y asistencia.
- Registro, actualización, desactivación y eliminación controlada de usuarios.
- Inicio y cierre de sesión con contraseñas cifradas mediante BCrypt.
- Redirección automática y autorización de páginas según el perfil del usuario.
- Protección para que cada estudiante gestione únicamente sus propias reservas.
- Diseño adaptable a computadoras, tabletas y celulares.

## Arquitectura interna

```text
src/main/java/pe/edu/icpna/mvc/
├── model/          Entidades y enumeraciones del dominio
├── repository/     Interfaces de acceso a datos
├── controller/     Controladores de solicitudes HTTP
├── config/         Reglas de acceso y autenticación
└── IcpnaMvcApplication.java

src/main/resources/
├── templates/      Vistas Thymeleaf
├── static/css/     Estilos de la aplicación
├── static/js/      Interacciones de la interfaz
└── application.properties
```

## Base de datos MySQL 8

La configuración predeterminada utiliza:

```properties
spring.datasource.url=jdbc:mysql://localhost:3306/icpna_reservas?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=America/Lima
spring.datasource.username=root
spring.datasource.password=root
```

Puede modificar esos valores en `src/main/resources/application.properties` o utilizar las
variables `DB_URL`, `DB_USER` y `DB_PASSWORD`.

### Preparación

1. Ejecute `database/crear_base_datos.sql` conectado al servidor MySQL.
2. Seleccione la base `icpna_reservas`.
3. Ejecute `database/schema.sql`.
4. Ejecute `database/datos_iniciales.sql`.

El último script crea un escenario completo con usuarios, estudiantes, asesores, horarios,
reservas confirmadas y canceladas, asistencias y reportes.

Desde una terminal también puede ejecutar:

```bash
mysql -u root -p < database/crear_base_datos.sql
mysql -u root -p icpna_reservas < database/schema.sql
mysql -u root -p icpna_reservas < database/datos_iniciales.sql
```

### Actualización desde la versión V4

Si ya cuenta con la base de datos de la versión anterior, no necesita eliminarla. Ejecute:

```bash
mysql -u root -p icpna_reservas < database/migracion_v4_a_v5_login.sql
mysql -u root -p icpna_reservas < database/datos_iniciales.sql
```

La migración agrega la columna de contraseña, asigna una clave BCrypt inicial y conserva las
reservas, horarios y demás información existente.

Si su contraseña no es `root`, actualice `DB_PASSWORD` o
`src/main/resources/application.properties`.

## Usuarios de prueba

La contraseña inicial de todas las cuentas es: `Icpna2026*`

| Usuario | Perfil | Uso sugerido |
| --- | --- | --- |
| `admin.reservas` | Administrador | Usuarios, indicadores y reportes |
| `coord.lima` | Coordinador | Horarios y asesores de Lima |
| `coord.sanmiguel` | Coordinador | Horarios de San Miguel |
| `counter.centro` | Personal administrativo | Registro de asistencia |
| `counter.miraflores` | Personal administrativo | Registro de asistencia |
| `valeria.mendoza` | Estudiante | Reserva confirmada de Speaking |
| `diego.ramos` | Estudiante | Reservas de Writing y asistencia histórica |
| `camila.torres` | Estudiante | Reserva confirmada en San Miguel |
| `jose.quintana` | Estudiante | Reserva cancelada y reserva del día |
| `luciana.paredes` | Estudiante | Asistencia histórica confirmada |

## Ejecución sin Docker

Requisitos: JDK 17, Maven 3.9 y MySQL 8 o superior.

```bash
mvn spring-boot:run
```

Luego abra `http://localhost:8080`.

| Módulo | Dirección |
| --- | --- |
| Inicio | `http://localhost:8080/` |
| Inicio de sesión | `http://localhost:8080/login` |
| Mis reservas (estudiante) | `http://localhost:8080/estudiantes/mi-panel` |
| Gestión de estudiantes (administrador) | `http://localhost:8080/estudiantes` |
| Horarios y asesores | `http://localhost:8080/coordinacion` |
| Asistencias | `http://localhost:8080/asistencias` |
| Usuarios y reportes | `http://localhost:8080/administracion` |

La correspondencia detallada con el documento se encuentra en
`docs/CASOS_DE_USO.md`.
