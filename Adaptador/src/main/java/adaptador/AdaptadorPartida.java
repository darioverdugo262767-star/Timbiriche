package adaptador;

import Contratos.INotificacionesP2P;
import Contratos.TipoMensajeP2P;
import P2P.FachadaP2P;
import java.util.ArrayList;
import java.util.List;
import modelo.ColaJugadasEntrada;
import modelo.ColaJugadasSalida;
import modelo.IJugada;
import modelo.JugadaDTO;
import modelo.ObservadorCola;

/**
 * Adaptador entre la red P2P y las colas de jugadas del modelo.
 * Traduce mensajes P2P entrantes en jugadas y envía las jugadas salientes a los demás peers.
 * @author Dario
 */
public class AdaptadorPartida implements INotificacionesP2P, ObservadorCola {

    /*
    Fachada de comunicación con la red P2P.
    */
    private final FachadaP2P p2p;
    
    /*
    Nombre del jugador local para evitar reenvíos a sí mismo.
    */
    private final String jugadorLocal;
    
    /*
    Cola hacia el modelo donde se encolan jugadas y eventos recibidos.
    */
    private final ColaJugadasEntrada colaEntrada;
    
    /*
    Cola desde el modelo con las jugadas locales pendientes de envío.
    */
    private final ColaJugadasSalida colaSalida;
    
    /*
    Lista de jugadores activos destinatarios de los mensajes P2P.
    */
    private final List<String> destinatarios;

    /**
     * Construye el adaptador y lo suscribe tanto a la cola de salida como a la red P2P.
     * @param p2p fachada de la capa P2P.
     * @param jugadorLocal nombre del jugador local.
     * @param colaEntrada cola de jugadas entrantes al modelo.
     * @param colaSalida cola de jugadas salientes del modelo.
     * @param destinatarios lista inicial de participantes de la partida.
     */
    public AdaptadorPartida(
            FachadaP2P p2p,
            String jugadorLocal,
            ColaJugadasEntrada colaEntrada,
            ColaJugadasSalida colaSalida,
            List<String> destinatarios) {
        this.p2p = p2p;
        this.jugadorLocal = jugadorLocal;
        this.colaEntrada = colaEntrada;
        this.colaSalida = colaSalida;
        this.destinatarios = destinatarios != null ? new ArrayList<>(destinatarios) : new ArrayList<>();

        if (this.colaSalida != null) {
            this.colaSalida.agregarObservador(this);
        }
        if (this.p2p != null) {
            this.p2p.configurarNotificaciones(this);
        }
    }

    /**
     * Interpreta un mensaje P2P recibido (movimiento, selección o abandono) y lo encola al modelo.
     * @param remitente nombre del peer que envió el mensaje.
     * @param tipo tipo de mensaje P2P recibido.
     * @param datos carga útil serializada del mensaje.
     */
    @Override
    public void mensajeRecibido(String remitente, TipoMensajeP2P tipo, String datos) {
        if (datos == null || datos.isBlank() || colaEntrada == null) {
            return;
        }

        if (datos.startsWith("SALIR|")) {
            String jugadorSaliente = datos.substring("SALIR|".length()).trim();
            participanteInactivo(jugadorSaliente.isEmpty() ? remitente : jugadorSaliente);
            return;
        }

        if (tipo == TipoMensajeP2P.MOVIMIENTO) {
            String[] partes = datos.split(",");
            if (partes.length < 5) {
                return;
            }
            try {
                String jugador = partes[0].trim();
                int x1 = Integer.parseInt(partes[1].trim());
                int y1 = Integer.parseInt(partes[2].trim());
                Integer x2 = Integer.parseInt(partes[3].trim());
                Integer y2 = Integer.parseInt(partes[4].trim());

                IJugada jugada = crearJugada(jugador, x1, y1, x2, y2);
                if (jugada != null) {
                    colaEntrada.encolar(jugada);
                }
            } catch (NumberFormatException ignored) {
            }
        } else if (tipo == TipoMensajeP2P.SELECCION_PUNTO) {
            String[] partes = datos.split(",");
            if (partes.length < 3) {
                return;
            }
            try {
                String jugador = partes[0].trim();
                int x1 = Integer.parseInt(partes[1].trim());
                int y1 = Integer.parseInt(partes[2].trim());

                IJugada jugada = crearJugada(jugador, x1, y1, null, null);
                if (jugada != null) {
                    colaEntrada.encolar(jugada);
                }
            } catch (NumberFormatException ignored) {
            }
        }
    }

    /**
     * Remueve a un participante desconectado y encola una jugada de abandono ({@code -1, -1}).
     * @param jugador nombre del jugador inactivo o saliente.
     */
    @Override
    public void participanteInactivo(String jugador) {
        if (jugador == null || jugador.isBlank()) {
            return;
        }
        boolean estabaActivo = destinatarios.remove(jugador);
        if (estabaActivo && colaEntrada != null) {
            IJugada abandono = crearJugada(jugador, -1, -1, null, null);
            if (abandono != null) {
                colaEntrada.encolar(abandono);
            }
        }
    }

    /**
     * Desencola todas las jugadas pendientes de salida y las difunde a los demás peers.
     */
    public void enviarPendientes() {
        if (colaSalida == null || p2p == null) {
            return;
        }
        IJugada jugada;
        while ((jugada = colaSalida.desencolar()) != null) {
            TipoMensajeP2P tipo = jugada.esCompleta()
                    ? TipoMensajeP2P.MOVIMIENTO
                    : TipoMensajeP2P.SELECCION_PUNTO;
            String info = serializarJugada(jugada);

            for (String destinatario : destinatarios) {
                if (destinatario != null && !destinatario.equals(jugadorLocal)) {
                    p2p.enviarMensaje(destinatario, tipo, info);
                }
            }
        }
    }

    /**
     * Crea una instancia de IJugada a partir de los datos recibidos.
     * @param jugador nombre del jugador que realizó la acción.
     * @param x1 coordenada X inicial.
     * @param y1 coordenada Y inicial.
     * @param x2 coordenada X final (null si es selección de punto).
     * @param y2 coordenada Y final (null si es selección de punto).
     * @return objeto JugadaDTO construido.
     */
    public IJugada crearJugada(String jugador, int x1, int y1, Integer x2, Integer y2) {
        return new JugadaDTO(jugador, x1, y1, x2, y2);
    }

    /**
     * Reacciona al agregado de una jugada en la cola de salida disparando su envío.
     */
    @Override
    public void jugadaAgregada() {
        enviarPendientes();
    }

    /**
     * Serializa una jugada en formato CSV según si es movimiento completo o selección.
     * @param jugada jugada a convertir en texto.
     * @return cadena con formato jugador,x1,y1[,x2,y2].
     */
    private String serializarJugada(IJugada jugada) {
        String jugador = jugada.getJugador() != null ? jugada.getJugador() : jugadorLocal;
        if (jugada.esCompleta()) {
            return jugador + "," + jugada.getX1() + "," + jugada.getY1() + "," + jugada.getX2() + "," + jugada.getY2();
        }
        return jugador + "," + jugada.getX1() + "," + jugada.getY1();
    }
}
