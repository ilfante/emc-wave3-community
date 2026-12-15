# EMC Wave 3 / Kaiyi X3 Pro — strumenti per l'infotainment

![EMC Wave 3 Community — project cover](docs/images/emc-community-cover.jpg)

*Grafica illustrativa del progetto, non una fotografia del sistema installato. La compatibilità con CarPlay non è ancora stata verificata separatamente.*

Progetto indipendente e non ufficiale per l'infotainment AutoAI M01 con Android 9. Due applicazioni Android per rendere utilizzabili i comandi multimediali del volante e la luminosità del quadro strumenti senza sostituire il firmware OEM.

[English — full documentation](README.md) · [Risultati tecnici](docs/technical-findings.it.md) · [Compilazione e installazione](docs/install.it.md) · [Attività future](docs/open-issues.it.md)

## Perché questo repository

Dopo mesi di tentativi sono state individuate alcune soluzioni che altri proprietari potrebbero altrimenti dover riscoprire. Qui condividiamo il nostro codice sorgente, la procedura di compilazione locale e le interfacce rilevate, con il supporto di ChatGPT e Codex. Il progetto è destinato a chi lavora sui propri dispositivi; non garantisce compatibilità universale.

## Cosa funziona

| Funzione | Evidenza / stato |
| --- | --- |
| Next / Previous con AutoKit e Android Auto | Verificato sulla vettura, anche in background |
| Ottocast | Cambio traccia funzionante; modello preciso e percorso indipendente non accertati |
| Avvio del bridge dopo reboot | Verificato senza apertura manuale; osservato un ritardo |
| Avvio anticipato tramite listener notifiche | Presente nel sorgente V2; miglioramento non cronometrato separatamente |
| Luminosità quadro | Regolazione manuale e preset Giorno 7 / Notte 1 collaudati |
| Apple CarPlay | Da verificare separatamente |
| Luminosità automatica | Esclusa dalla versione pubblica: stato luci di posizione inadeguato |
| Equalizzatore Custom | Solo diagnosi |

## Le due applicazioni

### EMC Steering Bridge

![Grafica illustrativa di Steering Bridge](docs/images/steering-bridge-cover.jpg)

<img src="apps/steering/res/mipmap-nodpi/ic_launcher.png" width="72" alt="Icona di Steering Bridge">

Ripristina i comandi multimediali Next / Previous del volante nella configurazione AutoKit / Android Auto verificata. Il cambio traccia ha funzionato anche con Ottocast. CarPlay rimane da verificare separatamente.

[Codice sorgente](apps/steering/) · [Installazione](docs/install.it.md)

### EMC Luminosità

![Grafica illustrativa di EMC Luminosità](docs/images/brightness-control-cover.jpg)

<img src="apps/brightness/res/mipmap-nodpi/emc_icon.png" width="72" alt="Icona di EMC Luminosità">

Regolazione manuale della luminosità del quadro strumenti con preset rapidi giorno e notte. Il passaggio automatico non fa parte di questa anteprima del sorgente.

[Codice sorgente](apps/brightness/) · [Installazione](docs/install.it.md)

## Piattaforma verificata

- Vettura: EMC Wave 3, piattaforma correlata Kaiyi X3 Pro (altre varianti non verificate).
- Infotainment: AutoAI (Dalian), XAUTO M01, NXP i.MX8QuadXPlus, ARM64, Android 9 / API 28.
- Firmware osservato: `Android/m01cbu2/m01cbu2:9/M0.20.00.03.00105.S01/20220609:userdebug/dev-keys`.
- AutoKit: `cn.manstep.phonemirrorBox`; Android Auto testato tramite Carlinkit 2.

## Contenuto

- `apps/steering/`: bridge in foreground, inoltro MediaSession mirato, avvio automatico opzionale e diagnostica locale.
- `apps/brightness/`: regolazione manuale via servizio Binder OEM, lettura prima e dopo la scrittura.
- `build.ps1`: compilazione e firma locale con Android SDK su Windows, senza interventi sulla vettura.
- `tools/observe-steering.ps1`: osservazione dei comandi, in sola lettura.
- `docs/`: mappa interfacce, installazione, rollback, limitazioni e attività future in entrambe le lingue.

## Sicurezza e privacy

Effettuare le prove esclusivamente a vettura ferma. Verificare hardware, firmware e interfaccia: i numeri delle transazioni Binder non sono API portabili. Il livello 1 può essere troppo scuro; il quadro deve restare leggibile. Le applicazioni non richiedono modifiche a bootloader, firmware, MCU, CAN, SELinux, APK OEM o partizioni di sistema. Non riprogrammare i comandi del cruise control o altri comandi di guida.

Il bridge richiede i permessi sensibili `READ_LOGS` e accesso alle notifiche per le sessioni multimediali. Esaminare il sorgente prima di concederli. Non legge il contenuto delle notifiche, non salva le righe integrali di log e non invia dati in rete. Nessuna app dichiara il permesso Internet. Consultare le istruzioni di rollback per disattivare il servizio e revocare i permessi.

Non sono inclusi APK originali, backup firmware, log integrali, foto personali, indirizzi di rete, seriali, dati di account o chiavi private. I nomi OEM sono riportati solo per interoperabilità e identificazione.

## Compilazione e licenza

Da PowerShell, nella cartella estratta, con Android Studio/JDK, SDK Android 35, Build Tools 36.0.0:

```powershell
powershell.exe -NoProfile -ExecutionPolicy Bypass -File .\build.ps1
```

Le APK vengono prodotte in `dist`. Ogni utente crea e conserva la propria chiave di firma. La procedura pubblica riorganizzata è stata controllata staticamente, ma non è ancora stata compilata e collaudata. Non aggiornare alla cieca APK private già installate: firma e versione potrebbero differire. Il sorgente luminosità usa la logica manuale V4 e l'icona successiva; il bridge usa il sorgente V2 (version code 4). La versione precedente V1 è stata verificata dal vivo.

Codice originale e documentazione sono distribuiti con [licenza MIT](LICENSE). Il software proprietario OEM non fa parte del progetto. Questa è un'anteprima del sorgente, non una release binaria validata. Contributi e segnalazioni sono benvenuti: anonimizzare i dati prima di condividerli.
