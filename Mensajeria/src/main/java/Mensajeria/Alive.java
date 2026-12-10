package Mensajeria;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.TimeUnit;

/**
 * Mantiene el último instante en que cada cliente envió un ALIVE.
 */
public class Alive {

    /*
    Mapa que almacena el último instante (en nanosegundos) en que se recibió un ALIVE por jugador.
    */
    private final Map<String, Long> ultimosAlive = new ConcurrentHashMap<>();
    
    /*
    Tiempo máximo permitido en milisegundos sin recibir señal ALIVE antes de marcar inactividad.
    */
    private final long tiempoMaximoSinAliveMs;

    
    /**
     * Construye el gestor de seguimiento de señales ALIVE.
     * @param tiempoMaximoSinAliveMs tiempo máximo sin actividad en milisegundos.
     */
    public Alive(long tiempoMaximoSinAliveMs) {
        if (tiempoMaximoSinAliveMs <= 0) {
            throw new IllegalArgumentException(
                    "El tiempo máximo sin ALIVE debe ser positivo");
        }
        this.tiempoMaximoSinAliveMs = tiempoMaximoSinAliveMs;
    }

    /**
     * Registra un jugador nuevo con la marca de tiempo actual como su última actividad.
     * @param nombre nombre o identificador del jugador.
     */
    public void registrarJugador(String nombre) {
        ultimosAlive.put(nombre, System.nanoTime());
    }

    /**
     * Actualiza la marca de tiempo de última actividad si el jugador ya está registrado.
     * @param nombre nombre o identificador del jugador.
     */
    public void registrarAlive(String nombre) {
        ultimosAlive.computeIfPresent(nombre,
                (clave, anterior) -> System.nanoTime());
    }

    /**
     * Elimina a un jugador del registro de monitoreo de señales ALIVE.
     * @param nombre nombre o identificador del jugador a remover.
     */
    public void quitarJugador(String nombre) {
        ultimosAlive.remove(nombre);
    }

    /**
     * Evalúa los registros activos y devuelve los nombres de los jugadores que excedieron
     * el tiempo máximo sin enviar señal ALIVE.
     * @return lista de nombres de jugadores inactivos.
     */
    public List<String> obtenerInactivos() {
        long ahora = System.nanoTime();
        List<String> inactivos = new ArrayList<>();

        for (Map.Entry<String, Long> registro : ultimosAlive.entrySet()) {
            long transcurrido = TimeUnit.NANOSECONDS.toMillis(
                    ahora - registro.getValue());
            if (transcurrido >= tiempoMaximoSinAliveMs) {
                inactivos.add(registro.getKey());
            }
        }
        return inactivos;
    }
}
