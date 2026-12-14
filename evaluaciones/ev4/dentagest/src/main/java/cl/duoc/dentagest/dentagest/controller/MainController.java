package cl.duoc.dentagest.dentagest.controller;

import cl.duoc.dentagest.dentagest.exception.PersistenciaException;
import cl.duoc.dentagest.dentagest.model.Tratamiento;
import cl.duoc.dentagest.dentagest.repository.PacienteRepository;
import cl.duoc.dentagest.dentagest.repository.TratamientoRepository;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.stage.Modality;
import javafx.stage.Stage;

import java.io.IOException;
import java.text.NumberFormat;
import java.time.LocalDate;
import java.util.Locale;
import java.util.Optional;

public class MainController {

    @FXML private Label lblTotalTratamientos;
    @FXML private Label lblTotalFacturado;
    @FXML private TextField txtDescuento;
    @FXML private Label lblTotalConDescuento;

    @FXML private TextField txtBuscar;
    @FXML private ComboBox<String> cmbFiltroTipo;
    @FXML private ComboBox<String> cmbFiltroEstado;
    @FXML private Button btnEditar;
    @FXML private Button btnEliminar;

    @FXML private TableView<Tratamiento> tablaTratamientos;
    @FXML private TableColumn<Tratamiento, String> colCodigo;
    @FXML private TableColumn<Tratamiento, String> colTipo;
    @FXML private TableColumn<Tratamiento, String> colPaciente;
    @FXML private TableColumn<Tratamiento, String> colRut;
    @FXML private TableColumn<Tratamiento, String> colPieza;
    @FXML private TableColumn<Tratamiento, String> colDetalle;
    @FXML private TableColumn<Tratamiento, LocalDate> colFecha;
    @FXML private TableColumn<Tratamiento, String> colEstado;
    @FXML private TableColumn<Tratamiento, String> colCostoFinal;

    private TratamientoRepository tratamientoRepository;
    private PacienteRepository pacienteRepository;

    private final ObservableList<Tratamiento> listaTratamientos = FXCollections.observableArrayList();
    private FilteredList<Tratamiento> listaFiltrada;
    private final NumberFormat formatoMoneda = NumberFormat.getCurrencyInstance(Locale.of("es", "CL"));

    @FXML
    public void initialize() {
        configurarColumnas();

        cmbFiltroTipo.setItems(FXCollections.observableArrayList("TODOS LOS TIPOS", "LIMPIEZA", "ORTODONCIA"));
        cmbFiltroTipo.setValue("TODOS LOS TIPOS");

        cmbFiltroEstado.setItems(FXCollections.observableArrayList("TODOS LOS ESTADOS", "PENDIENTE", "EN_CURSO", "REALIZADO"));
        cmbFiltroEstado.setValue("TODOS LOS ESTADOS");

        listaFiltrada = new FilteredList<>(listaTratamientos, t -> true);
        tablaTratamientos.setItems(listaFiltrada);

        txtBuscar.textProperty().addListener((obs, ant, nue) -> aplicarFiltros());
        cmbFiltroTipo.valueProperty().addListener((obs, ant, nue) -> aplicarFiltros());
        cmbFiltroEstado.valueProperty().addListener((obs, ant, nue) -> aplicarFiltros());
        txtDescuento.textProperty().addListener((obs, ant, nue) -> actualizarKpis());

        tablaTratamientos.getSelectionModel().selectedItemProperty().addListener((obs, ant, sel) -> {
            boolean haySeleccion = sel != null;
            btnEditar.setDisable(!haySeleccion);
            btnEliminar.setDisable(!haySeleccion);
            actualizarKpis();
        });
    }

