package controlador;

import presentacion.IOperacionesModelo;

/**
 * El controlador solo conoce la interfaz de operaciones de Presentacion.
 */
public final class EjercerTurnoControlador {

    /*
    Interfaz que con las operaciones de modificacion del modelo.
    */
    private IOperacionesModelo operacionesModelo;

    /**
     * Contructor de la clase.
     * @param operacionesModelo intancia de IOperacionesModelo.
     */
    public EjercerTurnoControlador(IOperacionesModelo operacionesModelo) {
        this.operacionesModelo = operacionesModelo;
    }

    /**
     * Asigna la referencia a las operaciones del modelo.
     * @param operacionesModelo intancia de IOperacionesModelo.
     */
    public void setOperacionesModelo(IOperacionesModelo operacionesModelo) {
        this.operacionesModelo = operacionesModelo;
    }

    /**
     * Notifica al modelo la seleccion de un punto mediante sus coordenadas.
     * @param x cordenada horizonatal.
     * @param y cordenada vertical.
     */
    public void seleccionarPunto(int x, int y) {
        if (operacionesModelo != null) {
            operacionesModelo.seleccionarPunto(x, y);
        }
    }
}
