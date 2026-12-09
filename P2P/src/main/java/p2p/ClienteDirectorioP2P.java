package P2P;

import Contratos.DatosRecibidosTCP;
import Contratos.ITransporteTCP;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import tcpip.TransporteTCP;


/**
 *
 * @author Dario
 */
public class ClienteDirectorioP2P {
    private String direccionDirectorio;
    private int puertoDirectorio;

    public ClienteDirectorioP2P(String direccionDirectorio, int puertoDirectorio) {
        this.direccionDirectorio = direccionDirectorio;
        this.puertoDirectorio = puertoDirectorio;
    }

    public void registrarPeer(DatosPeer peer) {
        if (peer == null) {
            return;
        }
        String payload = peer.getIdPeer() + "," + peer.getJugador() + "," + peer.getDireccionIP()+ "," + peer.getPuerto();
        String respuesta = enviarComando("REGISTRAR|" + payload);
        if (respuesta != null && respuesta.startsWith("OK|")) {
            String idPartidaAsignado = respuesta.split("\\|", 2)[1].trim();
            peer.setIdPartida(idPartidaAsignado);
        } else {
            peer.setIdPartida(null);
            throw new IllegalStateException(respuesta != null ? respuesta : "No se pudo registrar el peer");
        }
    }

    public DatosPeer buscarPeer(String idPeer) {
        if (idPeer == null || idPeer.isBlank()) {
            return null;
        }
        String respuesta = enviarComando("BUSCAR|" + idPeer.trim());
        if (respuesta == null || respuesta.isBlank() || respuesta.startsWith("ERROR") || "NO_ENCONTRADO".equals(respuesta)) {
            return null;
        }
        String[] campos = respuesta.split(",");
        if (campos.length >= 5) {
            return new DatosPeer(
                    campos[0].trim(),
                    campos[1].trim(),
                    campos[2].trim(),
                    Integer.parseInt(campos[3].trim()),
                    campos[4].trim()
            );
        }
        return null;
    }

    public List<DatosPeer> obtenerPeersPartida(String idPartida) {
        List<DatosPeer> lista = new ArrayList<>();
        String comando = (idPartida == null || idPartida.isBlank()) ? "LISTAR" : "LISTAR|" + idPartida.trim();
        String respuesta = enviarComando(comando);
        if (respuesta == null || respuesta.isBlank() || respuesta.startsWith("ERROR")) {
            return lista;
        }
        for (String item : respuesta.split(";")) {
            String[] campos = item.split(",");
            if (campos.length >= 5) {
                lista.add(new DatosPeer(
                        campos[0].trim(),
                        campos[1].trim(),
                        campos[2].trim(),
                        Integer.parseInt(campos[3].trim()),
                        campos[4].trim()
                ));
            }
        }
        return lista;
    }

    public void eliminarPeer(String idPeer) {
        if (idPeer != null && !idPeer.isBlank()) {
            enviarComando("ELIMINAR|" + idPeer.trim());
        }
    }

    private String enviarComando(String comando) {
        try (Socket socket = new Socket(direccionDirectorio, puertoDirectorio);
             PrintWriter out = new PrintWriter(socket.getOutputStream(), true);
             BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream()))) {
            out.println(comando);
            return in.readLine();
        } catch (Exception e) {
            return "ERROR|" + e.getMessage();
        }
    }
}
