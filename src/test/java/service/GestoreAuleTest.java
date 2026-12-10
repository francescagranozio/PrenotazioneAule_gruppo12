package service;

import java.time.Clock;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.List;
import model.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import persistence.PersistenzaException;
import static org.junit.jupiter.api.Assertions.*;
public class GestoreAuleTest {
    // istante corrente fisso: lunedì 11 gennaio 2027 alle 10:00
    private static final LocalDateTime ADESSO = LocalDateTime.of(2027, 1, 11, 10, 0);

    private Archivio archivio;
    private PersistenzaFinta persistenza;
    private GestoreAule gestore;
    private Aula aula;
    private Docente docente;

    public GestoreAuleTest() {

    }

    @BeforeEach
    public void setUp() {
        archivio = new Archivio();
        // al posto del file si usa una persistenza finta, che conta i salvataggi e può simulare un errore
        persistenza = new PersistenzaFinta();
        ZoneId zona = ZoneId.systemDefault();
        Clock orologio = Clock.fixed(ADESSO.atZone(zona).toInstant(), zona);
        gestore = new GestoreAule(archivio, persistenza, new ConsultazionePrenotazioni(archivio, orologio));
        aula = new Aula("P3", "Aula P3", "Edificio E", 1, 120);
        docente = new Docente("mariorossi@unisa.it", "Mario", "Rossi");
        archivio.aggiungiDocente(docente);
    }

    // mette una prenotazione direttamente nell'archivio, senza passare dal gestore delle prenotazioni
    private Prenotazione registra(Aula a, LocalDateTime inizio, LocalDateTime fine) {
        Prenotazione p = new Prenotazione(a, docente, TipoAttivita.LEZIONE, "Ingegneria del Software", inizio, fine);
        archivio.aggiungiPrenotazione(p);
        return p;
    }

    @Test
    public void testAggiungi() throws Exception {
        gestore.aggiungi(aula);
        assertTrue(archivio.getAule().contains(aula));
        // dopo ogni modifica riuscita l'archivio viene salvato
        assertEquals(1, persistenza.getSalvataggi());
    }

    @Test
    public void testAggiungiValoriLimite() throws Exception {
        // capienza 1: il più piccolo intero positivo --> valida
        gestore.aggiungi(new Aula("T1", "Aula T1", "Edificio F", 0, 1));
        // piano negativo (seminterrato): non c'è nessun vincolo sul piano --> valida
        gestore.aggiungi(new Aula("S1", "Aula S1", "Edificio F", -1, 50));
        assertEquals(2, archivio.getAule().size());
    }

    @Test
    public void testAggiungiDatiNonValidi() {
        // codice null, vuoto o di soli spazi
        assertThrows(DatiNonValidiException.class, () -> gestore.aggiungi(new Aula(null, "Aula P3", "Edificio E", 1, 120)));
        assertThrows(DatiNonValidiException.class, () -> gestore.aggiungi(new Aula("", "Aula P3", "Edificio E", 1, 120)));
        assertThrows(DatiNonValidiException.class, () -> gestore.aggiungi(new Aula("   ", "Aula P3", "Edificio E", 1, 120)));
        // nome null, vuoto o di soli spazi
        assertThrows(DatiNonValidiException.class, () -> gestore.aggiungi(new Aula("P3", null, "Edificio E", 1, 120)));
        assertThrows(DatiNonValidiException.class, () -> gestore.aggiungi(new Aula("P3", "", "Edificio E", 1, 120)));
        assertThrows(DatiNonValidiException.class, () -> gestore.aggiungi(new Aula("P3", "   ", "Edificio E", 1, 120)));
        // edificio null, vuoto o di soli spazi
        assertThrows(DatiNonValidiException.class, () -> gestore.aggiungi(new Aula("P3", "Aula P3", null, 1, 120)));
        assertThrows(DatiNonValidiException.class, () -> gestore.aggiungi(new Aula("P3", "Aula P3", "", 1, 120)));
        assertThrows(DatiNonValidiException.class, () -> gestore.aggiungi(new Aula("P3", "Aula P3", "   ", 1, 120)));
        // valore limite: capienza zero, poi negativa
        assertThrows(DatiNonValidiException.class, () -> gestore.aggiungi(new Aula("P3", "Aula P3", "Edificio E", 1, 0)));
        assertThrows(DatiNonValidiException.class, () -> gestore.aggiungi(new Aula("P3", "Aula P3", "Edificio E", 1, -10)));

        // nessuna aula è stata registrata e l'archivio non è stato salvato
        assertTrue(archivio.getAule().isEmpty());
        assertEquals(0, persistenza.getSalvataggi());
    }

