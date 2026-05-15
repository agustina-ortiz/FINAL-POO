package ar.edu.unlu.burako.servidor;

import ar.edu.unlu.burako.modelo.partida.Partida;
import ar.edu.unlu.rmimvc.RMIMVCException;
import ar.edu.unlu.rmimvc.Util;
import ar.edu.unlu.rmimvc.servidor.Servidor;

import javax.swing.*;
import java.awt.*;
import java.rmi.RemoteException;
import java.util.ArrayList;

public class AppServidor {
    public static void main(String[] args) {
        ArrayList<String> ips = Util.getIpDisponibles();

        String ip = (String) JOptionPane.showInputDialog(
                null, "IP del servidor", "IP",
                JOptionPane.QUESTION_MESSAGE, null, ips.toArray(), null);
        if (ip == null) return;

        String port = (String) JOptionPane.showInputDialog(
                null, "Puerto del servidor", "Puerto",
                JOptionPane.QUESTION_MESSAGE, null, null, 8888);
        if (port == null) return;

        try {
            Partida modelo = new Partida();
            Servidor servidor = new Servidor(ip, Integer.parseInt(port));
            servidor.iniciar(modelo);

            System.out.println("=".repeat(60));
            System.out.println("Servidor Burako iniciado — " + ip + ":" + port);
            System.out.println("Esperando jugadores...");
            System.out.println("=".repeat(60));

            mostrarPanelServidor(ip, port, modelo);

        } catch (RemoteException e) {
            System.err.println("Error de conexión RMI: " + e.getMessage());
            e.printStackTrace();
        } catch (RMIMVCException e) {
            System.err.println("Error al crear el objeto remoto: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private static void mostrarPanelServidor(String ip, String port, Partida modelo) {
        JFrame frame = new JFrame("Servidor Burako — " + ip + ":" + port);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setSize(400, 240);
        frame.setLocationRelativeTo(null);
        frame.setLayout(new BorderLayout(12, 12));

        // --- colores ---
        Color bg     = new Color(22, 48, 32);
        Color gold   = new Color(218, 188, 90);
        Color text   = new Color(238, 232, 212);
        Color dimmed = new Color(160, 155, 135);

        frame.getContentPane().setBackground(bg);

        // --- etiquetas ---
        JLabel lblTitulo = new JLabel("BURAKO — SERVIDOR", SwingConstants.CENTER);
        lblTitulo.setFont(new Font("Georgia", Font.BOLD, 18));
        lblTitulo.setForeground(gold);
        lblTitulo.setBorder(BorderFactory.createEmptyBorder(16, 0, 4, 0));

        JLabel lblConectados = new JLabel("Jugadores conectados: 0", SwingConstants.CENTER);
        lblConectados.setFont(new Font("Arial", Font.BOLD, 15));
        lblConectados.setForeground(text);

        JLabel lblHint = new JLabel("Se necesitan 2, 3 o 4 jugadores para iniciar", SwingConstants.CENTER);
        lblHint.setFont(new Font("Arial", Font.ITALIC, 12));
        lblHint.setForeground(dimmed);

        // --- botón ---
        JButton btnIniciar = new JButton("Iniciar Partida");
        btnIniciar.setFont(new Font("Arial", Font.BOLD, 14));
        btnIniciar.setBackground(new Color(38, 125, 65));
        btnIniciar.setForeground(Color.WHITE);
        btnIniciar.setFocusPainted(false);
        btnIniciar.setOpaque(true);
        btnIniciar.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(28, 95, 50), 1),
                BorderFactory.createEmptyBorder(10, 28, 10, 28)
        ));
        btnIniciar.setEnabled(false);

        btnIniciar.addActionListener(e -> {
            try {
                int cant = modelo.getJugadores().size();
                if (cant >= 2 && cant <= 4) {
                    modelo.iniciar();
                    btnIniciar.setEnabled(false);
                    lblHint.setText("¡Partida iniciada con " + cant + " jugadores!");
                    System.out.println("Partida iniciada con " + cant + " jugadores.");
                }
            } catch (RemoteException ex) {
                JOptionPane.showMessageDialog(frame,
                        "Error al iniciar la partida:\n" + ex.getMessage(),
                        "Error", JOptionPane.ERROR_MESSAGE);
            }
        });

        // --- armado ---
        JPanel panelInfo = new JPanel(new GridLayout(3, 1, 0, 8));
        panelInfo.setOpaque(false);
        panelInfo.setBorder(BorderFactory.createEmptyBorder(8, 24, 8, 24));
        panelInfo.add(lblTitulo);
        panelInfo.add(lblConectados);
        panelInfo.add(lblHint);

        JPanel panelBtn = new JPanel();
        panelBtn.setOpaque(false);
        panelBtn.setBorder(BorderFactory.createEmptyBorder(0, 0, 18, 0));
        panelBtn.add(btnIniciar);

        frame.add(panelInfo, BorderLayout.CENTER);
        frame.add(panelBtn,  BorderLayout.SOUTH);
        frame.setVisible(true);

        // --- hilo de actualización (cada 1 segundo) ---
        new Thread(() -> {
            while (true) {
                try {
                    Thread.sleep(1000);
                    int cant = modelo.getJugadores().size();
                    SwingUtilities.invokeLater(() -> {
                        lblConectados.setText("Jugadores conectados: " + cant);
                        // habilitar solo cuando hay entre 2 y 4 jugadores
                        btnIniciar.setEnabled(cant >= 2 && cant <= 4);
                    });
                } catch (RemoteException | InterruptedException ex) {
                    System.err.println("Error al consultar jugadores: " + ex.getMessage());
                }
            }
        }).start();
    }
}
