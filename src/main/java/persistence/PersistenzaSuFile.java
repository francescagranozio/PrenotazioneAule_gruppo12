/**
 * @file PersistenzaSuFile.java
 * @brief Implementazione della persistenza su file.
 */
package persistence;

import java.io.BufferedInputStream;
import java.io.BufferedOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import model.Archivio;

/**
 * @brief Salva e carica l'archivio da un file.
 * 
 * Il formato del file è quello della serializzazione Java: l'archivio viene
 * scritto con writeObject() e riletto con readObject(). Con una sola chiamata
 * si salva l'intero grafo degli oggetti (aule, docenti, prenotazioni, serie),
 * per questo tutte le classi del package model implementano Serializable.
 *
 * Gli stream sono costruiti come catena di decoratori:
 * ObjectOutputStream(BufferedOutputStream(FileOutputStream)) in scrittura e
 * ObjectInputStream(BufferedInputStream(FileInputStream)) in lettura. Sono
 * aperti con try-with-resources, che li chiude anche in caso di eccezione.
 *
 * Per rispettare il requisito di integrità dell'archivio, il salvataggio scrive
 * prima su un file temporaneo. Il file dell'archivio viene sostituito soltanto
 * dopo il completamento corretto della scrittura, così un errore durante la scrittura
 * lascia intatta l'ultima versione salvata.
 */
public class PersistenzaSuFile implements Persistenza {
    
    /** Prefisso del file temporaneo usato durante il salvataggio. */
    private static final String PREFISSO_TEMPORANEO = "tmp-";

    /** Suffisso del file temporaneo usato durante il salvataggio. */
    private static final String SUFFISSO_TEMPORANEO = ".tmp";

    private static final String ERRORE_SALVATAGGIO = "Impossibile salvare l'archivio nel file ";
    private static final String ERRORE_CARICAMENTO = "Impossibile leggere l'archivio dal file ";
    private static final String ERRORE_CONTENUTO = "Il file non contiene un archivio valido: ";

    private final String percorsoFile;

    /**
     * @brief Crea una persistenza che usa il file indicato.
     *
     * @param[in] percorsoFile Percorso del file dell'archivio.
     *
     * @pre percorsoFile != null
     * @pre percorsoFile non è vuoto e non contiene soltanto spazi.
     *
     * @post La persistenza utilizza il percorso ricevuto per le successive
     * operazioni di salvataggio e caricamento.
     */
    public PersistenzaSuFile(String percorsoFile) {
        this.percorsoFile = percorsoFile;
    }

    /**
     * @brief Salva l'archivio nel file.
     *
     * L'archivio viene scritto in un file temporaneo creato nella stessa
     * cartella del file dell'archivio. Solo a scrittura completata il file
     * temporaneo sostituisce quello dell'archivio.
     * 
     * @param[in] archivio L'archivio da salvare.
     *
     * @throws PersistenzaException Se il salvataggio non va a buon fine, anche
     * durante la sostituzione del file dell'archivio. In questo caso, l'ultima
     * versione salvata correttamente, se presente, rimane invariata.
     *
     * @pre archivio != null
     *
     * @post Se il metodo termina normalmente, il file contiene i dati
     * dell'archivio ricevuto.
     */
    @Override
    public void salva(Archivio archivio) throws PersistenzaException {
        File file = new File(percorsoFile).getAbsoluteFile();
        File temporaneo = null;
        try {
            temporaneo = File.createTempFile(PREFISSO_TEMPORANEO + file.getName(), SUFFISSO_TEMPORANEO, file.getParentFile());
            scriviArchivio(archivio, temporaneo);
            sostituisci(temporaneo, file);
        } catch (IOException e) {
            eliminaSePresente(temporaneo);
            throw new PersistenzaException(ERRORE_SALVATAGGIO + percorsoFile, e);
        }
    }

    /**
     * @brief Carica l'archivio dal file.
     * 
     * readObject() restituisce un Object: prima del downcast ad Archivio si
     * verifica il tipo con instanceof.
     *
     * @return L'archivio letto dal file, oppure un archivio vuoto se il file
     * non esiste.
     *
     * @throws PersistenzaException Se il file esiste ma non può essere letto
     * oppure non contiene un archivio valido.
     *
     * @post Il file dell'archivio non viene modificato, anche in caso di errore
     * durante il caricamento.
     */
    @Override
    public Archivio carica() throws PersistenzaException {
        File file = new File(percorsoFile);
        if (!file.exists()) {
            return new Archivio();
        }
        try (ObjectInputStream ois = new ObjectInputStream(new BufferedInputStream(new FileInputStream(file)))) {
            Object letto = ois.readObject();
            if (!(letto instanceof Archivio)) {
                throw new PersistenzaException(ERRORE_CONTENUTO + percorsoFile);
            }
            return (Archivio) letto;
        } catch (IOException | ClassNotFoundException e) {
            throw new PersistenzaException(ERRORE_CARICAMENTO + percorsoFile, e);
        }
    }
    /**
     * @brief Scrive l'archivio serializzato nel file indicato.
     *
     * Il try-with-resources chiude lo stream più esterno: la chiusura si
     * propaga lungo la catena e svuota il buffer sul file (flush).
     *
     * @param[in] archivio L'archivio da scrivere.
     * @param[in] destinazione Il file in cui scrivere.
     *
     * @throws IOException Se la scrittura non va a buon fine.
     */
    private void scriviArchivio(Archivio archivio, File destinazione) throws IOException {
        try (ObjectOutputStream oos = new ObjectOutputStream(new BufferedOutputStream(new FileOutputStream(destinazione)))) {
            oos.writeObject(archivio);
        }
    }

    /**
     * @brief Sostituisce il file dell'archivio con il file temporaneo.
     *
     * Usa Files.move() del package java.nio.file, l'unica parte che esce dal
     * package java.io visto a lezione. Serve perché la sostituzione deve
     * avvenire in un solo passo: con java.io bisognerebbe prima cancellare il
     * vecchio file e poi rinominare il nuovo, e un errore tra le due
     * operazioni lascerebbe l'archivio senza alcun file salvato.
     *
     * Prova prima uno spostamento atomico; se il file system non lo supporta,
     * esegue uno spostamento ordinario con sostituzione.
     *
     * @param[in] temporaneo Il file temporaneo appena scritto.
     * @param[in] file Il file dell'archivio da sostituire.
     *
     * @throws IOException Se lo spostamento non va a buon fine.
     */
    private void sostituisci(File temporaneo, File file) throws IOException {
        try {
            Files.move(temporaneo.toPath(), file.toPath(), StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
        } catch (AtomicMoveNotSupportedException e) {
            Files.move(temporaneo.toPath(), file.toPath(), StandardCopyOption.REPLACE_EXISTING);
        }
    }

    /**
     * @brief Elimina il file temporaneo rimasto dopo un salvataggio non
     * riuscito.
     *
     * Non lancia eccezioni: l'errore rilevante per il chiamante è quello che
     * ha interrotto il salvataggio, già segnalato con PersistenzaException.
     * Se l'eliminazione non riesce, il file temporaneo resta sul disco, ma
     * l'archivio non è stato toccato.
     *
     * @param[in] temporaneo Il file da eliminare, oppure null se non è stato
     * creato.
     */
    private void eliminaSePresente(File temporaneo) {
        if (temporaneo != null) {
            temporaneo.delete();
        }
    }
}
