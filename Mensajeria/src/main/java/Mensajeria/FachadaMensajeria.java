package Mensajeria;

import Contratos.IMensajePublico;
import Contratos.IMensajeria;
import Contratos.IReceptor;
import Contratos.ITransporteTCP;
import java.io.IOException;
import java.util.Objects;

/**
 * Fachada del módulo Mensajería. Coordina el transporte, las colas, Dispatcher,
 * Sender, Receptor y Handler.
 */
public class FachadaMensajeria implements IMensajeria {

    private final String nombre;
    private final ITransporteTCP tcp;
    private final FabricaMensajes fabrica;
    private final Dispatcher dispatcher;
    private final Sender sender;
    private final Receptor receptor;
    private final Handler handler;
    private boolean iniciada;
    private boolean cerrada;

    public FachadaMensajeria(String nombre, ITransporteTCP tcp,
            FabricaMensajes fabrica, DirectorioLocal directorio) {
        this.nombre = nombre;
        this.tcp = tcp;
        this.fabrica = fabrica;

        ColaEntrada entrada = new ColaEntrada();
        ColaSalida salida = new ColaSalida();

        this.dispatcher = new Dispatcher(fabrica, salida, directorio);
        this.sender = new Sender(tcp, salida);
        this.receptor = new Receptor(tcp, fabrica, entrada);
        this.handler = new Handler(entrada);

        if (!nombre.equals(fabrica.getNombreLocal())) {
            throw new IllegalArgumentException(
                    "El nombre de la fachada debe coincidir con el de FabricaMensajes");
        }
    }

    @Override
    public synchronized void iniciar() {
        if (iniciada) {
            return;
        }
        if (cerrada) {
            throw new IllegalStateException("La fachada ya fue cerrada");
        }

        try {
            int puerto = tcp.iniciar(
                    fabrica.getDireccionLocal().getIp(),
                    fabrica.getDireccionLocal().getPuerto());
            fabrica.actualizarDireccionLocal(puerto);

            receptor.iniciar();
            sender.iniciar();
            handler.iniciar();
            iniciada = true;
        } catch (IOException ex) {
            throw new IllegalStateException(
                    "No se pudo iniciar el transporte TCP", ex);
        }
    }

    @Override
    public IMensajePublico crearMensaje(String destinatario, String contenido) {
        return dispatcher.crearMensaje(destinatario, contenido);
    }

    @Override
    public void enviar(IMensajePublico mensaje) {
        dispatcher.enviar(mensaje);
    }

    public void enviarAdministrativo(
            TipoMensaje tipo, String destinatario, String contenido) {
        dispatcher.enviarAdministrativo(tipo, destinatario, contenido);
    }

    public void configurarDestinatarios(
            IReceptor receptorAplicacion, IAdministrativo administrativo) {
        handler.configurarDestinatarios(receptorAplicacion, administrativo);
    }

    @Override
    public synchronized void close() throws IOException {
        if (cerrada) {
            return;
        }
        cerrada = true;

        handler.detener();
        receptor.detener();
        sender.detener();
        tcp.close();
    }

    String getNombre() {
        return nombre;
    }

    DireccionFisica getDireccionLocal() {
        return fabrica.getDireccionLocal();
    }

    /**
     * Responde directamente a la dirección física de un intento de registro. Es
     * un detalle interno para poder rechazar nombres ya ocupados sin cambiar
     * las operaciones públicas definidas en el UML.
     */
    void responderRegistro(IMensajeCompleto original, String motivo) {
        DireccionFisica direccionOrigen = new DireccionFisica(
                original.getIpRemitente(), original.getPuertoRemitente());
        IMensajeCompleto respuesta = fabrica.crearAdministrativo(
                TipoMensaje.REGISTRO_RECHAZADO,
                original.getRemitente(),
                motivo,
                direccionOrigen);
        dispatcher.enviarDirecto(respuesta);
    }
}
