/**
 * @file Aula.java
 * @brief Classe che rappresenta un'aula del dipartimento.
 */
package model;

import java.io.Serializable;
import java.util.Locale;

/**
 * @brief Aula del dipartimento che può essere prenotata.
 *
 * Il codice identificativo è univoco tra tutte le aule presenti nell'archivio,
 * comprese quelle eliminate, senza distinzione tra maiuscole e minuscole.  Viene
 * assegnato alla creazione e non può essere modificato.
 *
 * Un'aula eliminata che ha prenotazioni concluse resta nell'archivio, marcata
 * come eliminata, per consentire la consultazione dello storico.
 *
 * Due aule sono uguali se hanno lo stesso codice, senza distinzione tra
 * maiuscole e minuscole: equals() e hashCode() usano soltanto il codice, che è
 * l'attributo discriminante. Poiché il codice non cambia, anche il risultato di
 * equals() e hashCode() resta lo stesso per tutta la vita dell'oggetto.
 * 
 * La classe non verifica la validità dei dati ricevuti dal costruttore e dai
 * setter: i controlli sono svolti da service::GestoreAule. Le modifiche ai dati
 * delle aule registrate devono essere coordinate dal gestore.
 */
public class Aula implements Serializable {
    
    private static final long serialVersionUID = 1L;

    private final String codice;
    private String nome;
    private String edificio;
    private int piano;
    private int capienza;
    private boolean eliminata;

    /**
     * @brief Crea una nuova aula non eliminata.
     *
     * @param[in] codice Codice identificativo dell'aula.
     * @param[in] nome Nome dell'aula.
     * @param[in] edificio Edificio in cui si trova l'aula.
     * @param[in] piano Piano dell'edificio.
     * @param[in] capienza Numero massimo di posti.
     *
     * @post Codice, nome, edificio, piano e capienza assumono i valori ricevuti
     * come parametri.
     * @post isEliminata() == false
     */
    public Aula(String codice, String nome, String edificio, int piano, int capienza) {
        this.codice = codice;
        this.nome = nome;
        this.edificio = edificio;
        this.piano = piano;
        this.capienza = capienza;
        this.eliminata = false;
    }

    /**
     * @brief Restituisce il codice identificativo dell'aula.
     * @return Il codice identificativo dell'aula.
     */
    public String getCodice() {
        return codice;
    }
    /**
     * @brief Restituisce il nome dell'aula.
     *
     * @return Il nome dell'aula.
     */
    public String getNome() {
        return nome;
    }

    /**
     * @brief Imposta il nome dell'aula.
     *
     * @param[in] nome Il nuovo nome.
     * 
     * @post getNome().equals(nome)
     */
    public void setNome(String nome) {
        this.nome=nome;
    }

    /**
     * @brief Restituisce il piano in cui si trova l'aula.
     *
     * @return Il piano dell'edificio in cui si trova l'aula.
     */
    public int getPiano() {
        return piano;
    }

    /**
     * @brief Imposta il piano in cui si trova l'aula.
     *
     * @param[in] piano Il nuovo piano.
     * 
     * @post getPiano() == piano
     */
    public void setPiano(int piano) {
        this.piano = piano;
    }

    /**
     * @brief Restituisce la capienza dell'aula.
     *
     * @return Il numero massimo di posti dell'aula.
     */
    public int getCapienza() {
        return capienza;
    }

    /**
     * @brief Imposta la capienza dell'aula.
     *
     * @param[in] capienza Il nuovo numero massimo di posti.
     * 
     * @post getCapienza() == capienza
     */
    public void setCapienza(int capienza) {
        this.capienza = capienza;
    }

    /**
     * @brief Indica lo stato di eliminazione logica dell'aula.
     *
     * @return true se l'aula è marcata come eliminata logicamente, false
     * altrimenti.
     */
    public boolean isEliminata() {
        return eliminata;
    }

    /**
     * @brief Restituisce l'edificio in cui si trova l'aula.
     *
     * @return Il nome dell'edificio.
     */
    public String getEdificio() {
        return edificio;
    }

    /**
     * @brief Imposta l'edificio in cui si trova l'aula.
     *
     * @param[in] edificio Il nuovo edificio.
     * 
     * @post getEdificio().equals(edificio)
     */
    public void setEdificio(String edificio) {
        this.edificio = edificio;
    }

    /**
     * @brief Modifica lo stato di eliminazione logica dell'aula.
     *
     * Non comporta la rimozione dell'oggetto dall'archivio.
     *
     * @param[in] eliminata true per marcare l'aula come eliminata, false per
     * indicarla come non eliminata.
     *
     * @post isEliminata() == eliminata
     */
    public void setEliminata(boolean eliminata) {
        this.eliminata = eliminata;
    }
    
    /**
     * @brief Verifica se questa aula è uguale all'oggetto ricevuto.
     *
     * Due aule sono uguali se hanno lo stesso codice, senza distinzione tra
     * maiuscole e minuscole.
     *
     * @param[in] obj L'oggetto da confrontare con questa aula.
     *
     * @return true se obj è un'aula con lo stesso codice, false altrimenti.
     *
     * @pre Il codice di questa aula è diverso da null.
     */
    @Override
    public boolean equals(Object obj) {
        if (obj == null) return false;
        if (this == obj) return true;
        if (this.getClass() != obj.getClass()) return false;
        Aula a = (Aula) obj;
        return this.codice.equalsIgnoreCase(a.codice);
    }

    /**
     * @brief Restituisce il codice hash dell'aula, coerente con equals().
     *
     * Usa lo stesso attributo di equals(). Il codice viene convertito in
     * minuscolo perché equals() non distingue tra maiuscole e minuscole: due
     * aule uguali devono avere lo stesso codice hash.
     *
     * @return Il codice hash calcolato sul codice dell'aula.
     */
    @Override
    public int hashCode() {
        return this.codice == null ? 0 : 31 * this.codice.toLowerCase(Locale.ROOT).hashCode();
    }

    /**
     * @brief Restituisce una descrizione testuale dell'aula.
     *
     * @return Codice, nome, edificio, piano e capienza dell'aula.
     */
    @Override
    public String toString() {
        return codice + " - " + nome + " (" + edificio + ", piano " + piano + ", " + capienza + " posti)";
    }
}
