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

    public DatosPeer() {
    }

    public DatosPeer(String idPeer, String jugador, String direccionIP, int puerto, String idPartida) {
        this.idPeer = idPeer;
        this.jugador = jugador;
        this.direccionIP = direccionIP;
        this.puerto = puerto;
        this.idPartida = idPartida;
    }

    public String getIdPeer() {
        return idPeer;
    }

    public void setIdPeer(String idPeer) {
        this.idPeer = idPeer;
    }

    public String getJugador() {
        return jugador;
    }

    public void setJugador(String jugador) {
        this.jugador = jugador;
    }

    public String getDireccionIP() {
        return direccionIP;
    }

    public void setDireccionIP(String direccionIP) {
        this.direccionIP = direccionIP;
    }

    public int getPuerto() {
        return puerto;
    }

    public void setPuerto(int puerto) {
        this.puerto = puerto;
    }

    public String getIdPartida() {
        return idPartida;
    }

    public void setIdPartida(String idPartida) {
        this.idPartida = idPartida;
    }
}
