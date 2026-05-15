package ar.edu.unlu.burako.vista.componentes;

import ar.edu.unlu.burako.modelo.combinaciones.Combinacion;
import ar.edu.unlu.burako.modelo.fichas.Ficha;

import javax.swing.*;
import java.awt.*;
import java.util.List;


public class PanelMesa extends JPanel {

    public PanelMesa() {
        setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
        setOpaque(false);
    }

    public void mostrarCombinaciones(List<Combinacion> combinaciones) {
        removeAll();

        if (combinaciones.isEmpty()) {
            JLabel lblVacio = new JLabel("(sin combinaciones)");
            lblVacio.setForeground(new Color(160, 155, 135));
            lblVacio.setFont(new Font("Arial", Font.ITALIC, 13));
            add(lblVacio);
        } else {
            int puntosTotal = 0;
            for (int i = 0; i < combinaciones.size(); i++) {
                Combinacion comb = combinaciones.get(i);
                add(crearPanelCombinacion(i, comb));
                add(Box.createVerticalStrut(8));
                puntosTotal += comb.getPuntos();
            }
            JLabel lblTotal = new JLabel("TOTAL: " + puntosTotal + " pts");
            lblTotal.setFont(new Font("Arial", Font.BOLD, 13));
            lblTotal.setForeground(new Color(218, 188, 90));
            lblTotal.setBorder(BorderFactory.createEmptyBorder(4, 4, 2, 0));
            add(lblTotal);
        }

        revalidate();
        repaint();
    }

    private JPanel crearPanelCombinacion(int indice, Combinacion combinacion) {
        JPanel panel = new JPanel();
        panel.setLayout(new BorderLayout());
        panel.setOpaque(false);

        String tipo = combinacion.getClass().getSimpleName();
        JLabel lblInfo = new JLabel((indice + 1) + ": " + tipo + " (" + combinacion.getPuntos() + " pts)");
        lblInfo.setFont(new Font("Arial", Font.BOLD, 12));
        lblInfo.setForeground(new Color(228, 220, 198));
        lblInfo.setBorder(BorderFactory.createEmptyBorder(0, 0, 5, 0));

        // panel con las fichas
        JPanel panelFichas = new JPanel(new FlowLayout(FlowLayout.LEFT, 3, 0));
        panelFichas.setOpaque(false);

        for (Ficha ficha : combinacion.getFichas()) {
            PanelFicha panelFicha = new PanelFicha(ficha);
            // las fichas en la mesa no son seleccionables
            panelFicha.setEnabled(false);
            panelFichas.add(panelFicha);
        }

        panel.add(lblInfo, BorderLayout.NORTH);
        panel.add(panelFichas, BorderLayout.CENTER);

        return panel;
    }
}