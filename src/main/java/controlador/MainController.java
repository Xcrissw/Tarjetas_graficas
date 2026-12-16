package controlador;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.stage.Modality;
import javafx.stage.Stage;
import modelo.RequiereFuente;
import modelo.TarjetaGrafica;
import repository.TarjetaRepository;

import java.sql.SQLException;
import java.util.Optional;

/**
 * Controlador de la vista principal (vista_principal.fxml). Es el unico
 * punto de la capa de presentacion que conversa con TarjetaRepository;
 * nunca llama al DAO directamente (separacion de responsabilidades MVC).
 */
public class MainController {

    @FXML private TableView<TarjetaGrafica> tablaTarjetas;
    @FXML private TableColumn<TarjetaGrafica, Integer> colId;
    @FXML private TableColumn<TarjetaGrafica, String> colTipo;
    @FXML private TableColumn<TarjetaGrafica, String> colMarca;
    @FXML private TableColumn<TarjetaGrafica, String> colModelo;
    @FXML private TableColumn<TarjetaGrafica, Integer> colMemoria;
    @FXML private TableColumn<TarjetaGrafica, Double> colPrecio;
    @FXML private TableColumn<TarjetaGrafica, Integer> colStock;
    @FXML private TableColumn<TarjetaGrafica, String> colFuente;
    @FXML private Label lblResumen;

    private final TarjetaRepository repository = new TarjetaRepository();
    private final ObservableList<TarjetaGrafica> datos = FXCollections.observableArrayList();

    @FXML
    public void initialize() {
        colId.setCellValueFactory(new PropertyValueFactory<>("id"));
        colTipo.setCellValueFactory(new PropertyValueFactory<>("tipo"));
        colMarca.setCellValueFactory(new PropertyValueFactory<>("marca"));
        colModelo.setCellValueFactory(new PropertyValueFactory<>("modelo"));
        colMemoria.setCellValueFactory(new PropertyValueFactory<>("memoriaGb"));
        colStock.setCellValueFactory(new PropertyValueFactory<>("stock"));

        // Columnas calculadas (no son un atributo directo, se arma el valor a mano)
        colPrecio.setCellValueFactory(celda ->
                new javafx.beans.property.SimpleDoubleProperty(
                        celda.getValue().calcularPrecioFinal()).asObject());

        colFuente.setCellValueFactory(celda -> {
            TarjetaGrafica t = celda.getValue();
            String texto = (t instanceof RequiereFuente rf)
                    ? rf.calcularFuenteRecomendada() + " W"
                    : "Placa madre";
            return new javafx.beans.property.SimpleStringProperty(texto);
        });

        tablaTarjetas.setItems(datos);
        cargarDatos();
    }

    private void cargarDatos() {
        try {
            datos.setAll(repository.listarTodas());
            int conFuente = repository.listarQueRequierenFuente().size();
            lblResumen.setText(String.format("%d tarjetas en catalogo | %d requieren fuente dedicada | valor inventario: $%.0f",
                    datos.size(), conFuente, repository.calcularValorTotalInventario()));
        } catch (SQLException e) {
            mostrarError("No se pudo cargar el catalogo desde la base de datos.", e);
        }
    }

    @FXML
    private void onAgregar() {
        abrirFormulario(null);
        cargarDatos();
    }

    @FXML
    private void onEditar() {
        TarjetaGrafica seleccionada = tablaTarjetas.getSelectionModel().getSelectedItem();
        if (seleccionada == null) {
            mostrarAlerta("Selecciona una tarjeta de la tabla para editar.");
            return;
        }
        abrirFormulario(seleccionada);
        cargarDatos();
    }

    @FXML
    private void onEliminar() {
        TarjetaGrafica seleccionada = tablaTarjetas.getSelectionModel().getSelectedItem();
        if (seleccionada == null) {
            mostrarAlerta("Selecciona una tarjeta de la tabla para eliminar.");
            return;
        }

        Alert confirmacion = new Alert(Alert.AlertType.CONFIRMATION,
                "¿Eliminar " + seleccionada.getMarca() + " " + seleccionada.getModelo() + "?");
        Optional<ButtonType> respuesta = confirmacion.showAndWait();
        if (respuesta.isPresent() && respuesta.get() == ButtonType.OK) {
            try {
                repository.eliminar(seleccionada.getId());
                cargarDatos();
            } catch (SQLException e) {
                mostrarError("No se pudo eliminar la tarjeta.", e);
            }
        }
    }

    @FXML
    private void onRefrescar() {
        cargarDatos();
    }

    private void abrirFormulario(TarjetaGrafica tarjetaAEditar) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/vista/vista_formulario.fxml"));
            Scene scene = new Scene(loader.load());

            FormularioController controller = loader.getController();
            controller.setTarjetaAEditar(tarjetaAEditar);

            Stage stage = new Stage();
            stage.setTitle(tarjetaAEditar == null ? "Nueva tarjeta" : "Editar tarjeta");
            stage.setScene(scene);
            stage.initModality(Modality.APPLICATION_MODAL);
            stage.showAndWait();
        } catch (Exception e) {
            mostrarError("No se pudo abrir el formulario.", e);
        }
    }

    private void mostrarAlerta(String mensaje) {
        new Alert(Alert.AlertType.INFORMATION, mensaje).showAndWait();
    }

    private void mostrarError(String mensaje, Exception e) {
        new Alert(Alert.AlertType.ERROR, mensaje + "\n" + e.getMessage()).showAndWait();
    }
}
