package ar.edu.unlu.burako.modelo.eventos;

import java.io.Serializable;
import java.util.HashMap;
import java.util.Map;

public class EventoJuego implements Serializable {
    private static final long serialVersionUID = 1L;

    private TipoEvento tipo;
    private String mensaje;
    private Map<String, Object> datos;  // Datos adicionales opcionales

    public EventoJuego(TipoEvento tipo, String mensaje) {
        this.tipo = tipo;
        this.mensaje = mensaje;
        this.datos = new HashMap<>();
    }

    public TipoEvento getTipo() {
        return tipo;
    }

    public String getMensaje() {
        return mensaje;
    }

    // Agrega un dato adicional al evento
    public void agregarDato(String clave, Object valor) {
        datos.put(clave, valor);
    }

    // Obtiene un dato adicional del evento
    public Object getDato(String clave) {
        return datos.get(clave);
    }

    @Override
    public String toString() {
        return tipo + ": " + mensaje;
    }
}