package cl.audionorte.repository;

import cl.audionorte.dao.ArtistaDAO;
import cl.audionorte.dao.OrdenAudioDAO;
import cl.audionorte.model.Artista;
import cl.audionorte.model.Grabacion;
import cl.audionorte.model.Mezcla;
import cl.audionorte.model.OrdenAudio;
import java.util.ArrayList;
import java.util.List;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;

public class AudioRepository {

    private final OrdenAudioDAO ordenDAO;
    private final ArtistaDAO artistaDAO;
    private final ObservableList<OrdenAudio> ordenes;
    private final ObservableList<Artista> artistas;

    // Recibimos las interfaces DAO para desacoplar la lógica de negocio de MySQL
    public AudioRepository(OrdenAudioDAO ordenDAO, ArtistaDAO artistaDAO) {
        this.ordenDAO = ordenDAO;
        this.artistaDAO = artistaDAO;
        this.ordenes = FXCollections.observableArrayList();
        this.artistas = FXCollections.observableArrayList();
    }

    public ObservableList<OrdenAudio> getOrdenes() {
        return ordenes;
    }

    public ObservableList<Artista> getArtistas() {
        return artistas;
    }

    // Sincronizamos las listas observables con los registros guardados en la base de datos
    public void cargarDesdeBD() {
        ordenes.setAll(ordenDAO.obtenerTodas());
        artistas.setAll(artistaDAO.obtenerTodos());
    }

    public void registrarOrden(OrdenAudio orden) {
        validarOrden(orden, true);
        ordenDAO.insertar(orden);
        cargarDesdeBD();
    }

    public void registrarArtista(Artista artista) {
        validarArtista(artista);
        artistaDAO.insertar(artista);
        artistas.setAll(artistaDAO.obtenerTodos());
    }

    public void actualizarOrden(OrdenAudio orden) {
        // Regla R1: si la orden ya está finalizada, no se permite modificarla
        if (orden.estaFinalizada()) {
            throw new IllegalArgumentException(
                "Regla R1: Una orden en estado FINALIZADA no puede editarse."
            );
        }
        validarOrden(orden, false);
        ordenDAO.actualizar(orden);
        cargarDesdeBD();
    }

    public void eliminarOrden(OrdenAudio orden) {
        if (orden == null) {
            throw new IllegalArgumentException("Debe seleccionar una orden para eliminar.");
        }
        // Regla R1: tampoco se permite eliminar una orden finalizada
        if (orden.estaFinalizada()) {
            throw new IllegalArgumentException(
                "Regla R1: Una orden en estado FINALIZADA no puede eliminarse."
            );
        }
        ordenDAO.eliminar(orden.getCodigo());
        ordenes.remove(orden);
    }

    // Sobrecarga de búsqueda: encuentra una orden puntual según su código
    public OrdenAudio buscar(String codigo) {
        if (codigo == null) {
            return null;
        }
        for (int i = 0; i < ordenes.size(); i++) {
            OrdenAudio actual = ordenes.get(i);
            if (actual.getCodigo().equalsIgnoreCase(codigo.trim())) {
                return actual;
            }
        }
        return null;
    }

    // Sobrecarga de búsqueda: obtiene todas las órdenes asociadas a un artista
    public List<OrdenAudio> buscar(Artista artista) {
        List<OrdenAudio> resultado = new ArrayList<>();
        if (artista == null || artista.getCodigoArtista() == null) {
            return resultado;
        }
        for (int i = 0; i < ordenes.size(); i++) {
            OrdenAudio actual = ordenes.get(i);
            if (actual.getArtista() != null
                    && actual.getArtista().getCodigoArtista().equalsIgnoreCase(artista.getCodigoArtista())) {
                resultado.add(actual);
            }
        }
        return resultado;
    }

    // Verifica que el código tenga 8 caracteres: prefijo (AUD- o ENT-) seguido de 4 números
    private boolean esCodigoValido(String codigo, String prefijo) {
        if (codigo == null) {
            return false;
        }
        String limpio = codigo.trim();
        if (limpio.length() != 8 || !limpio.startsWith(prefijo)) {
            return false;
        }
        for (int i = 4; i < 8; i++) {
            if (!Character.isDigit(limpio.charAt(i))) {
                return false;
            }
        }
        return true;
    }

    // Validamos los campos obligatorios, rangos permitidos y atributos propios según el tipo
    private void validarOrden(OrdenAudio orden, boolean esNueva) {
        if (orden == null) {
            throw new IllegalArgumentException("La orden no puede ser nula.");
        }
        if (!esCodigoValido(orden.getCodigo(), "AUD-")) {
            throw new IllegalArgumentException("El código de la orden debe tener formato AUD-0001.");
        }
        if (esNueva && buscar(orden.getCodigo()) != null) {
            throw new IllegalArgumentException("Ya existe una orden registrada con el código " + orden.getCodigo() + ".");
        }
        if (orden.getDescripcion() == null || orden.getDescripcion().trim().isEmpty()) {
            throw new IllegalArgumentException("La descripción de la orden es obligatoria.");
        }
        if (orden.getCantidadSesiones() < 1 || orden.getCantidadSesiones() > 100) {
            throw new IllegalArgumentException("La cantidad de sesiones debe estar entre 1 y 100.");
        }
        if (orden.getArtista() == null) {
            throw new IllegalArgumentException("Debe asociar un artista a la orden.");
        }

        if (orden instanceof Grabacion) {
            Grabacion g = (Grabacion) orden;
            if (g.getPistas() < 1 || g.getPistas() > 500) {
                throw new IllegalArgumentException("La cantidad de pistas debe estar entre 1 y 500.");
            }
            if (g.getFormato() == null || g.getFormato().trim().isEmpty()) {
                throw new IllegalArgumentException("Debe seleccionar el formato de grabación (mono o estéreo).");
            }
        } else if (orden instanceof Mezcla) {
            Mezcla m = (Mezcla) orden;
            if (m.getGenero() == null || m.getGenero().trim().isEmpty()) {
                throw new IllegalArgumentException("Debe seleccionar el género de mezcla (voz o instrumental).");
            }
            if (m.getEntrega() == null || m.getEntrega().trim().isEmpty()) {
                throw new IllegalArgumentException("Debe seleccionar el tipo de entrega (digital o masterizada).");
            }
        }
    }

    // Validamos el formato del código, unicidad y correo antes de registrar un nuevo artista
    private void validarArtista(Artista artista) {
        if (artista == null) {
            throw new IllegalArgumentException("Los datos del artista son obligatorios.");
        }
        if (!esCodigoValido(artista.getCodigoArtista(), "ENT-")) {
            throw new IllegalArgumentException("El código del artista debe tener formato ENT-0001.");
        }
        if (artistaDAO.buscarPorCodigo(artista.getCodigoArtista()) != null) {
            throw new IllegalArgumentException("Ya existe un artista con el código " + artista.getCodigoArtista() + ".");
        }
        if (artista.getNombre() == null || artista.getNombre().trim().isEmpty()) {
            throw new IllegalArgumentException("El nombre del artista es obligatorio.");
        }
        if (artista.getCorreo() == null || !artista.getCorreo().contains("@") || !artista.getCorreo().contains(".")) {
            throw new IllegalArgumentException("Debe ingresar un correo válido para el artista.");
        }
    }
}