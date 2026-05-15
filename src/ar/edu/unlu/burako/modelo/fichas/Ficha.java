package ar.edu.unlu.burako.modelo.fichas;

import java.io.Serializable;
import java.util.Objects;

public class Ficha implements Serializable {
    private static final long serialVersionUID = 1L;

    private final Color color;
    private final Valor valor;
    private final boolean esComodin;

    // Constructor para ficha normal
    public Ficha(Color color, Valor valor){
        this.color = color;
        this.valor = valor;
        this.esComodin = false;
    }

    //Constructor para comodín
    public Ficha(){
        this.color = null;
        this.valor = null;
        this.esComodin = true;
    }

    public Color getColor() {
        return color;
    }

    public Valor getValor() {
        return valor;
    }

    public boolean esComodin() {
        return esComodin;
    }

    public int getPuntos(){
        if (esComodin){
            return 50;
        }
        return valor.getPuntos();
    }

    //Verificar si la ficha puede representar el color y valor dado; los comodines pueden representar cualquier color
    public boolean puedeRepresentar(Valor valorObjetivo) {
        if (esComodin) {
            return true;
        }
        return this.valor == valorObjetivo;
    }

    public boolean puedeRepresentar(Color colorObjetivo) {
        if (esComodin) {
            return true;
        }
        return this.color == colorObjetivo;
    }

    public boolean equals(Object o){
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Ficha ficha = (Ficha) o;

        if (esComodin && ficha.esComodin) return true;
        if (esComodin || ficha.esComodin) return false;

        return color == ficha.color && valor == ficha.valor;
    }

    @Override
    public int hashCode() {
        if (esComodin) return 0;
        return Objects.hash(color, valor);
    }

    // representacion de la ficha para mostrar en consola
    public String toString() {
        if (esComodin) {
            return "[COMODÍN]";
        }
        return String.format("[%s-%d]", color.getNombre(), valor.getNumero());
    }

}