    @Test
    public void testAggiungiCodiceDuplicato() throws Exception {
        gestore.aggiungi(aula);

        // stesso codice --> duplicato
        assertThrows(DuplicatoException.class, () -> gestore.aggiungi(new Aula("P3", "Altra aula", "Edificio F", 2, 30)));
        // stesso codice con maiuscole diverse --> duplicato
        assertThrows(DuplicatoException.class, () -> gestore.aggiungi(new Aula("p3", "Altra aula", "Edificio F", 2, 30)));
        // stesso codice con spazi prima e dopo --> duplicato, perché gli spazi esterni non contano
        assertThrows(DuplicatoException.class, () -> gestore.aggiungi(new Aula(" P3 ", "Altra aula", "Edificio F", 2, 30)));

        assertEquals(1, archivio.getAule().size());
        assertEquals(1, persistenza.getSalvataggi());
    }

    @Test
    public void testAggiungiCodiceDiAulaEliminata() throws Exception {
        // il codice di un'aula eliminata ma conservata nello storico non torna disponibile
        Aula eliminata = new Aula("P3", "Vecchia P3", "Edificio E", 1, 100);
        eliminata.setEliminata(true);
        archivio.aggiungiAula(eliminata);

        assertThrows(DuplicatoException.class, () -> gestore.aggiungi(aula));
    }

    @Test
    public void testAggiungiSalvataggioFallito() {
        persistenza.setFallisci(true);
        assertThrows(PersistenzaException.class, () -> gestore.aggiungi(aula));
        // l'operazione viene annullata: l'aula non è registrata
        assertFalse(archivio.getAule().contains(aula));
    }

    @Test
    public void testModifica() throws Exception {
        gestore.aggiungi(aula);
        Prenotazione futura = registra(aula, ADESSO.plusDays(1), ADESSO.plusDays(1).plusHours(2));

        // i nuovi dati hanno lo stesso codice: il codice non si modifica
        Aula nuoviDati = new Aula("P3", "Aula Magna", "Edificio F", 2, 300);
        gestore.modifica(aula, nuoviDati);

        assertEquals("P3", aula.getCodice());
        assertEquals("Aula Magna", aula.getNome());
        assertEquals("Edificio F", aula.getEdificio());
        assertEquals(2, aula.getPiano());
        assertEquals(300, aula.getCapienza());
        // i dati vengono copiati nello stesso oggetto: la prenotazione vede l'aula aggiornata
        assertSame(aula, futura.getAula());
        assertSame(aula, archivio.getAule().get(0));
        assertEquals(2, persistenza.getSalvataggi());
    }

    @Test
    public void testModificaDatiNonValidi() throws Exception {
        gestore.aggiungi(aula);

        assertThrows(DatiNonValidiException.class, () -> gestore.modifica(aula, new Aula("P3", "   ", "Edificio F", 2, 300)));
        assertThrows(DatiNonValidiException.class, () -> gestore.modifica(aula, new Aula("P3", "Aula Magna", "", 2, 300)));
        assertThrows(DatiNonValidiException.class, () -> gestore.modifica(aula, new Aula("P3", "Aula Magna", "Edificio F", 2, 0)));

        // l'aula conserva i dati precedenti e non c'è un nuovo salvataggio
        assertEquals("Aula P3", aula.getNome());
        assertEquals("Edificio E", aula.getEdificio());
        assertEquals(120, aula.getCapienza());
        assertEquals(1, persistenza.getSalvataggi());
    }

    @Test
    public void testModificaSalvataggioFallito() throws Exception {
        gestore.aggiungi(aula);
        persistenza.setFallisci(true);

        assertThrows(PersistenzaException.class, () -> gestore.modifica(aula, new Aula("P3", "Aula Magna", "Edificio F", 2, 300)));
        // l'operazione viene annullata: l'aula conserva tutti i dati precedenti
        assertEquals("Aula P3", aula.getNome());
        assertEquals("Edificio E", aula.getEdificio());
        assertEquals(1, aula.getPiano());
        assertEquals(120, aula.getCapienza());
    }

