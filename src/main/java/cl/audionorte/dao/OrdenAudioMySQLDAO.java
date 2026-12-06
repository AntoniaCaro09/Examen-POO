package cl.audionorte.dao;

import cl.audionorte.database.ConexionMySQL;
import cl.audionorte.model.Artista;
import cl.audionorte.model.Grabacion;
import cl.audionorte.model.Mezcla;
import cl.audionorte.model.OrdenAudio;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/** DAO JDBC: la vista desconoce cómo se almacenan las órdenes en MySQL. */
public class OrdenAudioMySQLDAO implements OrdenAudioDAO {

    /** Reconstruye la subclase exacta (Grabacion o Mezcla) desde el registro relacional. */
    private OrdenAudio convertir(ResultSet rs) throws SQLException {
        Artista artista = new Artista(
                rs.getString("codigo_artista"),
                rs.getString("nombre_artista"),
                rs.getString("correo_artista")
        );

        String codigo = rs.getString("codigo_orden");
        String tipo = rs.getString("tipo_orden");
        String descripcion = rs.getString("descripcion");
        int sesiones = rs.getInt("cantidad_sesiones");
        String estado = rs.getString("estado");

        if ("GRABACION".equalsIgnoreCase(tipo)) {
            int pistas = rs.getInt("pistas");
            String formato = rs.getString("formato");
            return new Grabacion(codigo, descripcion, sesiones, estado, artista, pistas, formato);
        } else if ("MEZCLA".equalsIgnoreCase(tipo)) {
            String genero = rs.getString("genero");
            String entrega = rs.getString("entrega");
            return new Mezcla(codigo, descripcion, sesiones, estado, artista, genero, entrega);
        } else {
            throw new PersistenciaException("Tipo de orden desconocido en la base de datos: " + tipo);
        }
    }

