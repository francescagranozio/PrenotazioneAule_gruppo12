/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */

package model;

import java.time.LocalDateTime;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/**
 *
 * @author gkaro
 */
public class PrenotazioneTest {

private Aula aula;
    private Docente docente;
    private LocalDateTime inizio;
    private LocalDateTime fine;
    private Prenotazione prenotazione;

    public PrenotazioneTest() {

    }

    @BeforeEach
    public void setUp() {
        aula = new Aula("P3", "Aula P3", "Edificio E", 1, 120);
        docente = new Docente("mariorossi@unisa.it", "Mario", "Rossi");
        inizio = LocalDateTime.of(2027, 1, 12, 9, 0);
        fine = LocalDateTime.of(2027, 1, 12, 11, 0);
        prenotazione = new Prenotazione(aula, docente, TipoAttivita.LEZIONE, "Ingegneria del Software", inizio, fine);
    }

    @Test
    public void testCostruttore() {
        // si controlla che restituisca proprio gli stessi oggetti ricevuti
        assertSame(aula, prenotazione.getAula());
        assertSame(docente, prenotazione.getDocente());
        assertEquals(TipoAttivita.LEZIONE, prenotazione.getTipo());
        assertEquals("Ingegneria del Software", prenotazione.getDenominazione());
        assertEquals(inizio, prenotazione.getInizio());
        assertEquals(fine, prenotazione.getFine());
        // una prenotazione appena creata non appartiene a nessuna serie
        assertNull(prenotazione.getSerie());
    }

    @Test
    public void testGetAula() {
        assertSame(aula, prenotazione.getAula());
    }

    @Test
    public void testGetDocente() {
        assertSame(docente, prenotazione.getDocente());
    }

    @Test
    public void testGetTipo() {
        assertEquals(TipoAttivita.LEZIONE, prenotazione.getTipo());
    }

    @Test
    public void testGetDenominazione() {
        assertEquals("Ingegneria del Software", prenotazione.getDenominazione());
    }

    @Test
    public void testGetInizio() {
        assertEquals(inizio, prenotazione.getInizio());
    }

    @Test
    public void testGetFine() {
        assertEquals(fine, prenotazione.getFine());
    }

    @Test
    public void testGetSerie() {
        assertNull(prenotazione.getSerie());
    }

    @Test
    public void testSetSerie() {
        // la prenotazione viene associata a una serie e poi l'associazione viene tolta
        SerieRicorrente serie = new SerieRicorrente(fine.toLocalDate().plusWeeks(3));
        prenotazione.setSerie(serie);
        assertSame(serie, prenotazione.getSerie());

        prenotazione.setSerie(null);
        assertNull(prenotazione.getSerie());
    }

    @Test
    public void testGetStato() {
        // prima dell'inizio --> futura
        assertEquals(StatoPrenotazione.FUTURA, prenotazione.getStato(inizio.minusDays(1)));
        // valore limite: un minuto prima dell'inizio --> ancora futura
        assertEquals(StatoPrenotazione.FUTURA, prenotazione.getStato(inizio.minusMinutes(1)));
        // valore limite: esattamente all'inizio --> in corso, perché l'inizio è incluso
        assertEquals(StatoPrenotazione.IN_CORSO, prenotazione.getStato(inizio));
        // a metà --> in corso
        assertEquals(StatoPrenotazione.IN_CORSO, prenotazione.getStato(inizio.plusHours(1)));
        // valore limite: un minuto prima della fine --> ancora in corso
        assertEquals(StatoPrenotazione.IN_CORSO, prenotazione.getStato(fine.minusMinutes(1)));
        // valore limite: esattamente alla fine --> conclusa, perché la fine è esclusa
        assertEquals(StatoPrenotazione.CONCLUSA, prenotazione.getStato(fine));
        // dopo la fine --> conclusa
        assertEquals(StatoPrenotazione.CONCLUSA, prenotazione.getStato(fine.plusDays(1)));
    }

