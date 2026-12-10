
package service;

import java.time.Clock;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.List;
import model.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import persistence.PersistenzaException;



public class GestoreDocentiTest {
    
    // istante corrente fisso: lunedì 11 gennaio 2027 alle 10:00
    private static final LocalDateTime ADESSO = LocalDateTime.of(2027, 1, 11, 10, 0);
    
    private Archivio archivio;
    private PersistenzaFinta persistenza;
    private GestoreDocenti gestore;
    private Docente docente;
    private Aula aula;
    
    public GestoreDocentiTest() {
    }
    
    @BeforeEach
    public void setUp() {
        archivio = new Archivio();
        // al posto del file si usa una persistenza finta, che conta i salvataggi e può simulare un errore
        persistenza = new PersistenzaFinta();
        ZoneId zona = ZoneId.systemDefault();
        Clock orologio = Clock.fixed(ADESSO.atZone(zona).toInstant(), zona);
        gestore = new GestoreDocenti(archivio, persistenza, new ConsultazionePrenotazioni(archivio, orologio));
        docente = new Docente("mariorossi@unisa.it", "Mario", "Rossi");
        aula = new Aula("P3", "Aula P3", "Edificio E", 1, 120);
        archivio.aggiungiAula(aula);
    }

    // mette una prenotazione direttamente nell'archivio, senza passare dal gestore delle prenotazioni
    private Prenotazione registra(Docente d, LocalDateTime inizio, LocalDateTime fine) {
        Prenotazione p = new Prenotazione(aula, d, TipoAttivita.LEZIONE, "Ingegneria del Software", inizio, fine);
        archivio.aggiungiPrenotazione(p);
        return p;
    }

    @Test
    public void testAggiungi() throws Exception {
        gestore.aggiungi(docente);
        assertTrue(archivio.getDocenti().contains(docente));
        // dopo ogni modifica riuscita l'archivio viene salvato
        assertEquals(1, persistenza.getSalvataggi());
    }

    @Test
    public void testAggiungiEmailValide() throws Exception {
        // valore limite l'e-mail più corta ammessa, un carattere prima della @, uno prima del punto e due lettere dopo
        gestore.aggiungi(new Docente("a@b.it", "Anna", "Bianchi"));
        // punto anche prima della @ e più punti dopo: conta l'ultimo
        gestore.aggiungi(new Docente("luigi.verdi@studenti.unisa.it", "Luigi", "Verdi"));
        // spazi esterni non contano nella validazione
        gestore.aggiungi(new Docente("  ritacaso@unisa.it  ", "Rita", "Caso"));
        assertEquals(3, archivio.getDocenti().size());
    }

    @Test
    public void testAggiungiDatiNonValidi() {
        // nome null, vuoto o di soli spazi
        assertThrows(DatiNonValidiException.class, () -> gestore.aggiungi(new Docente("mariorossi@unisa.it", null, "Rossi")));
        assertThrows(DatiNonValidiException.class, () -> gestore.aggiungi(new Docente("mariorossi@unisa.it", "", "Rossi")));
        assertThrows(DatiNonValidiException.class, () -> gestore.aggiungi(new Docente("mariorossi@unisa.it", "   ", "Rossi")));
        // cognome null, vuoto o di soli spazi
        assertThrows(DatiNonValidiException.class, () -> gestore.aggiungi(new Docente("mariorossi@unisa.it", "Mario", null)));
        assertThrows(DatiNonValidiException.class, () -> gestore.aggiungi(new Docente("mariorossi@unisa.it", "Mario", "")));
        assertThrows(DatiNonValidiException.class, () -> gestore.aggiungi(new Docente("mariorossi@unisa.it", "Mario", "   ")));
        // e-mail null, vuota o di soli spazi
        assertThrows(DatiNonValidiException.class, () -> gestore.aggiungi(new Docente(null, "Mario", "Rossi")));
        assertThrows(DatiNonValidiException.class, () -> gestore.aggiungi(new Docente("", "Mario", "Rossi")));
        assertThrows(DatiNonValidiException.class, () -> gestore.aggiungi(new Docente("   ", "Mario", "Rossi")));

        assertTrue(archivio.getDocenti().isEmpty());
        assertEquals(0, persistenza.getSalvataggi());
    }

