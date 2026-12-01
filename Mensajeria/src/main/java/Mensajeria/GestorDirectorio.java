package Mensajeria;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;

/**
 * Gestiona el directorio local del cliente y los mensajes administrativos
 * recibidos desde el Broker.
 */
public class GestorDirectorio implements IAdministrativo {

    private final FachadaMensajeria mensajeria;
    private final ColaEntrada administrativos;
    private final DirectorioLocal directorio;
    private final String nombreBroker;
    private final DireccionFisica direccionBroker;

    private final Thread hiloProcesamiento;
    private final Thread hiloAlive;
    private volatile boolean activo;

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

    public synchronized void iniciar() {
        if (activo) {
            return;
        }
        activo = true;
        hiloProcesamiento.start();
        hiloAlive.start();
        registrarConBroker();
    }

    public void detener() {
        activo = false;
        hiloProcesamiento.interrupt();
        hiloAlive.interrupt();
    }

    public void registrarConBroker() {
        mensajeria.enviarAdministrativo(
                TipoMensaje.REGISTRAR_BUZON, nombreBroker, "");
    }

    public void solicitarBaja() {
        mensajeria.enviarAdministrativo(
                TipoMensaje.DESACTIVAR_BUZON, nombreBroker, "");
        detener();
    }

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
