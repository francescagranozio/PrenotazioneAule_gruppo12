/**
 * @file Prenotazione.java
 * @brief Classe che rappresenta la prenotazione di un'aula.
 */
package model;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * @brief Prenotazione di un'aula per un'attività tenuta da un docente.
 *
 * L'intervallo temporale è semiaperto [inizio, fine): due prenotazioni in cui
 * la fine della prima coincide con l'inizio della seconda non si sovrappongono.
 *
 * Una prenotazione registrata nell'archivio può durare più giorni, ma meno di
 * una settimana.
 *
 * Una prenotazione singola non appartiene ad alcuna serie. Le occorrenze di una
 * serie ricorrente condividono lo stesso oggetto SerieRicorrente.
 *
 * La classe non verifica la validità dei dati ricevuti dal costruttore: i
 * controlli sono svolti da service::GestorePrenotazioni prima dell'inserimento
 * nell'archivio.
 */
public class Prenotazione implements Serializable {

    private Aula aula;                  
    private Docente docente;            
    private TipoAttivita tipo;          
    private String denominazione;       
    private LocalDateTime inizio;       
    private LocalDateTime fine;         
    private SerieRicorrente serie;      

    /**
     * @brief Crea una prenotazione inizialmente non associata a una serie.
     *
     * La prenotazione può essere inserita come singola oppure utilizzata come
     * occorrenza di una serie ricorrente.
     *
     * @param[in] aula Aula prenotata.
     * @param[in] docente Docente responsabile dell'attività.
     * @param[in] tipo Tipo di attività.
     * @param[in] denominazione Denominazione dell'attività, ad esempio il nome
     * del corso o il titolo del seminario.
     * @param[in] inizio Data e ora di inizio.
     * @param[in] fine Data e ora di fine.
     *
     * @post Aula, docente, tipo, denominazione, inizio e fine assumono i valori
     * ricevuti come parametri.
     * @post getSerie() == null
     */
    public Prenotazione(Aula aula, Docente docente, TipoAttivita tipo, String denominazione, LocalDateTime inizio, LocalDateTime fine) {
    }

    /**
     * @brief Restituisce l'aula prenotata
     * 
     * @return L'oggetto Aula associato alla prenotazione.
     */
    public Aula getAula() {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    /**
     * @brief Restituisce il docente responsabile dell'attività.
     * 
     * @return L'oggetto Docente responsabile dell'attività prenotata.
     */
    public Docente getDocente() {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    /**
     * @brief Restituisce il tipo di attività.
     * 
     * @return Il tipo di attività per cui è stata effettuata la prenotazione.
     */
    public TipoAttivita getTipo() {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    /**
     * @brief Restituisce la denominazione dell'attività.
     * 
     * @return La denominazione dell'attività prenotata.
     */
    public String getDenominazione() {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    /**
     * @brief Restituisce la data e l'ora di inizio.
     * 
     * @return L'istante di inizio della prenotazione,
     * incluso nell'intervallo temporale.
     */
    public LocalDateTime getInizio() {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    /**
     * @brief Restituisce la data e l'ora di fine.
     * 
     * @return L'istante di fine della prenotazione,
     * escluso dall'intervallo temporale.
     */
    public LocalDateTime getFine() {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    /**
     * @brief Restituisce la serie ricorrente di appartenenza.
     * 
     * @return La serie ricorrente di appartenenza, oppure null se la
     * prenotazione non è associata ad alcuna serie.
     */
    public SerieRicorrente getSerie() {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    /**
     * @brief Imposta la serie ricorrente associata alla prenotazione.
     *
     * È usato da service::GestorePrenotazioni durante la generazione delle
     * occorrenze di una serie e, se necessario, per ripristinare lo stato
     * precedente in caso di inserimento non riuscito.
     *
     * @param[in] serie La serie di appartenenza, oppure null per rimuovere
     * l'associazione.
     *
     * @post getSerie() == serie
     */
    public void setSerie(SerieRicorrente serie) {
    }

    /**
     * @brief Calcola lo stato della prenotazione rispetto a una data e un'ora
     * di riferimento.
     *
     * Il riferimento temporale è passato come parametro, invece di usare l'ora
     * di sistema, per rendere il metodo verificabile con i test automatici.
     *
     * @param[in] adesso La data e l'ora di riferimento.
     *
     * @return StatoPrenotazione::FUTURA se adesso precede l'inizio,
     * StatoPrenotazione::IN_CORSO se adesso è compreso tra l'inizio (incluso) e
     * la fine (esclusa), StatoPrenotazione::CONCLUSA se adesso coincide con la
     * fine o la segue.
     *
     * @pre adesso != null
     * @pre L'inizio e la fine della prenotazione sono diversi da null.
     * @pre L'inizio della prenotazione precede la sua fine.
     */
    public StatoPrenotazione getStato(LocalDateTime adesso) {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    /**
     * @brief Verifica se la prenotazione si sovrappone a un intervallo
     * temporale.
     *
     * Gli intervalli sono semiaperti: si sovrappongono se l'inizio della
     * prenotazione precede la fine dell'intervallo ricevuto e l'inizio
     * dell'intervallo ricevuto precede la fine della prenotazione. Due
     * intervalli consecutivi non si sovrappongono.
     *
     * @param[in] inizio Data e ora di inizio dell'intervallo da confrontare.
     * @param[in] fine Data e ora di fine dell'intervallo da confrontare.
     *
     * @return true se gli intervalli si sovrappongono anche parzialmente, false
     * altrimenti.
     *
     * @pre inizio != null e fine != null
     * @pre inizio precede fine.
     * @pre L'inizio e la fine della prenotazione sono diversi da null.
     * @pre L'inizio della prenotazione precede la sua fine.
     */
    public boolean siSovrappone(LocalDateTime inizio, LocalDateTime fine) {
        throw new UnsupportedOperationException("Not supported yet.");
    }
}
