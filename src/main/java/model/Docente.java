/**
 * @file Docente.java
 * @brief Classe che rappresenta un docente del dipartimento.
 */
package model;

import java.io.Serializable;

/**
 * @brief Docente responsabile delle attività prenotate.
 *
 * L'indirizzo e-mail istituzionale è univoco tra tutti i docenti presenti
 * nell'archivio, compresi quelli eliminati, senza distinzione tra maiuscole e
 * minuscole.
 *
 * Un docente eliminato che ha prenotazioni concluse resta nell'archivio,
 * marcato come eliminato, per consentire la consultazione dello storico.
 *
 * L'ordinamento naturale è per cognome e, a parità di cognome, per nome, senza
 * distinzione tra maiuscole e minuscole.
 *
 * La classe non verifica la validità dei dati ricevuti dal costruttore e dai
 * setter: i controlli sono svolti da service::GestoreDocenti. Le modifiche ai
 * dati dei docenti registrati devono essere coordinate dal gestore.
 */
public class Docente implements Comparable<Docente>, Serializable {

    private String email;       
    private String nome;       
    private String cognome;     
    private boolean eliminato;  
    /**
     * @brief Crea un nuovo docente non eliminato.
     *
     * @param[in] email Indirizzo e-mail istituzionale.
     * @param[in] nome Nome del docente.
     * @param[in] cognome Cognome del docente.
     *
     * @post E-mail, nome e cognome assumono i valori ricevuti come parametri.
     * @post isEliminato() == false
     */
    public Docente(String email, String nome, String cognome) {
    }

    /**
     * @brief Restituisce l'indirizzo e-mail istituzionale del docente.
     * 
     * @return L'indirizzo e-mail istituzionale del docente.
     */
    public String getEmail() {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    /**
     * @brief Imposta l'indirizzo e-mail istituzionale del docente.
     *
     * @param[in] email Il nuovo indirizzo e-mail.
     */
    public void setEmail(String email) {
    }

    /**
     * @brief Restituisce il nome del docente.
     * 
     * @return Il nome del docente.
     */
    public String getNome() {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    /**
     * @brief Imposta il nome del docente.
     *
     * @param[in] nome Il nuovo nome.
     */
    public void setNome(String nome) {
    }

    /**
     * @brief Restituisce il cognome del docente.
     * 
     * @return Il cognome del docente.
     */
    public String getCognome() {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    /**
     * @brief Imposta il cognome del docente.
     *
     * @param[in] cognome Il nuovo cognome.
     */
    public void setCognome(String cognome) {
    }

    /**
     * @brief Indica lo stato di eliminazione logica del docente.
     * 
     * @return true se il docente è marcato come eliminato logicamente, false
     * altrimenti.
     */
    public boolean isEliminato() {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    /**
     * @brief Modifica lo stato di eliminazione logica del docente.
     *
     * Non comporta la rimozione dell'oggetto dall'archivio.
     *
     * @param[in] eliminato true per marcare il docente come eliminato, false
     * per indicarlo come non eliminato.
     *
     * @post isEliminato() == eliminato
     */
    public void setEliminato(boolean eliminato) {
    }

    /**
     * @brief Confronta due docenti per cognome e, a parità di cognome, per
     * nome.
     *
     * Il confronto non distingue tra maiuscole e minuscole. L'ordinamento
     * naturale non è coerente con equals(): due docenti distinti con lo stesso
     * nome e cognome risultano equivalenti nell'ordinamento.
     *
     * @param[in] altro Il docente con cui confrontare questo docente.
     *
     * @return Un valore negativo, zero o positivo se questo docente precede, è
     * equivalente o segue altro nell'ordinamento.
     *
     * @pre altro != null
     * @pre Il nome e il cognome di entrambi i docenti sono diversi da null.
     */
    @Override
    public int compareTo(Docente altro) {
        throw new UnsupportedOperationException("Not supported yet.");
    }
}
