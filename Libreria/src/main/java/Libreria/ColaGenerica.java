package Libreria;

import java.util.concurrent.BlockingQueue;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.TimeUnit;

/**
 * Cola generica segura para hilos.
 * @author Dario
 */
public class ColaGenerica<T> {
    private final BlockingQueue<T> cola = new LinkedBlockingQueue<>();

    /**
     * Agrega un elemento a la cola.
     * @param dato Elemento a ingresar a la cola.
     * @throws InterruptedException Si el hilo fue interrupido durante la operacion.
     */
    public void agregar(T dato) throws InterruptedException {
        cola.put(dato);
    }

    /**
     * Extrae el primer elemento de la cola.
     * @param milisegundos Tiempo maximo de espera para tomar.
     * @return Elemento al frente de la cola.
     * @throws InterruptedException Si el hilo fue interrupido durante la operacion.
     */
    public T tomar(long milisegundos) throws InterruptedException {
        return cola.poll(milisegundos, TimeUnit.MILLISECONDS);
    }
}
