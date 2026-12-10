package model;

import java.util.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;


public class CognomeNomeComparatorTest {

    private CognomeNomeComparator comparatore;
    private Docente rossi;

    public CognomeNomeComparatorTest() {

    }

    @BeforeEach
    public void setUp() {
        comparatore = new CognomeNomeComparator();
        rossi = new Docente("mariorossi@unisa.it", "Mario", "Rossi");
    }

    @Test
    public void testCompareCognomiDiversi() {
        // cognomi diversi --> decide il cognome, anche se nome ed e-mail darebbero l'ordine opposto
        Docente bianchi = new Docente("zeno@unisa.it", "Zeno", "Bianchi");
        assertTrue(comparatore.compare(bianchi, rossi) < 0);
        assertTrue(comparatore.compare(rossi, bianchi) > 0);
    }

    @Test
    public void testCompareStessoCognome() {
        // stesso cognome --> decide il nome, anche se l'e-mail darebbe l'ordine opposto
        Docente anna = new Docente("zannarossi@unisa.it", "Anna", "Rossi");
        assertTrue(comparatore.compare(anna, rossi) < 0);
        assertTrue(comparatore.compare(rossi, anna) > 0);
    }

    @Test
    public void testCompareOmonimi() {
        // stesso cognome e stesso nome --> decide l'e-mail, cioè l'ordinamento naturale
        Docente omonimo = new Docente("mario.rossi2@unisa.it", "Mario", "Rossi");
        assertTrue(comparatore.compare(omonimo, rossi) < 0);
        assertTrue(comparatore.compare(rossi, omonimo) > 0);
        // due omonimi distinti non risultano mai equivalenti
        assertTrue(comparatore.compare(rossi, omonimo) != 0);
    }

    @Test
    public void testCompareMaiuscole() {
        // cognome e nome con maiuscole diverse --> non contano
        Docente minuscole = new Docente("annarossi@unisa.it", "anna", "rossi");
        Docente maiuscole = new Docente("brunorossi@unisa.it", "BRUNO", "ROSSI");
        assertTrue(comparatore.compare(minuscole, maiuscole) < 0);
        assertTrue(comparatore.compare(minuscole, rossi) < 0);
        assertTrue(comparatore.compare(maiuscole, rossi) < 0);
    }

    @Test
    public void testCompareStessoDocente() {
        // stesso docente, oppure stessa e-mail con maiuscole diverse --> zero, coerente con equals
        assertEquals(0, comparatore.compare(rossi, rossi));
        Docente stessaEmail = new Docente("MarioRossi@UNISA.IT", "Mario", "Rossi");
        assertEquals(0, comparatore.compare(rossi, stessaEmail));
    }

    @Test
    public void testOrdinamentoLista() {
        // si ordina una lista inserita in disordine, come fa GestoreDocenti
        Docente verdi = new Docente("luigiverdi@unisa.it", "Luigi", "Verdi");
        Docente bianchi = new Docente("zbianchi@unisa.it", "Zeno", "Bianchi");
        Docente omonimo = new Docente("mario.rossi2@unisa.it", "Mario", "Rossi");
        List<Docente> docenti = new ArrayList<>();
        docenti.add(verdi);
        docenti.add(rossi);
        docenti.add(bianchi);
        docenti.add(omonimo);

        Collections.sort(docenti, comparatore);
        assertSame(bianchi, docenti.get(0));
        assertSame(omonimo, docenti.get(1));
        assertSame(rossi, docenti.get(2));
        assertSame(verdi, docenti.get(3));
    }

}
