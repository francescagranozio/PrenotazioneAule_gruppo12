package model;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Test di unità della classe Archivio.
 */
public class ArchivioTest {
    private Archivio archivio;
    private Aula aula;
    private Docente docente;
    private Prenotazione prenotazione;

    public ArchivioTest() {

    }

    @BeforeEach
    public void setUp() {
        archivio = new Archivio();
        aula = new Aula("P3", "Aula P3", "Edificio E", 1, 120);
        docente = new Docente("mariorossi@unisa.it", "Mario", "Rossi");
        prenotazione = new Prenotazione(aula, docente, TipoAttivita.LEZIONE, "Ingegneria del Software",
                LocalDateTime.of(2027, 1, 12, 9, 0), LocalDateTime.of(2027, 1, 12, 11, 0));
    }

    @Test
    public void testCostruttore() {
        // un archivio nuovo ha aule, docenti e prenotazioni inizializzati e vuoti
        assertNotNull(archivio.getAule());
        assertNotNull(archivio.getDocenti());
        assertNotNull(archivio.getPrenotazioni());
        assertTrue(archivio.getAule().isEmpty());
        assertTrue(archivio.getDocenti().isEmpty());
        assertTrue(archivio.getPrenotazioni().isEmpty());
    }

    @Test
    public void testGetAule() {
        archivio.aggiungiAula(aula);
        assertEquals(1, archivio.getAule().size());
        // la lista restituita non è modificabile: si deve passare da aggiungiAula
        Aula altra = new Aula("P4", "Aula P4", "Edificio E", 1, 80);
        assertThrows(UnsupportedOperationException.class, () -> archivio.getAule().add(altra));
        assertEquals(1, archivio.getAule().size());
    }

    @Test
    public void testGetDocenti() {
        archivio.aggiungiDocente(docente);
        assertEquals(1, archivio.getDocenti().size());
        // la lista restituita non è modificabile
        assertThrows(UnsupportedOperationException.class, () -> archivio.getDocenti().clear());
        assertEquals(1, archivio.getDocenti().size());
    }

    @Test
    public void testGetPrenotazioni() {
        archivio.aggiungiPrenotazione(prenotazione);
        assertEquals(1, archivio.getPrenotazioni().size());
        // la lista restituita non è modificabile
        assertThrows(UnsupportedOperationException.class, () -> archivio.getPrenotazioni().remove(0));
        assertEquals(1, archivio.getPrenotazioni().size());
    }

    @Test
    public void testAggiungiAula() {
        archivio.aggiungiAula(aula);
        assertTrue(archivio.getAule().contains(aula));
        // l'archivio conserva proprio lo stesso oggetto
        assertSame(aula, archivio.getAule().get(0));
    }

    @Test
    public void testRimuoviAula() {
        Aula altra = new Aula("P4", "Aula P4", "Edificio E", 1, 80);
        archivio.aggiungiAula(aula);
        archivio.aggiungiAula(altra);

        archivio.rimuoviAula(aula);
        assertFalse(archivio.getAule().contains(aula));
        // l'altra aula deve restare
        assertEquals(1, archivio.getAule().size());
        assertTrue(archivio.getAule().contains(altra));
    }

    @Test
    public void testRimuoviAulaConEquals() {
        // la rimozione cerca l'aula per codice: basta un oggetto con lo stesso codice, anche con maiuscole diverse
        archivio.aggiungiAula(aula);
        archivio.rimuoviAula(new Aula("p3", "Altra", "Edificio F", 0, 10));
        assertTrue(archivio.getAule().isEmpty());
    }

    @Test
    public void testAggiungiDocente() {
        archivio.aggiungiDocente(docente);
        assertTrue(archivio.getDocenti().contains(docente));
        assertSame(docente, archivio.getDocenti().get(0));
    }

