package modelo;

/**
 *
 * @author Dario
 */
public interface IJugada {
    String getJugador();
    int getX1();
    int getY1();
    Integer getX2();
    Integer getY2();
    boolean esCompleta();
}
