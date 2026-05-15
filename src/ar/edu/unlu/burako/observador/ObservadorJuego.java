package ar.edu.unlu.burako.observador;

import ar.edu.unlu.burako.modelo.eventos.EventoJuego;

// las vistas que implementen esta interfaz serán notificadas de los cambios

public interface ObservadorJuego {
    // método que se llama cuando ocurre un evento en el juego
    void actualizar(EventoJuego evento);
}