    @Override
    public List<OrdenAudio> obtenerTodas() {
        String sql = "SELECT o.codigo_orden, o.tipo_orden, o.descripcion, o.cantidad_sesiones, o.estado, "
                + "a.codigo_artista, a.nombre AS nombre_artista, a.correo AS correo_artista, "
                + "g.pistas, g.formato, "
                + "m.genero, m.entrega "
                + "FROM orden_audio o "
                + "JOIN artista a ON o.codigo_artista = a.codigo_artista "
                + "LEFT JOIN grabacion g ON o.codigo_orden = g.codigo_orden "
                + "LEFT JOIN mezcla m ON o.codigo_orden = m.codigo_orden "
                + "ORDER BY o.codigo_orden";

        List<OrdenAudio> lista = new ArrayList<>();

        try (Connection c = ConexionMySQL.abrir();
             PreparedStatement ps = c.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                lista.add(convertir(rs));
            }
            return lista;
        } catch (SQLException e) {
            throw new PersistenciaException("No fue posible consultar las órdenes de audio.", e);
        }
    }

    @Override
    public OrdenAudio buscarPorCodigo(String codigoOrden) {
        String sql = "SELECT o.codigo_orden, o.tipo_orden, o.descripcion, o.cantidad_sesiones, o.estado, "
                + "a.codigo_artista, a.nombre AS nombre_artista, a.correo AS correo_artista, "
                + "g.pistas, g.formato, "
                + "m.genero, m.entrega "
                + "FROM orden_audio o "
                + "JOIN artista a ON o.codigo_artista = a.codigo_artista "
                + "LEFT JOIN grabacion g ON o.codigo_orden = g.codigo_orden "
                + "LEFT JOIN mezcla m ON o.codigo_orden = m.codigo_orden "
                + "WHERE o.codigo_orden = ?";

        try (Connection c = ConexionMySQL.abrir();
             PreparedStatement ps = c.prepareStatement(sql)) {

            ps.setString(1, codigoOrden);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return convertir(rs);
                }
                return null;
            }
        } catch (SQLException e) {
            throw new PersistenciaException("No fue posible buscar la orden en MySQL.", e);
        }
    }

    @Override
    public void insertar(OrdenAudio orden) {
        String sqlBase = "INSERT INTO orden_audio (codigo_orden, tipo_orden, descripcion, cantidad_sesiones, estado, codigo_artista) "
                + "VALUES (?, ?, ?, ?, ?, ?)";

        try (Connection c = ConexionMySQL.abrir()) {
            c.setAutoCommit(false);

            try (PreparedStatement psBase = c.prepareStatement(sqlBase)) {
                psBase.setString(1, orden.getCodigo());
                if (orden instanceof Grabacion) {
                    psBase.setString(2, "GRABACION");
                } else {
                    psBase.setString(2, "MEZCLA");
                }
                psBase.setString(3, orden.getDescripcion());
                psBase.setInt(4, orden.getCantidadSesiones());
                psBase.setString(5, orden.getEstado());
                psBase.setString(6, orden.getArtista().getCodigoArtista());
                psBase.executeUpdate();

                if (orden instanceof Grabacion) {
                    Grabacion g = (Grabacion) orden;
                    String sqlGrab = "INSERT INTO grabacion (codigo_orden, pistas, formato) VALUES (?, ?, ?)";
                    try (PreparedStatement psSub = c.prepareStatement(sqlGrab)) {
                        psSub.setString(1, g.getCodigo());
                        psSub.setInt(2, g.getPistas());
                        psSub.setString(3, g.getFormato());
                        psSub.executeUpdate();
                    }
                } else if (orden instanceof Mezcla) {
                    Mezcla m = (Mezcla) orden;
                    String sqlMez = "INSERT INTO mezcla (codigo_orden, genero, entrega) VALUES (?, ?, ?)";
                    try (PreparedStatement psSub = c.prepareStatement(sqlMez)) {
                        psSub.setString(1, m.getCodigo());
                        psSub.setString(2, m.getGenero());
                        psSub.setString(3, m.getEntrega());
                        psSub.executeUpdate();
                    }
                }

                c.commit();
            } catch (SQLException ex) {
                c.rollback();
                throw ex;
            }
        } catch (SQLException e) {
            throw new PersistenciaException("No fue posible registrar la orden (revise el código único).", e);
        }
    }

    @Override
    public void actualizar(OrdenAudio orden) {
        String sqlBase = "UPDATE orden_audio SET descripcion = ?, cantidad_sesiones = ?, estado = ?, codigo_artista = ? "
                + "WHERE codigo_orden = ?";

        try (Connection c = ConexionMySQL.abrir()) {
            c.setAutoCommit(false);

            try (PreparedStatement psBase = c.prepareStatement(sqlBase)) {
                psBase.setString(1, orden.getDescripcion());
                psBase.setInt(2, orden.getCantidadSesiones());
                psBase.setString(3, orden.getEstado());
                psBase.setString(4, orden.getArtista().getCodigoArtista());
                psBase.setString(5, orden.getCodigo());

                if (psBase.executeUpdate() == 0) {
                    throw new PersistenciaException("No existe la orden que desea editar.");
                }

                if (orden instanceof Grabacion) {
                    Grabacion g = (Grabacion) orden;
                    String sqlGrab = "UPDATE grabacion SET pistas = ?, formato = ? WHERE codigo_orden = ?";
                    try (PreparedStatement psSub = c.prepareStatement(sqlGrab)) {
                        psSub.setInt(1, g.getPistas());
                        psSub.setString(2, g.getFormato());
                        psSub.setString(3, g.getCodigo());
                        psSub.executeUpdate();
                    }
                } else if (orden instanceof Mezcla) {
                    Mezcla m = (Mezcla) orden;
                    String sqlMez = "UPDATE mezcla SET genero = ?, entrega = ? WHERE codigo_orden = ?";
                    try (PreparedStatement psSub = c.prepareStatement(sqlMez)) {
                        psSub.setString(1, m.getGenero());
                        psSub.setString(2, m.getEntrega());
                        psSub.setString(3, m.getCodigo());
                        psSub.executeUpdate();
                    }
                }

                c.commit();
            } catch (SQLException ex) {
                c.rollback();
                throw ex;
            }
        } catch (SQLException e) {
            throw new PersistenciaException("No fue posible actualizar la orden de audio.", e);
        }
    }

    @Override
    public void eliminar(String codigoOrden) {
        String sql = "DELETE FROM orden_audio WHERE codigo_orden = ?";

        try (Connection c = ConexionMySQL.abrir();
             PreparedStatement ps = c.prepareStatement(sql)) {

            ps.setString(1, codigoOrden);
            if (ps.executeUpdate() == 0) {
                throw new PersistenciaException("No existe la orden que desea eliminar.");
            }
        } catch (SQLException e) {
            throw new PersistenciaException("No fue posible eliminar la orden de audio.", e);
        }
    }
}