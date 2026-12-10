package Mensajeria;

import Contratos.IReceptor;

/**
 * Distribuye los mensajes recibidos: NORMAL va al receptor de la aplicación y
 * los demás tipos al componente administrativo.
 */
public class Handler {

    /*
    Cola bloqueante de mensajes entrantes pendientes de distribución.
    */
    private final ColaEntrada entrada;

    /*
    Componente receptor encargado de procesar los mensajes normales de aplicación.
    */
    private volatile IReceptor receptor;

    /*
    Componente encargado de gestionar los mensajes administrativos o de protocolo.
    */
    private volatile IAdministrativo administrativo;

    /*
    Hilo dedicado a leer y despachar continuamente los mensajes de entrada.
    */
    private final Thread hilo;

    /*
    Bandera que controla el ciclo de ejecución del hilo distribuidor.
    */
    private volatile boolean activo;

    /**
     * Construye el despachador de mensajes asociado a la cola de entrada.
     * @param entrada cola de entrada desde donde se extraen los mensajes recibidos.
     */
    public Handler(ColaEntrada entrada) {
        this.entrada = entrada;
        hilo = new Thread(this::procesar, "mensajeria-handler");
        hilo.setDaemon(true);
    }

    /**
     * Inicia el hilo encargado de consumir y enrutar los mensajes de entrada.
     */
    public synchronized void iniciar() {
        if (activo) {
            return;
        }
        activo = true;
        hilo.start();
    }

    /**
     * Detiene el procesamiento de distribución e interrumpe el hilo trabajador.
     */
    public void detener() {
        activo = false;
        hilo.interrupt();
    }

    /**
     * Configura los destinos hacia los que se enrutan los mensajes normales y administrativos.
     * @param receptor receptor de mensajes de aplicación.
     * @param administrativo manejador de mensajes de control y directorio.
     */
    public void configurarDestinatarios(
            IReceptor receptor, IAdministrativo administrativo) {
        this.receptor = receptor;
        this.administrativo = administrativo;
    }

    /**
     * Ciclo continuo que extrae mensajes de ColaEntrada y los entrega
     * al IReceptor o a IAdministrativo según corresponda.
     */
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
