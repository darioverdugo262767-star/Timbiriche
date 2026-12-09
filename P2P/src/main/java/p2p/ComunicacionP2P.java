package P2P;

import Contratos.IMensajePublico;
import Contratos.IMensajeria;

/**
 * Envía los MensajeP2P a través de IMensajeria, convirtiéndolos con
 * ConversorMensajesP2P, e interpreta los mensajes públicos recibidos.
 */
public class ComunicacionP2P {

    /**
     * Servicio de mensajería utilizado para enviar mensajes.
     */
    private IMensajeria mensajeria;

    /**
     * Conversor encargado de serializar y deserializar los mensajes P2P.
     */
    private ConversorMensajesP2P conversor;

    /**
     * Inicializa la comunicación P2P con el servicio de mensajería
     * y el conversor de mensajes.
     *
     * @param mensajeria Servicio de mensajería utilizado.
     * @param conversor Conversor de mensajes P2P.
     */
    public ComunicacionP2P(IMensajeria mensajeria, ConversorMensajesP2P conversor) {
        this.mensajeria = mensajeria;
        this.conversor = conversor;
    }

    /**
     * Convierte y envía un mensaje P2P al destinatario indicado.
     * Si el mensaje o el servicio de mensajería es nulo, no se realiza el envío.
     *
     * @param destinatario Identificador del destinatario.
     * @param mensaje Mensaje P2P que se desea enviar.
     */
    public void enviar(String destinatario, MensajeP2P mensaje) {
        if (mensaje == null || mensajeria == null) {
            return;
        }
        String contenido = conversor.serializar(mensaje.getTipo(), mensaje.getDatos());
        IMensajePublico publico = mensajeria.crearMensaje(destinatario, contenido);
        mensajeria.enviar(publico);
    }

    /**
     * Interpreta el contenido de un mensaje público y lo convierte
     * en un mensaje P2P.
     *
     * @param mensaje Mensaje público recibido.
     * @return Mensaje P2P obtenido del contenido recibido.
     * @throws IllegalArgumentException Si el mensaje es nulo o su
     * contenido tiene un formato inválido.
     */
    public MensajeP2P interpretar(IMensajePublico mensaje) {
        if (mensaje == null) {
            throw new IllegalArgumentException("El mensaje no puede ser nulo");
        }
        return conversor.deserializar(mensaje.getContenido());
    }
}
