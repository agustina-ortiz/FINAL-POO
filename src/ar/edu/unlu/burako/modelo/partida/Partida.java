package ar.edu.unlu.burako.modelo.partida;

import ar.edu.unlu.burako.modelo.combinaciones.Combinacion;
import ar.edu.unlu.burako.modelo.eventos.*;
import ar.edu.unlu.burako.modelo.fichas.Ficha;
import ar.edu.unlu.burako.modelo.jugador.Jugador;
import ar.edu.unlu.burako.modelo.mazo.Mazo;
import ar.edu.unlu.burako.modelo.mazo.Pozo;
import ar.edu.unlu.rmimvc.observer.ObservableRemoto;

import java.rmi.RemoteException;
import java.util.ArrayList;
import java.util.List;

// representa una partida completa de Burako
// Maneja el flujo del juego, turnos, y condiciones de victoria

public class Partida extends ObservableRemoto implements IPartida {
    private List<Jugador> jugadores;
    private Mazo mazo;
    private Pozo pozo;
    private Turno turnoActual;
    private int indiceJugadorActual;
    private EstadoPartida estado;
    private Jugador ganador;

    public Partida() throws RemoteException {
        super();
        this.jugadores = new ArrayList<>();
        this.mazo = new Mazo();
        this.pozo = new Pozo();
        this.estado = EstadoPartida.ESPERANDO_JUGADORES;
        this.indiceJugadorActual = 0;
    }

    private void notificar(EventoJuego evento) {
        try {
            notificarObservadores(evento);  // metodo de ObservableRemoto
        } catch (RemoteException e) {
            System.err.println("Error al notificar observadores: " + e.getMessage());
        }
    }

    @Override
    public void agregarJugador(Jugador jugador) throws RemoteException {
        if (jugadores.size() >= 4) {
            throw new IllegalStateException("La partida ya tiene el máximo de jugadores");
        }
        jugadores.add(jugador);
    }

    // inicia la partida: reparte fichas, muertos, y establece el primer turno
    @Override
    public void iniciar() throws RemoteException {
        if (jugadores.size() < 2) {
            throw new IllegalStateException("Se necesitan al menos 2 jugadores para iniciar");
        }

        estado = EstadoPartida.EN_CURSO;
        mazo.mezclar();

        // repartir 11 fichas a cada jugador
        for (Jugador jugador : jugadores) {
            List<Ficha> mano = mazo.repartir(11);
            jugador.tomarFichas(mano);
        }

        // Repartir 11 fichas al muerto de cada jugador
        for (Jugador jugador : jugadores) {
            List<Ficha> fichasMuerto = mazo.repartir(11);
            jugador.getMuerto().establecerFichas(fichasMuerto);
        }

        // Poner la primera ficha en el pozo
        Ficha primeraFicha = mazo.tomarFicha();
        pozo.agregar(primeraFicha);

        // Iniciar el primer turno
        indiceJugadorActual = 0;
        turnoActual = new Turno(jugadores.get(indiceJugadorActual));

        notificar(new EventoJuego(TipoEvento.PARTIDA_INICIADA, "La partida ha comenzado"));
        notificar(new EventoJuego(TipoEvento.TURNO_CAMBIADO, "Es el turno de " + turnoActual.getJugador().getNombre()));
    }

    // el jugador actual levanta una ficha del mazo
    @Override
    public void levantarDelMazo() throws RemoteException {
        validarTurno();

        if (!turnoActual.puedeLevantar()) {
            throw new IllegalStateException("El jugador ya levantó una ficha en este turno");
        }

        if (mazo.estaVacio()) {
            throw new IllegalStateException("El mazo está vacío");
        }

        Ficha ficha = mazo.tomarFicha();
        turnoActual.getJugador().tomarFicha(ficha);
        turnoActual.marcarLevanto();

        notificar(new EventoJuego(TipoEvento.FICHA_LEVANTADA,
                turnoActual.getJugador().getNombre() + " levantó una ficha del mazo"));
    }

