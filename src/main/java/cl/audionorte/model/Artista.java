package cl.audionorte.model;

public class Artista {
    private String codigoArtista;
    private String nombre;
    private String correo;

    public Artista(String codigoArtista, String nombre, String correo) {
        this.codigoArtista = codigoArtista;
        this.nombre = nombre;
        this.correo = correo;
    }

    public String getCodigoArtista() {
        return codigoArtista;
    }

    public void setCodigoArtista(String codigoArtista) {
        this.codigoArtista = codigoArtista;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public String getCorreo() {
        return correo;
    }

    public void setCorreo(String correo) {
        this.correo = correo;
    }

    @Override
    public String toString() {
        return codigoArtista + " - " + nombre;
    }
}