package Mensajeria;

/**
 * Define los tipos de mensajes internos utilizados por el protocolo de la capa
 * de mensajería para gestión de buzones, directorio y latidos de conexión.
 * @author Dario
 */
public enum TipoMensaje {
    /*
    Mensaje de datos estándar dirigido a otro buzón registrado.
    */
    NORMAL,

    /*
    Solicitud de alta de un buzón de cliente en el servidor de mensajería.
    */
    REGISTRAR_BUZON,

    /*
    Solicitud de baja o cierre de un buzón activo.
    */
    DESACTIVAR_BUZON,

    /*
    Envío de la lista completa de buzones conectados en el directorio.
    */
    DIRECTORIO_COMPLETO,

    /*
    Notificación de que un nuevo cliente se ha conectado al sistema.
    */
    CLIENTE_CONECTADO,

    /*
    Notificación de que un cliente se ha desconectado del sistema.
    */
    CLIENTE_DESCONECTADO,

    /*
    Respuesta de rechazo ante un intento inválido o duplicado de registro.
    */
    REGISTRO_RECHAZADO,

    /*
    Señal periódica de presencia para mantener activa la sesión del cliente.
    */
    ALIVE
}
