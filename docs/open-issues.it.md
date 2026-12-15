# Attività future e limitazioni

[English](open-issues.md) · [Indice italiano](../README.it.md)

- **Equalizzatore Custom all'avvio:** investigare SettingsService; nessuna correzione ancora.
- **Google voice / microfono Carlinkit 2:** i comandi vocali non venivano rilevati; tracciare il percorso del segnale e verificare l'accesso al microfono OEM. Nessuna soluzione collaudata.
- **Overlay debug Android Auto:** l'opzione sviluppatore “Attiva overlay di debug” era attiva ed è la probabile causa del riquadro di testo verde. Disabilitarla sul telefono; da verificare alla riconnessione.
- **Luminosità automatica:** cercare un segnale ambientale affidabile o usare il calcolo solare opzionale. Le luci di posizione non bastano. Conservare i comandi manuali.
- **Luminosità dal volante:** input del bilanciere sinistro non identificato; evitare modifiche a cruise, limitatore e altri comandi di guida.
- **Bridge:** misurare la latenza V2, provare risveglio, accensione fisica, CarPlay e altre configurazioni Ottocast. Pressioni estremamente rapide possono perdersi. Nessuna compatibilità universale garantita.
- **Launcher:** icone esterne più piccole delle OEM; il PNG 212 × 212 nodpi non ha risolto visibilmente. Launcher lasciato invariato.
- **Localizzazione italiana OEM:** rinviata. Firmware originale invariato.

Per contribuire, includere solo modello di vettura e infotainment, versione Android e build firmware, sintomi precisi, estratto minimo di log anonimizzato e risultati di prova/rollback. Non caricare logcat completi, firmware originali, screenshot personali o chiavi.
