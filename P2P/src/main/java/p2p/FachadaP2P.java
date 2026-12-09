package P2P;

import Contratos.IMensajePublico;
import Contratos.INotificacionesP2P;
import Contratos.IReceptor;
import Contratos.TipoMensajeP2P;
import java.util.List;

/**
 *
 * @author Dario
 */
public class FachadaP2P implements IReceptor {

    private ControlP2P control;

    public FachadaP2P(ControlP2P control) {
        this.control = control;
    }

    public void configurarNotificaciones(INotificacionesP2P notificaciones) {
        control.configurarNotificaciones(notificaciones);
    }

    public void enviarMensaje(String destinatario, TipoMensajeP2P tipo, String datos) {
        control.enviarMensaje(destinatario, tipo, datos);
    }

    @Override
    public void entregar(IMensajePublico mensaje) {
        control.procesarRecibido(mensaje);
    }

    public void iniciar(DatosPeer peerLocal) {
        control.iniciarSesion(peerLocal);
    }

    public void detener() {
        control.finalizarSesion();
    }
}
