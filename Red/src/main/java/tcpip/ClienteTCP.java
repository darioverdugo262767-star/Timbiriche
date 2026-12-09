package tcpip;

import java.io.DataOutputStream;
import java.io.IOException;
import java.net.InetSocketAddress;
import java.net.Socket;

/**
 * Cliente de red que utiliza sockets TCP encargado de conectarse y transmitir paquetes.
 * @author Dario
 */
public class ClienteTCP {
    
    /**
     * Abre una conexion TCP hacia una direccion y puerto 
     * con un limite de conexion de 3 segundos.
     * @param ip direccion del host del servidor destino.
     * @param puerto puerto TCP de escucha del servidor destino.
     * @return Instancia del socket conectada.
     * @throws IOException Si ocurre un error de red o expira el tiempo.
     */
    public Socket conectar(String ip, int puerto) throws IOException {
        Socket socket = new Socket();
        socket.connect(new InetSocketAddress(ip, puerto), 3000);
        return socket;
    }

    /**
     * Envia un arreglo de bytes a traves del socket conectado, 
     * limitando su longitud.
     * @param socket socket TCP conectado al destinatario.
     * @param datos Datos que se transmitira.
     * @throws IOException Si los datos exceden el tamaño.
     */
    public void enviar(Socket socket, byte[] datos) throws IOException {
        if (datos.length > 1024 * 1024) throw new IOException("Bloque demasiado grande");
        synchronized (socket) {
            DataOutputStream salida = new DataOutputStream(socket.getOutputStream());
            salida.writeInt(datos.length);
            salida.write(datos);
            salida.flush();
        }
    }
}
