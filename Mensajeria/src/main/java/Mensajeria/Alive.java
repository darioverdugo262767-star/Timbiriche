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

    private final Map<String, Long> ultimosAlive = new ConcurrentHashMap<>();
    private final long tiempoMaximoSinAliveMs;

    public Alive(long tiempoMaximoSinAliveMs) {
        if (tiempoMaximoSinAliveMs <= 0) {
            throw new IllegalArgumentException(
                    "El tiempo máximo sin ALIVE debe ser positivo");
        }
        this.tiempoMaximoSinAliveMs = tiempoMaximoSinAliveMs;
    }

    public void registrarJugador(String nombre) {
        ultimosAlive.put(nombre, System.nanoTime());
    }

    public void registrarAlive(String nombre) {
        ultimosAlive.computeIfPresent(nombre,
                (clave, anterior) -> System.nanoTime());
    }

    public void quitarJugador(String nombre) {
        ultimosAlive.remove(nombre);
    }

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
