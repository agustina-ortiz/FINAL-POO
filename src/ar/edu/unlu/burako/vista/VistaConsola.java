package ar.edu.unlu.burako.vista;

import ar.edu.unlu.burako.modelo.combinaciones.Combinacion;
import ar.edu.unlu.burako.modelo.eventos.EventoJuego;
import ar.edu.unlu.burako.modelo.eventos.TipoEvento;
import ar.edu.unlu.burako.modelo.fichas.Ficha;
import ar.edu.unlu.burako.modelo.jugador.Jugador;
import ar.edu.unlu.burako.modelo.partida.Partida;
import ar.edu.unlu.rmimvc.observer.IObservableRemoto;

import java.rmi.RemoteException;
import java.util.List;
import java.util.Scanner;

public class VistaConsola implements IVista {
    private Scanner scanner;

    public VistaConsola(){
        this.scanner = new Scanner(System.in);
    }

    @Override
    public void actualizar(IObservableRemoto observable, Object cambio) throws RemoteException {
        if (cambio instanceof EventoJuego) {
            EventoJuego evento = (EventoJuego) cambio;

            switch (evento.getTipo()) {
                case PARTIDA_INICIADA:
                    System.out.println("\n🎮 " + evento.getMensaje());
                    break;
                case TURNO_CAMBIADO:
                    System.out.println("\n🔄 " + evento.getMensaje());
                    break;
                case COMBINACION_BAJADA:
                    System.out.println("\n📊 " + evento.getMensaje());
                    break;
                case FICHA_DESCARTADA:
                    System.out.println("\n🗑️ " + evento.getMensaje());
                    break;
                case MUERTO_TOMADO:
                    System.out.println("\n🎁 " + evento.getMensaje());
                    break;
                case PARTIDA_FINALIZADA:
                    System.out.println("\n🏆 " + evento.getMensaje());
                    break;
                default:
                    System.out.println("\n📢 " + evento.getMensaje());
            }
        }
    }

    @Override
    public void mostrarEstadoPartida(Partida partida) {
        System.out.println("\n" + "=".repeat(50));
        System.out.println("           ESTADO DE LA PARTIDA");
        System.out.println("=".repeat(50));
        System.out.println(partida.toString());
        System.out.println("=".repeat(50) + "\n");
    }

    @Override
    public void mostrarMano(List<Ficha> fichas) {
        System.out.println("\n>>> TU MANO:");
        if (fichas.isEmpty()) {
            System.out.println("  (vacía)");
        } else {
            for (int i = 0; i < fichas.size(); i++) {
                System.out.println("  " + i + ": " + fichas.get(i));
            }
        }
        System.out.println();
    }

    @Override
    public void mostrarMesa(Jugador jugador) {
        System.out.println("\n>>> MESA DE " + jugador.getNombre().toUpperCase() + ":");

        if (jugador.getMesa().estaVacia()) {
            System.out.println("  (sin combinaciones)");
        } else {
            List<Combinacion> combinaciones = jugador.getMesa().getCombinaciones();
            for (int i = 0; i < combinaciones.size(); i++) {
                System.out.println("  " + i + ": " + combinaciones.get(i));
            }
            System.out.println("  Total puntos: " + jugador.getMesa().calcularPuntosTotales());
        }
        System.out.println();
    }

    @Override
    public void mostrarPozo(List<Ficha> fichas) {
        System.out.println("\n>>> POZO (fichas descartadas - todas visibles):");
        if (fichas.isEmpty()) {
            System.out.println("  (vacío)");
        } else {
            System.out.print("  ");
            for (Ficha ficha : fichas) {
                System.out.print(ficha + " ");
            }
            System.out.println(" (" + fichas.size() + " fichas)");
        }
        System.out.println();
    }

    @Override
    public void mostrarMensaje(String mensaje) {
        System.out.println("\n>>> " + mensaje);
    }

    @Override
    public void mostrarError(String error) {
        System.out.println("\n❌ ERROR: " + error);
    }

    @Override
    public void mostrarGanador(Jugador ganador) {
        System.out.println("\n" + "=".repeat(50));
        System.out.println("          🎉 ¡PARTIDA TERMINADA! 🎉");
        System.out.println("=".repeat(50));
        System.out.println("\n  ¡¡¡ " + ganador.getNombre().toUpperCase() + " GANÓ !!!");
        System.out.println("\n  Puntos finales: " + ganador.getPuntos());
        System.out.println("\n" + "=".repeat(50) + "\n");
    }

    @Override
    public String solicitarEntrada(String mensaje) {
        System.out.print("\n" + mensaje + ": ");
        return scanner.nextLine().trim();
    }

    @Override
    public int solicitarOpcion(String mensaje, int min, int max) {
        while (true) {
            try {
                System.out.print("\n" + mensaje + " (" + min + "-" + max + "): ");
                int opcion = Integer.parseInt(scanner.nextLine().trim());

                if (opcion >= min && opcion <= max) {
                    return opcion;
                } else {
                    System.out.println("❌ Opción inválida. Debe estar entre " + min + " y " + max);
                }
            } catch (NumberFormatException e) {
                System.out.println("❌ Debes ingresar un número");
            }
        }
    }

    // muestra el menú principal de acciones
    public void mostrarMenuAcciones() throws RemoteException {
        System.out.println("\n" + "-".repeat(50));
        System.out.println("  ¿QUÉ DESEAS HACER?");
        System.out.println("-".repeat(50));
        System.out.println("  1. Levantar del mazo");
        System.out.println("  2. Levantar del pozo (TODAS las fichas)");
        System.out.println("  3. Bajar combinación (escalera o pierna)");
        System.out.println("  4. Apoyar ficha en combinación existente");
        System.out.println("  5. Ver estado completo");
        System.out.println("  6. Descartar ficha (termina tu turno)");
        System.out.println("-".repeat(50));
    }

    // limpia la consola (simulado con líneas vacías)
    public void limpiarPantalla() throws RemoteException {
        for (int i = 0; i < 50; i++) {
            System.out.println();
        }
    }

    // pausa la ejecución hasta que el usuario presione Enter
    public void esperarEnter() throws RemoteException {
        System.out.print("\nPresiona Enter para continuar...");
        scanner.nextLine();
    }
}
