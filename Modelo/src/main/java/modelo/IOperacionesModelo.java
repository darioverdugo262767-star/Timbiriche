package modelo;

import java.awt.Color;
import java.util.List;

/**
 * Comandos separados de las consultas (segregacion de interfaces).
 */
public interface IOperacionesModelo {

    /**
     * Registra la seleccion de un punto en el tablero desde el jugador local.
     * Primer clic selecciona; segundo clic juega (o cancela/corrige).
     * @param x coordenada horizontal.
     * @param y coordenada vertical.
     */
    void seleccionarPunto(int x, int y);

    /**
     * Realiza una linea entre dos puntos adyacentes en el tablero.
     * @param jugador nombre del jugador que realizo la linea.
     * @param x1 coordenada horizontal del punto inicial.
     * @param y1 coordenada vertical del punto inicial.
     * @param x2 coordenada horizontal del punto final.
     * @param y2 coordenada vertical del punto final.
     * @return si la jugada se aplico.
     */
    boolean realizarJugada(String jugador, int x1, int y1, int x2, int y2);

    /**
     * Inicializa la partida configurando participantes y sus colores.
     * @param nombres Lista con los nombres de los jugadores.
     * @param colores Lista con los colores asignados a los jugadores.
     */
    void setPartida(List<String> nombres, List<Color> colores);
}
