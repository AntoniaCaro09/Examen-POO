package cl.audionorte.model;

public class Mezcla extends OrdenAudio {
    private String genero;
    private String entrega;

    public Mezcla(String codigo, String descripcion, int cantidadSesiones, String estado,
                  Artista artista, String genero, String entrega) {
        super(codigo, descripcion, cantidadSesiones, estado, artista);
        this.genero = genero;
        this.entrega = entrega;
    }

    @Override
    public int calcularValor() {
        int tarifaGenero = 2000;
        if ("instrumental".equalsIgnoreCase(genero)) {
            tarifaGenero = 3500;
        }

        int recargoEntrega = 0;
        if ("masterizada".equalsIgnoreCase(entrega)) {
            recargoEntrega = 500;
        }

        return getCantidadSesiones() * (tarifaGenero + recargoEntrega);
    }

    @Override
    public String getTipo() {
        return "Mezcla";
    }

    @Override
    public String obtenerResumen() {
        return getCodigo() + " [Mezcla] - Género: " + genero + ", entrega " + entrega + ", "
                + getCantidadSesiones() + " sesiones | Total: $" + calcularValor();
    }

    public String getGenero() {
        return genero;
    }

    public void setGenero(String genero) {
        this.genero = genero;
    }

    public String getEntrega() {
        return entrega;
    }

    public void setEntrega(String entrega) {
        this.entrega = entrega;
    }
}