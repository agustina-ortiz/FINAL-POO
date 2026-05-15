package ar.edu.unlu.burako.persistencia;

import java.io.*;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

//top 5 ranking de jugadores
public class RankingJugadores {
    private static final String ARCHIVO_RANKING = "ranking.dat";
    private static final int TAMANIO_TOP = 5;

    private List<RegistroJugador> ranking;

    public RankingJugadores() {
        this.ranking = new ArrayList<>();
        cargar();
    }

    //agrega un jugador al ranking si califica para el top 5

    public boolean agregarJugador(String nombre, int puntos) {
        RegistroJugador nuevoRegistro = new RegistroJugador(nombre, puntos);
        ranking.add(nuevoRegistro);

        // ordenar por puntos
        ranking.sort(Comparator.comparingInt(RegistroJugador::getPuntos).reversed());

        // Mantener solo el top 5
        if (ranking.size() > TAMANIO_TOP) {
            ranking = new ArrayList<>(ranking.subList(0, TAMANIO_TOP));
        }

        guardar();
        return ranking.contains(nuevoRegistro);
    }

    // obtener top 5
    public List<RegistroJugador> getTop5() {
        return new ArrayList<>(ranking);
    }

    public boolean calificaParaTop5(int puntos) {
        if (ranking.size() < TAMANIO_TOP) {
            return true;
        }

        int puntosMinimos = ranking.get(ranking.size() - 1).getPuntos();
        return puntos > puntosMinimos;
    }

    // guarda el ranking en un archivo

    public void guardar() {
        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(ARCHIVO_RANKING))) {
            oos.writeObject(ranking);
            System.out.println("✅ Ranking guardado exitosamente");
        } catch (IOException e) {
            System.err.println("❌ Error al guardar el ranking: " + e.getMessage());
        }
    }

    // cargar el ranking desde el archivo

    @SuppressWarnings("unchecked")
    public void cargar() {
        File archivo = new File(ARCHIVO_RANKING);

        if (!archivo.exists()) {
            System.out.println("📄 No existe archivo de ranking previo. Se creará uno nuevo.");
            return;
        }

        try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(ARCHIVO_RANKING))) {
            ranking = (List<RegistroJugador>) ois.readObject();
            System.out.println("✅ Ranking cargado exitosamente");
        } catch (IOException | ClassNotFoundException e) {
            System.err.println("❌ Error al cargar el ranking: " + e.getMessage());
            ranking = new ArrayList<>();
        }
    }

    // limpia el ranking

    public void limpiar() {
        ranking.clear();
        guardar();
    }

    public boolean estaVacio() {
        return ranking.isEmpty();
    }

    @Override
    public String toString() {
        if (ranking.isEmpty()) {
            return "Ranking vacío";
        }

        StringBuilder sb = new StringBuilder();
        sb.append("TOP 5 — MEJORES JUGADORES\n");
        sb.append("─".repeat(30)).append("\n");

        for (int i = 0; i < ranking.size(); i++) {
            RegistroJugador registro = ranking.get(i);
            sb.append(String.format("%d. %s\n", i + 1, registro.toString()));
        }

        sb.append("─".repeat(30)).append("\n");
        return sb.toString();
    }
}