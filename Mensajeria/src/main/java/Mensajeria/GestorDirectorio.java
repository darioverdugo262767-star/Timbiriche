package Mensajeria;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Gestiona el directorio local del cliente y los mensajes administrativos
 * recibidos desde el Broker.
 */
public class GestorDirectorio implements IAdministrativo {

    /*
    Fachada de mensajería utilizada para enviar mensajes administrativos al Broker.
    */
    private final FachadaMensajeria mensajeria;

    /*
    Cola bloqueante interna para desacoplar la recepción y procesamiento de mensajes de control.
    */
    private final ColaEntrada administrativos;

    /*
    Tabla local que asocia los nombres de buzones con sus direcciones físicas (IP y puerto).
    */
    private final DirectorioLocal directorio;

    /*
    Identificador lógico del servidor Broker en el directorio.
    */
    private final String nombreBroker;

    /*
    Dirección física (IP y puerto) del servidor Broker.
    */
    private final DireccionFisica direccionBroker;

    /*
    Hilo dedicado a leer y aplicar las actualizaciones administrativas entrantes.
    */
    private final Thread hiloProcesamiento;

    /*
    Hilo dedicado al envío periódico de señales ALIVE hacia el Broker.
    */
    private final Thread hiloAlive;

    /*
    Bandera que controla el ciclo de vida de los hilos del gestor.
    */
    private volatile boolean activo;

    /**
     * Construye el gestor de directorio e inicializa la entrada del Broker en el directorio local.
     * @param mensajeria fachada del componente de mensajería.
     * @param directorio directorio local donde se almacenan los peers conocidos.
     * @param nombreBroker nombre lógico del Broker.
     * @param direccionBroker dirección física (IP y puerto) del Broker.
     */
    public GestorDirectorio(FachadaMensajeria mensajeria,
            DirectorioLocal directorio, String nombreBroker,
            DireccionFisica direccionBroker) {
        this.mensajeria = mensajeria;
        this.directorio = directorio;
        this.nombreBroker = nombreBroker;
        this.direccionBroker = direccionBroker;
        this.administrativos = new ColaEntrada();

        directorio.registrar(nombreBroker, direccionBroker);

        hiloProcesamiento = new Thread(
                this::procesarCola, "gestor-directorio-entrada");
        hiloProcesamiento.setDaemon(true);

        hiloAlive = new Thread(
                this::enviarLatidos, "gestor-directorio-alive");
        hiloAlive.setDaemon(true);
    }

    /**
     * Inicia los hilos de procesamiento y latidos, y solicita el registro del buzón local ante el Broker.
     */
    public synchronized void iniciar() {
        if (activo) {
            return;
        }
        activo = true;
        hiloProcesamiento.start();
        hiloAlive.start();
        registrarConBroker();
    }

    /**
     * Detiene el procesamiento de mensajes administrativos y el envío de latidos.
     */
    public void detener() {
        activo = false;
        hiloProcesamiento.interrupt();
        hiloAlive.interrupt();
    }

    /**
     * Envía una solicitud de alta de buzón al Broker para anunciar el nodo local.
     */
    public void registrarConBroker() {
        mensajeria.enviarAdministrativo(
                TipoMensaje.REGISTRAR_BUZON, nombreBroker, "");
    }

    /**
     * Notifica al Broker la baja del buzón local y detiene el gestor de directorio.
     */
    public void solicitarBaja() {
        mensajeria.enviarAdministrativo(
                TipoMensaje.DESACTIVAR_BUZON, nombreBroker, "");
        detener();
    }