    private void configurarColumnas() {
        colCodigo.setCellValueFactory(new PropertyValueFactory<>("codigo"));
        colTipo.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().getTipoTratamiento()));
        colRut.setCellValueFactory(cell -> {
            if (cell.getValue().getPaciente() == null) return new SimpleStringProperty("-");
            return new SimpleStringProperty(cell.getValue().getPaciente().getRut());
        });
        colPaciente.setCellValueFactory(cell -> {
            if (cell.getValue().getPaciente() == null) return new SimpleStringProperty("Sin paciente");
            return new SimpleStringProperty(cell.getValue().getPaciente().getNombreCompleto());
        });
        colPieza.setCellValueFactory(cell -> {
            int pieza = cell.getValue().getPiezaDental();
            return new SimpleStringProperty(pieza == 0 ? "Boca completa" : String.valueOf(pieza));
        });
        colDetalle.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().getDetalleEspecifico()));
        colFecha.setCellValueFactory(new PropertyValueFactory<>("fechaRealizacion"));
        colEstado.setCellValueFactory(new PropertyValueFactory<>("estado"));
        colCostoFinal.setCellValueFactory(cell ->
                new SimpleStringProperty(formatoMoneda.format(cell.getValue().calcularCostoFinal()))
        );
    }

    public void setRepositorios(TratamientoRepository tratamientoRepo, PacienteRepository pacienteRepo) {
        this.tratamientoRepository = tratamientoRepo;
        this.pacienteRepository = pacienteRepo;
        cargarDatos();
    }

    private void cargarDatos() {
        if (tratamientoRepository == null) return;
        try {
            listaTratamientos.setAll(tratamientoRepository.obtenerTodos());
            actualizarKpis();
        } catch (PersistenciaException e) {
            mostrarAlerta(Alert.AlertType.ERROR, "Error de Conexión", e.getMessage());
        }
    }

    private void aplicarFiltros() {
        String texto = txtBuscar.getText() == null ? "" : txtBuscar.getText().trim().toLowerCase();
        String tipo = cmbFiltroTipo.getValue();
        String estado = cmbFiltroEstado.getValue();

        listaFiltrada.setPredicate(t -> {
            boolean coincideTexto = texto.isEmpty()
                    || t.getCodigo().toLowerCase().contains(texto)
                    || (t.getPaciente() != null && (
                    t.getPaciente().getRut().toLowerCase().contains(texto)
                            || t.getPaciente().getNombreCompleto().toLowerCase().contains(texto)
            ));

            boolean coincideTipo = "TODOS LOS TIPOS".equals(tipo) || tipo == null
                    || t.getTipoTratamiento().equalsIgnoreCase(tipo);

            boolean coincideEstado = "TODOS LOS ESTADOS".equals(estado) || estado == null
                    || t.getEstado().equalsIgnoreCase(estado);

            return coincideTexto && coincideTipo && coincideEstado;
        });
    }

    private void actualizarKpis() {
        lblTotalTratamientos.setText(String.valueOf(listaTratamientos.size()));

        double totalFacturado = tratamientoRepository != null
                ? tratamientoRepository.calcularTotalFacturado()
                : listaTratamientos.stream().mapToDouble(Tratamiento::calcularCostoFinal).sum();

        lblTotalFacturado.setText(formatoMoneda.format(totalFacturado));

        double porcentajeDescuento = 0;
        try {
            if (txtDescuento.getText() != null && !txtDescuento.getText().isBlank()) {
                porcentajeDescuento = Double.parseDouble(txtDescuento.getText().trim());
            }
        } catch (NumberFormatException ignored) {
        }

        final double desc = porcentajeDescuento;
        Tratamiento seleccionado = tablaTratamientos.getSelectionModel().getSelectedItem();
        double totalConDescuento = (seleccionado != null)
                ? seleccionado.calcularCostoFinal(desc)
                : listaTratamientos.stream().mapToDouble(t -> t.calcularCostoFinal(desc)).sum();

        lblTotalConDescuento.setText(formatoMoneda.format(totalConDescuento));
    }

    @FXML
    private void handleNuevoTratamiento() {
        abrirModalTratamiento(null);
    }

    @FXML
    private void handleEditarTratamiento() {
        Tratamiento seleccionado = tablaTratamientos.getSelectionModel().getSelectedItem();
        if (seleccionado != null) {
            abrirModalTratamiento(seleccionado);
        }
    }

    private void abrirModalTratamiento(Tratamiento tratamientoEditar) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/cl/duoc/dentagest/dentagest/tratamiento-modal.fxml"));
            Scene scene = new Scene(loader.load());

            TratamientoModalController controller = loader.getController();
            controller.setRepositorios(tratamientoRepository, pacienteRepository);
            if (tratamientoEditar != null) {
                controller.setTratamientoEditar(tratamientoEditar);
            }

            Stage stage = new Stage();
            stage.setTitle(tratamientoEditar == null ? "Nuevo Tratamiento" : "Editar Tratamiento");
            stage.initModality(Modality.APPLICATION_MODAL);
            stage.setScene(scene);
            stage.setResizable(false);
            stage.showAndWait();

            if (controller.isGuardadoExitoso()) {
                cargarDatos();
            }
        } catch (IOException e) {
            mostrarAlerta(Alert.AlertType.ERROR, "Error de Interfaz", "No se pudo abrir el formulario: " + e.getMessage());
        }
    }

    @FXML
    private void handleEliminarTratamiento() {
        Tratamiento seleccionado = tablaTratamientos.getSelectionModel().getSelectedItem();
        if (seleccionado == null) return;

        Alert confirmacion = new Alert(Alert.AlertType.CONFIRMATION);
        confirmacion.setTitle("Confirmar Eliminación");
        confirmacion.setHeaderText("¿Eliminar tratamiento " + seleccionado.getCodigo() + "?");
        confirmacion.setContentText("Esta acción eliminará el registro de la base de datos de forma permanente.");

        Optional<ButtonType> resultado = confirmacion.showAndWait();
        if (resultado.isPresent() && resultado.get() == ButtonType.OK) {
            try {
                if (tratamientoRepository.eliminar(seleccionado.getIdTratamiento())) {
                    mostrarAlerta(Alert.AlertType.INFORMATION, "Eliminado", "Tratamiento eliminado correctamente.");
                    cargarDatos();
                }
            } catch (PersistenciaException e) {
                mostrarAlerta(Alert.AlertType.ERROR, "Error al Eliminar", e.getMessage());
            }
        }
    }

    @FXML
    private void handleAbrirPacientes() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/cl/duoc/dentagest/dentagest/paciente-modal.fxml"));
            Scene scene = new Scene(loader.load());

            PacienteModalController controller = loader.getController();
            controller.setPacienteRepository(pacienteRepository);

            Stage stage = new Stage();
            stage.setTitle("Gestión de Pacientes");
            stage.initModality(Modality.APPLICATION_MODAL);
            stage.setScene(scene);
            stage.showAndWait();

            cargarDatos();
        } catch (IOException e) {
            mostrarAlerta(Alert.AlertType.ERROR, "Error de Interfaz", "No se pudo abrir la gestión de pacientes: " + e.getMessage());
        }
    }

    @FXML
    private void handleLimpiarFiltros() {
        txtBuscar.clear();
        cmbFiltroTipo.setValue("TODOS LOS TIPOS");
        cmbFiltroEstado.setValue("TODOS LOS ESTADOS");
        tablaTratamientos.getSelectionModel().clearSelection();
    }

    private void mostrarAlerta(Alert.AlertType tipo, String titulo, String mensaje) {
        Alert alert = new Alert(tipo);
        alert.setTitle(titulo);
        alert.setHeaderText(null);
        alert.setContentText(mensaje);
        alert.showAndWait();
    }
}