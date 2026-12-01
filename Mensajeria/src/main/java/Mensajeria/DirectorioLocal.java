package Mensajeria;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;

/**
 * Directorio local de nombres lógicos y sus direcciones físicas.
 */
public class DirectorioLocal {

    private Map<String, DireccionFisica> direcciones = new LinkedHashMap<>();

    public synchronized void registrar(String nombre, DireccionFisica direccion) {

        if (nombre.isBlank() || nombre.contains("|")
                || nombre.contains("\n") || nombre.contains("\r")) {
            throw new IllegalArgumentException("Nombre lógico inválido");
        }
        direcciones.put(nombre, direccion);
    }

    public synchronized DireccionFisica buscar(String nombre) {
        return direcciones.get(nombre);
    }

    public synchronized void eliminar(String nombre) {
        direcciones.remove(nombre);
    }

    public synchronized void reemplazar(Map<String, DireccionFisica> mapa) {

        direcciones = new LinkedHashMap<>(mapa);
    }

    synchronized Map<String, DireccionFisica> listar() {
        return Collections.unmodifiableMap(new LinkedHashMap<>(direcciones));
    }
}
