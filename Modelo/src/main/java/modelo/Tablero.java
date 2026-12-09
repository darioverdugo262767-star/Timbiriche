package modelo;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Tablero basado en un arbol binario de nodos.
 */
public final class Tablero {

    /*
    Cantidad de columnas de puntos del tablero.
    */
    private final int columnas;
    
    /*
    Cantidad de columnas de filas del tablero.
    */
    private final int filas;
    
    /*
    Nodo raíz del árbol binario.
    */
    private final NodoArbolTablero raiz;
    
    /*
    Lista ordenada de todas las líneas posibles entre nodos adyacentes.
    */
    private final List<Linea> lineas = new ArrayList<>();
    
    /*
    Lista de todos los cuadros que conforman la cuadrícula del tablero.
    */
    private final List<Cuadro> cuadros = new ArrayList<>();
    
    /*
    * Mapa de lineas con formado id - linea.    
    */
    private final Map<Long, Linea> lineasPorClave = new HashMap<>();

    /**
     * Construye un nuevo tablero.
     * @param columnas número de columnas de nodos.
     * @param filas número de filas de nodos
     */
    public Tablero(int columnas, int filas) {
        if (columnas < 2 || filas < 2) {
            throw new IllegalArgumentException("El tablero necesita al menos 2x2 puntos");
        }
        this.columnas = columnas;
        this.filas = filas;
        raiz = construirArbol(0, columnas * filas - 1);
        crearAdyacenciasYLineas();
        crearCuadros();
    }

    /**
     * Contruye un arbol binario.
     * @param inicio índice inicial del subrango.
     * @param fin índice final del subrango.
     * @return raíz del subárbol construido.
     */
    private NodoArbolTablero construirArbol(int inicio, int fin) {
        if (inicio > fin) {
            return null;
        }
        int medio = inicio + (fin - inicio) / 2;
        NodoArbolTablero nodo = new NodoArbolTablero(medio % columnas, medio / columnas);
        nodo.setIzquierdo(construirArbol(inicio, medio - 1));
        nodo.setDerecho(construirArbol(medio + 1, fin));
        return nodo;
    }

    /**
     * Busca mediante el arbol (sin acceder a ninguna matriz).
     * @param x coordenada horizontal del punto buscado
     * @param y coordenada vertical del punto buscado
     * @return Nodo buscado.
     */
    public NodoArbolTablero buscarNodo(int x, int y) {
        if (x < 0 || y < 0 || x >= columnas || y >= filas) {
            return null;
        }
        int clave = y * columnas + x;
        NodoArbolTablero actual = raiz;
        while (actual != null) {
            int actualClave = actual.getY() * columnas + actual.getX();
            if (clave == actualClave) {
                return actual;
            }
            actual = clave < actualClave ? actual.getIzquierdo() : actual.getDerecho();
        }
        return null;
    }

    /**
     * Recorre todos los nodos del tablero para enlazar sus vecinos adyacentes
     * horizontales y verticales e instanciar sus líneas correspondientes.
     */
    private void crearAdyacenciasYLineas() {
        for (NodoArbolTablero nodo : getNodos()) {
            int x = nodo.getX();
            int y = nodo.getY();
            if (x + 1 < columnas) {
                agregarConexion(nodo, buscarNodo(x + 1, y));
            }
            if (y + 1 < filas) {
                agregarConexion(nodo, buscarNodo(x, y + 1));
            }
        }
    }

    /**
     * Registra la adyacencia bidireccional entre dos nodos contiguos, crea la línea
     * que los une y la almacena en la lista y en el mapa de búsqueda rápida.
     * @param a primer nodo extremo.
     * @param b segundo nodo extremo.
     */
    private void agregarConexion(NodoArbolTablero a, NodoArbolTablero b) {
        a.agregarAdyacente(b);
        b.agregarAdyacente(a);
        Linea linea = new Linea(a, b);
        lineas.add(linea);
        lineasPorClave.put(claveArista(a, b), linea);
    }

    /**
     * Genera una clave única para identificar la arista entre dos nodos.
     * @param a primer nodo extremo.
     * @param b segundo nodo extremo.
     * @return identificador numérico único de la arista.
     */
    private long claveArista(NodoArbolTablero a, NodoArbolTablero b) {
        int n1 = a.getY() * columnas + a.getX();
        int n2 = b.getY() * columnas + b.getX();
        return ((long) Math.min(n1, n2) << 32) | (Math.max(n1, n2) & 0xffffffffL);
    }

    /**
     * Busca la línea que une dos puntos adyacentes del tablero.
     * @param x1 coordenada horizontal del punto inicial.
     * @param y1 coordenada vertical del punto inicial.
     * @param x2 coordenada horizontal del punto final.
     * @param y2 coordenada vertical del punto final.
     * @return línea encontrada o null si no existe.
     */
    public Linea buscarLinea(int x1, int y1, int x2, int y2) {
        NodoArbolTablero a = buscarNodo(x1, y1);
        NodoArbolTablero b = buscarNodo(x2, y2);
        if (a == null || b == null || !a.esAdyacente(b)) {
            return null;
        }
        return lineasPorClave.get(claveArista(a, b));
    }

