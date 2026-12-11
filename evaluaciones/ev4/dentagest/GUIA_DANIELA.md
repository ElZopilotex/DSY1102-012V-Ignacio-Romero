# Asignación de Módulos — Daniela

Hola Dani, ya dejé lista la estructura del proyecto, las excepciones personalizadas (`DatoInvalidoException`, `PersistenciaException`), la interfaz `Facturable`, `Paciente`, `Tratamiento` y `Limpieza`.

Para avanzar en paralelo sin pisar archivos, tu bloque consiste en implementar estas **3 clases nuevas** (sin modificar las ya existentes):

---

## 1. `model/Ortodoncia.java`
Subclase concreta que hereda de `Tratamiento`:
- **Atributo privado:** `private int duracionMeses;`
- **Constructores:** vacío y completo (invocando `super(...)`).
- **Getters y Setters:** `getDuracionMeses()` y `setDuracionMeses(int duracionMeses)`.
- **Métodos sobrescritos (`@Override`):**
  - `calcularCostoFinal()`: si `duracionMeses > 12`, retorna `getCostoBase() + (duracionMeses - 12) * 5000`; de lo contrario retorna `getCostoBase()`.
  - `getTipoTratamiento()`: retorna `"ORTODONCIA"`.
  - `getDetalleEspecifico()`: retorna `"Duración: " + duracionMeses + " meses"`.

---

## 2. `util/Validador.java`
Clase utilitaria con métodos `public static` que lancen `DatoInvalidoException` cuando no se cumpla la regla:
- `validarTextoObligatorio(String valor, String nombreCampo)`: verifica que no sea `null` ni vacío (`trim().isEmpty()`).
- `validarRut(String rut)`: verifica formato válido (`12345678-9` o con puntos) y cálculo correcto del dígito verificador (Módulo 11).
- `validarCodigoTratamiento(String codigo)`: verifica que cumpla el patrón `TRTO-XXXX` (4 dígitos numéricos).
- `validarPiezaDental(int pieza)`: verifica que esté en el rango clínico `11` a `48`.
- `validarCostoBase(double costo)`: verifica que sea estrictamente mayor a `0`.
- `validarDuracionMeses(int meses)`: verifica que sea mayor a `0`.

---

## 3. `dao/PacienteDAO.java`
Clase de acceso a datos para la tabla `paciente` usando `ConexionBD.getConnection()`, `PreparedStatement` y lanzando `PersistenciaException` ante errores `SQLException`:
- `void insertar(Paciente paciente) throws PersistenciaException`: inserta `rut`, `nombre_completo`, `telefono`, `correo` y recupera el `id_paciente` generado (`Statement.RETURN_GENERATED_KEYS`).
- `List<Paciente> listarTodos() throws PersistenciaException`: retorna todos los pacientes ordenados por `nombre_completo`.
- `Paciente buscarPorRut(String rut) throws PersistenciaException`: busca un paciente por su RUT (retorna `null` si no existe).
- `void actualizar(Paciente paciente) throws PersistenciaException`: actualiza `nombre_completo`, `telefono` y `correo` según `id_paciente`.

**Notas:**
1. Si necesitas probar `PacienteDAO` antes de que suba `ConexionBD.java`, puedes dejarla referenciada como `ConexionBD.getConnection()` dentro de `cl.duoc.dentagest.dentagest.util` o crear primero `Ortodoncia` y `Validador`.
2. Avísame cuando esté listo para ver la rama y unirla al `main`.
3. Recuerda que la rúbrica exige mínimo 10 commits, así que cada vez que crees una clase trata de haz un commit.