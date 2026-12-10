package Mensajeria;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Directorio local de nombres lógicos y sus direcciones físicas.
 */
public class DirectorioLocal {

    /*
    Mapa ordenado que asocia cada nombre lógico de buzón con su dirección física.
    */
    private Map<String, DireccionFisica> direcciones = new LinkedHashMap<>();

    /**
     * Registra o actualiza la dirección física asociada a un identificador lógico.
     * @param nombre identificador lógico del buzón.
     * @param direccion dirección física (IP y puerto) del nodo.
     * @throws IllegalArgumentException si el nombre está en blanco o contiene caracteres delimitadores inválidos.
     */
    public synchronized void registrar(String nombre, DireccionFisica direccion) {

        if (nombre.isBlank() || nombre.contains("|")
                || nombre.contains("\n") || nombre.contains("\r")) {
            throw new IllegalArgumentException("Nombre lógico inválido");
        }
        direcciones.put(nombre, direccion);
    }

    /**
     * Busca la dirección física correspondiente a un identificador lógico.
     * @param nombre identificador lógico del buzón a consultar.
     * @return DireccionFisica asociada, o {@code null} si no está registrada.
     */
    public synchronized DireccionFisica buscar(String nombre) {
        return direcciones.get(nombre);
    }

    /**
     * Elimina la entrada correspondiente a un identificador lógico del directorio.
     * @param nombre identificador lógico del buzón a remover.
     */
    public synchronized void eliminar(String nombre) {
        direcciones.remove(nombre);
    }

    /**
     * Reemplaza por completo el contenido actual del directorio local con un nuevo mapa de registros.
     * @param mapa mapa con los nuevos pares de nombre lógico y dirección física.
     */
    public synchronized void reemplazar(Map<String, DireccionFisica> mapa) {

        direcciones = new LinkedHashMap<>(mapa);
    }

    /**
     * Devuelve una vista inmodificable con una copia de todos los registros actuales del directorio.
     * @return mapa inmodificable de nombres lógicos hacia direcciones físicas.
     */
    synchronized Map<String, DireccionFisica> listar() {
        return Collections.unmodifiableMap(new LinkedHashMap<>(direcciones));
    }
}
