package cl.duoc.viviendas.controller;

import cl.duoc.viviendas.dao.ViviendaBDDAO;
import cl.duoc.viviendas.dao.ViviendaDAO;
import cl.duoc.viviendas.dao.PersistenciaException;
import cl.duoc.viviendas.model.Casa;
import cl.duoc.viviendas.model.Departamento;
import cl.duoc.viviendas.model.Vivienda;
import javafx.beans.property.SimpleDoubleProperty;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;

import java.text.NumberFormat;
import java.util.Locale;

/**
 * Controlador de la ventana principal de la aplicación.
 * <p>
 * Gestiona el formulario, la tabla y el área de mensajes. Para leer y guardar
 * la información trabaja únicamente con la interfaz {@link ViviendaDAO}; no
 * conoce el mecanismo de almacenamiento que hay detrás.
 */
public class MainController {

    private static final String TIPO_DEPARTAMENTO = "Departamento";
    private static final String TIPO_CASA = "Casa";
    private static final String TEXTO_REGISTRAR = "Registrar";
    private static final String TEXTO_GUARDAR = "Guardar cambios";

    // --- Formulario ---
    @FXML private ComboBox<String> cmbTipo;
    @FXML private TextField txtCodigo;
    @FXML private TextField txtSuperficie;
    @FXML private TextField txtHabitaciones;
    @FXML private TextField txtPiso;
    @FXML private CheckBox chkGastoComunAlDia;
    @FXML private CheckBox chkEstacionamientoAsignado;
    @FXML private CheckBox chkTienePatio;
    @FXML private Button btnRegistrar;
    @FXML private Button btnCancelar;

    // --- Tabla ---
    @FXML private TableView<Vivienda> tablaViviendas;
    @FXML private TableColumn<Vivienda, Number> colId;
    @FXML private TableColumn<Vivienda, String> colTipo;
    @FXML private TableColumn<Vivienda, String> colCodigo;
    @FXML private TableColumn<Vivienda, Number> colSuperficie;
    @FXML private TableColumn<Vivienda, Number> colHabitaciones;
    @FXML private TableColumn<Vivienda, Number> colCosto;

    // --- Área de mensajes ---
    @FXML private Label lblMensaje;

    /** Viviendas que muestra la tabla. */
    private final ObservableList<Vivienda> viviendas = FXCollections.observableArrayList();

    /** Implementación de almacenamiento que utiliza la aplicación. */
    private final ViviendaDAO dao = new ViviendaBDDAO();

    /** Vivienda que se está editando; null cuando el formulario está en modo registro. */
    private Vivienda viviendaEnEdicion;

    @FXML
    private void initialize() {
        cmbTipo.setItems(FXCollections.observableArrayList(TIPO_DEPARTAMENTO, TIPO_CASA));
        cmbTipo.valueProperty().addListener((obs, anterior, actual) -> actualizarCamposPorTipo());

        configurarTabla();
        actualizarCamposPorTipo();
        btnCancelar.setDisable(true);

        cargarViviendas();
    }

