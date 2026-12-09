package P2P;

import Contratos.TipoMensajeP2P;

/**
 * Mensaje del paquete P2P: el tipo de mensaje y los datos que lo acompañan.
 */
public class MensajeP2P {

    private TipoMensajeP2P tipo;
    private String datos;

    /**
     * Constructor vacío que permite crear un mensaje sin datos iniciales.
     */
    public MensajeP2P() {
    }

    /**
     * Crea un mensaje P2P con su tipo y contenido.
     *
     * @param tipo Tipo de mensaje.
     * @param datos Contenido del mensaje. Si es nulo, se utiliza una cadena vacía.
     */
    public MensajeP2P(TipoMensajeP2P tipo, String datos) {
        this.tipo = tipo;
        this.datos = datos != null ? datos : "";
    }

    /**
     * Obtiene el tipo del mensaje.
     *
     * @return Tipo de mensaje P2P.
     */
    public TipoMensajeP2P getTipo() {
        return tipo;
    }

    /**
     * Establece el tipo del mensaje.
     *
     * @param tipo Nuevo tipo de mensaje.
     */
    public void setTipo(TipoMensajeP2P tipo) {
        this.tipo = tipo;
    }

    /**
     * Obtiene el contenido del mensaje.
     *
     * @return Datos del mensaje.
     */
    public String getDatos() {
        return datos;
    }

    /**
     * Establece el contenido del mensaje.
     *
     * @param datos Nuevos datos del mensaje.
     */
    public void setDatos(String datos) {
        this.datos = datos;
    }
}
