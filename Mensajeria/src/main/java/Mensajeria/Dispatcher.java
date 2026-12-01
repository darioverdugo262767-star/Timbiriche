package Mensajeria;

import Contratos.IMensajePublico;
import java.util.Objects;

/**
 * Resuelve nombres lógicos, crea los mensajes completos y los deposita en la
 * cola de salida.
 */
public class Dispatcher {

    private final FabricaMensajes fabrica;
    private final ColaSalida salida;
    private final DirectorioLocal directorio;

    public Dispatcher(FabricaMensajes fabrica, ColaSalida salida,
            DirectorioLocal directorio) {
        this.fabrica = fabrica;
        this.salida = salida;
        this.directorio = directorio;
    }

    public IMensajePublico crearMensaje(String destinatario, String contenido) {
        DireccionFisica destino = directorio.buscar(destinatario);
        if (destino == null) {
            throw new IllegalArgumentException(
                    "No existe el destinatario en el directorio: " + destinatario);
        }
        return fabrica.crearNormal(destinatario, contenido, destino);
    }

    public void enviar(IMensajePublico mensaje) {
        if (!(mensaje instanceof IMensajeCompleto completo)) {
            throw new IllegalArgumentException(
                    "El mensaje debe haber sido creado por FabricaMensajes");
        }
        encolar(completo);
    }

    public void enviarAdministrativo(
            TipoMensaje tipo, String destinatario, String contenido) {
        DireccionFisica destino = directorio.buscar(destinatario);
        if (destino == null) {
            throw new IllegalArgumentException(
                    "No existe el destinatario administrativo: " + destinatario);
        }
        encolar(fabrica.crearAdministrativo(
                tipo, destinatario, contenido, destino));
    }

    void enviarDirecto(IMensajeCompleto mensaje) {
        encolar(mensaje);
    }

    private void encolar(IMensajeCompleto mensaje) {
        try {
            salida.agregar(mensaje);
        } catch (InterruptedException ex) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException(
                    "Se interrumpió la cola de salida", ex);
        }
    }
}
