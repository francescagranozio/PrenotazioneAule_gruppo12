/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */

package service;

import java.time.Clock;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.List;
import model.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import persistence.PersistenzaException;
import static org.junit.jupiter.api.Assertions.*;

/**
 *
 * @author gkaro
 */
public class GestorePrenotazioniTest {
    // istante corrente fisso: lunedì 11 gennaio 2027 alle 10:00
    private static final LocalDateTime ADESSO = LocalDateTime.of(2027, 1, 11, 10, 0);
    // martedì 12 gennaio 2027, il giorno dopo
    private static final LocalDate DOMANI = LocalDate.of(2027, 1, 12);

    private Archivio archivio;
    private PersistenzaFinta persistenza;
    private GestorePrenotazioni gestore;
    private Aula p3;
    private Aula p4;
    private Docente rossi;
    private Docente verdi;
    
    public GestorePrenotazioniTest() {

    }

    @BeforeEach
    public void setUp() {
        archivio = new Archivio();
        // al posto del file si usa una persistenza finta, che conta i salvataggi e può simulare un errore
        persistenza = new PersistenzaFinta();
        // l'orologio è fermo su ADESSO, così il risultato non dipende da quando si eseguono i test
        gestore = new GestorePrenotazioni(archivio, persistenza, orologioFermo(ADESSO));

        p3 = new Aula("P3", "Aula P3", "Edificio E", 1, 120);
        p4 = new Aula("P4", "Aula P4", "Edificio E", 1, 30);
        rossi = new Docente("mariorossi@unisa.it", "Mario", "Rossi");
        verdi = new Docente("luigiverdi@unisa.it", "Luigi", "Verdi");
        archivio.aggiungiAula(p3);
        archivio.aggiungiAula(p4);
        archivio.aggiungiDocente(rossi);
        archivio.aggiungiDocente(verdi);
    }

    // orologio che segna sempre l'istante indicato
    private Clock orologioFermo(LocalDateTime istante) {
        ZoneId zona = ZoneId.systemDefault();
        return Clock.fixed(istante.atZone(zona).toInstant(), zona);
    }

    private Prenotazione lezione(Aula aula, Docente docente, LocalDateTime inizio, LocalDateTime fine) {
        return new Prenotazione(aula, docente, TipoAttivita.LEZIONE, "Ingegneria del Software", inizio, fine);
    }

    @Test
    public void testInserisciSingola() throws Exception {
        Prenotazione p = lezione(p3, rossi, DOMANI.atTime(9, 0), DOMANI.atTime(11, 0));
        gestore.inserisciSingola(p);

        assertTrue(archivio.getPrenotazioni().contains(p));
        // una prenotazione singola non appartiene a nessuna serie
        assertNull(p.getSerie());
        assertEquals(1, persistenza.getSalvataggi());
    }

    @Test
    public void testInserisciSingolaValoriLimite() throws Exception {
        // valore limite: inizia esattamente adesso --> ammessa, perché non precede l'istante corrente
        gestore.inserisciSingola(lezione(p3, rossi, ADESSO, ADESSO.plusHours(1)));
        // valore limite: durata di sette giorni meno un minuto --> ammessa
        gestore.inserisciSingola(lezione(p4, verdi, DOMANI.atTime(8, 0), DOMANI.atTime(8, 0).plusDays(7).minusMinutes(1)));
        assertEquals(2, archivio.getPrenotazioni().size());
    }

    @Test
    public void testInserisciSingolaNelPassato() {
        // valore limite: inizia un minuto prima dell'istante corrente
        Prenotazione p = lezione(p3, rossi, ADESSO.minusMinutes(1), ADESSO.plusHours(1));
        assertThrows(OperazioneNonConsentitaException.class, () -> gestore.inserisciSingola(p));
        assertTrue(archivio.getPrenotazioni().isEmpty());
        assertEquals(0, persistenza.getSalvataggi());
    }

