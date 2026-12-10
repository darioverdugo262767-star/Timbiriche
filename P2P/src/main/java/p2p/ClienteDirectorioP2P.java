package P2P;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;
import java.util.ArrayList;
import java.util.List;

/**
 * Cliente TCP que se comunica con el servidor {@code DirectorioP2P} para
 * registrar, consultar, listar y eliminar peers en una partida.
 * @author Dario
 */
public class ClienteDirectorioP2P {
    
    /*
    Dirección IP o host del servidor DirectorioP2P.
    */
    private String direccionDirectorio;
    
    /*
    Puerto TCP del servidor DirectorioP2P.
    */
    private int puertoDirectorio;

    /**
     * Construye el cliente del directorio P2P.
     * @param direccionDirectorio dirección IP del servidor.
     * @param puertoDirectorio puerto TCP del servidor.
     */
    public ClienteDirectorioP2P(String direccionDirectorio, int puertoDirectorio) {
        this.direccionDirectorio = direccionDirectorio;
        this.puertoDirectorio = puertoDirectorio;
    }

    /**
     * Registra un peer en el directorio y le asigna el identificador de partida devuelto.
     * @param peer datos del peer a registrar.
     */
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

    /**
     * Busca un peer registrado en el directorio por su identificador.
     * @param idPeer identificador del peer.
     * @return instancia de DatosPeer o null si no existe.
     */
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

    /**
     * Obtiene la lista de peers pertenecientes a una partida.
     * @param idPartida identificador de la partida o null para listar todos.
     * @return lista de DatosPeer activos en la partida.
     */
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

    /**
     * Elimina un peer del registro del directorio.
     * @param idPeer identificador del peer a eliminar.
     */
    public void eliminarPeer(String idPeer) {
        if (idPeer != null && !idPeer.isBlank()) {
            enviarComando("ELIMINAR|" + idPeer.trim());
        }
    }

    /**
     * Abre una conexión TCP puntual, envía un comando y devuelve la respuesta.
     * @param comando instrucción en formato {@code COMANDO|PAYLOAD}.
     * @return línea de respuesta del servidor o mensaje de error.
     */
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
