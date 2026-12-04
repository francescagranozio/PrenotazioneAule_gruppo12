package persistence;

import model.Archivio;

public class PersistenzaSuFile implements Persistenza {

    private String percorsoFile;

    public PersistenzaSuFile(String percorsoFile) {
    }

    @Override
    public void salva(Archivio archivio) {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    @Override
    public Archivio carica() {
        throw new UnsupportedOperationException("Not supported yet.");
    }
}
