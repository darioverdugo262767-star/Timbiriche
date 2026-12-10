package presentacion;

import java.awt.Color;
import java.awt.Point;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import modelo.Cuadro;
import modelo.Jugador;
import modelo.Linea;
import modelo.NodoArbolTablero;

/**
 * Transforma entidades del dominio en datos para pintar; conoce los dos
 * contratos SEGREGADOS del modelo sin mostrar entidades a la Vista.
 */
public final class ControlPresentacionPartida {

    /*
    Contrato de solo lectura hacia el modelo.
    */
    private final modelo.IConsultaModelo consultaModelo;
    
    /*
    Contrato de operaciones hacia el modelo.
    */
    private final modelo.IOperacionesModelo operacionesModelo;

    /**
     * Construye el controlador de presentación.
     * @param consultaModelo interfaz de consulta del modelo.
     * @param operacionesModelo interfaz de operaciones del modelo.
     */
    public ControlPresentacionPartida(modelo.IConsultaModelo consultaModelo,
            modelo.IOperacionesModelo operacionesModelo) {
        this.consultaModelo = consultaModelo;
        this.operacionesModelo = operacionesModelo;
    }

    /**
     * Delega al modelo la selección de un punto.
     * @param x coordenada horizontal del punto.
     * @param y coordenada vertical del punto.
     */
    public void seleccionarPunto(int x, int y) {
        operacionesModelo.seleccionarPunto(x, y);
    }

    /**
     * Obtiene los datos de jugadores formateados para el marcador.
     * @return lista inmutable de JugadorVista.
     */
    public List<JugadorVista> obtenerVistaMarcador() {
        return prepararMarcador();
    }

    /**
     * Construye la vista del marcador con puntaje y turno activo.
     * @return lista inmutable de JugadorVista.
     */
    public List<JugadorVista> prepararMarcador() {
        List<JugadorVista> resultado = new ArrayList<>();
        for (Jugador j : consultaModelo.getJugadores()) {
            resultado.add(new JugadorVista(j.getNombre(), j.getColor(), j.getPuntuacion(),
                    j == consultaModelo.getTurnoActual()));
        }
        return Collections.unmodifiableList(resultado);
    }

    /**
     * Obtiene las coordenadas de los nodos del tablero para dibujar.
     * @return lista inmutable de PuntoVista.
     */
    public List<PuntoVista> obtenerVistaTablero() {
        List<PuntoVista> resultado = new ArrayList<>();
        for (NodoArbolTablero nodo : consultaModelo.getNodos()) {
            resultado.add(new PuntoVista(nodo.getX(), nodo.getY()));
        }
        return Collections.unmodifiableList(resultado);
    }

    /**
     * Obtiene las líneas trazadas con el color de su dueño.
     * @return lista inmutable de LineaVista.
     */
    public List<LineaVista> obtenerLineasOcupadas() {
        List<LineaVista> resultado = new ArrayList<>();
        for (Linea linea : consultaModelo.getLineas()) {
            if (linea.estaOcupada()) {
                resultado.add(new LineaVista(linea.getX1(), linea.getY1(),
                        linea.getX2(), linea.getY2(), linea.getDueno().getColor()));
            }
        }
        return Collections.unmodifiableList(resultado);
    }

    /**
     * Obtiene los cuadros cerrados con su propietario y color.
     * @return lista inmutable de CuadroVista.
     */
    public List<CuadroVista> obtenerCuadrosConDueno() {
        List<CuadroVista> resultado = new ArrayList<>();
        for (Cuadro cuadro : consultaModelo.getCuadros()) {
            if (cuadro.tieneDueno()) {
                resultado.add(new CuadroVista(cuadro.getX(), cuadro.getY(),
                        cuadro.getDueno().getNombre(), cuadro.getDueno().getColor()));
            }
        }
        return Collections.unmodifiableList(resultado);
    }
    
    /**
     * Obtiene el punto actualmente preseleccionado.
     * @return PuntoVista seleccionado o null si no hay ninguno.
     */
    public PuntoVista obtenerSeleccion() {
        Integer x = consultaModelo.getXPuntoSeleccionado();
        Integer y = consultaModelo.getYPuntoSeleccionado();
        return x == null || y == null ? null : new PuntoVista(x, y);
    }

    /**
     * Obtiene los puntos vecinos disponibles desde la selección actual.
     * @return lista inmutable de PuntoVista adyacentes libres.
     */
    public List<PuntoVista> obtenerAdyacentesDisponibles() {
        PuntoVista seleccion = obtenerSeleccion();
        if (seleccion == null) {
            return Collections.emptyList();
        }
        NodoArbolTablero nodoSeleccionado = null;
        for (NodoArbolTablero nodo : consultaModelo.getNodos()) {
            if (nodo.getX() == seleccion.x() && nodo.getY() == seleccion.y()) {
                nodoSeleccionado = nodo;
                break;
            }
        }
        if (nodoSeleccionado == null) {
            return Collections.emptyList();
        }
        List<PuntoVista> resultado = new ArrayList<>();
        for (NodoArbolTablero adyacente : nodoSeleccionado.getAdyacentes()) {
            if (!estaDibujada(seleccion.x(), seleccion.y(), adyacente.getX(), adyacente.getY())) {
                resultado.add(new PuntoVista(adyacente.getX(), adyacente.getY()));
            }
        }
        return Collections.unmodifiableList(resultado);
    }

