/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */

package service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import model.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/**
 *
 * @author gkaro
 */
public class OperazioneNonConsentitaExceptionTest {

 private Prenotazione prima;
    private Prenotazione seconda;

    public OperazioneNonConsentitaExceptionTest() {

    }

    @BeforeEach
    public void setUp() {
        Aula aula = new Aula("P3", "Aula P3", "Edificio E", 1, 120);
        Docente docente = new Docente("mariorossi@unisa.it", "Mario", "Rossi");
        prima = new Prenotazione(aula, docente, TipoAttivita.LEZIONE, "Ingegneria del Software",
                LocalDateTime.of(2027, 1, 12, 9, 0), LocalDateTime.of(2027, 1, 12, 11, 0));
        seconda = new Prenotazione(aula, docente, TipoAttivita.LEZIONE, "Ingegneria del Software",
                LocalDateTime.of(2027, 1, 19, 9, 0), LocalDateTime.of(2027, 1, 19, 11, 0));
    }

    @Test
    public void testCostruttoreSoloMessaggio() {
        OperazioneNonConsentitaException e = new OperazioneNonConsentitaException("Prenotazione già iniziata");
        assertEquals("Prenotazione già iniziata", e.getMessage());
        // senza prenotazioni la lista è vuota, non null
        assertNotNull(e.getPrenotazioniCoinvolte());
        assertTrue(e.getPrenotazioniCoinvolte().isEmpty());
    }

    @Test
    public void testCostruttoreConPrenotazioni() {
        List<Prenotazione> coinvolte = new ArrayList<>();
        coinvolte.add(prima);
        coinvolte.add(seconda);
        OperazioneNonConsentitaException e = new OperazioneNonConsentitaException("Aula con prenotazioni future", coinvolte);

        assertEquals("Aula con prenotazioni future", e.getMessage());
        // stesse prenotazioni, nello stesso ordine
        assertEquals(2, e.getPrenotazioniCoinvolte().size());
        assertSame(prima, e.getPrenotazioniCoinvolte().get(0));
        assertSame(seconda, e.getPrenotazioniCoinvolte().get(1));
    }

    @Test
    public void testGetPrenotazioniCoinvolte() {
        List<Prenotazione> coinvolte = new ArrayList<>();
        coinvolte.add(prima);
        OperazioneNonConsentitaException e = new OperazioneNonConsentitaException("Docente con prenotazioni future", coinvolte);

        // la lista restituita non è modificabile, in tutti e due i costruttori
        assertThrows(UnsupportedOperationException.class, () -> e.getPrenotazioniCoinvolte().add(seconda));
        OperazioneNonConsentitaException soloMessaggio = new OperazioneNonConsentitaException("Prenotazione nel passato");
        assertThrows(UnsupportedOperationException.class, () -> soloMessaggio.getPrenotazioniCoinvolte().add(seconda));
    }

}
