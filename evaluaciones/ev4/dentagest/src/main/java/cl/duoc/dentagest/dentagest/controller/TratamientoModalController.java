package cl.duoc.dentagest.dentagest.controller;

import cl.duoc.dentagest.dentagest.exception.DatoInvalidoException;
import cl.duoc.dentagest.dentagest.exception.PersistenciaException;
import cl.duoc.dentagest.dentagest.model.Limpieza;
import cl.duoc.dentagest.dentagest.model.Ortodoncia;
import cl.duoc.dentagest.dentagest.model.Paciente;
import cl.duoc.dentagest.dentagest.model.Tratamiento;
import cl.duoc.dentagest.dentagest.repository.PacienteRepository;
import cl.duoc.dentagest.dentagest.repository.TratamientoRepository;
import cl.duoc.dentagest.dentagest.util.Validador;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

import java.time.LocalDate;

public class TratamientoModalController {

    @FXML private Label lblTituloModal;
    @FXML private TextField txtCodigo;
    @FXML private ComboBox<String> cmbTipo;
    @FXML private ComboBox<Paciente> cmbPaciente;
    @FXML private TextField txtPieza;
    @FXML private TextField txtCostoBase;
    @FXML private DatePicker dpFecha;
    @FXML private ComboBox<String> cmbEstado;

    @FXML private VBox boxLimpieza;
    @FXML private CheckBox chkFluor;
    @FXML private VBox boxOrtodoncia;
    @FXML private TextField txtDuracionMeses;
    @FXML private Button btnGuardar;

    private TratamientoRepository tratamientoRepository;
    private PacienteRepository pacienteRepository;
    private Tratamiento tratamientoEditar;
    private boolean guardadoExitoso = false;

    @FXML
    public void initialize() {
        cmbTipo.setItems(FXCollections.observableArrayList("LIMPIEZA", "ORTODONCIA"));
        cmbTipo.setValue("LIMPIEZA");

        cmbEstado.setItems(FXCollections.observableArrayList("PENDIENTE", "EN_CURSO", "REALIZADO"));
        cmbEstado.setValue("PENDIENTE");

        dpFecha.setValue(LocalDate.now());

        txtPieza.setPromptText("0 = Boca completa (o N° pieza FDI, ej: 11)");
        txtPieza.setTooltip(new Tooltip("Ingrese 0 para limpieza o tratamiento de boca completa, o el número de pieza dental (11 a 85)."));

        configurarComboPacientes();

        cmbTipo.valueProperty().addListener((obs, ant, nuevo) -> actualizarCamposPorTipo(nuevo));
        actualizarCamposPorTipo("LIMPIEZA");
    }

    private void configurarComboPacientes() {
        cmbPaciente.setCellFactory(lv -> new ListCell<>() {
            @Override
            protected void updateItem(Paciente item, boolean empty) {
                super.updateItem(item, empty);
                setText(empty || item == null ? null : item.getRut() + " - " + item.getNombreCompleto());
            }
        });
        cmbPaciente.setButtonCell(new ListCell<>() {
            @Override
            protected void updateItem(Paciente item, boolean empty) {
                super.updateItem(item, empty);
                setText(empty || item == null ? null : item.getRut() + " - " + item.getNombreCompleto());
            }
        });
    }

    private void actualizarCamposPorTipo(String tipo) {
        boolean esLimpieza = "LIMPIEZA".equals(tipo);
        boxLimpieza.setVisible(esLimpieza);
        boxLimpieza.setManaged(esLimpieza);

        boxOrtodoncia.setVisible(!esLimpieza);
        boxOrtodoncia.setManaged(!esLimpieza);

        if (tratamientoEditar == null && esLimpieza && txtPieza.getText().isBlank()) {
            txtPieza.setText("0");
        }
    }

    public void setRepositorios(TratamientoRepository tratamientoRepo, PacienteRepository pacienteRepo) {
        this.tratamientoRepository = tratamientoRepo;
        this.pacienteRepository = pacienteRepo;
        cargarPacientes();
    }

    private void cargarPacientes() {
        try {
            cmbPaciente.setItems(FXCollections.observableArrayList(pacienteRepository.obtenerTodos()));
        } catch (PersistenciaException e) {
            mostrarAlerta(Alert.AlertType.ERROR, "Error", "No se pudieron cargar los pacientes: " + e.getMessage());
        }
    }

