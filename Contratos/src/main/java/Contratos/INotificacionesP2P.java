package Contratos;

/**
 * Contrato de notificación de eventos provenientes de la capa P2P hacia el juego.
 * @author Dario
 */
public interface INotificacionesP2P {
    
    /**
     * Notifica la recepción de un mensaje P2P dirigido a la lógica de la partida.
     * @param remitente nombre o identificador del peer emisor.
     * @param tipo tipo de mensaje P2P recibido.
     * @param datos carga útil serializada del mensaje.
     */
    void mensajeRecibido(String remitente, TipoMensajeP2P tipo, String datos);
    
    /**
     * Notifica que un participante dejó de responder y se considera desconectado.
     * @param jugador nombre o identificador del jugador inactivo.
     */
    void participanteInactivo(String jugador);
}
