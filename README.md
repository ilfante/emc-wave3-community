# EMC Wave 3 / Kaiyi X3 Pro — Community Infotainment Tools

![EMC Wave 3 Community — project cover](docs/images/emc-community-cover.jpg)

[Italiano — documentazione separata](README.it.md) · [Discussions / Discussioni](https://github.com/ilfante/emc-wave3-community/discussions) · [Issues / Segnalazioni](https://github.com/ilfante/emc-wave3-community/issues)

*Grafica illustrativa, non una fotografia del sistema installato. CarPlay da verificare separatamente.*

*Illustrative community artwork, not a photograph of the installed system. CarPlay compatibility has not yet been independently tested.*

**Italiano**

Progetto di ricerca open source, indipendente, non ufficiale e in continua evoluzione, dedicato all'esplorazione delle potenzialità dell'infotainment AutoAI M01 con Android 9 della EMC Wave 3 / Kaiyi X3 Pro. Le prime applicazioni riguardano i comandi multimediali del volante e la luminosità del quadro strumenti, senza sostituire il firmware OEM.

[English — full documentation](README.md) · [Risultati tecnici](docs/technical-findings.it.md) · [Compilazione e installazione](docs/install.it.md) · [Attività future](docs/open-issues.it.md)

**English**

An independent, continuously evolving open-source research project exploring the capabilities of the EMC Wave 3 / Kaiyi X3 Pro AutoAI-based Android 9 infotainment system. The first utilities address steering-wheel media controls and instrument-cluster brightness, without replacing OEM firmware.

[Italiano — documentazione completa](README.it.md) · [Technical findings](docs/technical-findings.md) · [Build and install](docs/install.md) · [Open issues](docs/open-issues.md)

## La visione del progetto / Project vision — un punto di partenza / a starting point

**Italiano**

Questo progetto non ha un elenco prestabilito di funzionalità né un traguardo definitivo. Il suo obiettivo più ampio è scoprire, documentare e rendere accessibili, dove tecnicamente possibile e in condizioni di sicurezza, le interfacce, i servizi, gli eventi, i parametri e le funzionalità già presenti nell'infotainment della Wave 3.

Le prime due applicazioni sono esempi concreti: risolvere piccoli problemi quotidiani e aggiungere qualche funzionalità utile. Non rappresentano il fine ultimo del progetto. Condividendo le analisi, le mappe delle interfacce, le procedure riproducibili e il codice sorgente originale, vogliamo offrire a proprietari e sviluppatori una base da cui partire per creare nuove integrazioni, automazioni e personalizzazioni.

Ogni scoperta può diventare il punto di partenza per quella successiva, aprendo strade a cui oggi magari non abbiamo ancora pensato. In questo senso, l'unico limite è la fantasia, nel rispetto dei vincoli reali dell'hardware, del firmware, della compatibilità e della sicurezza. Non tutte le interfacce individuate sono adatte a essere modificate; i sistemi di guida e quelli critici per la sicurezza restano fuori dalle nostre sperimentazioni.

È un lavoro collettivo in continua evoluzione, non un prodotto finito né la promessa di rendere disponibile ogni singola funzione. Domande, idee, nuove scoperte e contributi sono benvenuti. Condividiamo quello che impariamo affinché chi verrà dopo non debba ripartire da zero.

[Partecipa alle discussioni della community](https://github.com/ilfante/emc-wave3-community/discussions) · [Segnala un problema riproducibile](https://github.com/ilfante/emc-wave3-community/issues)

**English**

This project has no fixed feature list or predetermined endpoint. Its broader purpose is to discover, document and make accessible, wherever technically feasible and safe, the interfaces, services, events, parameters and capabilities already present in the Wave 3 infotainment system.

The first two applications are practical examples: solving everyday annoyances and adding a few useful features. They are not the ultimate purpose of the project. By sharing the underlying research, interface mappings, reproducible experiments and original source code, we hope to give owners and developers a foundation for building their own integrations, automations and customizations.

The idea is to turn each discovery into a starting point for the next one. New possibilities may emerge that we have not even considered yet. In that sense, imagination is the limit — within the real constraints of hardware, firmware, compatibility and safety. Not every discovered interface is suitable for modification, and driving-related or safety-critical systems are outside the scope of our experiments.

This is a continuously evolving community effort, not a finished product or a promise to expose every function. Questions, independent findings, ideas and contributions are welcome. We share what we learn so that the next person does not have to start from scratch.

[Join the community discussions](https://github.com/ilfante/emc-wave3-community/discussions) · [Report a reproducible issue](https://github.com/ilfante/emc-wave3-community/issues)

## Cosa funziona / What works

| Funzione / Feature | Stato / Status |
| --- | --- |
| Next / Previous con AutoKit e Android Auto<br>Next / Previous with AutoKit + Android Auto | Verificato sulla vettura, anche in background<br>Confirmed on the vehicle, including background playback |
| Ottocast | Cambio traccia funzionante; modello preciso e percorso indipendente non accertati<br>Track changing reported working; exact model and independent routing not established |
| Avvio del bridge dopo reboot<br>Boot startup of steering bridge | Verificato senza apertura manuale; osservato un ritardo<br>Confirmed after a full reboot without opening the app; initial delay observed |
| Avvio anticipato tramite listener notifiche<br>Earlier startup via notification listener | Presente nel sorgente V2; miglioramento non cronometrato separatamente<br>Included in V2 source; improvement not independently timed |
| Luminosità quadro<br>Instrument-cluster brightness | Regolazione manuale e preset Giorno 7 / Notte 1 collaudati<br>Manual +/- and day 7 / night 1 presets tested on the vehicle |
| Apple CarPlay | Da verificare separatamente<br>Not yet tested independently |
| Luminosità automatica<br>Automatic ambient-light brightness | Esclusa dalla versione pubblica: stato luci di posizione inadeguato<br>Not implemented in public build; position-light status is unsuitable |
| Equalizzatore Custom<br>Custom EQ restoration | Solo diagnosi<br>Investigation only |

## Le due applicazioni / The two applications

### EMC Steering Bridge

![Steering Bridge — artwork and icon](docs/images/steering-bridge-cover.jpg)

<img src="apps/steering/res/mipmap-nodpi/ic_launcher.png" width="72" alt="Steering Bridge — artwork and icon">

**Italiano**

Ripristina i comandi multimediali Next / Previous del volante nella configurazione AutoKit / Android Auto verificata. Il cambio traccia ha funzionato anche con Ottocast. CarPlay rimane da verificare separatamente.

[Codice sorgente](apps/steering/) · [Installazione](docs/install.it.md)

**English**

Restores the Next / Previous steering-wheel media controls for the tested AutoKit / Android Auto setup. Ottocast track changing was also observed. CarPlay remains to be tested separately.

[Source code](apps/steering/) · [Installation](docs/install.md)

### EMC Luminosità / Brightness Control

![Brightness Control — artwork and icon](docs/images/brightness-control-cover.jpg)

<img src="apps/brightness/res/mipmap-nodpi/emc_icon.png" width="72" alt="Brightness Control — artwork and icon">

**Italiano**

Regolazione manuale della luminosità del quadro strumenti con preset rapidi giorno e notte. Il passaggio automatico non fa parte di questa anteprima del sorgente.

[Codice sorgente](apps/brightness/) · [Installazione](docs/install.it.md)

**English**

Manual instrument-cluster brightness adjustment with quick day and night presets. Automatic switching is not part of this source preview.

[Source code](apps/brightness/) · [Installation](docs/install.md)

## Piattaforma verificata / Tested platform

**Italiano**

- Vettura: EMC Wave 3, piattaforma correlata Kaiyi X3 Pro (altre varianti non verificate).
- Infotainment: AutoAI (Dalian), XAUTO M01, NXP i.MX8QuadXPlus, ARM64, Android 9 / API 28.
- Firmware osservato: `Android/m01cbu2/m01cbu2:9/M0.20.00.03.00105.S01/20220609:userdebug/dev-keys`.
- AutoKit: `cn.manstep.phonemirrorBox`; Android Auto testato tramite Carlinkit 2.

**English**

- Vehicle: EMC Wave 3, related Kaiyi X3 Pro platform (other variants unverified).
- Head unit: AutoAI (Dalian), XAUTO M01, NXP i.MX8QuadXPlus; Android 9 / API 28, ARM64.
- Observed firmware: `Android/m01cbu2/m01cbu2:9/M0.20.00.03.00105.S01/20220609:userdebug/dev-keys`.
- AutoKit package: `cn.manstep.phonemirrorBox`. Carlinkit 2 was used for Android Auto testing.

## Contenuto / Contents

**Italiano**

- `apps/steering/`: bridge in foreground, inoltro MediaSession mirato, avvio automatico opzionale e diagnostica locale.
- `apps/brightness/`: regolazione manuale via servizio Binder OEM, lettura prima e dopo la scrittura.
- `build.ps1`: compilazione e firma locale con Android SDK su Windows, senza interventi sulla vettura.
- `tools/observe-steering.ps1`: osservazione dei comandi, in sola lettura.
- `docs/`: mappa interfacce, installazione, rollback, limitazioni e attività future in entrambe le lingue.

**English**

- `apps/steering/`: foreground steering bridge with targeted MediaSession dispatch, opt-in boot startup, and local diagnostics.
- `apps/brightness/`: manual cluster brightness client using the original Binder service. Reads before writes and checks the value afterward.
- `build.ps1`: Windows Android SDK build and local signing; does not touch the vehicle.
- `tools/observe-steering.ps1`: read-only diagnostic filter.
- `docs/`: interface mapping, installation/rollback, limitations and open issues.

## Sicurezza e privacy / Safety and privacy

**Italiano**

Effettuare le prove esclusivamente a vettura ferma. Verificare hardware, firmware e interfaccia: i numeri delle transazioni Binder non sono API portabili. Il livello 1 può essere troppo scuro; il quadro deve restare leggibile. Le applicazioni non richiedono modifiche a bootloader, firmware, MCU, CAN, SELinux, APK OEM o partizioni di sistema. Non riprogrammare i comandi del cruise control o altri comandi di guida.

Il bridge richiede i permessi sensibili `READ_LOGS` e accesso alle notifiche per le sessioni multimediali. Esaminare il sorgente prima di concederli. Non legge il contenuto delle notifiche, non salva le righe integrali di log e non invia dati in rete. Nessuna app dichiara il permesso Internet. Consultare le istruzioni di rollback per disattivare il servizio e revocare i permessi.

Non sono inclusi APK originali, backup firmware, log integrali, foto personali, indirizzi di rete, seriali, dati di account o chiavi private. I nomi OEM sono riportati solo per interoperabilità e identificazione.

**English**

Test only while safely parked. Confirm the exact firmware and interface before installing; transaction numbers are not portable APIs. Brightness level 1 may be too dark in some conditions; the driver must retain a readable instrument cluster. No bootloader, firmware, MCU, CAN, SELinux, OEM APK, or system partition changes are required by these utilities. Do not repurpose cruise-control or other driving-related controls.

The steering bridge requests sensitive `READ_LOGS` and notification-listener access for media sessions. Review the source before granting them. It does not read notification contents, persist raw log lines, or send data to a network. Neither app declares Internet permission. Log output contains bridge status. Disable or uninstall the app to revoke its operational access; see the rollback instructions.

No original manufacturer binaries, raw logs, serial numbers, network addresses, private signing keys, account information or personal photos are included. Names of OEM components are used only for interoperability and identification.

## Compilazione e licenza / Build status and licensing

**Italiano**

Da PowerShell, nella cartella estratta, con Android Studio/JDK, SDK Android 35, Build Tools 36.0.0:

```powershell
powershell.exe -NoProfile -ExecutionPolicy Bypass -File .\build.ps1
```

Le APK vengono prodotte in `dist`. Ogni utente crea e conserva la propria chiave di firma. La procedura pubblica riorganizzata è stata controllata staticamente, ma non è ancora stata compilata e collaudata. Non aggiornare alla cieca APK private già installate: firma e versione potrebbero differire. Il sorgente luminosità usa la logica manuale V4 e l'icona successiva; il bridge usa il sorgente V2 (version code 4). La versione precedente V1 è stata verificata dal vivo.

Codice originale e documentazione sono distribuiti con [licenza MIT](LICENSE). Il software proprietario OEM non fa parte del progetto. Questa è un'anteprima del sorgente, non una release binaria validata. Contributi e segnalazioni sono benvenuti: anonimizzare i dati prima di condividerli.

**English**

The app interface currently uses Italian labels; English documentation includes the button meanings. The Java sources were recovered from the working development scripts. The public brightness build intentionally uses the manual V4 logic, with the later icon. The steering source is V2 (version code 4); the earlier V1 behavior was verified live. The reorganized public build script and combined public package have been statically checked but have **not** been built or installed in this release environment. No signed APK is supplied. Build locally following the guide.

Original source code and documentation are provided under the [MIT license](LICENSE). OEM software is not part of this project. This is a source preview, not a fully validated binary release.

Developed through vehicle testing and AI-assisted coding/research (ChatGPT and Codex). Contributions and additional firmware test reports are welcome; redact personal data before posting.
