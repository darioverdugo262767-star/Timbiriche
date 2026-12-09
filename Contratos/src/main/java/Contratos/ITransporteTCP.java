package Contratos;

import java.io.IOException;
import java.util.Map;

/**
 *
 * @author Dario
 */
public interface ITransporteTCP extends AutoCloseable {
    
    /**
     * Inicia el servidor tcp y lanza un hilo para aceptar conexiones.
     * @param ipLocal Direccion donde escuchara el server.
     * @param puerto puerto TCP a utilizar.
     * @return El puerto que se asigno al server.
     * @throws IOException si ocurre un error al iniciar el servidor.
     */
    int iniciar(String ipLocal, int puerto) throws IOException;
    
    /**
     * Se crea una conexion hacia un servidor.
     * @param ip Direccion del destino.
     * @param puerto puerto TCP del destino.
     * @return Id de la conexion.
     * @throws IOException Si falla la conexion.
     */
    String conectar(String ip, int puerto) throws IOException;
    
    /**
     * Envia arreglos de bytes a traves de una conexion.
     * @param idConexion id de la conexion.
     * @param datos datos a enviar.
     * @throws IOException si fallo en el envio.
     */
    void enviar(String idConexion, byte[] datos) throws IOException;
    
    /**
     * Toma un paquete de la cola.
     * @param esperaMs tiempo maximo de espera.
     * @return datos recibidos.
     * @throws InterruptedException si el hilo se interrumpio en la espera. 
     */
    DatosRecibidosTCP recibir(long esperaMs) throws InterruptedException;
    
    /**
     * Obtiene un mapa con las conexiones activas.
     * @return mapa con formato (id, puerto).
     */
    Map<String, String> obtenerConexiones();
    
    /**
     * Detiene el transporte, cierra el server y las conexiones.
     * @throws IOException Si ocurre un error al cerrar.
     */
    @Override
    void close() throws IOException;
}
