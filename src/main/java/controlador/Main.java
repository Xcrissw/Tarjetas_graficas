package controlador;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

/**
 * Punto de entrada de la aplicacion JavaFX. Carga la vista principal desde
 * su archivo FXML, respetando la separacion MVC: esta clase no conoce la
 * logica de negocio ni la persistencia, solo arranca la interfaz.
 */
public class Main extends Application {

    @Override
    public void start(Stage stagePrincipal) throws Exception {
        FXMLLoader loader = new FXMLLoader(getClass().getResource("/vista/vista_principal.fxml"));
        Scene escena = new Scene(loader.load());

        stagePrincipal.setTitle("Catalogo de Tarjetas Graficas");
        stagePrincipal.setScene(escena);
        stagePrincipal.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