    @Test
    public void testInserisciSingolaDatiNonValidi() {
        LocalDateTime inizio = DOMANI.atTime(9, 0);
        LocalDateTime fine = DOMANI.atTime(11, 0);
        // valore limite: fine uguale all'inizio
        assertThrows(DatiNonValidiException.class, () -> gestore.inserisciSingola(lezione(p3, rossi, inizio, inizio)));
        // fine prima dell'inizio
        assertThrows(DatiNonValidiException.class, () -> gestore.inserisciSingola(lezione(p3, rossi, fine, inizio)));
        // valore limite: durata di esattamente sette giorni
        assertThrows(DatiNonValidiException.class, () -> gestore.inserisciSingola(lezione(p3, rossi, inizio, inizio.plusDays(7))));
        // campi mancanti
        assertThrows(DatiNonValidiException.class, () -> gestore.inserisciSingola(lezione(null, rossi, inizio, fine)));
        assertThrows(DatiNonValidiException.class, () -> gestore.inserisciSingola(lezione(p3, null, inizio, fine)));
        assertThrows(DatiNonValidiException.class, () -> gestore.inserisciSingola(lezione(p3, rossi, null, fine)));
        assertThrows(DatiNonValidiException.class, () -> gestore.inserisciSingola(lezione(p3, rossi, inizio, null)));
        assertThrows(DatiNonValidiException.class, () -> gestore.inserisciSingola(new Prenotazione(p3, rossi, null, "Ingegneria del Software", inizio, fine)));
        // denominazione null, vuota o di soli spazi
        assertThrows(DatiNonValidiException.class, () -> gestore.inserisciSingola(new Prenotazione(p3, rossi, TipoAttivita.LEZIONE, null, inizio, fine)));
        assertThrows(DatiNonValidiException.class, () -> gestore.inserisciSingola(new Prenotazione(p3, rossi, TipoAttivita.LEZIONE, "", inizio, fine)));
        assertThrows(DatiNonValidiException.class, () -> gestore.inserisciSingola(new Prenotazione(p3, rossi, TipoAttivita.LEZIONE, "   ", inizio, fine)));

        assertTrue(archivio.getPrenotazioni().isEmpty());
        assertEquals(0, persistenza.getSalvataggi());
    }

    @Test
    public void testInserisciSingolaAulaODocenteEliminati() {
        p4.setEliminata(true);
        verdi.setEliminato(true);
        // aula eliminata
        assertThrows(DatiNonValidiException.class, () -> gestore.inserisciSingola(lezione(p4, rossi, DOMANI.atTime(9, 0), DOMANI.atTime(11, 0))));
        // docente eliminato
        assertThrows(DatiNonValidiException.class, () -> gestore.inserisciSingola(lezione(p3, verdi, DOMANI.atTime(9, 0), DOMANI.atTime(11, 0))));
        assertTrue(archivio.getPrenotazioni().isEmpty());
    }

    @Test
    public void testInserisciSingolaSovrapposizioneAula() throws Exception {
        Prenotazione esistente = lezione(p3, rossi, DOMANI.atTime(9, 0), DOMANI.atTime(11, 0));
        gestore.inserisciSingola(esistente);

        // stessa aula, altro docente, si sovrappone in parte --> conflitto solo sull'aula
        Prenotazione nuova = lezione(p3, verdi, DOMANI.atTime(10, 0), DOMANI.atTime(12, 0));
        SovrapposizioneException e = assertThrows(SovrapposizioneException.class, () -> gestore.inserisciSingola(nuova));
        assertEquals(1, e.getConflittiAula().size());
        assertSame(esistente, e.getConflittiAula().get(0));
        assertTrue(e.getConflittiDocente().isEmpty());

        assertFalse(archivio.getPrenotazioni().contains(nuova));
        assertEquals(1, persistenza.getSalvataggi());
    }

