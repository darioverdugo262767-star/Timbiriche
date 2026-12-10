package Contratos;

/**
 * Contrato que representa un mensaje público intercambiado entre peers,
 * exponiendo su remitente, destinatario y contenido serializado.
 * @author jesus
 */
public interface IMensajePublico {

    /**
     * Obtiene el nombre o identificador del peer que originó el mensaje.
     * @return remitente del mensaje.
     */
    public String getRemitente();
    
    /**
     * Obtiene el nombre o identificador del peer al que va dirigido el mensaje.
     * @return destinatario del mensaje.
     */
    public String getDestinatario();
    
    /**
     * Obtiene la carga útil serializada transportada por el mensaje.
     * @return contenido del mensaje.
     */
    public String getContenido();

}
