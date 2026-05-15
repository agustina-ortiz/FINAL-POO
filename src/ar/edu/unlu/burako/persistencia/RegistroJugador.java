package ar.edu.unlu.burako.persistencia;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class RegistroJugador implements Serializable {
    private static final long serialVersionUID = 1L;

    private String nombre;
    private int puntos;
    private LocalDateTime fecha;

    public RegistroJugador(String nombre, int puntos) {
        this.nombre = nombre;
        this.puntos = puntos;
        this.fecha = LocalDateTime.now();
    }

    public String getNombre() {
        return nombre;
    }

    public int getPuntos() {
        return puntos;
    }

    public LocalDateTime getFecha() {
        return fecha;
    }

    public String getFechaFormateada() {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");
        return fecha.format(formatter);
    }

    @Override
    public String toString() {
        return String.format("%s - %d puntos (%s)", nombre, puntos, getFechaFormateada());
    }
}