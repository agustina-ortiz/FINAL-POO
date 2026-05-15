package ar.edu.unlu.burako.observador;

import ar.edu.unlu.burako.modelo.eventos.EventoJuego;

public interface Observable {
    void agregarObservador(ObservadorJuego observador);

    void removerObservador(ObservadorJuego observador);

    void notificarObservadores(EventoJuego evento);
}
