package service;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Clock;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.ZoneId;
import java.util.List;
import model.Archivio;
import model.Aula;
import model.Docente;
import model.Prenotazione;
import model.TipoAttivita;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import persistence.Persistenza;
import persistence.PersistenzaSuFile;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Test di integrazione: i service lavorano con la persistenza vera
 * (PersistenzaSuFile su un file temporaneo) invece che con PersistenzaFinta.
 * Ogni test esegue alcune operazioni, poi ricarica l'archivio dal file con una
 * nuova PersistenzaSuFile, come succede alla riapertura dell'applicazione, e
 * controlla che i dati letti siano quelli salvati.
 */
public class IntegrazioneTest {

    // istante corrente fisso: lunedì 11 gennaio 2027 alle 10:00
    private static final LocalDateTime ADESSO = LocalDateTime.of(2027, 1, 11, 10, 0);
    // martedì 12 gennaio 2027, il giorno dopo
    private static final LocalDate DOMANI = LocalDate.of(2027, 1, 12);

    private Path cartella;
    private String percorso;
    private Clock orologio;

    private Archivio archivio;
    private ConsultazionePrenotazioni consultazione;
    private GestoreAule gestoreAule;
    private GestoreDocenti gestoreDocenti;
    private GestorePrenotazioni gestorePrenotazioni;

    @BeforeEach
    public void setUp() throws Exception {
        cartella = Files.createTempDirectory("integrazione");
        percorso = cartella.resolve("archivio.dat").toString();
        ZoneId zona = ZoneId.systemDefault();
        orologio = Clock.fixed(ADESSO.atZone(zona).toInstant(), zona);
        avvia();
    }

    @AfterEach
    public void tearDown() throws IOException {
        File[] file = cartella.toFile().listFiles();
        if (file != null) {
            for (File f : file) {
                f.delete();
            }
        }
        Files.deleteIfExists(cartella);
    }

    // carica l'archivio dal file e crea i service, come fa App.start
    private void avvia() throws Exception {
        Persistenza persistenza = new PersistenzaSuFile(percorso);
        archivio = persistenza.carica();
        consultazione = new ConsultazionePrenotazioni(archivio, orologio);
        gestoreAule = new GestoreAule(archivio, persistenza, consultazione);
        gestoreDocenti = new GestoreDocenti(archivio, persistenza, consultazione);
        gestorePrenotazioni = new GestorePrenotazioni(archivio, persistenza, orologio);
    }

    private Prenotazione lezione(Aula aula, Docente docente, LocalDateTime inizio, LocalDateTime fine) {
        return new Prenotazione(aula, docente, TipoAttivita.LEZIONE, "Ingegneria del Software", inizio, fine);
    }

    @Test
    public void testPrimoAvvioSenzaFile() {
        // il file non esiste ancora: si parte da un archivio vuoto
        assertTrue(gestoreAule.getAule().isEmpty());
        assertTrue(gestoreDocenti.getDocentiOrdinati().isEmpty());
        assertTrue(consultazione.getPrenotazioniOrdinate().isEmpty());
    }

    @Test
    public void testDatiConservatiDopoRiavvio() throws Exception {
        gestoreAule.aggiungi(new Aula("P3", "Aula P3", "Edificio E", 1, 120));
        gestoreDocenti.aggiungi(new Docente("mariorossi@unisa.it", "Mario", "Rossi"));
        Aula p3 = gestoreAule.cercaPerCodice("P3");
        Docente rossi = gestoreDocenti.cercaPerEmail("mariorossi@unisa.it");
        gestorePrenotazioni.inserisciSingola(lezione(p3, rossi, DOMANI.atTime(9, 0), DOMANI.atTime(11, 0)));

        avvia();

        assertEquals(1, gestoreAule.getAule().size());
        assertEquals(1, gestoreDocenti.getDocentiOrdinati().size());
        List<Prenotazione> prenotazioni = consultazione.getPrenotazioniOrdinate();
        assertEquals(1, prenotazioni.size());
        // dopo la ricarica la prenotazione punta alla stessa aula e allo stesso docente dell'archivio
        assertSame(gestoreAule.cercaPerCodice("P3"), prenotazioni.get(0).getAula());
        assertSame(gestoreDocenti.cercaPerEmail("mariorossi@unisa.it"), prenotazioni.get(0).getDocente());
    }