    @Test
    public void testRimuoviDocente() {
        Docente altro = new Docente("luigiverdi@unisa.it", "Luigi", "Verdi");
        archivio.aggiungiDocente(docente);
        archivio.aggiungiDocente(altro);

        archivio.rimuoviDocente(docente);
        assertFalse(archivio.getDocenti().contains(docente));
        // l'altro docente deve restare
        assertEquals(1, archivio.getDocenti().size());
        assertTrue(archivio.getDocenti().contains(altro));
    }

    @Test
    public void testAggiungiPrenotazione() {
        archivio.aggiungiPrenotazione(prenotazione);
        assertTrue(archivio.getPrenotazioni().contains(prenotazione));
        assertSame(prenotazione, archivio.getPrenotazioni().get(0));
    }

    @Test
    public void testRimuoviPrenotazione() {
        Prenotazione altra = new Prenotazione(aula, docente, TipoAttivita.LEZIONE, "Ingegneria del Software",
                LocalDateTime.of(2027, 1, 19, 9, 0), LocalDateTime.of(2027, 1, 19, 11, 0));
        archivio.aggiungiPrenotazione(prenotazione);
        archivio.aggiungiPrenotazione(altra);

        archivio.rimuoviPrenotazione(prenotazione);
        assertFalse(archivio.getPrenotazioni().contains(prenotazione));
        // l'altra prenotazione deve restare
        assertEquals(1, archivio.getPrenotazioni().size());
        assertTrue(archivio.getPrenotazioni().contains(altra));
    }

    @Test
    public void testAggiungiPrenotazioni() {
        Prenotazione seconda = new Prenotazione(aula, docente, TipoAttivita.LEZIONE, "Ingegneria del Software",
                LocalDateTime.of(2027, 1, 19, 9, 0), LocalDateTime.of(2027, 1, 19, 11, 0));
        Prenotazione terza = new Prenotazione(aula, docente, TipoAttivita.LEZIONE, "Ingegneria del Software",
                LocalDateTime.of(2027, 1, 26, 9, 0), LocalDateTime.of(2027, 1, 26, 11, 0));
        List<Prenotazione> nuove = Arrays.asList(prenotazione, seconda, terza);

        archivio.aggiungiPrenotazioni(nuove);
        assertEquals(3, archivio.getPrenotazioni().size());
        assertTrue(archivio.getPrenotazioni().containsAll(nuove));
    }

    @Test
    public void testAggiungiPrenotazioniListaVuota() {
        // valore limite: una lista vuota non cambia l'archivio
        archivio.aggiungiPrenotazione(prenotazione);
        archivio.aggiungiPrenotazioni(Arrays.<Prenotazione>asList());
        assertEquals(1, archivio.getPrenotazioni().size());
    }

    @Test
    public void testRimuoviPrenotazioni() {
        Prenotazione seconda = new Prenotazione(aula, docente, TipoAttivita.LEZIONE, "Ingegneria del Software",
                LocalDateTime.of(2027, 1, 19, 9, 0), LocalDateTime.of(2027, 1, 19, 11, 0));
        Prenotazione terza = new Prenotazione(aula, docente, TipoAttivita.LEZIONE, "Ingegneria del Software",
                LocalDateTime.of(2027, 1, 26, 9, 0), LocalDateTime.of(2027, 1, 26, 11, 0));
        archivio.aggiungiPrenotazioni(Arrays.asList(prenotazione, seconda, terza));

        // si rimuovono la seconda e la terza, la prima deve restare
        archivio.rimuoviPrenotazioni(Arrays.asList(seconda, terza));
        assertEquals(1, archivio.getPrenotazioni().size());
        assertTrue(archivio.getPrenotazioni().contains(prenotazione));
        assertFalse(archivio.getPrenotazioni().contains(seconda));
        assertFalse(archivio.getPrenotazioni().contains(terza));
    }

    @Test
    public void testGetAula() {
        archivio.aggiungiAula(aula);
        assertSame(aula, archivio.getAula("P3"));
        // la chiave non distingue tra maiuscole e minuscole e ignora gli spazi iniziali e finali
        assertSame(aula, archivio.getAula("p3"));
        assertSame(aula, archivio.getAula(" P3 "));
    }

