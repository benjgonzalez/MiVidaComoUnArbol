package cl.duoc.fitzroya.mividacomounarbol.controller;

import cl.duoc.fitzroya.mividacomounarbol.dao.PersistenciaException;
import cl.duoc.fitzroya.mividacomounarbol.dao.RecuerdoDAOImpl;
import cl.duoc.fitzroya.mividacomounarbol.model.AlianzaMicorrizica;
import cl.duoc.fitzroya.mividacomounarbol.model.GuardabosquesAmigo;
import cl.duoc.fitzroya.mividacomounarbol.model.HeridaFuegoSequia;
import cl.duoc.fitzroya.mividacomounarbol.model.PrimaveraFloracion;
import cl.duoc.fitzroya.mividacomounarbol.model.RecuerdoVital;
import cl.duoc.fitzroya.mividacomounarbol.repository.RecuerdoRepository;
import javafx.collections.FXCollections;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.stage.Stage;
import java.io.IOException;

// Controla la pantalla del formulario: sirve para registrar un recuerdo nuevo y para editar uno existente
public class FormularioController {

    // Datos comunes
    @FXML private Label lblTitulo;
    @FXML private ComboBox<String> cbTipo;
    @FXML private TextField txtCodigo;
    @FXML private ComboBox<String> cbSector;
    @FXML private TextField txtEpisodio;
    @FXML private TextField txtAnio;
    @FXML private TextField txtAltura;
    @FXML private ComboBox<String> cbEstado;

    // Guardabosques
    @FXML private TextField txtRut;
    @FXML private TextField txtNombre;
    @FXML private TextField txtTelefono;

    // Datos propios de cada tipo
    @FXML private TextField txtSemillas;
    @FXML private ComboBox<String> cbVigor;
    @FXML private TextField txtArea;
    @FXML private ComboBox<String> cbAmenaza;
    @FXML private TextField txtLitros;
    @FXML private TextField txtRaices;

    @FXML private Button btnGuardar;
    @FXML private Label lblMensaje;

    // El controlador solo trabaja con el Repository (el Repository usa el DAO)
    private final RecuerdoRepository repository = new RecuerdoRepository(new RecuerdoDAOImpl());
    private RecuerdoVital recuerdoEnEdicion; // null cuando se registra uno nuevo

    @FXML
    public void initialize() {
        // Listas cerradas de opciones (vienen de las constantes del modelo)
        cbTipo.setItems(FXCollections.observableArrayList(
                PrimaveraFloracion.TIPO, HeridaFuegoSequia.TIPO, AlianzaMicorrizica.TIPO));
        cbSector.setItems(FXCollections.observableArrayList(
                RecuerdoVital.SECTOR_ALERCE_COSTERO, RecuerdoVital.SECTOR_CORDILLERA_PELADA,
                RecuerdoVital.SECTOR_BOSQUE_VALDIVIANO));
        cbEstado.setItems(FXCollections.observableArrayList(
                RecuerdoVital.ESTADO_BROTADO, RecuerdoVital.ESTADO_CICATRIZANDO,
                RecuerdoVital.ESTADO_GRABADO, RecuerdoVital.ESTADO_SELLADO));
        cbVigor.setItems(FXCollections.observableArrayList(
                PrimaveraFloracion.VIGOR_BAJO, PrimaveraFloracion.VIGOR_MODERADO, PrimaveraFloracion.VIGOR_OPTIMO));
        cbAmenaza.setItems(FXCollections.observableArrayList(
                HeridaFuegoSequia.AMENAZA_SEQUIA, HeridaFuegoSequia.AMENAZA_HELADA, HeridaFuegoSequia.AMENAZA_INCENDIO));

        // Cada vez que cambia el tipo, se habilitan solo los campos de ese tipo
        cbTipo.valueProperty().addListener((obs, anterior, actual) -> actualizarCamposPorTipo());

        // Un recuerdo nuevo siempre parte en el primer estado y no se puede cambiar al registrar
        cbEstado.setValue(RecuerdoVital.ESTADO_BROTADO);
        cbEstado.setDisable(true);

        actualizarCamposPorTipo();

        // Se cargan los recuerdos guardados para poder revisar el código repetido y los límites
        try {
            repository.cargar();
        } catch (PersistenciaException e) {
            mostrarError(e.getMessage());
        }
    }