    @Test
    public void testVerificaModifica() throws Exception {
        gestore.aggiungi(aula);

        // dati validi --> nessuna eccezione, ma l'aula non cambia: è solo una verifica
        gestore.verificaModifica(aula, new Aula("P3", "Aula Magna", "Edificio F", 2, 300));
        assertEquals("Aula P3", aula.getNome());
        assertEquals(120, aula.getCapienza());

        // dati non validi --> eccezione, e l'aula resta com'era
        assertThrows(DatiNonValidiException.class, () -> gestore.verificaModifica(aula, new Aula("P3", "Aula Magna", "Edificio F", 2, -1)));
        assertEquals(120, aula.getCapienza());

        // la verifica non salva l'archivio
        assertEquals(1, persistenza.getSalvataggi());
    }

    @Test
    public void testEliminaSenzaPrenotazioni() throws Exception {
        gestore.aggiungi(aula);
        gestore.elimina(aula);

        // senza prenotazioni l'aula viene rimossa definitivamente e il codice torna disponibile
        assertFalse(archivio.getAule().contains(aula));
        assertEquals(2, persistenza.getSalvataggi());
        gestore.aggiungi(new Aula("P3", "Nuova P3", "Edificio F", 0, 50));
        assertEquals(1, archivio.getAule().size());
    }

    @Test
    public void testEliminaConPrenotazioniConcluse() throws Exception {
        gestore.aggiungi(aula);
        Prenotazione conclusa = registra(aula, ADESSO.minusDays(7), ADESSO.minusDays(7).plusHours(2));

        gestore.elimina(aula);

        // con sole prenotazioni concluse l'aula resta nell'archivio, marcata come eliminata, per lo storico
        assertTrue(archivio.getAule().contains(aula));
        assertTrue(aula.isEliminata());
        assertTrue(archivio.getPrenotazioni().contains(conclusa));
        assertSame(aula, conclusa.getAula());
        // ma non compare più tra le aule del gestore
        assertFalse(gestore.getAule().contains(aula));
    }

    @Test
    public void testEliminaConPrenotazioniNonConcluse() throws Exception {
        gestore.aggiungi(aula);
        registra(aula, ADESSO.minusDays(7), ADESSO.minusDays(7).plusHours(2));
        Prenotazione inCorso = registra(aula, ADESSO.minusHours(1), ADESSO.plusHours(1));
        Prenotazione futura = registra(aula, ADESSO.plusDays(1), ADESSO.plusDays(1).plusHours(2));

        OperazioneNonConsentitaException e = assertThrows(OperazioneNonConsentitaException.class, () -> gestore.elimina(aula));
        // l'eccezione riporta le prenotazioni future o in corso, non quella conclusa
        assertEquals(2, e.getPrenotazioniCoinvolte().size());
        assertTrue(e.getPrenotazioniCoinvolte().contains(inCorso));
        assertTrue(e.getPrenotazioniCoinvolte().contains(futura));
        // l'aula non viene eliminata
        assertFalse(aula.isEliminata());
        assertTrue(gestore.getAule().contains(aula));
        assertEquals(1, persistenza.getSalvataggi());
    }

    @Test
    public void testEliminaSalvataggioFallito() throws Exception {
        gestore.aggiungi(aula);
        Aula conStorico = new Aula("P4", "Aula P4", "Edificio E", 1, 80);
        gestore.aggiungi(conStorico);
        registra(conStorico, ADESSO.minusDays(7), ADESSO.minusDays(7).plusHours(2));
        persistenza.setFallisci(true);

        // aula senza prenotazioni: non viene rimossa
        assertThrows(PersistenzaException.class, () -> gestore.elimina(aula));
        assertTrue(archivio.getAule().contains(aula));
        // aula con storico: non resta marcata come eliminata
        assertThrows(PersistenzaException.class, () -> gestore.elimina(conStorico));
        assertFalse(conStorico.isEliminata());
    }

    @Test
    public void testGetAule() throws Exception {
        Aula altra = new Aula("P4", "Aula P4", "Edificio E", 1, 80);
        Aula eliminata = new Aula("P5", "Aula P5", "Edificio E", 1, 200);
        eliminata.setEliminata(true);
        gestore.aggiungi(aula);
        gestore.aggiungi(altra);
        archivio.aggiungiAula(eliminata);

        // solo le aule non eliminate
        List<Aula> aule = gestore.getAule();
        assertEquals(2, aule.size());
        assertTrue(aule.contains(aula));
        assertTrue(aule.contains(altra));
        assertFalse(aule.contains(eliminata));
    }

