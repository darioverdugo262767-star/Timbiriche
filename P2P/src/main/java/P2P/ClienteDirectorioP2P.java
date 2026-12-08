package P2P;

import Contratos.DatosRecibidosTCP;
import Contratos.ITransporteTCP;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import tcpip.TransporteTCP;

public class ClienteDirectorioP2P {

    private final String direccionDirectorio;
    private final int puertoDirectorio;

    public ClienteDirectorioP2P(String direccionDirectorio, int puertoDirectorio) {
        this.direccionDirectorio = direccionDirectorio;
        this.puertoDirectorio = puertoDirectorio;
    }

    // Registrar un jugador en el directorio
    public void registrarPeer(DatosPeer peer) {
        solicitar("REGISTRAR|" + ProtocoloDirectorioP2P.serializar(peer));
    }

    // Buscar un jugador por su identificador
    public DatosPeer buscarPeer(String idPeer) {
        String respuesta = solicitar("BUSCAR|" 
                + ProtocoloDirectorioP2P.codificar(idPeer));

        return respuesta.isEmpty() ? null 
                : ProtocoloDirectorioP2P.deserializar(respuesta);
    }

    // Obtener los jugadores de una partida
    public List<DatosPeer> obtenerPeersPartida(String idPartida) {
        String respuesta = solicitar("LISTAR|" 
                + ProtocoloDirectorioP2P.codificar(idPartida));

        List<DatosPeer> peers = new ArrayList<>();

        if (!respuesta.isEmpty()) {
            for (String linea : respuesta.split("\n")) {
                peers.add(ProtocoloDirectorioP2P.deserializar(linea));
            }
        }

        return peers;
    }

    // Eliminar un jugador del directorio
    public void eliminarPeer(String idPeer) {
        solicitar("ELIMINAR|" 
                + ProtocoloDirectorioP2P.codificar(idPeer));
    }

    // Enviar una solicitud al servidor del directorio
    private String solicitar(String peticion) {

        try (ITransporteTCP transporte = new TransporteTCP()) {

            transporte.iniciar("127.0.0.1", 0);

            String conexion = transporte.conectar(
                    direccionDirectorio, puertoDirectorio);

            transporte.enviar(conexion, 
                    peticion.getBytes(StandardCharsets.UTF_8));

            DatosRecibidosTCP datos = transporte.recibir(3000);

            if (datos == null || !conexion.equals(datos.getIdConexion())) {
                throw new IllegalStateException(
                        "El directorio no respondio");
            }

            String respuesta = new String(
                    datos.getDatos(), StandardCharsets.UTF_8);

            if (!respuesta.startsWith("OK|")) {
                throw new IllegalStateException(
                        "Error del directorio: " + respuesta);
            }

            return respuesta.substring(3);

        } catch (IOException ex) {
            throw new IllegalStateException(
                    "No se pudo conectar con el directorio", ex);

        } catch (InterruptedException ex) {
            Thread.currentThread().interrupt();

            throw new IllegalStateException(
                    "Consulta interrumpida", ex);
        }
    }
}