package tcpip;

import java.io.DataInputStream;
import java.io.IOException;
import java.net.InetSocketAddress;
import java.net.ServerSocket;
import java.net.Socket;

/**
 * Servidor de red TCP encargado de escuchar conexiones entrantes y leer Datos.
 * @author Dario
 */
public class ServidorTCP implements AutoCloseable{
    
    /**
     * Instancia del socket servidor.
     */
    private ServerSocket servidor;

    /**
     * Enlaza el socket servidor a una direccion y puerto especificado
     * y comienza a escuchar.
     * @param ip Direccion donde escuchara el servidor.
     * @param puerto purerto TCP reservado para el servidor.
     * @return Puerto local donde el servidor esta funcionando.
     * @throws IOException Si el puerto no se pudo asignar.
     */
    public int escuchar(String ip, int puerto) throws IOException {
        servidor = new ServerSocket();
        servidor.bind(new InetSocketAddress(ip, puerto));
        return servidor.getLocalPort();
    }

    /**
     * Devulve la conexion al cliente que se conecte.
     * @return el socket del cliente conectado.
     * @throws IOException si no se pudo completar la conexion.
     */
    public Socket aceptarConexion() throws IOException {
        return servidor.accept();
    }

    /**
     * Lee el tamaño del mensaje y despues lo descarga.
     * @param socket socket que envia los datos.
     * @return arreglo de bytes con el mensaje.
     * @throws IOException si el tamaño es grande o 
     * ocurre un error de conexion.
     */
    public byte[] recibir(Socket socket) throws IOException {
        DataInputStream entrada = new DataInputStream(socket.getInputStream());
        int longitud = entrada.readInt();
        if (longitud < 0 || longitud > 1024 * 1024) {
            throw new IOException("Bloque demasiado grande o invalido");
        }
        byte[] datos = new byte[longitud];
        entrada.readFully(datos);
        return datos;
    }

    /**
     * Cierra el servidor y libera el puerto.
     * @throws IOException Si ocurre un error al cerrar.
     */
    public void close() throws IOException {
        if (servidor != null) servidor.close();
    }
}
