
package service;

import java.time.Clock;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.ZoneId;
import java.util.List;
import model.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class ConsultazionePrenotazioniTest {

    // istante corrente fisso: lunedì 11 gennaio 2027 alle 10:00
    private static final LocalDateTime ADESSO = LocalDateTime.of(2027, 1, 11, 10, 0);
    // giorno usato per la ricerca delle aule libere: martedì 12 gennaio 2027
    private static final LocalDate GIORNO = LocalDate.of(2027, 1, 12);

    private Archivio archivio;
    private ConsultazionePrenotazioni consultazione;
    private Aula p3;
    private Aula p4;
    private Aula eliminata;
    private Docente rossi;
    private Docente verdi;

    public ConsultazionePrenotazioniTest() {

    }

    @BeforeEach
    public void setUp() {
        archivio = new Archivio();
        // l'orologio è fermo su ADESSO, così il risultato non dipende da quando si eseguono i test
        ZoneId zona = ZoneId.systemDefault();
        Clock orologio = Clock.fixed(ADESSO.atZone(zona).toInstant(), zona);
        consultazione = new ConsultazionePrenotazioni(archivio, orologio);

        p3 = new Aula("P3", "Aula P3", "Edificio E", 1, 120);
        p4 = new Aula("P4", "Aula P4", "Edificio E", 1, 30);
        eliminata = new Aula("P5", "Aula P5", "Edificio E", 1, 200);
        eliminata.setEliminata(true);
        rossi = new Docente("mariorossi@unisa.it", "Mario", "Rossi");
        verdi = new Docente("luigiverdi@unisa.it", "Luigi", "Verdi");
        archivio.aggiungiAula(p3);
        archivio.aggiungiAula(p4);
        archivio.aggiungiAula(eliminata);
        archivio.aggiungiDocente(rossi);
        archivio.aggiungiDocente(verdi);
    }

    // crea una lezione e la mette direttamente nell'archivio, senza passare dai controlli del gestore
    private Prenotazione registra(Aula aula, Docente docente, LocalDateTime inizio, LocalDateTime fine) {
        Prenotazione p = new Prenotazione(aula, docente, TipoAttivita.LEZIONE, "Ingegneria del Software", inizio, fine);
        archivio.aggiungiPrenotazione(p);
        return p;
    }

    @Test
    public void testGetPrenotazioniOrdinate() {
        // le prenotazioni vengono inserite in disordine
        Prenotazione terza = registra(p3, rossi, GIORNO.atTime(15, 0), GIORNO.atTime(17, 0));
        Prenotazione prima = registra(p4, verdi, GIORNO.atTime(9, 0), GIORNO.atTime(11, 0));
        Prenotazione seconda = registra(p3, rossi, GIORNO.atTime(11, 0), GIORNO.atTime(13, 0));

        List<Prenotazione> ordinate = consultazione.getPrenotazioniOrdinate();
        assertEquals(3, ordinate.size());
        assertSame(prima, ordinate.get(0));
        assertSame(seconda, ordinate.get(1));
        assertSame(terza, ordinate.get(2));
    }

    @Test
    public void testGetPrenotazioniOrdinateArchivioVuoto() {
        // senza prenotazioni --> lista vuota, non null
        List<Prenotazione> ordinate = consultazione.getPrenotazioniOrdinate();
        assertNotNull(ordinate);
        assertTrue(ordinate.isEmpty());
    }

    @Test
    public void testFiltraPerAula() {
        Prenotazione seconda = registra(p3, rossi, GIORNO.atTime(15, 0), GIORNO.atTime(17, 0));
        registra(p4, rossi, GIORNO.atTime(9, 0), GIORNO.atTime(11, 0));
        Prenotazione prima = registra(p3, verdi, GIORNO.atTime(9, 0), GIORNO.atTime(11, 0));

        // tutte e sole le prenotazioni di P3, in ordine di inizio
        List<Prenotazione> diP3 = consultazione.filtraPerAula(p3);
        assertEquals(2, diP3.size());
        assertSame(prima, diP3.get(0));
        assertSame(seconda, diP3.get(1));

        // aula senza prenotazioni --> lista vuota
        assertTrue(consultazione.filtraPerAula(eliminata).isEmpty());
    }

    @Test
    public void testFiltraPerAulaEliminata() {
        // anche un'aula eliminata si può filtrare, per consultare lo storico
        Prenotazione conclusa = registra(eliminata, rossi, ADESSO.minusDays(7), ADESSO.minusDays(7).plusHours(2));
        List<Prenotazione> storico = consultazione.filtraPerAula(eliminata);
        assertEquals(1, storico.size());
        assertSame(conclusa, storico.get(0));
    }

    @Test
    public void testFiltraPerDocente() {
        Prenotazione seconda = registra(p4, rossi, GIORNO.atTime(15, 0), GIORNO.atTime(17, 0));
        registra(p3, verdi, GIORNO.atTime(9, 0), GIORNO.atTime(11, 0));
        Prenotazione prima = registra(p3, rossi, GIORNO.atTime(11, 0), GIORNO.atTime(13, 0));

        // tutte e sole le prenotazioni di Rossi, in ordine di inizio
        List<Prenotazione> diRossi = consultazione.filtraPerDocente(rossi);
        assertEquals(2, diRossi.size());
        assertSame(prima, diRossi.get(0));
        assertSame(seconda, diRossi.get(1));

        // docente senza prenotazioni --> lista vuota
        Docente senzaPrenotazioni = new Docente("annabianchi@unisa.it", "Anna", "Bianchi");
        assertTrue(consultazione.filtraPerDocente(senzaPrenotazioni).isEmpty());
    }

    @Test
    public void testGetPrenotazioniNonConcluseAula() {
        // conclusa ieri --> esclusa
        registra(p3, rossi, ADESSO.minusDays(1), ADESSO.minusDays(1).plusHours(2));
        // valore limite: finisce esattamente adesso --> conclusa, esclusa
        registra(p3, rossi, ADESSO.minusHours(2), ADESSO);
        // futura --> inclusa
        Prenotazione futura = registra(p3, rossi, ADESSO.plusDays(1), ADESSO.plusDays(1).plusHours(2));
        // valore limite: iniziata esattamente adesso --> in corso, inclusa
        Prenotazione inCorso = registra(p3, verdi, ADESSO, ADESSO.plusHours(2));
        // altra aula --> esclusa
        registra(p4, rossi, ADESSO.plusDays(1), ADESSO.plusDays(1).plusHours(2));

        List<Prenotazione> nonConcluse = consultazione.getPrenotazioniNonConcluse(p3);
        assertEquals(2, nonConcluse.size());
        assertSame(inCorso, nonConcluse.get(0));
        assertSame(futura, nonConcluse.get(1));
    }

    @Test
    public void testGetPrenotazioniNonConcluseDocente() {
        // conclusa --> esclusa
        registra(p3, rossi, ADESSO.minusDays(1), ADESSO.minusDays(1).plusHours(2));
        // in corso da un'ora --> inclusa
        Prenotazione inCorso = registra(p4, rossi, ADESSO.minusHours(1), ADESSO.plusHours(1));
        // futura --> inclusa
        Prenotazione futura = registra(p3, rossi, ADESSO.plusDays(2), ADESSO.plusDays(2).plusHours(2));
        // altro docente --> esclusa
        registra(p3, verdi, ADESSO.plusDays(1), ADESSO.plusDays(1).plusHours(2));

        List<Prenotazione> nonConcluse = consultazione.getPrenotazioniNonConcluse(rossi);
        assertEquals(2, nonConcluse.size());
        assertSame(inCorso, nonConcluse.get(0));
        assertSame(futura, nonConcluse.get(1));

        // solo prenotazioni concluse --> lista vuota
        Docente soloPassato = new Docente("annabianchi@unisa.it", "Anna", "Bianchi");
        registra(p4, soloPassato, ADESSO.minusDays(3), ADESSO.minusDays(3).plusHours(2));
        assertTrue(consultazione.getPrenotazioniNonConcluse(soloPassato).isEmpty());
    }

    @Test
    public void testCercaAuleDisponibili() throws DatiNonValidiException {
        // P3 è occupata dalle 10 alle 12, P4 è sempre libera, P5 è eliminata
        registra(p3, rossi, GIORNO.atTime(10, 0), GIORNO.atTime(12, 0));

        // fascia che si sovrappone in parte (11-13) --> solo P4
        List<Aula> libere = consultazione.cercaAuleDisponibili(GIORNO, LocalTime.of(11, 0), LocalTime.of(13, 0));
        assertEquals(1, libere.size());
        assertTrue(libere.contains(p4));

        // fascia che contiene la prenotazione (9-13) --> solo P4
        libere = consultazione.cercaAuleDisponibili(GIORNO, LocalTime.of(9, 0), LocalTime.of(13, 0));
        assertEquals(1, libere.size());
        assertTrue(libere.contains(p4));

        // valore limite: fascia che inizia quando la prenotazione finisce (12-14) --> P3 e P4
        libere = consultazione.cercaAuleDisponibili(GIORNO, LocalTime.of(12, 0), LocalTime.of(14, 0));
        assertEquals(2, libere.size());
        assertTrue(libere.contains(p3));
        assertTrue(libere.contains(p4));

        // valore limite: fascia che finisce quando la prenotazione inizia (8-10) --> P3 e P4
        libere = consultazione.cercaAuleDisponibili(GIORNO, LocalTime.of(8, 0), LocalTime.of(10, 0));
        assertEquals(2, libere.size());

        // stessa fascia, giorno dopo --> P3 e P4
        libere = consultazione.cercaAuleDisponibili(GIORNO.plusDays(1), LocalTime.of(10, 0), LocalTime.of(12, 0));
        assertEquals(2, libere.size());

        // l'aula eliminata non compare mai
        assertFalse(libere.contains(eliminata));
    }

    @Test
    public void testCercaAuleDisponibiliPrenotazioneSuPiuGiorni() throws DatiNonValidiException {
        // una prenotazione può durare più giorni: P3 è occupata dalla sera dell'11 alla mattina del 13
        registra(p3, rossi, GIORNO.minusDays(1).atTime(20, 0), GIORNO.plusDays(1).atTime(8, 0));

        List<Aula> libere = consultazione.cercaAuleDisponibili(GIORNO, LocalTime.of(14, 0), LocalTime.of(16, 0));
        assertEquals(1, libere.size());
        assertTrue(libere.contains(p4));
    }

    @Test
    public void testCercaAuleDisponibiliNessunaLibera() throws DatiNonValidiException {
        registra(p3, rossi, GIORNO.atTime(9, 0), GIORNO.atTime(13, 0));
        registra(p4, verdi, GIORNO.atTime(10, 0), GIORNO.atTime(11, 0));

        // nessuna aula libera --> lista vuota, non null
        List<Aula> libere = consultazione.cercaAuleDisponibili(GIORNO, LocalTime.of(10, 0), LocalTime.of(12, 0));
        assertNotNull(libere);
        assertTrue(libere.isEmpty());
    }

    @Test
    public void testCercaAuleDisponibiliDatiNonValidi() {
        // valore limite: fine uguale all'inizio
        assertThrows(DatiNonValidiException.class, () -> consultazione.cercaAuleDisponibili(GIORNO, LocalTime.of(10, 0), LocalTime.of(10, 0)));
        // fine prima dell'inizio
        assertThrows(DatiNonValidiException.class, () -> consultazione.cercaAuleDisponibili(GIORNO, LocalTime.of(12, 0), LocalTime.of(10, 0)));
        // parametri null
        assertThrows(DatiNonValidiException.class, () -> consultazione.cercaAuleDisponibili(null, LocalTime.of(10, 0), LocalTime.of(12, 0)));
        assertThrows(DatiNonValidiException.class, () -> consultazione.cercaAuleDisponibili(GIORNO, null, LocalTime.of(12, 0)));
        assertThrows(DatiNonValidiException.class, () -> consultazione.cercaAuleDisponibili(GIORNO, LocalTime.of(10, 0), null));
    }

    @Test
    public void testCercaAuleDisponibiliDataPassata() throws DatiNonValidiException {
        // la ricerca è ammessa anche per una data passata
        List<Aula> libere = consultazione.cercaAuleDisponibili(ADESSO.toLocalDate().minusDays(30), LocalTime.of(10, 0), LocalTime.of(12, 0));
        assertEquals(2, libere.size());
    }

    @Test
    public void testCercaAuleDisponibiliConCapienza() throws DatiNonValidiException {
        // P3 ha 120 posti, P4 ne ha 30, entrambe libere
        // valore limite: capienza minima uguale a quella di P3 --> P3 inclusa
        List<Aula> libere = consultazione.cercaAuleDisponibili(GIORNO, LocalTime.of(10, 0), LocalTime.of(12, 0), 120);
        assertEquals(1, libere.size());
        assertTrue(libere.contains(p3));

        // valore limite: un posto in più --> nessuna
        libere = consultazione.cercaAuleDisponibili(GIORNO, LocalTime.of(10, 0), LocalTime.of(12, 0), 121);
        assertTrue(libere.isEmpty());

        // valore limite: capienza minima 1 --> tutte e due
        libere = consultazione.cercaAuleDisponibili(GIORNO, LocalTime.of(10, 0), LocalTime.of(12, 0), 1);
        assertEquals(2, libere.size());

        // P3 occupata --> con 30 posti resta solo P4
        registra(p3, rossi, GIORNO.atTime(10, 0), GIORNO.atTime(12, 0));
        libere = consultazione.cercaAuleDisponibili(GIORNO, LocalTime.of(10, 0), LocalTime.of(12, 0), 30);
        assertEquals(1, libere.size());
        assertTrue(libere.contains(p4));
    }

    @Test
    public void testCercaAuleDisponibiliCapienzaNonValida() {
        // valore limite: zero non è un intero positivo
        assertThrows(DatiNonValidiException.class, () -> consultazione.cercaAuleDisponibili(GIORNO, LocalTime.of(10, 0), LocalTime.of(12, 0), 0));
        assertThrows(DatiNonValidiException.class, () -> consultazione.cercaAuleDisponibili(GIORNO, LocalTime.of(10, 0), LocalTime.of(12, 0), -5));
    }

    @Test
    public void testGetAulePerFiltro() {
        // nel filtro compaiono tutte le aule, anche quelle eliminate
        List<Aula> aule = consultazione.getAulePerFiltro();
        assertEquals(3, aule.size());
        assertTrue(aule.contains(eliminata));
    }

    @Test
    public void testGetDocentiPerFiltro() {
        // nel filtro compaiono tutti i docenti, anche quelli eliminati
        rossi.setEliminato(true);
        List<Docente> docenti = consultazione.getDocentiPerFiltro();
        assertEquals(2, docenti.size());
        assertTrue(docenti.contains(rossi));
        assertTrue(docenti.contains(verdi));
    }

}
