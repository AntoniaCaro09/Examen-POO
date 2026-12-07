package cl.audionorte.controller;

import cl.audionorte.dao.PersistenciaException;
import cl.audionorte.model.Artista;
import cl.audionorte.model.EstadoOrden;
import cl.audionorte.model.Grabacion;
import cl.audionorte.model.Mezcla;
import cl.audionorte.model.OrdenAudio;
import cl.audionorte.repository.AudioRepository;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

public class FormOrdenController {

    @FXML private Label lblTituloFormulario;
    @FXML private TextField txtCodigo;
    @FXML private TextField txtDescripcion;
    @FXML private TextField txtSesiones;
    @FXML private ComboBox<String> cmbEstado;
    @FXML private ComboBox<String> cmbTipo;

    @FXML private CheckBox chkNuevoArtista;
    @FXML private ComboBox<Artista> cmbArtista;
    @FXML private TextField txtCodigoArtista;
    @FXML private TextField txtNombreArtista;
    @FXML private TextField txtCorreoArtista;

    @FXML private VBox panelGrabacion;
    @FXML private TextField txtPistas;
    @FXML private ComboBox<String> cmbFormato;

    @FXML private VBox panelMezcla;
    @FXML private ComboBox<String> cmbGenero;
    @FXML private ComboBox<String> cmbEntrega;

    @FXML private Label lblMensajeError;

    private AudioRepository repository;
    private OrdenAudio ordenEnEdicion;

    @FXML
    public void initialize() {
        // Opciones fijas de los selectores
        cmbTipo.getItems().addAll("Grabación", "Mezcla");
        cmbTipo.setValue("Grabación");

        cmbFormato.getItems().addAll("mono", "estéreo");
        cmbFormato.setValue("mono");

        cmbGenero.getItems().addAll("voz", "instrumental");
        cmbGenero.setValue("voz");

        cmbEntrega.getItems().addAll("digital", "masterizada");
        cmbEntrega.setValue("digital");

        actualizarCamposPorTipo();
        actualizarCamposArtista();
    }

    // Recibe el repositorio y la orden desde MainController para crear o editar
    public void initData(AudioRepository repository, OrdenAudio ordenEnEdicion) {
        this.repository = repository;
        this.ordenEnEdicion = ordenEnEdicion;

        cmbArtista.setItems(repository.getArtistas());

        if (ordenEnEdicion == null) {
            lblTituloFormulario.setText("Nueva Orden de Producción");
            cmbEstado.getItems().add(EstadoOrden.PENDIENTE);
            cmbEstado.setValue(EstadoOrden.PENDIENTE);
            cmbEstado.setDisable(true);
            if (!cmbArtista.getItems().isEmpty()) {
                cmbArtista.setValue(cmbArtista.getItems().get(0));
            }
        } else {
            cargarDatosParaEdicion();
        }
    }

    // Precarga los datos de la orden seleccionada y bloquea el código
    private void cargarDatosParaEdicion() {
        lblTituloFormulario.setText("Editar Orden " + ordenEnEdicion.getCodigo());
        txtCodigo.setText(ordenEnEdicion.getCodigo());
        txtCodigo.setDisable(true);

        txtDescripcion.setText(ordenEnEdicion.getDescripcion());
        txtSesiones.setText(String.valueOf(ordenEnEdicion.getCantidadSesiones()));

        // Regla R1: solo permite mantener el estado actual o avanzar al siguiente
        String estadoActual = ordenEnEdicion.getEstado();
        cmbEstado.getItems().add(estadoActual);
        if (!EstadoOrden.FINALIZADA.equals(estadoActual)) {
            cmbEstado.getItems().add(EstadoOrden.siguiente(estadoActual));
        }
        cmbEstado.setValue(estadoActual);

        // Selecciona el artista asociado en la lista
        ObservableList<Artista> listaArtistas = cmbArtista.getItems();
        for (int i = 0; i < listaArtistas.size(); i++) {
            Artista actual = listaArtistas.get(i);
            if (actual.getCodigoArtista().equals(ordenEnEdicion.getArtista().getCodigoArtista())) {
                cmbArtista.setValue(actual);
                break;
            }
        }

        // Precarga los atributos propios según el tipo de orden
        if (ordenEnEdicion instanceof Grabacion) {
            Grabacion g = (Grabacion) ordenEnEdicion;
            cmbTipo.setValue("Grabación");
            txtPistas.setText(String.valueOf(g.getPistas()));
            cmbFormato.setValue(g.getFormato());
        } else if (ordenEnEdicion instanceof Mezcla) {
            Mezcla m = (Mezcla) ordenEnEdicion;
            cmbTipo.setValue("Mezcla");
            cmbGenero.setValue(m.getGenero());
            cmbEntrega.setValue(m.getEntrega());
        }

        cmbTipo.setDisable(true);
        actualizarCamposPorTipo();
    }

