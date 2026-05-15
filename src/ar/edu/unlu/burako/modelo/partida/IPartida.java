package ar.edu.unlu.burako.modelo.partida;

import ar.edu.unlu.burako.modelo.combinaciones.Combinacion;
import ar.edu.unlu.burako.modelo.fichas.Ficha;
import ar.edu.unlu.burako.modelo.jugador.Jugador;
import ar.edu.unlu.burako.modelo.mazo.Mazo;
import ar.edu.unlu.burako.modelo.mazo.Pozo;
import ar.edu.unlu.rmimvc.observer.IObservableRemoto;

import java.rmi.RemoteException;
import java.util.List;

// interfaz remota para la partida. tiene los métodos publicos que el cliente puede invocar

public interface IPartida extends IObservableRemoto {

    void agregarJugador(Jugador jugador) throws RemoteException;

    void iniciar() throws RemoteException;

    void levantarDelMazo() throws RemoteException;

    void levantarDelPozo() throws RemoteException;

    void bajarCombinacion(Combinacion combinacion) throws RemoteException;

    void apoyarFicha(int indiceCombinacion, Ficha ficha) throws RemoteException;

    void descartar(int posicionFicha) throws RemoteException;

    List<Jugador> getJugadores() throws RemoteException;

    Mazo getMazo() throws RemoteException;

    Pozo getPozo() throws RemoteException;

    Turno getTurnoActual() throws RemoteException;

    Jugador getJugadorActual() throws RemoteException;

    EstadoPartida getEstado() throws RemoteException;

    boolean jugadorTomoMuertoEnEsteTurno() throws RemoteException;

    Jugador getGanador() throws RemoteException;
}