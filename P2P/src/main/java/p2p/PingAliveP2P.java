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

    /**
     * Almacena los jugadores con un ping pendiente y su instante de registro.
     */
    private Map<String, Long> pingPendiente = new ConcurrentHashMap<>();

    /**
     * Almacena el último instante de respuesta de cada jugador.
     */
    private Map<String, Long> ultimaRespuesta = new ConcurrentHashMap<>();

    /**
     * Intervalo entre pings, expresado en milisegundos.
     */
    private long intervaloMs;

    /**
     * Tiempo máximo de espera de una respuesta, expresado en milisegundos.
     */
    private long tiempoMaximoMs;

    /**
     * Indica si el control de disponibilidad se encuentra activo.
     */
    private volatile boolean activo;

    /**
     * Crea un controlador con un intervalo de 3000 milisegundos
     * y un tiempo máximo de espera de 10000 milisegundos.
     */
    public PingAliveP2P() {
        this(3000, 10000);
    }

    /**
     * Crea un controlador con tiempos de espera personalizados.
     *
     * @param intervaloMs Intervalo entre pings en milisegundos.
     * @param tiempoMaximoMs Tiempo máximo de espera de una respuesta.
     * @throws IllegalArgumentException Si el intervalo no es positivo
     * o el tiempo máximo no es mayor que el intervalo.
     */
    public PingAliveP2P(long intervaloMs, long tiempoMaximoMs) {
        if (intervaloMs <= 0) {
            throw new IllegalArgumentException("El intervalo del ping debe ser positivo");
        }
        if (tiempoMaximoMs <= intervaloMs) {
            throw new IllegalArgumentException("El tiempo máximo debe ser mayor al intervalo del ping");
        }
        this.intervaloMs = intervaloMs;
        this.tiempoMaximoMs = tiempoMaximoMs;
    }

    /**
     * Inicia el control de disponibilidad de los jugadores y limpia
     * los registros anteriores si el controlador no está activo.
     */
    public synchronized void iniciar() {
        if (activo) {
            return;
        }
        pingPendiente.clear();
        ultimaRespuesta.clear();
        activo = true;
    }

    /**
     * Detiene el control de disponibilidad y elimina los registros
     * de pings pendientes y últimas respuestas.
     */
    public synchronized void detener() {
        activo = false;
        pingPendiente.clear();
        ultimaRespuesta.clear();
    }

    /**
     * Prepara un mensaje PING_P2P para verificar la disponibilidad
     * del jugador indicado y registra el ping pendiente.
     *
     * @param jugador Identificador del jugador.
     * @return Mensaje PING_P2P, o null si el controlador está inactivo,
     * el jugador es nulo o todavía no corresponde preparar otro ping.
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
     * Procesa los mensajes de control PING_P2P y PONG_P2P recibidos.
     * Actualiza los registros del remitente según el tipo de mensaje.
     *
     * @param remitente Identificador del jugador que envió el mensaje.
     * @param mensaje Mensaje de control recibido.
     * @return Mensaje PONG_P2P si se recibe un PING_P2P válido,
     * o null cuando no se requiere una respuesta.
     */
    public MensajeP2P procesarMensajeControl(String remitente, MensajeP2P mensaje) {
        if (!activo || remitente == null || mensaje == null) {
            return null;
        }

        switch (mensaje.getTipo()) {
            case PING_P2P:
                ultimaRespuesta.put(remitente, System.nanoTime());
                return new MensajeP2P(TipoMensajeP2P.PONG_P2P, mensaje.getDatos());

            case PONG_P2P:
                ultimaRespuesta.put(remitente, System.nanoTime());
                pingPendiente.remove(remitente);
                return null;

            default:
                return null;
        }
    }

    /**
     * Identifica a los jugadores cuyos pings pendientes han alcanzado
     * el tiempo máximo de espera y elimina sus registros.
     *
     * @return Lista de identificadores de jugadores inactivos,
     * o una lista vacía si no se detectan jugadores inactivos
     * o el controlador está detenido.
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

    /**
     * Calcula el tiempo transcurrido desde un instante determinado.
     *
     * @param instante Instante inicial registrado en nanosegundos.
     * @return Tiempo transcurrido en milisegundos.
     */
    private long milisegundosDesde(long instante) {
        return TimeUnit.NANOSECONDS.toMillis(System.nanoTime() - instante);
    }
}
