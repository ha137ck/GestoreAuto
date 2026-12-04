# GestoreAuto

**Gestore Auto Personale** è un'applicazione desktop per tenere in ordine tutto ciò che riguarda le proprie auto: storico degli interventi, manutenzioni da fare, problemi segnalati e ricambi da acquistare. I dati restano sul tuo computer, in un file SQLite locale: nessun account, nessun cloud.

![Il Mio Garage](docs/garage.png)

![Scheda di un veicolo: manutenzioni](docs/manutenzioni.png)

*Dati di esempio.*

## Funzionalità

- **Il Mio Garage**: elenco dei veicoli con foto in miniatura, targa, marca e modello, anno e chilometri. Un triangolo rosso con un numero segnala i veicoli con scadenze imminenti (scadute o entro 15 giorni), così quelli urgenti si riconoscono subito anche con tanti veicoli. In alto un riquadro riepiloga le scadenze dei prossimi 30 giorni.
- **Scheda del veicolo**, con cinque sezioni:
  - **Dettagli**: tutti i dati del veicolo (anche VIN e misura dei pneumatici) e una foto facoltativa.
  - **Interventi**: storico con data, chilometri, tipo, descrizione e costo. I chilometri del veicolo si aggiornano da soli.
  - **Manutenzioni**: scadenze future, con data prevista, costo previsto e stato "completata".
  - **Problemi**: diagnostica con urgenza, stato e un codice di errore facoltativo (es. `P0301`).
  - **Ricambi**: lista della spesa con codice OEM, costo, stato "comprato" e uno o più link di acquisto apribili nel browser.
- Doppio click su una riga per aprire il veicolo o modificare un elemento.
- Tema scuro.

## Download (Windows)

1. Vai alla pagina [Releases](https://github.com/ha137ck/GestoreAuto/releases) e scarica l'ultimo `GestoreAuto-x.y.z-windows.zip`.
2. Estrai lo zip dove vuoi.
3. Avvia `GestoreAuto\GestoreAuto.exe`.

Non serve installare Java: è già incluso nel pacchetto.

Windows potrebbe mostrare l'avviso "SmartScreen" perché l'app non è firmata: scegli *Ulteriori informazioni* → *Esegui comunque*.

I dati (database e foto) sono salvati in `C:\Users\<tuo utente>\.gestoreauto\`. Per fare un backup basta copiare quella cartella.

## Eseguire dal sorgente

Requisiti: JDK 26.

```
./mvnw clean javafx:run     # avvia l'app
./mvnw test                 # esegue i test
```

Su Windows da PowerShell o cmd si usa `mvnw.cmd`. Da Git Bash potrebbe servire impostare `JAVA_HOME`.

## Creare il pacchetto per la release

```
./mvnw clean package -Prelease
```

Il profilo `release` crea con `jpackage` una cartella `GestoreAuto` pronta all'uso (con il runtime Java incluso) in `release.dir`, una proprietà del `pom.xml` che di default punta a una cartella sul Desktop. `jpackage` non sovrascrive: elimina prima la cartella `GestoreAuto` di destinazione. Poi comprimi la cartella in uno zip da allegare alla release.

## Tecnologie

Java 26, JavaFX 25, SQLite (JDBC), Maven, JUnit 5.