    /**
     * Encola un mensaje administrativo recibido para ser procesado de forma asíncrona.
     * @param mensaje mensaje completo de tipo administrativo.
     * @throws IllegalStateException si el hilo es interrumpido al encolar el mensaje.
     */
    @Override
    public void procesar(IMensajeCompleto mensaje) {
        if (mensaje == null) {
            return;
        }
        try {
            administrativos.agregar(mensaje);
        } catch (InterruptedException ex) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException(
                    "Se interrumpió la cola administrativa", ex);
        }
    }

    /**
     * Ciclo continuo que extrae mensajes de la cola administrativa y delega su interpretación.
     */
    private void procesarCola() {
        while (activo) {
            try {
                IMensajeCompleto mensaje = administrativos.tomar(500);
                if (mensaje != null) {
                    procesarMensaje(mensaje);
                }
            } catch (InterruptedException ex) {
                Thread.currentThread().interrupt();
                break;
            } catch (RuntimeException ex) {
                System.err.println(
                        "GestorDirectorio: " + ex.getMessage());
            }
        }
    }

    /**
     * Aplica las actualizaciones de directorio o maneja los eventos de control enviados por el Broker.
     * @param mensaje mensaje administrativo recibido.
     */
    private void procesarMensaje(IMensajeCompleto mensaje) {
        if (!nombreBroker.equals(mensaje.getRemitente())) {
            return;
        }

        switch (mensaje.getTipo()) {
            case DIRECTORIO_COMPLETO:
                directorio.reemplazar(leerDirectorio(mensaje.getContenido()));
                break;

            case CLIENTE_CONECTADO:
                String[] alta = mensaje.getContenido().split("\\|", -1);
                if (alta.length != 3) {
                    throw new IllegalArgumentException(
                            "Notificación de conexión inválida");
                }
                directorio.registrar(
                        alta[0],
                        new DireccionFisica(
                                alta[1], Integer.parseInt(alta[2])));
                break;

            case CLIENTE_DESCONECTADO:
                directorio.eliminar(mensaje.getContenido());
                break;

            case REGISTRO_RECHAZADO:
                System.err.println(
                        "Registro rechazado por el Broker: "
                        + mensaje.getContenido());
                break;

            default:
                break;
        }
    }

    /**
     * Parsea el contenido textual de un mensaje TipoMensaje#DIRECTORIO_COMPLETO
     * con formato nombre|ip|puerto por línea en un mapa de direcciones físicas.
     * @param contenido carga útil con el listado completo de clientes conectados.
     * @return mapa ordenado de nombres de buzón hacia sus direcciones físicas.
     * @throws IllegalArgumentException si algún registro tiene formato inválido o nombres duplicados.
     */
    private Map<String, DireccionFisica> leerDirectorio(String contenido) {
        Map<String, DireccionFisica> resultado = new LinkedHashMap<>();
        if (contenido == null || contenido.isEmpty()) {
            return resultado;
        }

        for (String linea : contenido.split("\\n", -1)) {
            String[] campos = linea.split("\\|", -1);
            if (campos.length != 3) {
                throw new IllegalArgumentException(
                        "Registro de directorio inválido");
            }
            String nombre = campos[0];
            String ip = campos[1];
            int puerto = Integer.parseInt(campos[2]);
            if (nombre.isBlank() || ip.isBlank()
                    || puerto < 1 || puerto > 65535) {
                throw new IllegalArgumentException(
                        "Datos de directorio inválidos");
            }
            if (resultado.put(nombre,
                    new DireccionFisica(ip, puerto)) != null) {
                throw new IllegalArgumentException(
                        "Nombre duplicado en el directorio");
            }
        }
        return resultado;
    }

    /**
     * Envía cada 3 segundos una señal TipoMensaje#ALIVE al Broker
     * para confirmar que el nodo local sigue activo.
     */
    private void enviarLatidos() {
        while (activo) {
            try {
                Thread.sleep(3000);
                if (!activo) {
                    break;
                }
                mensajeria.enviarAdministrativo(
                        TipoMensaje.ALIVE, nombreBroker, "");
            } catch (InterruptedException ex) {
                Thread.currentThread().interrupt();
                break;
            } catch (RuntimeException ex) {
                System.err.println(
                        "No se pudo enviar ALIVE: " + ex.getMessage());
            }
        }
    }
}
