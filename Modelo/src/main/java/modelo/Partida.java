package modelo;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Partida: jugadores, turnos, tablero y cierre de juego.
 */
public final class Partida {

    /*
    Lista de jugadores participantes en la partida.
    */
    private final List<Jugador> jugadores;
    
    /*
    Jugador que posee el turno actual.
    */
    private Jugador turnoActual;
    
    /*
    Tablero asociado a la partida.
    */
    private final Tablero tablero;
    
    /*
    Indica si la partida ya terminó.
    */
    private boolean finalizada;

    /**
     * Construye una nueva partida.
     * @param jugadores lista de 2 a 4 jugadores.
     * @param tablero tablero de juego.
     */
    public Partida(List<Jugador> jugadores, Tablero tablero) {
        if (jugadores == null || jugadores.size() < 2 || jugadores.size() > 4 || tablero == null) {
            throw new IllegalArgumentException("Se requieren entre 2 y 4 jugadores y un tablero");
        }
        this.jugadores = new ArrayList<>(jugadores);
        this.tablero = tablero;
        this.turnoActual = jugadores.get(0);
    }

    /**
     * Obtiene la lista inmutable de jugadores.
     * @return lista de jugadores.
     */
    public List<Jugador> getJugadores() {
        return Collections.unmodifiableList(jugadores);
    }

    /**
     * Obtiene el jugador con el turno actual.
     * @return jugador en turno.
     */
    public Jugador getTurnoActual() {
        return turnoActual;
    }

    /**
     * Asigna el turno actual a un jugador.
     * @param jugador jugador que recibirá el turno.
     */
    public void setTurnoActual(Jugador jugador) {
        if (!jugadores.contains(jugador)) {
            throw new IllegalArgumentException("Jugador ajeno a la partida");
        }
        turnoActual = jugador;
    }

    /**
     * Obtiene el tablero de la partida.
     * @return tablero de juego.
     */
    public Tablero getTablero() {
        return tablero;
    }

    /**
     * Indica si la partida ha finalizado.
     * @return true si terminó, false en caso contrario.
     */
    public boolean estaFinalizada() {
        return finalizada;
    }

    /**
     * Marca la partida como finalizada.
     */
    public void finalizarPartida() {
        finalizada = true;
    }

    /**
     * Suma puntos al jugador del turno actual.
     * @param puntos cantidad de puntos a sumar.
     */
    public void sumarPuntos(int puntos) {
        if (puntos < 0) {
            throw new IllegalArgumentException("Puntos negativos");
        }
        turnoActual.setPuntuacion(turnoActual.getPuntuacion() + puntos);
    }

    /**
     * Determina el o los ganadores según la puntuación máxima.
     * En caso de empate se devuelve la lista de jugadores empatados.
     * @return lista inmutable de ganadores.
     */
    public List<Jugador> determinarGanadores() {
        int maximo = Integer.MIN_VALUE;
        List<Jugador> ganadores = new ArrayList<>();
        for (Jugador jugador : jugadores) {
            if (jugador.getPuntuacion() > maximo) {
                ganadores.clear();
                maximo = jugador.getPuntuacion();
            }
            if (jugador.getPuntuacion() == maximo) {
                ganadores.add(jugador);
            }
        }
        return Collections.unmodifiableList(ganadores);
    }
    
    /**
     * Elimina un jugador de la partida.
     * @param jugador jugador a remover.
     * @return true si fue eliminado, false si no existía.
     */
    public boolean eliminarJugador(Jugador jugador) {
        return jugadores.remove(jugador);
    }
}
