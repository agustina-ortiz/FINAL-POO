package ar.edu.unlu.burako.vista;

import ar.edu.unlu.burako.modelo.combinaciones.Combinacion;
import ar.edu.unlu.burako.modelo.eventos.EventoJuego;
import ar.edu.unlu.burako.modelo.fichas.Ficha;
import ar.edu.unlu.burako.modelo.jugador.Jugador;
import ar.edu.unlu.burako.modelo.partida.Partida;
import ar.edu.unlu.rmimvc.observer.IObservableRemoto;
import ar.edu.unlu.rmimvc.observer.IObservadorRemoto;

import javax.swing.*;
import javax.swing.border.TitledBorder;
import java.awt.*;
import java.rmi.RemoteException;
import java.util.List;

public class VistaConsolaGrafica extends JFrame implements IVista, IObservadorRemoto {

    // --- paleta de colores: sala de cartas clásica ---
    private static final Color BG_MAIN    = new Color(20, 15, 10);   // negro cálido (consola)
    private static final Color BG_HIST    = new Color(14, 10, 6);    // negro más oscuro (historial)
    private static final Color BG_INPUT   = new Color(26, 20, 13);   // ligeramente más claro (input)
    private static final Color FG_TEXT    = new Color(200, 180, 138);// pergamino/ámbar cálido
    private static final Color FG_HIST    = new Color(168, 132, 68); // ámbar-dorado (historial)
    private static final Color GOLD_BORD  = new Color(135, 102, 38); // dorado oscuro (bordes)
    private static final Color FG_CARET   = new Color(218, 185, 82); // dorado brillante (cursor)

    // consola principal (izquierda)
    private JTextArea  areaTexto;
    private JTextField campoEntrada;

    // panel lateral de historial (derecha)
    private JTextArea areaHistorial;

    private String  ultimaEntrada;
    private boolean esperandoEntrada;

    public VistaConsolaGrafica() {
        ultimaEntrada    = "";
        esperandoEntrada = false;
        configurarVentana();
    }

    private void configurarVentana() {
        setTitle("BURAKO");
        setSize(1050, 640);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        getContentPane().setBackground(BG_MAIN);
        setLayout(new BorderLayout());

        // --- consola principal ---
        areaTexto = new JTextArea();
        areaTexto.setEditable(false);
        areaTexto.setFont(new Font("Monospaced", Font.PLAIN, 13));
        areaTexto.setBackground(BG_MAIN);
        areaTexto.setForeground(FG_TEXT);
        areaTexto.setCaretColor(FG_CARET);
        areaTexto.setMargin(new Insets(10, 10, 6, 10));
        areaTexto.setLineWrap(true);
        areaTexto.setWrapStyleWord(true);

        JScrollPane scrollConsola = new JScrollPane(areaTexto);
        scrollConsola.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_ALWAYS);
        scrollConsola.setBorder(null);
        scrollConsola.getViewport().setBackground(BG_MAIN);

