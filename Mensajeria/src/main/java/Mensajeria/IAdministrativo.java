package Mensajeria;

/**
 * Contrato para procesar los mensajes internos de administración.
 */
public interface IAdministrativo {

    /**
     * Procesa un mensaje completo de tipo administrativo recibido por el sistema.
     * @param mensaje mensaje completo a gestionar.
     */
    void procesar(IMensajeCompleto mensaje);
}