    @Test
    public void testInserisciSingolaSovrapposizioneDocente() throws Exception {
        Prenotazione esistente = lezione(p3, rossi, DOMANI.atTime(9, 0), DOMANI.atTime(11, 0));
        gestore.inserisciSingola(esistente);

        // stesso docente, altra aula --> conflitto solo sul docente
        Prenotazione nuova = lezione(p4, rossi, DOMANI.atTime(8, 0), DOMANI.atTime(10, 0));
        SovrapposizioneException e = assertThrows(SovrapposizioneException.class, () -> gestore.inserisciSingola(nuova));
        assertTrue(e.getConflittiAula().isEmpty());
        assertEquals(1, e.getConflittiDocente().size());
        assertSame(esistente, e.getConflittiDocente().get(0));
    }

    @Test
    public void testInserisciSingolaSovrapposizioneAulaEDocente() throws Exception {
        Prenotazione esistente = lezione(p3, rossi, DOMANI.atTime(9, 0), DOMANI.atTime(11, 0));
        gestore.inserisciSingola(esistente);

        // stessa aula e stesso docente --> la prenotazione esistente compare in tutte e due le liste
        Prenotazione nuova = lezione(p3, rossi, DOMANI.atTime(9, 30), DOMANI.atTime(10, 30));
        SovrapposizioneException e = assertThrows(SovrapposizioneException.class, () -> gestore.inserisciSingola(nuova));
        assertTrue(e.getConflittiAula().contains(esistente));
        assertTrue(e.getConflittiDocente().contains(esistente));
    }

    @Test
    public void testInserisciSingolaConsecutive() throws Exception {
        gestore.inserisciSingola(lezione(p3, rossi, DOMANI.atTime(9, 0), DOMANI.atTime(11, 0)));

        // valore limite: stessa aula e stesso docente, inizia quando l'altra finisce --> nessun conflitto
        gestore.inserisciSingola(lezione(p3, rossi, DOMANI.atTime(11, 0), DOMANI.atTime(13, 0)));
        // valore limite: finisce quando l'altra inizia --> nessun conflitto
        gestore.inserisciSingola(lezione(p3, rossi, DOMANI.atTime(7, 0), DOMANI.atTime(9, 0)));
        assertEquals(3, archivio.getPrenotazioni().size());
    }

    @Test
    public void testInserisciSingolaSalvataggioFallito() {
        persistenza.setFallisci(true);
        Prenotazione p = lezione(p3, rossi, DOMANI.atTime(9, 0), DOMANI.atTime(11, 0));
        assertThrows(PersistenzaException.class, () -> gestore.inserisciSingola(p));
        // l'operazione viene annullata: la prenotazione non è registrata
        assertTrue(archivio.getPrenotazioni().isEmpty());
    }

    @Test
    public void testInserisciRicorrente() throws Exception {
        // martedì 12, 19 e 26 gennaio: la data di termine è inclusa
        Prenotazione prima = lezione(p3, rossi, DOMANI.atTime(9, 0), DOMANI.atTime(11, 0));
        gestore.inserisciRicorrente(prima, LocalDate.of(2027, 1, 26));

        List<Prenotazione> tutte = archivio.getPrenotazioni();
        assertEquals(3, tutte.size());
        assertTrue(tutte.contains(prima));
        assertTrue(tutte.contains(lezione(p3, rossi, LocalDateTime.of(2027, 1, 19, 9, 0), LocalDateTime.of(2027, 1, 19, 11, 0))));
        assertTrue(tutte.contains(lezione(p3, rossi, LocalDateTime.of(2027, 1, 26, 9, 0), LocalDateTime.of(2027, 1, 26, 11, 0))));

        // tutte le occorrenze appartengono alla stessa serie e hanno gli stessi dati della prima
        assertNotNull(prima.getSerie());
        for (Prenotazione p : tutte) {
            assertSame(prima.getSerie(), p.getSerie());
            assertSame(rossi, p.getDocente());
            assertEquals(TipoAttivita.LEZIONE, p.getTipo());
            assertEquals("Ingegneria del Software", p.getDenominazione());
            assertEquals(prima.getFine().toLocalTime(), p.getFine().toLocalTime());
        }
        // un solo salvataggio per tutta la serie
        assertEquals(1, persistenza.getSalvataggi());
    }

