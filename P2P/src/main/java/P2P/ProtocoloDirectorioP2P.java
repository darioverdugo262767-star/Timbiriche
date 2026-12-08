package P2P;

import java.nio.charset.StandardCharsets;
import java.util.Base64;

public final class ProtocoloDirectorioP2P {

    private ProtocoloDirectorioP2P() {
    }

    public static String codificar(String dato) {
        return Base64.getEncoder().encodeToString(
                dato.getBytes(StandardCharsets.UTF_8));
    }

    public static String decodificar(String dato) {
        return new String(
                Base64.getDecoder().decode(dato),
                StandardCharsets.UTF_8);
    }

    // Convierte los datos del peer en una cadena
    public static String serializar(DatosPeer peer) {
        return codificar(peer.getIdPeer()) + "|"
                + codificar(peer.getJugador()) + "|"
                + codificar(peer.getDireccionIP()) + "|"
                + peer.getPuerto() + "|"
                + codificar(peer.getIdPartida());
    }

    // Recupera los datos del peer
    public static DatosPeer deserializar(String datos) {
        String[] campos = datos.split("\\|", -1);

        if (campos.length != 5) {
            throw new IllegalArgumentException(
                    "Datos del peer invalidos");
        }

        return new DatosPeer(
                decodificar(campos[0]),
                decodificar(campos[1]),
                decodificar(campos[2]),
                Integer.parseInt(campos[3]),
                decodificar(campos[4]));
    }
}