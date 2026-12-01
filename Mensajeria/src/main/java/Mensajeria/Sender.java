package Mensajeria;

import Contratos.ITransporteTCP;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.ObjectOutputStream;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

/**
 * Consume ColaSalida y envía cada mensaje por el transporte TCP.
 */
public class Sender {

    private final ITransporteTCP tcp;
    private final ColaSalida salida;
    private final Map<String, String> conexiones = new HashMap<>();
    private final Thread hilo;
    private volatile boolean activo;

    public Sender(ITransporteTCP tcp, ColaSalida salida) {
        this.tcp = tcp;
        this.salida = Objects.requireNonNull(salida, "salida");
        hilo = new Thread(this::procesarSalida, "mensajeria-sender");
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