    @Test
    public void testInserisciRicorrenteValoriLimite() throws Exception {
        // data di termine il giorno prima della terza occorrenza --> solo due occorrenze
        gestore.inserisciRicorrente(lezione(p3, rossi, DOMANI.atTime(9, 0), DOMANI.atTime(11, 0)), LocalDate.of(2027, 1, 25));
        assertEquals(2, archivio.getPrenotazioni().size());

        // data di termine uguale al giorno della prima --> una sola occorrenza, comunque associata a una serie
        Prenotazione unica = lezione(p4, verdi, DOMANI.atTime(14, 0), DOMANI.atTime(16, 0));
        gestore.inserisciRicorrente(unica, DOMANI);
        assertEquals(3, archivio.getPrenotazioni().size());
        assertNotNull(unica.getSerie());
    }

    @Test
    public void testInserisciRicorrenteDataTermineNonValida() {
        Prenotazione prima = lezione(p3, rossi, DOMANI.atTime(9, 0), DOMANI.atTime(11, 0));
        // data di termine mancante
        assertThrows(DatiNonValidiException.class, () -> gestore.inserisciRicorrente(prima, null));
        // valore limite: data di termine il giorno prima della prima occorrenza
        assertThrows(DatiNonValidiException.class, () -> gestore.inserisciRicorrente(prima, DOMANI.minusDays(1)));

        assertTrue(archivio.getPrenotazioni().isEmpty());
        assertNull(prima.getSerie());
    }

    @Test
    public void testInserisciRicorrenteNelPassato() {
        Prenotazione prima = lezione(p3, rossi, ADESSO.minusDays(1), ADESSO.minusDays(1).plusHours(2));
        assertThrows(OperazioneNonConsentitaException.class, () -> gestore.inserisciRicorrente(prima, LocalDate.of(2027, 1, 31)));
        assertTrue(archivio.getPrenotazioni().isEmpty());
        assertNull(prima.getSerie());
    }

    @Test
    public void testInserisciRicorrenteConflittoSuUnaOccorrenza() throws Exception {
        // P3 è già occupata martedì 26 gennaio: la terza occorrenza è in conflitto
        Prenotazione esistente = lezione(p3, verdi, LocalDateTime.of(2027, 1, 26, 10, 0), LocalDateTime.of(2027, 1, 26, 12, 0));
        gestore.inserisciSingola(esistente);

        Prenotazione prima = lezione(p3, rossi, DOMANI.atTime(9, 0), DOMANI.atTime(11, 0));
        SovrapposizioneException e = assertThrows(SovrapposizioneException.class, () -> gestore.inserisciRicorrente(prima, LocalDate.of(2027, 2, 2)));
        assertTrue(e.getConflittiAula().contains(esistente));

        // basta un conflitto per rifiutare l'intera serie: nell'archivio resta solo la prenotazione esistente
        assertEquals(1, archivio.getPrenotazioni().size());
        assertTrue(archivio.getPrenotazioni().contains(esistente));
        assertNull(prima.getSerie());
        assertEquals(1, persistenza.getSalvataggi());
    }

    @Test
    public void testInserisciRicorrenteSalvataggioFallito() {
        persistenza.setFallisci(true);
        Prenotazione prima = lezione(p3, rossi, DOMANI.atTime(9, 0), DOMANI.atTime(11, 0));
        assertThrows(PersistenzaException.class, () -> gestore.inserisciRicorrente(prima, LocalDate.of(2027, 1, 26)));
        // nessuna occorrenza viene registrata
        assertTrue(archivio.getPrenotazioni().isEmpty());
        assertNull(prima.getSerie());
    }