    /**
     * Verifica si ya existe una línea ocupada entre dos coordenadas.
     * @param x1 coordenada X inicial.
     * @param y1 coordenada Y inicial.
     * @param x2 coordenada X final.
     * @param y2 coordenada Y final.
     * @return true si la línea está dibujada, false en caso contrario.
     */
    private boolean estaDibujada(int x1, int y1, int x2, int y2) {
        for (Linea linea : consultaModelo.getLineas()) {
            if (linea.estaOcupada()
                    && ((linea.getX1() == x1 && linea.getY1() == y1 && linea.getX2() == x2 && linea.getY2() == y2)
                    || (linea.getX2() == x1 && linea.getY2() == y1 && linea.getX1() == x2 && linea.getY1() == y2))) {
                return true;
            }
        }
        return false;
    }

    /**
     * Traduccion centralizada para que clic y dibujo coincidan exactamente.
     * @param x columna del nodo en el modelo.
     * @param y fila del nodo en el modelo.
     * @param ancho ancho del área de dibujo en píxeles.
     * @param alto alto del área de dibujo en píxeles.
     * @param margen margen exterior en píxeles.
     * @return punto en coordenadas de pantalla o null si las dimensiones son inválidas.
     */
    public Point traducirModeloACoordenadasPantalla(int x, int y, int ancho, int alto, int margen) {
        int cols = consultaModelo.getColumnasNodos();
        int filas = consultaModelo.getFilasNodos();
        if (cols < 2 || filas < 2 || ancho <= 2 * margen || alto <= 2 * margen) {
            return null;
        }
        double pasoX = (double) (ancho - 2 * margen) / (cols - 1);
        double pasoY = (double) (alto - 2 * margen) / (filas - 1);
        return new Point((int) Math.round(margen + x * pasoX),
                (int) Math.round(margen + y * pasoY));
    }

    /**
     * Convierte un clic en píxeles al nodo del tablero más cercano dentro de tolerancia.
     * @param px coordenada X del clic.
     * @param py coordenada Y del clic.
     * @param ancho ancho del área de dibujo en píxeles.
     * @param alto alto del área de dibujo en píxeles.
     * @param margen margen exterior en píxeles.
     * @return PuntoVista detectado o null si está fuera de tolerancia.
     */
    public PuntoVista traducirClickACoordenadas(int px, int py, int ancho, int alto, int margen) {
        int cols = consultaModelo.getColumnasNodos();
        int filas = consultaModelo.getFilasNodos();
        if (cols < 2 || filas < 2 || ancho <= 2 * margen || alto <= 2 * margen) {
            return null;
        }
        double pasoX = (double) (ancho - 2 * margen) / (cols - 1);
        double pasoY = (double) (alto - 2 * margen) / (filas - 1);
        int x = (int) Math.round((px - margen) / pasoX);
        int y = (int) Math.round((py - margen) / pasoY);
        if (x < 0 || x >= cols || y < 0 || y >= filas) {
            return null;
        }
        Point real = traducirModeloACoordenadasPantalla(x, y, ancho, alto, margen);
        double tolerancia = Math.min(20, Math.max(6, Math.min(pasoX, pasoY) * 0.36));
        return real.distance(px, py) <= tolerancia ? new PuntoVista(x, y) : null;
    }

    /**
     * Obtiene el texto con el estado o resultado final de la partida.
     * @return cadena descriptiva del resultado.
     */
    public String obtenerResultado() {
        return prepararScore();
    }

    /**
     * Formatea el mensaje de ganador, empate o partida en curso.
     * @return texto del marcador final.
     */
    public String prepararScore() {
        if (!consultaModelo.estaFinalizada()) {
            return "Partida en curso";
        }
        List<Jugador> ganadores = consultaModelo.getGanadores();
        if (ganadores.size() == 1) {
            return "Ganador: " + ganadores.get(0).getNombre();
        }
        StringBuilder resultado = new StringBuilder("Empate: ");
        for (int i = 0; i < ganadores.size(); i++) {
            if (i > 0) {
                resultado.append(", ");
            }
            resultado.append(ganadores.get(i).getNombre());
        }
        return resultado.toString();
    }

    /**
     * Obtiene la cantidad de columnas de nodos del tablero.
     * @return número de columnas.
     */
    public int getColumnasNodos() {
        return consultaModelo.getColumnasNodos();
    }

    /**
     * Obtiene la cantidad de filas de nodos del tablero.
     * @return número de filas.
     */
    public int getFilasNodos() {
        return consultaModelo.getFilasNodos();
    }

    /**
     * Obtiene el nombre del jugador en turno.
     * @return nombre del jugador actual o null si no existe.
     */
    public String getTurnoActual() {
        Jugador actual = consultaModelo.getTurnoActual();
        return actual == null ? null : actual.getNombre();
    }

    /**
     * Obtiene el color del jugador en turno.
     * @return color del jugador actual o amarillo por defecto.
     */
    public Color getColorTurno() {
        Jugador actual = consultaModelo.getTurnoActual();
        return actual == null ? Color.YELLOW : actual.getColor();
    }

    /**
     * Indica si la partida ha finalizado.
     * @return true si terminó, false en caso contrario.
     */
    public boolean estaFinalizada() {
        return consultaModelo.estaFinalizada();
    }
}
