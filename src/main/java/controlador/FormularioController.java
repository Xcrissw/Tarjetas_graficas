package controlador;

import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.stage.Stage;
import modelo.TarjetaCompacta;
import modelo.TarjetaGamer;
import modelo.TarjetaGrafica;
import modelo.TarjetaProfesional;
import repository.TarjetaRepository;

import java.sql.SQLException;

/**
 * Controlador del formulario de alta/edicion (vista_formulario.fxml).
 * Valida los datos ingresados por el usuario, construye el subtipo correcto
 * de TarjetaGrafica segun el ComboBox de tipo, y delega la persistencia al
 * TarjetaRepository.
 */
public class FormularioController {

    private static final String TIPO_GAMER = "Gamer";
    private static final String TIPO_PROFESIONAL = "Profesional";
    private static final String TIPO_COMPACTA = "Compacta";

    @FXML private Label lblTitulo;
    @FXML private ComboBox<String> cbTipo;
    @FXML private TextField txtMarca;
    @FXML private TextField txtModelo;
    @FXML private TextField txtMemoria;
    @FXML private TextField txtPrecio;
    @FXML private TextField txtStock;

    @FXML private Label lblCampoExtra1;
    @FXML private CheckBox chkRgb;
    @FXML private Label lblCampoExtra2;
    @FXML private TextField txtVelocidadReloj;
    @FXML private Label lblCampoExtra3;
    @FXML private TextField txtCertificacionIsv;
    @FXML private Label lblCampoExtra4;
    @FXML private CheckBox chkEcc;
    @FXML private Label lblCampoExtra5;
    @FXML private TextField txtConsumoWatts;

    @FXML private Label lblError;

    private final TarjetaRepository repository = new TarjetaRepository();
    private TarjetaGrafica tarjetaEnEdicion; // null si es "agregar"

    @FXML
    public void initialize() {
        cbTipo.setItems(FXCollections.observableArrayList(TIPO_GAMER, TIPO_PROFESIONAL, TIPO_COMPACTA));
        cbTipo.getSelectionModel().selectedItemProperty().addListener((obs, anterior, nuevo) -> actualizarCamposVisibles(nuevo));
        cbTipo.getSelectionModel().selectFirst();
    }

    /**
     * Si se recibe una tarjeta, el formulario entra en modo edicion y
     * precarga sus datos (incluyendo los campos especificos del subtipo).
     */
    public void setTarjetaAEditar(TarjetaGrafica tarjeta) {
        this.tarjetaEnEdicion = tarjeta;
        if (tarjeta == null) {
            lblTitulo.setText("Nueva tarjeta grafica");
            return;
        }

        lblTitulo.setText("Editar tarjeta grafica");
        txtMarca.setText(tarjeta.getMarca());
        txtModelo.setText(tarjeta.getModelo());
        txtMemoria.setText(String.valueOf(tarjeta.getMemoriaGb()));
        txtPrecio.setText(String.valueOf(tarjeta.getPrecioBase()));
        txtStock.setText(String.valueOf(tarjeta.getStock()));

        if (tarjeta instanceof TarjetaGamer gamer) {
            cbTipo.getSelectionModel().select(TIPO_GAMER);
            chkRgb.setSelected(gamer.isIluminacionRgb());
            txtVelocidadReloj.setText(String.valueOf(gamer.getVelocidadReloj()));
        } else if (tarjeta instanceof TarjetaProfesional profesional) {
            cbTipo.getSelectionModel().select(TIPO_PROFESIONAL);
            txtCertificacionIsv.setText(profesional.getCertificacionIsv());
            chkEcc.setSelected(profesional.isSoportaEcc());
        } else if (tarjeta instanceof TarjetaCompacta compacta) {
            cbTipo.getSelectionModel().select(TIPO_COMPACTA);
            txtConsumoWatts.setText(String.valueOf(compacta.getConsumoWatts()));
        }
        cbTipo.setDisable(true); // no se cambia el tipo de una tarjeta ya creada
    }

