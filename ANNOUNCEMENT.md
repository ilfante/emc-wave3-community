# Community announcement / Presentazione del progetto

## English

**EMC Wave 3 / Kaiyi X3 Pro: steering-wheel media controls and instrument-cluster brightness**

After months of troubleshooting my Android-based car head unit, I finally found a working solution to a couple of annoying issues: Next/Previous buttons not reaching Android Auto through AutoKit, and inconvenient instrument-cluster brightness adjustment.

Instead of keeping the results to myself, I decided to document the work and share the source code. The repository includes the OEM media-routing findings, key mappings, a standalone steering bridge with optional startup, and a manual brightness controller with day/night presets. It also documents an OEM Bluetooth PAUSE conflict and the unfinished custom equalizer startup investigation.

The tools were tested on an AutoAI M01 Android 9 head unit. This is an independent, AI-assisted community project, not an official firmware update. Track changing also worked with Ottocast; its exact routing has not been isolated. Other firmware versions and Apple CarPlay still require testing. The reorganized public build has not yet been compiled. No personal data, manufacturer APKs or firmware backups are included.

I've benefited a lot from the work other people have shared online. I hope this helps the next owner avoid spending months figuring out the same things. Test reports and contributions are welcome.

## Italiano

**EMC Wave 3 / Kaiyi X3 Pro: comandi al volante e luminosità del quadro**

Dopo mesi di tentativi con l'infotainment della mia auto, sono finalmente riuscito a far funzionare i comandi avanti e indietro delle tracce con Android Auto tramite AutoKit e a rendere molto più comoda la regolazione della luminosità del quadro strumenti.

Ho deciso di condividere il codice e le informazioni tecniche che abbiamo raccolto, invece di tenerle soltanto per me. Nel repository ci sono le due applicazioni, le istruzioni per compilarle, la mappa dei comandi originali, le procedure di verifica e le cose ancora da sistemare, come l'equalizzatore Custom all'avvio.

Il progetto è indipendente, sviluppato con il supporto di ChatGPT e Codex e provato su un infotainment AutoAI M01 con Android 9. Anche con Ottocast il cambio traccia ha funzionato, ma il suo percorso non è ancora stato isolato. CarPlay e altri firmware restano da verificare. La procedura pubblica di compilazione non è ancora stata collaudata. Non è un aggiornamento ufficiale della casa e non contiene firmware proprietario, log integrali o dati personali.

In passato mi sono trovato spesso a risolvere problemi grazie al lavoro che altre persone avevano deciso di condividere. Mi sembra giusto fare altrettanto, sperando che chi si troverà nella mia stessa situazione non debba ripartire da zero.
