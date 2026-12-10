package Mensajeria;

import Contratos.IMensajePublico;
import Contratos.IMensajeria;
import Contratos.IReceptor;
import Contratos.ITransporteTCP;
import java.io.IOException;

/**
 * Fachada del módulo Mensajería. Coordina el transporte, las colas, Dispatcher,
 * Sender, Receptor y Handler.
 */
public class FachadaMensajeria implements IMensajeria {

    /*
    Identificador lógico único del nodo o buzón local.
    */
    private final String nombre;

    /*
    Transporte TCP encargado de la comunicación física en red.
    */
    private final ITransporteTCP tcp;

    /*
    Fábrica utilizada para construir mensajes normales y administrativos.
    */
    private final FabricaMensajes fabrica;

    /*
    Componente encargado de preparar y encolar mensajes salientes hacia el directorio.
    */
    private final Dispatcher dispatcher;

    /*
    Consumidor que extrae mensajes de la cola de salida y los envía por TCP.
    */
    private final Sender sender;

    /*
    Productor que escucha tramas TCP entrantes y las deposita en la cola de entrada.
    */
    private final Receptor receptor;

    /*
    Distribuidor que enruta mensajes entrantes hacia la aplicación o el gestor administrativo.
    */
    private final Handler handler;

    /*
    Indica si la fachada y sus hilos trabajadores ya fueron iniciados.
    */
    private boolean iniciada;

    /*
    Indica si la fachada ya fue cerrada y sus recursos liberados.
    */
    private boolean cerrada;

    /**
     * Construye la fachada de mensajería e inicializa toda su tubería interna de procesamiento.
     * @param nombre identificador lógico del buzón local.
     * @param tcp transporte TCP subyacente.
     * @param fabrica fábrica de mensajes asociada al nodo local.
     * @param directorio directorio local para resolución de direcciones físicas.
     * @throws IllegalArgumentException si el nombre no coincide con el configurado en {@code fabrica}.
     */
    public FachadaMensajeria(String nombre, ITransporteTCP tcp,
            FabricaMensajes fabrica, DirectorioLocal directorio) {
        this.nombre = nombre;
        this.tcp = tcp;
        this.fabrica = fabrica;

        ColaEntrada entrada = new ColaEntrada();
        ColaSalida salida = new ColaSalida();

        this.dispatcher = new Dispatcher(fabrica, salida, directorio);
        this.sender = new Sender(tcp, salida);
        this.receptor = new Receptor(tcp, fabrica, entrada);
        this.handler = new Handler(entrada);

        if (!nombre.equals(fabrica.getNombreLocal())) {
            throw new IllegalArgumentException(
                    "El nombre de la fachada debe coincidir con el de FabricaMensajes");
        }
    }

    /**
     * Inicia el transporte TCP, actualiza el puerto asignado en la fábrica
     * y arranca los hilos de recepción, envío y distribución de mensajes.
     * @throws IllegalStateException si la fachada ya fue cerrada o falla el inicio del transporte TCP.
     */
    @Override
    public synchronized void iniciar() {
        if (iniciada) {
            return;
        }
        if (cerrada) {
            throw new IllegalStateException("La fachada ya fue cerrada");
        }

        try {
            int puerto = tcp.iniciar(
                    fabrica.getDireccionLocal().getIp(),
                    fabrica.getDireccionLocal().getPuerto());
            fabrica.actualizarDireccionLocal(puerto);

            receptor.iniciar();
            sender.iniciar();
            handler.iniciar();
            iniciada = true;
        } catch (IOException ex) {
            throw new IllegalStateException(
                    "No se pudo iniciar el transporte TCP", ex);
        }
    }

   /**
     * Crea un mensaje público normal dirigido al destinatario especificado.
     * @param destinatario identificador lógico del receptor.
     * @param contenido carga útil textual del mensaje.
     * @return instancia de IMensajePublico lista para enviarse.
     */ 
    @Override
    public IMensajePublico crearMensaje(String destinatario, String contenido) {
        return dispatcher.crearMensaje(destinatario, contenido);
    }

    /**
     * Encola un mensaje público para su envío hacia el destinatario correspondiente.
     * @param mensaje mensaje público a transmitir.
     */
    @Override
    public void enviar(IMensajePublico mensaje) {
        dispatcher.enviar(mensaje);
    }

    /**
     * Construye y envía un mensaje interno de control o administración.
     * @param tipo tipo de mensaje administrativo del protocolo.
     * @param destinatario identificador lógico del nodo destino.
     * @param contenido información adicional asociada al comando.
     */
    public void enviarAdministrativo(
            TipoMensaje tipo, String destinatario, String contenido) {
        dispatcher.enviarAdministrativo(tipo, destinatario, contenido);
    }

    /**
     * Registra los componentes encargados de recibir mensajes normales y administrativos.
     * @param receptorAplicacion receptor de mensajes de aplicación.
     * @param administrativo manejador de mensajes de control y directorio.
     */
    public void configurarDestinatarios(
            IReceptor receptorAplicacion, IAdministrativo administrativo) {
        handler.configurarDestinatarios(receptorAplicacion, administrativo);
    }

    /**
     * Detiene todos los hilos internos de procesamiento y cierra el transporte TCP.
     * @throws IOException si ocurre un error al cerrar el transporte subyacente.
     */
    @Override
    public synchronized void close() throws IOException {
        if (cerrada) {
            return;
        }
        cerrada = true;

        handler.detener();
        receptor.detener();
        sender.detener();
        tcp.close();
    }

    /**
     * Obtiene el identificador lógico del buzón local.
     * @return nombre del nodo local.
     */
    String getNombre() {
        return nombre;
    }

    /**
     * Obtiene la dirección física (IP y puerto) configurada para el nodo local.
     * @return dirección física local.
     */
    DireccionFisica getDireccionLocal() {
        return fabrica.getDireccionLocal();
    }

    /**
     * Responde directamente a la dirección física de un intento de registro. Es
     * un detalle interno para poder rechazar nombres ya ocupados sin cambiar
     * las operaciones públicas definidas en el UML.
     * @param original mensaje de solicitud de registro recibido.
     * @param motivo descripción de la causa del rechazo.
     */
    void responderRegistro(IMensajeCompleto original, String motivo) {
        DireccionFisica direccionOrigen = new DireccionFisica(
                original.getIpRemitente(), original.getPuertoRemitente());
        IMensajeCompleto respuesta = fabrica.crearAdministrativo(
                TipoMensaje.REGISTRO_RECHAZADO,
                original.getRemitente(),
                motivo,
                direccionOrigen);
        dispatcher.enviarDirecto(respuesta);
    }
}