    @Test
    public void testGetAuleArchivioVuoto() {
        assertNotNull(gestore.getAule());
        assertTrue(gestore.getAule().isEmpty());
    }

    @Test
    public void testCercaPerNome() throws Exception {
        Aula magna = new Aula("AM", "Aula Magna", "Edificio E", 0, 400);
        Aula lab = new Aula("LT5", "Laboratorio T5", "Edificio F", 0, 40);
        Aula eliminata = new Aula("P5", "Aula Piccola", "Edificio E", 1, 20);
        eliminata.setEliminata(true);
        gestore.aggiungi(aula);
        gestore.aggiungi(magna);
        gestore.aggiungi(lab);
        archivio.aggiungiAula(eliminata);

        // sequenza contenuta nel nome, senza distinzione tra maiuscole e minuscole --> Aula P3 e Aula Magna, non l'eliminata
        List<Aula> trovate = gestore.cercaPerNome("aULA");
        assertEquals(2, trovate.size());
        assertTrue(trovate.contains(aula));
        assertTrue(trovate.contains(magna));

        // sequenza in mezzo al nome, con spazi esterni che non contano
        trovate = gestore.cercaPerNome("  t5 ");
        assertEquals(1, trovate.size());
        assertTrue(trovate.contains(lab));

        // nessun risultato --> lista vuota, non null
        trovate = gestore.cercaPerNome("Palestra");
        assertNotNull(trovate);
        assertTrue(trovate.isEmpty());
    }

    @Test
    public void testCercaPerNomeNonValido() {
        assertThrows(DatiNonValidiException.class, () -> gestore.cercaPerNome(null));
        assertThrows(DatiNonValidiException.class, () -> gestore.cercaPerNome(""));
        assertThrows(DatiNonValidiException.class, () -> gestore.cercaPerNome("   "));
    }

    @Test
    public void testCercaPerCapienzaMinima() throws Exception {
        Aula piccola = new Aula("P4", "Aula P4", "Edificio E", 1, 30);
        Aula eliminata = new Aula("P5", "Aula P5", "Edificio E", 1, 500);
        eliminata.setEliminata(true);
        gestore.aggiungi(aula);
        gestore.aggiungi(piccola);
        archivio.aggiungiAula(eliminata);

        // valore limite: capienza minima uguale a quella di P3 (120) --> P3 inclusa
        List<Aula> trovate = gestore.cercaPerCapienzaMinima(120);
        assertEquals(1, trovate.size());
        assertTrue(trovate.contains(aula));

        // valore limite: un posto in più --> nessuna, l'aula eliminata non conta
        assertTrue(gestore.cercaPerCapienzaMinima(121).isEmpty());

        // valore limite: capienza minima 1 --> tutte le aule non eliminate
        assertEquals(2, gestore.cercaPerCapienzaMinima(1).size());
    }

    @Test
    public void testCercaPerCapienzaMinimaNonValida() {
        // valore limite: zero, poi negativo
        assertThrows(DatiNonValidiException.class, () -> gestore.cercaPerCapienzaMinima(0));
        assertThrows(DatiNonValidiException.class, () -> gestore.cercaPerCapienzaMinima(-1));
    }

    @Test
    public void testCercaPerCodice() throws Exception {
        Aula eliminata = new Aula("P5", "Aula P5", "Edificio E", 1, 200);
        eliminata.setEliminata(true);
        gestore.aggiungi(aula);
        archivio.aggiungiAula(eliminata);

        // codice esatto, anche con maiuscole diverse e spazi esterni
        assertSame(aula, gestore.cercaPerCodice("P3"));
        assertSame(aula, gestore.cercaPerCodice("p3"));
        assertSame(aula, gestore.cercaPerCodice(" P3 "));
        // il codice deve coincidere interamente: una parte non basta
        assertNull(gestore.cercaPerCodice("P"));
        // codice inesistente --> null
        assertNull(gestore.cercaPerCodice("Z9"));
        // aula eliminata --> null
        assertNull(gestore.cercaPerCodice("P5"));
    }

    @Test
    public void testCercaPerCodiceNonValido() {
        assertThrows(DatiNonValidiException.class, () -> gestore.cercaPerCodice(null));
        assertThrows(DatiNonValidiException.class, () -> gestore.cercaPerCodice(""));
        assertThrows(DatiNonValidiException.class, () -> gestore.cercaPerCodice("   "));
    }
}
