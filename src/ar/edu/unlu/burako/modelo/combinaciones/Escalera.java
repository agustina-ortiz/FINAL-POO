package ar.edu.unlu.burako.modelo.combinaciones;

import ar.edu.unlu.burako.modelo.fichas.Color;
import ar.edu.unlu.burako.modelo.fichas.Ficha;
import ar.edu.unlu.burako.modelo.fichas.Valor;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class Escalera extends Combinacion implements Serializable {
    private static final long serialVersionUID = 1L;

    public Escalera(){
        super();
    }

    public Escalera(List<Ficha> fichas){
        super(fichas);
        ordenarFichas();
    }

    // ordena las fichas: normales por valor, comodín en el hueco de la secuencia (o al final si extiende)
    protected void ordenarFichas() {
        Ficha comodin = null;
        List<Ficha> normales = new ArrayList<>();
        for (Ficha f : fichas) {
            if (f.esComodin()) comodin = f;
            else normales.add(f);
        }

        normales.sort(Comparator.comparingInt(f -> f.getValor().getNumero()));

        if (comodin == null || normales.isEmpty()) {
            fichas.clear();
            fichas.addAll(normales);
            return;
        }

        // buscar la posición del hueco (diff == 2) para insertar el comodín
        int gapInsertPos = normales.size(); // por defecto al final (extiende la secuencia)
        for (int i = 0; i < normales.size() - 1; i++) {
            int diff = normales.get(i + 1).getValor().getNumero() - normales.get(i).getValor().getNumero();
            if (diff == 2) {
                gapInsertPos = i + 1;
                break;
            }
        }

        fichas.clear();
        for (int i = 0; i < gapInsertPos; i++) fichas.add(normales.get(i));
        fichas.add(comodin);
        for (int i = gapInsertPos; i < normales.size(); i++) fichas.add(normales.get(i));
    }

    // escalera válida: mínimo 3 fichas, mismo color, valores consecutivos, máximo 1 comodín
    // La validación no depende del orden en que estén las fichas en la lista
    @Override
    public boolean esValida() {
        if (fichas.size() < 3) return false;

        // contar comodines (máximo 1)
        int comodines = 0;
        for (Ficha ficha : fichas) {
            if (ficha.esComodin()) comodines++;
        }
        if (comodines > 1) return false;

        // separar fichas normales
        List<Ficha> normales = new ArrayList<>();
        for (Ficha ficha : fichas) {
            if (!ficha.esComodin()) normales.add(ficha);
        }
        if (normales.isEmpty()) return false;

        // todas las fichas normales deben ser del mismo color
        Color colorBase = normales.get(0).getColor();
        for (Ficha ficha : normales) {
            if (ficha.getColor() != colorBase) return false;
        }

        // ordenar por valor para analizar la secuencia
        normales.sort(Comparator.comparingInt(f -> f.getValor().getNumero()));

        // no puede haber dos fichas del mismo valor
        for (int i = 0; i < normales.size() - 1; i++) {
            if (normales.get(i).getValor() == normales.get(i + 1).getValor()) return false;
        }

        // contar brechas de exactamente 2 (el hueco que llenaría el comodín)
        int brechas = 0;
        for (int i = 0; i < normales.size() - 1; i++) {
            int diff = normales.get(i + 1).getValor().getNumero() - normales.get(i).getValor().getNumero();
            if (diff == 1) continue;       // consecutivas: ok
            if (diff == 2) { brechas++; } // una posición libre: el comodín puede ir ahí
            else return false;             // brecha demasiado grande
        }

        // sin comodín: no puede haber ninguna brecha
        // con comodín: puede haber como máximo una brecha (o extender inicio/fin)
        return comodines == 0 ? brechas == 0 : brechas <= 1;
    }

    @Override
    public boolean puedeAgregarFicha(Ficha ficha) {
        if (ficha == null) return false;
        List<Ficha> fichasTemp = new ArrayList<>(fichas);
        fichasTemp.add(ficha);
        return new Escalera(fichasTemp).esValida();
    }

    @Override
    public String toString() {
        return "Escalera: " + super.toString() + " (" + getPuntos() + " puntos)";
    }
}
