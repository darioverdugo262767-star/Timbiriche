package modelo;

/**
 * Clase DTO que representa una jugada y que implementa IJugada 
 * para encapsular la infromacion de una jugada.
 * @author Dario
 */
public class JugadaDTO implements IJugada{
    
    /*
    Nombre del jugador que originó la jugada.
    */
    private String jugador;
    
    /*
    Coordenada horizontal del punto inicial.
    */
    private int x1;
    
    /*
    Coordenada vertical del punto inicial.
    */
    private int y1;
    
    /*
    Coordenada horizontal del punto final.
    */
    private Integer x2;
    
    /*
    Coordenada vertical del punto final.
    */
    private Integer y2;

    /**
     * Contructor de la clase donde crea una jugada.
     * @param jugador Nombre del jugador que originó la jugada.
     * @param x1 Coordenada horizontal del punto inicial.
     * @param y1 Coordenada vertical del punto inicial.
     * @param x2 Coordenada horizontal del punto final.
     * @param y2 Coordenada vertical del punto final.
     */
    public JugadaDTO(String jugador, int x1, int y1, Integer x2, Integer y2) {
        this.jugador = jugador;
        this.x1 = x1;
        this.y1 = y1;
        this.x2 = x2;
        this.y2 = y2;
    }

    /**
     * Obtiene el nombre del jugador que originó la jugada.
     * @return el nombre del jugador que originó la jugada.
     */
    @Override
    public String getJugador() {
        return jugador;
    }

    /**
     * Obtiene la coordenada horizontal del punto inicial.
     * @return coordenada horizontal del punto inicial.
     */
    @Override
    public int getX1() {
        return x1;
    }

    /**
     * Obtiene la coordenada vertical del punto inicial.
     * @return la coordenada vertical del punto inicial.
     */
    @Override
    public int getY1() {
        return y1;
    }

    /**
     * Obtiene la coordenada horizontal del punto final.
     * @return coordenada horizontal del punto final.
     */
    @Override
    public Integer getX2() {
        return x2;
    }

    /**
     * Obtiene la coordenada vertical del punto final.
     * @return coordenada vertical del punto final.
     */
    @Override
    public Integer getY2() {
        return y2;
    }

    /**
     * Indica si la jugada realiza una linea, es la seleccion del 
     * primer punto o es una seleccion arrepentida.
     * @return si la jugada completo linea.
     */
    @Override
    public boolean esCompleta() {
        return x2 != null && y2 != null;
    }
}
