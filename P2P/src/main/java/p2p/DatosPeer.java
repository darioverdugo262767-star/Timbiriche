package P2P;

/**
 * Datos de un peer registrado en el directorio: su identificador, el jugador
 * que representa, su dirección y la partida a la que pertenece.
 */

public class DatosPeer {

    /*
    Identificador único del peer.
    */
    private String idPeer;
    
    /*
    Nombre del jugador asociado al peer.
    */
    private String jugador;
    
    /*
    Dirección IPv4 de escucha del peer.
    */
    private String direccionIP;
    
    /*
    Puerto de escucha del peer.
    */
    private int puerto;
    
    /*
    Identificador de la partida asignada.
    */
    private String idPartida;

    /**
     * Construye una instancia vacía de datos de peer.
     */
    public DatosPeer() {
    }

    /**
     * Construye una instancia completa con los datos de red y partida del peer.
     * @param idPeer identificador único del peer.
     * @param jugador nombre del jugador.
     * @param direccionIP dirección IP del nodo.
     * @param puerto puerto de conexión del nodo.
     * @param idPartida identificador de la partida.
     */
    public DatosPeer(String idPeer, String jugador, String direccionIP, int puerto, String idPartida) {
        this.idPeer = idPeer;
        this.jugador = jugador;
        this.direccionIP = direccionIP;
        this.puerto = puerto;
        this.idPartida = idPartida;
    }

    /**
     * Obtiene el identificador único del peer.
     * @return identificador del peer.
     */
    public String getIdPeer() {
        return idPeer;
    }

    /**
     * Asigna el identificador único del peer.
     * @param idPeer nuevo identificador del peer.
     */
    public void setIdPeer(String idPeer) {
        this.idPeer = idPeer;
    }

    /**
     * Obtiene el nombre del jugador asociado.
     * @return nombre del jugador.
     */
    public String getJugador() {
        return jugador;
    }

    /**
     * Asigna el nombre del jugador asociado.
     * @param jugador nuevo nombre del jugador.
     */
    public void setJugador(String jugador) {
        this.jugador = jugador;
    }

    /**
     * Obtiene la dirección IP del peer.
     * @return dirección IPv4.
     */
    public String getDireccionIP() {
        return direccionIP;
    }

    /**
     * Asigna la dirección IP del peer.
     * @param direccionIP nueva dirección IPv4.
     */
    public void setDireccionIP(String direccionIP) {
        this.direccionIP = direccionIP;
    }

    /**
     * Obtiene el puerto del peer.
     * @return número de puerto.
     */
    public int getPuerto() {
        return puerto;
    }

    /**
     * Asigna el puerto del peer.
     * @param puerto nuevo número de puerto.
     */
    public void setPuerto(int puerto) {
        this.puerto = puerto;
    }

    /**
     * Obtiene el identificador de la partida asignada.
     * @return identificador de la partida.
     */
    public String getIdPartida() {
        return idPartida;
    }

    /**
     * Asigna el identificador de la partida.
     * @param idPartida nuevo identificador de la partida.
     */
    public void setIdPartida(String idPartida) {
        this.idPartida = idPartida;
    }
}
