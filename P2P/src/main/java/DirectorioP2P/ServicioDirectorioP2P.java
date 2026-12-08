package DirectorioP2P;

import Contratos.DatosRecibidosTCP;
import Contratos.ITransporteTCP;
import P2P.DatosPeer;
import P2P.ProtocoloDirectorioP2P;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;
import tcpip.TransporteTCP;

public class ServicioDirectorioP2P {

    private final Map<String, DatosPeer> peersRegistrados = new ConcurrentHashMap<>();
    private final ITransporteTCP transporte;
    private final String ip;
    private int puerto;
    private volatile boolean activo;
    private Thread hilo;

    public ServicioDirectorioP2P(ITransporteTCP transporte, String ip, int puerto) {
        this.transporte = transporte;
        this.ip = ip;
        this.puerto = puerto;
    }

    public ServicioDirectorioP2P(String ip, int puerto) {
        this(new TransporteTCP(), ip, puerto);
    }

    // Iniciar el servidor del directorio
    public synchronized void iniciar() {
        if (activo) {
            return;
        }

        try {
            puerto = transporte.iniciar(ip, puerto);
            activo = true;

            hilo = new Thread(this::atenderPeticiones, "directorio-p2p");
            hilo.setDaemon(true);
            hilo.start();

        } catch (IOException ex) {
            throw new IllegalStateException(
                    "No se pudo iniciar el directorio", ex);
        }
    }

    // Detener el servidor
    public synchronized void detener() {
        activo = false;

        if (hilo != null) {
            hilo.interrupt();
        }

        try {
            transporte.close();

        } catch (IOException ex) {
            throw new IllegalStateException(
                    "No se pudo cerrar el directorio", ex);

        } finally {
            peersRegistrados.clear();
        }
    }

    public int getPuerto() {
        return puerto;
    }

    // Registrar un peer
    public void registrarPeer(DatosPeer datos) {
        if (datos.getIdPeer().isBlank()
                || datos.getJugador().isBlank()
                || datos.getIdPartida().isBlank()
                || datos.getPuerto() == 0) {

            throw new IllegalArgumentException(
                    "Datos del peer incompletos");
        }

        peersRegistrados.put(datos.getIdPeer(), datos);
    }

    // Buscar un peer por su id
    public DatosPeer buscarPeer(String idPeer) {
        return peersRegistrados.get(idPeer);
    }

    // Eliminar un peer del directorio
    public void eliminarPeer(String idPeer) {
        peersRegistrados.remove(idPeer);
    }

    // Obtener los peers de una partida
    public List<DatosPeer> obtenerPeersPartida(String idPartida) {

        List<DatosPeer> peers = new ArrayList<>();

        for (DatosPeer peer : peersRegistrados.values()) {
            if (peer.getIdPartida().equals(idPartida)) {
                peers.add(peer);
            }
        }

        return peers;
    }

    // Recibir y responder las peticiones de los clientes
    private void atenderPeticiones() {

        while (activo) {
            try {
                DatosRecibidosTCP datos = transporte.recibir(500);

                if (datos == null) {
                    continue;
                }

                String peticion = new String(
                        datos.getDatos(), StandardCharsets.UTF_8);

                String respuesta;

                try {
                    respuesta = "OK|" + procesarPeticion(peticion);

                } catch (RuntimeException ex) {
                    respuesta = "ERROR|Peticion invalida";
                }

                transporte.enviar(
                        datos.getIdConexion(),
                        respuesta.getBytes(StandardCharsets.UTF_8));

            } catch (InterruptedException ex) {
                Thread.currentThread().interrupt();
                break;

            } catch (IOException ex) {
                if (activo) {
                    System.err.println(
                            "Directorio P2P: " + ex.getMessage());
                }
            }
        }
    }

    // Procesar las operaciones solicitadas
    private String procesarPeticion(String peticion) {

        String[] partes = peticion.split("\\|", 2);

        if (partes.length != 2) {
            throw new IllegalArgumentException(
                    "Peticion incompleta");
        }

        return switch (partes[0]) {

            case "REGISTRAR" -> {
                registrarPeer(
                        ProtocoloDirectorioP2P.deserializar(partes[1]));
                yield "";
            }

            case "BUSCAR" -> {
                DatosPeer peer = buscarPeer(
                        ProtocoloDirectorioP2P.decodificar(partes[1]));

                yield peer == null ? ""
                        : ProtocoloDirectorioP2P.serializar(peer);
            }

            case "LISTAR" ->
                obtenerPeersPartida(
                        ProtocoloDirectorioP2P.decodificar(partes[1]))
                        .stream()
                        .map(ProtocoloDirectorioP2P::serializar)
                        .collect(Collectors.joining("\n"));

            case "ELIMINAR" -> {
                eliminarPeer(
                        ProtocoloDirectorioP2P.decodificar(partes[1]));
                yield "";
            }

            default -> throw new IllegalArgumentException(
                    "Operacion desconocida");
        };
    }

    // Ejecutar el servidor del directorio
    public static void main(String[] args) throws InterruptedException {

        String ip = args.length > 0 ? args[0] : "127.0.0.1";
        int puerto = args.length > 1 ? Integer.parseInt(args[1]) : 5000;

        ServicioDirectorioP2P servidor = new ServicioDirectorioP2P(ip, puerto);

        servidor.iniciar();

        Runtime.getRuntime().addShutdownHook(
                new Thread(servidor::detener));

        System.out.println("Directorio P2P activo en "
                + ip + ":" + servidor.getPuerto());

        new java.util.concurrent.CountDownLatch(1).await();
    }
}