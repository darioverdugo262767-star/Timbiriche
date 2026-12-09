package P2P;

import java.util.Objects;

/**
 * Datos de un peer registrado en el directorio: su identificador, el jugador
 * que representa, su dirección y la partida a la que pertenece.
 */
public class DatosPeer {

    private String idPeer;
    private String jugador;
    private String direccionIP;
    private int puerto;
    private String idPartida;

    /**
     * Constructor vacío que permite crear un peer sin datos iniciales.
     */
    public DatosPeer() {
    }

    /**
     * Crea un peer con sus datos de identificación y comunicación.
     *
     * @param idPeer Identificador del peer.
     * @param jugador Jugador asociado al peer.
     * @param direccionIP Dirección IP del peer.
     * @param puerto Puerto de comunicación.
     * @param idPartida Identificador de la partida.
     */
    public DatosPeer(String idPeer, String jugador, String direccionIP, int puerto, String idPartida) {
        this.idPeer = idPeer;
        this.jugador = jugador;
        this.direccionIP = direccionIP;
        this.puerto = puerto;
        this.idPartida = idPartida;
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
     * Establece el identificador del peer.
     *
     * @param idPeer Nuevo identificador del peer.
     */
    public void setIdPeer(String idPeer) {
        this.idPeer = idPeer;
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
     * Establece el jugador asociado al peer.
     *
     * @param jugador Jugador que se desea asociar.
     */
    public void setJugador(String jugador) {
        this.jugador = jugador;
    }

    /**
     * Obtiene la dirección IP del peer.
     *
     * @return Dirección IP del peer.
     */
    public String getDireccionIP() {
        return direccionIP;
    }

    /**
     * Establece la dirección IP del peer.
     *
     * @param direccionIP Nueva dirección IP.
     */
    public void setDireccionIP(String direccionIP) {
        this.direccionIP = direccionIP;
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
     * Establece el puerto de comunicación del peer.
     *
     * @param puerto Nuevo puerto de comunicación.
     */
    public void setPuerto(int puerto) {
        this.puerto = puerto;
    }

    /**
     * Obtiene el identificador de la partida del peer.
     *
     * @return Identificador de la partida.
     */
    public String getIdPartida() {
        return idPartida;
    }

    /**
     * Establece la partida a la que pertenece el peer.
     *
     * @param idPartida Nuevo identificador de la partida.
     */
    public void setIdPartida(String idPartida) {
        this.idPartida = idPartida;
    }
}
