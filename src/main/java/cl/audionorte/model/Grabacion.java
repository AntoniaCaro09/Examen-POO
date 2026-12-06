package cl.audionorte.model;

public class Grabacion extends OrdenAudio {
    private int pistas;
    private String formato;

    public Grabacion(String codigo, String descripcion, int cantidadSesiones, String estado,
                     Artista artista, int pistas, String formato) {
        super(codigo, descripcion, cantidadSesiones, estado, artista);
        this.pistas = pistas;
        this.formato = formato;
    }

    @Override
    public int calcularValor() {
        int tarifa = 50;
        if ("estéreo".equalsIgnoreCase(formato) || "estereo".equalsIgnoreCase(formato)) {
            tarifa = 150;
        }
        return getCantidadSesiones() * pistas * tarifa;
    }

    @Override
    public String getTipo() {
        return "Grabación";
    }

    @Override
    public String obtenerResumen() {
        return getCodigo() + " [Grabación] - " + pistas + " pistas (" + formato + "), "
                + getCantidadSesiones() + " sesiones | Total: $" + calcularValor();
    }

    public int getPistas() {
        return pistas;
    }

    public void setPistas(int pistas) {
        this.pistas = pistas;
    }

    public String getFormato() {
        return formato;
    }

    public void setFormato(String formato) {
        this.formato = formato;
    }
}