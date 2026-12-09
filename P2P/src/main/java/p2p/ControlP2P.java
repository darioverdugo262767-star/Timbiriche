package P2P;

import Contratos.IMensajePublico;
import Contratos.INotificacionesP2P;
import Contratos.TipoMensajeP2P;
import java.util.List;
import java.util.Objects;

/**
 * Controla la comunicación P2P entre los jugadores de una partida.
 * Se encarga de gestionar las sesiones, enviar y recibir mensajes,
 * consultar el directorio y notificar sobre los participantes inactivos.
 *
 * @author Dario
 */
public class ControlP2P {

    /**
     * Componente encargado del envío e interpretación de mensajes P2P.
     */
    private ComunicacionP2P comunicacion;

    /**
     * Interfaz utilizada para notificar eventos de comunicación P2P.
     */
    private INotificacionesP2P notificaciones;

    /**
     * Componente encargado de verificar la disponibilidad de los jugadores.
     */
    private PingAliveP2P pingAlive;

    /**
     * Cliente utilizado para consultar y administrar el directorio P2P.
     */
    private ClienteDirectorioP2P directorio;

    /**
     * Datos del peer local asociado a la sesión.
     */
    private DatosPeer peerLocal;

    /**
     * Inicializa el controlador con los componentes necesarios
     * para gestionar la comunicación P2P.
     *
     * @param comunicacion Componente de comunicación P2P.
     * @param pingAlive Controlador de disponibilidad de los jugadores.
     * @param directorio Cliente del directorio P2P.
     */
    public ControlP2P(ComunicacionP2P comunicacion, PingAliveP2P pingAlive, ClienteDirectorioP2P directorio) {
        this.comunicacion = comunicacion;
        this.pingAlive = pingAlive;
        this.directorio = directorio;
    }

    /**
     * Inicia la sesión del peer local, lo registra en el directorio
     * y activa el control de disponibilidad si los componentes
     * correspondientes están configurados.
     *
     * @param peerLocal Datos del peer que inicia la sesión.
     * @throws IllegalStateException Si no se puede registrar el peer
     * en el directorio.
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
     * Finaliza la sesión P2P, detiene el control de disponibilidad
     * y elimina el peer local del directorio si está configurado.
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
     * Consulta los peers registrados en la partida indicada.
     *
     * @param idPartida Identificador de la partida.
     * @return Lista de peers obtenidos del directorio, o una lista
     * vacía si el directorio no está configurado.
     */
    public List<DatosPeer> conectarPeers(String idPartida) {
        if (directorio == null) {
            return List.of();
        }
        return directorio.obtenerPeersPartida(idPartida);
    }

    /**
     * Configura la interfaz encargada de recibir las notificaciones
     * relacionadas con la comunicación P2P.
     *
     * @param notificaciones Interfaz de notificaciones P2P.
     */
    public void configurarNotificaciones(INotificacionesP2P notificaciones) {
        this.notificaciones = notificaciones;
    }

    /**
     * Envía un mensaje P2P al destinatario indicado.
     * Si la comunicación no está configurada, el destinatario es
     * inválido o el tipo de mensaje es nulo, no se realiza el envío.
     *
     * @param destinatario Identificador del destinatario.
     * @param tipo Tipo de mensaje P2P.
     * @param datos Contenido del mensaje.
     */
    public void enviarMensaje(String destinatario, TipoMensajeP2P tipo, String datos) {
        if (comunicacion == null || destinatario == null || destinatario.isBlank() || tipo == null) {
            return;
        }
        comunicacion.enviar(destinatario, new MensajeP2P(tipo, datos));
    }

    /**
     * Interpreta los mensajes públicos recibidos y procesa los mensajes
     * de control PING_P2P y PONG_P2P.
     * Los demás mensajes se entregan mediante la interfaz de notificaciones.
     * Si el mensaje no puede interpretarse, se ignora.
     *
     * @param mensaje Mensaje público recibido.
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
     * Consulta los participantes inactivos detectados por el controlador
     * de disponibilidad y genera una notificación por cada uno.
     * Si los componentes necesarios no están configurados,
     * no se realiza la verificación.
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
