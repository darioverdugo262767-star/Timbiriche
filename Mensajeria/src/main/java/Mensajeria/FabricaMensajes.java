package Mensajeria;

/**
 * Crea mensajes normales, administrativos y reconstruye los recibidos.
 */
public class FabricaMensajes {

    /*
    Identificador lógico único del buzón o nodo local.
    */
    private final String nombreLocal;

    /*
    Dirección física (IP y puerto) asignada al nodo local en la red.
    */
    private volatile DireccionFisica direccionLocal;

    /**
     * Construye la fábrica de mensajes para el nodo local.
     * @param nombreLocal identificador lógico del remitente local.
     * @param direccionLocal dirección física inicial (IP y puerto) del nodo local.
     * @throws IllegalArgumentException si el nombre local está vacío o en blanco.
     */
    public FabricaMensajes(String nombreLocal, DireccionFisica direccionLocal) {
        this.nombreLocal = nombreLocal;
        this.direccionLocal = direccionLocal;
        if (nombreLocal.isBlank()) {
            throw new IllegalArgumentException("El nombre local no puede estar vacío");
        }
    }

    /**
     * Crea un mensaje completo de tipo TipoMensaje#NORMAL dirigido al destino indicado.
     * @param destinatario identificador lógico del buzón receptor.
     * @param contenido carga útil textual del mensaje.
     * @param destino dirección física (IP y puerto) del nodo destinatario.
     * @return instancia de IMensajeCompleto lista para ser encolada.
     */
    public IMensajeCompleto crearNormal(
            String destinatario, String contenido, DireccionFisica destino) {
        return new Mensaje(TipoMensaje.NORMAL, destinatario, nombreLocal,
                contenido, direccionLocal, destino);
    }

    /**
     * Crea un mensaje completo de control o administración distinto a {@link TipoMensaje#NORMAL}.
     * @param tipo tipo de mensaje administrativo del protocolo.
     * @param destinatario identificador lógico del nodo receptor.
     * @param contenido información adicional del comando administrativo.
     * @param destino dirección física (IP y puerto) del nodo destinatario.
     * @return instancia de {@link IMensajeCompleto} de tipo administrativo.
     * @throws IllegalArgumentException si se intenta crear un mensaje de tipo {@link TipoMensaje#NORMAL}.
     */
    public IMensajeCompleto crearAdministrativo(
            TipoMensaje tipo, String destinatario, String contenido,
            DireccionFisica destino) {
        if (tipo == TipoMensaje.NORMAL) {
            throw new IllegalArgumentException(
                    "NORMAL debe crearse mediante crearNormal");
        }
        return new Mensaje(tipo, destinatario, nombreLocal,
                contenido, direccionLocal, destino);
    }

    /**
     * Obtiene el identificador lógico configurado para el nodo local.
     * @return nombre del nodo local.
     */
    String getNombreLocal() {
        return nombreLocal;
    }

    /**
     * Obtiene la dirección física actual del nodo local.
     * @return dirección física (IP y puerto) local.
     */
    DireccionFisica getDireccionLocal() {
        return direccionLocal;
    }

    /**
     * Actualiza el puerto de la dirección física local una vez que el transporte TCP
     * ha quedado en escucha sobre un puerto asignado.
     * @param puertoAsignado número de puerto TCP efectivo asignado al socket local.
     */
    void actualizarDireccionLocal(int puertoAsignado) {
        direccionLocal = new DireccionFisica(
                direccionLocal.getIp(), puertoAsignado);
    }
}
