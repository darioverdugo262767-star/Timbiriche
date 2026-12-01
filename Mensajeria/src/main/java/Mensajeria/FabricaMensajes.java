package Mensajeria;

import java.util.Objects;
import java.nio.charset.StandardCharsets;
import java.util.Base64;

/**
 * Crea mensajes normales, administrativos y reconstruye los recibidos.
 */
public class FabricaMensajes {

    private final String nombreLocal;
    private volatile DireccionFisica direccionLocal;

    public FabricaMensajes(String nombreLocal, DireccionFisica direccionLocal) {
        this.nombreLocal = nombreLocal;
        this.direccionLocal = direccionLocal;
        if (nombreLocal.isBlank()) {
            throw new IllegalArgumentException("El nombre local no puede estar vacío");
        }
    }

    public IMensajeCompleto crearNormal(
            String destinatario, String contenido, DireccionFisica destino) {
        return new Mensaje(TipoMensaje.NORMAL, destinatario, nombreLocal,
                contenido, direccionLocal, destino);
    }

    public IMensajeCompleto crearAdministrativo(
            TipoMensaje tipo, String destinatario, String contenido,
            DireccionFisica destino) {
        if (tipo == TipoMensaje.NORMAL) {
            throw new IllegalArgumentException(
                    "NORMAL debe crearse mediante crearNormal");
        }
        return new Mensaje(tipo, destinatario, nombreLocal,
                contenido, direccionLocal, destino);
    }

    String getNombreLocal() {
        return nombreLocal;
    }

    DireccionFisica getDireccionLocal() {
        return direccionLocal;
    }

    void actualizarDireccionLocal(int puertoAsignado) {
        direccionLocal = new DireccionFisica(
                direccionLocal.getIp(), puertoAsignado);
    }
}
