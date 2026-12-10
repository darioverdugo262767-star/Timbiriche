package presentacion;

/**
 * Contrato de comandos para el controlador de la interfaz.
 */
public interface IOperacionesModelo {

    /*
    Delega al modelo la selección de un punto.
    */
    void seleccionarPunto(int x, int y);

}
