package ar.edu.unlu.burako.modelo.eventos;

public enum TipoEvento {
    PARTIDA_INICIADA("Partida iniciada"),
    TURNO_CAMBIADO("Cambió el turno"),
    FICHA_LEVANTADA("Ficha levantada"),
    POZO_TOMADO("Pozo tomado"),
    COMBINACION_BAJADA("Combinación bajada"),
    FICHA_APOYADA("Ficha apoyada"),
    FICHA_DESCARTADA("Ficha descartada"),
    MUERTO_TOMADO("Muerto tomado"),
    PARTIDA_FINALIZADA("Partida finalizada");

    private final String descripcion;

    TipoEvento(String descripcion) {
        this.descripcion = descripcion;
    }

    public String getDescripcion() {
        return descripcion;
    }

    @Override
    public String toString() {
        return descripcion;
    }
}
