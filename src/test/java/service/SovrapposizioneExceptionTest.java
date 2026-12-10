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
public class SovrapposizioneExceptionTest {

private Prenotazione conflittoAula;
    private Prenotazione conflittoDocente;
    private SovrapposizioneException eccezione;

    public SovrapposizioneExceptionTest() {

    }

    @BeforeEach
    public void setUp() {
        Aula aula = new Aula("P3", "Aula P3", "Edificio E", 1, 120);
        Aula altraAula = new Aula("P4", "Aula P4", "Edificio E", 1, 80);
        Docente docente = new Docente("mariorossi@unisa.it", "Mario", "Rossi");
        Docente altroDocente = new Docente("luigiverdi@unisa.it", "Luigi", "Verdi");
        conflittoAula = new Prenotazione(aula, altroDocente, TipoAttivita.ESAME, "Analisi I",
                LocalDateTime.of(2027, 1, 12, 9, 0), LocalDateTime.of(2027, 1, 12, 11, 0));
        conflittoDocente = new Prenotazione(altraAula, docente, TipoAttivita.LEZIONE, "Ingegneria del Software",
                LocalDateTime.of(2027, 1, 12, 10, 0), LocalDateTime.of(2027, 1, 12, 12, 0));

        List<Prenotazione> conflittiAula = new ArrayList<>();
        conflittiAula.add(conflittoAula);
        List<Prenotazione> conflittiDocente = new ArrayList<>();
        conflittiDocente.add(conflittoDocente);
        eccezione = new SovrapposizioneException("Prenotazione in conflitto", conflittiAula, conflittiDocente);
    }

    @Test
    public void testCostruttore() {
        assertEquals("Prenotazione in conflitto", eccezione.getMessage());
        assertEquals(1, eccezione.getConflittiAula().size());
        assertEquals(1, eccezione.getConflittiDocente().size());
    }

    @Test
    public void testGetConflittiAula() {
        assertSame(conflittoAula, eccezione.getConflittiAula().get(0));
        // la lista restituita non è modificabile
        assertThrows(UnsupportedOperationException.class, () -> eccezione.getConflittiAula().add(conflittoDocente));
    }

    @Test
    public void testGetConflittiDocente() {
        assertSame(conflittoDocente, eccezione.getConflittiDocente().get(0));
        // la lista restituita non è modificabile
        assertThrows(UnsupportedOperationException.class, () -> eccezione.getConflittiDocente().clear());
    }

    @Test
    public void testConflittoSoloAula() {
        // valore limite: una delle due liste può essere vuota
        List<Prenotazione> conflittiAula = new ArrayList<>();
        conflittiAula.add(conflittoAula);
        SovrapposizioneException soloAula = new SovrapposizioneException("Aula occupata", conflittiAula, new ArrayList<Prenotazione>());
        assertEquals(1, soloAula.getConflittiAula().size());
        assertTrue(soloAula.getConflittiDocente().isEmpty());
    }

}