    @Test
    public void testCancella() throws Exception {
        Prenotazione p = lezione(p3, rossi, DOMANI.atTime(9, 0), DOMANI.atTime(11, 0));
        gestore.inserisciSingola(p);

        gestore.cancella(p);
        assertFalse(archivio.getPrenotazioni().contains(p));
        assertEquals(2, persistenza.getSalvataggi());
    }

    @Test
    public void testCancellaOccorrenzaDiUnaSerie() throws Exception {
        Prenotazione prima = lezione(p3, rossi, DOMANI.atTime(9, 0), DOMANI.atTime(11, 0));
        gestore.inserisciRicorrente(prima, LocalDate.of(2027, 1, 26));

        // si cancella solo la prima occorrenza: le altre due restano, sempre nella stessa serie
        gestore.cancella(prima);
        assertEquals(2, archivio.getPrenotazioni().size());
        assertFalse(archivio.getPrenotazioni().contains(prima));
        for (Prenotazione p : archivio.getPrenotazioni()) {
            assertSame(prima.getSerie(), p.getSerie());
        }
    }

    @Test
    public void testCancellaGiaIniziata() {
        // le prenotazioni passate si mettono direttamente nell'archivio, perché il gestore non le accetterebbe
        // valore limite: iniziata esattamente adesso --> in corso, non si cancella
        Prenotazione appenaIniziata = lezione(p3, rossi, ADESSO, ADESSO.plusHours(2));
        // in corso da un'ora
        Prenotazione inCorso = lezione(p4, verdi, ADESSO.minusHours(1), ADESSO.plusHours(1));
        // conclusa
        Prenotazione conclusa = lezione(p3, rossi, ADESSO.minusDays(1), ADESSO.minusDays(1).plusHours(2));
        archivio.aggiungiPrenotazione(appenaIniziata);
        archivio.aggiungiPrenotazione(inCorso);
        archivio.aggiungiPrenotazione(conclusa);

        assertThrows(OperazioneNonConsentitaException.class, () -> gestore.cancella(appenaIniziata));
        assertThrows(OperazioneNonConsentitaException.class, () -> gestore.cancella(inCorso));
        assertThrows(OperazioneNonConsentitaException.class, () -> gestore.cancella(conclusa));
        assertEquals(3, archivio.getPrenotazioni().size());
        assertEquals(0, persistenza.getSalvataggi());
    }

    @Test
    public void testCancellaSalvataggioFallito() throws Exception {
        Prenotazione p = lezione(p3, rossi, DOMANI.atTime(9, 0), DOMANI.atTime(11, 0));
        gestore.inserisciSingola(p);
        persistenza.setFallisci(true);

        assertThrows(PersistenzaException.class, () -> gestore.cancella(p));
        // l'operazione viene annullata: la prenotazione è ancora presente
        assertTrue(archivio.getPrenotazioni().contains(p));
    }

    @Test
    public void testGetOccorrenzeFuture() throws Exception {
        // serie di tre martedì, inserita adesso
        Prenotazione prima = lezione(p3, rossi, DOMANI.atTime(9, 0), DOMANI.atTime(11, 0));
        gestore.inserisciRicorrente(prima, LocalDate.of(2027, 1, 26));

        // adesso tutte e tre sono future, in ordine cronologico
        List<Prenotazione> future = gestore.getOccorrenzeFuture(prima);
        assertEquals(3, future.size());
        assertSame(prima, future.get(0));
        assertTrue(future.get(0).getInizio().isBefore(future.get(1).getInizio()));
        assertTrue(future.get(1).getInizio().isBefore(future.get(2).getInizio()));

        // il tempo passa: martedì 12 alle 10 la prima occorrenza è in corso --> restano due occorrenze future
        GestorePrenotazioni dopo = new GestorePrenotazioni(archivio, persistenza, orologioFermo(DOMANI.atTime(10, 0)));
        future = dopo.getOccorrenzeFuture(prima);
        assertEquals(2, future.size());
        assertEquals(LocalDateTime.of(2027, 1, 19, 9, 0), future.get(0).getInizio());
        assertEquals(LocalDateTime.of(2027, 1, 26, 9, 0), future.get(1).getInizio());
    }

