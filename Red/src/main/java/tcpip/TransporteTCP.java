package tcpip;

import Contratos.DatosRecibidosTCP;
import Contratos.ITransporteTCP;
import Libreria.ColaGenerica;
import java.io.IOException;
import java.net.Socket;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Capa de transporte TCP que envia y recibe mensajes de red delegando 
 * las tareas y administrando las conexiones.
 * @author Dario
 */
public class TransporteTCP implements ITransporteTCP{
    
    /*
    Servidor encargado de recibir y escuchar.
    */
    private final ServidorTCP servidor = new ServidorTCP();
    
    /*
    Cliente encargado de conectarse y enviar.
    */
    private final ClienteTCP cliente = new ClienteTCP();
    
    /*
    Cola segura donde se alamcenan los mensajes recibidos.
    */
    private final ColaGenerica<DatosRecibidosTCP> cola = new ColaGenerica<>();
    
    /*
    Mapa de conexiones.
    */
    private final Map<String, Socket> conexiones = new ConcurrentHashMap<>();
    
    /*
    Contador para asignar ids a las conexiones.
    */
    private final AtomicInteger siguienteId = new AtomicInteger(0);
    
    /*
    Indica si el servicio de transporte esta activo.
    */
    private volatile boolean activo;

    /**
     * Inicia el servidor tcp y lanza un hilo para aceptar conexiones.
     * @param ipLocal Direccion donde escuchara el server.
     * @param puerto puerto TCP a utilizar.
     * @return El puerto que se asigno al server.
     * @throws IOException si ocurre un error al iniciar el servidor.
     */
    @Override
    public synchronized int iniciar(String ipLocal, int puerto) throws IOException {
        if (activo) throw new IllegalStateException("Ya esta iniciado");
        int puertoAsignado = servidor.escuchar(ipLocal, puerto);
        activo = true;
        Thread hilo = new Thread(() -> {
            while (activo) {
                try {
                    registrar(servidor.aceptarConexion());
                } catch (IOException ex) {
                    if (activo) System.err.println("Error al aceptar: " + ex.getMessage());
                    break;
                }
            }
        }, "tcp-escucha");
        hilo.setDaemon(true);
        hilo.start();
        return puertoAsignado;
    }

    /**
     * Se crea una conexion hacia un servidor.
     * @param ip Direccion del destino.
     * @param puerto puerto TCP del destino.
     * @return Id de la conexion.
     * @throws IOException Si falla la conexion.
     */
    @Override
    public String conectar(String ip, int puerto) throws IOException {
        if (!activo) throw new IllegalStateException("Primero llama a iniciar()");
        return registrar(cliente.conectar(ip, puerto));
    }

    /**
     * Registra un socket conectado y se le asigna un id, 
     * ademas se arranca un hilo para escuchar los datos 
     * que llegen por la conexion.
     * @param socket socket Conetado.
     * @return Id de la conexion.
     */
    private String registrar(Socket socket) {
        String id = generarId();
        conexiones.put(id, socket);
        Thread hilo = new Thread(() -> {
            try {
                while (activo) {
                    byte[] datos = servidor.recibir(socket);
                    cola.agregar(new DatosRecibidosTCP(id,
                            socket.getInetAddress().getHostAddress(), socket.getPort(), datos));
                }
            } catch (IOException ex) {
                // La conexion se cerro o fallo.
            } catch (InterruptedException ex) {
                Thread.currentThread().interrupt();
            } finally {
                conexiones.remove(id);
                try {
                    socket.close(); 
                } catch (IOException ignorada) {
                
                }
            }
        }, "tcp-lector-" + id);
        hilo.setDaemon(true);
        hilo.start();
        return id;
    }

    /**
     * Envia arreglos de bytes a traves de una conexion.
     * @param idConexion id de la conexion.
     * @param datos datos a enviar.
     * @throws IOException si fallo en el envio.
     */
    @Override
    public void enviar(String idConexion, byte[] datos) throws IOException {
        Socket socket = conexiones.get(idConexion);
        if (socket == null || socket.isClosed()) {
            throw new IOException("Conexion no disponible: " + idConexion);
        }
        cliente.enviar(socket, datos);
    }

    /**
     * Toma un paquete de la cola.
     * @param esperaMs tiempo maximo de espera.
     * @return datos recibidos.
     * @throws InterruptedException si el hilo se interrumpio en la espera. 
     */
    @Override
    public DatosRecibidosTCP recibir(long esperaMs) throws InterruptedException {
        return cola.tomar(esperaMs);
    }

    /**
     * Obtiene un mapa con las conexiones activas.
     * @return mapa con formato (id, puerto).
     */
    @Override
    public Map<String, String> obtenerConexiones() {
        Map<String, String> resultado = new HashMap<>();
        conexiones.forEach((id, socket) -> resultado.put(id,
                socket.getInetAddress().getHostAddress() + ":" + socket.getPort()));
        return resultado;
    }
    
    /**
     * Genera un id para cada conexion.
     * @return 
     */
    private synchronized String generarId() {
        return "c" + siguienteId.incrementAndGet();
    }

    /**
     * Detiene el transporte, cierra el server y las conexiones.
     * @throws IOException Si ocurre un error al cerrar.
     */
    @Override
    public synchronized void close() throws IOException {
        activo = false;
        servidor.close();
        for (Socket socket : conexiones.values()) {
            try {
                socket.close(); 
            } catch (IOException ignorada) {
            
            }
        }
        conexiones.clear();
    }
}
