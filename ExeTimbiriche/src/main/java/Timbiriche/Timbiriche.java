package Timbiriche;

import Mensajeria.Broker;
import Mensajeria.DireccionFisica;
import Mensajeria.DirectorioLocal;
import Mensajeria.FabricaMensajes;
import Mensajeria.FachadaMensajeria;
import directorioP2P.ServicioDirectorioP2P;
import ensamblador.Ensamblador;
import java.util.Scanner;
import tcpip.TransporteTCP;

/**
 * Punto de entrada de la aplicacion, contiene un menu 
 * para poder ejecutar cualquiera de los tres sistemas.
 * Mensajeria / Broker
 * Server P2P
 * Cliente
 * @author Dario
 */
public class Timbiriche {
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);

        System.out.println("=========================================");
        System.out.println("               TIMBIRICHE                ");
        System.out.println("=========================================");
        System.out.println("1. Iniciar Server (Mensajeria / Broker)");
        System.out.println("2. Iniciar Server P2P (DirectorioP2P)");
        System.out.println("3. Iniciar Cliente");
        System.out.print("Selecciona una opcion: ");

        int opcion;
        try {
            opcion = Integer.parseInt(scanner.nextLine().trim());
        } catch (NumberFormatException e) {
            System.out.println("Opcion invalida.");
            return;
        }

        switch (opcion) {
            case 1 -> iniciarServer(scanner);
            case 2 -> iniciarServerP2P(scanner);
            case 3 -> iniciarCliente();
            default -> System.out.println("Opcion no reconocida.");
        }
    }

    /**
     * Solicita la ip y puero para iniciar el server de mensajeria / broker.
     * @param scanner entrada.
     */
    private static void iniciarServer(Scanner scanner) {
        System.out.print("IP local para el Broker [Enter = 0.0.0.0]: ");
        String ip = scanner.nextLine().trim();
        if (ip.isEmpty()) {
            ip = "0.0.0.0";
        }

        System.out.print("Puerto para el Broker [Enter = 5000]: ");
        String puertoTexto = scanner.nextLine().trim();
        int puerto = puertoTexto.isEmpty() ? 5000 : Integer.parseInt(puertoTexto);

        try {
            String nombreBroker = "BROKER";
            TransporteTCP transporte = new TransporteTCP();
            DirectorioLocal directorio = new DirectorioLocal();
            DireccionFisica direccionLocal = new DireccionFisica(ip, puerto);
            FabricaMensajes fabrica = new FabricaMensajes(nombreBroker, direccionLocal);

            FachadaMensajeria mensajeria = new FachadaMensajeria(nombreBroker, transporte, fabrica, directorio);
            Broker broker = new Broker(mensajeria, directorio);

            mensajeria.configurarDestinatarios(null, broker);
            mensajeria.iniciar();
            broker.iniciar();

            System.out.println("[SERVER MENSAJERIA] Broker escuchando en " + ip + ":" + puerto);
            System.out.println("[SERVER MENSAJERIA] Escribe 'salir' para detener.");

            while (!scanner.nextLine().trim().equalsIgnoreCase("salir")) {
            }

            broker.detener();
            mensajeria.close();
        } catch (Exception e) {
            System.err.println("[SERVER MENSAJERIA] Error: " + e.getMessage());
        }
    }

    /**
     * Solicita la ip y puero para iniciar el server P2P.
     * @param scanner entrada.
     */
    private static void iniciarServerP2P(Scanner scanner) {
        System.out.print("IP local para el Server P2P [Enter = 0.0.0.0]: ");
        String ip = scanner.nextLine().trim();
        if (ip.isEmpty()) {
            ip = "0.0.0.0";
        }

        System.out.print("Puerto para el Server P2P (DirectorioP2P) [Enter = 6000]: ");
        String puertoTexto = scanner.nextLine().trim();
        int puerto = puertoTexto.isEmpty() ? 6000 : Integer.parseInt(puertoTexto);

        try {
            ServicioDirectorioP2P servicio = new ServicioDirectorioP2P(ip, puerto);
            servicio.iniciar();

            System.out.println("[SERVER P2P] ServicioDirectorioP2P escuchando en " + ip + ":" + servicio.getPuerto());
            System.out.println("[SERVER P2P] Escribe 'salir' para detener.");

            while (!scanner.nextLine().trim().equalsIgnoreCase("salir")) {
            }

            servicio.detener();
        } catch (Exception e) {
            System.err.println("[SERVER P2P] Error: " + e.getMessage());
        }
    }

    /**
     * Inicia el flujo de para iniciar un cliente del juego.
     */
    private static void iniciarCliente() {
        Ensamblador ensamblador = new Ensamblador();
        ensamblador.ensamblar();
    }
}
