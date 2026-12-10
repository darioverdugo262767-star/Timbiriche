package Mensajeria;

import Contratos.DatosRecibidosTCP;
import Contratos.ITransporteTCP;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.ObjectInputStream;

/**
 * Recibe datos TCP, los reconstruye mediante FabricaMensajes y los deposita en
 * ColaEntrada.
 */
public class Receptor {

    /*
    Transporte TCP desde el cual se leen los paquetes de datos entrantes.
    */
    private final ITransporteTCP tcp;
    
    /*
    Fábrica de mensajes asociada al componente de mensajería.
    */
    private final FabricaMensajes fabrica;
    
    /*
    Cola bloqueante donde se depositan los mensajes completos recibidos.
    */
    private final ColaEntrada entrada;
    
    /*
    Hilo dedicado a escuchar y procesar continuamente los datos TCP.
    */
    private final Thread hilo;
    
    /*
    Bandera que controla el ciclo de ejecución del hilo receptor.
    */
    private volatile boolean activo;

    /**
     * Construye el receptor TCP vinculado a la cola de entrada de mensajes.
     * @param tcp transporte TCP encargado de recibir los paquetes de red.
     * @param fabrica fábrica de instancias de mensajes.
     * @param entrada cola de entrada donde se almacenan los mensajes reconstruidos.
     */
    public Receptor(ITransporteTCP tcp, FabricaMensajes fabrica,
            ColaEntrada entrada) {
        this.tcp = tcp;
        this.fabrica = fabrica;
        this.entrada = entrada;
        hilo = new Thread(this::procesar, "mensajeria-receptor");
        hilo.setDaemon(true);
    }

    /**
     * Inicia el hilo encargado de recibir y encolar los mensajes entrantes.
     */
    public synchronized void iniciar() {
        if (activo) {
            return;
        }
        activo = true;
        hilo.start();
    }

    /**
     * Detiene la recepción de datos e interrumpe el hilo trabajador.
     */
    public void detener() {
        activo = false;
        hilo.interrupt();
    }

    /**
     * Ciclo continuo que espera tramas TCP, las deserializa en IMensajeCompleto.
     * y las agrega a ColaEntrada.
     */
    private void procesar() {
        while (activo) {
            try {
                DatosRecibidosTCP datos = tcp.recibir(500);
                if (datos == null) {
                    continue;
                }

                IMensajeCompleto mensaje
                        = deserializar(datos.getDatos());

                entrada.agregar(mensaje);
            } catch (InterruptedException ex) {
                Thread.currentThread().interrupt();
                break;
            } catch (IllegalArgumentException ex) {
                System.err.println("Receptor: mensaje inválido: " + ex.getMessage());
            } catch (IOException ex) {

                System.err.println(ex.getMessage());

            } catch (ClassNotFoundException ex) {

                System.err.println(ex.getMessage());

            }
        }
    }

    /**
     * Reconstruye un objeto IMensajeCompleto a partir de un arreglo de bytes.
     * @param datos bytes recibidos desde el transporte TCP.
     * @return instancia deserializada de IMensajeCompleto.
     * @throws IOException si ocurre un error de lectura o el objeto no es válido.
     * @throws ClassNotFoundException si no se encuentra la clase del objeto serializado.
     */
    private IMensajeCompleto deserializar(byte[] datos)
            throws IOException, ClassNotFoundException {

        try (
                ByteArrayInputStream bytes
                = new ByteArrayInputStream(datos); ObjectInputStream entrada
                = new ObjectInputStream(bytes)) {

            Object objeto = entrada.readObject();

            if (!(objeto instanceof IMensajeCompleto mensaje)) {
                throw new IOException("Objeto recibido no válido");
            }

            return mensaje;
        }
    }

}
