package ensamblador;

import Contratos.TipoMensajeP2P;
import Mensajeria.DireccionFisica;
import Mensajeria.DirectorioLocal;
import Mensajeria.FabricaMensajes;
import Mensajeria.FachadaMensajeria;
import Mensajeria.GestorDirectorio;
import P2P.ClienteDirectorioP2P;
import P2P.ComunicacionP2P;
import P2P.ControlP2P;
import P2P.ConversorMensajesP2P;
import P2P.DatosPeer;
import P2P.FachadaP2P;
import P2P.MensajeP2P;
import P2P.PingAliveP2P;
import Vista.MarcadorView;
import Vista.ScoreView;
import Vista.TableroView;
import adaptador.AdaptadorPartida;
import com.formdev.flatlaf.FlatDarkLaf;
import controlador.EjercerTurnoControlador;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.GraphicsEnvironment;
import java.awt.Rectangle;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.io.PrintWriter;
import java.net.DatagramSocket;
import java.net.InetAddress;
import java.net.Socket;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Scanner;
import java.util.concurrent.atomic.AtomicBoolean;
import javax.swing.JFrame;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import modelo.FachadaModeloPartida;
import presentacion.FachadaPresentacionPartida;
import tcpip.TransporteTCP;

/**
 * Composition root: conecta Modelo -> Presentacion -> Vista/Controlador.
 * Se encarga de solicitar los datos de red, inicializar la infraestructura
 * de mensajería y P2P, y ensamblar las capas de la aplicación cliente
 */
public final class Ensamblador {

    /*
    Paleta de colores asignados para los jugadores.
    */
    private static final List<Color> PALETA_COLORES = List.of(
            Color.RED, Color.BLUE, Color.GREEN, Color.YELLOW
    );

