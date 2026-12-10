/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */

package model;
import java.time.LocalDate;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/**
 *
 * @author gkaro
 */
public class SerieRicorrenteTest {

    private SerieRicorrente serie;

    public SerieRicorrenteTest() {

    }

    @BeforeEach
    public void setUp() {
        serie = new SerieRicorrente(LocalDate.of(2027, 1, 26));
    }

    @Test
    public void testCostruttore() {
        assertEquals(LocalDate.of(2027, 1, 26), serie.getDataTermine());
    }

    @Test
    public void testGetDataTermine() {
        assertEquals(LocalDate.of(2027, 1, 26), serie.getDataTermine());
    }

    @Test
    public void testEquals() {
        // la classe non ridefinisce equals: due serie con la stessa data di termine sono serie diverse
        SerieRicorrente stessaData = new SerieRicorrente(LocalDate.of(2027, 1, 26));
        assertFalse(serie.equals(stessaData));
        assertFalse(stessaData.equals(serie));

        // la serie è uguale solo a sé stessa
        assertTrue(serie.equals(serie));
        assertFalse(serie.equals(null));
    }

    @Test
    public void testToString() {
        // il formato è quello documentato: ricorrenza e data di termine
        assertEquals("Serie settimanale fino al 2027-01-26", serie.toString());
    }

}