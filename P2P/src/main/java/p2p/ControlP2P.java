package P2P;

import Contratos.IMensajePublico;
import Contratos.INotificacionesP2P;
import Contratos.TipoMensajeP2P;
import java.util.List;
import java.util.Objects;

/**
 *
 * @author Dario
 */
public class ControlP2P {
    private ComunicacionP2P comunicacion;
    private INotificacionesP2P notificaciones;
    private PingAliveP2P pingAlive;
    private ClienteDirectorioP2P directorio;
    private DatosPeer peerLocal;

    public ControlP2P(ComunicacionP2P comunicacion, PingAliveP2P pingAlive, ClienteDirectorioP2P directorio) {
        this.comunicacion = comunicacion;
        this.pingAlive = pingAlive;
        this.directorio = directorio;
    }

    public void iniciarSesion(DatosPeer peerLocal) {
        this.peerLocal = peerLocal;
        if (directorio != null) {
            directorio.registrarPeer(peerLocal);
        }
        if (pingAlive != null) {
            pingAlive.iniciar();
        }
    }

    public void finalizarSesion() {
        if (pingAlive != null) {
            pingAlive.detener();
        }
        if (directorio != null && peerLocal != null) {
            directorio.eliminarPeer(peerLocal.getIdPeer());
            peerLocal = null;
        }
    }

    public List<DatosPeer> conectarPeers(String idPartida) {
        if (directorio == null) {
            return List.of();
        }
        return directorio.obtenerPeersPartida(idPartida);
    }

    public void configurarNotificaciones(INotificacionesP2P notificaciones) {
        this.notificaciones = notificaciones;
    }

    public void enviarMensaje(String destinatario, TipoMensajeP2P tipo, String datos) {
        if (comunicacion == null || destinatario == null || destinatario.isBlank() || tipo == null) {
            return;
        }
        comunicacion.enviar(destinatario, new MensajeP2P(tipo, datos));
    }

    public void procesarRecibido(IMensajePublico mensaje) {
        if (comunicacion == null || mensaje == null) {
            return;
        }
        MensajeP2P msgP2P;
        try {
            msgP2P = comunicacion.interpretar(mensaje);
        } catch (IllegalArgumentException e) {
            return;
        }

        String remitente = mensaje.getRemitente();
        if (msgP2P.getTipo() == TipoMensajeP2P.PING_P2P || msgP2P.getTipo() == TipoMensajeP2P.PONG_P2P) {
            if (pingAlive != null) {
                MensajeP2P respuesta = pingAlive.procesarMensajeControl(remitente, msgP2P);
                if (respuesta != null) {
                    comunicacion.enviar(remitente, respuesta);
                }
            }
            return;
        }

        if (notificaciones != null) {
            notificaciones.mensajeRecibido(remitente, msgP2P.getTipo(), msgP2P.getDatos());
        }
    }

    public void verificarInactivos() {
        if (pingAlive == null || notificaciones == null) {
            return;
        }
        for (String inactivo : pingAlive.obtenerInactivos()) {
            notificaciones.participanteInactivo(inactivo);
        }
    }
}