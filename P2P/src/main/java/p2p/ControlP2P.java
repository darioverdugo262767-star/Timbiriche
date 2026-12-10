package P2P;

import Contratos.IMensajePublico;
import Contratos.INotificacionesP2P;
import Contratos.TipoMensajeP2P;
import java.util.List;

/**
 * Controlador principal de la capa P2P: gestiona la sesión en el directorio,
 * el envío y recepción de mensajes, y la detección de peers inactivos.
 * @author Dario
 */
public class ControlP2P {
    
    /*
    Gestor encargado de enviar e interpretar mensajes P2P.
    */
    private ComunicacionP2P comunicacion;
    
    /*
    Listener hacia la capa superior para eventos y mensajes recibidos.
    */
    private INotificacionesP2P notificaciones;
    
    /*
    Monitor de latidos PING/PONG para detectar desconexiones.
    */
    private PingAliveP2P pingAlive;
    
    /*
    Cliente del directorio P2P para registro y descubrimiento de peers.
    */
    private ClienteDirectorioP2P directorio;
    
    /*
    Información del peer local activo en la sesión.
    */
    private DatosPeer peerLocal;

    /**
     * Construye el controlador P2P con sus dependencias de comunicación y directorio.
     * @param comunicacion gestor de serialización y envío de mensajes P2P.
     * @param pingAlive monitor de actividad entre peers.
     * @param directorio cliente de acceso al directorio P2P.
     */
    public ControlP2P(ComunicacionP2P comunicacion, PingAliveP2P pingAlive, ClienteDirectorioP2P directorio) {
        this.comunicacion = comunicacion;
        this.pingAlive = pingAlive;
        this.directorio = directorio;
    }

    /**
     * Registra al peer local en el directorio e inicia el monitoreo de actividad.
     * @param peerLocal datos del nodo local.
     */
    public void iniciarSesion(DatosPeer peerLocal) {
        this.peerLocal = peerLocal;
        if (directorio != null) {
            directorio.registrarPeer(peerLocal);
        }
        if (pingAlive != null) {
            pingAlive.iniciar();
        }
    }

    /**
     * Detiene el monitoreo de latidos y elimina al peer local del directorio.
     */
    public void finalizarSesion() {
        if (pingAlive != null) {
            pingAlive.detener();
        }
        if (directorio != null && peerLocal != null) {
            directorio.eliminarPeer(peerLocal.getIdPeer());
            peerLocal = null;
        }
    }

    /**
     * Obtiene la lista de peers registrados en una partida.
     * @param idPartida identificador de la partida.
     * @return lista de DatosPeer conectados.
     */
    public List<DatosPeer> conectarPeers(String idPartida) {
        if (directorio == null) {
            return List.of();
        }
        return directorio.obtenerPeersPartida(idPartida);
    }

    /**
     * Registra el receptor de notificaciones de mensajes y desconexiones P2P.
     * @param notificaciones implementación de INotificacionesP2P.
     */
    public void configurarNotificaciones(INotificacionesP2P notificaciones) {
        this.notificaciones = notificaciones;
    }

    /**
     * Envía un mensaje P2P tipado a un destinatario específico.
     * @param destinatario nombre o identificador del peer destino.
     * @param tipo tipo de mensaje P2P.
     * @param datos carga útil del mensaje.
     */
    public void enviarMensaje(String destinatario, TipoMensajeP2P tipo, String datos) {
        if (comunicacion == null || destinatario == null || destinatario.isBlank() || tipo == null) {
            return;
        }
        comunicacion.enviar(destinatario, new MensajeP2P(tipo, datos));
    }

    /**
     * Procesa un mensaje público entrante, atendiendo los mensajes de control PING/PONG
     * o delegando los mensajes de aplicación a INotificacionesP2P.
     * @param mensaje mensaje recibido desde la capa de mensajería.
     */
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

    /**
     * Consulta los peers que excedieron el tiempo de espera y notifica su inactividad.
     */
    public void verificarInactivos() {
        if (pingAlive == null || notificaciones == null) {
            return;
        }
        for (String inactivo : pingAlive.obtenerInactivos()) {
            notificaciones.participanteInactivo(inactivo);
        }
    }
}