    @Test
    public void testSiSovrappone() {
        // la prenotazione va dalle 9 alle 11
        // intervallo tutto prima --> no
        assertFalse(prenotazione.siSovrappone(inizio.minusHours(3), inizio.minusHours(1)));
        // valore limite: intervallo che finisce alle 9 --> no, sono consecutive
        assertFalse(prenotazione.siSovrappone(inizio.minusHours(2), inizio));
        // intervallo che copre l'inizio (8-10) --> sì
        assertTrue(prenotazione.siSovrappone(inizio.minusHours(1), inizio.plusHours(1)));
        // intervallo contenuto (9.30-10.30) --> sì
        assertTrue(prenotazione.siSovrappone(inizio.plusMinutes(30), fine.minusMinutes(30)));
        // stesso identico intervallo --> sì
        assertTrue(prenotazione.siSovrappone(inizio, fine));
        // intervallo che la contiene (8-12) --> sì
        assertTrue(prenotazione.siSovrappone(inizio.minusHours(1), fine.plusHours(1)));
        // intervallo che copre la fine (10-12) --> sì
        assertTrue(prenotazione.siSovrappone(fine.minusHours(1), fine.plusHours(1)));
        // valore limite: intervallo che inizia alle 11 --> no, sono consecutive
        assertFalse(prenotazione.siSovrappone(fine, fine.plusHours(2)));
        // intervallo tutto dopo --> no
        assertFalse(prenotazione.siSovrappone(fine.plusHours(1), fine.plusHours(3)));
        // stessi orari ma un altro giorno --> no
        assertFalse(prenotazione.siSovrappone(inizio.plusDays(1), fine.plusDays(1)));
    }

    @Test
    public void testEquals() {
        // stessa aula e stesso inizio, tutto il resto diverso --> uguali
        Docente altroDocente = new Docente("luigiverdi@unisa.it", "Luigi", "Verdi");
        Prenotazione stessaAulaStessoInizio = new Prenotazione(aula, altroDocente, TipoAttivita.ESAME, "Analisi I", inizio, fine.plusHours(1));
        assertTrue(prenotazione.equals(stessaAulaStessoInizio));
        assertTrue(stessaAulaStessoInizio.equals(prenotazione));

        // aula uguale per equals (codice con maiuscole diverse) ma oggetto diverso --> uguali
        Aula stessaAulaMinuscole = new Aula("p3", "Aula P3", "Edificio E", 1, 120);
        Prenotazione aulaMinuscole = new Prenotazione(stessaAulaMinuscole, docente, TipoAttivita.LEZIONE, "Ingegneria del Software", inizio, fine);
        assertTrue(prenotazione.equals(aulaMinuscole));

        // stesso inizio, aula diversa --> diverse
        Aula altraAula = new Aula("P4", "Aula P4", "Edificio E", 1, 120);
        Prenotazione aulaDiversa = new Prenotazione(altraAula, docente, TipoAttivita.LEZIONE, "Ingegneria del Software", inizio, fine);
        assertFalse(prenotazione.equals(aulaDiversa));
        assertFalse(aulaDiversa.equals(prenotazione));

        // stessa aula, inizio diverso --> diverse
        Prenotazione inizioDiverso = new Prenotazione(aula, docente, TipoAttivita.LEZIONE, "Ingegneria del Software", inizio.plusWeeks(1), fine.plusWeeks(1));
        assertFalse(prenotazione.equals(inizioDiverso));

        // sé stessa, null, oggetto di un'altra classe
        assertTrue(prenotazione.equals(prenotazione));
        assertFalse(prenotazione.equals(null));
        assertFalse(prenotazione.equals(aula));
    }

    @Test
    public void testHashCode() {
        // due prenotazioni uguali per equals devono avere lo stesso codice hash, anche se l'aula ha il codice con maiuscole diverse
        Aula stessaAulaMinuscole = new Aula("p3", "Aula P3", "Edificio E", 1, 120);
        Prenotazione uguale = new Prenotazione(stessaAulaMinuscole, docente, TipoAttivita.SEMINARIO, "Seminario", inizio, fine);
        assertEquals(prenotazione.hashCode(), uguale.hashCode());

        // il codice hash non dipende dalla serie
        int hashPrima = prenotazione.hashCode();
        prenotazione.setSerie(new SerieRicorrente(fine.toLocalDate().plusWeeks(2)));
        assertEquals(hashPrima, prenotazione.hashCode());
    }

    @Test
    public void testToString() {
        // il formato è quello documentato: tipo, denominazione, codice dell'aula, intervallo e docente
        assertEquals("LEZIONE Ingegneria del Software - aula P3, dal 2027-01-12T09:00 al 2027-01-12T11:00 - Rossi Mario", prenotazione.toString());
    }

}
