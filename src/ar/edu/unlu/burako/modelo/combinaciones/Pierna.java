package ar.edu.unlu.burako.modelo.combinaciones;

import ar.edu.unlu.burako.modelo.fichas.Ficha;
import ar.edu.unlu.burako.modelo.fichas.Valor;

import java.io.Serializable;
import java.util.List;

public class Pierna extends Combinacion implements Serializable {
    private static final long serialVersionUID = 1L;

    public Pierna(){
        super();
    }

    public Pierna(List<Ficha> fichas){
        super(fichas);
    }

    @Override
    public boolean esValida() {
        // 1. validar que haya al menos 3 fichas
        if (fichas.size() < 3) {
            return false;
        }

        // 2. validar que haya máximo un comodín
        int cantidadComodines = 0;
        for (Ficha ficha : fichas) {
            if (ficha.esComodin()) {
                cantidadComodines++;
            }
        }
        if (cantidadComodines > 1) {
            return false;
        }

        // 3. obtener el valor base (sin contar comodines)
        Valor valorBase = null;
        for (Ficha ficha : fichas) {
            if (!ficha.esComodin()) {
                if (valorBase == null) {
                    valorBase = ficha.getValor();
                } else if (ficha.getValor() != valorBase) {
                    return false;
                }
            }
        }
        return true;
    }

    @Override
    public boolean puedeAgregarFicha(Ficha ficha) {
        if (ficha == null) {
            return false;
        }

        // crear una copia temporal y validar
        List<Ficha> fichasTemp = new java.util.ArrayList<>(fichas);
        fichasTemp.add(ficha);
        Pierna piernaTemp = new Pierna(fichasTemp);

        return piernaTemp.esValida();
    }

    @Override
    public String toString() {
        return "Pierna: " + super.toString() + " (" + getPuntos() + " puntos)";
    }
}
