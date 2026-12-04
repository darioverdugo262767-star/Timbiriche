package P2P;

import Contratos.TipoMensajeP2P;
import java.util.Objects;

/**
 * Mensaje del paquete P2P: el tipo de mensaje y los datos que lo acompañan.
 */
public class MensajeP2P {

    private final TipoMensajeP2P tipo;
    private final String datos;

    public MensajeP2P(TipoMensajeP2P tipo, String datos) {
        this.tipo = Objects.requireNonNull(tipo, "tipo");
        this.datos = datos != null ? datos : "";
    }

    public TipoMensajeP2P getTipo() {
        return tipo;
    }

    public String getDatos() {
        return datos;
    }
}
