package Mensajeria;

import Contratos.IMensajePublico;

/**
 * Resuelve nombres lógicos, crea los mensajes completos y los deposita en la
 * cola de salida.
 */
public class Dispatcher {

    /*
    Fábrica encargada de instanciar mensajes normales y administrativos con los datos locales.
    */
    private final FabricaMensajes fabrica;

    /*
    Cola bloqueante donde se depositan los mensajes listos para ser transmitidos.
    */
    private final ColaSalida salida;

    /*
    Directorio local que traduce identificadores lógicos a direcciones físicas (IP y puerto).
    */
    private final DirectorioLocal directorio;

    /**
     * Construye el despachador de mensajes salientes.
     * @param fabrica fábrica de mensajes asociada al nodo local.
     * @param salida cola de salida donde se encolan los mensajes construidos.
     * @param directorio directorio local para resolución de destinatarios.
     */
    public Dispatcher(FabricaMensajes fabrica, ColaSalida salida,
            DirectorioLocal directorio) {
        this.fabrica = fabrica;
        this.salida = salida;
        this.directorio = directorio;
    }

    /**
     * Resuelve la dirección física del destinatario y crea un mensaje público normal.
     * @param destinatario identificador lógico del receptor.
     * @param contenido carga útil textual del mensaje.
     * @return instancia de IMensajePublico lista para ser enviada.
     * @throws IllegalArgumentException si el destinatario no se encuentra registrado en el directorio.
     */
    public IMensajePublico crearMensaje(String destinatario, String contenido) {
        DireccionFisica destino = directorio.buscar(destinatario);
        if (destino == null) {
            throw new IllegalArgumentException(
                    "No existe el destinatario en el directorio: " + destinatario);
        }
        return fabrica.crearNormal(destinatario, contenido, destino);
    }

    /**
     * Valida y deposita un mensaje público previamente construido en la cola de salida.
     * @param mensaje mensaje público a enviar.
     * @throws IllegalArgumentException si el mensaje no implementa {@link IMensajeCompleto}.
     */
    public void enviar(IMensajePublico mensaje) {
        if (!(mensaje instanceof IMensajeCompleto completo)) {
            throw new IllegalArgumentException(
                    "El mensaje debe haber sido creado por FabricaMensajes");
        }
        encolar(completo);
    }

    /**
     * Resuelve el destino administrativo, construye un mensaje de control y lo deposita en la cola de salida.
     * @param tipo tipo de mensaje administrativo del protocolo.
     * @param destinatario identificador lógico del nodo receptor.
     * @param contenido información adicional asociada al comando.
     * @throws IllegalArgumentException si el destinatario administrativo no existe en el directorio.
     */
    public void enviarAdministrativo(
            TipoMensaje tipo, String destinatario, String contenido) {
        DireccionFisica destino = directorio.buscar(destinatario);
        if (destino == null) {
            throw new IllegalArgumentException(
                    "No existe el destinatario administrativo: " + destinatario);
        }
        encolar(fabrica.crearAdministrativo(
                tipo, destinatario, contenido, destino));
    }

    /**
     * Deposita directamente en la cola de salida un mensaje completo cuya dirección física ya fue resuelta.
     * @param mensaje mensaje completo listo para envío.
     */
    void enviarDirecto(IMensajeCompleto mensaje) {
        encolar(mensaje);
    }

    /**
     * Agrega de forma segura un mensaje completo a la cola bloqueante de salida.
     * @param mensaje mensaje completo a encolar.
     * @throws IllegalStateException si el hilo actual es interrumpido durante la inserción.
     */
    private void encolar(IMensajeCompleto mensaje) {
        try {
            salida.agregar(mensaje);
        } catch (InterruptedException ex) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException(
                    "Se interrumpió la cola de salida", ex);
        }
    }
}
