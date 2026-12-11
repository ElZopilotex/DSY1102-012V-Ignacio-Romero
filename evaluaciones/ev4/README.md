# Evaluación N°4 — DentaGest (DSY1102)

Sistema de gestión de pacientes y tratamientos odontológicos desarrollado en **Java 21 + JavaFX 21 + Maven** con persistencia relacional en **MySQL / MariaDB** (3FN) mediante JDBC puro.

## Integrantes
- **Ignacio Romero** (`@ElZopilotex`) — Arquitectura base, JDBC/DAOs, Modelo de Tratamientos, Controladores y Vistas JavaFX.
- **[Nombre de tu compañera]** (`@[usuario-github]`) — Excepciones personalizadas, Entidad `Paciente` y apoyo en datos/estilos.
- **Docente:** **Carlos F. Martínez Sánchez**

---

## 1. Arquitectura y Estructura del Proyecto (`dentagest/`)
- **Paquete base:** `cl.duoc.dentagest.dentagest`
- **Capas:**
  - `model`: `Paciente`, clase abstracta `Tratamiento`, subclases `Limpieza` y `Ortodoncia`, interfaz `Facturable`.
  - `dao`: Acceso a datos con `PreparedStatement` y transacciones (`PacienteDAO`, `TratamientoDAO`).
  - `exception`: Excepciones personalizadas de negocio (`DatoInvalidoException`, `PersistenciaException`).
  - `util`: Conexión JDBC (`ConexionBD`) y validaciones (`Validador`).
  - `controller`: Controladores JavaFX conectados a las vistas `.fxml`.
- **Base de Datos (`dentagest_db`):** Script SQL en `dentagest/database/dentagest_db.sql` con tablas `paciente` y `tratamiento` (`1:N`, `ON UPDATE CASCADE`, `ON DELETE RESTRICT`).

## 2. Reglas de Negocio y Validaciones
- **RUT:** Formato válido con dígito verificador y único por paciente.
- **Código de Tratamiento:** Formato `TRTO-XXXX`, único y obligatorio.
- **Pieza Dental:** Entero válido en rango clínico (`11` a `48`).
- **Costo Base:** Numérico estrictamente mayor a `0`.
- **Polimorfismo (`Facturable`):**
  - *Limpieza:* Suma recargo fijo de `$15.000` si incluye fluoración.
  - *Ortodoncia:* Aplica recargo por plan extendido cuando la duración supera los `12` meses.

## 3. Flujo de Trabajo Git
- **`main`:** Rama estable con el sistema integrado y funcional.
- **`feature/...`:** Ramas aisladas para desarrollar módulos sin afectar `main` (ejemplo: `feature/modelo-paciente-excepciones`).
- **Convención de commits:** `feat(...)`, `fix(...)`, `chore(...)`, `docs(...)`.
