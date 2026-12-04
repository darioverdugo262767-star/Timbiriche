package P2P;

import Contratos.TipoMensajeP2P;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.TimeUnit;

/**
 * Controla la disponibilidad de los demás peers mediante PING_P2P y PONG_P2P.
 * Un jugador se considera inactivo cuando su ping lleva demasiado tiempo sin
 * respuesta.
 */
public class PingAliveP2P {

    private final Map<String, Long> pingPendiente = new ConcurrentHashMap<>();
    private final Map<String, Long> ultimaRespuesta = new ConcurrentHashMap<>();
    private final long intervaloMs;
    private final long tiempoMaximoMs;
    private volatile boolean activo;

    public PingAliveP2P() {
        this(3000, 10000);
    }

    public PingAliveP2P(long intervaloMs, long tiempoMaximoMs) {
        if (intervaloMs <= 0) {
            throw new IllegalArgumentException(
                    "El intervalo del ping debe ser positivo");
        }
        if (tiempoMaximoMs <= intervaloMs) {
            throw new IllegalArgumentException(
                    "El tiempo máximo debe ser mayor al intervalo del ping");
        }
        this.intervaloMs = intervaloMs;
        this.tiempoMaximoMs = tiempoMaximoMs;
    }

    public synchronized void iniciar() {
        if (activo) {
            return;
        }
        pingPendiente.clear();
        ultimaRespuesta.clear();
        activo = true;
    }

    public synchronized void detener() {
        activo = false;
        pingPendiente.clear();
        ultimaRespuesta.clear();
    }

    /**
     * Crea el PING_P2P para el jugador. Devuelve null si todavía no ha pasado
     * el intervalo desde su última respuesta o si el control no está activo.
     */
    public MensajeP2P prepararPing(String jugador) {
        if (!activo || jugador == null) {
            return null;
        }

        long ahora = System.nanoTime();
        Long respuesta = ultimaRespuesta.putIfAbsent(jugador, ahora);
        if (respuesta != null && !pingPendiente.containsKey(jugador)
                && milisegundosDesde(respuesta) < intervaloMs) {
            return null;
        }

        pingPendiente.putIfAbsent(jugador, ahora);
        return new MensajeP2P(TipoMensajeP2P.PING_P2P, "");
    }

    /**
     * Procesa un PING_P2P o un PONG_P2P recibido. Devuelve el PONG_P2P con el
     * que hay que responder a un ping; en cualquier otro caso devuelve null.
     */
    public MensajeP2P procesarMensajeControl(String remitente,
            MensajeP2P mensaje) {
        if (!activo || remitente == null || mensaje == null) {
            return null;
        }

        switch (mensaje.getTipo()) {
            case PING_P2P:
                ultimaRespuesta.put(remitente, System.nanoTime());
                return new MensajeP2P(
                        TipoMensajeP2P.PONG_P2P, mensaje.getDatos());

            case PONG_P2P:
                ultimaRespuesta.put(remitente, System.nanoTime());
                pingPendiente.remove(remitente);
                return null;

            default:
                return null;
        }
    }

    /**
     * Devuelve los jugadores cuyo ping excedió el tiempo máximo sin respuesta
     * y deja de vigilarlos para no reportarlos más de una vez.
     */
    public List<String> obtenerInactivos() {
        List<String> inactivos = new ArrayList<>();
        if (!activo) {
            return inactivos;
        }

        for (Map.Entry<String, Long> registro : pingPendiente.entrySet()) {
            if (milisegundosDesde(registro.getValue()) >= tiempoMaximoMs) {
                inactivos.add(registro.getKey());
            }
        }

        for (String jugador : inactivos) {
            pingPendiente.remove(jugador);
            ultimaRespuesta.remove(jugador);
        }
        return inactivos;
    }

    private static long milisegundosDesde(long instante) {
        return TimeUnit.NANOSECONDS.toMillis(System.nanoTime() - instante);
    }
}
