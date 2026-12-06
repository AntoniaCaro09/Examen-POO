package cl.audionorte.model;

public abstract class OrdenAudio implements Resumible {
    private String codigo;
    private String descripcion;
    private int cantidadSesiones;
    private String estado;
    private Artista artista;

    public OrdenAudio(String codigo, String descripcion, int cantidadSesiones, String estado, Artista artista) {
        this.codigo = codigo;
        this.descripcion = descripcion;
        this.cantidadSesiones = cantidadSesiones;
        if (estado != null && !estado.isEmpty()) {
            this.estado = estado;
        } else {
            this.estado = EstadoOrden.PENDIENTE;
        }
        this.artista = artista;
    }

    public abstract int calcularValor();
    // Permite que PropertyValueFactory obtenga el cálculo polimórfico en la tabla
    public int getValor() {
        return calcularValor();
    }

    public abstract String getTipo();

    public void avanzarEstado() {
        this.estado = EstadoOrden.siguiente(this.estado);
    }

    public boolean estaFinalizada() {
        return EstadoOrden.FINALIZADA.equals(this.estado);
    }

    public String getCodigo() {
        return codigo;
    }

    public void setCodigo(String codigo) {
        this.codigo = codigo;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public void setDescripcion(String descripcion) {
        this.descripcion = descripcion;
    }

    public int getCantidadSesiones() {
        return cantidadSesiones;
    }

    public void setCantidadSesiones(int cantidadSesiones) {
        this.cantidadSesiones = cantidadSesiones;
    }

    public String getEstado() {
        return estado;
    }

    public void setEstado(String estado) {
        this.estado = estado;
    }

    public Artista getArtista() {
        return artista;
    }

    public void setArtista(Artista artista) {
        this.artista = artista;
    }
}