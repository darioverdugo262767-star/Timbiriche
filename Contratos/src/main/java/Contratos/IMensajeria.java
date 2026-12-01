package Contratos;

import java.io.IOException;

/**
 *
 * @author Dario
 */
public interface IMensajeria extends AutoCloseable {

    public void iniciar();
    
    public IMensajePublico crearMensaje(String destinatario, String contenido);

    void enviar(IMensajePublico mensaje);

    @Override
    void close() throws IOException;
}
