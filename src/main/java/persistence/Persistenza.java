package persistence;

import model.Archivio;

public interface Persistenza {

    public void salva(Archivio archivio);

    public Archivio carica();
}
