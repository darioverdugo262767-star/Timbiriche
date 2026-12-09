package modelo;

/**
 * Arista entre nodos vecinos. Existe desde el inicio; se ocupa al jugar.
 */
public final class Linea {

    /*
    Nodo extremo inicial de la línea.
    */
    private final NodoArbolTablero nodoInicio;
    
    /*
    Nodo extremo final de la línea.
    */
    private final NodoArbolTablero nodoFin;
    
    /*
    Indica si la línea ya fue trazada por algún jugador durante la partida.
    */
    private boolean ocupada;
    
    /*
    Jugador que reclamó la línea al trazarla.
    */
    private Jugador dueno;

    /**
     * Crea una nueva línea conectando dos nodos adyacentes del tablero.
     * @param nodoInicio Nodo extremo inicial.
     * @param nodoFin Nodo extremo final.
     */
    public Linea(NodoArbolTablero nodoInicio, NodoArbolTablero nodoFin) {
        if (nodoInicio == null || nodoFin == null || !nodoInicio.esAdyacente(nodoFin)) {
            throw new IllegalArgumentException("Los extremos deben ser nodos adyacentes");
        }
        this.nodoInicio = nodoInicio;
        this.nodoFin = nodoFin;
    }

    /**
     * Obtiene el nodo inicial de la línea.
     * @return 
     */
    public NodoArbolTablero getNodoInicio() {
        return nodoInicio;
    }

    /**
     * Obtiene el nodo final de la línea.
     * @return 
     */
    public NodoArbolTablero getNodoFin() {
        return nodoFin;
    }

    /**
     * Obtiene la coordenada horizontal del nodo inicial.
     * @return coordenada horizontal del nodo inicial.
     */
    public int getX1() {
        return nodoInicio.getX();
    }

    /**
     * Obtiene la coordenada vertical del nodo inicial.
     * @return coordenada vertical del nodo inicial.
     */
    public int getY1() {
        return nodoInicio.getY();
    }

    /**
     * Obtiene la coordenada horizonatal del nodo final.
     * @return coordenada horizontal del nodo final.
     */
    public int getX2() {
        return nodoFin.getX();
    }

    /**
     * Obtiene la coordenada vertical del nodo final.
     * @return coordenada vertical del nodo final.
     */
    public int getY2() {
        return nodoFin.getY();
    }

    /**
     * Verifica si la línea ya fue trazada.
     * @return dueño de la linea.
     */
    public boolean estaOcupada() {
        return ocupada;
    }

    /**
     * Devuelve el jugador que trazó esta línea.
     * @return jugador que trazó esta línea.
     */
    public Jugador getDueno() {
        return dueno;
    }

    /**
     * Jugador que ocupa la línea
     * @return jugador que trazó esta línea.
     */
    public Jugador getJugador() {
        return dueno;
    }
    
    /**
     * Marca la línea como ocupada asignándola al jugador indicado.
     * @param jugador jugador que realiza el trazo.
     * @return si la linea esta ocupada.
     */
    public boolean setOcupada(Jugador jugador) {
        if (ocupada || jugador == null) {
            return false;
        }
        dueno = jugador;
        ocupada = true;
        return true;
    }
}
