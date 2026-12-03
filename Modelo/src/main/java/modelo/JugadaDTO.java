package modelo;

/**
 *
 * @author Dario
 */
public class JugadaDTO implements IJugada{
private String jugador;
    private int x1;
    private int y1;
    private Integer x2;
    private Integer y2;

    public JugadaDTO(String jugador, int x1, int y1, Integer x2, Integer y2) {
        this.jugador = jugador;
        this.x1 = x1;
        this.y1 = y1;
        this.x2 = x2;
        this.y2 = y2;
    }

    @Override
    public String getJugador() {
        return jugador;
    }

    @Override
    public int getX1() {
        return x1;
    }

    @Override
    public int getY1() {
        return y1;
    }

    @Override
    public Integer getX2() {
        return x2;
    }

    @Override
    public Integer getY2() {
        return y2;
    }

    @Override
    public boolean esCompleta() {
        return x2 != null && y2 != null;
    }
}
