
package model;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;


public class AulaTest {
    
    private Aula aula;
    
    public AulaTest() {
    }
    
    @BeforeEach
    public void setUp() {
        aula = new Aula("P3", "Aula P3", "Edificio E", 1, 120);
    }

    @Test
    public void testCostruttore() {
        assertEquals("P3", aula.getCodice());
        assertEquals("Aula P3", aula.getNome());
        assertEquals("Edificio E", aula.getEdificio());
        assertEquals(1, aula.getPiano());
        assertEquals(120, aula.getCapienza());
        assertFalse(aula.isEliminata());
    }

    @Test
    public void testGetCodice() {
        //N.B. il codice viene restituito come è stato registrato, maiuscole comprese. il confronto senza maiuscole avviene solo dentro equals() e hashCode()
        Aula altra = new Aula("Lab-T5", "Laboratorio T5", "Edificio F", 0, 40);
        assertEquals("Lab-T5", altra.getCodice());
    }

    @Test
    public void testGetNome() {
        assertEquals("Aula P3", aula.getNome());
    }

    @Test
    public void testSetNome() {
        aula.setNome("Aula Magna");
        assertEquals("Aula Magna", aula.getNome());
        // verifica che gli altri attributi non devono cambiare
        assertEquals("P3", aula.getCodice());
        assertEquals("Edificio E", aula.getEdificio());
        assertEquals(1, aula.getPiano());
        assertEquals(120, aula.getCapienza());
    }

    @Test
    public void testGetEdificio() {
        assertEquals("Edificio E", aula.getEdificio());
    }

    @Test
    public void testSetEdificio() {
        aula.setEdificio("Edificio F");
        assertEquals("Edificio F", aula.getEdificio());
        // gli altri attributi non devono cambiare
        assertEquals("P3", aula.getCodice());
        assertEquals("Aula P3", aula.getNome());
    }

    @Test
    public void testGetPiano() {
        assertEquals(1, aula.getPiano());
    }

    @Test
    public void testSetPiano() {
        aula.setPiano(3);
        assertEquals(3, aula.getPiano());
        // valore limite: piano terra e seminterrato sono ammessi
        aula.setPiano(0);
        assertEquals(0, aula.getPiano());
        aula.setPiano(-1);
        assertEquals(-1, aula.getPiano());
        // verifica che gli altri attributi non devono cambiare
        assertEquals("P3", aula.getCodice());
        assertEquals(120, aula.getCapienza());
    }

    @Test
    public void testGetCapienza() {
        assertEquals(120, aula.getCapienza());
    }

    @Test
    public void testSetCapienza() {
        aula.setCapienza(80);
        assertEquals(80, aula.getCapienza());
        // gli altri attributi non devono cambiare
        assertEquals("P3", aula.getCodice());
        assertEquals(1, aula.getPiano());
    }

    @Test
    public void testIsEliminata() {
        // un'aula appena creata non è già eliminata
        assertFalse(aula.isEliminata());
    }

    @Test
    public void testSetEliminata() {
        // l'aula viene posta sia a eliminata che non eliminata
        aula.setEliminata(true);
        assertTrue(aula.isEliminata());

        aula.setEliminata(false);
        assertFalse(aula.isEliminata());
    }

    @Test
    public void testEquals() {
        // stesso codice, stesse maiuscole --> uguali
        Aula stessoCodice = new Aula("P3", "Aula P3", "Edificio E", 1, 120);
        assertTrue(aula.equals(stessoCodice));

        // stesso codice con maiuscole diverse e altri dati diversi --> uguali (come è previsto da equals e hashCode)
        //  controllo in tutti e due i versi per verificare la proprietà simmetrica di equals
        Aula minuscole = new Aula("p3", "Altra aula", "Edificio F", 2, 30);
        assertTrue(aula.equals(minuscole));
        assertTrue(minuscole.equals(aula));

        // codici diversi, stessi altri dati --> diverse
        Aula codiceDiverso = new Aula("P4", "Aula P3", "Edificio E", 1, 120);
        assertFalse(aula.equals(codiceDiverso));
        assertFalse(codiceDiverso.equals(aula));

        // sé stessa, null, oggetto di un'altra classe
        assertTrue(aula.equals(aula));
        assertFalse(aula.equals(null));
        assertFalse(aula.equals("P3"));
    }

    @Test
    public void testHashCode() {
        // due aule uguali per equals devono avere lo stesso codice hash, anche se il codice è scritto con maiuscole diverse
        Aula minuscole = new Aula("p3", "Altra aula", "Edificio F", 2, 30);
        assertEquals(aula.hashCode(), minuscole.hashCode());

        // il codice hash dipende solo dal codice: cambiando gli altri dati resta lo stesso
        int hashPrima = aula.hashCode();
        aula.setNome("Aula Magna");
        aula.setEdificio("Edificio F");
        aula.setPiano(2);
        aula.setCapienza(300);
        assertEquals(hashPrima, aula.hashCode());
    }

    @Test
    public void testToString() {
        // il formato non è fissato dal Doxygen: si controlla solo che ci sia il codice, che identifica l'aula
        assertTrue(aula.toString().contains("P3"));
    }

}
