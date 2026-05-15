package ar.edu.unlu.burako.modelo.jugador;

import ar.edu.unlu.burako.modelo.fichas.Ficha;
import ar.edu.unlu.burako.modelo.mazo.Muerto;

import java.io.Serializable;
import java.util.List;

public class Jugador implements Serializable {
    private static final long serialVersionUID = 1L;

    private String nombre;
    private Mano mano;
    private Mesa mesa;
    private Muerto muerto;
    private boolean tomoMuerto;
    private int puntos;

    public Jugador(String nombre){
        if (nombre == null || nombre.trim().isEmpty()) {
            throw new IllegalArgumentException("El nombre no puede estar vacío");
        }
        this.nombre = nombre;
        this.mano = new Mano();
        this.mesa = new Mesa();
        this.muerto = new Muerto();
        this.tomoMuerto = false;
        this.puntos = 0;
    }

    public String getNombre() {
        return nombre;
    }

    public Mano getMano() {
        return mano;
    }

    public Mesa getMesa() {
        return mesa;
    }

    public Muerto getMuerto() {
        return muerto;
    }

    public boolean tomoMuerto() {
        return tomoMuerto;
    }

    public int getPuntos() {
        return puntos;
    }

    //jugador toma una ficha y la agrega a su mano
    public void tomarFicha(Ficha ficha){
        mano.agregarFicha(ficha);
    }

    //toma multiples fichas y las agrega a su mano
    public void tomarFichas(List<Ficha> fichas){
        mano.agregarFichas(fichas);
    }

    //jugador descarta una ficha de su mano. devuelve la ficha descartada.
    public Ficha descartarFicha(int posicion){
        return mano.removerFicha(posicion);
    }

    //toma el muerto y agrega las fichas de este a su mano
    public void tomarMuerto() {
        if (tomoMuerto) {
            throw new IllegalStateException("El jugador ya tomó su muerto");
        }

        List<Ficha> fichasMuerto = muerto.tomar();
        mano.agregarFichas(fichasMuerto);
        tomoMuerto = true;
    }

    public boolean puedeTerminar() {
        return tomoMuerto && mano.estaVacia();
    }

    public void agregarPuntos(int puntos) {
        this.puntos += puntos;
    }

    // reinicia el jugador para una nueva partida (mantiene nombre y puntos totales)
    public void reiniciar() {
        mano.vaciar();
        mesa.vaciar();
        muerto.reiniciar();
        tomoMuerto = false;
    }

    @Override
    public String toString() {
        return String.format("Jugador: %s | Puntos: %d | Fichas en mano: %d | Tomó muerto: %s",
                nombre, puntos, mano.cantidadFichas(), tomoMuerto ? "Sí" : "No");
    }

    // estado del jugador
    public String toStringDetallado() {
        StringBuilder sb = new StringBuilder();
        sb.append("=== ").append(nombre).append(" ===\n");
        sb.append("Puntos totales: ").append(puntos).append("\n");
        sb.append("Tomó muerto: ").append(tomoMuerto ? "Sí" : "No").append("\n");
        sb.append("\n").append(mano.toString()).append("\n");
        sb.append("\n").append(mesa.toString());
        return sb.toString();
    }
}
