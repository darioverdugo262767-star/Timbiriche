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

    /*
    Mapa que registra el instante (en nanosegundos) en que se envió un ping sin respuesta por jugador.
    */
    private Map<String, Long> pingPendiente = new ConcurrentHashMap<>();
    
    /*
    Mapa que almacena el instante de la última actividad o respuesta recibida por jugador.
    */
    private Map<String, Long> ultimaRespuesta = new ConcurrentHashMap<>();
    
    /*
    Intervalo mínimo en milisegundos entre envíos consecutivos de ping.
    */
    private long intervaloMs;
    
    /*
    Tiempo máximo de espera en milisegundos antes de considerar inactivo a un peer.
    */
    private long tiempoMaximoMs;
    
    /*
    Indica si el monitoreo de latidos está activo.
    */
    private volatile boolean activo;

    /**
     * Construye el monitor con valores por defecto (3000 ms de intervalo y 10000 ms de tiempo máximo).
     */
    public PingAliveP2P() {
        this(3000, 10000);
    }

    /**
     * Construye el monitor con tiempos personalizados de intervalo y expiración.
     * @param intervaloMs intervalo en milisegundos entre pings.
     * @param tiempoMaximoMs tiempo máximo de espera sin respuesta en milisegundos.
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
     * Activa el monitoreo y limpia los registros previos.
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
     * Detiene el monitoreo y limpia los registros activos.
     */
    public synchronized void detener() {
        activo = false;
        pingPendiente.clear();
        ultimaRespuesta.clear();
    }

    /**
     * Prepara un mensaje PING_P2P para un jugador si ya transcurrió el intervalo configurado.
     * @param jugador nombre del peer destino.
     * @return MensajeP2P de tipo PING_P2P o null si aún no corresponde enviarlo.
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
     * Procesa un mensaje de control entrante (PING_P2P o PONG_P2P) actualizando los tiempos.
     * @param remitente nombre del peer que envió el mensaje.
     * @param mensaje mensaje de control recibido.
     * @return mensaje PONG_P2P de respuesta si se recibió un PING_P2P, o null en otro caso.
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
     * Obtiene y limpia la lista de jugadores cuyo ping pendiente superó el tiempo máximo.
     * @return lista de nombres de peers inactivos.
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
     * Calcula los milisegundos transcurridos desde un instante medido con {@code System.nanoTime()}.
     * @param instante marca de tiempo inicial en nanosegundos.
     * @return tiempo transcurrido en milisegundos.
     */
    private long milisegundosDesde(long instante) {
        return TimeUnit.NANOSECONDS.toMillis(System.nanoTime() - instante);
    }
}