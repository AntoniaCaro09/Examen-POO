package cl.audionorte.controller;

import cl.audionorte.dao.ArtistaMySQLDAO;
import cl.audionorte.dao.OrdenAudioMySQLDAO;
import cl.audionorte.dao.PersistenciaException;
import cl.audionorte.model.Artista;
import cl.audionorte.model.OrdenAudio;
import cl.audionorte.repository.AudioRepository;
import java.util.Optional;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.stage.Modality;
import javafx.stage.Stage;

public class MainController {

    @FXML private TextField txtBuscar;
    @FXML private TableView<OrdenAudio> tblOrdenes;
    @FXML private TableColumn<OrdenAudio, String> colCodigo;
    @FXML private TableColumn<OrdenAudio, String> colTipo;
    @FXML private TableColumn<OrdenAudio, Artista> colArtista;
    @FXML private TableColumn<OrdenAudio, String> colDescripcion;
    @FXML private TableColumn<OrdenAudio, Integer> colSesiones;
    @FXML private TableColumn<OrdenAudio, String> colEstado;
    @FXML private TableColumn<OrdenAudio, Integer> colValor;
    @FXML private Label lblTotalSolicitudes;
    @FXML private Label lblMontoTotal;

    // Comunicación exclusiva con el repositorio
    private final AudioRepository repository = new AudioRepository(
            new OrdenAudioMySQLDAO(),
            new ArtistaMySQLDAO()
    );

    @FXML
    public void initialize() {
        // Vinculación de columnas con los getters del modelo
        colCodigo.setCellValueFactory(new PropertyValueFactory<>("codigo"));
        colTipo.setCellValueFactory(new PropertyValueFactory<>("tipo"));
        colArtista.setCellValueFactory(new PropertyValueFactory<>("artista"));
        colDescripcion.setCellValueFactory(new PropertyValueFactory<>("descripcion"));
        colSesiones.setCellValueFactory(new PropertyValueFactory<>("cantidadSesiones"));
        colEstado.setCellValueFactory(new PropertyValueFactory<>("estado"));
        colValor.setCellValueFactory(new PropertyValueFactory<>("valor"));

        tblOrdenes.setItems(repository.getOrdenes());

        // Carga inicial desde la base de datos
        try {
            repository.cargarDesdeBD();
        } catch (PersistenciaException e) {
            mostrarAlerta(Alert.AlertType.ERROR, "Error de conexión", e.getMessage());
        }

        actualizarTotales();
    }

    // Filtra la tabla en tiempo real por código o nombre del artista
    @FXML
    private void onBuscar() {
        String texto = txtBuscar.getText();
        if (texto == null || texto.trim().isEmpty()) {
            tblOrdenes.setItems(repository.getOrdenes());
        } else {
            String filtro = texto.trim().toLowerCase();
            ObservableList<OrdenAudio> filtradas = FXCollections.observableArrayList();
            ObservableList<OrdenAudio> todas = repository.getOrdenes();

            for (int i = 0; i < todas.size(); i++) {
                OrdenAudio orden = todas.get(i);
                boolean coincideCodigo = orden.getCodigo().toLowerCase().contains(filtro);
                boolean coincideArtista = orden.getArtista() != null
                        && orden.getArtista().getNombre().toLowerCase().contains(filtro);

                if (coincideCodigo || coincideArtista) {
                    filtradas.add(orden);
                }
            }
            tblOrdenes.setItems(filtradas);
        }
        actualizarTotales();
    }

    @FXML
    private void onNuevaOrden() {
        abrirFormulario(null);
    }

    @FXML
    private void onEditarOrden() {
        OrdenAudio seleccionada = tblOrdenes.getSelectionModel().getSelectedItem();
        if (seleccionada == null) {
            mostrarAlerta(Alert.AlertType.WARNING, "Selección requerida",
                    "Debe seleccionar una orden de la tabla para editar.");
            return;
        }
        // Regla R1: bloqueo de edición en órdenes finalizadas
        if (seleccionada.estaFinalizada()) {
            mostrarAlerta(Alert.AlertType.WARNING, "Operación bloqueada",
                    "Regla R1: Una orden en estado FINALIZADA no puede editarse.");
            return;
        }
        abrirFormulario(seleccionada);
    }

    @FXML
    private void onEliminarOrden() {
        OrdenAudio seleccionada = tblOrdenes.getSelectionModel().getSelectedItem();
        if (seleccionada == null) {
            mostrarAlerta(Alert.AlertType.WARNING, "Selección requerida",
                    "Debe seleccionar una orden de la tabla para eliminar.");
            return;
        }
        // Regla R1: bloqueo de eliminación en órdenes finalizadas
        if (seleccionada.estaFinalizada()) {
            mostrarAlerta(Alert.AlertType.WARNING, "Operación bloqueada",
                    "Regla R1: Una orden en estado FINALIZADA no puede eliminarse.");
            return;
        }

        // Confirmación previa antes de eliminar
        Alert confirmacion = new Alert(Alert.AlertType.CONFIRMATION);
        confirmacion.setTitle("Confirmar eliminación");
        confirmacion.setHeaderText("¿Eliminar la orden " + seleccionada.getCodigo() + "?");
        confirmacion.setContentText("Esta acción eliminará el registro de la base de datos.");

        Optional<ButtonType> respuesta = confirmacion.showAndWait();
        if (respuesta.isPresent() && respuesta.get() == ButtonType.OK) {
            try {
                repository.eliminarOrden(seleccionada);
                onBuscar();
                actualizarTotales();
            } catch (IllegalArgumentException | PersistenciaException e) {
                mostrarAlerta(Alert.AlertType.ERROR, "No se pudo eliminar", e.getMessage());
            }
        }
    }

    // Abre el formulario secundario y transfiere el repositorio y la orden
    private void abrirFormulario(OrdenAudio ordenEditar) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/FormOrdenView.fxml"));
            Parent root = loader.load();

            FormOrdenController controller = loader.getController();
            controller.initData(repository, ordenEditar);

            Scene scene = new Scene(root);
            scene.getStylesheets().add(getClass().getResource("/css/audionorte.css").toExternalForm());

            Stage stage = new Stage();
            if (ordenEditar == null) {
                stage.setTitle("AudioNorte - Nueva Orden");
            } else {
                stage.setTitle("AudioNorte - Editar Orden " + ordenEditar.getCodigo());
            }
            stage.initModality(Modality.APPLICATION_MODAL);
            stage.setScene(scene);
            stage.showAndWait();

            // Actualiza tabla y totales al regresar
            onBuscar();
            actualizarTotales();
        } catch (Exception e) {
            mostrarAlerta(Alert.AlertType.ERROR, "Error al abrir ventana",
                    "No fue posible cargar el formulario: " + e.getMessage());
        }
    }

    // Calcula y muestra los totales permanentes en la barra inferior (Variante I4)
    private void actualizarTotales() {
        ObservableList<OrdenAudio> lista = repository.getOrdenes();
        int cantidad = lista.size();
        int sumaValores = 0;

        for (int i = 0; i < lista.size(); i++) {
            sumaValores = sumaValores + lista.get(i).calcularValor();
        }

        lblTotalSolicitudes.setText("Total solicitudes: " + cantidad);
        lblMontoTotal.setText("Valor acumulado: $" + sumaValores);
    }

    private void mostrarAlerta(Alert.AlertType tipo, String titulo, String mensaje) {
        Alert alerta = new Alert(tipo);
        alerta.setTitle(titulo);
        alerta.setHeaderText(null);
        alerta.setContentText(mensaje);
        alerta.showAndWait();
    }
}