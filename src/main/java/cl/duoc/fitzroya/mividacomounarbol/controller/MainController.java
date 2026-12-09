package cl.duoc.fitzroya.mividacomounarbol.controller;

import cl.duoc.fitzroya.mividacomounarbol.dao.PersistenciaException;
import cl.duoc.fitzroya.mividacomounarbol.dao.RecuerdoDAOImpl;
import cl.duoc.fitzroya.mividacomounarbol.model.RecuerdoVital;
import cl.duoc.fitzroya.mividacomounarbol.repository.RecuerdoRepository;
import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.stage.Stage;
import java.io.IOException;
import java.util.Locale;
import java.util.Optional;

// Controla la pantalla principal: muestra la tabla de recuerdos, el buscador y los botones
public class MainController {

    // El controlador solo trabaja con el Repository (el Repository usa el DAO)
    private final RecuerdoRepository repository = new RecuerdoRepository(new RecuerdoDAOImpl());

    private static final Locale LOCALE_CL = Locale.forLanguageTag("es-CL");

    @FXML private TextField txtBuscar;

    @FXML private TableView<RecuerdoVital> tabla;
    @FXML private TableColumn<RecuerdoVital, String> colCodigo;
    @FXML private TableColumn<RecuerdoVital, String> colTipo;
    @FXML private TableColumn<RecuerdoVital, String> colEpisodio;
    @FXML private TableColumn<RecuerdoVital, Integer> colAnio;
    @FXML private TableColumn<RecuerdoVital, String> colSector;
    @FXML private TableColumn<RecuerdoVital, String> colGuardabosques;
    @FXML private TableColumn<RecuerdoVital, String> colEstado;
    @FXML private TableColumn<RecuerdoVital, String> colAporte;

    @FXML private Label lblMensaje;

    // Lista observable: lo que tiene esta lista es lo que se ve en la tabla
    private final ObservableList<RecuerdoVital> listaRecuerdos = FXCollections.observableArrayList();

    @FXML
    private void initialize() {
        // Qué dato del recuerdo se muestra en cada columna
        colCodigo.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getCodigoAnillo()));
        colTipo.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getTipo()));
        colEpisodio.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getNombreEpisodio()));
        colAnio.setCellValueFactory(c -> new SimpleObjectProperty<>(c.getValue().getAnioAnillo()));
        colSector.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getSector()));
        colGuardabosques.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getNombreGuardabosques()));
        colEstado.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getEstado()));
        colAporte.setCellValueFactory(c ->
                new SimpleStringProperty(formatearAporte(c.getValue().calcularAporteEcologico())));
        tabla.setPlaceholder(new Label("Todavía no hay recuerdos guardados en los anillos del alerce."));
        tabla.setItems(listaRecuerdos);

        // Cada vez que cambia el texto del buscador, se filtra la tabla (sin apretar ningún botón)
        txtBuscar.textProperty().addListener((obs, anterior, actual) -> filtrar());

        cargarTabla();
    }

    @FXML
    private void onNuevo(ActionEvent event) {
        abrirFormulario(event, null);
    }

    @FXML
    private void onEditar(ActionEvent event) {
        RecuerdoVital seleccionado = tabla.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            mostrarError("Selecciona un recuerdo de la tabla para editar.");
            return;
        }
        abrirFormulario(event, seleccionado);
    }

    @FXML
    private void onEliminar() {
        RecuerdoVital seleccionado = tabla.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            mostrarError("Selecciona un recuerdo de la tabla para eliminar.");
            return;
        }

        // Antes de eliminar se le pregunta al usuario si está seguro
        Alert alerta = new Alert(Alert.AlertType.CONFIRMATION);
        alerta.setTitle("Eliminar recuerdo");
        alerta.setHeaderText(null);
        alerta.setContentText("¿Seguro que quieres eliminar " + describir(seleccionado) + "?");
        Optional<ButtonType> respuesta = alerta.showAndWait();
        if (respuesta.isEmpty() || respuesta.get() != ButtonType.OK) {
            mostrarInfo("Eliminación cancelada.");
            return;
        }

        try {
            repository.eliminar(seleccionado);
            cargarTabla();
            mostrarExito(describir(seleccionado) + " eliminado correctamente.");
        } catch (PersistenciaException e) {
            mostrarError(e.getMessage());
        }
    }

    @FXML
    private void onSalir() {
        System.exit(0);
    }

    // Lee los recuerdos desde la base de datos y los muestra en la tabla
    private void cargarTabla() {
        try {
            repository.cargar();
            filtrar();
        } catch (PersistenciaException e) {
            listaRecuerdos.clear();
            mostrarError("Error al leer la información: " + e.getMessage());
        }
    }

    // Muestra solo los recuerdos cuyo código, RUT o nombre del guardabosques contiene lo escrito
    private void filtrar() {
        String texto = txtBuscar.getText().trim().toLowerCase();
        listaRecuerdos.clear();
        for (RecuerdoVital recuerdo : repository.obtenerTodos()) {
            String codigo = recuerdo.getCodigoAnillo().toLowerCase();
            String rut = recuerdo.getGuardabosques().getRut().toLowerCase();
            String nombre = recuerdo.getNombreGuardabosques().toLowerCase();
            if (texto.isEmpty() || codigo.contains(texto) || rut.contains(texto) || nombre.contains(texto)) {
                listaRecuerdos.add(recuerdo);
            }
        }
    }

    // Cambia a la pantalla del formulario en la misma ventana.
    // Si recuerdo es null se registra uno nuevo; si no, se abre con los datos de ese recuerdo.
    private void abrirFormulario(ActionEvent event, RecuerdoVital recuerdo) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/cl/duoc/fitzroya/mividacomounarbol/view/formulario-view.fxml"));
            Parent root = loader.load();

            if (recuerdo != null) {
                // Se le pasa al formulario el recuerdo que se va a editar
                FormularioController formulario = loader.getController();
                formulario.cargarRecuerdo(recuerdo);
            }

            Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
            stage.setScene(new Scene(root));
            stage.setTitle(recuerdo == null ? "Registrar recuerdo" : "Editar recuerdo");
            stage.show();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private String describir(RecuerdoVital recuerdo) {
        return recuerdo.getCodigoAnillo() + " - " + recuerdo.getNombreEpisodio() + " (" + recuerdo.getTipo() + ")";
    }

    private String formatearAporte(double aporte) {
        return String.format(LOCALE_CL, "$%,.0f", aporte);
    }

    private void mostrarExito(String mensaje) {
        mostrarMensaje(mensaje, "#eef5ec", "#a9cfa1", "#1e4620");
    }

    private void mostrarInfo(String mensaje) {
        mostrarMensaje(mensaje, "#eef3f8", "#a8c1d9", "#1f3a56");
    }

    private void mostrarError(String mensaje) {
        mostrarMensaje(mensaje, "#fbeeee", "#e0a3a3", "#8a1f1f");
    }

    private void mostrarMensaje(String mensaje, String fondo, String borde, String texto) {
        lblMensaje.setStyle("-fx-padding: 8 10 8 10; -fx-background-color: " + fondo
                + "; -fx-border-color: " + borde + "; -fx-text-fill: " + texto + ";");
        lblMensaje.setText(mensaje);
    }
}