    /**
     * Crea todos los cuadros del tablero asociando cada uno con sus cuatro líneas.
     */
    private void crearCuadros() {
        for (int y = 0; y < filas - 1; y++) {
            for (int x = 0; x < columnas - 1; x++) {
                cuadros.add(new Cuadro(x, y,
                        buscarLinea(x, y, x + 1, y),
                        buscarLinea(x, y + 1, x + 1, y + 1),
                        buscarLinea(x + 1, y, x + 1, y + 1),
                        buscarLinea(x, y, x, y + 1)));
            }
        }
    }

    /**
     * Busca un cuadro según su posición en la cuadrícula.
     * @param x coordenada horizontal del cuadro.
     * @param y coordenada vertical del cuadro.
     * @return cuadro encontrado o null si está fuera de rango.
     */
    private Cuadro buscarCuadro(int x, int y) {
        if (x < 0 || y < 0 || x >= columnas - 1 || y >= filas - 1) {
            return null;
        }
        return cuadros.get(y * (columnas - 1) + x);
    }

    /**
     * Ocupa la línea entre dos nodos adyacentes a nombre de un jugador.
     * @param x1 coordenada horizontal del punto inicial.
     * @param y1 coordenada vertical del punto inicial.
     * @param x2 coordenada horizontal del punto final.
     * @param y2 coordenada vertical del punto final.
     * @param jugador jugador que realiza la jugada.
     * @return línea ocupada o null si la jugada no es válida.
     */
    public Linea crearLinea(int x1, int y1, int x2, int y2, Jugador jugador) {
        Linea linea = buscarLinea(x1, y1, x2, y2);
        return linea != null && linea.setOcupada(jugador) ? linea : null;
    }

    /**
     * Cuenta solamente los cuadros nuevos creados por esta linea.
     * @param nueva línea recién trazada.
     * @return cantidad de cuadros completados con la jugada.
     */
    public int contarCuadrados(Linea nueva) {
        if (nueva == null || !nueva.estaOcupada()) {
            return 0;
        }
        int x = Math.min(nueva.getX1(), nueva.getX2());
        int y = Math.min(nueva.getY1(), nueva.getY2());
        int completados = 0;
        if (nueva.getY1() == nueva.getY2()) {  // horizontal: arriba y abajo
            completados += asignarSiCompleto(buscarCuadro(x, y - 1), nueva.getDueno());
            completados += asignarSiCompleto(buscarCuadro(x, y), nueva.getDueno());
        } else { // vertical: izquierda y derecha
            completados += asignarSiCompleto(buscarCuadro(x - 1, y), nueva.getDueno());
            completados += asignarSiCompleto(buscarCuadro(x, y), nueva.getDueno());
        }
        return completados;
    }

    /**
     * Asigna el cuadro al jugador si sus cuatro lados están ocupados.
     * @param cuadro cuadro a verificar.
     * @param jugador jugador que cerró la línea.
     * @return 1 si el cuadro se adjudicó, 0 en caso contrario.
     */
    private int asignarSiCompleto(Cuadro cuadro, Jugador jugador) {
        return cuadro != null && cuadro.setDueno(jugador) ? 1 : 0;
    }

    /**
     * Indica si aún quedan líneas libres en el tablero.
     * @return true si hay movimientos disponibles, false si el tablero está lleno.
     */
    public boolean hayMovimientosDisponibles() {
        for (Linea linea : lineas) {
            if (!linea.estaOcupada()) {
                return true;
            }
        }
        return false;
    }

    /**
     * Obtiene la cantidad de columnas de nodos del tablero.
     * @return número de columnas.
     */
    public int getColumnasNodos() {
        return columnas;
    }
    
    /**
     * Obtiene la cantidad de filas de nodos del tablero.
     * @return número de filas.
     */
    public int getFilasNodos() {
        return filas;
    }

    /**
     * Obtiene el nodo raíz del árbol binario del tablero.
     * @return nodo raíz.
     */
    public NodoArbolTablero getRaiz() {
        return raiz;
    }

    /**
     * Obtiene la lista inmutable de líneas del tablero.
     * @return lista de líneas.
     */
    public List<Linea> getLineas() {
        return Collections.unmodifiableList(lineas);
    }

    /**
     * Obtiene la lista inmutable de líneas del tablero.
     * @return lista de líneas.
     */
    public List<Cuadro> getCuadros() {
        return Collections.unmodifiableList(cuadros);
    }

    /**
     * Recorre el arbol in-order; los nodos NO se guardan en una cuadricula.
     * @return lista inmutable de nodos ordenados.
     */
    public List<NodoArbolTablero> getNodos() {
        List<NodoArbolTablero> resultado = new ArrayList<>(columnas * filas);
        recorrer(raiz, resultado);
        return Collections.unmodifiableList(resultado);
    }

    /**
     * Recorre el árbol binario en orden para recolectar sus nodos.
     * @param nodo nodo actual del recorrido.
     * @param resultado lista acumuladora de nodos.
     */
    private void recorrer(NodoArbolTablero nodo, List<NodoArbolTablero> resultado) {
        if (nodo == null) {
            return;
        }
        recorrer(nodo.getIzquierdo(), resultado);
        resultado.add(nodo);
        recorrer(nodo.getDerecho(), resultado);
    }
}
