# Arquitectura MVC corregida

## Flujo implementado

```mermaid
flowchart LR
    N[Navegador] -->|Credenciales o solicitud| S[Control de acceso]
    S -->|Solicitud autorizada| C[Controller]
    C -->|Métodos JPA| R[Repository]
    R -->|SQL| P[(MySQL)]
    P -->|Entidades| R
    R -->|Model| C
    C -->|Atributos| V[Vista Thymeleaf]
    V -->|HTML| N
```

## Modelo

El paquete `model` contiene únicamente:

- `Usuario`
- `Estudiante`
- `AsesorAcademico`
- `Horario`
- `Reserva`
- `Asistencia`
- `Reporte`
- Enumeraciones de estado, rol, modalidad y tipo.

No contiene repositorios, formularios, servicios, DTO ni seguridad.

## Controladores HTTP

| Controlador | Solicitudes gestionadas |
| --- | --- |
| `HomeController` | Landing e indicadores generales |
| `AccesoController` | Login, página de acceso restringido y redirección según rol |
| `EstudianteController` | Listar/registrar estudiantes, consultar horarios, reservar, cancelar y reprogramar |
| `CoordinadorController` | Crear, listar, editar, cancelar y eliminar horarios; gestionar asesores |
| `AsistenciaController` | Consultar reservas y registrar asistencia |
| `AdministradorController` | Gestionar usuarios y exportar reportes CSV de uso, demanda y asistencia |

Todos utilizan `@Controller`, `@GetMapping`, `@PostMapping`, `@RequestParam` o
`@PathVariable` para gestionar solicitudes HTTP.

## Acceso a datos

Las interfaces de `repository` son el mecanismo mínimo para acceder a MySQL. No contienen
datos y no reemplazan al modelo: traducen las operaciones de persistencia de las entidades.

Ejemplos:

- `EstudianteRepository.findAllByOrderByApellidosAscNombresAsc()`
- `HorarioRepository.findByFechaGreaterThanEqualOrderByFechaAscHoraInicioAsc()`
- `ReservaRepository.contarConflictos()`
- `AsistenciaRepository.findByReservaIdReserva()`

## Configuración

La conexión está declarada explícitamente en:

```text
src/main/resources/application.properties
```

Contiene URL, usuario, contraseña, driver MySQL, dialecto, estrategia DDL y visualización SQL.

`SecurityConfig` concentra las reglas transversales necesarias para el login:

- Landing, login y recursos CSS/JS públicos.
- Administración exclusiva del rol administrador.
- Horarios y asesores para coordinación y administración.
- Asistencias para personal administrativo y administración.
- Reservas para estudiantes y administración.
- Contraseñas BCrypt y cierre de sesión por POST con protección CSRF.

La autenticación no reemplaza la arquitectura MVC: filtra la solicitud antes de que llegue al
controlador. Las entidades continúan en `model`, las solicitudes HTTP en `controller` y las
vistas en `templates`.