    /**
     * Ejecuta el flujo completo de configuración de red, registro del jugador,
     * emparejamiento P2P e inicialización de la interfaz gráfica.
     */
    public void ensamblar() {
        Scanner scanner = new Scanner(System.in);

        System.out.println("\n--- CONEXION DEL CLIENTE TIMBIRICHE ---");
        String ipBroker = pedirIp(scanner, "IP del Server Mensajeria (Broker)", "127.0.0.1");
        int puertoBroker = pedirEntero(scanner, "Puerto del Server Mensajeria (Broker)", 5000);

        String ipDirectorio = pedirIp(scanner, "IP del Server P2P (DirectorioP2P)", "127.0.0.1");
        int puertoDirectorio = pedirEntero(scanner, "Puerto del Server P2P (DirectorioP2P)", 6000);

        String ipDetectada = obtenerIpLocalLan();
        String ipLocal = pedirIp(scanner, "Tu IP local (para LAN usa tu IPv4)", ipDetectada);

        try {
            ClienteDirectorioP2P clienteDir = new ClienteDirectorioP2P(ipDirectorio, puertoDirectorio);

            //Pedir nombre unico del jugador local
            String jugadorLocal;
            while (true) {
                jugadorLocal = pedirTexto(scanner, "Nombre de tu jugador", "");
                if (jugadorLocal.isBlank()) {
                    System.out.println("El nombre no puede estar vacio.");
                    continue;
                }
                if (jugadorLocal.equalsIgnoreCase("BROKER")) {
                    System.out.println("Ese nombre esta reservado. Elige otro.");
                    continue;
                }
                if (clienteDir.buscarPeer(jugadorLocal) != null) {
                    System.out.println("El nombre '" + jugadorLocal + "' ya esta en uso. Elige otro diferente.");
                    continue;
                }
                if (jugadorLocal.length() > 8){
                    System.out.println("Ese nombre esta muy largo, intente con algo mas corto.");
                    continue;
                }
                break;
            }
            final String nombreFinal = jugadorLocal;

            //Configurar Mensajeria / Broker
            TransporteTCP transporte = new TransporteTCP();
            DirectorioLocal directorioLocal = new DirectorioLocal();
            DireccionFisica direccionLocal = new DireccionFisica(ipLocal, 0);
            FabricaMensajes fabrica = new FabricaMensajes(nombreFinal, direccionLocal);

            FachadaMensajeria mensajeria = new FachadaMensajeria(nombreFinal, transporte, fabrica, directorioLocal);
            DireccionFisica direccionBroker = new DireccionFisica(ipBroker, puertoBroker);
            GestorDirectorio gestorDirectorio = new GestorDirectorio(mensajeria, directorioLocal, "BROKER", direccionBroker);

            //Configurar P2P
            ComunicacionP2P comunicacion = new ComunicacionP2P(mensajeria, new ConversorMensajesP2P());
            PingAliveP2P pingAlive = new PingAliveP2P(1500, 4000);
            ControlP2P controlP2P = new ControlP2P(comunicacion, pingAlive, clienteDir);
            FachadaP2P fachadaP2P = new FachadaP2P(controlP2P);

            mensajeria.configurarDestinatarios(fachadaP2P, gestorDirectorio);
            mensajeria.iniciar();
            gestorDirectorio.iniciar();

            DatosPeer peerLocal = new DatosPeer(nombreFinal, nombreFinal, ipLocal, 0, null);
            fachadaP2P.iniciar(peerLocal);
            String idPartida = peerLocal.getIdPartida();
            if (idPartida == null) {
                DatosPeer registrado = clienteDir.buscarPeer(nombreFinal);
                if (registrado != null) {
                    idPartida = registrado.getIdPartida();
                }
            }
            final String idPartidaFinal = idPartida;

            System.out.println("[CLIENTE] Conectado como '" + nombreFinal + "' en '" + idPartidaFinal + "'.");
            System.out.println("[CLIENTE] Esperando jugadores (minimo 2, maximo 4)...");
            List<DatosPeer> peersPartida;
            while (true) {
                peersPartida = controlP2P.conectarPeers(idPartidaFinal);
                if (peersPartida.size() >= 2) {
                    System.out.println("  -> Jugadores listos (" + peersPartida.size() + "/4). Esperando 5s por si entra alguien mas...");
                    Thread.sleep(5000);
                    peersPartida = controlP2P.conectarPeers(idPartidaFinal);
                    break;
                }
                System.out.println("  -> Jugadores conectados: " + peersPartida.size() + "/2 (minimo requerido)");
                Thread.sleep(1500);
            }

            peersPartida.sort(Comparator.comparing(DatosPeer::getJugador, String.CASE_INSENSITIVE_ORDER));
            List<String> nombres = new ArrayList<>();
            List<Color> colores = new ArrayList<>();
            for (int i = 0; i < peersPartida.size(); i++) {
                nombres.add(peersPartida.get(i).getJugador());
                colores.add(PALETA_COLORES.get(i % PALETA_COLORES.size()));
            }
            final int cantidadJugadores = nombres.size();

            System.out.println("[CLIENTE] Iniciando " + idPartidaFinal + " con: " + nombres);

            //Ensamblar Modelo -> Adaptador -> Presentacion -> Vista
            FachadaModeloPartida modelo = new FachadaModeloPartida();
            modelo.setPartida(nombres, colores);

            AdaptadorPartida adaptador = new AdaptadorPartida(
                    fachadaP2P,
                    nombreFinal,
                    modelo.getControlPartida().getColaEntrada(),
                    modelo.getControlPartida().getColaSalida(),
                    nombres
            );

            // Hilo de latidos P2P
            Thread monitorP2P = new Thread(() -> {
                while (!modelo.estaFinalizada()) {
                    try {
                        List<String> activos = new ArrayList<>();
                        for (modelo.Jugador j : modelo.getJugadores()) {
                            activos.add(j.getNombre());
                        }

                        for (String otro : activos) {
                            if (!otro.equalsIgnoreCase(nombreFinal)) {
                                if (clienteDir.buscarPeer(otro) == null) {
                                    adaptador.participanteInactivo(otro);
                                    continue;
                                }
                                MensajeP2P ping = pingAlive.prepararPing(otro);
                                if (ping != null) {
                                    new Thread(() -> {
                                        try {
                                            comunicacion.enviar(otro, ping);
                                        } catch (Exception ignored) {
                                        }
                                    }).start();
                                }
                            }
                        }
                        controlP2P.verificarInactivos();
                        Thread.sleep(1500);
                    } catch (InterruptedException e) {
                        Thread.currentThread().interrupt();
                        break;
                    } catch (Exception ignored) {
                    }
                }
            }, "monitor-ping-p2p");
            monitorP2P.setDaemon(true);
            monitorP2P.start();

            AtomicBoolean admisionCerrada = new AtomicBoolean(false);
            AtomicBoolean limpiezaFinalizada = new AtomicBoolean(false);
            modelo.getControlPartida().agregarObservador(() -> {
                if (!admisionCerrada.get() && !modelo.getLineas().isEmpty() && admisionCerrada.compareAndSet(false, true)) {
                    enviarComandoServidor(ipDirectorio, puertoDirectorio, "CERRAR_ADMISION|" + idPartidaFinal);
                }
                if (modelo.estaFinalizada() && limpiezaFinalizada.compareAndSet(false, true)) {
                    new Thread(() -> {
                        try {
                            Thread.sleep(600);
                            clienteDir.eliminarPeer(nombreFinal);
                            enviarComandoServidor(ipDirectorio, puertoDirectorio, "FINALIZAR_PARTIDA|" + idPartidaFinal);
                            gestorDirectorio.solicitarBaja();
                        } catch (Exception ignored) {
                        }
                    }, "limpieza-fin-partida").start();
                }
            });

            FachadaPresentacionPartida presentacion = new FachadaPresentacionPartida(modelo, modelo);
            modelo.getControlPartida().agregarObservador(presentacion);
            EjercerTurnoControlador controlador = new EjercerTurnoControlador(presentacion);

            SwingUtilities.invokeLater(() -> {
                
                try {
                    UIManager.put("TitlePane.useWindowDecorations", true);
                    UIManager.put("TitlePane.unifiedBackground", false);
                    UIManager.put("TitlePane.background", java.awt.Color.BLACK);
                    UIManager.put("TitlePane.inactiveBackground", java.awt.Color.BLACK);
                    UIManager.put("TitlePane.foreground", java.awt.Color.WHITE);
                    UIManager.put("TitlePane.inactiveForeground", java.awt.Color.WHITE);
                    UIManager.put("TitlePane.buttonHoverBackground", new java.awt.Color(40, 40, 40));
                    UIManager.put("TitlePane.buttonPressedBackground", new java.awt.Color(60, 60, 60));
                    UIManager.put("RootPane.activeBorderColor", java.awt.Color.BLACK);
                    UIManager.put("RootPane.inactiveBorderColor", java.awt.Color.BLACK);
                    UIManager.setLookAndFeel(new FlatDarkLaf());
                    JFrame.setDefaultLookAndFeelDecorated(true);
                    javax.swing.JDialog.setDefaultLookAndFeelDecorated(true);
                } catch (Exception ex) {
                    System.err.println("Failed to initialize LaF");
                    ex.printStackTrace();
                }
                
                MarcadorView marcador = new MarcadorView();
                TableroView tablero = new TableroView();
                tablero.setModelo(presentacion);
                tablero.setControlador(controlador);
                tablero.setJugadorAsignado(nombreFinal);

                marcador.add(tablero, BorderLayout.CENTER);
                marcador.setJugadorLocal(nombreFinal);
                marcador.setModelo(presentacion);

                marcador.setOnSalir(() -> {
                    new Thread(() -> {
                        try {
                            for (String otro : nombres) {
                                if (!otro.equals(nombreFinal)) {
                                    fachadaP2P.enviarMensaje(otro, TipoMensajeP2P.FIN_PARTIDA, "SALIR|" + nombreFinal);
                                }
                            }
                            Thread.sleep(250);
                            clienteDir.eliminarPeer(nombreFinal);
                            if (modelo.getJugadores().size() <= 2) {
                                enviarComandoServidor(ipDirectorio, puertoDirectorio, "FINALIZAR_PARTIDA|" + idPartidaFinal);
                            }
                            fachadaP2P.detener();
                            gestorDirectorio.solicitarBaja();
                            mensajeria.close();
                        } catch (Exception ignored) {
                        }
                        System.exit(0);
                    }, "salida-puerta").start();
                });

                presentacion.agregarObservador(tablero);
                presentacion.agregarObservador(marcador);

                ScoreView score = new ScoreView();
                score.setModelo(presentacion);
                presentacion.agregarObservador(score);

                crearVentana(
                        "Timbiriche - " + nombreFinal + " [" + idPartidaFinal + "]",
                        marcador,
                        cantidadJugadores,
                        () -> {
                            try {
                                for (String otro : nombres) {
                                    if (!otro.equals(nombreFinal)) {
                                        fachadaP2P.enviarMensaje(otro, TipoMensajeP2P.FIN_PARTIDA, "SALIR|" + nombreFinal);
                                    }
                                }
                                clienteDir.eliminarPeer(nombreFinal);
                                if (modelo.estaFinalizada() || modelo.getJugadores().size() <= 2) {
                                    enviarComandoServidor(ipDirectorio, puertoDirectorio, "FINALIZAR_PARTIDA|" + idPartidaFinal);
                                }
                                fachadaP2P.detener();
                                gestorDirectorio.solicitarBaja();
                                mensajeria.close();
                            } catch (Exception ignored) {
                            }
                        }
                );

                presentacion.notificarObservadores();
            });

        } catch (Exception e) {
            System.err.println("[CLIENTE] Error: " + e.getMessage());
            e.printStackTrace();
        }
    }