    @FXML
    private void onTipoCambiado() {
        actualizarCamposPorTipo();
    }

    // Habilita únicamente el bloque correspondiente al tipo de orden elegido
    private void actualizarCamposPorTipo() {
        boolean esGrabacion = "Grabación".equals(cmbTipo.getValue());
        panelGrabacion.setDisable(!esGrabacion);
        panelMezcla.setDisable(esGrabacion);
    }

    @FXML
    private void onAlternarNuevoArtista() {
        actualizarCamposArtista();
    }

    // Alterna entre elegir un artista existente o ingresar uno nuevo
    private void actualizarCamposArtista() {
        boolean crearNuevo = chkNuevoArtista.isSelected();
        cmbArtista.setDisable(crearNuevo);
        txtCodigoArtista.setDisable(!crearNuevo);
        txtNombreArtista.setDisable(!crearNuevo);
        txtCorreoArtista.setDisable(!crearNuevo);
    }

    @FXML
    private void onGuardar() {
        lblMensajeError.setText("");

        try {
            String codigo = txtCodigo.getText().trim().toUpperCase();
            String descripcion = txtDescripcion.getText().trim();
            String estado = cmbEstado.getValue();

            int sesiones = Integer.parseInt(txtSesiones.getText().trim());

            // Obtiene el artista existente o registra uno nuevo
            Artista artistaSeleccionado;
            if (chkNuevoArtista.isSelected()) {
                Artista nuevo = new Artista(
                        txtCodigoArtista.getText().trim().toUpperCase(),
                        txtNombreArtista.getText().trim(),
                        txtCorreoArtista.getText().trim()
                );
                repository.registrarArtista(nuevo);
                artistaSeleccionado = nuevo;
            } else {
                artistaSeleccionado = cmbArtista.getValue();
            }

            // Construye la subclase activa ignorando los campos deshabilitados
            OrdenAudio ordenProcesada;
            if ("Grabación".equals(cmbTipo.getValue())) {
                int pistas = Integer.parseInt(txtPistas.getText().trim());
                String formato = cmbFormato.getValue();
                ordenProcesada = new Grabacion(
                        codigo, descripcion, sesiones, estado, artistaSeleccionado, pistas, formato
                );
            } else {
                String genero = cmbGenero.getValue();
                String entrega = cmbEntrega.getValue();
                ordenProcesada = new Mezcla(
                        codigo, descripcion, sesiones, estado, artistaSeleccionado, genero, entrega
                );
            }

            if (ordenEnEdicion == null) {
                repository.registrarOrden(ordenProcesada);
            } else {
                repository.actualizarOrden(ordenProcesada);
            }

            cerrarVentana();

        } catch (NumberFormatException e) {
            lblMensajeError.setText("Sesiones y pistas deben ser números enteros válidos.");
        } catch (IllegalArgumentException e) {
            lblMensajeError.setText(e.getMessage());
        } catch (PersistenciaException e) {
            Alert alerta = new Alert(Alert.AlertType.ERROR);
            alerta.setTitle("Error de base de datos");
            alerta.setHeaderText(null);
            alerta.setContentText(e.getMessage());
            alerta.showAndWait();
        }
    }

    @FXML
    private void onCancelar() {
        cerrarVentana();
    }

    private void cerrarVentana() {
        Stage stage = (Stage) txtCodigo.getScene().getWindow();
        stage.close();
    }
}