    public void setTratamientoEditar(Tratamiento tratamiento) {
        this.tratamientoEditar = tratamiento;
        if (tratamiento == null) return;

        lblTituloModal.setText("Editar Tratamiento (" + tratamiento.getCodigo() + ")");
        btnGuardar.setText("Actualizar Tratamiento");

        txtCodigo.setText(tratamiento.getCodigo());
        txtCodigo.setDisable(true);
        cmbTipo.setValue(tratamiento.getTipoTratamiento());
        cmbTipo.setDisable(true);

        if (tratamiento.getPaciente() != null) {
            for (Paciente p : cmbPaciente.getItems()) {
                if (p.getIdPaciente() == tratamiento.getPaciente().getIdPaciente()) {
                    cmbPaciente.setValue(p);
                    break;
                }
            }
        }

        txtPieza.setText(String.valueOf(tratamiento.getPiezaDental()));
        txtCostoBase.setText(String.valueOf((int) tratamiento.getCostoBase()));
        dpFecha.setValue(tratamiento.getFechaRealizacion());
        cmbEstado.setValue(tratamiento.getEstado());

        if (tratamiento instanceof Limpieza limpieza) {
            chkFluor.setSelected(limpieza.isIncluyeFluoracion());
        } else if (tratamiento instanceof Ortodoncia ortodoncia) {
            txtDuracionMeses.setText(String.valueOf(ortodoncia.getDuracionMeses()));
        }
    }

    @FXML
    private void handleGuardar() {
        try {
            String codigo = txtCodigo.getText() != null ? txtCodigo.getText().trim().toUpperCase() : "";
            Validador.validarCodigoTratamiento(codigo);

            Paciente paciente = cmbPaciente.getValue();
            if (paciente == null) {
                throw new DatoInvalidoException("Debe seleccionar un paciente de la lista.");
            }

            int pieza;
            try {
                pieza = Integer.parseInt(txtPieza.getText().trim());
            } catch (NumberFormatException e) {
                throw new DatoInvalidoException("La pieza dental debe ser un número entero válido (0 para boca completa).");
            }
            Validador.validarPiezaDental(pieza);

            double costoBase;
            try {
                costoBase = Double.parseDouble(txtCostoBase.getText().trim());
            } catch (NumberFormatException e) {
                throw new DatoInvalidoException("El costo base debe ser un valor numérico válido.");
            }
            Validador.validarCostoBase(costoBase);

            LocalDate fecha = dpFecha.getValue();
            if (fecha == null) {
                throw new DatoInvalidoException("Debe seleccionar una fecha de realización.");
            }

            String estado = cmbEstado.getValue();
            String tipo = cmbTipo.getValue();

            Tratamiento tratamientoConstruido;
            int idExistente = (tratamientoEditar != null) ? tratamientoEditar.getIdTratamiento() : 0;

            if ("LIMPIEZA".equals(tipo)) {
                tratamientoConstruido = new Limpieza(
                        idExistente, codigo, paciente, pieza, costoBase, fecha, estado, chkFluor.isSelected()
                );
            } else {
                int meses;
                try {
                    meses = Integer.parseInt(txtDuracionMeses.getText().trim());
                } catch (NumberFormatException e) {
                    throw new DatoInvalidoException("La duración en meses debe ser un número entero.");
                }
                Validador.validarDuracionMeses(meses);

                tratamientoConstruido = new Ortodoncia(
                        idExistente, codigo, paciente, pieza, costoBase, fecha, estado, meses
                );
            }

            if (tratamientoEditar == null) {
                tratamientoRepository.guardar(tratamientoConstruido);
                mostrarAlerta(Alert.AlertType.INFORMATION, "Registro Exitoso",
                        "Tratamiento " + codigo + " registrado correctamente.");
            } else {
                tratamientoRepository.actualizar(tratamientoConstruido);
                mostrarAlerta(Alert.AlertType.INFORMATION, "Actualización Exitosa",
                        "Tratamiento " + codigo + " actualizado correctamente.");
            }

            guardadoExitoso = true;
            cerrarVentana();

        } catch (DatoInvalidoException e) {
            mostrarAlerta(Alert.AlertType.WARNING, "Validación de Datos", e.getMessage());
        } catch (PersistenciaException e) {
            mostrarAlerta(Alert.AlertType.ERROR, "Error de Base de Datos", e.getMessage());
        }
    }

    @FXML
    private void handleCancelar() {
        cerrarVentana();
    }

    private void cerrarVentana() {
        Stage stage = (Stage) btnGuardar.getScene().getWindow();
        stage.close();
    }

    public boolean isGuardadoExitoso() {
        return guardadoExitoso;
    }

    private void mostrarAlerta(Alert.AlertType tipo, String titulo, String mensaje) {
        Alert alert = new Alert(tipo);
        alert.setTitle(titulo);
        alert.setHeaderText(null);
        alert.setContentText(mensaje);
        alert.showAndWait();
    }
}