    // el jugador actual levanta TODAS las fichas del pozo
    @Override
    public void levantarDelPozo() throws RemoteException {
        validarTurno();

        if (!turnoActual.puedeLevantar()) {
            throw new IllegalStateException("El jugador ya levantó una ficha en este turno");
        }

        if (pozo.estaVacio()) {
            throw new IllegalStateException("El pozo está vacío");
        }

        List<Ficha> fichasPozo = pozo.tomarTodas();
        turnoActual.getJugador().tomarFichas(fichasPozo);
        turnoActual.marcarLevanto();

        notificar(new EventoJuego(TipoEvento.POZO_TOMADO,
                turnoActual.getJugador().getNombre() + " levantó el pozo (" + fichasPozo.size() + " fichas)"));
    }

    // el jugador actual baja una combinación
    @Override
    public void bajarCombinacion(Combinacion combinacion) throws RemoteException {
        validarTurno();

        if (!turnoActual.puedeBajarCombinacion()) {
            throw new IllegalStateException("Debes levantar una ficha antes de bajar combinaciones");
        }

        if (combinacion == null || !combinacion.esValida()) {
            throw new IllegalArgumentException("La combinación no es válida");
        }

        // Agregar la combinación a la mesa del jugador
        turnoActual.getJugador().getMesa().agregarCombinacion(combinacion);

        // Remover las fichas de la mano del jugador
        turnoActual.getJugador().getMano().removerFichas(combinacion.getFichas());

        String tipo = combinacion.getClass().getSimpleName();
        notificar(new EventoJuego(
                TipoEvento.COMBINACION_BAJADA,
                turnoActual.getJugador().getNombre() + " bajó una " + tipo + " de " + combinacion.getPuntos() + " puntos"
        ));

        verificarTomarMuerto();
        verificarVictoria();
    }

    // el jugador actual apoya una ficha en una combinación de su mesa
    @Override
    public void apoyarFicha(int indiceCombinacion, Ficha ficha) throws RemoteException {
        validarTurno();

        if (!turnoActual.puedeApoyarFicha()) {
            throw new IllegalStateException("Debes levantar una ficha antes de apoyar");
        }

        Jugador jugador = turnoActual.getJugador();

        if (jugador.getMesa().agregarFichaACombinacion(indiceCombinacion, ficha)) {
            jugador.getMano().removerFicha(ficha);
            notificar(new EventoJuego(TipoEvento.FICHA_APOYADA,
                    jugador.getNombre() + " apoyó una ficha en una combinación"));
            verificarTomarMuerto();
            verificarVictoria();
        } else {
            throw new IllegalArgumentException("No se puede apoyar la ficha en esa combinación");
        }
    }

    // el jugador actual descarta una ficha
    @Override
    public void descartar(int posicionFicha) throws RemoteException {
        validarTurno();

        if (!turnoActual.puedeDescartar()) {
            throw new IllegalStateException("Debes levantar una ficha antes de descartar");
        }

        Ficha fichaDescartada = turnoActual.getJugador().descartarFicha(posicionFicha);
        pozo.agregar(fichaDescartada);
        turnoActual.marcarDescarto();

        notificar(new EventoJuego(
                TipoEvento.FICHA_DESCARTADA,
                turnoActual.getJugador().getNombre() + " descartó una ficha"
        ));

        Jugador jugador = turnoActual.getJugador();

        // si descartó su última ficha y no tomó el muerto, tomarlo ahora
        // (puede jugar esas fichas recién en el próximo turno)
        if (jugador.getMano().estaVacia() && !jugador.tomoMuerto()) {
            jugador.tomarMuerto();
            notificar(new EventoJuego(
                    TipoEvento.MUERTO_TOMADO,
                    jugador.getNombre() + " tomó su muerto"
            ));
        }

        // verificar si el jugador puede terminar (ganó)
        if (jugador.puedeTerminar()) {
            finalizarPartida(jugador);
        } else {
            siguienteTurno();
        }
    }

