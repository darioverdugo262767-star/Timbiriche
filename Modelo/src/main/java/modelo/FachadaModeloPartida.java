package modelo;

import java.awt.Color;
import java.util.Collections;
import java.util.List;

/**
 * Entrada unica al modelo. Notifica cambios mediante Observer.
 * Se encarga de delegar las tareas.
 */
public final class FachadaModeloPartida 
        implements IConsultaModelo, IOperacionesModelo {

    /*
    Control al que se le delegan las tareas y gestiona la partida.
    */
    private final ControlPartida controlPartida = new ControlPartida();

    /**
     * Registra la seleccion de un punto en el tablero desde el jugador local.
     * Primer clic selecciona; segundo clic juega (o cancela/corrige).
     * @param x coordenada horizontal.
     * @param y coordenada vertical.
     */
    @Override
    public void seleccionarPunto(int x, int y) {
        controlPartida.seleccionarPunto(x, y);
    }

    /**
     * Inicializa la partida configurando participantes y sus colores.
     * @param nombres Lista con los nombres de los jugadores.
     * @param colores Lista con los colores asignados a los jugadores.
     */
    @Override
    public void setPartida(List<String> nombres, List<Color> colores) {
        controlPartida.setPartida(nombres, colores);
    }
    
    /**
     * Realiza una linea entre dos puntos adyacentes en el tablero.
     * @param jugador nombre del jugador que realizo la linea.
     * @param x1 coordenada horizontal del punto inicial.
     * @param y1 coordenada vertical del punto inicial.
     * @param x2 coordenada horizontal del punto final.
     * @param y2 coordenada vertical del punto final.
     * @return si la jugada se aplico.
     */
    @Override
    public boolean realizarJugada(String jugador, int x1, int y1, int x2, int y2) {
        return controlPartida.realizarJugada(jugador, x1, y1, x2, y2);
    }

    /**
     * Devuelve la instancia de ControlPartida.
     * @return istancia de ControlPartida.
     */
    public ControlPartida getControlPartida() {
        return controlPartida;
    }

    /**
     * Obtiene la instancia de partida.
     * @return Instancia de partida.
     */
    private Partida partida() {
        return controlPartida.getPartida();
    }

    /**
     * Devuelve el tablero de la partida actual.
     * @return tablero de partida actual.
     */
    private Tablero tablero() {
        return partida() == null ? null : partida().getTablero();
    }

    /**
     * Devuelve la cantidad de columnas de nodos del tablero.
     * @return la cantidad de columnas de nodos del tablero.
     */
    @Override
    public int getColumnasNodos() {
        return tablero() == null ? 0 : tablero().getColumnasNodos();
    }

    /**
     * Devuelve la cantidad de filas de nodos del tablero.
     * @return la cantidad de filas de nodos del tablero.
     */
    @Override
    public int getFilasNodos() {
        return tablero() == null ? 0 : tablero().getFilasNodos();
    }

    /**
     * Obtiene la lista de jugadores en la partida actual.
     * @return lista de jugadores en la partida actual.
     */
    @Override
    public List<Jugador> getJugadores() {
        return partida() == null ? Collections.emptyList() : partida().getJugadores();
    }

    /**
     * Obtiene todos los nodos del tablero.
     * @return nodos del tablero.
     */
    @Override
    public List<NodoArbolTablero> getNodos() {
        return tablero() == null ? Collections.emptyList() : tablero().getNodos();
    }

    /**
     * Obtiene todas las líneas posibles del tablero (ocupadas y disponibles).
     * @return líneas posibles del tablero.
     */
    @Override
    public List<Linea> getLineas() {
        return tablero() == null ? Collections.emptyList() : tablero().getLineas();
    }

    /**
     * Obtiene todos los cuadros del tablero.
     * @return los cuadros del tablero.
     */
    @Override
    public List<Cuadro> getCuadros() {
        return tablero() == null ? Collections.emptyList() : tablero().getCuadros();
    }

    /**
     * Devuelve el jugador que posee el turno actual.
     * @return jugador con el turno actual.
     */
    @Override
    public Jugador getTurnoActual() {
        return partida() == null ? null : partida().getTurnoActual();
    }

    /**
     * Obtiene la coordenada horizontal del primer punto seleccionado.
     * @return coordenada x.
     */
    @Override
    public Integer getXPuntoSeleccionado() {
        return controlPartida.getxPuntoSeleccionado();
    }

    /**
     * Obtiene la coordenada vertical del primer punto seleccionado.
     * @return coordenada y.
     */
    @Override
    public Integer getYPuntoSeleccionado() {
        return controlPartida.getyPuntoSeleccionado();
    }

    /**
     * Indica si la partida ha concluido.
     * @return si la partida ha finalizado.
     */
    @Override
    public boolean estaFinalizada() {
        return partida() != null && partida().estaFinalizada();
    }

    /**
     * Devuelve la lista de ganadores.
     * @return lista de ganadores
     */
    @Override
    public List<Jugador> getGanadores() {
        return partida() == null ? Collections.emptyList() : partida().determinarGanadores();
    }
}
