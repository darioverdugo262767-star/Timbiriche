package P2P;

import Contratos.IMensajePublico;
import Contratos.IMensajeria;

/**
 * Envía los MensajeP2P a través de IMensajeria, convirtiéndolos con
 * ConversorMensajesP2P, e interpreta los mensajes públicos recibidos.
 */
public class ComunicacionP2P {

    /*
    Interfaz de mensajería utilizada para crear y enviar mensajes.
    */
    private IMensajeria mensajeria;
    
    /*
    Conversor encargado de serializar y deserializar mensajes P2P.
    */
    private ConversorMensajesP2P conversor;

    /**
     * Construye el gestor de comunicación P2P.
     * @param mensajeria servicio de mensajería subyacente.
     * @param conversor conversor de formato de mensajes P2P.
     */
    public ComunicacionP2P(IMensajeria mensajeria, ConversorMensajesP2P conversor) {
        this.mensajeria = mensajeria;
        this.conversor = conversor;
    }

    /**
     * Serializa un {@link MensajeP2P} y lo envía al destinatario indicado.
     * @param destinatario nombre o identificador del peer receptor.
     * @param mensaje mensaje P2P a transmitir.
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
     * Deserializa un mensaje público recibido hacia un objeto MensajeP2P.
     * @param mensaje mensaje público entrante.
     * @return instancia de MensajeP2P interpretada.
     */
    public MensajeP2P interpretar(IMensajePublico mensaje) {
        if (mensaje == null) {
            throw new IllegalArgumentException("El mensaje no puede ser nulo");
        }
        return conversor.deserializar(mensaje.getContenido());
    }
}