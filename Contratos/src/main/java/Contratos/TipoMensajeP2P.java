package Contratos;

/**
 * Define los tipos de mensajes intercambiados entre peers durante la sesión.
 * @author Dario
 */
public enum TipoMensajeP2P {
    /*
    Trazo completo de una línea entre dos puntos.
    */
    MOVIMIENTO,

    /*
    Preselección de un único punto en el tablero.
    */
    SELECCION_PUNTO,

    /*
    Notificación de arranque de la partida.
    */
    INICIO_PARTIDA,

    /*
    Notificación de cierre de la partida.
    */
    FIN_PARTIDA,

    /*
    Solicitud de verificación de actividad hacia otro peer.
    */
    PING_P2P,

    /*
    Respuesta que confirma que el peer sigue activo.
    */
    PONG_P2P
}
