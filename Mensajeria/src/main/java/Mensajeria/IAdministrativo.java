package Mensajeria;

/**
 * Contrato para procesar los mensajes internos de administración.
 */
public interface IAdministrativo {

    void procesar(IMensajeCompleto mensaje);
}
