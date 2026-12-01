package Mensajeria;

import Contratos.IReceptor;
import java.util.Objects;

/**
 * Distribuye los mensajes recibidos: NORMAL va al receptor de la aplicación y
 * los demás tipos al componente administrativo.
 */
public class Handler {

    private final ColaEntrada entrada;
    private volatile IReceptor receptor;
    private volatile IAdministrativo administrativo;
    private final Thread hilo;
    private volatile boolean activo;

    public Handler(ColaEntrada entrada) {
        this.entrada = entrada;
        hilo = new Thread(this::procesar, "mensajeria-handler");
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

    public void configurarDestinatarios(
            IReceptor receptor, IAdministrativo administrativo) {
        this.receptor = receptor;
        this.administrativo = administrativo;
    }

    private void procesar() {
        while (activo) {
            try {
                IMensajeCompleto mensaje = entrada.tomar(500);
                if (mensaje == null) {
                    continue;
                }

                if (mensaje.getTipo() == TipoMensaje.NORMAL) {
                    IReceptor destino = receptor;
                    if (destino != null) {
                        destino.entregar(mensaje);
                    }
                } else {
                    IAdministrativo destino = administrativo;
                    if (destino != null) {
                        destino.procesar(mensaje);
                    }
                }
            } catch (InterruptedException ex) {
                Thread.currentThread().interrupt();
                break;
            } catch (RuntimeException ex) {
                System.err.println("Handler: " + ex.getMessage());
            }
        }
    }
}