    @Test
    public void testSerieRicorrenteDopoRiavvio() throws Exception {
        gestoreAule.aggiungi(new Aula("P3", "Aula P3", "Edificio E", 1, 120));
        gestoreDocenti.aggiungi(new Docente("mariorossi@unisa.it", "Mario", "Rossi"));
        Aula p3 = gestoreAule.cercaPerCodice("P3");
        Docente rossi = gestoreDocenti.cercaPerEmail("mariorossi@unisa.it");
        // ogni martedì per tre settimane
        gestorePrenotazioni.inserisciRicorrente(lezione(p3, rossi, DOMANI.atTime(9, 0), DOMANI.atTime(11, 0)),
                DOMANI.plusWeeks(2));

        avvia();

        List<Prenotazione> prenotazioni = consultazione.getPrenotazioniOrdinate();
        assertEquals(3, prenotazioni.size());
        // le occorrenze ricaricate appartengono ancora alla stessa serie
        assertNotNull(prenotazioni.get(0).getSerie());
        assertSame(prenotazioni.get(0).getSerie(), prenotazioni.get(2).getSerie());
        assertEquals(3, gestorePrenotazioni.cancellaOccorrenzeFuture(prenotazioni.get(0)));

        avvia();

        assertTrue(consultazione.getPrenotazioniOrdinate().isEmpty());
    }

    @Test
    public void testSovrapposizioneDopoRiavvio() throws Exception {
        gestoreAule.aggiungi(new Aula("P3", "Aula P3", "Edificio E", 1, 120));
        gestoreDocenti.aggiungi(new Docente("mariorossi@unisa.it", "Mario", "Rossi"));
        gestoreDocenti.aggiungi(new Docente("luigiverdi@unisa.it", "Luigi", "Verdi"));
        gestorePrenotazioni.inserisciSingola(lezione(gestoreAule.cercaPerCodice("P3"),
                gestoreDocenti.cercaPerEmail("mariorossi@unisa.it"), DOMANI.atTime(9, 0), DOMANI.atTime(11, 0)));

        avvia();

        // la prenotazione ricaricata occupa ancora l'aula
        Prenotazione sovrapposta = lezione(gestoreAule.cercaPerCodice("P3"),
                gestoreDocenti.cercaPerEmail("luigiverdi@unisa.it"), DOMANI.atTime(10, 0), DOMANI.atTime(12, 0));
        assertThrows(SovrapposizioneException.class, () -> gestorePrenotazioni.inserisciSingola(sovrapposta));
        assertTrue(consultazione.cercaAuleDisponibili(DOMANI, LocalTime.of(9, 0), LocalTime.of(10, 0)).isEmpty());
        assertEquals(1, consultazione.cercaAuleDisponibili(DOMANI, LocalTime.of(11, 0), LocalTime.of(12, 0)).size());
    }

    @Test
    public void testEliminazioneAulaConStoricoDopoRiavvio() throws Exception {
        gestoreAule.aggiungi(new Aula("P3", "Aula P3", "Edificio E", 1, 120));
        gestoreDocenti.aggiungi(new Docente("mariorossi@unisa.it", "Mario", "Rossi"));
        Aula p3 = gestoreAule.cercaPerCodice("P3");
        // prenotazione già conclusa, messa direttamente nell'archivio (il gestore non accetta il passato)
        archivio.aggiungiPrenotazione(lezione(p3, gestoreDocenti.cercaPerEmail("mariorossi@unisa.it"),
                ADESSO.minusDays(7), ADESSO.minusDays(7).plusHours(2)));
        gestoreAule.elimina(p3);

        avvia();

        // l'aula è marcata come eliminata: non compare tra le aule ma resta nello storico
        assertTrue(gestoreAule.getAule().isEmpty());
        assertEquals(1, consultazione.getPrenotazioniOrdinate().size());
        assertTrue(consultazione.getPrenotazioniOrdinate().get(0).getAula().isEliminata());
    }
}
