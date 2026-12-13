package cl.duoc.controller;

import cl.duoc.App;

import javafx.application.Platform;
import javafx.fxml.FXML;

import java.io.IOException;

/**
 * Controlador del menú principal: permite entrar a cada hábitat.
 */
public class MainController {

    @FXML
    private void abrirBosque() throws IOException {
        App.cambiarVista("bosque-view.fxml");
    }

    @FXML
    private void abrirMontana() throws IOException {
        App.cambiarVista("montana-view.fxml");
    }

    @FXML
    private void abrirPlaya() throws IOException {
        App.cambiarVista("playa-view.fxml");
    }

    @FXML
    private void salir() {
        Platform.exit();
    }
}
