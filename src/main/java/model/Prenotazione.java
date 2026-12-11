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
 * Poiché nella stessa aula non possono esistere prenotazioni sovrapposte,
 * l'aula e l'istante di inizio identificano una prenotazione: equals() e
 * hashCode() confrontano questi due attributi in AND.
 *
 * Tutti gli attributi, tranne la serie, sono final: dopo la creazione la
 * prenotazione non cambia. Per modificarla si sostituisce con una nuova.
 *
 * La classe non verifica la validità dei dati ricevuti dal costruttore: i
 * controlli sono svolti da service::GestorePrenotazioni prima dell'inserimento
 * nell'archivio.
 */
public class Prenotazione implements Serializable {

    private static final long serialVersionUID = 1L;

    private final Aula aula;
    private final Docente docente;
    private final TipoAttivita tipo;
    private final String denominazione;
    private final LocalDateTime inizio;
    private final LocalDateTime fine;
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
        this.aula = aula;
        this.docente = docente;
        this.tipo = tipo;
        this.denominazione = denominazione;
        this.inizio = inizio;
        this.fine = fine;
        this.serie = null;
    }

    /**
     * @brief Restituisce l'aula prenotata
     *
     * @return L'oggetto Aula associato alla prenotazione.
     */
    public Aula getAula() {
        return aula;
    }

    /**
     * @brief Restituisce il docente responsabile dell'attività.
     *
     * @return L'oggetto Docente responsabile dell'attività prenotata.
     */
    public Docente getDocente() {
        return docente;
    }

    /**
     * @brief Restituisce il tipo di attività.
     *
     * @return Il tipo di attività per cui è stata effettuata la prenotazione.
     */
    public TipoAttivita getTipo() {
        return tipo;
    }

    /**
     * @brief Restituisce la denominazione dell'attività.
     *
     * @return La denominazione dell'attività prenotata.
     */
    public String getDenominazione() {
        return denominazione;
    }

    /**
     * @brief Restituisce la data e l'ora di inizio.
     *
     * @return L'istante di inizio della prenotazione, incluso nell'intervallo
     * temporale.
     */
    public LocalDateTime getInizio() {
        return inizio;
    }

    /**
     * @brief Restituisce la data e l'ora di fine.
     *
     * @return L'istante di fine della prenotazione, escluso dall'intervallo
     * temporale.
     */
    public LocalDateTime getFine() {
        return fine;
    }

    /**
     * @brief Restituisce la serie ricorrente di appartenenza.
     *
     * @return La serie ricorrente di appartenenza, oppure null se la
     * prenotazione non è associata ad alcuna serie.
     */
    public SerieRicorrente getSerie() {
        return serie; 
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
        this.serie = serie;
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
        if (adesso.isBefore(inizio)) {
            return StatoPrenotazione.FUTURA;
        }
        if (adesso.isBefore(fine)) {
            return StatoPrenotazione.IN_CORSO;
        }
        return StatoPrenotazione.CONCLUSA;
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
        return this.inizio.isBefore(fine) && inizio.isBefore(this.fine);
    }
/**
     * @brief Verifica se questa prenotazione è uguale all'oggetto ricevuto.
     *
     * Due prenotazioni sono uguali se riguardano la stessa aula (secondo
     * Aula::equals) e iniziano nello stesso istante.
     *
     * @param[in] obj L'oggetto da confrontare con questa prenotazione.
     *
     * @return true se obj è una prenotazione con la stessa aula e lo stesso
     * inizio, false altrimenti.
     *
     * @pre L'aula e l'inizio di questa prenotazione sono diversi da null.
     */
    @Override
    public boolean equals(Object obj) {
        if (obj == null) return false;
        if (this == obj) return true;
        if (this.getClass() != obj.getClass()) return false;
        Prenotazione p = (Prenotazione) obj;
        return this.aula.equals(p.aula) && this.inizio.equals(p.inizio);
    }

    /**
     * @brief Restituisce il codice hash della prenotazione, coerente con
     * equals().
     *
     * Combina i codici hash degli stessi attributi usati in equals(): l'aula e
     * l'istante di inizio.
     *
     * @return Il codice hash calcolato su aula e inizio.
     *
     * @pre L'aula e l'inizio della prenotazione sono diversi da null.
     */
    @Override
    public int hashCode() {
        int result = 17;
        result = 31 * result + this.aula.hashCode();
        result = 31 * result + this.inizio.hashCode();
        return result;
    }

    /**
     * @brief Restituisce una descrizione testuale della prenotazione.
     *
     * @return Tipo e denominazione dell'attività, codice dell'aula, intervallo
     * temporale e docente.
     */
    @Override
    public String toString() {
        return tipo + " " + denominazione + " - aula " + aula.getCodice()
                + ", dal " + inizio + " al " + fine + " - " + docente.getCognome() + " " + docente.getNome();
    }
}
