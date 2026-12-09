package P2P;

import Contratos.TipoMensajeP2P;

/**
 * Mensaje del paquete P2P: el tipo de mensaje y los datos que lo acompañan.
 */
public class MensajeP2P {

    private TipoMensajeP2P tipo;
    private String datos;

    public MensajeP2P() {
    }

    public MensajeP2P(TipoMensajeP2P tipo, String datos) {
        this.tipo = tipo;
        this.datos = datos != null ? datos : "";
    }

    public TipoMensajeP2P getTipo() {
        return tipo;
    }

    public void setTipo(TipoMensajeP2P tipo) {
        this.tipo = tipo;
    }

    public String getDatos() {
        return datos;
    }

    public void setDatos(String datos) {
        this.datos = datos;
    }
}