    /**
     * Detecta la direccion IPv4 local activa en la red LAN.
     * @return la direccion IPv4 local.
     */
    private String obtenerIpLocalLan() {
        try (DatagramSocket socket = new DatagramSocket()) {
            socket.connect(InetAddress.getByName("8.8.8.8"), 10002);
            String ip = socket.getLocalAddress().getHostAddress();
            if (ip != null && !ip.isBlank() && !ip.startsWith("127.")) {
                return ip;
            }
        } catch (Exception ignored) {
        }
        return "127.0.0.1";
    }

    /**
     * Envia un comando al servidor P2P.
     * @param ipDirectorio direccion del servidor.
     * @param puertoDirectorio puerto TCP del servidor.
     * @param comando comnando a enviar.
     * 
     */
    private void enviarComandoServidor(String ipDirectorio, int puertoDirectorio, String comando) {
        try (Socket socket = new Socket(ipDirectorio, puertoDirectorio);
             PrintWriter out = new PrintWriter(socket.getOutputStream(), true)) {
            out.println(comando);
        } catch (Exception ignored) {
        }
    }

    /**
     * Solicita por consola una rieccion IPv4.
     * @param scanner Entrada.
     * @param etiqueta Mensaje.
     * @param defecto Valor por defecto de la ip.
     * @return direccion IPv4 validad.
     */
    private String pedirIp(Scanner scanner, String etiqueta, String defecto) {
        String regexIpv4 = "^((25[0-5]|2[0-4]\\d|[01]?\\d\\d?)\\.){3}(25[0-5]|2[0-4]\\d|[01]?\\d\\d?)$";
        while (true) {
            String valor = pedirTexto(scanner, etiqueta, defecto);
            if ("localhost".equalsIgnoreCase(valor) || valor.matches(regexIpv4)) {
                return "localhost".equalsIgnoreCase(valor) ? "127.0.0.1" : valor;
            }
            System.out.println("IP invalida ('" + valor + "'). Ingresa una IPv4 valida (ej. 192.168.1.10 o 127.0.0.1).");
        }
    }

