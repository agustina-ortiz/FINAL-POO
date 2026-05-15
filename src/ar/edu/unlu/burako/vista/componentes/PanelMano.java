package ar.edu.unlu.burako.vista.componentes;

import ar.edu.unlu.burako.modelo.fichas.Ficha;

import javax.swing.*;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;

public class PanelMano extends JPanel {

    private List<PanelFicha> panelesFichas;

    public PanelMano() {
        panelesFichas = new ArrayList<>();
        setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
        setOpaque(false);
    }

    public void mostrarFichas(List<Ficha> fichas) {
        removeAll();
        panelesFichas.clear();

        if (fichas.isEmpty()) {
            JLabel lbl = new JLabel("(sin fichas)");
            lbl.setForeground(new Color(160, 155, 135));
            lbl.setFont(new Font("Arial", Font.ITALIC, 13));
            add(lbl);
        } else {
            int corte = (fichas.size() + 1) / 2;
            add(crearFila(fichas.subList(0, corte)));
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
            panelesFichas.add(pf);
            fila.add(pf);
        }
        return fila;
    }

    public List<Ficha> getFichasSeleccionadas() {
        List<Ficha> seleccionadas = new ArrayList<>();
        for (PanelFicha panel : panelesFichas) {
            if (panel.isSeleccionada()) {
                seleccionadas.add(panel.getFicha());
            }
        }
        return seleccionadas;
    }

    public void limpiarSeleccion() {
        for (PanelFicha panel : panelesFichas) {
            panel.setSeleccionada(false);
        }
    }

    public List<PanelFicha> getPanelesFichas() {
        return panelesFichas;
    }
}
