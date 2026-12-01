package Mensajeria;

import Contratos.IMensajePublico;

/**
 * Extiende el contrato público con los datos de transporte necesarios para
 * enviar un mensaje entre nodos.
 */
public interface IMensajeCompleto extends IMensajePublico {

    TipoMensaje getTipo();

    String getIpRemitente();

    int getPuertoRemitente();

    String getIpDestinatario();

    int getPuertoDestinatario();

}
