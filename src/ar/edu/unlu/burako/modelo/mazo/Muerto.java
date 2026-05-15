package ar.edu.unlu.burako.modelo.mazo;

import ar.edu.unlu.burako.modelo.fichas.Ficha;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

public class Muerto implements Serializable {
    private static final long serialVersionUID = 1L;

    private List<Ficha> fichas;
    private boolean fueTomado;

    public Muerto(){
        this.fichas = new ArrayList<>();
        this.fueTomado = false;
    }

    //establece las fichas del muerto (11) al inicio del juego
    public void establecerFichas(List<Ficha> fichas) {
        if (fichas == null || fichas.size() != 11) {
            throw new IllegalArgumentException("El muerto debe tener exactamente 11 fichas");
        }
        if (fueTomado) {
            throw new IllegalStateException("El muerto ya fue tomado");
        }
        this.fichas = new ArrayList<>(fichas);
    }

    public List<Ficha> tomar(){
        if (fueTomado) {
            throw new IllegalStateException("El muerto ya fue tomado");
        }
        fueTomado = true;
        List<Ficha> fichasTomadas = new ArrayList<>(fichas);
        fichas.clear();
        return fichasTomadas;
    }

    public boolean fueTomado() {
        return fueTomado;
    }

    public boolean estaDisponible() {
        return !fueTomado && !fichas.isEmpty();
    }

    public int cantidadFichas() {
        return fichas.size();
    }

    public void reiniciar() {
        fichas.clear();
        fueTomado = false;
    }

    public String toString() {
        if (fueTomado) {
            return "Muerto: Ya fue tomado";
        }
        return String.format("Muerto: %d fichas disponibles", cantidadFichas());
    }
}
