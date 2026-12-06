package cl.audionorte.dao;

import cl.audionorte.model.Artista;
import java.util.List;

public interface ArtistaDAO {

    List<Artista> obtenerTodos();

    Artista buscarPorCodigo(String codigoArtista);

    void insertar(Artista artista);
}