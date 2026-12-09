package P2P;

import Contratos.IMensajePublico;
import Contratos.INotificacionesP2P;
import Contratos.IReceptor;
import Contratos.TipoMensajeP2P;
import java.util.List;

/**
 * Proporciona una interfaz de acceso a las funcionalidades del módulo P2P.
 * Permite iniciar y finalizar sesiones, enviar y recibir mensajes,
 * y configurar las notificaciones de comunicación entre jugadores.
 *
 * @author Dario
 */
public class FachadaP2P implements IReceptor {

    /**
     * Controlador encargado de gestionar las operaciones del módulo P2P.
     */
    private ControlP2P control;

    /**
     * Inicializa la fachada con el controlador de comunicación P2P.
     *
     * @param control Controlador encargado de gestionar las operaciones P2P.
     */
    public FachadaP2P(ControlP2P control) {
        this.control = control;
    }

    /**
     * Configura la interfaz que recibirá las notificaciones
     * relacionadas con la comunicación P2P.
     *
     * @param notificaciones Interfaz de notificaciones P2P.
     */
    public void configurarNotificaciones(INotificacionesP2P notificaciones) {
        control.configurarNotificaciones(notificaciones);
    }

    /**
     * Envía un mensaje P2P al destinatario indicado mediante el controlador.
     *
     * @param destinatario Identificador del destinatario.
     * @param tipo Tipo de mensaje P2P.
     * @param datos Contenido del mensaje.
     */
    public void enviarMensaje(String destinatario, TipoMensajeP2P tipo, String datos) {
        control.enviarMensaje(destinatario, tipo, datos);
    }

    /**
     * Entrega un mensaje público recibido al controlador P2P
     * para su interpretación y procesamiento.
     *
     * @param mensaje Mensaje público recibido.
     */
    @Override
    public void entregar(IMensajePublico mensaje) {
        control.procesarRecibido(mensaje);
    }

    /**
     * Inicia la sesión P2P utilizando los datos del peer local.
     *
     * @param peerLocal Datos del peer que inicia la sesión.
     */
    public void iniciar(DatosPeer peerLocal) {
        control.iniciarSesion(peerLocal);
    }

    /**
     * Finaliza la sesión de comunicación P2P mediante el controlador.
     */
    public void detener() {
        control.finalizarSesion();
    }
}
