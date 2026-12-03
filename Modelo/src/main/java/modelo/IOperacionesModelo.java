package modelo;

import java.awt.Color;
import java.util.List;

/**
 * Comandos separados de las consultas (segregacion de interfaces).
 */
public interface IOperacionesModelo {

    void seleccionarPunto(int x, int y);

    boolean realizarJugada(String jugador, int x1, int y1, int x2, int y2);

    void setPartida(List<String> nombres, List<Color> colores);
}
