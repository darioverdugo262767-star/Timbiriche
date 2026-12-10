package directorioP2P;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.InetAddress;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.ArrayList;
import java.util.List;

/**
 * Servidor TCP centralizado de descubrimiento y gestión de salas P2P.
 * Administra el registro, búsqueda y listado de peers activos por partida.
 * @author Dario
 */
public class ServicioDirectorioP2P {

    /*
    Límite máximo de jugadores admitidos por partida.
    */
    private static final int MAX_JUGADORES = 4;

    /*
    Dirección IP de escucha del servidor.
    */
    private String ip;
    
    /*
    Puerto TCP de escucha del servidor.
    */
    private int puerto;
    
    /*
    Socket servidor que acepta conexiones entrantes.
    */
    private ServerSocket serverSocket;
    
    /*
    Hilo principal encargado de aceptar clientes.
    */
    private Thread hiloServidor;
    
    /*
    Indica si el servidor se encuentra en ejecución.
    */
    private volatile boolean activo;

    /*
    Lista serializada de peers registrados en la partida actual.
    */
    private List<String> peersRegistrados;
    
    /*
    Identificador de la partida activa en curso.
    */
    private String idPartidaActual;
    
    /*
    Contador consecutivo para generar identificadores de partida.
    */
    private int consecutivoPartida;
    
    /*
    Indica si la partida ya inició y cerró admisión a nuevos jugadores.
    */
    private boolean partidaIniciada;

    /**
     * Construye el servicio escuchando en todas las interfaces locales.
     * @param puerto puerto TCP de escucha.
     */
    public ServicioDirectorioP2P(int puerto) {
        this("0.0.0.0", puerto);
    }

    /**
     * Construye el servicio en una IP y puerto específicos.
     * @param ip dirección IP de escucha.
     * @param puerto puerto TCP de escucha.
     */
    public ServicioDirectorioP2P(String ip, int puerto) {
        this.ip = (ip == null || ip.isBlank()) ? "0.0.0.0" : ip;
        this.puerto = puerto;
        this.peersRegistrados = new ArrayList<>();
        this.consecutivoPartida = 0;
        this.idPartidaActual = null;
        this.partidaIniciada = false;
    }

    /**
     * Inicia el socket servidor y el hilo de aceptación de conexiones.
     */
    public synchronized void iniciar() {
        if (activo) {
            return;
        }
        try {
            serverSocket = new ServerSocket(puerto, 50, InetAddress.getByName(ip));
            this.puerto = serverSocket.getLocalPort();
            activo = true;

            hiloServidor = new Thread(this::aceptarConexiones, "servicio-directorio-p2p");
            hiloServidor.setDaemon(true);
            hiloServidor.start();
        } catch (IOException ex) {
            throw new IllegalStateException("No se pudo iniciar ServicioDirectorioP2P en " + ip + ":" + puerto, ex);
        }
    }

    /**
     * Detiene el servidor y cierra su socket de escucha.
     */
    public synchronized void detener() {
        activo = false;
        if (serverSocket != null && !serverSocket.isClosed()) {
            try {
                serverSocket.close();
            } catch (IOException ignored) {
            }
        }
    }

    /**
     * Obtiene el puerto TCP asignado al servidor.
     * @return puerto de escucha.
     */
    public int getPuerto() {
        return puerto;
    }

    /**
     * Bucle de aceptación que delega cada conexión entrante a un hilo independiente.
     */
    private void aceptarConexiones() {
        while (activo) {
            try {
                Socket cliente = serverSocket.accept();
                Thread hiloCliente = new Thread(() -> atenderCliente(cliente));
                hiloCliente.setDaemon(true);
                hiloCliente.start();
            } catch (IOException ex) {
                if (activo) {
                    System.err.println("[DirectorioP2P] Error aceptando conexion: " + ex.getMessage());
                }
            }
        }
    }

    /**
     * Lee la petición de un cliente, la procesa y envía la respuesta por el socket.
     * @param cliente socket conectado del cliente.
     */
    private void atenderCliente(Socket cliente) {
        try (Socket socket = cliente;
             BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
             PrintWriter out = new PrintWriter(socket.getOutputStream(), true)) {

            String linea = in.readLine();
            if (linea != null && !linea.isBlank()) {
                String respuesta = procesarSolicitud(linea.trim());
                out.println(respuesta);
            }
        } catch (IOException ex) {
            System.err.println("[DirectorioP2P] Error atendiendo cliente: " + ex.getMessage());
        }
    }