    @Test
    public void testGetAulaAssente() {
        assertNull(archivio.getAula("P3"));
        archivio.aggiungiAula(aula);
        // il codice deve coincidere interamente
        assertNull(archivio.getAula("P"));
        assertNull(archivio.getAula("Z9"));
    }

    @Test
    public void testGetAulaEliminata() {
        // l'archivio restituisce anche le aule eliminate: è il gestore a escluderle dalle ricerche
        aula.setEliminata(true);
        archivio.aggiungiAula(aula);
        assertSame(aula, archivio.getAula("P3"));
    }

    @Test
    public void testAggiungiAulaDuplicata() {
        archivio.aggiungiAula(aula);
        Aula stessoCodice = new Aula(" p3 ", "Altra aula", "Edificio F", 2, 30);
        assertThrows(IllegalArgumentException.class, () -> archivio.aggiungiAula(stessoCodice));
        // l'aula già registrata non viene sostituita
        assertSame(aula, archivio.getAula("P3"));
        assertEquals(1, archivio.getAule().size());
    }

    @Test
    public void testGetAuleOrdineDiInserimento() {
        Aula seconda = new Aula("A1", "Aula A1", "Edificio F", 0, 50);
        Aula terza = new Aula("Z9", "Aula Z9", "Edificio F", 0, 50);
        archivio.aggiungiAula(aula);
        archivio.aggiungiAula(seconda);
        archivio.aggiungiAula(terza);
        assertEquals(Arrays.asList(aula, seconda, terza), archivio.getAule());
    }

    @Test
    public void testGetAuleCopia() {
        archivio.aggiungiAula(aula);
        List<Aula> prima = archivio.getAule();
        archivio.aggiungiAula(new Aula("P4", "Aula P4", "Edificio E", 1, 80));
        // la lista restituita prima non cambia
        assertEquals(1, prima.size());
        assertEquals(2, archivio.getAule().size());
    }

    @Test
    public void testGetDocente() {
        archivio.aggiungiDocente(docente);
        assertSame(docente, archivio.getDocente("mariorossi@unisa.it"));
        assertSame(docente, archivio.getDocente("MarioRossi@UNISA.IT"));
        assertSame(docente, archivio.getDocente(" mariorossi@unisa.it "));
    }

    @Test
    public void testGetDocenteAssente() {
        assertNull(archivio.getDocente("mariorossi@unisa.it"));
        archivio.aggiungiDocente(docente);
        assertNull(archivio.getDocente("mariorossi"));
        assertNull(archivio.getDocente("luigiverdi@unisa.it"));
    }

    @Test
    public void testAggiungiDocenteDuplicato() {
        archivio.aggiungiDocente(docente);
        Docente stessaEmail = new Docente("MarioRossi@unisa.it", "Marco", "Bianchi");
        assertThrows(IllegalArgumentException.class, () -> archivio.aggiungiDocente(stessaEmail));
        assertSame(docente, archivio.getDocente("mariorossi@unisa.it"));
        assertEquals(1, archivio.getDocenti().size());
    }

    @Test
    public void testRimuoviDocenteConEquals() {
        // basta un oggetto con la stessa e-mail, anche con maiuscole diverse
        archivio.aggiungiDocente(docente);
        archivio.rimuoviDocente(new Docente("MARIOROSSI@unisa.it", "Altro", "Nome"));
        assertTrue(archivio.getDocenti().isEmpty());
        assertNull(archivio.getDocente("mariorossi@unisa.it"));
    }

    @Test
    public void testAulaRiaggiuntaDopoRimozione() {
        // dopo la rimozione il codice torna libero: serve al ripristino quando un salvataggio fallisce
        archivio.aggiungiAula(aula);
        archivio.rimuoviAula(aula);
        archivio.aggiungiAula(aula);
        assertSame(aula, archivio.getAula("P3"));
    }
}