    @Test
    public void testAggiungiEmailFormatoNonValido() {
        // una classe di equivalenza per ogni regola del formato
        // nessuna @
        assertThrows(DatiNonValidiException.class, () -> gestore.aggiungi(new Docente("mariorossiunisa.it", "Mario", "Rossi")));
        // due @
        assertThrows(DatiNonValidiException.class, () -> gestore.aggiungi(new Docente("mario@rossi@unisa.it", "Mario", "Rossi")));
        // spazio interno
        assertThrows(DatiNonValidiException.class, () -> gestore.aggiungi(new Docente("mario rossi@unisa.it", "Mario", "Rossi")));
        // niente prima della @
        assertThrows(DatiNonValidiException.class, () -> gestore.aggiungi(new Docente("@unisa.it", "Mario", "Rossi")));
        // niente tra la @ e l'ultimo punto
        assertThrows(DatiNonValidiException.class, () -> gestore.aggiungi(new Docente("mariorossi@.it", "Mario", "Rossi")));
        // nessun punto dopo la @
        assertThrows(DatiNonValidiException.class, () -> gestore.aggiungi(new Docente("mariorossi@unisa", "Mario", "Rossi")));
        // valore limite: una sola lettera dopo l'ultimo punto
        assertThrows(DatiNonValidiException.class, () -> gestore.aggiungi(new Docente("mariorossi@unisa.i", "Mario", "Rossi")));
        // niente dopo l'ultimo punto
        assertThrows(DatiNonValidiException.class, () -> gestore.aggiungi(new Docente("mariorossi@unisa.", "Mario", "Rossi")));
        // cifre invece di lettere dopo l'ultimo punto
        assertThrows(DatiNonValidiException.class, () -> gestore.aggiungi(new Docente("mariorossi@unisa.12", "Mario", "Rossi")));

        assertTrue(archivio.getDocenti().isEmpty());
    }

    @Test
    public void testAggiungiEmailDuplicata() throws Exception {
        gestore.aggiungi(docente);

        // stessa e-mail, anche con un altro nome --> duplicato
        assertThrows(DuplicatoException.class, () -> gestore.aggiungi(new Docente("mariorossi@unisa.it", "Marco", "Bianchi")));
        // stessa e-mail con maiuscole diverse --> duplicato
        assertThrows(DuplicatoException.class, () -> gestore.aggiungi(new Docente("MarioRossi@UNISA.IT", "Marco", "Bianchi")));
        // stessa e-mail con spazi esterni --> duplicato
        assertThrows(DuplicatoException.class, () -> gestore.aggiungi(new Docente(" mariorossi@unisa.it ", "Marco", "Bianchi")));
        // omonimo con e-mail diversa --> ammesso
        gestore.aggiungi(new Docente("mario.rossi2@unisa.it", "Mario", "Rossi"));

        assertEquals(2, archivio.getDocenti().size());
    }

    @Test
    public void testAggiungiEmailDiDocenteEliminato() {
        // l'e-mail di un docente eliminato ma conservato nello storico non torna disponibile
        Docente eliminato = new Docente("mariorossi@unisa.it", "Mario", "Rossi");
        eliminato.setEliminato(true);
        archivio.aggiungiDocente(eliminato);

        assertThrows(DuplicatoException.class, () -> gestore.aggiungi(docente));
    }

    @Test
    public void testAggiungiSalvataggioFallito() {
        persistenza.setFallisci(true);
        assertThrows(PersistenzaException.class, () -> gestore.aggiungi(docente));
        // l'operazione viene annullata: il docente non è registrato
        assertFalse(archivio.getDocenti().contains(docente));
    }

    @Test
    public void testModifica() throws Exception {
        gestore.aggiungi(docente);
        Prenotazione futura = registra(docente, ADESSO.plusDays(1), ADESSO.plusDays(1).plusHours(2));

        // i nuovi dati hanno la stessa e-mail l'e-mail non si modifica
        gestore.modifica(docente, new Docente("mariorossi@unisa.it", "Marco", "Russo"));

        assertEquals("mariorossi@unisa.it", docente.getEmail());
        assertEquals("Marco", docente.getNome());
        assertEquals("Russo", docente.getCognome());
        // i dati vengono copiati nello stesso oggetto: la prenotazione vede il docente aggiornato
        assertSame(docente, futura.getDocente());
        assertSame(docente, archivio.getDocenti().get(0));
        assertEquals(2, persistenza.getSalvataggi());
    }

