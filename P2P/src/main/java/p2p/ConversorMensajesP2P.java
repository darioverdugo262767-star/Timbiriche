package P2P;

import Contratos.TipoMensajeP2P;

/**
 * Convierte los mensajes de P2P a texto para enviarlos por Mensajería y
 * reconstruye el MensajeP2P a partir del contenido recibido.
 */
public class ConversorMensajesP2P {

    /**
     * Separador utilizado entre el tipo y los datos del mensaje.
     */
    private static final String SEPARADOR = "|";

    /**
     * Convierte el tipo y los datos de un mensaje P2P en una cadena de texto.
     *
     * @param tipo Tipo de mensaje P2P.
     * @param datos Contenido del mensaje. Si es nulo, se utiliza una cadena vacía.
     * @return Cadena de texto con el tipo y los datos del mensaje.
     * @throws IllegalArgumentException Si el tipo de mensaje es nulo.
     */
    public String serializar(TipoMensajeP2P tipo, String datos) {
        if (tipo == null) {
            throw new IllegalArgumentException("El tipo de mensaje es obligatorio");
        }
        return tipo.name() + SEPARADOR + (datos != null ? datos : "");
    }

    /**
     * Reconstruye un mensaje P2P a partir de una cadena de texto recibida.
     *
     * @param contenido Cadena que contiene el tipo y los datos del mensaje.
     * @return MensajeP2P reconstruido a partir del contenido recibido.
     * @throws IllegalArgumentException Si el contenido es nulo, está vacío,
     * tiene un formato inválido o contiene un tipo de mensaje desconocido.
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
