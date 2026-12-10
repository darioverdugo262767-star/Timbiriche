package presentacion;

import java.awt.Color;
import java.awt.Point;
import java.util.List;
import Observer.Observador;
import Observer.SujetoObservado;

/**
 * Puente entre Vista/Controlador y Modelo. Reenvia las notificaciones Observer
 * y esconde las entidades del dominio tras objetos de vista inmutables.
 */
public final class FachadaPresentacionPartida extends SujetoObservado
        implements IConsultaModelo, IOperacionesModelo, Observador {

    /*
    Controlador de presentación que adapta los datos del modelo.
    */
    private final ControlPresentacionPartida control;

    /**
     * Construye la fachada de presentación.
     * @param consultas interfaz de solo lectura del modelo.
     * @param operaciones interfaz de operaciones del modelo.
     */
    public FachadaPresentacionPartida(modelo.IConsultaModelo consultas,
            modelo.IOperacionesModelo operaciones) {
        control = new ControlPresentacionPartida(consultas, operaciones);
    }

    /**
     * Recibe la notificación del modelo y la propaga a las vistas suscritas.
     */
    @Override
    public void actualizar() {
        notificarObservadores();
    }

    /**
     * Delega al controlador la selección de un punto en el tablero.
     * @param x coordenada horizontal del punto.
     * @param y coordenada vertical del punto.
     */
    @Override
    public void seleccionarPunto(int x, int y) {
        control.seleccionarPunto(x, y);
    }

    /**
     * Obtiene la cantidad de columnas de nodos del tablero.
     * @return número de columnas.
     */
    @Override
    public int getColumnasNodos() {
        return control.getColumnasNodos();
    }

    /**
     * Obtiene la cantidad de filas de nodos del tablero.
     * @return número de filas.
     */
    @Override
    public int getFilasNodos() {
        return control.getFilasNodos();
    }

    /**
     * Obtiene las coordenadas de los nodos del tablero para dibujar.
     * @return lista de puntos de vista.
     */
    @Override
    public List<PuntoVista> getNodos() {
        return control.obtenerVistaTablero();
    }

    /**
     * Obtiene la lista de jugadores con su puntaje y turno actual.
     * @return lista de jugadores de vista.
     */
    @Override
    public List<JugadorVista> getJugadores() {
        return control.obtenerVistaMarcador();
    }

    /**
     * Obtiene las líneas ocupadas con el color de su dueño.
     * @return lista de líneas de vista.
     */
    @Override
    public List<LineaVista> getLineas() {
        return control.obtenerLineasOcupadas();
    }

    /**
     * Obtiene los cuadros cerrados con su propietario y color.
     * @return lista de cuadros de vista.
     */
    @Override
    public List<CuadroVista> getCuadros() {
        return control.obtenerCuadrosConDueno();
    }

    /**
     * Obtiene el nombre del jugador en turno.
     * @return nombre del jugador actual.
     */
    @Override
    public String getTurnoActual() {
        return control.getTurnoActual();
    }

    /**
     * Obtiene el color del jugador en turno.
     * @return color del jugador actual.
     */
    @Override
    public Color getColorTurno() {
        return control.getColorTurno();
    }

    /**
     * Obtiene el punto actualmente preseleccionado.
     * @return punto seleccionado o null.
     */
    @Override
    public PuntoVista getPuntoSeleccionado() {
        return control.obtenerSeleccion();
    }

    /**
     * Obtiene los puntos vecinos disponibles desde la selección actual.
     * @return lista de puntos adyacentes libres.
     */
    @Override
    public List<PuntoVista> getAdyacentesDisponibles() {
        return control.obtenerAdyacentesDisponibles();
    }

    /**
     * Convierte un clic en píxeles al nodo del tablero más cercano dentro de tolerancia.
     * @param px coordenada X del clic.
     * @param py coordenada Y del clic.
     * @param ancho ancho del área de dibujo.
     * @param alto alto del área de dibujo.
     * @param margen margen exterior.
     * @return punto detectado o null.
     */
    @Override
    public PuntoVista traducirClickACoordenadas(int px, int py, int ancho, int alto, int margen) {
        return control.traducirClickACoordenadas(px, py, ancho, alto, margen);
    }

    /**
     * Traduccion centralizada para que clic y dibujo coincidan exactamente.
     * @param x columna del nodo en el modelo.
     * @param y fila del nodo en el modelo.
     * @param ancho ancho del área de dibujo.
     * @param alto alto del área de dibujo.
     * @param margen margen exterior.
     * @return punto en coordenadas de pantalla.
     */
    @Override
    public Point traducirModeloACoordenadasPantalla(int x, int y, int ancho, int alto, int margen) {
        return control.traducirModeloACoordenadasPantalla(x, y, ancho, alto, margen);
    }

    /**
     * Indica si la partida ha finalizado.
     * @return true si terminó, false en caso contrario.
     */
    @Override
    public boolean estaFinalizada() {
        return control.estaFinalizada();
    }

    /**
     * Obtiene el texto con el estado o resultado final de la partida.
     * @return cadena con el resultado.
     */
    @Override
    public String obtenerResultado() {
        return control.obtenerResultado();
    }
}
