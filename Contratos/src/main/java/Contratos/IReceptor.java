package Contratos;

/**
 * Contrato del componente de la aplicación que recibe los mensajes públicos.
 */
public interface IReceptor {
    void entregar(IMensajePublico mensaje);
}
