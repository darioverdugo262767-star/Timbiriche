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
 * Permite la comunicación con el servidor del directorio P2P mediante TCP.
 * Se encarga de registrar, buscar, consultar y eliminar peers del directorio.
 *
 * @author Dario
 */
public class ClienteDirectorioP2P {

    /**
     * Dirección IP del servidor del directorio P2P.
     */
    private String direccionDirectorio;

    /**
     * Puerto de comunicación del servidor del directorio.
     */
    private int puertoDirectorio;

    /**
     * Inicializa el cliente con la dirección y el puerto del directorio P2P.
     *
     * @param direccionDirectorio Dirección del servidor del directorio.
     * @param puertoDirectorio Puerto de comunicación del servidor.
     */
    public ClienteDirectorioP2P(String direccionDirectorio, int puertoDirectorio) {
        this.direccionDirectorio = direccionDirectorio;
        this.puertoDirectorio = puertoDirectorio;
    }

    /**
     * Registra un peer en el directorio y actualiza el identificador
     * de la partida asignada por el servidor.
     * Si el peer es nulo, no se realiza el registro.
     *
     * @param peer Datos del peer que se desea registrar.
     * @throws IllegalStateException Si no se puede registrar el peer.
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
     * Busca un peer registrado en el directorio mediante su identificador.
     *
     * @param idPeer Identificador del peer que se desea buscar.
     * @return Datos del peer encontrado, o null si no se encuentra,
     * el identificador es inválido o la respuesta no contiene los datos necesarios.
     * @throws NumberFormatException Si el puerto recibido no es un número válido.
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
     * Obtiene los peers registrados en una partida.
     * Si no se proporciona un identificador, solicita todos los peers
     * registrados en el directorio.
     *
     * @param idPartida Identificador de la partida que se desea consultar.
     * @return Lista de peers obtenidos del directorio, o una lista vacía
     * si no se reciben datos o la respuesta indica un error.
     * @throws NumberFormatException Si alguno de los puertos recibidos
     * no es un número válido.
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
     * Solicita la eliminación de un peer del directorio.
     * Si el identificador es nulo o está vacío, no se envía la solicitud.
     *
     * @param idPeer Identificador del peer que se desea eliminar.
     */
    public void eliminarPeer(String idPeer) {
        if (idPeer != null && !idPeer.isBlank()) {
            enviarComando("ELIMINAR|" + idPeer.trim());
        }
    }

    /**
     * Establece una conexión TCP con el servidor, envía un comando
     * y obtiene la respuesta correspondiente.
     * La conexión se cierra automáticamente al finalizar la operación.
     *
     * @param comando Comando que se enviará al servidor.
     * @return Respuesta del servidor, null si se alcanza el fin del flujo
     * sin recibir una línea, o una cadena con el mensaje de error
     * si ocurre una excepción durante la comunicación.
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
