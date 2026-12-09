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

    /**
     * Crea un peer con los datos necesarios para identificarlo
     * y establecer su comunicación dentro de una partida.
     *
     * @param idPeer      Identificador del peer.
     * @param jugador     Jugador asociado al peer.
     * @param direccionIP Dirección IP del peer.
     * @param puerto      Puerto de comunicación.
     * @param idPartida   Identificador de la partida.
     * @throws NullPointerException     Si algún parámetro de texto es nulo.
     * @throws IllegalArgumentException Si la dirección IP está vacía
     *                                  o el puerto se encuentra fuera del rango
     *                                  permitido.
     */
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

    /**
     * Obtiene el identificador del peer.
     *
     * @return Identificador del peer.
     */
    public String getIdPeer() {
        return idPeer;
    }

    /**
     * Obtiene el jugador asociado al peer.
     *
     * @return Jugador asociado.
     */
    public String getJugador() {
        return jugador;
    }

    /**
     * Obtiene la dirección IP del peer.
     *
     * @return Dirección IP.
     */
    public String getDireccionIP() {
        return direccionIP;
    }

    /**
     * Obtiene el puerto de comunicación del peer.
     *
     * @return Puerto de comunicación.
     */
    public int getPuerto() {
        return puerto;
    }

    /**
     * Obtiene el identificador de la partida a la que pertenece el peer.
     *
     * @return Identificador de la partida.
     */
    public String getIdPartida() {
        return idPartida;
    }
}