    /**
     * Interpreta y ejecuta el comando recibido (REGISTRAR, BUSCAR, LISTAR, etc.).
     * @param solicitud línea de comando en formato {@code COMANDO|PAYLOAD}.
     * @return respuesta resultante para el cliente.
     */
    private synchronized String procesarSolicitud(String solicitud) {
        String[] partes = solicitud.split("\\|", 2);
        String comando = partes[0].trim().toUpperCase();
        String payload = partes.length > 1 ? partes[1].trim() : "";

        switch (comando) {
            case "REGISTRAR":
                return registrarPeer(payload);

            case "BUSCAR":
                return buscarPeer(payload);

            case "LISTAR":
                return listarPeers(payload);

            case "CERRAR_ADMISION":
                if (payload.isEmpty() || payload.equalsIgnoreCase(idPartidaActual)) {
                    partidaIniciada = true;
                }
                return "OK|ADMISION_CERRADA";

            case "FINALIZAR_PARTIDA":
                if (payload.isEmpty() || payload.equalsIgnoreCase(idPartidaActual)) {
                    peersRegistrados.clear();
                    partidaIniciada = false;
                    idPartidaActual = null;
                }
                return "OK|PARTIDA_FINALIZADA";

            case "ELIMINAR":
                peersRegistrados.removeIf(reg -> {
                    String[] campos = reg.split(",");
                    return campos.length > 0 && campos[0].equalsIgnoreCase(payload);
                });
                if (peersRegistrados.isEmpty()) {
                    partidaIniciada = false;
                    idPartidaActual = null;
                }
                return "OK";

            default:
                return "ERROR|Comando desconocido";
        }
    }

    /**
     * Valida e inscribe un nuevo peer en la partida actual.
     * @param registro datos del peer en formato {@code idPeer,jugador,ip,puerto}.
     * @return {@code OK|idPartida} o mensaje de error.
     */
    private String registrarPeer(String registro) {
        if (partidaIniciada && peersRegistrados.isEmpty()) {
            partidaIniciada = false;
            idPartidaActual = null;
        }
        if (partidaIniciada) {
            return "ERROR|La partida ya inicio, no se admiten mas jugadores";
        }
        if (peersRegistrados.size() >= MAX_JUGADORES) {
            partidaIniciada = true;
            return "ERROR|Partida llena (maximo 4 jugadores)";
        }

        String[] campos = registro.split(",");
        if (campos.length < 4 || campos[0].isBlank()) {
            return "ERROR|Datos de peer invalidos";
        }
        String idPeer = campos[0].trim();
        String jugador = campos[1].trim();
        String ipPeer = campos[2].trim();
        String puertoPeer = campos[3].trim();

        for (String existente : peersRegistrados) {
            String nombreExistente = existente.split(",")[1];
            if (nombreExistente.equalsIgnoreCase(jugador)) {
                return "ERROR|El nombre '" + jugador + "' ya esta en uso";
            }
        }

        if (idPartidaActual == null) {
            consecutivoPartida++;
            idPartidaActual = "PARTIDA-" + consecutivoPartida;
        }

        String entradaCompleta = idPeer + "," + jugador + "," + ipPeer + "," + puertoPeer + "," + idPartidaActual;
        peersRegistrados.add(entradaCompleta);

        if (peersRegistrados.size() >= MAX_JUGADORES) {
            partidaIniciada = true;
        }
        return "OK|" + idPartidaActual;
    }

    /**
     * Busca un peer registrado por su identificador.
     * @param idPeerBuscado identificador del peer.
     * @return cadena con los datos del peer o {@code NO_ENCONTRADO}.
     */
    private String buscarPeer(String idPeerBuscado) {
        for (String existente : peersRegistrados) {
            String[] campos = existente.split(",");
            if (campos.length >= 5 && campos[0].equalsIgnoreCase(idPeerBuscado)) {
                return existente;
            }
        }
        return "NO_ENCONTRADO";
    }

    /**
     * Devuelve todos los peers registrados separados por punto y coma.
     * @param idPartidaFiltro filtro opcional por identificador de partida.
     * @return listado serializado de peers o cadena vacía.
     */
    private String listarPeers(String idPartidaFiltro) {
        if (idPartidaActual == null || peersRegistrados.isEmpty()) {
            return "";
        }
        if (!idPartidaFiltro.isEmpty() && !idPartidaFiltro.equalsIgnoreCase(idPartidaActual)) {
            return "";
        }
        return String.join(";", peersRegistrados);
    }
}