    @Test
    public void testModificaDatiNonValidi() throws Exception {
        gestore.aggiungi(docente);

        assertThrows(DatiNonValidiException.class, () -> gestore.modifica(docente, new Docente("mariorossi@unisa.it", "", "Russo")));
        assertThrows(DatiNonValidiException.class, () -> gestore.modifica(docente, new Docente("mariorossi@unisa.it", "Marco", "   ")));

        // il docente conserva i dati precedenti e non c'è un nuovo salvataggio
        assertEquals("Mario", docente.getNome());
        assertEquals("Rossi", docente.getCognome());
        assertEquals(1, persistenza.getSalvataggi());
    }

    @Test
    public void testModificaSalvataggioFallito() throws Exception {
        gestore.aggiungi(docente);
        persistenza.setFallisci(true);

        assertThrows(PersistenzaException.class, () -> gestore.modifica(docente, new Docente("mariorossi@unisa.it", "Marco", "Russo")));
        // l'operazione viene annullata: il docente conserva i dati precedenti
        assertEquals("Mario", docente.getNome());
        assertEquals("Rossi", docente.getCognome());
    }

    @Test
    public void testEliminaSenzaPrenotazioni() throws Exception {
        gestore.aggiungi(docente);
        gestore.elimina(docente);

        // senza prenotazioni il docente viene rimosso definitivamente e l'e-mail torna disponibile
        assertFalse(archivio.getDocenti().contains(docente));
        assertEquals(2, persistenza.getSalvataggi());
        gestore.aggiungi(new Docente("mariorossi@unisa.it", "Mario", "Rossi"));
        assertEquals(1, archivio.getDocenti().size());
    }

    @Test
    public void testEliminaConPrenotazioniConcluse() throws Exception {
        gestore.aggiungi(docente);
        Prenotazione conclusa = registra(docente, ADESSO.minusDays(7), ADESSO.minusDays(7).plusHours(2));

        gestore.elimina(docente);

        // con sole prenotazioni concluse il docente resta nell'archivio, marcato come eliminato, per lo storico
        assertTrue(archivio.getDocenti().contains(docente));
        assertTrue(docente.isEliminato());
        assertSame(docente, conclusa.getDocente());
        // ma non compare più tra i docenti del gestore
        assertFalse(gestore.getDocentiOrdinati().contains(docente));
    }

    @Test
    public void testEliminaConPrenotazioniNonConcluse() throws Exception {
        gestore.aggiungi(docente);
        registra(docente, ADESSO.minusDays(7), ADESSO.minusDays(7).plusHours(2));
        Prenotazione futura = registra(docente, ADESSO.plusDays(1), ADESSO.plusDays(1).plusHours(2));

        OperazioneNonConsentitaException e = assertThrows(OperazioneNonConsentitaException.class, () -> gestore.elimina(docente));
        // l'eccezione riporta solo la prenotazione futura
        assertEquals(1, e.getPrenotazioniCoinvolte().size());
        assertTrue(e.getPrenotazioniCoinvolte().contains(futura));
        // il docente non viene eliminato
        assertFalse(docente.isEliminato());
        assertTrue(gestore.getDocentiOrdinati().contains(docente));
    }

    @Test
    public void testEliminaSalvataggioFallito() throws Exception {
        gestore.aggiungi(docente);
        persistenza.setFallisci(true);

        assertThrows(PersistenzaException.class, () -> gestore.elimina(docente));
        // l'operazione viene annullata: il docente è ancora registrato
        assertTrue(archivio.getDocenti().contains(docente));
        assertFalse(docente.isEliminato());
    }

    @Test
    public void testEliminaConStoricoSalvataggioFallito() throws Exception {
        gestore.aggiungi(docente);
        registra(docente, ADESSO.minusDays(7), ADESSO.minusDays(7).plusHours(2));
        persistenza.setFallisci(true);

        assertThrows(PersistenzaException.class, () -> gestore.elimina(docente));
        // docente con prenotazioni concluse: l'operazione viene annullata e non resta segnato come eliminato
        assertFalse(docente.isEliminato());
        assertTrue(gestore.getDocentiOrdinati().contains(docente));
    }