    /**
     * Aplica un valor por defecto cuando se hace un enter vacio.
     * @param scanner Entrada.
     * @param etiqueta Mensaje.
     * @param defecto Valor por defecto.
     * @return texto ingresado por el usuario.
     */
    private String pedirTexto(Scanner scanner, String etiqueta, String defecto) {
        if (defecto != null && !defecto.isEmpty()) {
            System.out.print(etiqueta + " [Enter = " + defecto + "]: ");
        } else {
            System.out.print(etiqueta + ": ");
        }
        String valor = scanner.nextLine().trim();
        return valor.isEmpty() ? defecto : valor;
    }

    /**
     * Aplica un valor por defecto cuando se hace un enter vacio.
     * @param scanner Entrada.
     * @param etiqueta Mensaje.
     * @param defecto Valor por defecto.
     * @return Entero ingresado por el usuario.
     */
    private int pedirEntero(Scanner scanner, String etiqueta, int defecto) {
        System.out.print(etiqueta + " [Enter = " + defecto + "]: ");
        String valor = scanner.nextLine().trim();
        if (valor.isEmpty()) {
            return defecto;
        }
        try {
            return Integer.parseInt(valor);
        } catch (NumberFormatException e) {
            return defecto;
        }
    }

    /**
     * Crea y demensiona la ventana principal.
     * @param titulo Titulo de la ventana.
     * @param marcador Panel del marcador tambien contiene tablero.
     * @param cantidadJugadores Numero de jugadores.
     * @param alCerrar Accion para cerrar la ventana.
     */
    private void crearVentana(String titulo, MarcadorView marcador, int cantidadJugadores, Runnable alCerrar) {
        JFrame ventana = new JFrame(titulo);
        ventana.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        Rectangle pantalla = GraphicsEnvironment.getLocalGraphicsEnvironment().getMaximumWindowBounds();
        double factorAltura = (cantidadJugadores >= 4) ? 0.92 : (cantidadJugadores == 3 ? 0.86 : 0.78);
        int alto = (int) (pantalla.height * factorAltura);
        int ancho = Math.min((int) (pantalla.width * 0.90), (int) (alto * 0.92));

        ventana.setSize(Math.max(620, ancho), Math.max(680, alto));
        ventana.setMinimumSize(new Dimension(560, 620));
        ventana.add(marcador);
        ventana.setLocationRelativeTo(null);
        ventana.addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                if (alCerrar != null) {
                    alCerrar.run();
                }
            }
        });
        ventana.setVisible(true);
    }
}
