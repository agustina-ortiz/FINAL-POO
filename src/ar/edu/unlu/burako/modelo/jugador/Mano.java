package ar.edu.unlu.burako.modelo.jugador;

import ar.edu.unlu.burako.modelo.fichas.Ficha;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

public class Mano implements Serializable {
    private static final long serialVersionUID = 1L;

    private List<Ficha> fichas;

    public Mano(){
        this.fichas = new ArrayList<>();
    }

    public void agregarFicha(Ficha ficha){
        fichas.add(ficha);
    }
    public void agregarFichas(List<Ficha> fichas){
        this.fichas.addAll(fichas);
    }

    //remover ficha por su posicion
    public Ficha removerFicha(int posicion){
        if (posicion < 0 || posicion >= fichas.size()) {
            throw new IndexOutOfBoundsException("Posición inválida");
        }
        return fichas.remove(posicion);
    }

    // remover una ficha específica de la mano
    public boolean removerFicha(Ficha ficha) {
        return fichas.remove(ficha);
    }
    // remover múltiples fichas de la mano, de a una por vez
    // (removeAll eliminaría duplicados; con doble mazo puede haber dos fichas iguales)
    public void removerFichas(List<Ficha> fichasARemover) {
        for (Ficha ficha : fichasARemover) {
            fichas.remove(ficha);
        }
    }

    public Ficha obtenerFicha(int posicion) {
        if (posicion < 0 || posicion >= fichas.size()) {
            throw new IndexOutOfBoundsException("Posición inválida");
        }
        return fichas.get(posicion);
    }

    public List<Ficha> getFichas() {
        return new ArrayList<>(fichas);
    }

    public int cantidadFichas() {
        return fichas.size();
    }

    public boolean estaVacia() {
        return fichas.isEmpty();
    }

    public void vaciar() {
        fichas.clear();
    }

    @Override
    public String toString() {
        if (estaVacia()) {
            return "Mano: vacía";
        }

        StringBuilder sb = new StringBuilder();
        sb.append("Mano (").append(cantidadFichas()).append(" fichas):\n");
        for (int i = 0; i < fichas.size(); i++) {
            sb.append("  ").append(i).append(": ").append(fichas.get(i).toString()).append("\n");
        }
        return sb.toString().trim();
    }
}
