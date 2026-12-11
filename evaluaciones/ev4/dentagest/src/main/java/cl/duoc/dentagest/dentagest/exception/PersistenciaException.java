package cl.duoc.dentagest.dentagest.exception;

public class PersistenciaException extends Exception{
    public PersistenciaException(String message){
        super(message);
    }
    public PersistenciaException(String mensaje, Throwable causa){
        super(mensaje, causa);
    }
}
