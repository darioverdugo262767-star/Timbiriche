package Contratos;

/**
 * Encapsula los datos recibidos de una conexión TCP junto con su origen.
 * @author Dario
 */
public class DatosRecibidosTCP {
    
    /*
    Identificador único de la conexión TCP.
    */
    private final String idConexion;
    
    /*
    Dirección IP del host remoto.
    */
    private final String ipRemota;
    
    /*
    Puerto del host remoto.
    */
    private final int puertoRemoto;
    
    /*
    Arreglo de bytes recibidos desde el socket.
    */
    private final byte[] datos;

    /**
     * Construye el objeto con la información de la trama TCP recibida.
     * @param idConexion identificador de la conexión.
     * @param ipRemota dirección IP de origen.
     * @param puertoRemoto puerto de origen.
     * @param datos bytes recibidos.
     */
    public DatosRecibidosTCP(String idConexion, String ipRemota, int puertoRemoto, byte[] datos) {
        this.idConexion = idConexion;
        this.ipRemota = ipRemota;
        this.puertoRemoto = puertoRemoto;
        this.datos = datos;
    }

    /**
     * Obtiene el identificador de la conexión.
     * @return identificador de conexión.
     */
    public String getIdConexion() {
        return idConexion; 
    }
    
    /**
     * Obtiene la dirección IP remota.
     * @return IP del emisor.
     */
    public String getIpRemota() {
        return ipRemota; 
    }
    
    /**
     * Obtiene el puerto remoto.
     * @return puerto del emisor.
     */
    public int getPuertoRemoto() {
        return puertoRemoto; 
    }
    
    /**
     * Obtiene los bytes recibidos.
     * @return arreglo de datos.
     */
    public byte[] getDatos() {
        return datos; 
    }
    
}
