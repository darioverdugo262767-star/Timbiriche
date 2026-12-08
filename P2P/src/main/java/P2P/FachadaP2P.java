package P2P;

import Contratos.IMensajePublico;
import Contratos.INotificacionesP2P;
import Contratos.IReceptor;
import Contratos.TipoMensajeP2P;
import Mensajeria.DireccionFisica;
import Mensajeria.DirectorioLocal;
import Mensajeria.FabricaMensajes;
import Mensajeria.FachadaMensajeria;
import tcpip.TransporteTCP;

public class FachadaP2P implements IReceptor {

    private final ControlP2P control;

    public FachadaP2P(ControlP2P control) {
        this.control = control;
    }

    // Inicializar los componentes del modulo P2P
    public FachadaP2P(DatosPeer peerLocal, String ipDirectorio,
            int puertoDirectorio) {

        DirectorioLocal directorio = new DirectorioLocal();

        FabricaMensajes fabrica = new FabricaMensajes(
                peerLocal.getIdPeer(),
                new DireccionFisica(
                        peerLocal.getDireccionIP(),
                        peerLocal.getPuerto()));

        FachadaMensajeria mensajeria = new FachadaMensajeria(
                peerLocal.getIdPeer(),
                new TransporteTCP(),
                fabrica,
                directorio);

        control = new ControlP2P(
                mensajeria,
                directorio,
                new ClienteDirectorioP2P(ipDirectorio, puertoDirectorio),
                new PingAliveP2P());

        mensajeria.configurarDestinatarios(this, null);
    }

    // Configurar las notificaciones del jugador
    public void configurarNotificaciones(
            INotificacionesP2P notificaciones) {

        control.configurarNotificaciones(notificaciones);
    }

    // Enviar un mensaje a otro jugador
    public void enviarMensaje(String destinatario,
            TipoMensajeP2P tipo, String datos) {

        control.enviarMensaje(destinatario, tipo, datos);
    }

    // Entregar los mensajes recibidos al control
    @Override
    public void entregar(IMensajePublico mensaje) {
        control.procesarRecibido(mensaje);
    }

    // Iniciar la comunicacion P2P
    public void iniciar(DatosPeer peerLocal) {
        control.iniciarSesion(peerLocal);
    }

    // Detener la comunicacion P2P
    public void detener() {
        control.finalizarSesion();
    }
}