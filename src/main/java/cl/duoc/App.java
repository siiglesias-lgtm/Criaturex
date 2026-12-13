package cl.duoc;

import cl.duoc.dao.CriaturaDAOMySQL;
import cl.duoc.repository.CriaturaRepository;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;

public class App extends Application {

    private static Stage ventana;

    // Un solo repositorio para toda la aplicación
    private static final CriaturaRepository REPOSITORIO =
            new CriaturaRepository(new CriaturaDAOMySQL());

    @Override
    public void start(Stage stage) throws IOException {
        ventana = stage;
        ventana.setTitle("Criaturex");
        cambiarVista("main-view.fxml");
        ventana.show();
    }

    public static CriaturaRepository getRepositorio() {
        return REPOSITORIO;
    }

    public static void cambiarVista(String archivo) throws IOException {
        FXMLLoader loader = new FXMLLoader(
                App.class.getResource("/cl/duoc/view/" + archivo));
        Parent root = loader.load();
        ventana.setScene(new Scene(root));
    }
}