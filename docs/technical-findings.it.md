# Risultati tecnici

[English](technical-findings.md) · [Indice italiano](../README.it.md)

## Comandi al volante: architettura osservata

L'input OEM del volante non equivale agli eventi Linux. `getevent` non ha mostrato i comandi provati nemmeno con root; i callback e i log OEM hanno invece mostrato i tasti destri. Percorso rilevante: `RpcKeyManager` / `IRpcKeyListener` → `CommonService` (`RpcContext`) → `HKService` / `CmdManager` → `BroadCastCmdExecutor`. Il broadcast OEM `com.autoai.action.MEDIA_BUTTON` può essere mirato a un pacchetto, perciò registrare un normale receiver in un'altra app non basta. `com.autoai.action.HK` è un percorso distinto.

| Comando fisico | Codice OEM | Inoltro verificato |
|---|---:|---|
| Mode | 4 | Non inoltrato dal bridge |
| Volume - | 5 | Volume nativo |
| Volume + | 6 | Volume nativo |
| Mute | 7 | Non inoltrato |
| Previous | 8 | CmdManager 258 / Android 88 |
| Next | 9 | CmdManager 259 / Android 87 |
| Rispondi | 10 | Non inoltrato |
| Termina chiamata | 11 | Non inoltrato |

Fasi osservate: 0 pressione, 1 rilascio breve, 2 soglia pressione lunga, 3 rilascio lungo. Alcuni callback sono duplicati in più processi: contarli tutti rischia di duplicare i comandi. La ricerca lunga 274/275 è fuori dallo scopo. Il bilanciere sinistro e il cruise non sono comparsi nei log osservati; ciò non dimostra che non esista un'interfaccia.

Estratto normalizzato (senza timestamp, PID o dati del dispositivo):

```text
[CommonService][CmdManager] : doCmd pcgName cn.manstep.phonemirrorBox cmd 259 state 0 source 0
[CommonService][CmdManager] : doCmd pcgName cn.manstep.phonemirrorBox cmd 259 state 1 source 0
[CommonService][CmdManager] : doCmd pcgName cn.manstep.phonemirrorBox cmd 258 state 0 source 0
[CommonService][CmdManager] : doCmd pcgName cn.manstep.phonemirrorBox cmd 258 state 1 source 0
```

Le prove dal vivo hanno dimostrato che OEM indirizza effettivamente i comandi ad AutoKit, sebbene l'analisi statica non lo avesse accertato. L'iniezione ADB standard Next/Previous ha funzionato come diagnostica; l'app permanente invia la coppia pressione/rilascio al `MediaController` specifico di AutoKit e richiede un'unica sessione in riproduzione. Scarta altri pacchetti, sorgenti e pressioni non brevi, azzera le coppie incomplete e limita l'intervallo pressione/rilascio a 1800 ms. Scarta il primo record storico Logcat e riavvia il lettore dopo errori. Il contatore indica accettazione delle due chiamate di dispatch, non prova indipendente del cambio traccia. Verificare anche il lettore effettivo.

La V2 usa `BOOT_COMPLETED` e `NotificationListenerService.onListenerConnected()`, con preferenza esplicita e un solo worker per servizio. Registra l'uptime per misurare il ritardo. Può essere necessario attendere sistema e sessione media. Avvio istantaneo e risveglio da sospensione non sono garantiti.

Evitare `registerCmdChangeListener` OEM: nell'analisi statica poteva alterare il routing e il relativo unregister risultava privo di implementazione effettiva nella build osservata. Il bridge non registra quel callback, non modifica il routing OEM e non usa dispatch globale.

## Luminosità del quadro strumenti

Il quadro davanti al volante è distinto dal touchscreen centrale. Nel firmware osservato lo slider OEM passa da `RpcClaManager` / `RpcClsManager` a:

