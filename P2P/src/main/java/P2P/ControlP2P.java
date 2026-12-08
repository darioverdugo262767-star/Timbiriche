package P2P;

import Contratos.IMensajePublico;
import Contratos.IMensajeria;
import Contratos.INotificacionesP2P;
import Contratos.TipoMensajeP2P;
import Mensajeria.DireccionFisica;
import Mensajeria.DirectorioLocal;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

public class ControlP2P {

    private final ComunicacionP2P comunicacion;
    private volatile INotificacionesP2P notificaciones;
    private final PingAliveP2P pingAlive;
    private final ClienteDirectorioP2P clienteDirectorio;
    private final IMensajeria mensajeria;
    private final DirectorioLocal directorioLocal;

    private final Map<String, DatosPeer> peers = new ConcurrentHashMap<>();
    private final Set<String> inactivos = ConcurrentHashMap.newKeySet();

    private volatile DatosPeer peerLocal;
    private ScheduledExecutorService vigilancia;

    public ControlP2P(IMensajeria mensajeria,
            DirectorioLocal directorioLocal,
            ClienteDirectorioP2P clienteDirectorio,
            PingAliveP2P pingAlive) {

        this.mensajeria = mensajeria;
        this.directorioLocal = directorioLocal;
        this.clienteDirectorio = clienteDirectorio;
        this.pingAlive = pingAlive;

        this.comunicacion = new ComunicacionP2P(
                mensajeria, new ConversorMensajesP2P());
    }

    // Iniciar la sesion del jugador
    public synchronized void iniciarSesion(DatosPeer peerLocal) {

        if (this.peerLocal != null) {
            return;
        }

        if (peerLocal.getPuerto() == 0) {
            throw new IllegalArgumentException(
                    "El peer necesita un puerto fijo");
        }

        mensajeria.iniciar();
        this.peerLocal = peerLocal;

        try {
            pingAlive.iniciar();
            clienteDirectorio.registrarPeer(peerLocal);
            conectarPeers(peerLocal.getIdPartida());

            vigilancia = Executors.newSingleThreadScheduledExecutor(r -> {
                Thread hilo = new Thread(r, "control-p2p-alive");
                hilo.setDaemon(true);
                return hilo;
            });

            vigilancia.scheduleWithFixedDelay(
                    this::revisarPeers, 0, 3000, TimeUnit.MILLISECONDS);

        } catch (RuntimeException ex) {
            try {
                finalizarSesion();
            } catch (RuntimeException cierre) {
                ex.addSuppressed(cierre);
            }
            throw ex;
        }
    }

    // Finalizar la sesion del jugador
    public synchronized void finalizarSesion() {

        DatosPeer local = peerLocal;
        peerLocal = null;

        if (vigilancia != null) {
            vigilancia.shutdownNow();
            vigilancia = null;
        }

        pingAlive.detener();

        for (String id : peers.keySet()) {
            directorioLocal.eliminar(id);
        }

        peers.clear();
        inactivos.clear();

        try {
            if (local != null) {
                clienteDirectorio.eliminarPeer(local.getIdPeer());
            }

        } finally {
            try {
                mensajeria.close();

            } catch (IOException ex) {
                throw new IllegalStateException(
                        "No se pudo cerrar mensajeria", ex);
            }
        }
    }

    // Conectar los jugadores de una misma partida
    public synchronized List<DatosPeer> conectarPeers(String idPartida) {

        DatosPeer local = peerLocal;

        if (local == null || !local.getIdPartida().equals(idPartida)) {
            throw new IllegalStateException(
                    "No existe una sesion activa para esa partida");
        }

        List<DatosPeer> registrados = clienteDirectorio.obtenerPeersPartida(idPartida);

        Set<String> ids = ConcurrentHashMap.newKeySet();

        for (DatosPeer peer : registrados) {

            ids.add(peer.getIdPeer());

            if (!peer.getIdPeer().equals(local.getIdPeer())
                    && !inactivos.contains(peer.getIdPeer())) {

                peers.put(peer.getIdPeer(), peer);

                directorioLocal.registrar(
                        peer.getIdPeer(),
                        new DireccionFisica(
                                peer.getDireccionIP(),
                                peer.getPuerto()));
            }
        }

        for (String id : new ArrayList<>(peers.keySet())) {
            if (!ids.contains(id)) {
                notificarInactivo(id);
            }
        }

        inactivos.retainAll(ids);

        return new ArrayList<>(peers.values());
    }

    // Configurar las notificaciones
    public void configurarNotificaciones(
            INotificacionesP2P notificaciones) {

        this.notificaciones = notificaciones;
    }

    // Enviar un mensaje a otro jugador
    public synchronized void enviarMensaje(
            String destinatario, TipoMensajeP2P tipo, String datos) {

        if (peerLocal == null) {
            throw new IllegalStateException(
                    "No existe una sesion activa");
        }

        if (!peers.containsKey(destinatario)) {
            conectarPeers(peerLocal.getIdPartida());
        }

        if (!peers.containsKey(destinatario)) {
            throw new IllegalArgumentException(
                    "Peer no disponible en esta partida: "
                            + destinatario);
        }

        comunicacion.enviar(
                destinatario, new MensajeP2P(tipo, datos));
    }

    // Procesar los mensajes recibidos
    public synchronized void procesarRecibido(IMensajePublico mensaje) {

        if (peerLocal == null || mensaje == null
                || !peerLocal.getIdPeer().equals(
                        mensaje.getDestinatario())) {
            return;
        }

        String remitente = mensaje.getRemitente();

        if (remitente == null
                || remitente.equals(peerLocal.getIdPeer())) {
            return;
        }

        if (!peers.containsKey(remitente)) {
            conectarPeers(peerLocal.getIdPartida());
        }

        if (!peers.containsKey(remitente)) {
            return;
        }

        MensajeP2P recibido = comunicacion.interpretar(mensaje);

        if (recibido.getTipo() == TipoMensajeP2P.PING_P2P
                || recibido.getTipo() == TipoMensajeP2P.PONG_P2P) {

            MensajeP2P respuesta = pingAlive.procesarMensajeControl(remitente, recibido);

            if (respuesta != null) {
                comunicacion.enviar(remitente, respuesta);
            }

        } else if (notificaciones != null) {

            notificaciones.mensajeRecibido(
                    remitente,
                    recibido.getTipo(),
                    recibido.getDatos());
        }
    }

    // Verificar jugadores inactivos
    public synchronized void verificarInactivos() {

        if (peerLocal == null) {
            return;
        }

        for (String id : pingAlive.obtenerInactivos()) {
            notificarInactivo(id);
        }

        for (String id : peers.keySet()) {

            MensajeP2P ping = pingAlive.prepararPing(id);

            if (ping != null) {
                comunicacion.enviar(id, ping);
            }
        }
    }

    // Notificar cuando un jugador se desconecta
    private void notificarInactivo(String id) {

        if (peers.remove(id) != null) {

            directorioLocal.eliminar(id);
            inactivos.add(id);

            if (notificaciones != null) {
                notificaciones.participanteInactivo(id);
            }
        }
    }

    // Actualizar y verificar los jugadores conectados
    private synchronized void revisarPeers() {

        if (peerLocal == null) {
            return;
        }

        try {
            conectarPeers(peerLocal.getIdPartida());

        } catch (RuntimeException ex) {
            System.err.println(
                    "Directorio P2P: " + ex.getMessage());
        }

        try {
            verificarInactivos();

        } catch (RuntimeException ex) {
            System.err.println(
                    "Control P2P: " + ex.getMessage());
        }
    }
}