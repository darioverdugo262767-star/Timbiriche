package modelo;

import Observer.SujetoObservado;
import java.awt.Color;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;

/**
 * Reglas del juego. Ninguna decision sobre jugadas depende de Swing.
 */
public final class ControlPartida extends SujetoObservado implements ObservadorCola{

    /*
    Cola de jugadas recibidas desde red para aplicarlas al modelo.
    */
    private final ColaJugadasEntrada colaEntrada = new ColaJugadasEntrada();
    
    /*
    Cola de jugadas realizadas localmente listas para enviarse por red.
    */
    private final ColaJugadasSalida colaSalida = new ColaJugadasSalida();
    
    /*
    Instancia de la partida activa.
    */
    private Partida partida;
    
    /*
    Coordenada horizontal del primer punto seleccionado.
    */
    private Integer puntoSeleccionadoX;
    
    /*
    Coordenada vertical del primer punto seleccionado.
    */
    private Integer puntoSeleccionadoY;

    /**
     * Contructor de la clase que agrega un observador a la cola de entrada.
     */
    public ControlPartida() {
        colaEntrada.agregarObservador(this);
    }

    /**
     * Obtiene la cola de jugadas de entrada.
     * @return instancia de la cola.
     */
    public ColaJugadasEntrada getColaEntrada() {
        return colaEntrada;
    }
    
    /**
     * Obtiene la cola de jugadas de salida.
     * @return instancia de la cola.
     */
    public ColaJugadasSalida getColaSalida() {
        return colaSalida;
    }

    /**
     * Devuelve la partida actualmente en curso.
     * @return instancia de la partida.
     */
    public Partida getPartida() {
        return partida;
    }

    /**
     * Obtiene la coordenada en x actualmente seleccionada.
     * @return coordenada en x.
     */
    public Integer getxPuntoSeleccionado() {
        return puntoSeleccionadoX;
    }

    /**
     * Obtiene la coordenada en y actualmente seleccionada.
     * @return coordenada y.
     */
    public Integer getyPuntoSeleccionado() {
        return puntoSeleccionadoY;
    }

    /**
     * Inicializa la partida configurando participantes y sus colores.
     * @param nombres Lista con los nombres de los jugadores.
     * @param colores Lista con los colores asignados a los jugadores.
     */
    public synchronized void setPartida(List<String> nombres, List<Color> colores) {
        if (nombres == null || colores == null || nombres.size() != colores.size()
                || nombres.size() < 2 || nombres.size() > 4) {
            throw new IllegalArgumentException("Indica nombres y colores para 2 a 4 jugadores");
        }
        if (new HashSet<>(nombres).size() != nombres.size()) {
            throw new IllegalArgumentException("Los nombres de los jugadores deben ser distintos");
        }
        List<Jugador> jugadores = new ArrayList<>();
        for (int i = 0; i < nombres.size(); i++) {
            jugadores.add(new Jugador(nombres.get(i), colores.get(i), null));
        }
        int dimension = jugadores.size() == 3 ? 20 : jugadores.size() == 4 ? 30 : 10;
        iniciarPartida(jugadores, dimension, dimension);
    }

    /**
     * Crea una partida con los jugadores y dimensiones.
     * @param jugadores Lista de los jugadores.
     * @param columnas cantidad de columnas de nodos en el tablero.
     * @param filas cantidad de filas de nodos en el tablero.
     */
    public synchronized void iniciarPartida(List<Jugador> jugadores, int columnas, int filas) {
        partida = new Partida(jugadores, new Tablero(columnas, filas));
        limpiarPuntoSeleccionado();
        notificarObservadores();
    }

    /**
     * Registra la seleccion de un punto en el tablero desde el jugador local.
     * Primer clic selecciona; segundo clic juega (o cancela/corrige).
     * @param x coordenada horizontal.
     * @param y coordenada vertical.
     */
    public synchronized void seleccionarPunto(int x, int y) {
        if (partida == null || partida.estaFinalizada()
                || partida.getTablero().buscarNodo(x, y) == null) {
            return;
        }

        String jugadorTurno = partida.getTurnoActual().getNombre();

        if (puntoSeleccionadoX == null) {
            registrarPuntoSeleccionado(x, y);
            notificarObservadores();
            try {
                colaSalida.agregar(new JugadaDTO(jugadorTurno, x, y, null, null));
            } catch (InterruptedException ex) {
                Thread.currentThread().interrupt();
            }
            return;
        }
        int anteriorX = puntoSeleccionadoX;
        int anteriorY = puntoSeleccionadoY;
        limpiarPuntoSeleccionado();
        if (anteriorX != x || anteriorY != y) {
            realizarJugada(jugadorTurno, anteriorX, anteriorY, x, y);
        } else {
            notificarObservadores();
            try {
                colaSalida.agregar(new JugadaDTO(jugadorTurno, x, y, null, null));
            } catch (InterruptedException ex) {
                Thread.currentThread().interrupt();
            }
        }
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
    public synchronized boolean realizarJugada(String jugador, int x1, int y1, int x2, int y2) {
        if (partida == null || partida.estaFinalizada() || jugador == null) {
            return false;
        }
        Jugador turnoActual = partida.getTurnoActual();
        if (!turnoActual.getNombre().equals(jugador)) {
            return false;
        }

        Linea linea = partida.getTablero().crearLinea(x1, y1, x2, y2, turnoActual);
        if (linea == null) {
            cambiarTurno();
        } else {
            int puntos = partida.getTablero().contarCuadrados(linea);
            if (puntos > 0) {
                sumarPuntos(puntos);
            } else {
                cambiarTurno();
            }

            if (!partida.getTablero().hayMovimientosDisponibles()) {
                partida.finalizarPartida();
            }
        }

        notificarObservadores();

        try {
            colaSalida.agregar(new JugadaDTO(jugador, x1, y1, x2, y2));
        } catch (InterruptedException ex) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException("Se interrumpio la cola de salida", ex);
        }
        return linea != null;
    }
    
