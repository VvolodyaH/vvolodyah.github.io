# Orbita 83 · 6.7

From 6.7 onward, Orbita checks the published version on GitHub Pages once a day while Home, Flex or settings are active. A newer build shows UPDATE in the header. Open CFG and tap the version button to visit the download page or check again. Installation always requires your action.

Each 14-second check combines the device’s Wi-Fi address and default gateway with mDNS and SSDP replies. HOST counts distinct addresses from the latest check. The panel favors advertised friendly names, then service or model names. Checks run every five minutes while Orbita is visible and unlocked. Silent devices and isolated clients may be missing. One device can use more than one address. After the first WLAN check, an orange WLAN + line identifies an address absent from the previous check on that network. It stays for a minute. A changed IP can trigger the same notice. Orbita keeps no offline device history.

Dalla 6.7 il controllo su GitHub Pages avviene una volta al giorno con Home, Flex o impostazioni in uso. Dopo un errore riprova dopo un’ora. Da CFG puoi controllare manualmente o aprire la pagina di download. L’installazione è manuale.

On phones, the main Home screen and the app drawer stay in portrait orientation. Tablet, cover display and standalone wallpaper layouts keep their original orientation behavior.

Su smartphone Home e menu Apps restano in verticale. La rotazione di tablet, schermo esterno e sfondo animato autonomo rimane invariata.

## Lingua automatica / Automatic language

Con l’italiano come prima lingua di sistema, Orbita mantiene l’interfaccia originale, comprese le impostazioni in italiano. Qualsiasi altra lingua principale attiva l’inglese anche quando l’italiano è la seconda scelta. Non è necessario reinstallare l’app. Notizie, nomi delle app e contenuti esterni seguono le rispettive fonti.

Orbita uses the original interface with Italian settings when Italian is the primary system language. For every other primary language it uses English. No reinstallation is required. News, app names and external content retain their source language.

Il menu Apps è in inglese su Home e Flex. FAVORITES raccoglie i preferiti e OTHER APPS elenca le altre app. I nomi delle app seguono la lingua fornita da Android.

## MARKET / TAPE · Titoli e grafico

In CFG apri BOLLETTINI / 03. Abilita “Dati online dei nuovi canali” e “Mercati e titoli preferiti”. Con Orbita visibile il controllo delle quotazioni Yahoo e del grafico avviene ogni 15 minuti. Se l’intervallo è trascorso mentre la schermata era nascosta, il controllo riparte al ritorno. Una modifica alla selezione avvia la richiesta dei nuovi dati. Gli orari in alto indicano la quotazione fornita da Yahoo, che può essere differita o riferirsi alla chiusura del mercato.

Tocca “Candele” per scegliere un simbolo tra i seguiti e quelli predefiniti. La modalità fissa mostra quel grafico ogni volta che appare MARKET / TAPE. La banda MKT continua a scorrere. “Rotazione” ripristina la sequenza originale con le candele dell’S&P 500. Il grafico copre un mese e ogni candela rappresenta una seduta. OHLC / CACHE indica una copia precedente dopo un errore, NO OHLC DATA indica dati mancanti per quel simbolo.

Nel campo “ISIN o ticker Yahoo” inserisci un codice, poi premi “Cerca ISIN / Aggiungi simbolo”. Orbita controlla la cifra di verifica dell’ISIN prima della ricerca online. Verifica nome, borsa e ticker proposti. Yahoo può restituire solo alcune quotazioni o nessuna. Per un’altra borsa inserisci direttamente il ticker Yahoo con il suffisso di mercato. I simboli manuali vengono verificati solo al caricamento dei dati.

Puoi aggiungere la quotazione ai seguiti, aggiungerla e fissare il grafico, oppure usarla solo per il grafico anche con dieci seguiti. Le prime due scelte salvano anche le modifiche in corso all’elenco. Il simbolo del grafico rimane selezionato finché non viene cambiato, anche se lo rimuovi dall’elenco. Il titolo del grafico può apparire nella banda MKT anche senza occupare un posto tra i seguiti.

## SYSLOG / Contapassi

