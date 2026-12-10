package P2P;

import Contratos.TipoMensajeP2P;

/**
 * Mensaje del paquete P2P: el tipo de mensaje y los datos que lo acompañan.
 */
public class MensajeP2P {

    /*
    Tipo de mensaje de control o de juego P2P.
    */
    private TipoMensajeP2P tipo;
    
    /*
    Carga útil serializada del mensaje.
    */
    private String datos;

    /**
     * Construye un mensaje P2P vacío.
     */
    public MensajeP2P() {
    }

    /**
     * Construye un mensaje P2P con su tipo y datos asociados.
     * @param tipo tipo de mensaje P2P.
     * @param datos contenido o carga útil del mensaje.
     */
    public MensajeP2P(TipoMensajeP2P tipo, String datos) {
        this.tipo = tipo;
        this.datos = datos != null ? datos : "";
    }

    /**
     * Obtiene el tipo del mensaje.
     * @return tipo de mensaje P2P.
     */
    public TipoMensajeP2P getTipo() {
        return tipo;
    }

    /**
     * Asigna el tipo del mensaje.
     * @param tipo nuevo tipo de mensaje P2P.
     */
    public void setTipo(TipoMensajeP2P tipo) {
        this.tipo = tipo;
    }

    /**
     * Obtiene los datos contenidos en el mensaje.
     * @return cadena de datos.
     */
    public String getDatos() {
        return datos;
    }

    /**
     * Asigna los datos contenidos en el mensaje.
     * @param datos nueva cadena de datos.
     */
    public void setDatos(String datos) {
        this.datos = datos;
    }
}
