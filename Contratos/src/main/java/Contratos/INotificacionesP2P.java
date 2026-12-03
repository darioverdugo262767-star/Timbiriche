package Contratos;

/**
 *
 * @author Dario
 */
public interface INotificacionesP2P {
    void mensajeRecibido(String remitente, TipoMensajeP2P tipo, String datos);
    void participanteInactivo(String jugador);
}
