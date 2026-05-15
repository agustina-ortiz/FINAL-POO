package ar.edu.unlu.burako.modelo.partida;

public enum EstadoPartida {
    ESPERANDO_JUGADORES("Esperando jugadores..."),
    EN_CURSO("En curso"),
    FINALIZADA("Finalizada"),
    PAUSADA("Pausada");

    private final String descripcion;

    EstadoPartida(String descripcion){
        this.descripcion = descripcion;
    }

    public String getDescripcion() {
        return descripcion;
    }

    @Override
    public String toString(){
        return descripcion;
    }
}
