/**
 * @file Aula.java
 * @brief Classe che rappresenta un'aula del dipartimento.
 */
package model;

import java.io.Serializable;

/**
 * @brief Aula del dipartimento che può essere prenotata.
 *
 * Il codice identificativo è univoco tra tutte le aule presenti nell'archivio,
 * comprese quelle eliminate, senza distinzione tra maiuscole e minuscole.
 *
 * Un'aula eliminata che ha prenotazioni concluse resta nell'archivio, marcata
 * come eliminata, per consentire la consultazione dello storico.
 *
 * La classe non verifica la validità dei dati ricevuti dal costruttore e dai
 * setter: i controlli sono svolti da service::GestoreAule. Le modifiche ai dati
 * delle aule registrate devono essere coordinate dal gestore.
 */
public class Aula implements Serializable {

    private String codice;      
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
    }

    /**
     * @brief Restituisce il codice identificativo dell'aula.
     * @return Il codice identificativo dell'aula.
     */
    public String getCodice() {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    /**
     * @brief Imposta il codice identificativo dell'aula.
     *
     * @param[in] codice Il nuovo codice identificativo.
     */
    public void setCodice(String codice) {
    }

    /**
     * @brief Restituisce il nome dell'aula.
     * 
     * @return Il nome dell'aula.
     */
    public String getNome() {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    /**
     * @brief Imposta il nome dell'aula.
     *
     * @param[in] nome Il nuovo nome.
     */
    public void setNome(String nome) {
    }

    /**
     * @brief Restituisce il piano in cui si trova l'aula.
     * 
     * @return Il piano dell'edificio in cui si trova l'aula.
     */
    public int getPiano() {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    /**
     * @brief Imposta il piano in cui si trova l'aula.
     *
     * @param[in] piano Il nuovo piano.
     */
    public void setPiano(int piano) {
    }

    /**
     * @brief Restituisce la capienza dell'aula.
     * 
     * @return Il numero massimo di posti dell'aula.
     */
    public int getCapienza() {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    /**
     * @brief Imposta la capienza dell'aula.
     *
     * @param[in] capienza Il nuovo numero massimo di posti.
     */
    public void setCapienza(int capienza) {
    }

    /**
     * @brief Indica lo stato di eliminazione logica dell'aula.
     * 
     * @return true se l'aula è marcata come eliminata logicamente, false
     * altrimenti.
     */
    public boolean isEliminata() {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    /**
     * @brief Restituisce l'edificio in cui si trova l'aula.
     * 
     * @return Il nome dell'edificio.
     */
    public String getEdificio() {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    /**
     * @brief Imposta l'edificio in cui si trova l'aula.
     *
     * @param[in] edificio Il nuovo edificio.
     */
    public void setEdificio(String edificio) {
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
    }
}
