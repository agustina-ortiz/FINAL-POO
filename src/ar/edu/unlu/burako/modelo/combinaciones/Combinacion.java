package ar.edu.unlu.burako.modelo.combinaciones;

import ar.edu.unlu.burako.modelo.fichas.Ficha;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

public abstract class Combinacion implements Serializable {
    private static final long serialVersionUID = 1L;

    protected List<Ficha> fichas;

    public Combinacion(){
        this.fichas = new ArrayList<>();
    }

    public Combinacion(List<Ficha> fichas){
        this.fichas = new ArrayList<>(fichas);
    }

    //verifica si la combinacion es válida. cada sublase implementa la propia.
    public abstract boolean esValida();

    public abstract boolean puedeAgregarFicha(Ficha ficha);

    public boolean agregarFicha(Ficha ficha){
        if (ficha == null){
            return false;
        }

        if(puedeAgregarFicha(ficha)){
            fichas.add(ficha);
            if (this instanceof Escalera) {
                ((Escalera) this).ordenarFichas();
            }
            return true;
        }
        return false;
    }

    // obtiene las fichas de la combinación
    public List<Ficha> getFichas() {
        return new ArrayList<>(fichas);
    }

    // obtiene la cantidad de fichas en la combinación
    public int cantidadFichas() {
        return fichas.size();
    }

    // calcula los puntos totales de la combinación
    public int getPuntos() {
        int puntos = 0;
        for (Ficha ficha : fichas) {
            puntos += ficha.getPuntos();
        }
        return puntos;
    }

    //crear la combinacion correcta (escalera o pierna)
    public static Combinacion crear(List<Ficha> fichas){
        // intenta escalera
        Escalera escalera = new Escalera(fichas);
        if (escalera.esValida()) {
            return escalera;
        }

        // intenta pierna
        Pierna pierna = new Pierna(fichas);
        if (pierna.esValida()) {
            return pierna;
        }

        // no forma ninguna combinación
        return null;
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        sb.append("[");
        for (int i = 0; i < fichas.size(); i++) {
            sb.append(fichas.get(i).toString());
            if (i < fichas.size() - 1) {
                sb.append(", ");
            }
        }
        sb.append("]");
        return sb.toString();
    }
}
