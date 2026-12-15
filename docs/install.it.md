# Compilazione, installazione, prova e rollback

[English](install.md) · [Indice italiano](../README.it.md)

## Prerequisiti

Windows PowerShell, JDK di Android Studio (o compatibile con `javac --release 8`), SDK Android piattaforma 35, Build Tools 36.0.0 e platform-tools (ADB). Sono le versioni del flusso di compilazione originale. Usare una connessione locale fidata alla propria autoradio; non esporre ADB pubblicamente. Abilitare il debug solo per le prove e disabilitarlo quando non necessario.

## Compilazione locale

Dalla cartella del repository:

```powershell
powershell.exe -NoProfile -ExecutionPolicy Bypass -File .\build.ps1
```

Parametri opzionali: `-App steering`, `-App brightness`, `-Sdk`, `-Jdk` e `-KeyDirectory`. Lo script richiede password per le chiavi di firma locali. Conservare chiavi e password privatamente, con un backup sicuro. Output: `dist/emc-steering.apk` e `dist/emc-brightness.apk`. Non viene eseguita alcuna operazione sul dispositivo. La procedura pubblica riorganizzata non è ancora stata eseguita su Windows nell'ambiente di preparazione della release.

**Installazioni private precedenti:** la build pubblica usa chiavi locali dell'utente; non può aggiornare APK firmate con una chiave diversa. Il manifest luminosità è V4 e non può aggiornare una versione privata più recente senza migrazione appropriata. Non disinstallare una versione funzionante per provare questa anteprima. Salvare le impostazioni se necessario e scegliere consapevolmente se sostituirla.

## Verifica dell'infotainment

```powershell
adb devices -l
$serial = Read-Host 'Inserisci il seriale ADB dalla lista'
adb -s $serial shell getprop ro.build.fingerprint
adb -s $serial shell getprop ro.build.version.sdk
```

Fermarsi se hardware/firmware non corrispondono; verificare prima le interfacce sul dispositivo. Installare solo l'app da provare:

```powershell
adb -s $serial install .\dist\emc-steering.apk
adb -s $serial install .\dist\emc-brightness.apk
```

## Autorizzazioni bridge (Android 9)

```powershell
adb -s $serial shell pm grant local.emc.steeringbridge android.permission.READ_LOGS
adb -s $serial shell "cmd notification allow_listener 'local.emc.steeringbridge/.MainActivity`$MediaAccess' 0"
adb -s $serial shell settings get secure enabled_notification_listeners
adb -s $serial shell am start -n local.emc.steeringbridge/.MainActivity
```

Sono permessi sensibili: concederli dopo aver esaminato il codice. Se `cmd notification` non è disponibile, usare la schermata di accesso notifiche e selezionare EMC Steering Bridge - Media. Il componente deve terminare in `MainActivity$MediaAccess`, non semplicemente `MainActivity`. Alcuni firmware possono rifiutare `READ_LOGS`: non aggirare le protezioni di sistema.

Premere ATTIVA. Avviare AutoKit e la musica; verificare Next e Previous, poi anche con AutoKit in background. Arrestare la musica e verificare che non vengano inviati comandi indesiderati. Passare alla radio e verificarne il comportamento. Il bridge inoltra soltanto con un'unica sessione multimediale in riproduzione appartenente ad AutoKit. Pressioni molto rapide possono perdersi; le sessioni in pausa non ricevono comandi in questa versione. CarPlay richiede una prova separata. Abilitare l'avvio automatico soltanto dopo le prove manuali.

```powershell
adb -s $serial shell dumpsys activity services local.emc.steeringbridge
adb -s $serial logcat -d -s EMC_STEER
```

Per una prova opzionale di reboot, solo a vettura ferma: `adb -s $serial reboot`; riconnettersi con la configurazione locale. Non aprire manualmente il bridge prima di verificare servizio e log. Il solo PID non dimostra l'inoltro dei comandi. Sospensione/risveglio e cicli di accensione fisici richiedono altre prove.

## Luminosità

Aprire EMC Luminosita a vettura ferma. Confrontare il valore iniziale con Vehicle > Meter Setting > Backlight. Modificare di un livello, controllare il quadro e il valore riletto. Provare Giorno 7 / Notte 1 solo quando la visibilità è adeguata. Toccare il numero per aggiornare la lettura. Ripristinare un livello confortevole con + / - o il menu OEM prima di guidare. La versione pubblica non include l'automatismo.

## Rollback

Disabilitare l'avvio automatico del bridge e premere DISATTIVA. Per rimuoverlo completamente:

```powershell
adb -s $serial shell "cmd notification disallow_listener 'local.emc.steeringbridge/.MainActivity`$MediaAccess' 0"
adb -s $serial shell pm revoke local.emc.steeringbridge android.permission.READ_LOGS
adb -s $serial uninstall local.emc.steeringbridge
```

Per la luminosità, ripristinare il livello desiderato nell'app o nel menu OEM prima di disinstallare (la disinstallazione non annulla il valore memorizzato):

```powershell
adb -s $serial uninstall local.emc.brightnessui
```

Non si prevede un ripristino degli APK di sistema, perché non vengono sostituiti. Le procedure sono specifiche per il dispositivo; il recupero del firmware è fuori dallo scopo del progetto.
