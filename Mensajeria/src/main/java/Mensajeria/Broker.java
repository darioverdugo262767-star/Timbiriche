package Mensajeria;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * Broker del directorio. Recibe mensajes administrativos a través de
 * IAdministrativo y mantiene la disponibilidad de los clientes mediante Alive.
 */
public class Broker implements IAdministrativo {

    /*
    Fachada de mensajería utilizada por el Broker para enviar notificaciones administrativas.
    */
    private final FachadaMensajeria mensajeria;

    /*
    Directorio centralizado que almacena los nombres lógicos y direcciones físicas activas.
    */
    private final DirectorioLocal directorio;

    /*
    Componente encargado de rastrear los latidos (ALIVE) de cada cliente registrado.
    */
    private final Alive alive;

    /*
    Hilo dedicado a verificar periódicamente qué clientes han superado el tiempo de inactividad.
    */
    private final Thread hiloVigilancia;

    /*
    Bandera que controla el ciclo de ejecución del hilo de vigilancia.
    */
    private volatile boolean activo;

    /*
    Intervalo de tiempo en milisegundos entre cada revisión de inactividad de clientes.
    */
    private final long intervaloRevisionMs;

    /**
     * Construye el Broker con valores por defecto (10 segundos de tiempo máximo sin ALIVE
     * y revisiones cada 1 segundo).
     * @param mensajeria fachada de mensajería asociada al nodo Broker.
     * @param directorio directorio local donde se mantendrán los registros de clientes.
     */
    public Broker(FachadaMensajeria mensajeria, DirectorioLocal directorio) {
        this(mensajeria, directorio, new Alive(10000), 1000);
    }

    /**
     * Construye el Broker especificando una instancia personalizada de {@link Alive}
     * y el intervalo de vigilancia.
     * @param mensajeria fachada de mensajería asociada al nodo Broker.
     * @param directorio directorio local donde se mantendrán los registros de clientes.
     * @param alive gestor de tiempos de latido de clientes.
     * @param intervaloRevisionMs intervalo en milisegundos entre verificaciones de inactividad.
     * @throws IllegalArgumentException si {@code intervaloRevisionMs} no es positivo.
     */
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

    /**
     * Registra la dirección propia del Broker en el directorio e inicia el hilo
     * de vigilancia de latidos de clientes.
     */
    public synchronized void iniciar() {
        if (activo) {
            return;
        }
        directorio.registrar(
                mensajeria.getNombre(), mensajeria.getDireccionLocal());
        activo = true;
        hiloVigilancia.start();
    }

    /**
     * Detiene el hilo de vigilancia de inactividad e interrumpe su ejecución.
     */
    public void detener() {
        activo = false;
        hiloVigilancia.interrupt();
    }

    /**
     * Procesa los mensajes administrativos entrantes enviados por los clientes
     * (solicitudes de registro, bajas voluntarias o señales ALIVE).
     * @param mensaje mensaje completo recibido por el Broker.
     */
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

    /**
     * Valida y da de alta un nuevo cliente en el directorio, envía el directorio completo
     * al solicitante y notifica su conexión al resto de clientes activos.
     * @param mensaje mensaje de solicitud TipoMensaje#REGISTRAR_BUZON.
     * @throws IllegalArgumentException si el nombre es inválido, está reservado o ya está en uso por otra dirección.
     */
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

    /**
     * Elimina un cliente del directorio y del monitoreo ALIVE, y difunde su desconexión
     * a los demás clientes registrados.
     * @param nombre identificador lógico del cliente a remover.
     */
    private synchronized void eliminarCliente(String nombre) {
        if (nombre.equals(mensajeria.getNombre())
                || directorio.buscar(nombre) == null) {
            return;
        }

        directorio.eliminar(nombre);
        alive.quitarJugador(nombre);
        notificarDesconexion(nombre);
    }

    /**
     * Serializa todas las entradas actuales del directorio con formato {@code nombre|ip|puerto}
     * por línea y las envía mediante TipoMensaje#DIRECTORIO_COMPLETO al destinatario.
     * @param destinatario identificador lógico del cliente que recibirá el directorio.
     */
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

    /**
     * Difunde un mensaje TipoMensaje#CLIENTE_CONECTADO a todos los clientes activos
     * (excepto al recién conectado y al propio Broker).
     * @param nombre identificador lógico del cliente recién registrado.
     */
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

    /**
     * Difunde un mensaje TipoMensaje#CLIENTE_DESCONECTADO a todos los clientes restantes.
     * @param nombre identificador lógico del cliente desconectado.
     */
    private void notificarDesconexion(String nombre) {
        for (String cliente : new ArrayList<>(directorio.listar().keySet())) {
            if (!cliente.equals(mensajeria.getNombre())) {
                mensajeria.enviarAdministrativo(
                        TipoMensaje.CLIENTE_DESCONECTADO, cliente, nombre);
            }
        }
    }

    /**
     * Ciclo continuo que consulta periódicamente Alive#obtenerInactivos()
     * y da de baja a los clientes que dejaron de enviar latidos.
     */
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

    /**
     * Verifica que la dirección física de origen de un mensaje coincida con la registrada
     * en el directorio para ese remitente.
     * @param registrada dirección física almacenada en el directorio.
     * @param mensaje mensaje entrante a validar.
     * @return {@code true} si la IP y el puerto coinciden con el registro.
     */
    private static boolean coincide(
            DireccionFisica registrada, IMensajeCompleto mensaje) {
        return registrada != null
                && registrada.getIp().equals(mensaje.getIpRemitente())
                && registrada.getPuerto() == mensaje.getPuertoRemitente();
    }

    /**
     * Compara si dos instancias de DireccionFisica apuntan a la misma IP y puerto.
     * @param a primera dirección física.
     * @param b segunda dirección física.
     * @return {@code true} si ambas direcciones tienen idéntica IP y puerto.
     */
    private static boolean mismaDireccion(
            DireccionFisica a, DireccionFisica b) {
        return a.getIp().equals(b.getIp())
                && a.getPuerto() == b.getPuerto();
    }

    /**
     * Valida que el nombre lógico del cliente no sea nulo, vacío ni contenga caracteres
     * delimitadores reservados por el protocolo ({@code |}, {@code \n}, {@code \r}).
     * @param nombre identificador lógico a validar.
     * @throws IllegalArgumentException si el nombre incumple las reglas de formato.
     */
    private static void validarNombre(String nombre) {
        if (nombre == null || nombre.isBlank()
                || nombre.contains("|") || nombre.contains("\n")
                || nombre.contains("\r")) {
            throw new IllegalArgumentException("Nombre de cliente inválido");
        }
    }
}
