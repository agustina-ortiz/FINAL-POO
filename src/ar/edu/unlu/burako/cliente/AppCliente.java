package ar.edu.unlu.burako.cliente;

import ar.edu.unlu.burako.controlador.ControladorJuego;
import ar.edu.unlu.burako.vista.VistaConsolaGrafica;
import ar.edu.unlu.rmimvc.RMIMVCException;
import ar.edu.unlu.rmimvc.Util;
import ar.edu.unlu.rmimvc.cliente.Cliente;
import ar.edu.unlu.burako.vista.IVista;
import ar.edu.unlu.burako.vista.VistaGrafica;

import javax.swing.*;
import java.rmi.RemoteException;
import java.util.ArrayList;

public class AppCliente {
    public static void main(String[] args) {
        //seleccionar tipo de vista
        String[] opciones = {"Vista Gráfica", "Vista Consola Gráfica"};
        int tipoVista = JOptionPane.showOptionDialog(
                null,
                "Selecciona el tipo de vista:",
                "Tipo de Vista",
                JOptionPane.DEFAULT_OPTION,
                JOptionPane.QUESTION_MESSAGE,
                null,
                opciones,
                opciones[0]
        );

        if (tipoVista == -1) return;

        ArrayList<String> ips = Util.getIpDisponibles();

        String ip = (String) JOptionPane.showInputDialog(
                null, "IP del cliente", "IP",
                JOptionPane.QUESTION_MESSAGE, null, ips.toArray(), null);
        if (ip == null) return;

        String port = (String) JOptionPane.showInputDialog(
                null, "Puerto del cliente", "Puerto",
                JOptionPane.QUESTION_MESSAGE, null, null, 9999);
        if (port == null) return;

        String ipServidor = (String) JOptionPane.showInputDialog(
                null, "IP del servidor", "IP Servidor",
                JOptionPane.QUESTION_MESSAGE, null, null, null);
        if (ipServidor == null) return;

        String portServidor = (String) JOptionPane.showInputDialog(
                null, "Puerto del servidor", "Puerto Servidor",
                JOptionPane.QUESTION_MESSAGE, null, null, 8888);
        if (portServidor == null) return;


        IVista vista;
        ControladorJuego controlador;

        switch (tipoVista) {
            case 0:
                VistaGrafica vistaGrafica = new VistaGrafica();
                controlador = new ControladorJuego(vistaGrafica);
                vistaGrafica.setControlador(controlador);
                vistaGrafica.mostrar();
                vista = vistaGrafica;
                break;

            case 1:
            default:
                VistaConsolaGrafica vistaConsolaGrafica = new VistaConsolaGrafica();
                controlador = new ControladorJuego(vistaConsolaGrafica);
                vistaConsolaGrafica.mostrar();
                vista = vistaConsolaGrafica;
                break;
        }

        // Resto igual
        final IVista vistaFinal = vista;
        final ControladorJuego controladorFinal = controlador;

        new Thread(() -> {
            try {
                Thread.sleep(500);

                Cliente cliente = new Cliente(ip, Integer.parseInt(port), ipServidor, Integer.parseInt(portServidor));

                cliente.iniciar(controladorFinal);
                vistaFinal.mostrarMensaje("Cliente conectado al servidor " + ipServidor + ":" + portServidor);

                controladorFinal.iniciarJuegoRemoto();

            } catch (RemoteException e) {
                e.printStackTrace();
                System.err.println("Error de conexión: " + e.getMessage());

            } catch (RMIMVCException e) {
                e.printStackTrace();
                System.err.println("Error RMI: " + e.getMessage());

            } catch (InterruptedException e) {
                e.printStackTrace();
            }
        }).start();
    }
}