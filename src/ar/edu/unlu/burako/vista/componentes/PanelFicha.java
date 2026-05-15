package ar.edu.unlu.burako.vista.componentes;

import ar.edu.unlu.burako.modelo.fichas.Color;
import ar.edu.unlu.burako.modelo.fichas.Ficha;

import javax.swing.*;
import java.awt.*;

public class PanelFicha extends JPanel {

    private Ficha ficha;
    private boolean seleccionada;
    private static final int ANCHO = 60;
    private static final int ALTO = 90;

    public PanelFicha(Ficha ficha) {
        this.ficha = ficha;
        this.seleccionada = false;

        setPreferredSize(new Dimension(ANCHO, ALTO));
        setOpaque(false);

        addMouseListener(new java.awt.event.MouseAdapter() {
            // mousePressed en lugar de mouseClicked: funciona aunque el cursor
            // se mueva 1 pixel entre press y release (mouseClicked no dispara en ese caso)
            public void mousePressed(java.awt.event.MouseEvent e) {
                if (isEnabled()) toggleSeleccion();
            }

            public void mouseEntered(java.awt.event.MouseEvent e) {
                if (isEnabled()) setCursor(new Cursor(Cursor.HAND_CURSOR));
            }

            public void mouseExited(java.awt.event.MouseEvent e) {
                setCursor(new Cursor(Cursor.DEFAULT_CURSOR));
            }
        });
    }

    public void toggleSeleccion() {
        seleccionada = !seleccionada;
        repaint();
    }

    public boolean isSeleccionada() {
        return seleccionada;
    }

    public void setSeleccionada(boolean seleccionada) {
        this.seleccionada = seleccionada;
        repaint();
    }

    public Ficha getFicha() {
        return ficha;
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2d = (Graphics2D) g;
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        // seleccionada → carta a tamaño completo (efecto "levantada")
        // no seleccionada → carta con margen (efecto "hundida")
        int margen = seleccionada ? 0 : 3;
        int cw = ANCHO - 2 * margen;
        int ch = ALTO  - 2 * margen;

        if (ficha.esComodin()) {
            dibujarComodin(g2d, margen, margen, cw, ch);
        } else {
            dibujarFichaNormal(g2d, margen, margen, cw, ch);
        }

        if (seleccionada) {
            // anillo exterior: cyan brillante dibujado SOBRE la carta (nunca recortado)
            g2d.setColor(new java.awt.Color(0, 210, 255));
            g2d.setStroke(new BasicStroke(3.5f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g2d.drawRoundRect(2, 2, ANCHO - 4, ALTO - 4, 12, 12);

            // anillo interior más suave: da sensación de doble reborde / profundidad
            g2d.setColor(new java.awt.Color(0, 180, 230, 170));
            g2d.setStroke(new BasicStroke(1.5f));
            g2d.drawRoundRect(6, 6, ANCHO - 12, ALTO - 12, 8, 8);
        }
    }

    private void dibujarFichaNormal(Graphics2D g2d, int x, int y, int w, int h) {
        java.awt.Color colorFicha = getColorJava(ficha.getColor());

        // fondo blanco
        g2d.setColor(java.awt.Color.WHITE);
        g2d.fillRoundRect(x, y, w, h, 10, 10);

        // borde con el color de la ficha
        g2d.setColor(colorFicha);
        g2d.setStroke(new BasicStroke(3));
        g2d.drawRoundRect(x, y, w, h, 10, 10);

        // numero grande en el centro
        String numero = String.valueOf(ficha.getValor().getNumero());
        Font fuenteGrande = new Font("Arial", Font.BOLD, 32);
        g2d.setFont(fuenteGrande);
        g2d.setColor(colorFicha);

        FontMetrics fm = g2d.getFontMetrics();
        int numX = x + (w - fm.stringWidth(numero)) / 2;
        int numY = y + (h + fm.getAscent()) / 2 - 5;
        g2d.drawString(numero, numX, numY);

        Font fuentePequeña = new Font("Arial", Font.BOLD, 14);
        g2d.setFont(fuentePequeña);
        g2d.drawString(numero, x + 6, y + 18);

        FontMetrics fmPeq = g2d.getFontMetrics();
        int numXInf = x + w - fmPeq.stringWidth(numero) - 6;
        int numYInf = y + h - 6;

        g2d.rotate(Math.PI, numXInf + fmPeq.stringWidth(numero)/2, numYInf - fmPeq.getAscent()/2);
        g2d.drawString(numero, numXInf, numYInf);
        g2d.rotate(-Math.PI, numXInf + fmPeq.stringWidth(numero)/2, numYInf - fmPeq.getAscent()/2);
    }

    private void dibujarComodin(Graphics2D g2d, int x, int y, int w, int h) {
        // Fondo degradado dorado
        GradientPaint gradient = new GradientPaint(
                x, y, new java.awt.Color(255, 223, 0),
                x, y + h, new java.awt.Color(218, 165, 32)
        );
        g2d.setPaint(gradient);
        g2d.fillRoundRect(x, y, w, h, 10, 10);

        // Borde dorado oscuro
        g2d.setColor(new java.awt.Color(184, 134, 11));
        g2d.setStroke(new BasicStroke(3));
        g2d.drawRoundRect(x, y, w, h, 10, 10);

        // Estrella/Joker
        g2d.setColor(java.awt.Color.WHITE);
        Font fuenteGrande = new Font("Arial", Font.BOLD, 36);
        g2d.setFont(fuenteGrande);

        String simbolo = "★";
        FontMetrics fm = g2d.getFontMetrics();
        int textX = x + (w - fm.stringWidth(simbolo)) / 2;
        int textY = y + (h + fm.getAscent()) / 2 - 10;

        // Sombra
        g2d.setColor(new java.awt.Color(0, 0, 0, 100));
        g2d.drawString(simbolo, textX + 2, textY + 2);

        // Símbolo
        g2d.setColor(java.awt.Color.WHITE);
        g2d.drawString(simbolo, textX, textY);

        // Texto "JOKER"
        Font fuenteChica = new Font("Arial", Font.BOLD, 10);
        g2d.setFont(fuenteChica);
        String label = "JOKER";
        int labelX = x + (w - g2d.getFontMetrics().stringWidth(label)) / 2;
        g2d.drawString(label, labelX, y + h - 10);
    }

    private java.awt.Color getColorJava(Color color) {
        switch (color) {
            case ROJO:
                return new java.awt.Color(220, 20, 60);
            case NEGRO:
                return new java.awt.Color(30, 30, 30);
            case AZUL:
                return new java.awt.Color(0, 102, 204);
            case AMARILLO:
                return new java.awt.Color(255, 165, 0);
            default:
                return java.awt.Color.GRAY;
        }
    }
}