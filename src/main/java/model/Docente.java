/**
 * @file Docente.java
 * @brief Classe che rappresenta un docente del dipartimento.
 */
package model;

import java.io.Serializable;
import java.util.Locale;

/**
 * @brief Docente responsabile delle attività prenotate.
 *
 * L'indirizzo e-mail istituzionale è univoco tra tutti i docenti presenti
 * nell'archivio, compresi quelli eliminati, senza distinzione tra maiuscole e
 * minuscole. Viene assegnato alla creazione e non può essere modificato.
 *
 * Un docente eliminato che ha prenotazioni concluse resta nell'archivio,
 * marcato come eliminato, per consentire la consultazione dello storico.
 *
 * Due docenti sono uguali se hanno la stessa e-mail, senza distinzione tra
 * maiuscole e minuscole: equals() e hashCode() usano soltanto l'e-mail, che è
 * l'attributo discriminante. Poiché l'e-mail non cambia, anche il risultato di
 * equals(), hashCode() e compareTo() resta lo stesso per tutta la vita dell'oggetto.
 *
 * L'ordinamento naturale è per e-mail, coerente con equals(). Per ordinare per
 * cognome e nome si usa CognomeNomeComparator.
 *
 * La classe non verifica la validità dei dati ricevuti dal costruttore e dai
 * setter: i controlli sono svolti da service::GestoreDocenti. Le modifiche ai
 * dati dei docenti registrati devono essere coordinate dal gestore.
 */
public class Docente implements Comparable<Docente>, Serializable {
    private static final long serialVersionUID = 1L;
    private final String email;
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
        this.email = email;
        this.nome = nome;
        this.cognome = cognome;
        this.eliminato = false;
    }

    /**
     * @brief Restituisce l'indirizzo e-mail istituzionale del docente.
     *
     * @return L'indirizzo e-mail istituzionale del docente.
     */
    public String getEmail() {
        return email;
    }



    /**
     * @brief Restituisce il nome del docente.
     *
     * @return Il nome del docente.
     */
    public String getNome() {
        return nome;
    }

    /**
     * @brief Imposta il nome del docente.
     *
     * @param[in] nome Il nuovo nome.
     * 
     * @post getNome().equals(nome)
     */
    public void setNome(String nome) {
        this.nome = nome;
    }

    /**
     * @brief Restituisce il cognome del docente.
     *
     * @return Il cognome del docente.
     */
    public String getCognome() {
        return cognome;
    }

    /**
     * @brief Imposta il cognome del docente.
     *
     * @param[in] cognome Il nuovo cognome.
     * 
     * @post getCognome().equals(cognome)
     */
    public void setCognome(String cognome) {
        this.cognome = cognome;
    }

    /**
     * @brief Indica lo stato di eliminazione logica del docente.
     *
     * @return true se il docente è marcato come eliminato logicamente, false
     * altrimenti.
     */
    public boolean isEliminato() {
        return eliminato;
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
        this.eliminato = eliminato;
    }
    
    /**
     * @brief Verifica se questo docente è uguale all'oggetto ricevuto.
     *
     * Due docenti sono uguali se hanno la stessa e-mail, senza distinzione tra
     * maiuscole e minuscole.
     *
     * @param[in] obj L'oggetto da confrontare con questo docente.
     *
     * @return true se obj è un docente con la stessa e-mail, false altrimenti.
     *
     * @pre L'e-mail di questo docente è diversa da null.
     */
    @Override
    public boolean equals(Object obj) {
        if (obj == null) return false;
        if (this == obj) return true;
        if (this.getClass() != obj.getClass()) return false;
        Docente d = (Docente) obj;
        return this.email.equalsIgnoreCase(d.email);
    }
    
    /**
     * @brief Restituisce il codice hash del docente, coerente con equals().
     *
     * Usa lo stesso attributo di equals(). L'e-mail viene convertita in
     * minuscolo perché equals() non distingue tra maiuscole e minuscole: due
     * docenti uguali devono avere lo stesso codice hash.
     *
     * @return Il codice hash calcolato sull'e-mail del docente.
     */
    @Override
    public int hashCode() {
        return this.email == null ? 0 : 31 * this.email.toLowerCase(Locale.ROOT).hashCode();
    }

    /**
     * @brief Confronta due docenti per e-mail (ordinamento naturale).
     *
     * Il confronto non distingue tra maiuscole e minuscole ed è coerente con
     * equals():  restituisce zero se e solo se i due docenti sono uguali.
     *
     * @param[in] altro Il docente con cui confrontare questo docente.
     *
     * @return Un valore negativo, zero o positivo se questo docente precede, è
     * equivalente o segue altro nell'ordinamento.
     *
     * @pre altro != null
     * @pre L'email di entrambi i docenti è diversa da null.
     */
    @Override
    public int compareTo(Docente altro) {
        return this.email.compareToIgnoreCase(altro.email);
    }
    
    /**
     * @brief Restituisce una descrizione testuale del docente.
     *
     * @return Cognome, nome ed e-mail del docente.
     */
    @Override
    public String toString() {
        return cognome + " " + nome + " <" + email + ">";
    }
    
    
}