    private void actualizarCamposVisibles(String tipoSeleccionado) {
        boolean esGamer = TIPO_GAMER.equals(tipoSeleccionado);
        boolean esProfesional = TIPO_PROFESIONAL.equals(tipoSeleccionado);
        boolean esCompacta = TIPO_COMPACTA.equals(tipoSeleccionado);

        lblCampoExtra1.setVisible(esGamer);
        chkRgb.setVisible(esGamer);
        lblCampoExtra2.setVisible(esGamer);
        txtVelocidadReloj.setVisible(esGamer);

        lblCampoExtra3.setVisible(esProfesional);
        txtCertificacionIsv.setVisible(esProfesional);
        lblCampoExtra4.setVisible(esProfesional);
        chkEcc.setVisible(esProfesional);

        lblCampoExtra5.setVisible(esCompacta);
        txtConsumoWatts.setVisible(esCompacta);
    }

    @FXML
    private void onGuardar() {
        lblError.setText("");
        try {
            TarjetaGrafica tarjeta = construirTarjetaDesdeFormulario();

            if (tarjetaEnEdicion == null) {
                repository.agregar(tarjeta);
            } else {
                tarjeta.setId(tarjetaEnEdicion.getId());
                repository.modificar(tarjeta);
            }
            cerrarVentana();

        } catch (NumberFormatException e) {
            lblError.setText("Memoria, precio, stock y los campos numericos deben ser validos.");
        } catch (IllegalArgumentException e) {
            lblError.setText(e.getMessage());
        } catch (SQLException e) {
            lblError.setText("Error al guardar en la base de datos: " + e.getMessage());
        }
    }

    @FXML
    private void onCancelar() {
        cerrarVentana();
    }

    private TarjetaGrafica construirTarjetaDesdeFormulario() {
        String marca = requerido(txtMarca.getText(), "La marca es obligatoria.");
        String modelo = requerido(txtModelo.getText(), "El modelo es obligatorio.");
        int memoriaGb = Integer.parseInt(txtMemoria.getText().trim());
        double precioBase = Double.parseDouble(txtPrecio.getText().trim());
        int stock = Integer.parseInt(txtStock.getText().trim());

        if (memoriaGb <= 0) throw new IllegalArgumentException("La memoria debe ser mayor a 0.");
        if (precioBase < 0) throw new IllegalArgumentException("El precio no puede ser negativo.");
        if (stock < 0) throw new IllegalArgumentException("El stock no puede ser negativo.");
        if (TIPO_COMPACTA.equals(cbTipo.getValue())
                && parseEnteroOpcional(txtConsumoWatts.getText()) > 75) {
            throw new IllegalArgumentException("Una tarjeta compacta no puede consumir mas de 75 W.");
        }

        String tipo = cbTipo.getValue();
        return switch (tipo) {
            case TIPO_GAMER -> new TarjetaGamer(
                    marca, modelo, memoriaGb, precioBase, stock,
                    chkRgb.isSelected(), parseEnteroOpcional(txtVelocidadReloj.getText()));

            case TIPO_PROFESIONAL -> new TarjetaProfesional(
                    marca, modelo, memoriaGb, precioBase, stock,
                    txtCertificacionIsv.getText(), chkEcc.isSelected());

            case TIPO_COMPACTA -> new TarjetaCompacta(
                    marca, modelo, memoriaGb, precioBase, stock,
                    parseEnteroOpcional(txtConsumoWatts.getText()));

            default -> throw new IllegalArgumentException("Selecciona un tipo de tarjeta.");
        };
    }

    private String requerido(String valor, String mensajeError) {
        if (valor == null || valor.isBlank()) {
            throw new IllegalArgumentException(mensajeError);
        }
        return valor.trim();
    }

    private int parseEnteroOpcional(String texto) {
        return (texto == null || texto.isBlank()) ? 0 : Integer.parseInt(texto.trim());
    }

    private void cerrarVentana() {
        ((Stage) lblTitulo.getScene().getWindow()).close();
    }
}