    // verifica si el jugador debe tomar su muerto automáticamente
    private boolean verificarTomarMuerto() {
        Jugador jugador = turnoActual.getJugador();

        // si no tiene fichas y no tomó el muerto, tomarlo automáticamente
        if (jugador.getMano().estaVacia() && !jugador.tomoMuerto()) {
            jugador.tomarMuerto();
            turnoActual.marcarTomoMuerto();

            notificar(new EventoJuego(
                    TipoEvento.MUERTO_TOMADO,
                    jugador.getNombre() + " tomó su muerto"
            ));
            return true;
        }
        return false;
    }

    // pasa al siguiente turno
    private void siguienteTurno() {
        indiceJugadorActual++;
        if (indiceJugadorActual >= jugadores.size()) {
            indiceJugadorActual = 0;
        }
        turnoActual = new Turno(jugadores.get(indiceJugadorActual));
        notificar(new EventoJuego(
                TipoEvento.TURNO_CAMBIADO,
                "Es el turno de " + turnoActual.getJugador().getNombre()
        ));
    }

    // finaliza la partida
    private void finalizarPartida(Jugador ganador) {
        this.ganador = ganador;
        estado = EstadoPartida.FINALIZADA;

        // ganador: suma sus combinaciones en la mesa
        // perdedor: suma sus combinaciones y resta las fichas que le quedaron en el atril
        for (Jugador jugador : jugadores) {
            int puntosMesa = jugador.getMesa().calcularPuntosTotales();
            if (jugador == ganador) {
                jugador.agregarPuntos(puntosMesa);
            } else {
                int puntosAtril = 0;
                for (Ficha ficha : jugador.getMano().getFichas()) {
                    puntosAtril += ficha.getPuntos();
                }
                jugador.agregarPuntos(puntosMesa - puntosAtril);
            }
        }

        EventoJuego evento = new EventoJuego(
                TipoEvento.PARTIDA_FINALIZADA,
                ganador.getNombre() + " ganó con " + ganador.getPuntos() + " puntos"
        );
        evento.agregarDato("ganador", ganador.getNombre());
        evento.agregarDato("puntos", ganador.getPuntos());
        notificar(evento);
    }

    // valida que se pueda realizar una acción en el turno actual
    private void validarTurno() {
        if (estado != EstadoPartida.EN_CURSO) {
            throw new IllegalStateException("La partida no está en curso");
        }
        if (turnoActual == null) {
            throw new IllegalStateException("No hay turno activo");
        }
    }

    // verifica si el jugador actual ganó la partida
    private void verificarVictoria() {
        Jugador jugador = turnoActual.getJugador();

        if (jugador.puedeTerminar()) {
            finalizarPartida(jugador);
        }
    }

    // getters
    @Override
    public List<Jugador> getJugadores() throws RemoteException {
        return new ArrayList<>(jugadores);
    }

    @Override
    public Jugador getGanador() throws RemoteException {
        return estado == EstadoPartida.FINALIZADA ? ganador : null;
    }

    @Override
    public Mazo getMazo() throws RemoteException {
        return mazo;
    }

    @Override
    public Pozo getPozo() throws RemoteException {
        return pozo;
    }

    @Override
    public Turno getTurnoActual() throws RemoteException {
        return turnoActual;
    }

    @Override
    public boolean jugadorTomoMuertoEnEsteTurno() throws RemoteException {
        return turnoActual != null && turnoActual.tomoMuertoEnEsteTurno();
    }

    @Override
    public Jugador getJugadorActual() throws RemoteException {
        return turnoActual != null ? turnoActual.getJugador() : null;
    }

    @Override
    public EstadoPartida getEstado() throws RemoteException {
        return estado;
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        sb.append("=== PARTIDA DE BURAKO ===\n");
        sb.append("Estado: ").append(estado).append("\n");
        sb.append("Jugadores: ").append(jugadores.size()).append("\n");

        if (estado == EstadoPartida.EN_CURSO) {
            sb.append("\n").append(turnoActual.toString()).append("\n");
            sb.append("\nMazo: ").append(mazo.cantidadFichas()).append(" fichas\n");
            sb.append("Pozo: ").append(pozo.cantidadFichas()).append(" fichas\n");
        }

        return sb.toString();
    }
}
