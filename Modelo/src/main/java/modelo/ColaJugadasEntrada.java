package modelo;

import Libreria.ColaGenerica;
import java.util.ArrayList;
import java.util.List;

/**
 *
 * @author Dario
 */
public class ColaJugadasEntrada extends ColaGenerica<IJugada> {
    private final List<ObservadorCola> observadores = new ArrayList<>();

    public void agregarObservador(ObservadorCola obs) {
        if (obs != null && !observadores.contains(obs)) {
            observadores.add(obs);
        }
    }

    @Override
    public void agregar(IJugada dato) throws InterruptedException {
        super.agregar(dato);
        notificarObservadores();
    }

    public void encolar(IJugada jugada) {
        try {
            agregar(jugada);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    public IJugada desencolar() {
        try {
            return tomar(0);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            return null;
        }
    }

    private void notificarObservadores() {
        for (ObservadorCola obs : observadores) {
            obs.jugadaAgregada();
        }
    }
}
