# SlotWave

Sistema di prenotazione a slot multi-tenant con lista d'attesa e riassegnazione automatica (progetto ISPW).

## Requisiti
- JDK 21, Maven
- Versione full con DB: MySQL 8 (database `slotwave`, utente con permessi di CREATE)

## Avvio
| Modalità | Comando |
|---|---|
| Demo, GUI JavaFX | `mvn javafx:run` |
| Demo, CLI | `mvn compile exec:java -Dexec.args="--ui=cli"` |
| Full su MySQL, GUI | `mvn javafx:run -Djavafx.args="--mode=full --persistence=jdbc"` |
| Full su file, CLI | `mvn compile exec:java -Dexec.args="--mode=full --persistence=file --ui=cli"` |

Le impostazioni di default sono in `src/main/resources/slotwave.properties` (`db.url`, `db.user`, `db.password`, `file.folder`); ogni chiave si può sovrascrivere da riga di comando con `--chiave=valore`.
Le tabelle MySQL vengono create all'avvio (`schema.sql`); se la persistenza è vuota vengono caricati dati di esempio.

## Account di esempio (password: `slotwave`)
- `mario.rossi@slotwave.it`, `anna.bianchi@slotwave.it`, `luca.verdi@slotwave.it` — utenti
- `admin.biblioteca@slotwave.it` — admin del Tenant "Biblioteca Centrale"
- `admin.citycar@slotwave.it` — admin del Tenant "CityCar Rent"

Il primo slot di domani di "Sala lettura A" (capienza 1) è già prenotato da Luca Verdi: serve a mostrare la lista d'attesa.

## Account: registrazione e reset password
- **Registrazione**: dalla schermata di accesso ("Registrati" nella GUI, voce 2 nella CLI). Si può usare qualsiasi email (Gmail, Outlook, ...). La password deve avere almeno 8 caratteri, con almeno una lettera e un numero. I nuovi account sono utenti.
- **Registra la tua struttura**: dalla schermata di accesso ("Sei una struttura? Registrala qui" nella GUI, voce 4 nella CLI). Si inseriscono il nome della struttura (unico, senza distinzione maiuscole/minuscole) e i dati dell'amministratore: vengono creati il Tenant e il suo account admin, subito attivi, che possono creare risorse, slot e regole della lista d'attesa.
- **Password dimenticata**: si inserisce l'email, arriva un codice di 6 cifre valido 15 minuti (massimo 5 tentativi), poi si sceglie la nuova password. Per un'email non registrata non viene inviato nulla, ma la risposta è la stessa (non si rivela quali email esistono).
- **Mostra/nascondi password**: nella GUI c'è l'icona a occhio dentro ogni campo password. Nella CLI la password è nascosta se il programma gira in un terminale vero; nella console di IntelliJ resta visibile.

### Email
- `mail.mode=console`: le email (benvenuto, codice di reset, avviso di cambio password) vengono stampate nella console da cui è stata avviata l'app.
- `mail.mode=smtp` (impostazione di `slotwave.properties`): email vere. In `slotwave.properties` impostare `mail.smtp.host`, `mail.smtp.port`, `mail.smtp.user`, `mail.from`; la password SMTP va nella variabile d'ambiente `SLOTWAVE_SMTP_PASSWORD` oppure nel file `slotwave.local.properties` nella cartella del progetto (`mail.smtp.password=...`), escluso da Git tramite `.gitignore`. Con Gmail serve una "password per le app" (account con verifica in due passaggi). Per usare la console senza modificare il file: `--mail.mode=console`.

## Test e SonarCloud
`mvn verify` esegue i test JUnit 5 e genera il report JaCoCo.
Per l'analisi: `sonar.organization` e `sonar.projectKey` sono già impostati nel `pom.xml`; eseguire
`mvn verify sonar:sonar -Dsonar.token=<token>` (profilo di qualità: "Sonar way comprehensive").
