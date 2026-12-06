package cl.audionorte.dao;

import cl.audionorte.model.OrdenAudio;
import java.util.List;

public interface OrdenAudioDAO {

    List<OrdenAudio> obtenerTodas();

    OrdenAudio buscarPorCodigo(String codigoOrden);

    void insertar(OrdenAudio orden);

    void actualizar(OrdenAudio orden);

    void eliminar(String codigoOrden);
}