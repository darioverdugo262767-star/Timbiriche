package P2P;

import Contratos.IMensajePublico;
import Contratos.INotificacionesP2P;
import Contratos.IReceptor;
import Contratos.TipoMensajeP2P;
/**
 * Fachada de la capa P2P: expone las operaciones de inicio de sesión, envío
 * y recepción de mensajes hacia el exterior del paquete.
 * @author Dario
 */
public class FachadaP2P implements IReceptor {

    /*
    Controlador interno que coordina la lógica P2P.
    */
    private ControlP2P control;

    /**
     * Construye la fachada P2P delegando en el controlador indicado.
     * @param control controlador de la capa P2P.
     */
    public FachadaP2P(ControlP2P control) {
        this.control = control;
    }

    /**
     * Registra el listener para eventos y mensajes entrantes de la red P2P.
     * @param notificaciones implementación de {@link INotificacionesP2P}.
     */
    public void configurarNotificaciones(INotificacionesP2P notificaciones) {
        control.configurarNotificaciones(notificaciones);
    }

    /**
     * Envía un mensaje P2P tipado a un peer destinatario.
     * @param destinatario nombre o identificador del peer destino.
     * @param tipo tipo de mensaje P2P.
     * @param datos contenido serializado del mensaje.
     */
    public void enviarMensaje(String destinatario, TipoMensajeP2P tipo, String datos) {
        control.enviarMensaje(destinatario, tipo, datos);
    }

    /**
     * Recibe un mensaje público desde la capa de mensajería y lo pasa al controlador P2P.
     * @param mensaje mensaje público entrante.
     */
    @Override
    public void entregar(IMensajePublico mensaje) {
        control.procesarRecibido(mensaje);
    }

    /**
     * Inicia la sesión del peer local en el directorio P2P.
     * @param peerLocal datos del nodo local.
     */
    public void iniciar(DatosPeer peerLocal) {
        control.iniciarSesion(peerLocal);
    }

    /**
     * Finaliza la sesión del peer local y libera sus recursos de red.
     */
    public void detener() {
        control.finalizarSesion();
    }
}
