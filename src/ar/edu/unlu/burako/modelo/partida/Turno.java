package ar.edu.unlu.burako.modelo.partida;

import java.io.Serializable;
import ar.edu.unlu.burako.modelo.jugador.Jugador;

// representa un turno de un jugador en la partida.
// Controla las acciones que puede realizar durante su turno

public class Turno implements Serializable {
    private static final long serialVersionUID = 1L;

    private Jugador jugador;
    private boolean levantoFicha;
    private boolean descarto;
    private boolean tomoMuertoEnEsteTurno;

    public Turno (Jugador jugador){
        this.jugador = jugador;
        this.levantoFicha = false;
        this.descarto = false;
        this.tomoMuertoEnEsteTurno = false;
    }

    public Jugador getJugador() {
        return jugador;
    }

    public boolean yaLevantoFicha(){
        return levantoFicha;
    }

    public boolean yaDescarto() {
        return descarto;
    }

    public void marcarLevanto() {
        this.levantoFicha = true;
    }

    public void marcarDescarto() {
        this.descarto = true;
    }

    public void marcarTomoMuerto() {
        this.tomoMuertoEnEsteTurno = true;
    }

    public boolean tomoMuertoEnEsteTurno() {
        return tomoMuertoEnEsteTurno;
    }

    //turno completo: levantó y descartó
    public boolean estaCompleto() {
        return levantoFicha && descarto;
    }

    public boolean puedeLevantar() {
        return !levantoFicha;
    }

    public boolean puedeDescartar() {
        return levantoFicha && !descarto;
    }

    public boolean puedeBajarCombinacion() {
        //puede bajar combinaciones en cualquier momento después de levantar
        return levantoFicha;
    }

    public boolean puedeApoyarFicha() {
        //puede apoyar fichas en cualquier momento después de levantar
        return levantoFicha;
    }

    @Override
    public String toString() {
        return String.format("Turno de %s | Levantó: %s | Descartó: %s",
                jugador.getNombre(),
                levantoFicha ? "Sí" : "No",
                descarto ? "Sí" : "No");
    }
}
