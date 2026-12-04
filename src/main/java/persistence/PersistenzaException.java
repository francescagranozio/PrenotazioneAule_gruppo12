package persistence;

public class PersistenzaException extends Exception {

    public PersistenzaException(String messaggio, Throwable causa) {
        super(messaggio, causa);
    }
}
