# Sistema de Reservación de Laboratorios – UNAPEC

## Estructura del Proyecto

```
SistemaReservasUnapec/
├── src/
│   ├── model/
│   │   └── Reservacion.java          ← Modelo completo con getters/setters
│   ├── repository/
│   │   ├── Conexion.java             ← Configuración de la BD
│   │   ├── ReservacionRepository.java ← Lógica de reservas (transaccional)
│   │   ├── AulaRepository.java       ← CRUD de aulas
│   │   ├── UsuarioRepository.java    ← CRUD de usuarios
│   │   └── EmpleadoRepository.java   ← CRUD de empleados
│   └── view/
│       └── MainView.java             ← Interfaz principal (todas las pestañas)
├── lib/
│   └── mysql-connector-j-9.5.0.jar
└── script_unapec.sql                 ← Base de datos completa con datos de ejemplo
```

## Pasos para ejecutar

### 1. Crear la base de datos
```sql
-- En MySQL Workbench o la terminal:
source ruta/al/script_unapec.sql;
```

### 2. Configurar la conexión
Edita `src/repository/Conexion.java` si tus datos de MySQL son distintos:
```java
private static final String URL      = "jdbc:mysql://localhost:3306/reservas_unapec...";
private static final String USUARIO  = "root";
private static final String PASSWORD = "";  // ← pon tu contraseña aquí
```

### 3. Compilar
```bash
javac -cp lib/mysql-connector-j-9.5.0.jar -d out src/model/*.java src/repository/*.java src/view/*.java
```

### 4. Ejecutar
```bash
java -cp out:lib/mysql-connector-j-9.5.0.jar view.MainView
# En Windows usa ; en lugar de :
java -cp "out;lib/mysql-connector-j-9.5.0.jar" view.MainView
```

## Mejoras implementadas

| # | Problema original | Solución |
|---|---|---|
| 1 | `Reservacion.java` sin getters/setters | Modelo completo con constructor, getters, setters y toString |
| 2 | `VentanaReserva.java` duplicada y sin validaciones | Eliminada; toda la lógica centralizada en `MainView` |
| 3 | IDs ingresados a mano | Reemplazados por **ComboBoxes** que cargan datos reales de la BD |
| 4 | Race condition en cupos | Transacción con `FOR UPDATE` — valida, inserta y actualiza en una sola transacción |
| 5 | Múltiples conexiones por operación | Una sola conexión por transacción |
| 6 | Sin FKs en `Reservaciones` | Esquema SQL con `FOREIGN KEY` en todas las relaciones |
| 7 | Pestañas "Gestión de Aulas/Usuarios" vacías | **Completamente implementadas** con CRUD |
| 8 | Solo se podía reservar para hoy | **Selector de fecha** con `JSpinner` (mínimo: hoy) |
| 9 | Sin cancelación de reservas | Botón "Cancelar Reserva" que libera el cupo automáticamente |
| 10 | Sin exportación de datos | **Exportar a CSV** desde la pestaña de Reportes |
