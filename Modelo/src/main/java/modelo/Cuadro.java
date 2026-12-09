package modelo;

/**
 * Una casilla se completa cuando sus cuatro lados estan ocupados.
 */
public final class Cuadro {

    /*
    Cordenada horizontal del cuadro dentro de la cuadricula.
    */
    private final int x;
    
    /*
    Cordenada vertical del cuadro dentro de la cuadricula.
    */
    private final int y;
    
    /*
    Limite superior del cuadro.
    */
    private final Linea lineaArriba;
    
    /*
    Limite inferior del cuadro.
    */
    private final Linea lineaAbajo;
    
    /*
    Limite derecho del cuadro.
    */
    private final Linea lineaDerecha;
    
    /*
    Limite izquierdo del cuadro.
    */
    private final Linea lineaIzquierda;
    
    /*
    Jugador que cerro el cuadro.
    */
    private Jugador dueno;

    /**
     * Crea un nuevo cuadro.
     * @param x coordenada horizontal del cuadro.
     * @param y coordenada vertical del cuadro.
     * @param arriba    línea superior del cuadro.
     * @param abajo     línea inferior del cuadro.
     * @param derecha   línea derecha del cuadro.
     * @param izquierda línea izquierda del cuadro.
     */
    public Cuadro(int x, int y, Linea arriba, Linea abajo,
            Linea derecha, Linea izquierda) {
        if (arriba == null || abajo == null || derecha == null || izquierda == null) {
            throw new IllegalArgumentException("El cuadro requiere cuatro lineas");
        }
        this.x = x;
        this.y = y;
        lineaArriba = arriba;
        lineaAbajo = abajo;
        lineaDerecha = derecha;
        lineaIzquierda = izquierda;
    }

    /**
     * Obtiene la coordenada horizontal del cuadro.
     * @return coordenada X
     */
    public int getX() {
        return x;
    }

    /**
     * Obtiene la coordenada vertical del cuadro.
     * @return coordenada Y
     */
    public int getY() {
        return y;
    }

    /**
     * Obtiene la línea superior que delimita el cuadro.
     * @return instancia de Linea superior.
     */
    public Linea getLineaArriba() {
        return lineaArriba;
    }

    /**
     * Obtiene la línea inferior que delimita el cuadro.
     * @return instancia de Linea inferior.
     */
    public Linea getLineaAbajo() {
        return lineaAbajo;
    }

    /**
     * Obtiene la línea derecha que delimita el cuadro.
     * @return instancia de Linea derecha.
     */
    public Linea getLineaDerecha() {
        return lineaDerecha;
    }

    /**
     * Obtiene la línea izquierda que delimita el cuadro.
     * @return instancia de Linea izquierda.
     */
    public Linea getLineaIzquierda() {
        return lineaIzquierda;
    }

    /**
     * Devuelve el jugador dueño del cuadro.
     * @return Jugador dueño.
     */
    public Jugador getDueno() {
        return dueno;
    }

    /**
     * Indica si el cuadro ya tiene dueño.
     * @return si el cuadro ya tiene dueño.
     */
    public boolean tieneDueno() {
        return dueno != null;
    }

    /**
     * Verifica si el cuadro esta completo.
     * @return si el cuadro esta completo.
     */
    public boolean estaCompleto() {
        return lineaArriba.estaOcupada() && lineaAbajo.estaOcupada()
                && lineaDerecha.estaOcupada() && lineaIzquierda.estaOcupada();
    }

    /**
     * Asigna a un jugador como dueño de un cuadro.
     * @param jugador jugador a asignar dueño.
     * @return si el jugador es nulo, ya tenía dueño o faltan lados por trazar.
     */
    public boolean setDueno(Jugador jugador) {
        if (jugador == null || tieneDueno() || !estaCompleto()) {
            return false;
        }
        dueno = jugador;
        return true;
    }
}
