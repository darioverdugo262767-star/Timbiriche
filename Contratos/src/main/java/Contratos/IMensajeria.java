package Contratos;

import java.io.IOException;

/**
 * Contrato del servicio de mensajería encargado de iniciar la comunicación,
 * construir mensajes públicos y enviarlos hacia los peers destinatarios.
 * @author Dario
 */
public interface IMensajeria extends AutoCloseable {

    /**
     * Inicia el servicio de mensajería y habilita el envío y recepción.
     */
    public void iniciar();
    
    /**
     * Construye un mensaje público listo para ser transmitido al destinatario.
     * @param destinatario nombre o identificador del peer receptor.
     * @param contenido carga útil serializada del mensaje.
     * @return instancia de IMensajePublico creada.
     */
    public IMensajePublico crearMensaje(String destinatario, String contenido);

    /**
     * Envía un mensaje público a través del canal de red configurado.
     * @param mensaje mensaje público a transmitir.
     */
    void enviar(IMensajePublico mensaje);

    /**
     * Cierra el servicio de mensajería y libera los recursos asociados.
     * @throws IOException si ocurre un error durante el cierre.
     */
    @Override
    void close() throws IOException;
}
