package ar.edu.unlu.burako.modelo.mazo;

import ar.edu.unlu.burako.modelo.fichas.Ficha;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

public class Pozo implements Serializable {
    private static final long serialVersionUID = 1L;

    private List<Ficha> fichas;

    public Pozo(){
        this.fichas = new ArrayList<>();
    }

    //agrega una ficha al pozo (descarta)
    public void agregar(Ficha ficha){
        fichas.add(ficha);
    }

    //muestra todas las fichas del pozo
    public List<Ficha> verFichas() {
        return new ArrayList<>(fichas);
    }

    //toma todas las fichas del pozo
    public List<Ficha> tomarTodas() {
        if (estaVacio()) {
            return new ArrayList<>();
        }

        List<Ficha> fichasTomadas = new ArrayList<>(fichas);
        vaciar();
        return fichasTomadas;
    }

    public boolean estaVacio() {
        return fichas.isEmpty();
    }

    //cantidad de fichas en el pozo
    public int cantidadFichas() {
        return fichas.size();
    }

    public void vaciar() {
        fichas.clear();
    }

    @Override
    public String toString() {
        if (estaVacio()) {
            return "Pozo: vacío";
        }

        StringBuilder sb = new StringBuilder();
        sb.append(String.format("Pozo (%d fichas): ", cantidadFichas()));
        for (Ficha ficha : fichas) {
            sb.append(ficha.toString()).append(" ");
        }
        return sb.toString().trim();
    }
}
