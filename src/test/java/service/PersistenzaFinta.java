/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */

package service;

import model.Archivio;
import persistence.Persistenza;
import persistence.PersistenzaException;

/**
 *
 * @author gkaro
 */
/**
 * @brief Oggetto finto (mock) che sostituisce la persistenza su file nei test
 * dei gestori.
 *
 * Ha la stessa interfaccia della persistenza vera, ma non scrive su disco:
 * conta i salvataggi e, se richiesto, simula un salvataggio non riuscito. Così
 * i test dei gestori sono veloci, non dipendono dal file system e possono
 * verificare cosa succede quando il salvataggio fallisce.
 */
public class PersistenzaFinta implements Persistenza {

    private int salvataggi;
    private boolean fallisci;

    /**
     * @brief Crea una persistenza finta che salva sempre con successo.
     */
    public PersistenzaFinta() {
        salvataggi = 0;
        fallisci = false;
    }

    /**
     * @brief Stabilisce se i prossimi salvataggi devono fallire.
     *
     * @param[in] fallisci true per simulare un errore di salvataggio.
     */
    public void setFallisci(boolean fallisci) {
        this.fallisci = fallisci;
    }

    /**
     * @brief Restituisce il numero di salvataggi riusciti.
     *
     * @return Quante volte salva() è terminato normalmente.
     */
    public int getSalvataggi() {
        return salvataggi;
    }

    @Override
    public void salva(Archivio archivio) throws PersistenzaException {
        if (fallisci) {
            throw new PersistenzaException("Salvataggio simulato non riuscito", null);
        }
        salvataggi++;
    }

    @Override
    public Archivio carica() throws PersistenzaException {
        return new Archivio();
    }
}
