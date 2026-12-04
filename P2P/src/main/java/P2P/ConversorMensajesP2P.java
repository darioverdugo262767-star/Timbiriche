package P2P;

import Contratos.TipoMensajeP2P;

/**
 * Convierte los mensajes de P2P a texto para enviarlos por Mensajería y
 * reconstruye el MensajeP2P a partir del contenido recibido.
 */
public class ConversorMensajesP2P {

    private static final String SEPARADOR = "|";

    public String serializar(TipoMensajeP2P tipo, String datos) {
        if (tipo == null) {
            throw new IllegalArgumentException("El tipo de mensaje es obligatorio");
        }
        return tipo.name() + SEPARADOR + (datos != null ? datos : "");
    }

    public MensajeP2P deserializar(String contenido) {
        if (contenido == null || contenido.isBlank()) {
            throw new IllegalArgumentException("Contenido de mensaje vacío");
        }

        String[] campos = contenido.split("\\|", 2);
        if (campos.length != 2) {
            throw new IllegalArgumentException("Contenido de mensaje inválido");
        }

        try {
            return new MensajeP2P(TipoMensajeP2P.valueOf(campos[0]), campos[1]);
        } catch (IllegalArgumentException ex) {
            throw new IllegalArgumentException(
                    "Tipo de mensaje desconocido: " + campos[0]);
        }
    }
}
