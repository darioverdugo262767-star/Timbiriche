package presentacion;

import java.awt.Color;
import java.awt.Point;
import java.util.List;

/**
 * Contrato de solo lectura que usan las Vistas.
 */
public interface IConsultaModelo {
    
    /**
     * Obtiene la cantidad de columnas de nodos del tablero.
     * @return número de columnas.
     */
    int getColumnasNodos();

    /**
     * Obtiene la cantidad de filas de nodos del tablero.
     * @return número de filas.
     */
    int getFilasNodos();

    /**
     * Obtiene las coordenadas de los nodos del tablero para dibujar.
     * @return lista de puntos.
     */
    List<PuntoVista> getNodos();

    /**
     * Obtiene la lista de jugadores con su puntaje y turno actual.
     * @return lista de jugadores de vista.
     */
    List<JugadorVista> getJugadores();

    /**
     * Obtiene las líneas ocupadas con el color de su dueño.
     * @return lista de líneas de vista.
     */
    List<LineaVista> getLineas();

    /**
     * Obtiene los cuadros cerrados con su propietario y color.
     * @return lista de cuadros de vista.
     */
    List<CuadroVista> getCuadros();

    /**
     * Obtiene el nombre del jugador en turno.
     * @return nombre del jugador actual.
     */
    String getTurnoActual();

    /**
     * Obtiene el color del jugador en turno.
     * @return color del jugador actual.
     */
    Color getColorTurno();

    /**
     * Obtiene el punto actualmente preseleccionado.
     * @return punto seleccionado o null.
     */
    PuntoVista getPuntoSeleccionado();

    /**
     * Obtiene los puntos vecinos disponibles desde la selección actual.
     * @return lista de puntos adyacentes libres.
     */
    List<PuntoVista> getAdyacentesDisponibles();

    /**
     * Convierte un clic en píxeles al nodo del tablero más cercano dentro de tolerancia.
     * @param pixelX coordenada X del clic.
     * @param pixelY coordenada Y del clic.
     * @param ancho ancho del área de dibujo.
     * @param alto alto del área de dibujo.
     * @param margen margen exterior.
     * @return punto detectado o null.
     */
    PuntoVista traducirClickACoordenadas(int pixelX, int pixelY, int ancho, int alto, int margen);

    /**
     * Traduccion centralizada para que clic y dibujo coincidan exactamente.
     * @param x columna del nodo en el modelo.
     * @param y fila del nodo en el modelo.
     * @param ancho ancho del área de dibujo.
     * @param alto alto del área de dibujo.
     * @param margen margen exterior.
     * @return punto en coordenadas de pantalla.
     */
    Point traducirModeloACoordenadasPantalla(int x, int y, int ancho, int alto, int margen);

    /**
     * Indica si la partida ha finalizado.
     * @return true si terminó, false en caso contrario.
     */
    boolean estaFinalizada();

    /**
     * Obtiene el texto con el estado o resultado final de la partida.
     * @return cadena con el resultado.
     */
    String obtenerResultado();
}
