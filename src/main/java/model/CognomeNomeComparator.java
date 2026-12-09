/**
 * @file CognomeNomeComparator.java
 * @brief Ordinamento alternativo dei docenti per cognome e nome.
 */
package model;

import java.io.Serializable;
import java.util.Comparator;

/**
 * @brief Ordina i docenti per cognome, poi per nome, senza distinzione tra
 * maiuscole e minuscole.
 *
 * Quando cognome e nome non distinguono due docenti (due omonimi), il confronto
 * ricade sull'ordinamento naturale (per e-mail). In questo modo restituisce
 * zero solo per docenti uguali, e due omonimi distinti non vengono trattati
 * come duplicati, ad esempio in un TreeSet.
 *
 * Implementa Serializable perché, se viene passato al costruttore di una
 * collezione ordinata che si vuole salvare, anche il comparatore fa parte del
 * grafo degli oggetti serializzati.
 *
 * Uso: Collections.sort(lista, new CognomeNomeComparator()) oppure
 * lista.sort(new CognomeNomeComparator()).
 */
public class CognomeNomeComparator implements Comparator<Docente>, Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * @brief Confronta due docenti per cognome, nome e infine e-mail.
     *
     * @param[in] d1 Il primo docente.
     * @param[in] d2 Il secondo docente.
     *
     * @return Un valore negativo, zero o positivo se d1 precede, è uguale o
     * segue d2 nell'ordinamento.
     *
     * @pre d1 != null e d2 != null
     * @pre Cognome, nome ed e-mail di entrambi i docenti sono diversi da null.
     */
    @Override
    public int compare(Docente d1, Docente d2) {
        int confronto = d1.getCognome().compareToIgnoreCase(d2.getCognome());
        if (confronto != 0) {
            return confronto;
        }
        confronto = d1.getNome().compareToIgnoreCase(d2.getNome());
        if (confronto != 0) {
            return confronto;
        }
        return d1.compareTo(d2);   // a parità di cognome e nome --> ordine naturale (email)
    }
}
