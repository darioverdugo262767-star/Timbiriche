package P2P;

import java.util.Objects;

/**
 * Datos de un peer registrado en el directorio: su identificador, el jugador
 * que representa, su dirección y la partida a la que pertenece.
 */
public class DatosPeer {

    private final String idPeer;
    private final String jugador;
    private final String direccionIP;
    private final int puerto;
    private final String idPartida;

    public DatosPeer(String idPeer, String jugador, String direccionIP,
            int puerto, String idPartida) {
        this.idPeer = Objects.requireNonNull(idPeer, "idPeer");
        this.jugador = Objects.requireNonNull(jugador, "jugador");
        this.direccionIP = Objects.requireNonNull(direccionIP, "direccionIP").trim();
        this.idPartida = Objects.requireNonNull(idPartida, "idPartida");
        if (this.direccionIP.isEmpty()) {
            throw new IllegalArgumentException("La IP no puede estar vacía");
        }
        if (puerto < 0 || puerto > 65535) {
            throw new IllegalArgumentException("Puerto fuera de rango");
        }
        this.puerto = puerto;
    }

    public String getIdPeer() {
        return idPeer;
    }

    public String getJugador() {
        return jugador;
    }

    public String getDireccionIP() {
        return direccionIP;
    }

    public int getPuerto() {
        return puerto;
    }

    public String getIdPartida() {
        return idPartida;
    }
}
