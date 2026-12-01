package Mensajeria;

import java.util.Objects;

/**
 * Dirección IP y puerto de un nodo de mensajería.
 */
public class DireccionFisica {

    private final String ip;
    private final int puerto;

    public DireccionFisica(String ip, int puerto) {
        this.ip = Objects.requireNonNull(ip, "ip").trim();
        if (this.ip.isEmpty()) {
            throw new IllegalArgumentException("La IP no puede estar vacía");
        }
        if (puerto < 0 || puerto > 65535) {
            throw new IllegalArgumentException("Puerto fuera de rango");
        }
        this.puerto = puerto;
    }

    public String getIp() {
        return ip;
    }

    public int getPuerto() {
        return puerto;
    }
}
