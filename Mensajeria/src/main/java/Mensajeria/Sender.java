package Mensajeria;

import Contratos.ITransporteTCP;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.ObjectOutputStream;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

/**
 * Consume ColaSalida y envía cada mensaje por el transporte TCP.
 */
public class Sender {

    /*
    Transporte TCP utilizado para abrir conexiones y transmitir tramas de bytes.
    */
    private final ITransporteTCP tcp;
    
    /*
    Cola bloqueante de mensajes pendientes de envío.
    */
    private final ColaSalida salida;
    
    /*
    Caché de conexiones TCP activas indexadas por "ip:puerto".
    */
    private final Map<String, String> conexiones = new HashMap<>();
    
    /*
    Hilo dedicado a procesar continuamente la cola de salida.
    */
    private final Thread hilo;
    
    /*
    Bandera que controla el ciclo de ejecución del hilo de envío.
    */
    private volatile boolean activo;

    /**
     * Construye el consumidor de salida asociado al transporte TCP.
     * @param tcp transporte TCP encargado del envío físico de datos.
     * @param salida cola de salida de donde se extraen los mensajes completos.
     */
    public Sender(ITransporteTCP tcp, ColaSalida salida) {
        this.tcp = tcp;
        this.salida = Objects.requireNonNull(salida, "salida");
        hilo = new Thread(this::procesarSalida, "mensajeria-sender");
        hilo.setDaemon(true);
    }

    /**
     * Inicia el hilo encargado de consumir y enviar los mensajes de la cola de salida.
     */
    public synchronized void iniciar() {
        if (activo) {
            return;
        }
        activo = true;
        hilo.start();
    }

    /**
     * Detiene el procesamiento de envíos e interrumpe el hilo trabajador.
     */
    public void detener() {
        activo = false;
        hilo.interrupt();
    }

    /**
     * Ciclo continuo que extrae mensajes de {@link ColaSalida}, reutiliza o establece
     * la conexión TCP hacia el destino y transmite el mensaje serializado.
     */
    private void procesarSalida() {
        while (activo) {
            try {
                IMensajeCompleto mensaje = salida.tomar(500);
                if (mensaje == null) {
                    continue;
                }

                String destino = mensaje.getIpDestinatario()
                        + ":" + mensaje.getPuertoDestinatario();
                String idConexion = conexiones.get(destino);

                if (idConexion == null) {
                    idConexion = tcp.conectar(
                            mensaje.getIpDestinatario(),
                            mensaje.getPuertoDestinatario());
                    conexiones.put(destino, idConexion);
                }

                try {
                    tcp.enviar(idConexion, serializar(mensaje));
                } catch (IOException ex) {
                    conexiones.remove(destino);
                    throw ex;
                }
            } catch (InterruptedException ex) {
                Thread.currentThread().interrupt();
                break;
            } catch (IOException | RuntimeException ex) {
                System.err.println("Sender: " + ex.getMessage());
            }
        }
    }

    /**
     * Convierte un objeto {@link IMensajeCompleto} en un arreglo de bytes mediante serialización Java.
     * @param mensaje mensaje completo a serializar.
     * @return representación binaria del mensaje.
     * @throws IOException si ocurre un error de escritura en el flujo de bytes.
     */
    private byte[] serializar(IMensajeCompleto mensaje)
            throws IOException {

        ByteArrayOutputStream bytes = new ByteArrayOutputStream();

        try (ObjectOutputStream salida
                = new ObjectOutputStream(bytes)) {

            salida.writeObject(mensaje);
            salida.flush();

            return bytes.toByteArray();
        }
    }

}