    /**
     * Extrae y procesa las jugadas de la cola de entrada.
     * @return si la jugada modifico el tablero.
     */
    public synchronized boolean procesarJugadasRecibidas() {
        boolean aplicada = false;
        boolean huboJugadas = false;
        try {
            IJugada jugada;
            while ((jugada = colaEntrada.tomar(0)) != null) {
                huboJugadas = true;
                if (jugada.getX1() == -1 && jugada.getY1() == -1) {
                    procesarAbandonoJugador(jugada.getJugador());
                    aplicada = true;
                } else if (!jugada.esCompleta()) {
                    Jugador turnoActual = partida != null ? partida.getTurnoActual() : null;
                    if (turnoActual != null && turnoActual.getNombre().equalsIgnoreCase(jugada.getJugador())
                            && partida.getTablero().buscarNodo(jugada.getX1(), jugada.getY1()) != null) {
                        if (puntoSeleccionadoX != null && puntoSeleccionadoX == jugada.getX1()
                                && puntoSeleccionadoY == jugada.getY1()) {
                            limpiarPuntoSeleccionado();
                        } else {
                            registrarPuntoSeleccionado(jugada.getX1(), jugada.getY1());
                        }
                        aplicada = true;
                    }
                } else if (aplicarJugadaEnTablero(jugada.getJugador(),
                        jugada.getX1(), jugada.getY1(), jugada.getX2(), jugada.getY2())) {
                    aplicada = true;
                }
            }
        } catch (InterruptedException ex) {
            Thread.currentThread().interrupt();
        }
        if (huboJugadas) {
            notificarObservadores();
        }
        return aplicada;
    }

    /**
     * Elimina un jugador de la partida.
     * @param nombreJugador nombre del jugador.
     */
    private void procesarAbandonoJugador(String nombreJugador) {
        if (partida == null || partida.estaFinalizada() || nombreJugador == null) {
            return;
        }
        List<Jugador> jugadores = partida.getJugadores();
        Jugador saliente = null;
        int indiceSaliente = -1;
        for (int i = 0; i < jugadores.size(); i++) {
            if (jugadores.get(i).getNombre().equalsIgnoreCase(nombreJugador)) {
                saliente = jugadores.get(i);
                indiceSaliente = i;
                break;
            }
        }
        if (saliente == null) {
            return;
        }

        Jugador turnoActual = partida.getTurnoActual();
        boolean eraSuTurno = turnoActual != null
                && turnoActual.getNombre().equalsIgnoreCase(nombreJugador);

        partida.eliminarJugador(saliente);

        List<Jugador> restantes = partida.getJugadores();
        if (restantes.isEmpty()) {
            partida.finalizarPartida();
            return;
        }

        if (restantes.size() == 1) {
            partida.setTurnoActual(restantes.get(0));
            limpiarPuntoSeleccionado();
            partida.finalizarPartida();
            return;
        }

        if (eraSuTurno) {
            limpiarPuntoSeleccionado();
            int siguienteIndice = indiceSaliente % restantes.size();
            partida.setTurnoActual(restantes.get(siguienteIndice));
        }
    }
    
    /**
     * Metodo invocado cuando llega una jugada a la cola de entrada.
     */
    @Override
    public void jugadaAgregada() {
        procesarJugadasRecibidas();
    }
    
    /**
     * Valida y aplica una jugada recibida en el tablero.
     * @param jugador nombre del jugador que realizo la linea.
     * @param x1 coordenada horizontal del punto inicial.
     * @param y1 coordenada vertical del punto inicial.
     * @param x2 coordenada horizontal del punto final.
     * @param y2 coordenada vertical del punto final.
     * @return si la jugada se aplico.
     */
    private boolean aplicarJugadaEnTablero(String jugador, int x1, int y1, int x2, int y2) {
        if (partida == null || partida.estaFinalizada() || jugador == null) {
            return false;
        }
        Jugador turnoActual = partida.getTurnoActual();
        if (!turnoActual.getNombre().equals(jugador)) {
            return false;
        }

        limpiarPuntoSeleccionado();

        Linea linea = partida.getTablero().crearLinea(x1, y1, x2, y2, turnoActual);
        if (linea == null) {
            cambiarTurno();
            return false;
        }

        int puntos = partida.getTablero().contarCuadrados(linea);
        if (puntos > 0) {
            sumarPuntos(puntos);
        } else {
            cambiarTurno();
        }

        if (!partida.getTablero().hayMovimientosDisponibles()) {
            partida.finalizarPartida();
        }
        return true;
    }

    /**
     * Avanza el turno al siguiente jugador.
     */
    private void cambiarTurno() {
        List<Jugador> jugadores = partida.getJugadores();
        int actual = jugadores.indexOf(partida.getTurnoActual());
        partida.setTurnoActual(jugadores.get((actual + 1) % jugadores.size()));
    }

    /**
     * Suma los puntos obtenidos por el jugador.
     * @param puntos puntos obtenidos.
     */
    private void sumarPuntos(int puntos) {
        partida.sumarPuntos(puntos);
    }

    /**
     * Guarda la coordenada del primer punto seleccionado.
     * @param x coordenada horizontal.
     * @param y coordenada vertical.
     */
    private void registrarPuntoSeleccionado(int x, int y) {
        puntoSeleccionadoX = x;
        puntoSeleccionadoY = y;
    }

    /**
     * Limpia el punto seleccionado.
     */
    private void limpiarPuntoSeleccionado() {
        puntoSeleccionadoX = null;
        puntoSeleccionadoY = null;
    }

}