        // --- campo de entrada ---
        campoEntrada = new JTextField();
        campoEntrada.setFont(new Font("Monospaced", Font.PLAIN, 13));
        campoEntrada.setBackground(BG_INPUT);
        campoEntrada.setForeground(FG_TEXT);
        campoEntrada.setCaretColor(FG_CARET);
        campoEntrada.setSelectionColor(new Color(100, 80, 40));
        campoEntrada.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(1, 0, 0, 0, GOLD_BORD),
                BorderFactory.createEmptyBorder(6, 10, 6, 10)
        ));
        campoEntrada.addActionListener(e -> procesarEntrada());

        JPanel panelConsola = new JPanel(new BorderLayout());
        panelConsola.setBackground(BG_MAIN);
        panelConsola.add(scrollConsola, BorderLayout.CENTER);
        panelConsola.add(campoEntrada,  BorderLayout.SOUTH);

        // --- panel lateral de historial ---
        areaHistorial = new JTextArea();
        areaHistorial.setEditable(false);
        areaHistorial.setFont(new Font("Monospaced", Font.PLAIN, 12));
        areaHistorial.setBackground(BG_HIST);
        areaHistorial.setForeground(FG_HIST);
        areaHistorial.setMargin(new Insets(6, 8, 6, 6));
        areaHistorial.setLineWrap(true);
        areaHistorial.setWrapStyleWord(true);

        JScrollPane scrollHistorial = new JScrollPane(areaHistorial);
        scrollHistorial.setPreferredSize(new Dimension(240, 0));
        scrollHistorial.getViewport().setBackground(BG_HIST);

        TitledBorder titledBorder = BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(GOLD_BORD, 1),
                " HISTORIAL "
        );
        titledBorder.setTitleColor(FG_HIST);
        titledBorder.setTitleFont(new Font("Arial", Font.BOLD, 11));
        scrollHistorial.setBorder(titledBorder);

        // --- armado de la ventana ---
        add(panelConsola,    BorderLayout.CENTER);
        add(scrollHistorial, BorderLayout.EAST);

        setLocationRelativeTo(null);
    }

    private void escribir(String texto) {
        areaTexto.append(texto);
        areaTexto.setCaretPosition(areaTexto.getDocument().getLength());
    }

    private void registrarAccion(String texto) {
        SwingUtilities.invokeLater(() -> {
            areaHistorial.append("• " + texto + "\n");
            areaHistorial.setCaretPosition(areaHistorial.getDocument().getLength());
        });
    }

    private void procesarEntrada() {
        ultimaEntrada = campoEntrada.getText();
        escribir("> " + ultimaEntrada + "\n");
        campoEntrada.setText("");
        synchronized (this) {
            esperandoEntrada = false;
            notifyAll();
        }
    }

    // --- implementación de IVista ---

    @Override
    public void mostrarEstadoPartida(Partida partida) {
        escribir("\n" + "═".repeat(50) + "\n");
        escribir("           ESTADO DE LA PARTIDA\n");
        escribir("═".repeat(50) + "\n");
        escribir(partida.toString() + "\n");
        escribir("═".repeat(50) + "\n\n");
    }

    @Override
    public void mostrarMano(List<Ficha> fichas) {
        escribir("\n▶ TU MANO:\n");
        if (fichas.isEmpty()) {
            escribir("  (vacía)\n");
        } else {
            for (int i = 0; i < fichas.size(); i++) {
                escribir("  [" + (i + 1) + "]  " + fichas.get(i) + "\n");
            }
        }
        escribir("\n");
    }

    @Override
    public void mostrarMesa(Jugador jugador) {
        escribir("\n▶ MESA DE " + jugador.getNombre().toUpperCase() + ":\n");
        if (jugador.getMesa().estaVacia()) {
            escribir("  (sin combinaciones)\n");
        } else {
            List<Combinacion> combinaciones = jugador.getMesa().getCombinaciones();
            for (int i = 0; i < combinaciones.size(); i++) {
                escribir("  [" + (i + 1) + "]  " + combinaciones.get(i) + "\n");
            }
            escribir("  Total: " + jugador.getMesa().calcularPuntosTotales() + " puntos\n");
        }
        escribir("\n");
    }

    @Override
    public void mostrarPozo(List<Ficha> fichas) {
        escribir("\n▶ POZO (" + fichas.size() + " fichas):\n");
        if (fichas.isEmpty()) {
            escribir("  (vacío)\n");
        } else {
            escribir("  ");
            for (Ficha ficha : fichas) {
                escribir(ficha + "  ");
            }
            escribir("\n");
        }
        escribir("\n");
    }

    @Override
    public void mostrarMensaje(String mensaje) {
        escribir("  " + mensaje + "\n");
    }

    @Override
    public void mostrarError(String error) {
        escribir("\n  !! " + error + "\n");
    }

    @Override
    public void mostrarGanador(Jugador ganador) {
        escribir("\n" + "═".repeat(50) + "\n");
        escribir("           PARTIDA TERMINADA\n");
        escribir("═".repeat(50) + "\n");
        escribir("\n  " + ganador.getNombre().toUpperCase() + " GANÓ!\n");
        escribir("  Puntos finales: " + ganador.getPuntos() + "\n");
        escribir("\n" + "═".repeat(50) + "\n\n");
    }

    @Override
    public String solicitarEntrada(String mensaje) {
        escribir("\n  " + mensaje + ": ");
        ultimaEntrada    = "";
        esperandoEntrada = true;

        SwingUtilities.invokeLater(() -> campoEntrada.requestFocus());

        synchronized (this) {
            while (esperandoEntrada) {
                try {
                    wait();
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                }
            }
        }
        return ultimaEntrada.trim();
    }

    @Override
    public int solicitarOpcion(String mensaje, int min, int max) {
        while (true) {
            try {
                String entrada = solicitarEntrada(mensaje + " (" + min + "-" + max + ")");
                int opcion = Integer.parseInt(entrada);
                if (opcion >= min && opcion <= max) {
                    return opcion;
                }
                escribir("  Opción inválida. Debe estar entre " + min + " y " + max + "\n");
            } catch (NumberFormatException e) {
                escribir("  Ingresá un número\n");
            }
        }
    }

    @Override
    public void mostrarMenuAcciones() throws RemoteException {
        escribir("\n" + "─".repeat(42) + "\n");
        escribir("  ¿QUÉ QUERÉS HACER?\n");
        escribir("─".repeat(42) + "\n");
        escribir("  1. Levantar del mazo\n");
        escribir("  2. Levantar del pozo (todas las fichas)\n");
        escribir("  3. Bajar combinación (escalera o pierna)\n");
        escribir("  4. Apoyar ficha en combinación existente\n");
        escribir("  5. Ver estado completo\n");
        escribir("  6. Descartar ficha (termina tu turno)\n");
        escribir("─".repeat(42) + "\n");
    }

    @Override
    public void limpiarPantalla() throws RemoteException {
        areaTexto.setText("");
    }

    @Override
    public void esperarEnter() throws RemoteException {
        solicitarEntrada("Presioná Enter para continuar");
    }

    @Override
    public void actualizar(IObservableRemoto observable, Object cambio) throws RemoteException {
        if (!(cambio instanceof EventoJuego)) return;
        EventoJuego evento = (EventoJuego) cambio;
        registrarAccion(evento.getMensaje());
    }

    public void mostrar() {
        setVisible(true);
    }
}