    @Test
    public void testGetOccorrenzeFutureAltreSerieEscluse() throws Exception {
        // due serie diverse con le stesse date ma in aule diverse: si contano solo le occorrenze della serie di p
        Prenotazione serieP3 = lezione(p3, rossi, DOMANI.atTime(9, 0), DOMANI.atTime(11, 0));
        Prenotazione serieP4 = lezione(p4, verdi, DOMANI.atTime(9, 0), DOMANI.atTime(11, 0));
        gestore.inserisciRicorrente(serieP3, LocalDate.of(2027, 1, 19));
        gestore.inserisciRicorrente(serieP4, LocalDate.of(2027, 1, 26));

        assertEquals(2, gestore.getOccorrenzeFuture(serieP3).size());
        assertEquals(3, gestore.getOccorrenzeFuture(serieP4).size());
    }

    @Test
    public void testCancellaOccorrenzeFuture() throws Exception {
        Prenotazione prima = lezione(p3, rossi, DOMANI.atTime(9, 0), DOMANI.atTime(11, 0));
        gestore.inserisciRicorrente(prima, LocalDate.of(2027, 1, 26));
        Prenotazione seconda = null;
        for (Prenotazione p : archivio.getPrenotazioni()) {
            if (p.getInizio().equals(LocalDateTime.of(2027, 1, 19, 9, 0))) {
                seconda = p;
            }
        }
        assertNotNull(seconda);

        // martedì 12 alle 10 la prima occorrenza è in corso: si cancellano solo le altre due
        GestorePrenotazioni dopo = new GestorePrenotazioni(archivio, persistenza, orologioFermo(DOMANI.atTime(10, 0)));
        int cancellate = dopo.cancellaOccorrenzeFuture(seconda);

        assertEquals(2, cancellate);
        assertEquals(1, archivio.getPrenotazioni().size());
        assertTrue(archivio.getPrenotazioni().contains(prima));
        assertEquals(2, persistenza.getSalvataggi());
    }

    @Test
    public void testCancellaOccorrenzeFutureNessunaFutura() throws Exception {
        Prenotazione prima = lezione(p3, rossi, DOMANI.atTime(9, 0), DOMANI.atTime(11, 0));
        gestore.inserisciRicorrente(prima, LocalDate.of(2027, 1, 19));

        // a febbraio la serie è tutta conclusa --> zero, l'archivio non cambia e non viene salvato
        GestorePrenotazioni dopo = new GestorePrenotazioni(archivio, persistenza, orologioFermo(LocalDateTime.of(2027, 2, 1, 10, 0)));
        assertEquals(0, dopo.cancellaOccorrenzeFuture(prima));
        assertEquals(2, archivio.getPrenotazioni().size());
        assertEquals(1, persistenza.getSalvataggi());
    }

    @Test
    public void testCancellaOccorrenzeFutureSenzaSerie() throws Exception {
        Prenotazione singola = lezione(p3, rossi, DOMANI.atTime(9, 0), DOMANI.atTime(11, 0));
        gestore.inserisciSingola(singola);

        // una prenotazione singola non appartiene a nessuna serie
        assertThrows(OperazioneNonConsentitaException.class, () -> gestore.cancellaOccorrenzeFuture(singola));
        assertTrue(archivio.getPrenotazioni().contains(singola));
    }

    @Test
    public void testCancellaOccorrenzeFutureSalvataggioFallito() throws Exception {
        Prenotazione prima = lezione(p3, rossi, DOMANI.atTime(9, 0), DOMANI.atTime(11, 0));
        gestore.inserisciRicorrente(prima, LocalDate.of(2027, 1, 26));
        persistenza.setFallisci(true);

        assertThrows(PersistenzaException.class, () -> gestore.cancellaOccorrenzeFuture(prima));
        // nessuna occorrenza viene cancellata
        assertEquals(3, archivio.getPrenotazioni().size());
    }

}

