package persistence;

import model.Archivio;

public class PersistenzaSuFile implements Persistenza {

    private String percorsoFile;

    public PersistenzaSuFile(String percorsoFile) {
    }

    public void salva(Archivio archivio) {
    }

    public Archivio carica() {
        throw new UnsupportedOperationException("Not supported yet.");
    }
}