    private void configurarTabla() {
        colId.setCellValueFactory(d -> new SimpleIntegerProperty(d.getValue().getId()));
        colTipo.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getTipo()));
        colCodigo.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getCodigo()));
        colSuperficie.setCellValueFactory(d -> new SimpleDoubleProperty(d.getValue().getSuperficie()));
        colHabitaciones.setCellValueFactory(d -> new SimpleIntegerProperty(d.getValue().getHabitaciones()));
        colCosto.setCellValueFactory(d -> new SimpleDoubleProperty(d.getValue().calcularCostoArriendo()));

        NumberFormat formatoPesos = NumberFormat.getIntegerInstance(Locale.forLanguageTag("es-CL"));
        colCosto.setCellFactory(columna -> new TableCell<>() {
            @Override
            protected void updateItem(Number valor, boolean vacia) {
                super.updateItem(valor, vacia);
                setText(vacia || valor == null ? null : "$" + formatoPesos.format(valor.doubleValue()));
            }
        });

        tablaViviendas.setItems(viviendas);
    }

    // ----------------------------------------------------------------------
    // Acciones de los botones
    // ----------------------------------------------------------------------

    /** Registra una vivienda nueva o guarda los cambios de la vivienda en edición. */
    @FXML
    private void onRegistrar() {
        Vivienda vivienda;
        try {
            vivienda = crearViviendaDesdeFormulario();
        } catch (IllegalArgumentException e) {
            mostrarMensaje(e.getMessage());
            return;
        }

        try {
            if (viviendaEnEdicion == null) {
                dao.insertar(vivienda);
                mostrarMensaje(vivienda.getCodigo() + " (" + vivienda.getTipo() + ") registrada correctamente.");
            } else {
                vivienda.setId(viviendaEnEdicion.getId());
                dao.actualizar(vivienda);
                mostrarMensaje(vivienda.getCodigo() + " (" + vivienda.getTipo() + ") actualizada correctamente.");
            }
        } catch (PersistenciaException e) {
            mostrarMensaje("Error al guardar la información: " + e.getMessage());
            return;
        }

        recargarTabla();
        limpiarFormulario();
    }

    /** Carga en el formulario la vivienda seleccionada para modificar sus datos. */
    @FXML
    private void onEditar() {
        Vivienda seleccionada = tablaViviendas.getSelectionModel().getSelectedItem();
        if (seleccionada == null) {
            mostrarMensaje("Debe seleccionar una vivienda de la tabla para editarla.");
            return;
        }

        viviendaEnEdicion = seleccionada;
        cmbTipo.setValue(seleccionada.getTipo());
        cmbTipo.setDisable(true);
        txtCodigo.setText(seleccionada.getCodigo());
        txtSuperficie.setText(String.valueOf(seleccionada.getSuperficie()));
        txtHabitaciones.setText(String.valueOf(seleccionada.getHabitaciones()));
        if (seleccionada instanceof Departamento departamento) {
            txtPiso.setText(String.valueOf(departamento.getPiso()));
            chkGastoComunAlDia.setSelected(departamento.isGastoComunAlDia());
            chkEstacionamientoAsignado.setSelected(departamento.tieneEstacionamientoAsignado());
        } else if (seleccionada instanceof Casa casa) {
            chkTienePatio.setSelected(casa.isTienePatio());
        }

        btnRegistrar.setText(TEXTO_GUARDAR);
        btnCancelar.setDisable(false);
        mostrarMensaje("Editando " + seleccionada.getCodigo() + " (" + seleccionada.getTipo()
                + "). Modifica los datos y presiona " + TEXTO_GUARDAR + ".");
    }

    /** Descarta la edición en curso y vuelve el formulario al modo registro. */
    @FXML
    private void onCancelar() {
        limpiarFormulario();
        mostrarMensaje("Edición cancelada.");
    }

    /** Elimina la vivienda seleccionada en la tabla. */
    @FXML
    private void onEliminar() {
        Vivienda seleccionada = tablaViviendas.getSelectionModel().getSelectedItem();
        if (seleccionada == null) {
            mostrarMensaje("Debe seleccionar una vivienda de la tabla para eliminarla.");
            return;
        }

        try {
            dao.eliminar(seleccionada.getId());
        } catch (PersistenciaException e) {
            mostrarMensaje("Error al eliminar la información: " + e.getMessage());
            return;
        }

        if (seleccionada == viviendaEnEdicion) {
            limpiarFormulario();
        }
        recargarTabla();
        mostrarMensaje(seleccionada.getCodigo() + " (" + seleccionada.getTipo() + ") eliminada.");
    }

    // ----------------------------------------------------------------------
    // Carga de datos
    // ----------------------------------------------------------------------

    /** Carga la información almacenada al iniciar la aplicación. */
    private void cargarViviendas() {
        if (recargarTabla()) {
            mostrarMensaje(viviendas.isEmpty()
                    ? "No hay viviendas registradas."
                    : viviendas.size() + " vivienda(s) cargada(s).");
        }
    }

    /**
     * Vuelve a leer la información almacenada y la muestra en la tabla.
     *
     * @return true si la lectura fue exitosa
     */
    private boolean recargarTabla() {
        try {
            viviendas.setAll(dao.obtenerTodos());
            return true;
        } catch (PersistenciaException e) {
            viviendas.clear();
            mostrarMensaje("Error al leer la información: " + e.getMessage());
            return false;
        }
    }

    // ----------------------------------------------------------------------
    // Formulario
    // ----------------------------------------------------------------------

    /**
     * Valida los datos del formulario y construye la vivienda correspondiente.
     *
     * @throws IllegalArgumentException si algún dato no es válido
     */
    private Vivienda crearViviendaDesdeFormulario() {
        String tipo = cmbTipo.getValue();
        if (tipo == null) {
            throw new IllegalArgumentException("Tipo: debe seleccionar Departamento o Casa.");
        }
        if (txtCodigo.getText().trim().isEmpty()) {
            throw new IllegalArgumentException("Código de propiedad: no puede estar vacío ni contener solo espacios.");
        }
        String codigo = txtCodigo.getText().trim();
        double superficie = leerSuperficie();
        int habitaciones = leerHabitaciones();

        if (TIPO_DEPARTAMENTO.equals(tipo)) {
            int piso = leerPiso();
            Departamento departamento = new Departamento(codigo, superficie, habitaciones, piso, chkGastoComunAlDia.isSelected());
            if (chkEstacionamientoAsignado.isSelected()) {
                departamento.asignarEstacionamiento();
            }
            return departamento;
        }
        return new Casa(codigo, superficie, habitaciones, chkTienePatio.isSelected());
    }

    private double leerSuperficie() {
        double superficie;
        try {
            superficie = Double.parseDouble(txtSuperficie.getText().trim().replace(',', '.'));
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Superficie: debe ser un número entre 20 y 500.");
        }
        if (superficie < 20 || superficie > 500) {
            throw new IllegalArgumentException("Superficie: debe ser un número entre 20 y 500.");
        }
        return superficie;
    }

    private int leerHabitaciones() {
        int habitaciones;
        try {
            habitaciones = Integer.parseInt(txtHabitaciones.getText().trim());
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Habitaciones: debe ser un número entero mayor que cero.");
        }
        if (habitaciones <= 0) {
            throw new IllegalArgumentException("Habitaciones: debe ser un número entero mayor que cero.");
        }
        return habitaciones;
    }

    private int leerPiso() {
        int piso;
        try {
            piso = Integer.parseInt(txtPiso.getText().trim());
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Piso: debe ser un número entero mayor que cero.");
        }
        if (piso <= 0) {
            throw new IllegalArgumentException("Piso: debe ser un número entero mayor que cero.");
        }
        return piso;
    }

    /** Habilita solo los campos propios del tipo seleccionado. */
    private void actualizarCamposPorTipo() {
        boolean esDepartamento = TIPO_DEPARTAMENTO.equals(cmbTipo.getValue());
        boolean esCasa = TIPO_CASA.equals(cmbTipo.getValue());
        txtPiso.setDisable(!esDepartamento);
        chkGastoComunAlDia.setDisable(!esDepartamento);
        chkEstacionamientoAsignado.setDisable(!esDepartamento);
        chkTienePatio.setDisable(!esCasa);
    }

    /** Deja el formulario vacío y en modo registro. */
    private void limpiarFormulario() {
        viviendaEnEdicion = null;
        cmbTipo.setDisable(false);
        cmbTipo.setValue(null);
        txtCodigo.clear();
        txtSuperficie.clear();
        txtHabitaciones.clear();
        txtPiso.clear();
        chkGastoComunAlDia.setSelected(false);
        chkEstacionamientoAsignado.setSelected(false);
        chkTienePatio.setSelected(false);
        btnRegistrar.setText(TEXTO_REGISTRAR);
        btnCancelar.setDisable(true);
        tablaViviendas.getSelectionModel().clearSelection();
    }

    private void mostrarMensaje(String mensaje) {
        lblMensaje.setText(mensaje);
    }
}
