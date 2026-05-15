package ar.edu.unlu.burako.modelo.fichas;

public enum Valor {
    UNO(1, 15),
    DOS(2, 20),
    TRES(3, 5),
    CUATRO(4, 5),
    CINCO(5, 5),
    SEIS(6, 5),
    SIETE(7, 5),
    OCHO(8, 10),
    NUEVE(9, 10),
    DIEZ(10, 10),
    ONCE(11, 10),
    DOCE(12, 10),
    TRECE(13, 10);

    private final int numero;
    private final int puntos;

    Valor(int numero, int puntos) {
        this.numero = numero;
        this.puntos = puntos;
    }

    public int getNumero() {
        return numero;
    }

    public int getPuntos() {
        return puntos;
    }

    public boolean esConsecutivoDe(Valor otro) {
        return this.numero == otro.numero + 1;
    }

    public static Valor porNumero(int numero) {
        for (Valor v : values()) {
            if (v.numero == numero) {
                return v;
            }
        }
        throw new IllegalArgumentException("Número de valor inválido: " + numero);
    }

    @Override
    public String toString() {
        return String.valueOf(numero);
    }
}
