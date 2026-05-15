package ar.edu.unlu.burako.vista;

import ar.edu.unlu.burako.modelo.partida.Partida;
import ar.edu.unlu.burako.modelo.jugador.Jugador;
import ar.edu.unlu.burako.modelo.fichas.Ficha;
import ar.edu.unlu.rmimvc.observer.IObservadorRemoto;

import java.rmi.RemoteException;
import java.util.List;

public interface IVista extends IObservadorRemoto {

    void mostrarEstadoPartida(Partida partida) throws RemoteException;

    //muestra mano de un jugador
    void mostrarMano(List<Ficha> fichas) throws RemoteException;

    //muestra la mesa (combinaciones bajadas)
    void mostrarMesa(Jugador jugador) throws RemoteException;

    void mostrarPozo(List<Ficha> fichas) throws RemoteException;

    void mostrarMensaje(String mensaje) throws RemoteException;

    void mostrarError(String error) throws RemoteException;

    void mostrarGanador (Jugador ganador) throws RemoteException;

    String solicitarEntrada(String mensaje) throws RemoteException;

    int solicitarOpcion(String mensaje, int min, int max) throws RemoteException;

    void mostrarMenuAcciones() throws RemoteException;

    void limpiarPantalla() throws RemoteException;

    void esperarEnter() throws RemoteException;

    default void mostrarDialogo(String titulo, String contenido) throws RemoteException {
        mostrarMensaje(contenido);
    }
}
