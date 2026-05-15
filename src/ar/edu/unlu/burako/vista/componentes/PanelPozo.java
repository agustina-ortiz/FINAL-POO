package ar.edu.unlu.burako.vista.componentes;

import ar.edu.unlu.burako.modelo.fichas.Ficha;

import javax.swing.*;
import java.awt.*;
import java.util.List;

public class PanelPozo extends JPanel {

    public PanelPozo() {
        setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
        setOpaque(false);
    }

    public void mostrarFichas(List<Ficha> fichas) {
        removeAll();

        if (fichas.isEmpty()) {
            JLabel lblVacio = new JLabel("(vacío)");
            lblVacio.setForeground(new Color(160, 155, 135));
            lblVacio.setFont(new Font("Arial", Font.ITALIC, 13));
            add(lblVacio);
        } else {
            // Primera fila: primera mitad (techo) de las fichas
            int corte = (fichas.size() + 1) / 2;
            add(crearFila(fichas.subList(0, corte)));

            // Segunda fila: el resto (solo si hay más de 1 ficha)
            if (fichas.size() > 1) {
                add(Box.createVerticalStrut(4));
                add(crearFila(fichas.subList(corte, fichas.size())));
            }
        }

        revalidate();
        repaint();
    }

    private JPanel crearFila(List<Ficha> fichas) {
        JPanel fila = new JPanel(new FlowLayout(FlowLayout.LEFT, 4, 2));
        fila.setOpaque(false);
        for (Ficha ficha : fichas) {
            PanelFicha pf = new PanelFicha(ficha);
            pf.setEnabled(false);
            fila.add(pf);
        }
        return fila;
    }
}
