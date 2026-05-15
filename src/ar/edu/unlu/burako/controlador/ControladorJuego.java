package ar.edu.unlu.burako.controlador;

import ar.edu.unlu.burako.modelo.combinaciones.Combinacion;
import ar.edu.unlu.burako.modelo.eventos.EventoJuego;
import ar.edu.unlu.burako.modelo.fichas.Ficha;
import ar.edu.unlu.burako.modelo.jugador.Jugador;
import ar.edu.unlu.burako.modelo.partida.EstadoPartida;
import ar.edu.unlu.burako.modelo.partida.IPartida;
import ar.edu.unlu.burako.modelo.partida.Partida;
import ar.edu.unlu.burako.persistencia.RankingJugadores;
import ar.edu.unlu.burako.vista.IVista;
import ar.edu.unlu.burako.vista.VistaConsola;
import ar.edu.unlu.burako.vista.VistaGrafica;
import ar.edu.unlu.rmimvc.cliente.IControladorRemoto;
import ar.edu.unlu.rmimvc.observer.IObservableRemoto;
import ar.edu.unlu.rmimvc.observer.IObservadorRemoto;

import java.rmi.RemoteException;
import java.util.ArrayList;
import java.util.List;

// maneja la interacción entre el modelo (partida) y la vista (consola)

public class ControladorJuego implements IControladorRemoto, IControladorVistaGrafica {
    private IPartida partida;
    private IVista vista;
    private RankingJugadores ranking;
    private Jugador miJugador;

    public ControladorJuego(IVista vista){
        this.vista = vista;
        this.ranking = new RankingJugadores();
    }

    @Override
    public <T extends IObservableRemoto> void setModeloRemoto(T modeloRemoto) throws RemoteException {
        this.partida = (IPartida) modeloRemoto;
    }

    @Override
    public void actualizar(IObservableRemoto observableRemoto, Object cambio) throws RemoteException {
        vista.actualizar(observableRemoto, cambio);
        if (vista instanceof VistaGrafica) {
            actualizarVistaGrafica();
        }
    }

    private void actualizarVistaGrafica() {
        if (miJugador == null || partida == null) return;
        try {
            Jugador yo = obtenerJugadorActualizado(miJugador.getNombre());
            if (yo != null) {
                vista.mostrarMano(yo.getMano().getFichas());
                vista.mostrarMesa(yo);
                vista.mostrarPozo(partida.getPozo().verFichas());
            }
            for (Jugador j : partida.getJugadores()) {
                if (!j.getNombre().equals(miJugador.getNombre())) {
                    vista.mostrarMesa(j);
                }
            }
        } catch (RemoteException e) {
            System.err.println("Error al actualizar vista gráfica: " + e.getMessage());
        }
    }

    //iniciar juego local, sin red
    public void iniciarJuegoLocal() {
        try {
            this.partida = new Partida();

            // registrar la vista como observadora para recibir eventos del modelo
            partida.agregarObservador(vista);

            vista.mostrarMensaje("=== BIENVENIDO A BURAKO (MODO LOCAL) ===");

            mostrarRanking();
            configurarJugadores();

            partida.iniciar();
            vista.mostrarMensaje("¡Partida iniciada!");

            jugar();
        } catch (RemoteException e) {
            System.err.println("❌ Error al iniciar el juego: " + e.getMessage());
            e.printStackTrace();
        }
    }

