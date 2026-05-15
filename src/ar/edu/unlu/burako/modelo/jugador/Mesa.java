package ar.edu.unlu.burako.modelo.jugador;

import ar.edu.unlu.burako.modelo.combinaciones.Combinacion;
import ar.edu.unlu.burako.modelo.fichas.Ficha;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

public class Mesa implements Serializable {
    private static final long serialVersionUID = 1L;

    private List<Combinacion> combinaciones;

    public Mesa(){
        this.combinaciones = new ArrayList<>();
    }

    //agregar una combinacion a la mesa
    public void agregarCombinacion(Combinacion combinacion) {
        if (!combinacion.esValida()) {
            throw new IllegalArgumentException("La combinación no es válida");
        }
        combinaciones.add(combinacion);
    }

    //obtener las combinaciones del jugador en la mesa
    public List<Combinacion> getCombinaciones() {
        return new ArrayList<>(combinaciones);
    }

    //obtener una combinacion por su indice
    public Combinacion obtenerCombinacion(int indice) {
        if (indice < 0 || indice >= combinaciones.size()) {
            throw new IndexOutOfBoundsException("Índice de combinación inválido");
        }
        return combinaciones.get(indice);
    }

    //agregar ficha en una combinacion existente (propia) de la mesa
    public boolean agregarFichaACombinacion(int indiceCombinacion, Ficha ficha) {
        if (indiceCombinacion < 0 || indiceCombinacion >= combinaciones.size()) {
            return false;
        }
        Combinacion combinacion = combinaciones.get(indiceCombinacion);
        return combinacion.agregarFicha(ficha);
    }

    //cantidad de combinaciones de la mesa (del jugador)
    public int cantidadCombinaciones() {
        return combinaciones.size();
    }

    public boolean estaVacia() {
        return combinaciones.isEmpty();
    }

    //calcula el total de puntos de todas las combinaciones en la mesa
    public int calcularPuntosTotales() {
        int puntos = 0;
        for (Combinacion combinacion : combinaciones) {
            puntos += combinacion.getPuntos();
        }
        return puntos;
    }

    //vacia la mesa
    public void vaciar() {
        combinaciones.clear();
    }

    @Override
    public String toString() {
        if (estaVacia()) {
            return "Mesa: vacía (sin combinaciones)";
        }

        StringBuilder sb = new StringBuilder();
        sb.append("Mesa (").append(cantidadCombinaciones()).append(" combinaciones, ")
                .append(calcularPuntosTotales()).append(" puntos):\n");

        for (int i = 0; i < combinaciones.size(); i++) {
            sb.append("  ").append(i).append(": ").append(combinaciones.get(i).toString()).append("\n");
        }

        return sb.toString().trim();
    }
}
