# Ortofrutta

Gestionale web per negozi di frutta e verdura, utilizzabile da computer, tablet e telefono. Riunisce cassa, catalogo, magazzino, ordini, clienti e report in un'unica applicazione; il portale clienti permette di ordinare online dal negozio scelto.

## Indice

- [Funzionalità](#funzionalità)
- [Utenti, accesso e permessi](#utenti-accesso-e-permessi)
- [Come si svolgono le operazioni](#come-si-svolgono-le-operazioni)
- [Architettura e dati](#architettura-e-dati)
- [Avvio locale](#avvio-locale)
- [Configurazione](#configurazione)
- [Test e controlli](#test-e-controlli)
- [Deploy e produzione](#deploy-e-produzione)
- [Backup e limiti operativi](#backup-e-limiti-operativi)

## Funzionalità

| Area | Cosa permette di fare |
|---|---|
| Dashboard | Consultare una panoramica operativa e raggiungere le funzioni abilitate per il proprio ruolo. |
| Cassa | Registrare vendite con più prodotti, quantità, metodo di pagamento e cliente; consultare le vendite e stornarle con una motivazione se autorizzati. |
| Prodotti e catalogo | Gestire descrizione, categoria, codice a barre, unità di misura, origine, varietà, coltivazione, qualità, confezione, conservazione, prezzo, IVA e soglia minima di scorta. |
| Magazzino | Registrare arrivi, lotti, costi e scadenze; fare inventari e registrare scarti; consultare giacenze e movimenti. |
| Fornitori e ordini | Gestire i fornitori e preparare ordini di acquisto; registrare l'invio e poi la merce effettivamente ricevuta. |
| Clienti e prenotazioni | Gestire le anagrafiche, creare prenotazioni in negozio e seguirne preparazione, ritiro, consegna o annullamento. |
| Aggiornamenti WhatsApp | Preparare messaggi sui prodotti per gruppi di clienti consenzienti e aprire manualmente le chat WhatsApp già compilate, senza API o costi di invio automatico. |
| Portale clienti | Registrarsi una sola volta, scegliere un negozio, cercare il catalogo e inviare ordini per ritiro o consegna. |
| Consegne | Configurare per negozio città servite, costo, minimo d'ordine e fasce orarie con capacità massima. |
| Report | Consultare vendite e margini per prodotto, scarti, suggerimenti di riordino, corrispettivi e chiusure contanti. |
| Amministrazione | Gestire utenti, richieste di accesso, ruoli, permessi e tipologiche come categorie, unità, IVA, metodi di pagamento, classificazioni prodotto e indirizzi. |
| Registro attività | Consultare le operazioni amministrative e gestionali registrate dall'applicazione. |
| Avvisi automatici | Ricevere aggiornamenti email per i nuovi ordini cliente e i cambi di stato; inviare via email gli ordini ai fornitori e ricevere un riepilogo giornaliero di scorte, scadenze e ordini da seguire. |

Le tipologiche iniziali comprendono anche varietà ortofrutticole, metodi di coltivazione, classi qualitative, confezioni e condizioni di conservazione. Queste classificazioni sono facoltative sulla scheda prodotto; l'amministratore può aggiungere o disattivare valori e quelli già assegnati restano leggibili sui prodotti esistenti.

L'interfaccia è una PWA installabile. Il service worker conserva la shell dell'interfaccia per rendere possibile il caricamento offline delle pagine già visitate; autenticazione, catalogo aggiornato, cassa, ordini e tutte le altre operazioni richiedono comunque il backend online.

## Utenti, accesso e permessi

La schermata di accesso distingue gli account del negozio dagli account cliente:

- **Cliente:** si registra con email e password. L'identità cliente è globale: dopo l'accesso può scegliere un negozio e inviare ordini; il profilo cliente specifico del negozio viene creato al primo ordine.
- **Dipendente:** seleziona il negozio e invia una richiesta di accesso. Un amministratore o un responsabile autorizzato deve approvarla prima che possa accedere.
- **Titolare:** può registrare un nuovo negozio e il relativo account amministratore. Il nuovo negozio riceve ruoli e tipologiche iniziali.
- **Account esistente:** può accedere usando nome utente o email. Al primo accesso dell'amministratore può essere obbligatorio impostare una nuova password. Il recupero password usa un link email a scadenza.

I permessi sono assegnati ai ruoli e controllati dal backend su ogni API; nascondere una pagina nell'interfaccia non sostituisce il controllo server. I ruoli iniziali sono:

| Ruolo | Accesso tipico |
|---|---|
| Amministratore | Tutte le funzioni, inclusa la gestione di utenti, ruoli, permessi e tipologiche. |
| Responsabile | Gestione operativa, acquisti, magazzino, clienti, report e approvazione degli accessi; i permessi effettivi dipendono dalla configurazione del ruolo. |
| Commesso | Cassa, clienti e prenotazioni; non vede costi e margini per impostazione iniziale. |
| Magazziniere | Magazzino, ricezione merce e ordini ai fornitori; non usa la cassa per impostazione iniziale. |
| Cliente | Catalogo e propri ordini nel portale clienti, senza accesso alle funzioni del negozio. |

L'amministratore può creare ruoli personalizzati e assegnare permessi disponibili. Le pagine e le operazioni visibili cambiano in base al ruolo.

## Come si svolgono le operazioni

### Vendita in cassa

L'operatore aggiunge uno o più prodotti, indica quantità e metodo di pagamento e, se abilitato, collega un cliente o modifica i prezzi. La vendita viene salvata come operazione atomica: se un prodotto non è disponibile o una riga non è valida, la vendita non viene registrata parzialmente. Le quantità supportano i decimali solo per le unità che li consentono. Gli importi sono arrotondati ai centesimi.

Ogni vendita scarica la merce dai lotti e conserva il metodo di pagamento e l'aliquota IVA applicata al momento della vendita. Uno storno autorizzato richiede una motivazione, ripristina la giacenza dei lotti interessati e rimuove la vendita dai report.

### Magazzino e ordini ai fornitori

Un arrivo crea un lotto con prodotto, quantità, data di ricezione, costo e, se disponibile, scadenza e fornitore. Gli ordini ai fornitori passano da bozza a inviato, ricevuto o annullato. L'invio è una registrazione gestionale: l'ordine viene comunicato al fornitore con i mezzi abituali (per esempio telefono o WhatsApp), non tramite un'integrazione esterna. Alla ricezione si possono correggere quantità e costi effettivi e creare i lotti di magazzino.

Vendite e scarti consumano i lotti in ordine FIFO (prima i lotti più vecchi). Il sistema rifiuta l'operazione se la giacenza non è sufficiente. Il conteggio inventariale registra la differenza come movimento di rettifica; gli scarti richiedono un motivo. La cronologia dei movimenti conserva l'operatore e i riferimenti all'operazione.

### Prenotazioni e ordini dei clienti

Il personale può creare una prenotazione per un cliente registrato in negozio. Un cliente online sceglie un negozio, cerca i prodotti e invia un ordine per una data di ritiro o consegna. La ricerca del catalogo tollera errori di digitazione. Il sistema verifica disponibilità e ordini ancora aperti prima di accettare le quantità richieste.

Gli ordini iniziano come **nuovi** e possono essere segnati **pronti**. Il ritiro li chiude come **ritirati**; la consegna a domicilio li chiude come **consegnati**; gli ordini ancora aperti possono essere annullati. Il completamento registra una vendita, applica il metodo di pagamento scelto dall'operatore e scarica la merce dal magazzino. Fino al completamento, gli ordini aperti riservano la quantità richiesta.

Per la consegna gli indirizzi usano le tipologiche territoriali iniziali del Lazio. Ogni negozio può configurare le proprie città, il costo e l'importo minimo d'ordine, oltre alle fasce e alla capacità di consegna. Le opzioni disponibili dipendono da configurazione, data e posti residui.

Se è configurato un server SMTP, il cliente riceve email quando l'ordine viene ricevuto, preparato, ritirato, consegnato o annullato. Per gli ordini creati dal personale si può inserire l'email nella scheda cliente; per gli ordini del portale viene usata l'email dell'account. I nuovi ordini e gli annullamenti sono segnalati anche ai destinatari gestionali configurati. Gli ordini ai fornitori possono essere inviati dalla schermata tramite email o tramite WhatsApp (apertura del messaggio precompilato, da confermare nell'app WhatsApp).

### Aggiornamenti prodotto via WhatsApp

Nella scheda cliente si può registrare o revocare il consenso a ricevere messaggi WhatsApp. La pagina **Aggiornamenti prodotti WhatsApp**, visibile a chi può gestire prodotti e clienti, filtra i destinatari consenzienti per tipologia, compone un messaggio con i prodotti selezionati e apre una chat WhatsApp precompilata per ciascun destinatario. L'operatore controlla il messaggio e lo invia manualmente; l'app non effettua invii automatici né usa provider a pagamento. I clienti senza numero o consenso attivo sono esclusi.

### Report e chiusure

I report riassumono vendite, margini, scarti e prodotti da riordinare. La sezione corrispettivi mostra i dati gestionali del giorno e consente di registrare una chiusura contanti con importo contato e nota. Queste funzioni non sostituiscono un registratore di cassa fiscale né gli adempimenti fiscali.

## Architettura e dati

- **Frontend:** React, TypeScript, React Router e Vite; layout mobile-first e componenti caricati per pagina.
- **Backend:** Java 21 e Spring Boot 3.5, API REST JSON stateless con token JWT Bearer.
- **Database:** PostgreSQL 16. Flyway applica le migrazioni versionate in `backend/src/main/resources/db/migration`; Hibernate verifica lo schema senza modificarlo (`ddl-auto: validate`).
- **Ricerca:** `pg_trgm` di PostgreSQL supporta la ricerca approssimata del catalogo; non è richiesto un servizio Elasticsearch.
- **PWA:** `frontend/public/manifest.webmanifest` e `frontend/public/sw.js` configurano installazione e cache della shell. Le richieste `/api/` non vengono messe in cache.
- **API:** gli endpoint applicativi sono sotto `/api`. In locale la documentazione OpenAPI è disponibile su `/swagger-ui.html`.

### Separazione dei negozi

Le anagrafiche operative, i prodotti, le giacenze, gli ordini, i ruoli e le tipologiche appartengono a un negozio. La richiesta API del frontend identifica il negozio selezionato con `X-Company-Slug`; il backend imposta il contesto aziendale e limita le operazioni ai dati di quel negozio. La selezione fatta nell'interfaccia non concede permessi: l'appartenenza e i permessi vengono verificati dal server.

Gli account cliente sono invece globali. Il collegamento tra account e scheda cliente, gli ordini e lo storico delle vendite restano specifici per negozio. Un cliente può quindi accedere con lo stesso account a più negozi senza condividere con essi i dati gestionali degli altri negozi.

### Struttura del repository

| Percorso | Contenuto |
|---|---|
| `frontend/src/pages/` | Schermate di login, cassa, magazzino, ordini, report, amministrazione e portale clienti. |
| `frontend/src/components/` | Layout, selettori e componenti riutilizzabili. |
| `frontend/src/api.ts`, `frontend/src/auth.tsx` | Comunicazione con le API, sessione e permessi lato interfaccia. |
| `backend/src/main/java/it/tuonome/ortofrutta/` | API e logica applicativa, organizzate per dominio (auth, company, sale, stock, ordini, report, ecc.). |
| `backend/src/main/resources/db/migration/` | Migrazioni dello schema e dati iniziali delle tipologiche. |
| `docker-compose.yml` | Database e avvio locale di tutti i servizi. |
| `render.yaml` | Configurazione dei servizi Render. |
| `helm/ortofrutta/`, `k8s/` | Configurazioni di esempio per Kubernetes/Helm. |
| `.github/workflows/ci.yml` | Test, build e controlli automatici. |

## Avvio locale

### Avvio completo con Docker Compose

Prerequisito: Docker con Docker Compose. Dalla radice del repository:

```bash
docker compose --profile app up --build -d
```

Apri <http://localhost:3000>. Il frontend inoltra le richieste API al backend. Gli indirizzi diretti sono `http://localhost:8081` per il backend e `localhost:5433` per PostgreSQL.

Questo avvio attiva il profilo `demo`: carica utenti e dati di prova quando necessario. Gli utenti demo predefiniti sono `admin`, `commesso`, `responsabile` e `magazziniere`; le password predefinite sono rispettivamente `admin123`, `commesso123`, `responsabile123` e `magazziniere123`. Sono credenziali esclusivamente locali: cambiale per ambienti condivisi e non usarle mai in produzione. L'amministratore locale è configurato per cambiare password al primo accesso.

Il database usa il volume Docker `pgdata`, quindi i dati sopravvivono all'arresto dei container. Il profilo demo non svuota il database: inserisce il catalogo di esempio solo quando non risultano prodotti.

Per fermare i container senza cancellare i dati:

```bash
docker compose --profile app down
```

### Sviluppo con servizi separati

Prerequisiti: Docker Compose, Java 21 e Node.js 22.

Avvia PostgreSQL:

```bash
docker compose up -d db
```

In due terminali, dalla radice del repository, avvia backend e frontend:

```bash
mvn -f backend/pom.xml spring-boot:run
```

```bash
npm --prefix frontend ci
npm --prefix frontend run dev
```

Apri <http://localhost:5173>. Vite inoltra `/api` al backend su `http://localhost:8080`; la configurazione predefinita del backend si collega al database locale sulla porta `5433`.

## Configurazione

I valori predefiniti in `application.yml` e `docker-compose.yml` sono per lo sviluppo locale. In produzione usa variabili d'ambiente o secret manager, non inserirli nel repository.

| Variabile | Uso |
|---|---|
| `SPRING_DATASOURCE_URL` | URL JDBC PostgreSQL, per esempio `jdbc:postgresql://HOST/DATABASE?sslmode=require`. |
| `SPRING_DATASOURCE_USERNAME`, `SPRING_DATASOURCE_PASSWORD` | Credenziali del database. |
| `DB_HOST`, `DB_PORT`, `DB_NAME`, `DB_USERNAME`, `DB_PASSWORD`, `DB_SSLMODE` | Componenti dell'URL JDBC predefinito, utili nello sviluppo locale. |
| `JWT_SECRET` | Chiave casuale per firmare i token JWT; deve essere lunga almeno 32 caratteri e non deve essere condivisa. |
| `ADMIN_USERNAME`, `ADMIN_PASSWORD` | Credenziali usate per creare l'amministratore iniziale quando non ci sono utenti. |
| `ADMIN_MUST_CHANGE_PASSWORD` | Se `true`, richiede all'amministratore iniziale di cambiare password al primo accesso. |
| `APP_CORS_ALLOWED_ORIGINS` | Origini frontend autorizzate, separate da virgole quando sono più di una. |
| `VITE_API_BASE_URL` | Base URL del backend usata durante la build frontend; in Compose l'API passa invece dal reverse proxy Nginx. |
| `SPRING_MAIL_HOST`, `SPRING_MAIL_PORT`, `SPRING_MAIL_USERNAME`, `SPRING_MAIL_PASSWORD` | Server SMTP per recupero password e notifiche email. |
| `PASSWORD_RESET_BASE_URL`, `PASSWORD_RESET_TOKEN_TTL` | URL frontend e durata del link di recupero password (predefinita: 30 minuti). |
| `NOTIFICATION_RECIPIENT_EMAILS`, `NOTIFICATION_CRON` | Destinatari di riserva e orario dei riepiloghi email giornalieri su scorte, scadenze e ordini da seguire. |
| `SPRING_PROFILES_ACTIVE` | Profilo Spring; `demo` abilita i dati di prova, `prod` è usato dal deploy Render. |
| `DEMO_STAFF_PASSWORD`, `DEMO_MANAGER_PASSWORD`, `DEMO_WAREHOUSE_PASSWORD` | Password demo configurabili per commesso, responsabile e magazziniere. |

Il reset password e gli avvisi email non possono essere recapitati senza un SMTP valido. `NOTIFICATION_RECIPIENT_EMAILS` accetta uno o più indirizzi separati da virgola; `NOTIFICATION_CRON` imposta l'orario degli avvisi giornalieri (predefinito: 08:00, fuso `Europe/Rome`). I riepiloghi includono ordini cliente in scadenza oggi o domani e ordini ai fornitori ancora aperti dopo due giorni. I broadcast WhatsApp restano manuali; l'invio automatico richiederebbe un provider ufficiale e credenziali aziendali. Il backend usa il profilo `prod` su Render; non attivare il profilo `demo` in produzione.

## Test e controlli

Dalla radice del repository:

```bash
npm --prefix frontend test
npm --prefix frontend run build
mvn -B -f backend/pom.xml verify
```

La build frontend esegue anche il controllo dei tipi TypeScript. I test backend di integrazione usano Testcontainers e richiedono Docker. La CI esegue i test/build del backend e del frontend, Gitleaks, Trivy e `helm lint`.

## Deploy e produzione

Il deploy principale usa GitHub, Render e PostgreSQL gestito (Neon):

1. Sviluppa e verifica le modifiche sul branch `collaudo`. Il push esegue la CI.
2. Dopo i controlli, apri una pull request da `collaudo` a `master`.
3. Il merge su `master` esegue di nuovo la CI. Con i controlli superati, Render distribuisce frontend statico e backend Docker secondo `render.yaml`.
4. All'avvio il backend usa il profilo `prod`; Flyway applica le migrazioni al database configurato.

Il workflow CI pubblica inoltre le immagini Docker del backend e del frontend su GHCR dopo i controlli sul branch `master`. Le configurazioni Helm/Kubernetes nel repository sono alternative da personalizzare per il proprio cluster; non sostituiscono la configurazione dei secret e del database.

Per Neon configura in Render:

| Variabile | Valore |
|---|---|
| `SPRING_DATASOURCE_URL` | URL JDBC Neon, ad esempio `jdbc:postgresql://HOST/DATABASE?sslmode=require`. |
| `SPRING_DATASOURCE_USERNAME` | Utente database Neon. |
| `SPRING_DATASOURCE_PASSWORD` | Password database Neon. |
| `ADMIN_PASSWORD` | Password robusta dell'amministratore iniziale. |

Render genera `JWT_SECRET` e collega `VITE_API_BASE_URL`, `APP_CORS_ALLOWED_ORIGINS` e `PASSWORD_RESET_BASE_URL` agli URL dei servizi. Non configurare `localhost` in produzione e non committare file `.env` o credenziali.

Dopo il deploy, controlla che Flyway e Spring siano partiti correttamente e verifica:

- `https://<backend>/actuator/health`
- `https://<backend>/actuator/health/readiness`
- `https://<backend>/swagger-ui.html` per consultare le API

Al primo accesso cambia la password iniziale dell'amministratore. Verifica le quote correnti di Render e Neon: il piano gratuito può sospendere il backend per inattività e non offre garanzie di disponibilità.

## Backup e limiti operativi

Per una copia manuale di Neon servono i client PostgreSQL (`pg_dump` e `pg_restore`) e la connection string. In una shell Bash, salva la stringa in una variabile d'ambiente e non inserirla nei comandi condivisi o nel repository:

```bash
export NEON_DATABASE_URL='postgresql://...'
pg_dump --format=custom --no-owner --file="$HOME/ortofrutta-backup.dump" "$NEON_DATABASE_URL"
```

Conserva il dump in un luogo privato e protetto, non nel repository. Per ripristinarlo, crea prima un database Neon vuoto e usa la sua connection string come destinazione:

```bash
export RESTORE_DATABASE_URL='postgresql://...'
pg_restore --no-owner --dbname="$RESTORE_DATABASE_URL" "$HOME/ortofrutta-backup.dump"
```

Non ripristinare il dump sul database in uso: la procedura è destinata a un database di destinazione vuoto. Verifica periodicamente il backup in un ambiente separato e collauda le migrazioni prima di applicarle ai dati reali.

Filesystem locale e database in-memory non sono persistenti: i dati applicativi devono risiedere in PostgreSQL gestito o in un volume persistente configurato correttamente. Le vendite e gli ordini richiedono il backend raggiungibile; la PWA non è una modalità offline completa.

Le aliquote IVA sono configurabili dall'amministratore. Verificale con il commercialista prima di usare dati reali: la migrazione iniziale assegna il 4% ai prodotti esistenti. Report, corrispettivi e chiusura contanti sono strumenti gestionali e non sostituiscono un registratore di cassa fiscale o gli adempimenti contabili.
