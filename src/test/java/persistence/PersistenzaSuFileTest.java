package persistence;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.ObjectOutputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.time.LocalDate;
import java.time.LocalDateTime;
import model.*;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class PersistenzaSuFileTest {
    private File cartella;
    private File file;
    private PersistenzaSuFile persistenza;

    public PersistenzaSuFileTest() {

    }

    @BeforeEach
    public void setUp() throws IOException {
        // ogni test lavora in una cartella temporanea nuova, così i test non si influenzano tra loro
        cartella = Files.createTempDirectory("archivio-test").toFile();
        file = new File(cartella, "archivio.dat");
        persistenza = new PersistenzaSuFile(file.getPath());
    }

    @AfterEach
    public void tearDown() {
        // si cancellano i file creati dal test, compreso l'eventuale file temporaneo del salvataggio
        File[] contenuto = cartella.listFiles();
        if (contenuto != null) {
            for (File f : contenuto) {
                f.delete();
            }
        }
        cartella.delete();
    }

    @Test
    public void testCaricaFileInesistente() throws PersistenzaException {
        // se non esiste nessun salvataggio --> archivio vuoto, non null
        Archivio caricato = persistenza.carica();
        assertNotNull(caricato);
        assertTrue(caricato.getAule().isEmpty());
        assertTrue(caricato.getDocenti().isEmpty());
        assertTrue(caricato.getPrenotazioni().isEmpty());
        // il caricamento non deve creare il file
        assertFalse(file.exists());
    }

    @Test
    public void testSalvaECarica() throws PersistenzaException {
        Archivio archivio = new Archivio();
        Aula aula = new Aula("P3", "Aula P3", "Edificio E", 1, 120);
        Aula eliminata = new Aula("P4", "Aula P4", "Edificio E", 1, 80);
        eliminata.setEliminata(true);
        Docente docente = new Docente("mariorossi@unisa.it", "Mario", "Rossi");
        archivio.aggiungiAula(aula);
        archivio.aggiungiAula(eliminata);
        archivio.aggiungiDocente(docente);
        archivio.aggiungiPrenotazione(new Prenotazione(aula, docente, TipoAttivita.ESAME, "Analisi I",
                LocalDateTime.of(2027, 1, 12, 9, 0), LocalDateTime.of(2027, 1, 12, 11, 0)));

        persistenza.salva(archivio);
        assertTrue(file.exists());

        Archivio caricato = persistenza.carica();
        assertEquals(2, caricato.getAule().size());
        assertEquals(1, caricato.getDocenti().size());
        assertEquals(1, caricato.getPrenotazioni().size());

        // i dati letti sono quelli salvati, compreso lo stato di eliminazione
        Aula aulaLetta = caricato.getAule().get(0);
        assertEquals("P3", aulaLetta.getCodice());
        assertEquals("Aula P3", aulaLetta.getNome());
        assertEquals(120, aulaLetta.getCapienza());
        assertFalse(aulaLetta.isEliminata());
        assertTrue(caricato.getAule().get(1).isEliminata());
        assertEquals("Rossi", caricato.getDocenti().get(0).getCognome());
        Prenotazione letta = caricato.getPrenotazioni().get(0);
        assertEquals(TipoAttivita.ESAME, letta.getTipo());
        assertEquals("Analisi I", letta.getDenominazione());
        assertEquals(LocalDateTime.of(2027, 1, 12, 9, 0), letta.getInizio());

        // dopo il caricamento la prenotazione deve riferirsi agli stessi oggetti che stanno nelle liste delle aule e dei docenti
        assertSame(aulaLetta, letta.getAula());
        assertSame(caricato.getDocenti().get(0), letta.getDocente());
    }

    @Test
    public void testSalvaECaricaSerie() throws PersistenzaException {
        // le occorrenze di una serie devono condividere lo stesso oggetto SerieRicorrente anche dopo il caricamento,
        // perché l'appartenenza alla serie si riconosce dal riferimento
        Archivio archivio = new Archivio();
        Aula aula = new Aula("P3", "Aula P3", "Edificio E", 1, 120);
        Docente docente = new Docente("mariorossi@unisa.it", "Mario", "Rossi");
        SerieRicorrente serie = new SerieRicorrente(LocalDate.of(2027, 1, 19));
        Prenotazione prima = new Prenotazione(aula, docente, TipoAttivita.LEZIONE, "Ingegneria del Software",
                LocalDateTime.of(2027, 1, 12, 9, 0), LocalDateTime.of(2027, 1, 12, 11, 0));
        Prenotazione seconda = new Prenotazione(aula, docente, TipoAttivita.LEZIONE, "Ingegneria del Software",
                LocalDateTime.of(2027, 1, 19, 9, 0), LocalDateTime.of(2027, 1, 19, 11, 0));
        prima.setSerie(serie);
        seconda.setSerie(serie);
        archivio.aggiungiAula(aula);
        archivio.aggiungiDocente(docente);
        archivio.aggiungiPrenotazione(prima);
        archivio.aggiungiPrenotazione(seconda);

        persistenza.salva(archivio);
        Archivio caricato = persistenza.carica();

        SerieRicorrente serieLetta = caricato.getPrenotazioni().get(0).getSerie();
        assertNotNull(serieLetta);
        assertSame(serieLetta, caricato.getPrenotazioni().get(1).getSerie());
        assertEquals(LocalDate.of(2027, 1, 19), serieLetta.getDataTermine());
    }

    @Test
    public void testSalvaSovrascrive() throws PersistenzaException {
        // un secondo salvataggio sostituisce il primo
        Archivio primo = new Archivio();
        primo.aggiungiAula(new Aula("P3", "Aula P3", "Edificio E", 1, 120));
        persistenza.salva(primo);

        Archivio secondo = new Archivio();
        secondo.aggiungiDocente(new Docente("mariorossi@unisa.it", "Mario", "Rossi"));
        persistenza.salva(secondo);

        Archivio caricato = persistenza.carica();
        assertTrue(caricato.getAule().isEmpty());
        assertEquals(1, caricato.getDocenti().size());
    }

    @Test
    public void testSalvaArchivioVuoto() throws PersistenzaException {
        // valore limite: si salva e si ricarica un archivio vuoto
        persistenza.salva(new Archivio());
        Archivio caricato = persistenza.carica();
        assertTrue(caricato.getAule().isEmpty());
        assertTrue(caricato.getDocenti().isEmpty());
        assertTrue(caricato.getPrenotazioni().isEmpty());
    }

    @Test
    public void testCaricaFileNonValido() throws IOException {
        // il file esiste ma non contiene un archivio --> eccezione
        byte[] contenuto = "questo non è un archivio".getBytes(StandardCharsets.UTF_8);
        Files.write(file.toPath(), contenuto);

        assertThrows(PersistenzaException.class, () -> persistenza.carica());
        // il caricamento non deve modificare il file, neanche in caso di errore
        assertArrayEquals(contenuto, Files.readAllBytes(file.toPath()));
    }

    @Test
    public void testCaricaFileConAltroOggetto() throws IOException {
        // il file è un file serializzato valido, ma contiene un oggetto che non è un Archivio --> eccezione
        try (ObjectOutputStream out = new ObjectOutputStream(new FileOutputStream(file))) {
            out.writeObject("non sono un archivio");
        }
        byte[] contenuto = Files.readAllBytes(file.toPath());

        assertThrows(PersistenzaException.class, () -> persistenza.carica());
        // il file non viene modificato
        assertArrayEquals(contenuto, Files.readAllBytes(file.toPath()));
    }

    @Test
    public void testSalvaPercorsoNonValido() {
        // la cartella del file non esiste --> il salvataggio non riesce
        File inCartellaInesistente = new File(new File(cartella, "non-esiste"), "archivio.dat");
        PersistenzaSuFile sbagliata = new PersistenzaSuFile(inCartellaInesistente.getPath());

        assertThrows(PersistenzaException.class, () -> sbagliata.salva(new Archivio()));
        assertFalse(inCartellaInesistente.exists());
    }

}
