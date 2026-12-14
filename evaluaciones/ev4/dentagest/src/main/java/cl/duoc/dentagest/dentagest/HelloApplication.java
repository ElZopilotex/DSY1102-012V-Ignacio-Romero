package cl.duoc.dentagest.dentagest;

import cl.duoc.dentagest.dentagest.controller.MainController;
import cl.duoc.dentagest.dentagest.dao.IPacienteDAO;
import cl.duoc.dentagest.dentagest.dao.ITratamientoDAO;
import cl.duoc.dentagest.dentagest.dao.PacienteDAO;
import cl.duoc.dentagest.dentagest.dao.TratamientoDAO;
import cl.duoc.dentagest.dentagest.repository.PacienteRepository;
import cl.duoc.dentagest.dentagest.repository.TratamientoRepository;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;

public class HelloApplication extends Application {
    @Override
    public void start(Stage stage) throws IOException {
        IPacienteDAO pacienteDAO = new PacienteDAO();
        ITratamientoDAO tratamientoDAO = new TratamientoDAO();

        PacienteRepository pacienteRepository = new PacienteRepository(pacienteDAO);
        TratamientoRepository tratamientoRepository = new TratamientoRepository(tratamientoDAO);

        FXMLLoader fxmlLoader = new FXMLLoader(HelloApplication.class.getResource("main-view.fxml"));
        Scene scene = new Scene(fxmlLoader.load(), 1180, 680);

        MainController mainController = fxmlLoader.getController();
        mainController.setRepositorios(tratamientoRepository, pacienteRepository);

        stage.setTitle("DentaGest - Sistema de Gestión Dental");
        stage.setScene(scene);
        stage.show();
    }

    public static void main(String[] args) {
        launch();
    }
}