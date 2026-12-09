package modelo;

/**
 * Interfaz que define los datos para alguna accion o 
 * jugada dentro de la partida.
 * @author Dario
 */
public interface IJugada {
    
    /*
    Obtiene el nombre del jugador que originó la jugada.
    */
    String getJugador();
    
    /*
    Obtiene la coordenada horizontal del punto inicial.
    */
    int getX1();
    
    /*
    Obtiene la coordenada vertical del punto inicial.
    */
    int getY1();
    
    /*
    Obtiene la coordenada horizontal del punto final.
    */
    Integer getX2();
    
    /*
    Obtiene la coordenada vertical del punto final.
    */
    Integer getY2();
    
    /*
    Indica si la jugada realiza una linea, es la seleccion del 
    primer punto o es una seleccion arrepentida.
    */
    boolean esCompleta();
}
