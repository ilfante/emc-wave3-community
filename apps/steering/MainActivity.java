package local.emc.steeringbridge;

import android.Manifest;
import android.app.*;
import android.content.*;
import android.content.pm.PackageManager;
import android.graphics.Color;
import android.media.session.*;
import android.os.*;
import android.provider.Settings;
import android.service.notification.NotificationListenerService;
import android.util.Log;
import android.view.*;
import android.widget.*;
import java.io.*;
import java.util.*;
import java.util.regex.*;
import java.lang.Process;
import android.media.session.MediaController;

public final class MainActivity extends Activity {
    private static final String TAG = "EMC_STEER";
    private static final String TARGET = "cn.manstep.phonemirrorBox";
    private static final String CHANNEL = "emc_steering";
    private static final int NOTICE = 3201;
    private static volatile String state = "Bridge fermo";
    private static volatile int delivered = 0, skipped = 0;
    private static volatile boolean running = false;
    private final Handler ui = new Handler(Looper.getMainLooper());
    private TextView status;
    private Switch boot;
    private static SharedPreferences prefs(Context c) { return c.getSharedPreferences("bridge", 0); }
    private static ComponentName listener(Context c) { return new ComponentName(c, MediaAccess.class); }
    private static boolean logPermission(Context c) { return c.checkSelfPermission(Manifest.permission.READ_LOGS) == PackageManager.PERMISSION_GRANTED; }
    private static boolean mediaPermission(Context c) {
        try {
            c.getSystemService(MediaSessionManager.class).getActiveSessions(listener(c));
            return true;
        } catch (RuntimeException e) { return false; }
    }
    private static void report(String s) { state = s; Log.i(TAG, s); }
    private static void startBridge(Context c) { c.startForegroundService(new Intent(c, Bridge.class)); }
    private Button button(String text, int color) {
        Button b = new Button(this); b.setText(text); b.setTextSize(21); b.setAllCaps(false); b.setTextColor(Color.WHITE); b.setBackgroundTintList(android.content.res.ColorStateList.valueOf(color));
        return b;
    }
    @Override public void onCreate(Bundle b) {
        super.onCreate(b);
        LinearLayout root = new LinearLayout(this); root.setOrientation(LinearLayout.VERTICAL); root.setBackgroundColor(0xff141c26); root.setPadding(22,12,22,12);
        TextView title = new TextView(this); title.setText("EMC Steering Bridge"); title.setTextColor(Color.WHITE); title.setTextSize(27); root.addView(title);
        status = new TextView(this); status.setTextColor(0xffd7e5f5); status.setTextSize(19); root.addView(status,new LinearLayout.LayoutParams(-1,0,1));
        LinearLayout row = new LinearLayout(this);
        Button on = button("ATTIVA",0xff1762a9), off = button("DISATTIVA",0xff34485c), access = button("Accesso media",0xff34485c);
        for (Button v : new Button[]{on,off,access}) row.addView(v,new LinearLayout.LayoutParams(0,-1,1));
        root.addView(row,new LinearLayout.LayoutParams(-1,0,0.65f));
        boot = new Switch(this); boot.setText("Avvia all'accensione (dopo collaudo)"); boot.setTextColor(Color.WHITE); boot.setTextSize(18); boot.setChecked(prefs(this).getBoolean("boot",false));
        boot.setOnCheckedChangeListener((v,checked)->prefs(this).edit().putBoolean("boot",checked).commit()); root.addView(boot);
        access.setOnClickListener(v->{try {startActivity(new Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS));} catch(RuntimeException e) {report("Impostazioni accesso media non disponibili");}});
        on.setOnClickListener(v->{
            if (!logPermission(this)) {report("Manca il permesso READ_LOGS: autorizzare via ADB"); return;}
            if (!mediaPermission(this)) {report("Manca l'accesso media: autorizzare il listener"); return;}
            prefs(this).edit().putBoolean("enabled",true).commit();
            try {startBridge(this);} catch(RuntimeException e) {prefs(this).edit().putBoolean("enabled",false).commit();report("Avvio non riuscito: "+e.getClass().getSimpleName());}
        });
        off.setOnClickListener(v->{prefs(this).edit().putBoolean("enabled",false).commit();stopService(new Intent(this,Bridge.class));report("Bridge disattivato");});
        setContentView(root);
    }
    private final Runnable refresh = new Runnable() {public void run(){
        status.setText((running?"Servizio attivo":"Servizio fermo")+" | AutoKit\nLog: "+(logPermission(MainActivity.this)?"OK":"NON AUTORIZZATO")+" | Media: "+(mediaPermission(MainActivity.this)?"OK":"NON AUTORIZZATO")+"\nComandi inviati: "+delivered+" | Ignorati: "+skipped+"\n"+state);
        ui.postDelayed(this,900);
    }};
    @Override protected void onResume(){super.onResume();ui.removeCallbacks(refresh);ui.post(refresh);}
    @Override protected void onPause(){ui.removeCallbacks(refresh);super.onPause();}

    // Only the platform media-session authorization is used; notification contents are not read or stored.
    private static void autoStart(Context c, String source) {
        boolean enabled = prefs(c).getBoolean("boot",false) && prefs(c).getBoolean("enabled",false);
        Log.i(TAG, source + " uptime_ms=" + SystemClock.elapsedRealtime() + " auto=" + enabled + " running=" + running);
        if (!enabled || running) return;
        if (!logPermission(c)) {report("Avvio automatico: permesso log mancante");return;}
        try {startBridge(c);} catch(RuntimeException e) {report("Avvio automatico non riuscito ("+source+"): "+e.getClass().getSimpleName());}
    }
    public static final class MediaAccess extends NotificationListenerService {
        @Override public void onListenerConnected() {
            super.onListenerConnected();
            autoStart(this,"MEDIA_LISTENER_CONNECTED");
        }
    }
    public static final class Boot extends BroadcastReceiver {
        @Override public void onReceive(Context c,Intent i) {
            if(Intent.ACTION_BOOT_COMPLETED.equals(i.getAction())) autoStart(c,"BOOT_COMPLETED");
        }
    }
    public static final class Bridge extends Service {
        // Exact OEM route, not every RpcKeyManager callback (which is duplicated across processes).
        private static final Pattern COMMAND=Pattern.compile("\\[CommonService\\]\\[CmdManager\\]\\s*:\\s*doCmd\\s+pcgName\\s+(\\S+)\\s+cmd\\s+(258|259)\\s+state\\s+(\\d+)\\s+source\\s+(\\d+)\\b");
        private static final Pattern LOG_LINE=Pattern.compile("^\\d{2}-\\d{2}\\s+\\d{2}:\\d{2}:\\d{2}\\.\\d+");
        private final HashMap<Integer,Long> pending=new HashMap<>();
        private volatile boolean live;
        private volatile Process logcat;
        private Thread worker;
        @Override public IBinder onBind(Intent i){return null;}
        @Override public int onStartCommand(Intent i,int flags,int id){
            NotificationManager nm=getSystemService(NotificationManager.class);
            nm.createNotificationChannel(new NotificationChannel(CHANNEL,"Comandi volante",NotificationManager.IMPORTANCE_LOW));
            PendingIntent open=PendingIntent.getActivity(this,0,new Intent(this,MainActivity.class),PendingIntent.FLAG_UPDATE_CURRENT|PendingIntent.FLAG_IMMUTABLE);
            Notification n=new Notification.Builder(this,CHANNEL).setSmallIcon(android.R.drawable.ic_media_play).setContentTitle("EMC Steering Bridge").setContentText("Next / Previous - AutoKit").setContentIntent(open).setOngoing(true).build();
            startForeground(NOTICE,n);
            if(!prefs(this).getBoolean("enabled",false)||!logPermission(this)) {report("Bridge non abilitato o permesso log mancante");stopSelf();return START_NOT_STICKY;}
            if(worker==null){Log.i(TAG,"BRIDGE_START uptime_ms="+SystemClock.elapsedRealtime());live=true;running=true;worker=new Thread(this::observe,"EMC-Steering");worker.start();}
            return START_STICKY;
        }
        private void observe(){
            while(live){
                pending.clear();
                Process p=null;
                try{
                    p=new ProcessBuilder("/system/bin/logcat","-T","1","-v","threadtime").redirectErrorStream(true).start();logcat=p;
                    if(!live){p.destroy();break;}
                    report("In ascolto dei comandi OEM AutoKit");
                    boolean firstRecord=true;
                    try(BufferedReader reader=new BufferedReader(new InputStreamReader(p.getInputStream(),"UTF-8"))){
                        String line;
                        while(live&&(line=reader.readLine())!=null){
                            // -T 1 may replay one old record. Discard it and require a new down/up pair.
                            if(firstRecord&&LOG_LINE.matcher(line).find()){firstRecord=false;continue;}
                            Matcher m=COMMAND.matcher(line); if(!m.find())continue;
                            int cmd=Integer.parseInt(m.group(2)), phase=Integer.parseInt(m.group(3));
                            if(!TARGET.equals(m.group(1))||!"0".equals(m.group(4))){pending.remove(cmd);continue;}
                            long now=SystemClock.elapsedRealtime();
                            if(phase==0){pending.put(cmd,now);continue;}
                            Long down=pending.remove(cmd);
                            if(phase==1&&down!=null&&now-down<=1800&&live&&prefs(this).getBoolean("enabled",false)) forward(cmd);
                        }
                    }
                }catch(Exception e){if(live)report("Lettura log interrotta: "+e.getClass().getSimpleName());}
                finally{if(p!=null)p.destroy();logcat=null;pending.clear();}
                if(live){report("Logcat terminato: nuovo tentativo tra 3 s");try{Thread.sleep(3000);}catch(InterruptedException e){break;}}
            }
        }
        private void forward(int cmd){
            try{
                if(!live||!prefs(this).getBoolean("enabled",false))return;
                List<MediaController> sessions=getSystemService(MediaSessionManager.class).getActiveSessions(listener(this));
                MediaController target=null;int playing=0;
                for(MediaController c:sessions){
                    PlaybackState ps=c.getPlaybackState();
                    if(ps==null||ps.getState()!=PlaybackState.STATE_PLAYING)continue;
                    playing++;
                    if(TARGET.equals(c.getPackageName()))target=c;
                }
                if(target==null||playing!=1){skipped++;report("Ignorato: sessione AutoKit in riproduzione non univoca");return;}
                int key=cmd==259?KeyEvent.KEYCODE_MEDIA_NEXT:KeyEvent.KEYCODE_MEDIA_PREVIOUS;
                long now=SystemClock.uptimeMillis();
                if(!live||!prefs(this).getBoolean("enabled",false))return;
                boolean d=target.dispatchMediaButtonEvent(new KeyEvent(now,now,KeyEvent.ACTION_DOWN,key,0));
                boolean u=target.dispatchMediaButtonEvent(new KeyEvent(now,SystemClock.uptimeMillis(),KeyEvent.ACTION_UP,key,0));
                if(d&&u){delivered++;report((cmd==259?"NEXT":"PREVIOUS")+" inviato ad AutoKit");}
                else{skipped++;report("Comando non accettato integralmente dalla sessione");}
            }catch(RuntimeException e){skipped++;report("Inoltro non disponibile: "+e.getClass().getSimpleName());}
        }
        @Override public void onDestroy(){live=false;running=false;Process p=logcat;if(p!=null)p.destroy();if(worker!=null)worker.interrupt();stopForeground(true);super.onDestroy();}
    }
}
