package Mensajeria;

import Contratos.IMensajePublico;

/**
 * Extiende el contrato público con los datos de transporte necesarios para
 * enviar un mensaje entre nodos.
 */
public interface IMensajeCompleto extends IMensajePublico {

    /**
     * Obtiene el tipo de mensaje dentro del protocolo de mensajería.
     * @return tipo de mensaje.
     */
    TipoMensaje getTipo();

    /**
     * Obtiene la dirección IP del nodo remitente.
     * @return IP de origen.
     */
    String getIpRemitente();

    /**
     * Obtiene el puerto TCP del nodo remitente.
     * @return puerto de origen.
     */
    int getPuertoRemitente();

    /**
     * Obtiene la dirección IP del nodo destinatario.
     * @return IP de destino.
     */
    String getIpDestinatario();

    /**
     * Obtiene el puerto TCP del nodo destinatario.
     * @return puerto de destino.
     */
    int getPuertoDestinatario();

}
