package Mensajeria;

import java.io.Serializable;
import java.nio.charset.StandardCharsets;
import java.util.Base64;

/**
 * Mensaje completo: contenido lógico más las direcciones físicas de origen y
 * destino que requiere el transporte TCP.
 */
public class Mensaje implements IMensajeCompleto, Serializable {

    /*
    Identificador de versión para la serialización de objetos Java.
    */
    private static final long serialVersionUID = 1L;

    /*
    Tipo de mensaje dentro del protocolo de mensajería.
    */
    private final TipoMensaje tipo;

    /*
    Nombre o identificador lógico del buzón destinatario.
    */
    private final String destinatario;

    /*
    Nombre o identificador lógico del buzón remitente.
    */
    private final String remitente;

    /*
    Carga útil textual del mensaje.
    */
    private final String contenido;

    /*
    Dirección IP física del nodo remitente.
    */
    private final String ipRemitente;

    /*
    Puerto TCP físico del nodo remitente.
    */
    private final int puertoRemitente;

    /*
    Dirección IP física del nodo destinatario.
    */
    private final String ipDestinatario;

    /*
    Puerto TCP físico del nodo destinatario.
    */
    private final int puertoDestinatario;

    /**
     * Construye un mensaje completo utilizando objetos DireccionFisica para origen y destino.
     * @param tipo tipo de mensaje de protocolo.
     * @param destinatario identificador lógico del receptor.
     * @param remitente identificador lógico del emisor.
     * @param contenido cuerpo del mensaje.
     * @param origen dirección física (IP y puerto) del remitente.
     * @param destino dirección física (IP y puerto) del destinatario.
     */
    public Mensaje(TipoMensaje tipo, String destinatario, String remitente,
            String contenido, DireccionFisica origen, DireccionFisica destino) {
        this(tipo, destinatario, remitente, contenido,
                origen.getIp(),
                origen.getPuerto(),
                destino.getIp(),
                destino.getPuerto());
    }

    /**
     * Construye un mensaje completo especificando explícitamente las direcciones IP y puertos.
     * @param tipo tipo de mensaje de protocolo.
     * @param destinatario identificador lógico del receptor.
     * @param remitente identificador lógico del emisor.
     * @param contenido cuerpo del mensaje.
     * @param ipRemitente IP del nodo origen.
     * @param puertoRemitente puerto TCP del nodo origen (1-65535).
     * @param ipDestinatario IP del nodo destino.
     * @param puertoDestinatario puerto TCP del nodo destino (1-65535).
     * @throws IllegalArgumentException si alguno de los puertos está fuera del rango válido.
     */
    public Mensaje(TipoMensaje tipo, String destinatario, String remitente,
            String contenido, String ipRemitente, int puertoRemitente,
            String ipDestinatario, int puertoDestinatario) {
        this.tipo = tipo;
        this.destinatario = destinatario;
        this.remitente = remitente;
        this.contenido = contenido;
        this.ipRemitente = ipRemitente;
        this.ipDestinatario = ipDestinatario;
        if (puertoRemitente < 1 || puertoRemitente > 65535
                || puertoDestinatario < 1 || puertoDestinatario > 65535) {
            throw new IllegalArgumentException("Puerto de mensaje inválido");
        }
        this.puertoRemitente = puertoRemitente;
        this.puertoDestinatario = puertoDestinatario;
    }

    /**
     * Obtiene el tipo de mensaje de protocolo.
     * @return tipo de mensaje.
     */
    @Override
    public TipoMensaje getTipo() {
        return tipo;
    }

    /**
     * Obtiene el identificador lógico del remitente.
     * @return nombre o ID del remitente.
     */
    @Override
    public String getRemitente() {
        return remitente;
    }

    /**
     * Obtiene el identificador lógico del destinatario.
     * @return nombre o ID del destinatario.
     */
    @Override
    public String getDestinatario() {
        return destinatario;
    }

    /**
     * Obtiene el contenido textual del mensaje.
     * @return carga útil del mensaje.
     */
    @Override
    public String getContenido() {
        return contenido;
    }

    /**
     * Obtiene la dirección IP del nodo remitente.
     * @return IP de origen.
     */
    @Override
    public String getIpRemitente() {
        return ipRemitente;
    }

    /**
     * Obtiene el puerto TCP del nodo remitente.
     * @return puerto de origen.
     */
    @Override
    public int getPuertoRemitente() {
        return puertoRemitente;
    }

    /**
     * Obtiene la dirección IP del nodo destinatario.
     * @return IP de destino.
     */
    @Override
    public String getIpDestinatario() {
        return ipDestinatario;
    }

    /**
     * Obtiene el puerto TCP del nodo destinatario.
     * @return puerto de destino.
     */
    @Override
    public int getPuertoDestinatario() {
        return puertoDestinatario;
    }

    /**
     * Codifica una cadena en Base64 utilizando UTF-8.
     * @param valor texto plano a codificar.
     * @return cadena codificada en Base64.
     */
    private static String codificar(String valor) {
        return Base64.getEncoder().encodeToString(
                valor.getBytes(StandardCharsets.UTF_8));
    }

}
