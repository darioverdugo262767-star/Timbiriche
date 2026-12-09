package modelo;

import Libreria.ColaGenerica;
import java.util.ArrayList;
import java.util.List;

/**
 * Cola que almacena jugadas provenientes del jugador local 
 * ademas noftifica a los observadores suscritos.
 * @author Dario
 */
public class ColaJugadasSalida extends ColaGenerica<IJugada>{
    
    /*
    Lista de observadores suscritos a la cola.
    */
    private final List<ObservadorCola> observadores = new ArrayList<>();

    /**
     * Registra un observador que sera notificada cuando llegue una jugada.
     * @param obs instancia de observadorCola.
     */
    public void agregarObservador(ObservadorCola obs) {
        if (obs != null && !observadores.contains(obs)) {
            observadores.add(obs);
        }
    }

    /**
     * Inserta una jugada en la cola y notifica a los observadores.
     * @param dato dato a insertar a la cola.
     * @throws InterruptedException Si el hilo fue interrupido en la ejecucion.
     */
    @Override
    public void agregar(IJugada dato) throws InterruptedException {
        super.agregar(dato);
        notificarObservadores();
    }

    /**
     * Encola una jugada, lo utiliza ControlPartida.
     * @param jugada Jugada a encolar.
     */
    public void encolar(IJugada jugada) {
        try {
            agregar(jugada);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    /**
     * Extrea un jugada.
     * @return la jugada.
     */
    public IJugada desencolar() {
        try {
            return tomar(0);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            return null;
        }
    }

    /**
     * Notifica a los observadores suscritos que se agrego una jugada.
     */
    private void notificarObservadores() {
        for (ObservadorCola obs : observadores) {
            obs.jugadaAgregada();
        }
    }
}
