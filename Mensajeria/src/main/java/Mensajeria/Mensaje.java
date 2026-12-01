package Mensajeria;

import java.io.Serializable;
import java.nio.charset.StandardCharsets;
import java.util.Objects;
import java.util.Base64;

/**
 * Mensaje completo: contenido lógico más las direcciones físicas de origen y
 * destino que requiere el transporte TCP.
 */
public class Mensaje implements IMensajeCompleto, Serializable {

    private static final long serialVersionUID = 1L;
    private final TipoMensaje tipo;
    private final String destinatario;
    private final String remitente;
    private final String contenido;
    private final String ipRemitente;
    private final int puertoRemitente;
    private final String ipDestinatario;
    private final int puertoDestinatario;

    public Mensaje(TipoMensaje tipo, String destinatario, String remitente,
            String contenido, DireccionFisica origen, DireccionFisica destino) {
        this(tipo, destinatario, remitente, contenido,
                origen.getIp(),
                origen.getPuerto(),
                destino.getIp(),
                destino.getPuerto());
    }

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

    @Override
    public TipoMensaje getTipo() {
        return tipo;
    }

    @Override
    public String getRemitente() {
        return remitente;
    }

    @Override
    public String getDestinatario() {
        return destinatario;
    }

    @Override
    public String getContenido() {
        return contenido;
    }

    @Override
    public String getIpRemitente() {
        return ipRemitente;
    }

    @Override
    public int getPuertoRemitente() {
        return puertoRemitente;
    }

    @Override
    public String getIpDestinatario() {
        return ipDestinatario;
    }

    @Override
    public int getPuertoDestinatario() {
        return puertoDestinatario;
    }

    private static String codificar(String valor) {
        return Base64.getEncoder().encodeToString(
                valor.getBytes(StandardCharsets.UTF_8));
    }

}