| Campo | Valore |
|---|---|
| Action | `com.autoai.rpcservice.cls` |
| Componente servizio | `com.autoai.rpcservice/com.autoai.rpcservice.RpcService` |
| Descriptor Binder | `com.autoai.rpcservice.sdk.cls.aidl.IRpcServiceCls` |
| Transazione lettura | 20 (`getBackLightLevel()`, int) |
| Transazione scrittura | 3 (`setBackLightLevel(int)`, esito int) |
| Intervallo UI osservato | 1–10 |

Un'APK ordinaria si è connessa al servizio e ha letto e modificato la luminosità sul dispositivo provato. Un valore non disponibile può essere -1000. Il risultato 0 del setter è stato osservato, ma indica l'inoltro, non una conferma fisica. L'app verifica il descriptor, legge prima di ogni operazione, limita i livelli a 1–10 e rilegge dopo un ritardo, ripetendo le letture se necessario. Regolazione manuale e preset testati a vettura ferma. Non riutilizzare i numeri delle transazioni su firmware diversi senza verifica.

Il display centrale usa invece `CommonNativeManager.setBrightness` / `ComNative.setMainBrightness` e `m01-backlight`. L'impostazione Android `screen_brightness` non seguiva lo slider OEM osservato. Non scrivere direttamente nel driver. Il display centrale memorizzava due profili luci accese/spente; il quadro manteneva un livello condiviso con attenuazione nativa.

Lo stato luci RPC 0/1 segue `gid [280:position_light]`; rimane a 1 in diverse modalità di illuminazione. `EXTRA_HEADLIGHT_STATE` ha polarità opposta nel broadcast di navigazione osservato. Nessuno dei due segnali è una misura dimostrata di lux ambientali. Non è stato identificato un sensore luce Android standard. L'automatismo sperimentale è stato sospeso ed escluso dal codice pubblico.

## Interruzione audio Bluetooth: diagnosi

Due tentativi di riproduzione indipendenti hanno mostrato la stessa sequenza normalizzata:

```text
BtServiceSDK[BtAudioManager]: onPlaybackStatusChanged state = true
##Music---BT###-BtAudio->: onPlaybackStatusChanged---->true----currentPlaying:false
BtService[BtAudioCommand]: button_pause onClicked
NforeServiceWrapper: reqAvrcpPause()
bt_btif: pause_ct
bt_btif: send_passthrough_cmd: key-code: 70, key-state: 0
##Music###-BtAudio->: focus false, no sendMeter
```

Lo stack Bluetooth OEM invia AVRCP PAUSE dopo che il telefono segnala la riproduzione: spiega l'interruzione immediata con Android Auto e Bluetooth originale connesso. Il chiamante sospettato è `com.autoai.m01cbu.music.btaudio.BtAudio`; la condizione precisa non è stata confermata. La disattivazione del solo audio multimediale era già stata effettuata sul dispositivo. In seguito il problema è scomparso anche dopo reboot; causa del ripristino sconosciuta. Non è una correzione permanente dimostrata. Non disabilitare o sostituire alla cieca il servizio Bluetooth OEM.

## Equalizzatore: diagnosi (irrisolta)

Il profilo Custom salvato non viene applicato all'avvio secondo il proprietario; aprire Sound lo ripristina. Il log mostra `getSoundEffect :: value = 6`, tre chiamate `SettingsService.setTune` e attività HAL/DSP. Bande osservate: 100 Hz, 800 Hz, 10000 Hz. I valori personali non sono pubblicati e non devono diventare costanti della soluzione futura. L'operazione bassi ha anche prodotto un avviso di frequenza alternativa; nessuna conclusione sullo stato dei registri hardware.

Prossima diagnosi in sola lettura:

```powershell
adb -s $serial shell dumpsys activity services | Select-String -Pattern 'SettingsService|SettingService' -Context 3,10
```

Questo comando non è stato eseguito al termine della sessione. Una futura implementazione dovrebbe leggere i valori EQ memorizzati e applicarli quando il servizio audio è pronto, senza imporre un preset fisso né sovrascrivere ripetutamente le modifiche dell'utente. Nessun codice EQ è incluso.
