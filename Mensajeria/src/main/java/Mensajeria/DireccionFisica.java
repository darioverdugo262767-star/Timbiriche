package Mensajeria;

import java.util.Objects;

/**
 * Dirección IP y puerto de un nodo de mensajería.
 */
public class DireccionFisica {

    /*
    Dirección IP o nombre de host del nodo de red.
    */
    private final String ip;

    /*
    Número de puerto TCP asignado al nodo (0-65535).
    */
    private final int puerto;

    /**
     * Construye una dirección física validando la IP y el rango del puerto.
     * @param ip dirección IP del nodo (no nula ni vacía).
     * @param puerto puerto TCP (0 para asignación automática o entre 1 y 65535).
     * @throws NullPointerException si {@code ip} es nula.
     * @throws IllegalArgumentException si la IP está vacía o el puerto está fuera de rango.
     */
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

    /**
     * Obtiene la dirección IP del nodo.
     * @return cadena con la dirección IP.
     */
    public String getIp() {
        return ip;
    }

    /**
     * Obtiene el número de puerto TCP del nodo.
     * @return puerto configurado.
     */
    public int getPuerto() {
        return puerto;
    }
}
