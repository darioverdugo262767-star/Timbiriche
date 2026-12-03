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

    private final ColaJugadasEntrada colaEntrada = new ColaJugadasEntrada();
    private final ColaJugadasSalida colaSalida = new ColaJugadasSalida();
    private Partida partida;
    private Integer puntoSeleccionadoX;
    private Integer puntoSeleccionadoY;

    public ControlPartida() {
        colaEntrada.agregarObservador(this);
    }

    public ColaJugadasEntrada getColaEntrada() {
        return colaEntrada;
    }

    public ColaJugadasSalida getColaSalida() {
        return colaSalida;
    }

    public Partida getPartida() {
        return partida;
    }

    public Integer getxPuntoSeleccionado() {
        return puntoSeleccionadoX;
    }

    public Integer getyPuntoSeleccionado() {
        return puntoSeleccionadoY;
    }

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

    public synchronized void iniciarPartida(List<Jugador> jugadores, int columnas, int filas) {
        partida = new Partida(jugadores, new Tablero(columnas, filas));
        limpiarPuntoSeleccionado();
        notificarObservadores();
    }

    /**
     * Primer clic selecciona; segundo clic juega (o cancela/corrige).
     */
    public synchronized void seleccionarPunto(int x, int y) {
        if (partida == null || partida.estaFinalizada()
                || partida.getTablero().buscarNodo(x, y) == null) {
            return;
        }

        if (puntoSeleccionadoX == null) {
            registrarPuntoSeleccionado(x, y);
            notificarObservadores();
            return;
        }
        int anteriorX = puntoSeleccionadoX;
        int anteriorY = puntoSeleccionadoY;
        limpiarPuntoSeleccionado();
        if (anteriorX != x || anteriorY != y) {
            realizarJugada(partida.getTurnoActual().getNombre(),
                    anteriorX, anteriorY, x, y);
        } else {
            notificarObservadores();
        }
    }

    /**
     * Juega una linea legal entre dos nodos adyacentes.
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
    
    public synchronized boolean procesarJugadasRecibidas() {
        boolean aplicada = false;
        boolean huboJugadas = false;
        try {
            IJugada jugada;
            while ((jugada = colaEntrada.tomar(0)) != null) {
                huboJugadas = true;
                if (aplicarJugadaEnTablero(jugada.getJugador(),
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
    
    @Override
    public void jugadaAgregada() {
        procesarJugadasRecibidas();
    }
    
    private boolean aplicarJugadaEnTablero(String jugador, int x1, int y1, int x2, int y2) {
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


    private void cambiarTurno() {
        List<Jugador> jugadores = partida.getJugadores();
        int actual = jugadores.indexOf(partida.getTurnoActual());
        partida.setTurnoActual(jugadores.get((actual + 1) % jugadores.size()));
    }

    private void sumarPuntos(int puntos) {
        partida.sumarPuntos(puntos);
    }

    private void registrarPuntoSeleccionado(int x, int y) {
        puntoSeleccionadoX = x;
        puntoSeleccionadoY = y;
    }

    private void limpiarPuntoSeleccionado() {
        puntoSeleccionadoX = null;
        puntoSeleccionadoY = null;
    }

}
