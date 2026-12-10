package P2P;

import Contratos.TipoMensajeP2P;

/**
 * Convierte los mensajes de P2P a texto para enviarlos por Mensajería y
 * reconstruye el MensajeP2P a partir del contenido recibido.
 */
public class ConversorMensajesP2P {

    /*
    Carácter delimitador entre el tipo de mensaje y su contenido.
    */
    private static final String SEPARADOR = "|";

    /**
     * Serializa un tipo de mensaje y sus datos en una cadena delimitada.
     * @param tipo tipo de mensaje P2P.
     * @param datos carga útil del mensaje.
     * @return cadena serializada con formato {@code TIPO|datos}.
     */
    public String serializar(TipoMensajeP2P tipo, String datos) {
        if (tipo == null) {
            throw new IllegalArgumentException("El tipo de mensaje es obligatorio");
        }
        return tipo.name() + SEPARADOR + (datos != null ? datos : "");
    }

    /**
     * Reconstruye un MensajeP2P a partir de su representación en texto.
     * @param contenido cadena recibida con formato {@code TIPO|datos}.
     * @return instancia de MensajeP2P deserializada.
     */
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
            throw new IllegalArgumentException("Tipo de mensaje desconocido: " + campos[0]);
        }
    }
}
