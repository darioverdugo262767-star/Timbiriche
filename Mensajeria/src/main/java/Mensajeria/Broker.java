package Mensajeria;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * Broker del directorio. Recibe mensajes administrativos a través de
 * IAdministrativo y mantiene la disponibilidad de los clientes mediante Alive.
 */
public class Broker implements IAdministrativo {

    private final FachadaMensajeria mensajeria;
    private final DirectorioLocal directorio;
    private final Alive alive;

    private final Thread hiloVigilancia;
    private volatile boolean activo;
    private final long intervaloRevisionMs;

    public Broker(FachadaMensajeria mensajeria, DirectorioLocal directorio) {
        this(mensajeria, directorio, new Alive(10000), 1000);
    }

    public Broker(FachadaMensajeria mensajeria, DirectorioLocal directorio,
            Alive alive, long intervaloRevisionMs) {
        this.mensajeria = mensajeria;
        this.directorio = directorio;
        this.alive = alive;
        if (intervaloRevisionMs <= 0) {
            throw new IllegalArgumentException(
                    "El intervalo de revisión debe ser positivo");
        }
        this.intervaloRevisionMs = intervaloRevisionMs;
        hiloVigilancia = new Thread(this::vigilarClientes,
                "mensajeria-broker-alive");
        hiloVigilancia.setDaemon(true);
    }

    public synchronized void iniciar() {
        if (activo) {
            return;
        }
        directorio.registrar(
                mensajeria.getNombre(), mensajeria.getDireccionLocal());
        activo = true;
        hiloVigilancia.start();
    }

    public void detener() {
        activo = false;
        hiloVigilancia.interrupt();
    }

    @Override
    public void procesar(IMensajeCompleto mensaje) {
        if (mensaje == null) {
            return;
        }

        switch (mensaje.getTipo()) {
            case REGISTRAR_BUZON:
                try {
                    registrarCliente(mensaje);
                } catch (IllegalArgumentException ex) {
                    mensajeria.responderRegistro(mensaje, ex.getMessage());
                }
                break;

            case DESACTIVAR_BUZON:
                DireccionFisica registrada
                        = directorio.buscar(mensaje.getRemitente());
                if (coincide(registrada, mensaje)) {
                    eliminarCliente(mensaje.getRemitente());
                }
                break;

            case ALIVE:
                registrada = directorio.buscar(mensaje.getRemitente());
                if (coincide(registrada, mensaje)) {
                    alive.registrarAlive(mensaje.getRemitente());
                }
                break;

            default:
                break;
        }
    }

    private synchronized void registrarCliente(IMensajeCompleto mensaje) {
        String nombre = mensaje.getRemitente();
        validarNombre(nombre);

        DireccionFisica direccionNueva = new DireccionFisica(
                mensaje.getIpRemitente(), mensaje.getPuertoRemitente());

        if (nombre.equals(mensajeria.getNombre())) {
            throw new IllegalArgumentException(
                    "El nombre del broker está reservado");
        }

        DireccionFisica anterior = directorio.buscar(nombre);
        if (anterior != null) {
            if (!mismaDireccion(anterior, direccionNueva)) {
                throw new IllegalArgumentException(
                        "Nombre lógico ya registrado: " + nombre);
            }
            alive.registrarJugador(nombre);
            enviarDirectorio(nombre);
            return;
        }

        directorio.registrar(nombre, direccionNueva);
        alive.registrarJugador(nombre);
        enviarDirectorio(nombre);
        notificarConexion(nombre);
    }

    private synchronized void eliminarCliente(String nombre) {
        if (nombre.equals(mensajeria.getNombre())
                || directorio.buscar(nombre) == null) {
            return;
        }

        directorio.eliminar(nombre);
        alive.quitarJugador(nombre);
        notificarDesconexion(nombre);
    }

    private void enviarDirectorio(String destinatario) {
        StringBuilder contenido = new StringBuilder();

        for (Map.Entry<String, DireccionFisica> registro
                : directorio.listar().entrySet()) {
            if (contenido.length() > 0) {
                contenido.append('\n');
            }
            contenido.append(registro.getKey()).append('|')
                    .append(registro.getValue().getIp()).append('|')
                    .append(registro.getValue().getPuerto());
        }

        mensajeria.enviarAdministrativo(
                TipoMensaje.DIRECTORIO_COMPLETO,
                destinatario,
                contenido.toString());
    }

    private void notificarConexion(String nombre) {
        DireccionFisica direccion = directorio.buscar(nombre);
        if (direccion == null) {
            return;
        }

        String contenido = nombre + "|"
                + direccion.getIp() + "|" + direccion.getPuerto();

        for (String cliente : new ArrayList<>(directorio.listar().keySet())) {
            if (!cliente.equals(nombre)
                    && !cliente.equals(mensajeria.getNombre())) {
                mensajeria.enviarAdministrativo(
                        TipoMensaje.CLIENTE_CONECTADO, cliente, contenido);
            }
        }
    }

    private void notificarDesconexion(String nombre) {
        for (String cliente : new ArrayList<>(directorio.listar().keySet())) {
            if (!cliente.equals(mensajeria.getNombre())) {
                mensajeria.enviarAdministrativo(
                        TipoMensaje.CLIENTE_DESCONECTADO, cliente, nombre);
            }
        }
    }

    private void vigilarClientes() {
        while (activo) {
            try {
                Thread.sleep(intervaloRevisionMs);
                List<String> inactivos = alive.obtenerInactivos();
                for (String nombre : inactivos) {
                    eliminarCliente(nombre);
                }
            } catch (InterruptedException ex) {
                Thread.currentThread().interrupt();
                break;
            } catch (RuntimeException ex) {
                System.err.println("Broker/Alive: " + ex.getMessage());
            }
        }
    }

    private static boolean coincide(
            DireccionFisica registrada, IMensajeCompleto mensaje) {
        return registrada != null
                && registrada.getIp().equals(mensaje.getIpRemitente())
                && registrada.getPuerto() == mensaje.getPuertoRemitente();
    }

    private static boolean mismaDireccion(
            DireccionFisica a, DireccionFisica b) {
        return a.getIp().equals(b.getIp())
                && a.getPuerto() == b.getPuerto();
    }

    private static void validarNombre(String nombre) {
        if (nombre == null || nombre.isBlank()
                || nombre.contains("|") || nombre.contains("\n")
                || nombre.contains("\r")) {
            throw new IllegalArgumentException("Nombre de cliente inválido");
        }
    }
}
