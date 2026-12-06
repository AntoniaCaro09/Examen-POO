package cl.audionorte.model;

public class EstadoOrden {
    public static final String PENDIENTE = "PENDIENTE";
    public static final String EN_PROCESO = "EN_PROCESO";
    public static final String FINALIZADA = "FINALIZADA";

    public static String siguiente(String estadoActual) {
        if (PENDIENTE.equals(estadoActual)) {
            return EN_PROCESO;
        } else if (EN_PROCESO.equals(estadoActual)) {
            return FINALIZADA;
        } else {
            throw new IllegalArgumentException(
                "La orden ya está Finalizada. No puede avanzar ni modificarse (R1)."
            );
        }
    }
}