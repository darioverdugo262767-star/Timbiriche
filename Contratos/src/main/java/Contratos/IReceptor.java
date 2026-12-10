package Contratos;

/**
 * Contrato del componente de la aplicación que recibe los mensajes públicos.
 */
public interface IReceptor {
    
    /**
     * Entrega un mensaje público entrante para su procesamiento.
     * @param mensaje mensaje público recibido.
     */
    void entregar(IMensajePublico mensaje);
}
