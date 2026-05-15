package ar.edu.unlu.burako.vista;

import ar.edu.unlu.burako.controlador.IControladorVistaGrafica;
import ar.edu.unlu.burako.modelo.eventos.EventoJuego;
import ar.edu.unlu.burako.modelo.fichas.Ficha;
import ar.edu.unlu.burako.modelo.jugador.Jugador;
import ar.edu.unlu.burako.modelo.partida.Partida;
import ar.edu.unlu.burako.vista.componentes.PanelMano;
import ar.edu.unlu.burako.vista.componentes.PanelMesa;
import ar.edu.unlu.burako.vista.componentes.PanelPozo;
import ar.edu.unlu.rmimvc.observer.IObservableRemoto;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.rmi.RemoteException;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class VistaGrafica extends JFrame implements IVista {

    // paleta de colores: paño de mesa casino
    private static final Color FELT        = new Color(46, 90, 64);   // verde paño
    private static final Color FELT_DARK   = new Color(32, 65, 46);   // paño oscuro
    private static final Color FELT_DEEP   = new Color(22, 48, 32);   // paño muy oscuro (header/footer)
    private static final Color GOLD        = new Color(180, 148, 52); // dorado (separadores)
    private static final Color GOLD_LIGHT  = new Color(218, 188, 90); // dorado claro (títulos)
    private static final Color TEXT_WARM   = new Color(238, 232, 212);// blanco cálido
    private static final Color TEXT_DIM    = new Color(168, 160, 138);// texto secundario

    // colores de paneles de contenido
    private static final Color PANEL_MANO  = new Color(55, 105, 175); // azul (mano)
    private static final Color PANEL_MESA  = new Color(40, 128, 68);  // verde oscuro (mesa propia)
    private static final Color PANEL_POZO  = new Color(168, 108, 28); // ámbar (pozo)
    private static final Color PANEL_OPON  = new Color(140, 42, 42);  // rojo (mesa oponente)

    // colores de botones
    private static final Color BTN_MAZO      = new Color(58, 108, 172);
    private static final Color BTN_POZO      = new Color(162, 106, 26);
    private static final Color BTN_BAJAR     = new Color(38, 125, 65);
    private static final Color BTN_APOYAR    = new Color(52, 138, 78);
    private static final Color BTN_DESCARTAR = new Color(158, 42, 42);
    private static final Color BTN_ESTADO    = new Color(88, 82, 62);

    // nombre del jugador (usado para comparar en mostrarMesa)
    private String nombreJugador = "";

    // paneles principales
    private JPanel panelSuperior;
    private JPanel panelCentral;
    private JPanel panelInferior;

    // etiquetas de información
    private JLabel lblTurnoActual;
    private JLabel lblNombreJugador;
    private JLabel lblMensajes;
    private JLabel lblEstadisticas;

    // componentes de juego
    private PanelMano panelMano;
    private PanelMesa panelMesa;
    private PanelPozo panelPozo;

    // mesas de oponentes (se crean dinámicamente cuando se recibe cada jugador)
    private JPanel contenedorOponentes;
    private final Map<String, PanelMesa> mesasOponentes = new LinkedHashMap<>();

    // botones de acciones (fila 1 = inicio turno, fila 2 = tras levantar)
    private JButton btnLevantarMazo;
    private JButton btnLevantarPozo;
    private JButton btnVerTop5;
    private JButton btnBajarCombinacion;
    private JButton btnApoyarFicha;
    private JButton btnDescartar;

    private IControladorVistaGrafica controlador;

    public VistaGrafica() {
        configurarVentana();
        crearComponentes();
        organizarLayout();
    }

    public void setControlador(IControladorVistaGrafica controlador) {
        this.controlador = controlador;
        conectarEventos();
    }

    private void conectarEventos() {  //vista llama al controlador para que realice las acciones
        if (controlador == null) return;
        btnLevantarMazo.addActionListener(e      -> controlador.onLevantarMazo());
        btnLevantarPozo.addActionListener(e      -> controlador.onLevantarPozo());
        btnBajarCombinacion.addActionListener(e  -> controlador.onBajarCombinacion());
        btnApoyarFicha.addActionListener(e       -> controlador.onApoyarFicha());
        btnDescartar.addActionListener(e         -> controlador.onDescartar());
        btnVerTop5.addActionListener(e         -> controlador.onVerTop5());
    }

    private void configurarVentana() {
        setTitle("BURAKO");
        setSize(1400, 850);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        getContentPane().setBackground(FELT);
    }

    private void crearComponentes() {
        crearPanelSuperior();
        crearPanelCentral();
        crearPanelInferior();
        deshabilitarBotones();
    }

    private void crearPanelSuperior() {
        panelSuperior = new JPanel(new BorderLayout(12, 0));
        panelSuperior.setBackground(FELT_DEEP);
        panelSuperior.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 2, 0, GOLD),
                new EmptyBorder(11, 20, 11, 20)
        ));

        lblTurnoActual = new JLabel("BURAKO");
        lblTurnoActual.setFont(new Font("Georgia", Font.BOLD, 22));
        lblTurnoActual.setForeground(GOLD_LIGHT);
        lblTurnoActual.setHorizontalAlignment(SwingConstants.CENTER);

        lblNombreJugador = new JLabel(" ");
        lblNombreJugador.setFont(new Font("Arial", Font.PLAIN, 13));
        lblNombreJugador.setForeground(TEXT_DIM);
        lblNombreJugador.setHorizontalAlignment(SwingConstants.CENTER);

        lblMensajes = new JLabel(" ");
        lblMensajes.setFont(new Font("Arial", Font.PLAIN, 13));
        lblMensajes.setForeground(new Color(175, 218, 185));
        lblMensajes.setHorizontalAlignment(SwingConstants.CENTER);

        lblEstadisticas = new JLabel("Mazo: —  |  Pozo: —");
        lblEstadisticas.setFont(new Font("Arial", Font.PLAIN, 12));
        lblEstadisticas.setForeground(TEXT_DIM);
        lblEstadisticas.setHorizontalAlignment(SwingConstants.RIGHT);
        lblEstadisticas.setBorder(new EmptyBorder(0, 0, 0, 6));

        JPanel panelInfo = new JPanel(new BorderLayout(0, 2));
        panelInfo.setOpaque(false);
        panelInfo.add(lblTurnoActual,    BorderLayout.NORTH);
        panelInfo.add(lblNombreJugador,  BorderLayout.CENTER);
        panelInfo.add(lblMensajes,       BorderLayout.SOUTH);

        panelSuperior.add(panelInfo,      BorderLayout.CENTER);
        panelSuperior.add(lblEstadisticas, BorderLayout.EAST);
    }

    private void crearPanelCentral() {
        panelCentral = new JPanel(new GridBagLayout());
        panelCentral.setBackground(FELT);
        panelCentral.setBorder(new EmptyBorder(10, 12, 8, 12));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.BOTH;
        gbc.insets = new Insets(6, 6, 6, 6);

        // TU MANO (columna izquierda, fila superior)
        JPanel contenedorMano = crearPanelContenedor("TU MANO  —  click para seleccionar fichas", PANEL_MANO);
        panelMano = new PanelMano();
        contenedorMano.add(crearScroll(panelMano, false), BorderLayout.CENTER);
        gbc.gridx = 0; gbc.gridy = 0; gbc.gridheight = 1;
        gbc.weightx = 0.35; gbc.weighty = 0.55;
        panelCentral.add(contenedorMano, gbc);

        // POZO (columna izquierda, fila inferior)
        JPanel contenedorPozo = crearPanelContenedor("POZO", PANEL_POZO);
        panelPozo = new PanelPozo();
        contenedorPozo.add(crearScroll(panelPozo, false), BorderLayout.CENTER);
        gbc.gridx = 0; gbc.gridy = 1; gbc.gridheight = 1;
        gbc.weightx = 0.35; gbc.weighty = 0.45;
        panelCentral.add(contenedorPozo, gbc);

        // TU MESA (columna central, ocupa 2 filas)
        JPanel contenedorMesa = crearPanelContenedor("TU MESA", PANEL_MESA);
        panelMesa = new PanelMesa();
        contenedorMesa.add(crearScroll(panelMesa, false), BorderLayout.CENTER);
        gbc.gridx = 1; gbc.gridy = 0; gbc.gridheight = 2;
        gbc.weightx = 0.42; gbc.weighty = 1.0;
        panelCentral.add(contenedorMesa, gbc);

        // MESAS DE OPONENTES (columna derecha, ocupa 2 filas)
        // Los sub-paneles se agregan dinámicamente en mostrarMesa() al conocer cada oponente
        contenedorOponentes = new JPanel(new GridLayout(1, 1, 0, 6));
        contenedorOponentes.setOpaque(false);

        gbc.gridx = 2; gbc.gridy = 0; gbc.gridheight = 2;
        gbc.weightx = 0.23; gbc.weighty = 1.0;
        panelCentral.add(contenedorOponentes, gbc);
    }

    private void crearPanelInferior() {
        panelInferior = new JPanel(new GridLayout(2, 3, 12, 8));
        panelInferior.setBackground(FELT_DEEP);
        panelInferior.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(2, 0, 0, 0, GOLD),
                new EmptyBorder(12, 20, 14, 20)
        ));

        btnLevantarMazo     = crearBoton("Levantar del Mazo",  BTN_MAZO);
        btnLevantarPozo     = crearBoton("Levantar del Pozo",  BTN_POZO);
        btnVerTop5        = crearBoton("Ver TOP 5",           BTN_ESTADO);
        btnBajarCombinacion = crearBoton("Bajar Combinación",  BTN_BAJAR);
        btnApoyarFicha      = crearBoton("Apoyar Ficha",       BTN_APOYAR);
        btnDescartar        = crearBoton("Descartar",          BTN_DESCARTAR);

        // fila 1: acciones de inicio de turno (antes de levantar)
        panelInferior.add(btnLevantarMazo);
        panelInferior.add(btnLevantarPozo);
        panelInferior.add(btnVerTop5);
        // fila 2: acciones de juego (requieren haber levantado)
        panelInferior.add(btnBajarCombinacion);
        panelInferior.add(btnApoyarFicha);
        panelInferior.add(btnDescartar);
    }

    private JScrollPane crearScroll(JPanel contenido, boolean horizSiempre) {
        JScrollPane scroll = new JScrollPane(contenido);
        scroll.setOpaque(false);
        scroll.getViewport().setOpaque(false);
        scroll.setBorder(null);
        scroll.setHorizontalScrollBarPolicy(
                horizSiempre ? JScrollPane.HORIZONTAL_SCROLLBAR_ALWAYS
                             : JScrollPane.HORIZONTAL_SCROLLBAR_AS_NEEDED);
        scroll.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED);
        return scroll;
    }

    private JPanel crearPanelContenedor(String titulo, Color colorBorde) {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setOpaque(false);
        panel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(colorBorde, 2, true),
                BorderFactory.createEmptyBorder(0, 4, 4, 4)
        ));
        JLabel lbl = new JLabel(titulo);
        lbl.setFont(new Font("Arial", Font.BOLD, 13));
        lbl.setForeground(Color.WHITE);
        lbl.setHorizontalAlignment(SwingConstants.CENTER);
        lbl.setOpaque(true);
        lbl.setBackground(colorBorde);
        lbl.setBorder(new EmptyBorder(5, 8, 5, 8));
        panel.add(lbl, BorderLayout.NORTH);
        return panel;
    }

    private JButton crearBoton(String texto, Color color) {
        JButton btn = new JButton(texto);
        btn.setFont(new Font("Arial", Font.BOLD, 13));
        btn.setBackground(color);
        btn.setForeground(Color.WHITE);
        btn.setFocusPainted(false);
        btn.setOpaque(true);
        btn.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(color.darker(), 1),
                BorderFactory.createEmptyBorder(9, 14, 9, 14)
        ));
        btn.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent e) {
                if (btn.isEnabled()) btn.setBackground(color.brighter());
            }
            public void mouseExited(java.awt.event.MouseEvent e) {
                btn.setBackground(color);
            }
        });
        return btn;
    }

    private void organizarLayout() {
        setLayout(new BorderLayout());
        add(panelSuperior, BorderLayout.NORTH);
        add(panelCentral,  BorderLayout.CENTER);
        add(panelInferior, BorderLayout.SOUTH);
    }

    // --- gestión de estado de botones ---

    private void deshabilitarBotones() {
        btnLevantarMazo.setEnabled(false);
        btnLevantarPozo.setEnabled(false);
        btnBajarCombinacion.setEnabled(false);
        btnApoyarFicha.setEnabled(false);
        btnDescartar.setEnabled(false);
        btnVerTop5.setEnabled(false);
    }

    /** habilita solo los botones de levantar (inicio de turno, antes de levantar) */
    private void habilitarParaLevantar() {
        btnLevantarMazo.setEnabled(true);
        btnLevantarPozo.setEnabled(true);
        btnBajarCombinacion.setEnabled(false);
        btnApoyarFicha.setEnabled(false);
        btnDescartar.setEnabled(false);
        btnVerTop5.setEnabled(true);
    }

    /** habilita los botones de juego una vez que el jugador levantó */
    public void habilitarParaJugar() {
        Runnable r = () -> {
            btnLevantarMazo.setEnabled(false);
            btnLevantarPozo.setEnabled(false);
            btnBajarCombinacion.setEnabled(true);
            btnApoyarFicha.setEnabled(true);
            btnDescartar.setEnabled(true);
            btnVerTop5.setEnabled(true);
        };
        if (SwingUtilities.isEventDispatchThread()) r.run();
        else SwingUtilities.invokeLater(r);
    }

    // --- implementación de IVista ---

    @Override
    public void mostrarMano(List<Ficha> fichas) throws RemoteException {
        SwingUtilities.invokeLater(() -> panelMano.mostrarFichas(fichas));
    }

    @Override
    public void mostrarMesa(Jugador jugador) throws RemoteException {
        boolean esMiMesa = jugador.getNombre().equalsIgnoreCase(nombreJugador);
        String nombre = jugador.getNombre();
        var combinaciones = jugador.getMesa().getCombinaciones();
        SwingUtilities.invokeLater(() -> {
            if (esMiMesa) {
                panelMesa.mostrarCombinaciones(combinaciones);
            } else {
                if (!mesasOponentes.containsKey(nombre)) {
                    agregarOponenteEnEDT(nombre);
                }
                mesasOponentes.get(nombre).mostrarCombinaciones(combinaciones);
            }
        });
    }

    private void agregarOponenteEnEDT(String nombre) {
        PanelMesa mesaPanel = new PanelMesa();
        mesasOponentes.put(nombre, mesaPanel);

        JPanel subPanel = new JPanel(new BorderLayout());
        subPanel.setOpaque(false);
        subPanel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(PANEL_OPON, 2, true),
                BorderFactory.createEmptyBorder(0, 4, 4, 4)
        ));

        JLabel lbl = new JLabel("MESA DE " + nombre.toUpperCase());
        lbl.setFont(new Font("Arial", Font.BOLD, 12));
        lbl.setForeground(Color.WHITE);
        lbl.setHorizontalAlignment(SwingConstants.CENTER);
        lbl.setOpaque(true);
        lbl.setBackground(PANEL_OPON);
        lbl.setBorder(new EmptyBorder(5, 8, 5, 8));

        subPanel.add(lbl, BorderLayout.NORTH);
        subPanel.add(crearScroll(mesaPanel, false), BorderLayout.CENTER);

        // redistribuir filas equitativamente según cantidad de oponentes
        contenedorOponentes.setLayout(new GridLayout(mesasOponentes.size(), 1, 0, 6));
        contenedorOponentes.add(subPanel);
        contenedorOponentes.revalidate();
        contenedorOponentes.repaint();
    }

    @Override
    public void mostrarPozo(List<Ficha> fichas) throws RemoteException {
        SwingUtilities.invokeLater(() -> {
            panelPozo.mostrarFichas(fichas);
            lblEstadisticas.setText("Pozo: " + fichas.size() + " fichas");
        });
    }

    @Override
    public void mostrarMensaje(String mensaje) throws RemoteException {
        SwingUtilities.invokeLater(() -> lblMensajes.setText(mensaje));
    }

    @Override
    public void mostrarError(String error) throws RemoteException {
        SwingUtilities.invokeLater(() ->
            JOptionPane.showMessageDialog(this, error, "Atención", JOptionPane.WARNING_MESSAGE)
        );
    }

    @Override
    public void mostrarGanador(Jugador ganador) throws RemoteException {
        SwingUtilities.invokeLater(() ->
            JOptionPane.showMessageDialog(
                this,
                ganador.getNombre().toUpperCase() + " GANÓ LA PARTIDA!\n\nPuntos finales: " + ganador.getPuntos(),
                "PARTIDA TERMINADA",
                JOptionPane.INFORMATION_MESSAGE
            )
        );
    }

    @Override
    public void mostrarEstadoPartida(Partida partida) throws RemoteException {
        SwingUtilities.invokeLater(() -> {
            JTextArea area = new JTextArea(partida.toString());
            area.setEditable(false);
            area.setFont(new Font("Monospaced", Font.PLAIN, 12));
            JScrollPane scroll = new JScrollPane(area);
            scroll.setPreferredSize(new Dimension(420, 320));
            JOptionPane.showMessageDialog(this, scroll, "Estado de la Partida", JOptionPane.PLAIN_MESSAGE);
        });
    }

    @Override
    public String solicitarEntrada(String mensaje) throws RemoteException {
        final String[] resultado = new String[1];
        if (SwingUtilities.isEventDispatchThread()) {
            resultado[0] = JOptionPane.showInputDialog(this, mensaje);
        } else {
            try {
                SwingUtilities.invokeAndWait(() -> resultado[0] = JOptionPane.showInputDialog(this, mensaje));
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
        return resultado[0] != null ? resultado[0].trim() : "";
    }

    @Override
    public int solicitarOpcion(String mensaje, int min, int max) throws RemoteException {
        while (true) {
            String entrada = solicitarEntrada(mensaje + " (" + min + "–" + max + ")");
            if (entrada.isEmpty()) return 0;
            try {
                int opcion = Integer.parseInt(entrada);
                if (opcion >= min && opcion <= max) return opcion;
                mostrarError("Opción inválida. Debe estar entre " + min + " y " + max);
            } catch (NumberFormatException e) {
                mostrarError("Debes ingresar un número");
            }
        }
    }

    @Override
    public void mostrarDialogo(String titulo, String contenido) throws RemoteException {
        SwingUtilities.invokeLater(() -> {
            JTextArea area = new JTextArea(contenido);
            area.setEditable(false);
            area.setFont(new Font("Monospaced", Font.PLAIN, 13));
            area.setBackground(new Color(32, 65, 46));
            area.setForeground(new Color(238, 232, 212));
            area.setMargin(new Insets(10, 16, 10, 16));
            JOptionPane.showMessageDialog(this, area, titulo, JOptionPane.PLAIN_MESSAGE);
        });
    }

    @Override
    public void mostrarMenuAcciones() throws RemoteException {
        SwingUtilities.invokeLater(this::habilitarParaLevantar);
    }

    @Override
    public void limpiarPantalla() throws RemoteException {
        SwingUtilities.invokeLater(this::deshabilitarBotones);
    }

    @Override
    public void esperarEnter() throws RemoteException {
        // no se requiere acción en la vista gráfica
    }

    @Override
    public void actualizar(IObservableRemoto observable, Object cambio) throws RemoteException {
        if (!(cambio instanceof EventoJuego)) return;
        EventoJuego evento = (EventoJuego) cambio;
        SwingUtilities.invokeLater(() -> {
            switch (evento.getTipo()) {
                case PARTIDA_INICIADA:
                    lblTurnoActual.setText("PARTIDA INICIADA");
                    lblMensajes.setText(evento.getMensaje());
                    break;
                case TURNO_CAMBIADO:
                    lblTurnoActual.setText(evento.getMensaje());
                    break;
                case PARTIDA_FINALIZADA:
                    lblTurnoActual.setText(evento.getMensaje());
                    deshabilitarBotones();
                    break;
                default:
                    lblMensajes.setText(evento.getMensaje());
            }
        });
    }

    public void mostrar() {
        setVisible(true);
    }

    public void setNombreJugador(String nombre) {
        this.nombreJugador = nombre;
        SwingUtilities.invokeLater(() ->
            lblNombreJugador.setText("Jugador: " + nombre.toUpperCase())
        );
    }

    public PanelMano getPanelMano() {
        return panelMano;
    }
}