Apri CFG, scegli “SYSLOG / Contapassi · Attiva” e seleziona la fonte. La funzione è facoltativa e inizialmente disattivata. Il comando “> steps --counter” e la risposta “STEPS COUNTER” scorrono nel SYSLOG della Home a schermo sbloccato. Il layout compatto Flex mantiene i moduli precedenti e non contiene il SYSLOG.

Con Health Connect su Android 14 e successivi, autorizza la lettura dei passi. Orbita chiede il totale aggregato dalla mezzanotte locale all'ora corrente ogni 30 secondi durante la visualizzazione e al rientro. Se usi Samsung Health, verifica che condivida i passi con Health Connect. “0 / NO DATA” indica l'assenza di registrazioni per oggi. Il totale dipende dalle fonti collegate e dalla loro sincronizzazione.

In alternativa, il sensore del telefono richiede l'autorizzazione Attività fisica da Android 10. Parte dalla prima lettura e può perdere passi se il sensore non è attivo mentre Orbita è in pausa. Non ricostruisce i passi precedenti all'attivazione. I valori di riferimento e il totale del sensore sono salvati nelle preferenze locali. Seleziona Disattiva per interrompere la lettura e cancellare il conteggio locale.

Il cambio di data azzera la giornata di Orbita anche se la Home viene riaperta dopo mezzanotte. La cronologia originale della fonte resta intatta. Nessun dato del contapassi viene trasmesso in rete.

## HF / PROPAGATION e CELL / RF

Su Home e Flex tocca lo sfondo per avanzare da NAV / TERRA a WLAN / LINK, poi HF / PROPAGATION e CELL / RF. Puoi scegliere il canale iniziale e disattivare ciascuna scheda in CFG. I dati sono visibili nel launcher e in anteprima a schermo sbloccato. Lo sfondo autonomo salta queste schede nella rotazione.

### HF / PROPAGATION