    // inicia el juego remoto
    public void iniciarJuegoRemoto() {
        try {
            vista.mostrarMensaje("=== BIENVENIDO A BURAKO (MODO EN RED) ===");

            String nombre = vista.solicitarEntrada("Ingresa tu nombre");
            miJugador = new Jugador(nombre);

            if (vista instanceof VistaGrafica) {
                ((VistaGrafica) vista).setNombreJugador(nombre);
            }

            partida.agregarJugador(miJugador);

            // registrar la vista como observadora adicional; si falla (ej. por serialización)
            // no importa: el controlador ya está registrado por la librería y reenvía los eventos
            try {
                partida.agregarObservador((IObservadorRemoto) vista);
            } catch (Exception e) {
                System.err.println("Aviso: vista no registrada directamente como observadora: " + e.getMessage());
            }

            vista.mostrarMensaje("Esperando a que el servidor inicie la partida...");

            while (partida.getEstado() != EstadoPartida.EN_CURSO) {
                Thread.sleep(500);
            }

            vista.mostrarMensaje("¡Partida iniciada!");

            jugar();

        } catch (RemoteException e) {
            // ← CAMBIAR: No uses vista.mostrarError() aquí
            System.err.println("Error de conexión: " + e.getMessage());
            e.printStackTrace();

        } catch (InterruptedException e) {
            System.err.println("Error de espera: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private void configurarJugadores(){
        try {
            int cantidadJugadores = vista.solicitarOpcion("¿Cuántos jugadores?", 2, 4);

            for (int i = 1; i <= cantidadJugadores; i++) {
                String nombre = vista.solicitarEntrada("Nombre del jugador " + i);
                partida.agregarJugador(new Jugador(nombre));
            }
        } catch (RemoteException e) {
            // ← CAMBIAR
            System.err.println("Error al configurar jugadores: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private void jugar(){
        try {
            while (partida.getEstado() == EstadoPartida.EN_CURSO) {
                ejecutarTurno();
            }

            if (partida.getEstado() == EstadoPartida.FINALIZADA) {
                Jugador ganador = partida.getGanador();

                if (ganador != null) {
                    actualizarRanking(ganador);

                    if (vista instanceof VistaGrafica) {
                        StringBuilder sb = new StringBuilder();
                        sb.append(ganador.getNombre().toUpperCase()).append(" GANÓ LA PARTIDA!\n");
                        sb.append("Puntos: ").append(ganador.getPuntos()).append("\n\n");
                        sb.append("=== PUNTOS FINALES ===\n");
                        for (Jugador jugador : partida.getJugadores()) {
                            sb.append(jugador.getNombre()).append(": ").append(jugador.getPuntos()).append(" pts\n");
                        }
                        if (!ranking.estaVacio()) {
                            sb.append(ranking.toString());
                        }
                        vista.mostrarDialogo("PARTIDA TERMINADA", sb.toString());
                    } else {
                        vista.mostrarGanador(ganador);
                        vista.mostrarMensaje("=== PUNTOS FINALES ===");
                        for (Jugador jugador : partida.getJugadores()) {
                            vista.mostrarMensaje(jugador.getNombre() + ": " + jugador.getPuntos() + " puntos");
                        }
                        mostrarRanking();
                    }
                }
            }
        } catch (RemoteException e) {
            System.err.println("Error de conexión durante el juego: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private void actualizarRanking(Jugador ganador) {
        try {
            boolean entroAlRanking = ranking.agregarJugador(ganador.getNombre(), ganador.getPuntos());

            if (entroAlRanking) {
                vista.mostrarMensaje("🎉 ¡" + ganador.getNombre() + " entró al TOP 5!");
            } else {
                vista.mostrarMensaje("No alcanzó para entrar al TOP 5 esta vez.");
            }
        } catch (RemoteException e) {
            System.err.println("Error al actualizar ranking: " + e.getMessage());
        }
    }

    private void mostrarRanking() throws RemoteException {
        if (!ranking.estaVacio()) {
            vista.mostrarMensaje(ranking.toString());
            vista.esperarEnter();
        }
    }

    // turno completo de un jugador
    private void ejecutarTurno() {
        try {
            Jugador jugadorActual = partida.getJugadorActual();

            // En modo local miJugador es null: siempre es el turno del jugador activo
            boolean modoLocal = miJugador == null;
            boolean esMiTurno = modoLocal || jugadorActual.getNombre().equals(miJugador.getNombre());

            // Referencia al jugador activo: en local es el que tiene el turno; en red es el propio
            Jugador jugadorReferencia = modoLocal ? jugadorActual : miJugador;

            vista.limpiarPantalla();

            if (esMiTurno) {
                vista.mostrarMensaje(">>> ES TU TURNO: " + jugadorActual.getNombre().toUpperCase());
            } else {
                vista.mostrarMensaje(">>> TURNO DE: " + jugadorActual.getNombre().toUpperCase() + " (esperando...)");
            }

            if (partida.jugadorTomoMuertoEnEsteTurno()) {
                if (esMiTurno) {
                    vista.mostrarMensaje("¡Tomaste tu muerto automáticamente! (11 fichas nuevas)");
                } else {
                    vista.mostrarMensaje(jugadorActual.getNombre() + " tomó su muerto");
                }
            }

            // siempre mostrar el estado del jugador (mano, mesa, pozo) al inicio del turno
            mostrarEstadoJugador(jugadorReferencia);

            if (esMiTurno) {
                if (vista instanceof VistaGrafica) {
                    // VistaGrafica usa botones; habilitar y esperar a que el turno cambie
                    vista.mostrarMenuAcciones();
                    String nombreActual = jugadorActual.getNombre();
                    while (partida.getEstado() == EstadoPartida.EN_CURSO &&
                            partida.getJugadorActual().getNombre().equals(nombreActual)) {
                        Thread.sleep(500);
                    }
                } else {
                    boolean turnoTerminado = false;
                    while (!turnoTerminado && partida.getEstado() == EstadoPartida.EN_CURSO) {
                        vista.mostrarMenuAcciones(); // se muestra UNA sola vez por iteración
                        int opcion = vista.solicitarOpcion("Elige una opción", 1, 6);
                        try {
                            turnoTerminado = ejecutarAccion(opcion, jugadorReferencia);
                        } catch (Exception e) {
                            vista.mostrarError(e.getMessage());
                        }
                    }
                }
            } else {
                vista.mostrarMensaje("Esperando a que " + jugadorActual.getNombre() + " termine su turno...");

                String nombreActual = jugadorActual.getNombre();
                while (partida.getEstado() == EstadoPartida.EN_CURSO &&
                        partida.getJugadorActual().getNombre().equals(nombreActual)) {
                    Thread.sleep(1000);
                }
            }

        } catch (RemoteException e) {
            System.err.println("Error de conexión: " + e.getMessage());
            e.printStackTrace();

        } catch (InterruptedException e) {
            System.err.println("Error de espera: " + e.getMessage());
            e.printStackTrace();
        }
    }

    //ejecuta una accion del menu. devuelve true si el turno terminó (descartó)
    private boolean ejecutarAccion(int opcion, Jugador jugador) throws RemoteException {
        switch (opcion) {
            case 1:
                levantarDelMazo();
                return false;

            case 2:
                levantarDelPozo();
                return false;

            case 3:
                bajarCombinacion(jugador);
                return false;

            case 4:
                apoyarFicha(jugador);
                return false;

            case 5:
                mostrarEstadoCompleto();
                return false;

            case 6:
                descartar(jugador);
                return true;  // Termina el turno

            default:
                vista.mostrarError("Opción inválida");
                return false;
        }
    }

    private void levantarDelMazo() throws RemoteException {
        partida.levantarDelMazo();
        vista.mostrarMensaje("Levantaste una ficha del mazo");
        mostrarEstadoJugador(partida.getJugadorActual());
    }

    private void levantarDelPozo() throws RemoteException {
        int cantidadFichas = partida.getPozo().cantidadFichas();
        partida.levantarDelPozo();
        vista.mostrarMensaje("Levantaste " + cantidadFichas + " fichas del pozo");
        mostrarEstadoJugador(partida.getJugadorActual());
    }

    private void bajarCombinacion(Jugador jugador) throws RemoteException {
        Jugador jugadorActualizado = obtenerJugadorActualizado(jugador.getNombre());
        if (jugadorActualizado == null) {
            vista.mostrarError("Error: no se pudo obtener el jugador actualizado");
            return;
        }

        vista.mostrarMano(jugadorActualizado.getMano().getFichas());

        String entrada = vista.solicitarEntrada("Números de fichas en orden separados por espacios (ej: 1 2 3) — 0 para cancelar");
        if (entrada.trim().equals("0") || entrada.trim().isEmpty()) {
            vista.mostrarMensaje("Acción cancelada.");
            return;
        }
        String[] posiciones = entrada.split("\\s+");

        List<Ficha> fichasSeleccionadas = new ArrayList<>();
        for (String pos : posiciones) {
            try {
                int posicion = Integer.parseInt(pos.trim()) - 1; // el usuario cuenta desde 1
                if (posicion < 0 || posicion >= jugadorActualizado.getMano().cantidadFichas()) {
                    vista.mostrarError("Número inválido: " + (posicion + 1));
                    return;
                }
                fichasSeleccionadas.add(jugadorActualizado.getMano().obtenerFicha(posicion));
            } catch (Exception e) {
                vista.mostrarError("Número inválido: " + pos);
                return;
            }
        }

        Combinacion combinacion = Combinacion.crear(fichasSeleccionadas);

        if (combinacion == null) {
            vista.mostrarError("Las fichas no forman una combinación válida");
            return;
        }

        boolean muertoAntesBajar = partida.jugadorTomoMuertoEnEsteTurno();
        partida.bajarCombinacion(combinacion);

        String tipo = combinacion.getClass().getSimpleName();
        vista.mostrarMensaje("✅ Bajaste una " + tipo + " de " + combinacion.getPuntos() + " puntos");

        if (!muertoAntesBajar && partida.jugadorTomoMuertoEnEsteTurno()) {
            vista.mostrarMensaje("🎁 ¡Tomaste tu muerto! (11 fichas nuevas)");
        }

        mostrarEstadoJugador(jugador);
    }

    private void apoyarFicha(Jugador jugador) throws RemoteException {
        Jugador jugadorActualizado = obtenerJugadorActualizado(jugador.getNombre());
        if (jugadorActualizado == null) {
            vista.mostrarError("Error: no se pudo obtener el jugador actualizado");
            return;
        }
        if (jugadorActualizado.getMesa().estaVacia()) {
            vista.mostrarError("No tienes combinaciones en tu mesa");
            return;
        }

        vista.mostrarMesa(jugadorActualizado);
        vista.mostrarMano(jugadorActualizado.getMano().getFichas());

        int indiceCombinacion = vista.solicitarOpcion("¿En qué combinación apoyar? (0=cancelar)", 0, jugadorActualizado.getMesa().cantidadCombinaciones()) - 1;
        if (indiceCombinacion < 0) { vista.mostrarMensaje("Acción cancelada."); return; }

        int indiceFicha = vista.solicitarOpcion("¿Qué ficha apoyar? (0=cancelar)", 0, jugadorActualizado.getMano().cantidadFichas()) - 1;
        if (indiceFicha < 0) { vista.mostrarMensaje("Acción cancelada."); return; }

        Ficha ficha = jugadorActualizado.getMano().obtenerFicha(indiceFicha);
        boolean muertoAntesApoyar = partida.jugadorTomoMuertoEnEsteTurno();
        partida.apoyarFicha(indiceCombinacion, ficha);

        vista.mostrarMensaje("✅ Ficha apoyada exitosamente");

        if (!muertoAntesApoyar && partida.jugadorTomoMuertoEnEsteTurno()) {
            vista.mostrarMensaje("🎁 ¡Tomaste tu muerto! (11 fichas nuevas)");
        }

        mostrarEstadoJugador(jugador);
    }

    private void descartar(Jugador jugador) throws RemoteException {
        Jugador jugadorActualizado = obtenerJugadorActualizado(jugador.getNombre());
        if (jugadorActualizado == null) {
            vista.mostrarError("Error: no se pudo obtener el jugador actualizado");
            return;
        }
        vista.mostrarMano(jugadorActualizado.getMano().getFichas());
        if (jugadorActualizado.getMano().cantidadFichas() == 0) {
            vista.mostrarError("No tienes fichas para descartar");
            return;
        }
        int posicion = vista.solicitarOpcion("¿Qué ficha descartas? (0=cancelar)", 0, jugadorActualizado.getMano().cantidadFichas()) - 1;
        if (posicion < 0) { vista.mostrarMensaje("Acción cancelada."); return; }

        partida.descartar(posicion);
        vista.mostrarMensaje("Descartaste y terminaste tu turno");
        vista.esperarEnter();
    }

    private void mostrarEstadoJugador(Jugador jugador) throws RemoteException {
        Jugador jugadorActualizado = null;
        for (Jugador j : partida.getJugadores()) {
            if (j.getNombre().equals(jugador.getNombre())) {
                jugadorActualizado = j;
                break;
            }
        }

        if (jugadorActualizado != null) {
            vista.mostrarMano(jugadorActualizado.getMano().getFichas());
            vista.mostrarMesa(jugadorActualizado);
            vista.mostrarPozo(partida.getPozo().verFichas());
            vista.mostrarMensaje("Fichas en el mazo: " + partida.getMazo().cantidadFichas());
            vista.mostrarMensaje("Tomó muerto: " + (jugadorActualizado.tomoMuerto() ? "Sí" : "No"));
        }
    }

    private void mostrarEstadoCompleto() throws RemoteException {
        // solo castear si es modo local; en modo red el stub no es una Partida
        if (partida instanceof Partida) {
            vista.mostrarEstadoPartida((Partida) partida);
        }

        for (Jugador jugador : partida.getJugadores()) {
            vista.mostrarMesa(jugador);
        }

        vista.esperarEnter();
    }

    private Jugador obtenerJugadorActualizado(String nombre) throws RemoteException {
        for (Jugador j : partida.getJugadores()) {
            if (j.getNombre().equals(nombre)) {
                return j;
            }
        }
        return null;
    }

    // implementación de IControladorVistaGrafica

    private void mostrarErrorVista(String mensaje) {
        try {
            vista.mostrarError(mensaje != null ? mensaje : "Error desconocido");
        } catch (RemoteException ex) {
            System.err.println(ex.getMessage());
        }
    }

    @Override
    public void onLevantarMazo() {
        try {
            levantarDelMazo();
            if (vista instanceof VistaGrafica) {
                ((VistaGrafica) vista).habilitarParaJugar(); // cuando el jug levanta habilita bajar/apoyar/descasrtar
            }
        } catch (Exception e) {
            mostrarErrorVista(e.getMessage());
        }
    }

    @Override
    public void onLevantarPozo() {
        try {
            levantarDelPozo();
            if (vista instanceof VistaGrafica) {
                ((VistaGrafica) vista).habilitarParaJugar();
            }
        } catch (Exception e) {
            mostrarErrorVista(e.getMessage());
        }
    }

    @Override
    public void onBajarCombinacion() {
        try {
            bajarCombinacionGrafica();
        } catch (Exception e) {
            mostrarErrorVista(e.getMessage());
        }
    }

    @Override
    public void onApoyarFicha() {
        try {
            apoyarFichaGrafica();
        } catch (Exception e) {
            mostrarErrorVista(e.getMessage());
        }
    }

    @Override
    public void onDescartar() {
        try {
            descartarGrafica();
        } catch (Exception e) {
            mostrarErrorVista(e.getMessage());
        }
    }

    @Override
    public void onVerTop5() {
        try {
            String contenido = ranking.estaVacio()
                    ? "El ranking está vacío. ¡Sé el primero en jugar!"
                    : ranking.toString();
            vista.mostrarDialogo("TOP 5 JUGADORES", contenido);
        } catch (Exception e) {
            mostrarErrorVista(e.getMessage());
        }
    }

    //  métodos específicos para vista gráfica

    private void bajarCombinacionGrafica() throws RemoteException {
        if (!(vista instanceof VistaGrafica)) {
            // si no es vista gráfica, usar el metodo normal
            bajarCombinacion(miJugador);
            return;
        }

        VistaGrafica vistaGraf = (VistaGrafica) vista;
        List<Ficha> fichasSeleccionadas = vistaGraf.getPanelMano().getFichasSeleccionadas();

        if (fichasSeleccionadas.isEmpty()) {
            vista.mostrarError("Debes seleccionar fichas haciendo click en ellas");
            return;
        }

        Combinacion combinacion = Combinacion.crear(fichasSeleccionadas);

        if (combinacion == null) {
            vista.mostrarError("Las fichas seleccionadas no forman una combinación válida");
            vistaGraf.getPanelMano().limpiarSeleccion();
            return;
        }

        boolean muertoAntesBajarGraf = partida.jugadorTomoMuertoEnEsteTurno();
        partida.bajarCombinacion(combinacion);

        String tipo = combinacion.getClass().getSimpleName();
        vista.mostrarMensaje("✅ Bajaste una " + tipo + " de " + combinacion.getPuntos() + " puntos");

        vistaGraf.getPanelMano().limpiarSeleccion();

        if (!muertoAntesBajarGraf && partida.jugadorTomoMuertoEnEsteTurno()) {
            vista.mostrarMensaje("¡Tomaste el muerto! (11 fichas nuevas)");
        }

        mostrarEstadoJugador(miJugador);
    }

    private void apoyarFichaGrafica() throws RemoteException {
        if (!(vista instanceof VistaGrafica)) {
            apoyarFicha(miJugador);
            return;
        }

        VistaGrafica vistaGraf = (VistaGrafica) vista;

        Jugador jugadorActualizado = obtenerJugadorActualizado(miJugador.getNombre());
        if (jugadorActualizado == null || jugadorActualizado.getMesa().estaVacia()) {
            vista.mostrarError("No tienes combinaciones en tu mesa");
            return;
        }

        List<Ficha> fichasSeleccionadas = vistaGraf.getPanelMano().getFichasSeleccionadas();

        if (fichasSeleccionadas.size() != 1) {
            vista.mostrarError("Debes seleccionar exactamente UNA ficha");
            return;
        }

        // 0 = cancelar; 1..N = combinación válida (se convierte a 0-based)
        int indiceCombinacion = vista.solicitarOpcion(
                "¿En qué combinación apoyar? (0=cancelar)",
                0,
                jugadorActualizado.getMesa().cantidadCombinaciones()
        ) - 1;
        if (indiceCombinacion < 0) {
            vista.mostrarMensaje("Acción cancelada.");
            vistaGraf.getPanelMano().limpiarSeleccion();
            return;
        }

        Ficha ficha = fichasSeleccionadas.get(0);
        boolean muertoAntesApoyarGraf = partida.jugadorTomoMuertoEnEsteTurno();
        partida.apoyarFicha(indiceCombinacion, ficha);

        vista.mostrarMensaje("✅ Ficha apoyada exitosamente");
        vistaGraf.getPanelMano().limpiarSeleccion();

        if (!muertoAntesApoyarGraf && partida.jugadorTomoMuertoEnEsteTurno()) {
            vista.mostrarMensaje("¡Tomaste el muerto!");
        }

        mostrarEstadoJugador(miJugador);
    }

    private void descartarGrafica() throws RemoteException {
        if (!(vista instanceof VistaGrafica)) {
            descartar(miJugador);
            return;
        }

        VistaGrafica vistaGraf = (VistaGrafica) vista;
        List<Ficha> fichasSeleccionadas = vistaGraf.getPanelMano().getFichasSeleccionadas();

        if (fichasSeleccionadas.size() != 1) {
            vista.mostrarError("Debes seleccionar exactamente UNA ficha para descartar");
            return;
        }

        Jugador jugadorActualizado = obtenerJugadorActualizado(miJugador.getNombre());
        if (jugadorActualizado == null) {
            vista.mostrarError("Error: no se pudo obtener el jugador");
            return;
        }

        Ficha fichaSeleccionada = fichasSeleccionadas.get(0);
        int posicion = -1;
        List<Ficha> mano = jugadorActualizado.getMano().getFichas();

        for (int i = 0; i < mano.size(); i++) {
            if (mano.get(i).equals(fichaSeleccionada)) {
                posicion = i;
                break;
            }
        }

        if (posicion == -1) {
            vista.mostrarError("No se pudo encontrar la ficha seleccionada");
            return;
        }

        partida.descartar(posicion);
        vista.mostrarMensaje("✅ Descartaste y terminaste tu turno");
        vistaGraf.getPanelMano().limpiarSeleccion();
    }
}