    // Lo llama la pantalla principal cuando se quiere editar un recuerdo.
    // Rellena el formulario con los datos de ese recuerdo.
    public void cargarRecuerdo(RecuerdoVital recuerdo) {
        recuerdoEnEdicion = recuerdo;
        lblTitulo.setText("Editar recuerdo");
        btnGuardar.setText("Guardar cambios");

        cbTipo.setValue(recuerdo.getTipo());
        cbTipo.setDisable(true);                 // El tipo no se cambia al editar
        txtCodigo.setText(recuerdo.getCodigoAnillo());
        txtCodigo.setDisable(true);              // El código no se puede modificar una vez registrado
        cbSector.setValue(recuerdo.getSector());
        txtEpisodio.setText(recuerdo.getNombreEpisodio());
        txtAnio.setText(String.valueOf(recuerdo.getAnioAnillo()));
        txtAltura.setText(String.valueOf(recuerdo.getAlturaCopa()));
        cbEstado.setValue(recuerdo.getEstado());
        cbEstado.setDisable(false);              // Al editar sí se puede avanzar de estado

        txtRut.setText(recuerdo.getGuardabosques().getRut());
        txtNombre.setText(recuerdo.getGuardabosques().getNombreCompleto());
        txtTelefono.setText(recuerdo.getGuardabosques().getTelefono());

        if (recuerdo instanceof PrimaveraFloracion primavera) {
            txtSemillas.setText(String.valueOf(primavera.getCantidadSemillas()));
            cbVigor.setValue(primavera.getVigorFotosintetico());
        } else if (recuerdo instanceof HeridaFuegoSequia herida) {
            txtArea.setText(String.valueOf(herida.getAreaDanada()));
            cbAmenaza.setValue(herida.getTipoAmenaza());
        } else if (recuerdo instanceof AlianzaMicorrizica alianza) {
            txtLitros.setText(String.valueOf(alianza.getLitrosDiarios()));
            txtRaices.setText(String.valueOf(alianza.getRaicesMadre()));
        }
    }

    @FXML
    private void onGuardar(ActionEvent event) {
        try {
            // Se busca el guardabosques por RUT; si no existe, se registra en ese momento
            GuardabosquesAmigo guardabosques = repository.obtenerOCrearGuardabosques(
                    txtRut.getText(), txtNombre.getText(), txtTelefono.getText());
            RecuerdoVital recuerdo = crearRecuerdoDesdeFormulario(guardabosques);

            if (recuerdoEnEdicion == null) {
                repository.registrar(recuerdo);
                mostrarExito("Recuerdo " + recuerdo.getCodigoAnillo() + " registrado con éxito.");
                limpiarCampos(); // Deja el formulario listo para registrar otro
            } else {
                recuerdo.setId(recuerdoEnEdicion.getId());
                recuerdo.setEstado(cbEstado.getValue());
                repository.actualizar(recuerdo);
                mostrarExito("Recuerdo " + recuerdo.getCodigoAnillo() + " actualizado con éxito.");
            }

        } catch (IllegalArgumentException e) {
            // Errores de validación: dato vacío, fuera de rango, código repetido, límites, etc.
            mostrarError(e.getMessage());
        } catch (PersistenciaException e) {
            // Errores de la base de datos
            mostrarError(e.getMessage());
        }
    }

    @FXML
    private void onCancelar(ActionEvent event) {
        volverAPrincipal(event);
    }

