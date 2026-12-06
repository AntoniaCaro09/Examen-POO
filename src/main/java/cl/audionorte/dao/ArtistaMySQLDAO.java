package cl.audionorte.dao;

import cl.audionorte.database.ConexionMySQL;
import cl.audionorte.model.Artista;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class ArtistaMySQLDAO implements ArtistaDAO {

    private Artista convertir(ResultSet rs) throws SQLException {
        String codigo = rs.getString("codigo_artista");
        String nombre = rs.getString("nombre");
        String correo = rs.getString("correo");
        return new Artista(codigo, nombre, correo);
    }

    @Override
    public List<Artista> obtenerTodos() {
        String sql = "SELECT codigo_artista, nombre, correo FROM artista ORDER BY codigo_artista";
        List<Artista> lista = new ArrayList<>();

        try (Connection c = ConexionMySQL.abrir();
             PreparedStatement ps = c.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                lista.add(convertir(rs));
            }
            return lista;
        } catch (SQLException e) {
            throw new PersistenciaException("No fue posible consultar los artistas.", e);
        }
    }

    @Override
    public Artista buscarPorCodigo(String codigoArtista) {
        String sql = "SELECT codigo_artista, nombre, correo FROM artista WHERE codigo_artista = ?";

        try (Connection c = ConexionMySQL.abrir();
             PreparedStatement ps = c.prepareStatement(sql)) {

            ps.setString(1, codigoArtista);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return convertir(rs);
                }
                return null;
            }
        } catch (SQLException e) {
            throw new PersistenciaException("No fue posible buscar el artista en MySQL.", e);
        }
    }

    @Override
    public void insertar(Artista artista) {
        String sql = "INSERT INTO artista (codigo_artista, nombre, correo) VALUES (?, ?, ?)";

        try (Connection c = ConexionMySQL.abrir();
             PreparedStatement ps = c.prepareStatement(sql)) {

            ps.setString(1, artista.getCodigoArtista());
            ps.setString(2, artista.getNombre());
            ps.setString(3, artista.getCorreo());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new PersistenciaException("No fue posible registrar el artista (revise código o correo duplicado).", e);
        }
    }
}