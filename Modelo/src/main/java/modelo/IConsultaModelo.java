package modelo;

import java.util.List;

/**
 * API de consulta de entidades del dominio; solo la capa Presentacion la usa.
 */
public interface IConsultaModelo {

    /**
     * Devuelve la cantidad de columnas de nodos del tablero.
     * @return la cantidad de columnas de nodos del tablero.
     */
    int getColumnasNodos();

    /**
     * Devuelve la cantidad de filas de nodos del tablero.
     * @return la cantidad de filas de nodos del tablero.
     */
    int getFilasNodos();

    /**
     * Obtiene la lista de jugadores en la partida actual.
     * @return lista de jugadores en la partida actual.
     */
    List<Jugador> getJugadores();

    /**
     * Obtiene todos los nodos del tablero.
     * @return nodos del tablero.
     */
    List<NodoArbolTablero> getNodos();

    /**
     * Obtiene todas las líneas posibles del tablero (ocupadas y disponibles).
     * @return líneas posibles del tablero.
     */
    List<Linea> getLineas();

    /**
     * Obtiene todos los cuadros del tablero.
     * @return los cuadros del tablero.
     */
    List<Cuadro> getCuadros();

    /**
     * Devuelve el jugador que posee el turno actual.
     * @return jugador con el turno actual.
     */
    Jugador getTurnoActual();
    
    /**
     * Obtiene la coordenada horizontal del primer punto seleccionado.
     * @return coordenada x.
     */
    Integer getXPuntoSeleccionado();

    /**
     * Obtiene la coordenada vertical del primer punto seleccionado.
     * @return coordenada y.
     */
    Integer getYPuntoSeleccionado();

    /**
     * Indica si la partida ha concluido.
     * @return si la partida ha finalizado.
     */
    boolean estaFinalizada();

    /**
     * Devuelve la lista de ganadores.
     * @return lista de ganadores
     */
    List<Jugador> getGanadores();
}
