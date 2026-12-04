package P2P;

import Contratos.IMensajePublico;
import Contratos.IMensajeria;

/**
 * Envía los MensajeP2P a través de IMensajeria, convirtiéndolos con
 * ConversorMensajesP2P, e interpreta los mensajes públicos recibidos.
 */
public class ComunicacionP2P {

    private final IMensajeria mensajeria;
    private final ConversorMensajesP2P conversor;

    public ComunicacionP2P(IMensajeria mensajeria,
            ConversorMensajesP2P conversor) {
        this.mensajeria = mensajeria;
        this.conversor = conversor;
    }

    public void enviar(String destinatario, MensajeP2P mensaje) {
        if (mensaje == null) {
            return;
        }

        String contenido = conversor.serializar(
                mensaje.getTipo(), mensaje.getDatos());
        IMensajePublico publico = mensajeria.crearMensaje(
                destinatario, contenido);
        mensajeria.enviar(publico);
    }

    public MensajeP2P interpretar(IMensajePublico mensaje) {
        if (mensaje == null) {
            throw new IllegalArgumentException("El mensaje no puede ser nulo");
        }
        return conversor.deserializar(mensaje.getContenido());
    }
}
