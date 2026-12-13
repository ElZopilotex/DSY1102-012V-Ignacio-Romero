package cl.duoc.dentagest.dentagest.controller;

import cl.duoc.dentagest.dentagest.exception.DatoInvalidoException;
import cl.duoc.dentagest.dentagest.exception.PersistenciaException;
import cl.duoc.dentagest.dentagest.model.Paciente;
import cl.duoc.dentagest.dentagest.repository.PacienteRepository;
import cl.duoc.dentagest.dentagest.util.Validador;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;

import java.util.Optional;

public class PacienteModalController {

    @FXML private TextField txtRut;
    @FXML private TextField txtNombre;
    @FXML private TextField txtTelefono;
    @FXML private TextField txtCorreo;
    @FXML private TextField txtBuscar;
    @FXML private Button btnGuardar;
    @FXML private Button btnEliminar;

    @FXML private TableView<Paciente> tablaPacientes;
    @FXML private TableColumn<Paciente, Integer> colId;
    @FXML private TableColumn<Paciente, String> colRut;
    @FXML private TableColumn<Paciente, String> colNombre;
    @FXML private TableColumn<Paciente, String> colTelefono;
    @FXML private TableColumn<Paciente, String> colCorreo;

    private PacienteRepository pacienteRepository;
    private final ObservableList<Paciente> listaPacientes = FXCollections.observableArrayList();
    private FilteredList<Paciente> listaFiltrada;
    private Paciente pacienteSeleccionado;

    @FXML
    public void initialize() {
        colId.setCellValueFactory(new PropertyValueFactory<>("idPaciente"));
        colRut.setCellValueFactory(new PropertyValueFactory<>("rut"));
        colNombre.setCellValueFactory(new PropertyValueFactory<>("nombreCompleto"));
        colTelefono.setCellValueFactory(new PropertyValueFactory<>("telefono"));
        colCorreo.setCellValueFactory(new PropertyValueFactory<>("correo"));

        listaFiltrada = new FilteredList<>(listaPacientes, p -> true);
        tablaPacientes.setItems(listaFiltrada);

        txtBuscar.textProperty().addListener((obs, anterior, nuevo) -> aplicarFiltro(nuevo));

        tablaPacientes.getSelectionModel().selectedItemProperty().addListener((obs, ant, sel) -> {
            pacienteSeleccionado = sel;
            if (sel != null) {
                txtRut.setText(sel.getRut());
                txtRut.setDisable(true);
                txtNombre.setText(sel.getNombreCompleto());
                txtTelefono.setText(sel.getTelefono());
                txtCorreo.setText(sel.getCorreo());
                btnGuardar.setText("Actualizar");
                btnEliminar.setDisable(false);
            }
        });
    }

    public void setPacienteRepository(PacienteRepository pacienteRepository) {
        this.pacienteRepository = pacienteRepository;
        cargarPacientes();
    }

    private void cargarPacientes() {
        if (pacienteRepository == null) return;
        try {
            listaPacientes.setAll(pacienteRepository.obtenerTodos());
        } catch (PersistenciaException e) {
            mostrarAlerta(Alert.AlertType.ERROR, "Error de Base de Datos", e.getMessage());
        }
    }

    private void aplicarFiltro(String texto) {
        String filtro = texto == null ? "" : texto.trim().toLowerCase();
        listaFiltrada.setPredicate(p -> {
            if (filtro.isEmpty()) return true;
            return p.getRut().toLowerCase().contains(filtro)
                    || p.getNombreCompleto().toLowerCase().contains(filtro);
        });
    }

    @FXML
    private void handleGuardar() {
        try {
            String rut = txtRut.getText() != null ? txtRut.getText().trim() : "";
            String nombre = txtNombre.getText() != null ? txtNombre.getText().trim() : "";
            String telefono = txtTelefono.getText() != null ? txtTelefono.getText().trim() : "";
            String correo = txtCorreo.getText() != null ? txtCorreo.getText().trim() : "";

            Validador.validarRut(rut);
            Validador.validarTextoObligatorio(nombre, "Nombre Completo");

            if (pacienteSeleccionado == null) {
                Paciente nuevo = new Paciente();
                nuevo.setRut(rut);
                nuevo.setNombreCompleto(nombre);
                nuevo.setTelefono(telefono);
                nuevo.setCorreo(correo);

                pacienteRepository.guardar(nuevo);
                mostrarAlerta(Alert.AlertType.INFORMATION, "Paciente Registrado",
                        "El paciente " + nombre + " fue registrado correctamente.");
            } else {
                pacienteSeleccionado.setNombreCompleto(nombre);
                pacienteSeleccionado.setTelefono(telefono);
                pacienteSeleccionado.setCorreo(correo);

                pacienteRepository.actualizar(pacienteSeleccionado);
                mostrarAlerta(Alert.AlertType.INFORMATION, "Paciente Actualizado",
                        "Los datos del paciente fueron actualizados correctamente.");
            }

            cargarPacientes();
            handleLimpiar();

        } catch (DatoInvalidoException e) {
            mostrarAlerta(Alert.AlertType.WARNING, "Dato Inválido", e.getMessage());
        } catch (PersistenciaException e) {
            mostrarAlerta(Alert.AlertType.ERROR, "Error de Persistencia", e.getMessage());
        }
    }

    @FXML
    private void handleEliminar() {
        if (pacienteSeleccionado == null) return;

        Alert confirmacion = new Alert(Alert.AlertType.CONFIRMATION);
        confirmacion.setTitle("Confirmar Eliminación");
        confirmacion.setHeaderText("¿Eliminar paciente " + pacienteSeleccionado.getNombreCompleto() + "?");
        confirmacion.setContentText("Esta acción no se puede deshacer. No podrá eliminarse si posee tratamientos asociados.");

        Optional<ButtonType> resultado = confirmacion.showAndWait();
        if (resultado.isPresent() && resultado.get() == ButtonType.OK) {
            try {
                boolean eliminado = pacienteRepository.eliminar(pacienteSeleccionado.getIdPaciente());
                if (eliminado) {
                    mostrarAlerta(Alert.AlertType.INFORMATION, "Eliminado", "Paciente eliminado correctamente.");
                    cargarPacientes();
                    handleLimpiar();
                } else {
                    mostrarAlerta(Alert.AlertType.WARNING, "Sin cambios", "No se encontró el paciente a eliminar.");
                }
            } catch (PersistenciaException e) {
                mostrarAlerta(Alert.AlertType.ERROR, "No se pudo eliminar", e.getMessage());
            }
        }
    }

    @FXML
    private void handleLimpiar() {
        pacienteSeleccionado = null;
        txtRut.clear();
        txtRut.setDisable(false);
        txtNombre.clear();
        txtTelefono.clear();
        txtCorreo.clear();
        btnGuardar.setText("Guardar");
        btnEliminar.setDisable(true);
        tablaPacientes.getSelectionModel().clearSelection();
    }

    private void mostrarAlerta(Alert.AlertType tipo, String titulo, String mensaje) {
        Alert alert = new Alert(tipo);
        alert.setTitle(titulo);
        alert.setHeaderText(null);
        alert.setContentText(mensaje);
        alert.showAndWait();
    }
}