Fonte [WSPR.live](https://wspr.live/) su dati WSPRnet. La query HTTPS è uguale per tutti. Copre i dieci minuti precedenti la richiesta sulle bande 80, 60, 40, 30, 20, 17, 15, 12 e 10 metri. Orbita interroga il servizio al massimo una volta ogni cinque minuti con rotazione attiva o canale HF selezionato e app visibile. In caso di errore mantiene la copia in memoria per un massimo di 15 minuti. SPOT indica l’età della singola segnalazione. Sono possibili ritardi nella pubblicazione.

RX conta i rapporti di ricezione, anche ripetuti. Il servizio raggruppa i rapporti per banda e quadrato geografico del ricevitore. Per ogni gruppo conserva il percorso più lungo e il numero di rapporti. Il limite è di 6.000 gruppi ordinati per distanza massima. MAX indica la tratta più lunga del campione. TOP e le barre descrivono il numero di ricezioni per banda.

Ogni sei secondi cambia la tratta evidenziata. La linea arancione va dal trasmettitore TX al ricevitore RX. Il punto in movimento illustra la direzione e la curva è schematica. Le posizioni corrispondono ai centri dei quadrati radioamatoriali. Le sigle dei paesi sono stime dai prefissi riconosciuti dei nominativi. Il valore in dB è il rapporto segnale/rumore registrato dal ricevitore distante. Il telefono scarica i rapporti via Internet.

RX <150 KM conta i rapporti con ricevitore entro 150 km dall’ultimo fix valido. Il filtro è locale e la posizione non viene inviata a WSPR.live. Se c’è una tratta locale, la più lunga compare per prima. Non occorre il GPS per vedere il quadro mondiale.

### CELL / RF

Il permesso di posizione precisa e la localizzazione Android attiva permettono la lettura delle celle registrate. In CFG è disponibile il pulsante “CELL / RF · Permesso posizione precisa”. I dati delle celle restano in RAM. Sui dispositivi senza modem il canale è escluso dalla rotazione automatica.

La scheda privilegia la prima cella 5G NR registrata, altrimenti mostra la prima LTE registrata. Con doppia SIM, aggregazione o 5G non autonomo, può differire dall'icona della barra di stato. PCI identifica la cella fisica. BAND riporta le bande dichiarate dal modem. EARFCN o NR-ARFCN è il canale radio. RSRP indica la potenza in dBm, RSRQ la qualità in dB e RSSNR o SS-SINR il rapporto segnale/rumore in dB.

Con Orbita visibile il controllo della cache avviene ogni 10 secondi. Da Android 10, durante la visualizzazione del canale, Orbita chiede un aggiornamento al massimo ogni 15 secondi. Android può limitarlo. AGE indica i secondi trascorsi dalla misura e STALE compare dopo 45 secondi. Il grafico conserva gli ultimi 48 campioni distinti di RSRP, a intervalli anche irregolari. I trattini indicano una misura non disponibile. CELL / CHANGE segnala un cambio di identità della cella osservata se gli eventi automatici sono attivi.

## USE ↓ · App più aperte

Tocca il pulsante di ordinamento finché compare USE ↓. L'ordine vale per le altre app e per la ricerca. Le quattro righe dei preferiti e il dock restano manuali. A parità di aperture vale l'ordine alfabetico.

Dalla 5.8 Orbita salva sul dispositivo un contatore per pacchetto, condiviso fra Home e Flex. Conta i comandi di avvio accettati da Android dal dock, dai preferiti, dall'elenco, dalla ricerca e dalla voce Open. Gli avvii dalle notifiche o dalle app recenti restano esclusi. La funzione è indipendente dai permessi di accesso alle statistiche di Android. Il conteggio prosegue con qualsiasi ordinamento selezionato.

## Menu app · Home e Flex

La versione 5.7 carica le icone e le disegna in bitmap su un thread di lavoro. Le icone visibili hanno precedenza sul precaricamento dei preferiti e delle prime app nell'ordine selezionato. Durante il caricamento può comparire l’iniziale dell’app. La ricerca e lo scorrimento possono riutilizzare le celle. Prima di mostrare un risultato Orbita verifica che la cella sia ancora assegnata alla stessa app.

La cache in RAM è condivisa tra le schermate e distingue componente, percorso di installazione e dimensione. Il limite è il minore tra 24 MiB e il 10% della memoria massima del processo. Le icone non vengono salvate su disco. La riapertura di una schermata con un elenco invariato evita la ricostruzione del dock e del menu.

Per verificare la prima apertura chiudi il processo e torna alla Home, apri subito il menu e scorri rapidamente nelle due direzioni. Ripeti cambiando ordinamento e cercando app. Su Flex controlla anche il passaggio da schermo chiuso ad aperto.

Il test JVM checks/IconQueueTest.java si esegue con le asserzioni attive. Controlla la precedenza delle richieste visibili, la cache, i risultati tardivi e il riutilizzo di 32 celle per 5.000 assegnazioni simulate. Non misura la frequenza dei fotogrammi.

## WLAN / LINK

Su Home e Flex tocca lo sfondo una volta da NAV / TERRA. Puoi anche scegliere WLAN / LINK come canale iniziale. La scheda è disponibile anche in anteprima. Le informazioni della rete vengono nascoste sul blocco e nello sfondo animato autonomo.

La prima riga mostra nome della rete e canale primario. AP identifica il punto di accesso tramite BSSID. Seguono frequenza in MHz, intensità ricevuta in dBm e velocità di collegamento in Mb/s. Android può oscurare gli identificatori senza permesso di posizione precisa o con localizzazione spenta. Con VPN la ricerca viene sospesa.

Con Orbita visibile e sbloccata la ricerca dura 14 secondi ogni 5 minuti. WLAN usa i dati Android del telefono e del gateway insieme ai servizi mDNS e alle risposte SSDP. Preferisce il nome dichiarato dal dispositivo. HOST conta gli indirizzi distinti rilevati. Alcuni dispositivi possono restare invisibili o avere più indirizzi. Il primo ciclo stabilisce il riferimento. Per un minuto SYSLOG mostra WLAN + per gli indirizzi comparsi rispetto al ciclo precedente sulla stessa rete. Anche un cambio di IP può attivare l’avviso. Nessuno storico su disco. LISTEN indica una ricerca in corso, READY una conclusa e PARTIAL una ricerca avviata solo per alcuni servizi.

## NAV / TERRA e satelliti

GPS 05/09 indica cinque satelliti GPS usati nel calcolo GNSS su nove con segnale ricevuto. Si contano gli identificativi distinti della sola costellazione GPS. Lo stato viene raccolto durante la normale richiesta di posizione e accettato entro cinque secondi dalla lettura scelta. GPS --/-- indica un dato assente, anche quando si ottiene una posizione via rete. Con FUSED il conteggio descrive il ricevitore GNSS in quel momento. Android non specifica il peso dei satelliti nella posizione combinata. Per aggiornare subito usa “Aggiorna posizione ora”.

## Flex automatico · beta

Dopo aver abilitato Orbita Flex nel widget Launcher di MultiStar, apri Orbita 83 → Flip / Configura schermo esterno. Consenti la visualizzazione sopra altre app e l’accesso ai dati di utilizzo per Orbita 83. Attiva Flex automatico. Apri Orbita Flex una volta dal display esterno sbloccato per permettere al servizio di riconoscerne il numero. Il pulsante 83 resta facoltativo.

Il servizio usa l’angolo della cerniera se disponibile e osserva lo stato del display. Con sensore disponibile la soglia è 5° per chiuso e 12° per aperto. In sua assenza si basa sul passaggio al display compatto o al display interno. Tenta di mostrare Flex quando lo schermo esterno è acceso e sbloccato. Alla riapertura chiude la vista Flex senza terminare le altre app. Durante blocco e AOD attende. Il blocco sperimentale di Orbita è una funzione separata.

Indietro chiude il menu delle app ma non esce dalla pagina principale di Flex sul display compatto. Il tasto Home rimane gestito da Android. Se la Home di Samsung ricompare, il servizio prova a riportare Flex davanti. Questa parte dipende dai componenti di One UI, dal permesso di utilizzo e dalle restrizioni di avvio in background. Non è garantito che funzioni su ogni versione. Se non funziona, consulta il numero del display, la cerniera e l’ultimo evento nella stessa schermata di configurazione. Una richiesta di avvio non conferma che la schermata sia apparsa.

L’accesso ai dati di utilizzo è un permesso ampio. In questa versione il servizio controlla le recenti attività in primo piano per riconoscere il launcher mentre il display esterno è attivo, sbloccato e Flex non è davanti. Non trasmette né salva la cronologia delle app. Memorizza localmente il numero del display e l’ultimo esito di Flex. Per disattivare usa il pulsante nelle impostazioni oppure la notifica del servizio. Puoi poi revocare l’accesso ai dati di utilizzo.

Prova al banco della sola logica con JDK 21 dalla cartella Orbita

```
javac -d out app/src/main/java/it/orbita/terminal/FlipLogic.java checks/FlipTest.java
java -ea -cp out it.orbita.terminal.FlipTest
```

## Barre di sistema

Orbita chiede di visualizzare la barra di stato e quella di navigazione e riserva lo spazio per le barre e la fotocamera. Il tipo di navigazione e le restrizioni del blocco o dello schermo esterno seguono le impostazioni del dispositivo.

## APPS

Il menu si apre con un disturbo CRT di 190 ms, disattivabile con Glitch CRT. Le quattro righe in alto contengono 16 posti separati dalla barra della Home. Tocca un + per scegliere l’app da aggiungere. Nella sezione inferiore o nei risultati della ricerca, tieni premuta un’icona per aprire il menu dell’app. Puoi avviarla, aprire le informazioni e le notifiche, condividere il link Play Store o chiedere ad Android la disinstallazione. La voce Disinstalla è esclusa per le app di sistema. Il link Play Store può essere indisponibile per app installate da altre fonti. Tieni premuta una preferita per sostituirla, scambiarla o rimuoverla. La ricerca include tutte le app. Il pulsante passa da A → Z (alfabetico) a DATE ↓ (installate più di recente) e USE ↓ (più aperte da Orbita). L'ordine viene salvato.

## Ritorno a Flex

In Flip / Configura schermo esterno, “Apri le app nello stesso schermo” è attivo inizialmente. Avvia un’app dalla barra o dalla griglia di Orbita Flex e torna indietro fino a uscire dall’app. Orbita richiede lo stesso display. Con Flex automatico cerca di conservare separata la sessione del launcher. Senza il servizio tenta di mantenere l’app nella stessa attività recente. Le app con regole proprie di avvio e One UI possono scegliere una destinazione diversa. Se un’app è incompatibile, disattiva l’opzione per usare l’avvio standard.

Il pulsante 83 è opzionale. Attiva “Pulsante di ritorno 83”. Se Android chiede il permesso di mostrare contenuti sopra altre app, concedilo a Orbita e riattiva l’opzione. Apri un’app dal display esterno compatto. Tocca 83 per richiamare Flex, trascina il pulsante per spostarlo, tienilo premuto per nasconderlo fino al prossimo avvio. Il pulsante scompare al ritorno a Flex, al blocco o quando il display si spegne. Non appare nella simulazione sul display interno. Alcune app e One UI possono impedire la sovrapposizione. Android può terminare il processo.

Orbita dichiara una Home SECONDARY_HOME per le configurazioni compatibili di Android. Il tasto Home può continuare a richiamare la schermata Samsung. Questa versione non forza la sostituzione di One UI.

## Configurazione Flip

Apri Orbita 83 → Flip / Configura schermo esterno. Regola il margine per le fotocamere e la visibilità della barra. “Prova Orbita Flex” simula la vista compatta sullo schermo interno.

Sul Galaxy cerca Orbita 83 Flex in Impostazioni → Schermo esterno → Widget. Il widget mostra orologio, data e una proiezione fissa della Terra ricavata dagli stessi dati Natural Earth del terminale. Il tocco richiede ad Android di avviare Orbita Flex. Se One UI non lo permette, usa il widget Launcher di MultiStar come spiegato sotto. Il widget Samsung e il terminale completo sono due viste distinte. La disponibilità dipende dal modello e da One UI.

## Home e Flip

La barra condivisa tra Home e Flex ha sei posti. Il sesto, in basso a destra, è inizialmente vuoto. Toccando uno spazio libero puoi scegliere un’app. Tieni premuta un’icona per sostituirla o scegli “Libera posto” per lasciare lo spazio vuoto. Se scegli un’app già presente nella barra, le posizioni si scambiano. Scorri verso l’alto sul terminale per aprire la griglia e tieni premuto lo sfondo per le impostazioni. Le 16 preferite della griglia sono indipendenti dalla barra.

Sul display interno la Home occupa lo spazio tra i margini di sistema e la barra. Sullo schermo esterno apri Orbita Flex (oppure Orbita 83 se compare solo quella) dal widget Launcher di Good Lock / MultiStar, se disponibile. La vista compatta si attiva su schermi piccoli quasi quadrati, con orario, batteria e canale centrale. La Home esterna Samsung resta gestita da One UI. Il dock compare solo nel launcher.

## Launcher e blocco

Apri Orbita 83 e scegli “Prova Home Orbita”. Un tocco cambia canale, una pressione lunga apre le impostazioni. Scorri dal centro verso l’alto per aprire la griglia delle app del profilo corrente. In prova puoi tornare alle impostazioni anche con Indietro. Per usarlo stabilmente seleziona “Scegli Home predefinita” e poi Orbita 83. Puoi tornare a One UI Home dallo stesso menu.

Il blocco è indipendente dalla Home. Disattiva eventuali versioni di CleanLock. In Orbita usa “Blocco / Autorizza Orbita”, consenti la visualizzazione sopra altre app, torna e premi “Attiva Orbita sul blocco”. Un servizio in primo piano ascolta il risveglio dello schermo. L’autorizzazione è necessaria per l’avvio da background. Se la schermata è bloccata il servizio prova ad aprire il terminale a tutto schermo. Anche la posizione e altri dati attivi possono essere visibili a chiunque. Disattiva i canali sensibili prima della prova.

Scorri verso l’alto o fai doppio tocco per chiedere ad Android lo sblocco. Indietro consente di tornare al blocco di sistema. Android continua a gestire le credenziali, le chiamate e le emergenze. A schermo spento Orbita chiude la vista del blocco. Sui Galaxy compatibili attiva Always On Display e scegli Mostra sempre nelle impostazioni Samsung. Il launcher non modifica l’orologio AOD. L’avvio automatico dipende dalle restrizioni di sistema e può comparire brevemente il blocco originale. Dopo un riavvio può servire il primo sblocco.

Per disattivare usa “Disattiva Orbita sul blocco” e revoca il permesso di comparire sopra altre app. Cambiare la Home da solo lascia attivo il servizio.

## Uso come sfondo animato

Apri Orbita 83 e scegli “Imposta sfondo animato”. Per esplorare i canali, tocca l'anteprima e poi tocca di nuovo a schermo intero. Indietro torna alle opzioni. Sulla home il tocco dipende dal launcher. Il pulsante Avvio sceglie il canale iniziale. Per mantenere sempre quello scelto disattiva sia la rotazione sia gli eventi automatici.

## Gli otto nuovi canali

1. **Notizie**. Titoli ANSA e NASA con orario e fonte. Usa “Leggi notizie e apri le fonti” per approfondire.
2. **Mercati**. Indici, materie prime, cambio EUR/USD e azioni. Yahoo Finance riceve i simboli selezionati. Le quotazioni possono essere differite e le conversioni in euro sono indicative. Il differenziale Italia–Germania in punti base usa i rendimenti medi mensili Eurostat a dieci anni.
3. **Eventi globali**. Il globo evidenzia gli eventi con coordinate pubblicate da GDACS. I quattro livelli visivi gestiscono la priorità sul display. Per le emergenze segui le comunicazioni ufficiali.
4. **Spazio**. Circolari astronomiche NASA GCN. Gli avvisi sono resoconti scientifici e possono essere aggiornati.
5. **Rete**. Stato pubblicato da GitHub, OpenAI e Discord, tempi di risposta HTTP e avvisi CISA KEV.
6. **Tendenze**. Pagine popolari Wikimedia in Italia, Hacker News, Hugging Face, arXiv, cinema ANSA e classifiche Steam.
7. **Locale**. ANSA Lazio con precedenza alle corrispondenze nel titolo. Il filtro predefinito è Nepi e rimane sul dispositivo. Qualità dell’aria da Open-Meteo con le impostazioni del meteo.
8. **Conto alla rovescia**. Lanci da Launch Library, appuntamenti economici, Sole, ISS ed eclissi dai cataloghi NASA GSFC fino al 2040. Gli orari sono indicativi e possono cambiare.

“Banda mercati e notizie” controlla le due righe scorrevoli. “Dati online dei nuovi canali” controlla le richieste dei nuovi flussi. Per personalizzare le azioni inserisci fino a dieci simboli Yahoo Finance separati da virgole e premi “Salva titoli e filtro”. Nessun collegamento al conto del broker.

“Attiva agenda locale” è facoltativo e disattivato all’avvio. Richiede il permesso di leggere il calendario per mostrare gli orari dei prossimi appuntamenti entro 14 giorni. I dati dell’agenda restano sul dispositivo.

Uso personale. Le fonti esterne, incluse ANSA e Yahoo Finance, hanno condizioni proprie. La disponibilità dei canali dipende dai servizi. Lo sfondo non invia notifiche quando è nascosto.

## AIR / 100 KM

Il radar mostra le posizioni segnalate entro 100 km dall'ultima posizione disponibile o dalla città di riserva. GPS, NET e FUSED indicano la fonte della posizione. CITY indica il centro manuale. Per una città diversa da Nepi va abilitato Meteo online almeno fino al primo aggiornamento della località. Ogni 12 secondi viene evidenziato in arancione un contatto per 9 secondi. M indica la quota in metri, KM/H la velocità al suolo, KM la distanza orizzontale e AGE i secondi trascorsi dal rilevamento. L'identificativo è il nominativo radio o, in mancanza, il codice esadecimale. La quota è barometrica quando disponibile, altrimenti geometrica. Il trattino dietro al punto indica la provenienza. Il fascio rotante è un effetto CRT.

Con la bussola attiva, MAG indica il nord magnetico. Le direzioni geografiche sono corrette per la declinazione locale. TRUE significa nord geografico fisso in alto, usato anche quando il dispositivo non fornisce un orientamento. Per la massima leggibilità tieni il telefono in piano, lontano da oggetti magnetici.

Fonte [© adsb.lol](https://www.adsb.lol/docs/open-data/api), [ODbL 1.0](https://opendatacommons.org/licenses/odbl/1-0/). Con Aerei entro 100 km attivo, il dispositivo invia un centro arrotondato a un decimo di grado e richiede un raggio di 60 miglia nautiche. La distanza viene filtrata localmente. Il controllo avviene ogni 45 secondi con anteprima o sfondo visibile, fino a 480 richieste al giorno UTC per installazione. Il limite del fornitore è condiviso per IP. LIMIT indica una pausa per quota esaurita, NO FIX un centro mancante, NO DATA un errore, NO ECHO l'assenza di contatti validi e STALE dati scaduti. I bersagli non sono estrapolati. Vengono scartati i punti a terra, le posizioni già vecchie di oltre 45 secondi nel flusso e quelle più vecchie di 90 secondi sul display. Copertura e identificativi possono essere incompleti. Solo uso illustrativo.

## I sei canali originali

La rotazione automatica cambia canale ogni 36 secondi. Il video della versione 3.0 mostra ciascun nuovo canale per quattro secondi con dati di esempio e sensori simulati.

1. **Terra**. La linea fra luce e ombra dipende dalla data e dall'ora UTC. Il mirino punta all'ultima posizione quando disponibile.
2. **Seismic**. [USGS](https://earthquake.usgs.gov/earthquakes/feed/v1.0/summary/4.5_day.geojson), eventi di magnitudo 4,5 o superiore nelle ultime 24 ore. Inquadratura sul più forte, fino a 64 epicentri. Controllo ogni 5 minuti.
3. **ISS**. Orbita calcolata in locale con [SGP4](https://github.com/aholinch/sgp4) e dati [CelesTrak](https://celestrak.org/). Elementi aggiornati ogni 6 ore. I dati più vecchi di 7 giorni non vengono usati. Traccia passata in verde, futura in arancione. Il timer indica il prossimo passaggio sopra 10° sull'orizzonte nelle 24 ore, con precisione al minuto. Può essere diurno o non visibile a occhio nudo. La previsione usa la posizione disponibile o la città di riserva. Il codice in java/sgp4 è di pubblico dominio, con gestione del fuso orario modificata per mantenere l'ora del dispositivo. Vedi SGP4-LICENSE.txt.
4. **Helio**. [NOAA SWPC](https://services.swpc.noaa.gov/json/), grafico dell'indice Kp stimato nelle ultime cinque ore e vento solare, controllati ogni 10 e 15 minuti. Il disegno del Sole è illustrativo.
5. **RainViewer**. Radar delle precipitazioni centrato sulla località usata per il meteo. Controllo ogni 10 minuti. Con radar e meteo attivi le coordinate arrotondate a due decimali vengono inviate a [RainViewer](https://www.rainviewer.com/). L'assenza di echi può dipendere dalla copertura della rete radar. Il raggio è approssimativo. Uso personale non commerciale.
6. **System**. RAM, archiviazione, temperatura e corrente della batteria, tensione, traffico dati totale del dispositivo e tempo dall'avvio. Alcune misure dipendono dal modello.

I pannelli senza dati indicano NO DATA o trattini. Le fonti esterne possono rispondere in ritardo. Gli aggiornamenti dei canali sono attivi con lo sfondo o l'anteprima visibili. Il meteo si aggiorna anche al rilevamento della posizione. Per arrestare tutte le richieste web disattiva le opzioni Dati online dei nuovi canali, Meteo online, USGS, NOAA e orbita ISS, e Aerei entro 100 km. Il calcolo locale della ISS può continuare con elementi recenti.

Gli eventi cambiano la vista o mostrano un messaggio per alimentazione, batteria sotto il 15%, rete, temporale rilevato dal meteo, passaggio ISS, Kp elevato, evento sismico forte e mezzanotte. Sono effetti sullo sfondo, non notifiche di emergenza. La luce bassa può oscurare il CRT. Nessuna modifica alla luminosità di sistema.
## Navigazione

Tieni premuto lo sfondo della Home e seleziona “Aggiorna posizione ora”. Attiva la localizzazione Android e concedi il permesso durante l'uso. La posizione precisa permette di usare anche il GPS. Lascia aperte le impostazioni per un massimo di 30 secondi. Controlla la fonte, l'ora e la precisione stimata. GPS indica il ricevitore satellitare, NET la rete e FUSED il servizio combinato. CITY indica la città di riserva. POS OFF segnala la funzione disattivata.

Con la posizione abilitata, Home, Flex e impostazioni verificano se è trascorsa un'ora dall'ultimo successo. Dopo un tentativo fallito riprovano a partire da 5 minuti dall'inizio della ricerca quando sono visibili. Il pulsante manuale anticipa il controllo. Su Android 10 e successivi “Consenti sempre” è necessario per i controlli in background. JobScheduler li programma ogni ora e Android può rinviarli per risparmiare energia. Per interromperli ed eliminare la posizione salvata usa “Disattiva posizione”.

Orbita consulta in parallelo i servizi disponibili. Ignora i dati precedenti alla ricerca, con una tolleranza di due secondi. Il limite di incertezza dichiarata è 100 m per NET e 200 m per GPS e FUSED. Se la nuova lettura dista oltre 2 km dall’ultima posizione valida, accetta GPS oppure FUSED entro 50 m. NET da sola non può confermare questo spostamento.

Una posizione NET viene valutata solo allo scadere dei 30 secondi. GPS entro 50 m può concludere subito la ricerca e FUSED entro 50 m dopo almeno 5 secondi. “Aggiorna posizione ora” riavvia l’acquisizione. Se la lettura viene rifiutata, il pannello delle impostazioni indica il motivo e conserva l’ora originale dell’ultima posizione valida. Con Orbita visibile il nuovo tentativo è previsto a 5 minuti dall’inizio della ricerca. Le soglie servono a ridurre gli errori e non garantiscono l’esattezza della stima.

Il puntamento di NAV / TERRA usa l'ultima lettura per un massimo di sei ore. Il globo si orienta, mostra LOCKED per qualche secondo e poi riprende la rotazione senza riaccendere il GPS. Le coordinate arrotondate possono comparire anche sul blocco se usi lo sfondo lì.

“Mostra comune nel meteo” è facoltativo e disattivato inizialmente. Il servizio geografico di Android può comunicare coordinate arrotondate a due decimali al proprio fornitore. In assenza del nome rimane la sigla della fonte con LOCAL. In WX / DATA e RAINVIEWER / WX il nome scorre quando supera lo spazio disponibile. La lettura si ferma 1,5 secondi a ciascuna estremità. Il filtro delle notizie ANSA Lazio rimane manuale.

## Meteo e grafica

Con Meteo online attivo le coordinate arrotondate a due decimali vengono inviate via HTTPS a Open-Meteo. In assenza di posizione recente viene usata la città manuale (inizialmente Nepi). Dati aggiornati quando cambia posizione o all'apertura e durante la visualizzazione con cache di 30 minuti. In caso di errore il programma ritenta dopo 5 minuti e mostra gli ultimi dati della stessa località fino a 6 ore. Dati meteo e geocodifica da [Open-Meteo](https://open-meteo.com/) e GeoNames.

Coste e punti terrestri ricavati da [Natural Earth 1:110m Land](https://www.naturalearthdata.com/downloads/110m-physical-vectors/110m-land/), pubblico dominio. La cartella cartografia contiene lo script Python che genera earth.bin con Pillow dal file GeoJSON allegato. Eseguilo dalla cartella del progetto con il GeoJSON nella stessa directory dello script.

I comandi visualizzati sono simulati. I dump e i disturbi CRT sono effetti grafici. NET / IO mostra il traffico totale del dispositivo. Le barre sopra la linea segnano la ricezione e quelle sotto la trasmissione, su scala logaritmica. Il cursore di scansione è decorativo. Il valore LIGHT viene dal sensore di luminosità se disponibile. Le animazioni si fermano quando lo sfondo è nascosto.

## Compilazione

Apri in Android Studio con SDK 35 e JDK 17 o 21. Esegui `./gradlew :app:assembleDebug` oppure `gradlew.bat :app:assembleDebug` su Windows. Per una release crea la tua chiave in Android Studio. La chiave privata di firma della versione distribuita non è inclusa.
