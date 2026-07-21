# Correspondencia con los casos de uso del documento

| Caso de uso | Implementación |
| --- | --- |
| CU-01 Registrarse | Formulario de estudiantes y creación vinculada de `Usuario` y `Estudiante` |
| CU-02 Iniciar sesión | Validación contra MySQL, contraseña BCrypt, sesión y redirección por rol |
| CU-03 Consultar horarios | Filtros por fecha, sede, tipo y modalidad, con cupos y asesor |
| CU-04 Reservar asesoría | Validación de vigencia, cupos y superposición antes de confirmar |
| CU-05 Cancelar reserva | Validación del plazo configurable y liberación del cupo |
| Requerimiento RF-08 Reprogramar | Cambio a un horario disponible, control de cruces y traslado de cupo |
| CU-06 Gestionar horarios | Crear, editar, cancelar y eliminar cuando no existen reservas asociadas |
| CU-07 Gestionar asesores | Crear, editar, asignar a horarios, desactivar y eliminar cuando corresponde |
| CU-08 Registrar asistencia | Asistencia, tardanza o inasistencia sobre una reserva confirmada |
| CU-09 Generar reportes | Exportación CSV de uso, demanda y asistencia, con historial de generación |
| CU-10 Gestionar usuarios | Registrar, cambiar rol/estado, desactivar y eliminar sin perder trazabilidad |
| CU-11 Generar asesoría | Publicación de una asesoría con asesor, fecha, horas, modalidad y cupos |

## Reglas funcionales aplicadas

- Un horario finaliza después de su hora de inicio.
- Un asesor no puede tener horarios superpuestos.
- Una reserva requiere un horario futuro y con cupos.
- Un estudiante no puede mantener reservas confirmadas que se superpongan.
- La reserva reduce el cupo disponible; la cancelación lo libera.
- Una reserva cancelada no impide que el estudiante vuelva a reservar ese horario.
- La cancelación se bloquea al vencer el plazo configurado.
- La asistencia solo se crea inicialmente para una reserva confirmada.
- Los registros con actividad histórica se desactivan en lugar de eliminarse.
- Cada operación relevante devuelve una confirmación o advertencia visible.
- Las páginas internas requieren sesión y el rol correspondiente.
- Un estudiante solo puede consultar y modificar sus propias reservas.
- Las cuentas inactivas o bloqueadas no pueden iniciar sesión.
