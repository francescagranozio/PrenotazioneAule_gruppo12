# PrenotazioneAule
PrenotazioneAule è un software per la gestione delle prenotazioni delle aule del dipartimento, sviluppato in **JavaFX** e configurato per essere compilato ed eseguito tramite **Maven**.

## Funzionalità principali
- **Gestione delle aule**: registrazione, modifica ed eliminazione delle aule, con codice, nome, edificio, piano e capienza.
- **Gestione dei docenti**: registrazione, modifica ed eliminazione dei docenti, con nome, cognome ed e-mail istituzionale.
- **Prenotazioni**: inserimento di prenotazioni singole o ripetute ogni settimana, con il controllo delle sovrapposizioni per aula e per docente.
- **Consultazione e cancellazione**: elenco delle prenotazioni filtrabile per aula o per docente, cancellazione di una prenotazione futura o delle occorrenze future di una serie.
- **Ricerca delle aule disponibili**: aule libere in una data e fascia oraria, anche con una capienza minima.
- **Salvataggio e caricamento**: i dati vengono salvati su file dopo ogni modifica e ricaricati all'avvio.

## Requisiti
Il progetto va compilato ed eseguito con il **JDK 8 di Oracle (1.8.0_441)**, che include JavaFX.

## Documentazione
- [Documento di Specifica dei Requisiti](docs/requisiti/documento_specifica_requisiti_v5.pdf)
- [Documento di Progettazione](docs/progettazione/documento_di_progettazione_v5.pdf)
- Documentazione Doxygen: si genera con `doxygen Doxyfile` dalla cartella del progetto; poi si apre `docs/doxygen/html/index.html` nel browser.

## Compilazione ed esecuzione
- `mvn clean package` compila il progetto, `mvn test` esegue i test JUnit.
- Per avviare l'applicazione: in NetBeans **Run Project** (classe principale `app.App`).
- I dati sono salvati in `archivio.dat`, nella cartella da cui si avvia l'applicazione; se il file non esiste si parte da un archivio vuoto.

## Partecipanti
**Gruppo 12**
- Giada Karol Batà
- Ida Califano
- Rita Caso
- Francesca Granozio
