package model;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;


public class DocenteTest {
    
    private Docente docente;
    
    public DocenteTest() {
        
    }
    
    @BeforeEach
    public void setUp() {
        docente = new Docente("mariorossi@unisa.it", "Mario", "Rossi");
    }
    
    @Test
    public void testCostruttore() {
        assertEquals("mariorossi@unisa.it", docente.getEmail());
        assertEquals("Mario", docente.getNome());
        assertEquals("Rossi", docente.getCognome());
        assertFalse(docente.isEliminato());
    }
@Test
    public void testGetEmail() {
        // L'e-mail viene restituita esattamente come è stata registrata, maiuscole comprese. la conversione in minuscolo avviene solo dentro equals(), hashCode() e compareTo()
        Docente altro = new Docente("Rita.Caso@UNISA.it", "Giulia", "Bianchi");
        assertEquals("Rita.Caso@UNISA.it", altro.getEmail());
    }

    @Test
    public void testGetNome() {
        assertEquals("Mario", docente.getNome());
    }

    @Test
    public void testSetNome() {
        docente.setNome("Marco");
        assertEquals("Marco", docente.getNome());
        // gli altri attributi non devono cambiare
        assertEquals("Rossi", docente.getCognome());
        assertEquals("mariorossi@unisa.it", docente.getEmail());
    }

    @Test
    public void testGetCognome() {
        assertEquals("Rossi", docente.getCognome());
    }

    @Test
    public void testSetCognome() {
        docente.setCognome("Verdi");
        assertEquals("Verdi", docente.getCognome());
        // gli altri attributi non devono cambiare
        assertEquals("Mario", docente.getNome());
        assertEquals("mariorossi@unisa.it", docente.getEmail());
    }

    @Test
    public void testIsEliminato() {
        // Un docente appena creato non è già eliminato
        assertFalse(docente.isEliminato());
    }

    @Test
    public void testSetEliminato() {
        // docente viene posto sia a eliminato che non eliminato
        docente.setEliminato(true);
        assertTrue(docente.isEliminato());

        docente.setEliminato(false);
        assertFalse(docente.isEliminato());
    }

    @Test
    public void testEquals() {
        // stessa e-mail, stesse maiuscole --> uguali
        Docente RossiStessaEmail = new Docente("mariorossi@unisa.it", "Mario", "Rossi");
        assertTrue(docente.equals(RossiStessaEmail));

        // stessa e-mail con maiuscole diverse e nome diverso -> uguali.
        // Si controllano in tutti e due i versi per verificare la proprietà simmetrica di equals
        Docente RossiMaiuscole = new Docente("MarioRossi@UNISA.IT", "M.", "Rossi");
        assertTrue(docente.equals(RossiMaiuscole));
        assertTrue(RossiMaiuscole.equals(docente));

        // e-mail diverse, stesso nome e cognome (omonimi) -> diversi
        Docente omonimo = new Docente("mario.rossi2@unisa.it", "Mario", "Rossi");
        assertFalse(docente.equals(omonimo));
        assertFalse(omonimo.equals(docente));

        //  sé stesso, null, oggetto di un'altra classe
        assertTrue(docente.equals(docente));
        assertFalse(docente.equals(null));
        assertFalse(docente.equals("mariorossi@unisa.it"));
    }

    @Test
    public void testHashCode() {
        // Due docenti uguali per equals devono avere lo stesso codice hash,
        // anche se l'e-mail è scritta con maiuscole diverse
        Docente RossiMaiuscole = new Docente("MarioRossi@UNISA.IT", "M.", "Rossi");
        assertEquals(docente.hashCode(), RossiMaiuscole.hashCode());

        // Il codice hash dipende solo dall'e-mail: cambiando nome e cognome resta lo stesso
        int hashPrima = docente.hashCode();
        docente.setNome("Marco");
        docente.setCognome("Verdi");
        assertEquals(hashPrima, docente.hashCode());
    }

    @Test
    public void testCompareTo() {
        // nomi e mail sono messi al contrario per verificare che cognome e nome non contano nell'ordine
        Docente primo = new Docente("abate@unisa.it", "Zeno", "Zuzzurellone");
        Docente secondo = new Docente("zanella@unisa.it", "Anna", "Abaco");

        // valore negativo
        assertTrue(primo.compareTo(secondo) < 0);
        //  valore positivo
        assertTrue(secondo.compareTo(primo) > 0);

        // valore pari a zero, anche con maiuscole diverse.
        Docente maiuscole = new Docente("MarioRossi@UNISA.IT", "M.", "Rossi");
        assertEquals(0, docente.compareTo(maiuscole));
        assertTrue(docente.equals(maiuscole));

        // Due omonimi con e-mail diverse non sono equivalenti
        Docente omonimo = new Docente("mariorossi2@unisa.it", "Mario", "Rossi");
        assertTrue(docente.compareTo(omonimo) != 0);
        assertFalse(docente.equals(omonimo));
    }

    @Test
    public void testToString() {
        // Il formato è quello documentato: cognome, nome ed e-mail
        assertEquals("Rossi Mario <mariorossi@unisa.it>", docente.toString());
    }

}
