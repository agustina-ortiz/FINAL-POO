package ar.edu.unlu.burako.modelo.mazo;

import ar.edu.unlu.burako.modelo.fichas.Color;
import ar.edu.unlu.burako.modelo.fichas.Ficha;
import ar.edu.unlu.burako.modelo.fichas.Valor;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

//2 mazos de 52 fichas c/u y 2 comodines = 106 fichas en total
public class Mazo implements Serializable {
    private static final long serialVersionUID = 1L;

    private List<Ficha> fichas;

    //constructor para crear mazo completo
    public Mazo(){
        this.fichas = new ArrayList<>();
        inicializarMazo();
    }

    private void inicializarMazo(){
        // primer mazo
        for (Color color : Color.values()){
            for (Valor valor : Valor.values()){
                fichas.add(new Ficha(color, valor));
            }
        }

        //segundo mazo
        for (Color color : Color.values()) {
            for (Valor valor : Valor.values()) {
                fichas.add(new Ficha(color, valor));
            }
        }

        //comodines
        fichas.add(new Ficha());
        fichas.add(new Ficha());
    }

    public void mezclar(){
        Collections.shuffle(fichas);
    }

    public Ficha tomarFicha(){
        if (estaVacio()){
            return null;
        }
        return fichas.remove(0);
    }

    public List<Ficha> repartir(int cantidad) {
        if (cantidad > fichas.size()) {
            throw new IllegalStateException("No hay suficientes fichas en el mazo para repartir");
        }

        List<Ficha> fichasRepartidas = new ArrayList<>();
        for (int i = 0; i < cantidad; i++) {
            fichasRepartidas.add(tomarFicha());
        }
        return fichasRepartidas;
    }

    public boolean estaVacio(){
        return fichas.isEmpty();
    }

    // Obtiene la cantidad de fichas restantes en el mazo
    public int cantidadFichas() {
        return fichas.size();
    }

    // Reinicia el mazo con todas las fichas y lo mezcla
    public void reiniciar() {
        fichas.clear();
        inicializarMazo();
        mezclar();
    }

    public String toString() {
        return String.format("Mazo: %d fichas restantes", cantidadFichas());
    }
}
