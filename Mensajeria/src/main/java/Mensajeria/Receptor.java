package Mensajeria;

import Contratos.DatosRecibidosTCP;
import Contratos.ITransporteTCP;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.nio.charset.StandardCharsets;
import java.util.Objects;

/**
 * Recibe datos TCP, los reconstruye mediante FabricaMensajes y los deposita en
 * ColaEntrada.
 */
public class Receptor {

    private final ITransporteTCP tcp;
    private final FabricaMensajes fabrica;
    private final ColaEntrada entrada;
    private final Thread hilo;
    private volatile boolean activo;

    public Receptor(ITransporteTCP tcp, FabricaMensajes fabrica,
            ColaEntrada entrada) {
        this.tcp = tcp;
        this.fabrica = fabrica;
        this.entrada = entrada;
        hilo = new Thread(this::procesar, "mensajeria-receptor");
        hilo.setDaemon(true);
    }

    public synchronized void iniciar() {
        if (activo) {
            return;
        }
        activo = true;
        hilo.start();
    }

    public void detener() {
        activo = false;
        hilo.interrupt();
    }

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
