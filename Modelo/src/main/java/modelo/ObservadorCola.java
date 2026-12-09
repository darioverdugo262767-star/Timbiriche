package modelo;

/**
 * Interfaz observadora para recibir notificaciones cuando se agrega
 * una nueva jugada a una cola de entrada o salida.
 * @author Dario
 */
public interface ObservadorCola {
    
    /**
     * Se ejecuta cuando una jugada ha sido agregada a la cola observada.
     */
    void jugadaAgregada();
}