    // Vuelve a la pantalla principal (la tabla), en la misma ventana
    private void volverAPrincipal(ActionEvent event) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/cl/duoc/fitzroya/mividacomounarbol/view/main-view.fxml"));
            Parent root = loader.load();
            Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
            stage.setScene(new Scene(root));
            stage.setTitle("Soy Fitzroya - Memorias vivas de un alerce milenario");
            stage.show();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    // Crea el objeto del tipo elegido con los datos escritos en el formulario.
    // Los constructores del modelo validan cada dato y lanzan IllegalArgumentException si algo está mal.
    private RecuerdoVital crearRecuerdoDesdeFormulario(GuardabosquesAmigo guardabosques) {
        String tipo = cbTipo.getValue();
        if (tipo == null) {
            throw new IllegalArgumentException("Selecciona el tipo de recuerdo.");
        }
        String codigo = txtCodigo.getText().trim();
        String sector = cbSector.getValue();
        String episodio = txtEpisodio.getText();
        int anio = leerEntero(txtAnio.getText(), "El año del anillo debe ser un número entero.");
        double altura = leerDecimal(txtAltura.getText(), "La altura de la copa debe ser un número.");

        if (PrimaveraFloracion.TIPO.equals(tipo)) {
            int semillas = leerEntero(txtSemillas.getText(), "La cantidad de semillas debe ser un número entero.");
            return new PrimaveraFloracion(codigo, sector, episodio, anio, altura, guardabosques,
                    semillas, cbVigor.getValue());
        } else if (HeridaFuegoSequia.TIPO.equals(tipo)) {
            int area = leerEntero(txtArea.getText(), "El área dañada debe ser un número entero.");
            return new HeridaFuegoSequia(codigo, sector, episodio, anio, altura, guardabosques,
                    area, cbAmenaza.getValue());
        }
        double litros = leerDecimal(txtLitros.getText(), "Los litros diarios deben ser un número.");
        int raices = leerEntero(txtRaices.getText(), "Las raíces madre deben ser un número entero.");
        return new AlianzaMicorrizica(codigo, sector, episodio, anio, altura, guardabosques,
                litros, raices);
    }

    private int leerEntero(String texto, String mensajeError) {
        try {
            return Integer.parseInt(texto.trim());
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(mensajeError);
        }
    }

    private double leerDecimal(String texto, String mensajeError) {
        try {
            return Double.parseDouble(texto.trim());
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(mensajeError);
        }
    }

    // Habilita solo los campos del tipo elegido (los demás quedan desactivados)
    private void actualizarCamposPorTipo() {
        boolean esPrimavera = PrimaveraFloracion.TIPO.equals(cbTipo.getValue());
        boolean esHerida = HeridaFuegoSequia.TIPO.equals(cbTipo.getValue());
        boolean esAlianza = AlianzaMicorrizica.TIPO.equals(cbTipo.getValue());
        txtSemillas.setDisable(!esPrimavera);
        cbVigor.setDisable(!esPrimavera);
        txtArea.setDisable(!esHerida);
        cbAmenaza.setDisable(!esHerida);
        txtLitros.setDisable(!esAlianza);
        txtRaices.setDisable(!esAlianza);
    }

    // Borra lo escrito en las casillas de texto
    private void limpiarCampos() {
        txtCodigo.clear();
        txtEpisodio.clear();
        txtAnio.clear();
        txtAltura.clear();
        txtRut.clear();
        txtNombre.clear();
        txtTelefono.clear();
        txtSemillas.clear();
        txtArea.clear();
        txtLitros.clear();
        txtRaices.clear();
    }

    private void mostrarExito(String mensaje) {
        lblMensaje.setStyle("-fx-text-fill: #16A34A;"); // Verde
        lblMensaje.setText(mensaje);
    }

    private void mostrarError(String mensaje) {
        lblMensaje.setStyle("-fx-text-fill: #DC2626;"); // Rojo
        lblMensaje.setText(mensaje);
    }
}