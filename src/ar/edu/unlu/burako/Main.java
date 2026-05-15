package ar.edu.unlu.burako;

import ar.edu.unlu.burako.controlador.ControladorJuego;
import ar.edu.unlu.burako.persistencia.RankingJugadores;
import ar.edu.unlu.burako.vista.VistaConsola;

import java.util.Scanner;

public class Main {
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);

        while (true) {
            System.out.println("\n" + "=".repeat(50));
            System.out.println("           🎮 BURAKO - MENÚ PRINCIPAL 🎮");
            System.out.println("=".repeat(50));
            System.out.println("  1. Jugar nueva partida (LOCAL)");
            System.out.println("  2. Ver ranking");
            System.out.println("  3. Limpiar ranking");
            System.out.println("  4. Salir");
            System.out.println("=".repeat(50));
            System.out.println("\n💡 Para jugar en RED:");
            System.out.println("   - Servidor: ejecuta AppServidor.java");
            System.out.println("   - Cliente: ejecuta AppCliente.java");
            System.out.println("=".repeat(50));
            System.out.print("\nElige una opción (1-4): ");

            try {
                int opcion = Integer.parseInt(scanner.nextLine().trim());

                switch (opcion) {
                    case 1:
                        VistaConsola vista = new VistaConsola();
                        ControladorJuego controlador = new ControladorJuego(vista);
                        controlador.iniciarJuegoLocal();
                        break;

                    case 2:
                        // Ver ranking
                        RankingJugadores ranking = new RankingJugadores();
                        System.out.println(ranking.toString());
                        System.out.print("\nPresiona Enter para continuar...");
                        scanner.nextLine();
                        break;

                    case 3:
                        // Limpiar ranking
                        RankingJugadores rankingLimpiar = new RankingJugadores();
                        System.out.print("\n¿Estás seguro de limpiar el ranking? (S/N): ");
                        String confirmacion = scanner.nextLine().trim();
                        if (confirmacion.equalsIgnoreCase("S")) {
                            rankingLimpiar.limpiar();
                            System.out.println("✅ Ranking limpiado");
                        }
                        break;

                    case 4:
                        // Salir
                        System.out.println("\n¡Hasta luego! 👋");
                        System.exit(0);
                        break;

                    default:
                        System.out.println("❌ Opción inválida");
                }
            } catch (NumberFormatException e) {
                System.out.println("❌ Debes ingresar un número");
            }
        }
    }
}