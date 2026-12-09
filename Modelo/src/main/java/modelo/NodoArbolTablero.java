package modelo;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Punto del tablero. Forma parte de un arbol binario de busqueda ordenado por
 * posicion y, por separado, conoce sus vecinos geometricos del juego. Las
 * adyacencias NO son ramas del arbol (Timbiriche contiene ciclos).
 */
public final class NodoArbolTablero {

    /*
    Coordenada horizontal del nodo en la cuadrícula del tablero.
    */
    private final int x;
    
    /*
    Coordenada vertical del nodo en la cuadrícula del tablero.
    */
    private final int y;
    
    /*
    Hijo izquierdo dentro del árbol binario de búsqueda ordenado por posición.
    */
    private NodoArbolTablero izquierdo;
    
    /*
    Hijo derecho dentro del árbol binario de búsqueda ordenado por posición.
    */
    private NodoArbolTablero derecho;
    
    /*
    Lista de nodos vecinos ortogonales (arriba, abajo, izquierda, derecha)
    con los que puede trazarse una línea válida.
    */
    private final List<NodoArbolTablero> adyacentes = new ArrayList<>(4);

    /**
     * Crea un nuevo nodo del tablero en las coordenadas especificadas.
     * @param x coordenada horizontal (columna) del punto.
     * @param y coordenada vertical (fila) del punto.
     */
    public NodoArbolTablero(int x, int y) {
        this.x = x;
        this.y = y;
    }

    /**
     * Obtiene la coordenada horizontal del nodo.
     * @return coordenada X.
     */
    public int getX() {
        return x;
    }

    /**
     * Obtiene la coordenada vertical del nodo.
     * @return coordenada Y.
     */
    public int getY() {
        return y;
    }

    /**
     * Devuelve el subárbol izquierdo en la estructura de búsqueda del tablero.
     * @return nodo hijo izquierdo.
     */
    public NodoArbolTablero getIzquierdo() {
        return izquierdo;
    }

    /**
     * Devuelve el subárbol derecho en la estructura de búsqueda del tablero.
     * @return nodo hijo derecho.
     */
    public NodoArbolTablero getDerecho() {
        return derecho;
    }

    /**
     * Obtiene una vista inmutable de los nodos geométricamente adyacentes a este punto.
     * @return lista de vecinos.
     */
    public List<NodoArbolTablero> getAdyacentes() {
        return Collections.unmodifiableList(adyacentes);
    }

    /**
     * Asigna el hijo izquierdo de este nodo dentro del árbol binario de búsqueda.
     * @param izquierdo nodo que pasará a ser el hijo izquierdo.
     */
    void setIzquierdo(NodoArbolTablero izquierdo) {
        this.izquierdo = izquierdo;
    }

    /**
     * Asigna el hijo derecho de este nodo dentro del árbol binario de búsqueda.
     * @param derecho nodo que pasará a ser el hijo derecho.
     */
    void setDerecho(NodoArbolTablero derecho) {
        this.derecho = derecho;
    }

    /**
     * Registra un nodo vecino como adyacente geométrico si no es nulo, no es el mismo
     * nodo y aún no estaba en la lista.
     * @param vecino nodo vecino ortogonal a enlazar.
     */
    void agregarAdyacente(NodoArbolTablero vecino) {
        if (vecino != null && vecino != this && !adyacentes.contains(vecino)) {
            adyacentes.add(vecino);
        }
    }

    /**
     * Verifica si otro nodo es vecino adyacente directo de este punto.
     * @param otro nodo a comprobar
     * @return si es adyacente.
     */
    public boolean esAdyacente(NodoArbolTablero otro) {
        return adyacentes.contains(otro);
    }
}