    @Test
    public void testGetDocentiOrdinati() throws Exception {
        // i docenti vengono inseriti in disordine
        Docente verdi = new Docente("luigiverdi@unisa.it", "Luigi", "Verdi");
        // l'e-mail di Anna Rossi viene dopo quella di Mario Rossi: se il nome non venisse confrontato l'ordine sarebbe sbagliato
        Docente rossiAnna = new Docente("rossianna@unisa.it", "anna", "rossi");
        Docente bianchi = new Docente("zbianchi@unisa.it", "Zeno", "Bianchi");
        Docente eliminato = new Docente("cesarecaso@unisa.it", "Cesare", "Caso");
        eliminato.setEliminato(true);
        gestore.aggiungi(verdi);
        gestore.aggiungi(docente);
        gestore.aggiungi(rossiAnna);
        gestore.aggiungi(bianchi);
        archivio.aggiungiDocente(eliminato);

        // per cognome e, a parità di cognome, per nome, senza distinzione tra maiuscole e minuscole
        // l'ordine non segue l'e-mail: zbianchi viene per primo
        List<Docente> ordinati = gestore.getDocentiOrdinati();
        assertEquals(4, ordinati.size());
        assertSame(bianchi, ordinati.get(0));
        assertSame(rossiAnna, ordinati.get(1));
        assertSame(docente, ordinati.get(2));
        assertSame(verdi, ordinati.get(3));
        // il docente eliminato non compare
        assertFalse(ordinati.contains(eliminato));
    }

    @Test
    public void testGetDocentiOrdinatiArchivioVuoto() {
        assertNotNull(gestore.getDocentiOrdinati());
        assertTrue(gestore.getDocentiOrdinati().isEmpty());
    }

    @Test
    public void testCercaPerCognome() throws Exception {
        Docente rossini = new Docente("lucarossini@unisa.it", "Luca", "Rossini");
        Docente verdi = new Docente("luigiverdi@unisa.it", "Luigi", "Verdi");
        Docente eliminato = new Docente("annarossi@unisa.it", "Anna", "Rossi");
        eliminato.setEliminato(true);
        gestore.aggiungi(docente);
        gestore.aggiungi(rossini);
        gestore.aggiungi(verdi);
        archivio.aggiungiDocente(eliminato);

        // sequenza contenuta nel cognome, senza distinzione tra maiuscole e minuscole --> Rossi e Rossini, non l'eliminata
        List<Docente> trovati = gestore.cercaPerCognome("ROSS");
        assertEquals(2, trovati.size());
        assertTrue(trovati.contains(docente));
        assertTrue(trovati.contains(rossini));

        // sequenza in mezzo al cognome, con spazi esterni che non contano
        trovati = gestore.cercaPerCognome(" erd ");
        assertEquals(1, trovati.size());
        assertTrue(trovati.contains(verdi));

        // nessun risultato --> lista vuota, non null
        trovati = gestore.cercaPerCognome("Esposito");
        assertNotNull(trovati);
        assertTrue(trovati.isEmpty());
    }

    @Test
    public void testCercaPerCognomeNonValido() {
        assertThrows(DatiNonValidiException.class, () -> gestore.cercaPerCognome(null));
        assertThrows(DatiNonValidiException.class, () -> gestore.cercaPerCognome(""));
        assertThrows(DatiNonValidiException.class, () -> gestore.cercaPerCognome("   "));
    }

    @Test
    public void testCercaPerEmail() throws Exception {
        Docente eliminato = new Docente("annarossi@unisa.it", "Anna", "Rossi");
        eliminato.setEliminato(true);
        gestore.aggiungi(docente);
        archivio.aggiungiDocente(eliminato);

        // e-mail esatta, anche con maiuscole diverse e spazi esterni
        assertSame(docente, gestore.cercaPerEmail("mariorossi@unisa.it"));
        assertSame(docente, gestore.cercaPerEmail("MarioRossi@Unisa.IT"));
        assertSame(docente, gestore.cercaPerEmail(" mariorossi@unisa.it "));
        // l'e-mail deve coincidere interamente: una parte non basta
        assertNull(gestore.cercaPerEmail("mariorossi"));
        // e-mail inesistente --> null
        assertNull(gestore.cercaPerEmail("luigiverdi@unisa.it"));
        // docente eliminato --> null
        assertNull(gestore.cercaPerEmail("annarossi@unisa.it"));
    }

    @Test
    public void testCercaPerEmailNonValida() {
        assertThrows(DatiNonValidiException.class, () -> gestore.cercaPerEmail(null));
        assertThrows(DatiNonValidiException.class, () -> gestore.cercaPerEmail(""));
        assertThrows(DatiNonValidiException.class, () -> gestore.cercaPerEmail("   "));
    }

}
