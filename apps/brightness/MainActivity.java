package local.emc.brightnessui;
import android.app.Activity;
import android.content.*;
import android.os.*;
import android.util.Log;
import android.widget.*;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.StateListDrawable;
import android.view.Gravity;
import android.util.TypedValue;

public final class MainActivity extends Activity {
    private static final String DESCRIPTOR="com.autoai.rpcservice.sdk.cls.aidl.IRpcServiceCls";
    private final Handler handler=new Handler(Looper.getMainLooper());
    private TextView status, value, heading;
    private LinearLayout root;
    private Button night,plus,minus,day;
    private static final int PRESET_NIGHT=101, PRESET_DAY=107;
    private int current=-1, generation;
    private boolean bound,pending,uncertain,workerStarted;
    private ServiceConnection connection;
    private void show(String s){
        Log.i("EMC_BRIGHT_CTL",s);
        status.setText(pending ? "Aggiornamento..." : (uncertain ? "Non confermato: tocca il valore" : (valid(current) ? "Valore confermato" : "Lettura in attesa")));
        value.setText(valid(current)&&!uncertain ? current+" / 10" : "-- / 10");
    }
    private boolean valid(int x){return x>=1 && x<=10;}
    private void buttons(){
        boolean ready=!pending&&!uncertain&&valid(current);
        plus.setEnabled(ready&&current<10);minus.setEnabled(ready&&current>1);
        day.setEnabled(ready);night.setEnabled(ready);
        value.setEnabled(!pending);status.setEnabled(!pending);
    }
    private void release(){if(bound){bound=false;try{unbindService(connection);}catch(IllegalArgumentException ignored){}}}
    private int call(IBinder b,int code,Integer arg) throws Exception {
        Parcel d=Parcel.obtain(),r=Parcel.obtain();
        try{d.writeInterfaceToken(DESCRIPTOR);if(arg!=null)d.writeInt(arg);
            if(!b.transact(code,d,r,0))throw new IllegalStateException("Transazione non supportata");
            r.readException();return r.readInt();}finally{d.recycle();r.recycle();}
    }
    private void start(final int operation){
        if(pending || (operation!=0 && (uncertain||!valid(current))))return;
        if(operation!=0&&operation!=-1&&operation!=1&&operation!=PRESET_DAY&&operation!=PRESET_NIGHT)return;
        final int g=++generation; pending=true;workerStarted=false;buttons();show("Connessione al servizio originale...");
        connection=new ServiceConnection(){
            public void onServiceConnected(ComponentName n,final IBinder b){
                if(g!=generation||!pending||workerStarted)return;
                workerStarted=true;
                new Thread(()->{
                    int before=-1,after=-1,rc=0,target=-1; boolean attempted=false;String message;
                    try{
                        if(!DESCRIPTOR.equals(b.getInterfaceDescriptor()))throw new IllegalStateException("Descriptor inatteso");
                        before=call(b,20,null);if(!valid(before))throw new IllegalStateException("Lettura non valida: "+before);
                        after=before;
                        if(operation!=0){
                            target=operation==PRESET_NIGHT?1:operation==PRESET_DAY?7:Math.max(1,Math.min(10,before+operation));
                            if(!valid(target))throw new IllegalStateException("Livello non valido");
                            if(target!=before){attempted=true;rc=call(b,3,target);Thread.sleep(400);after=call(b,20,null);
                                for(int j=0;j<4&&after!=target;j++){Thread.sleep(250);after=call(b,20,null);}}
                        }
                        message=operation==0?"Lettura RPC: "+after+" / 10":"Prima: "+before+" | Richiesto: "+target+" | Letto: "+after+" | Esito RPC: "+rc+(after==target?"\nValore confermato":"\nValore non confermato: verifica impostazioni OEM");
                    }catch(Exception e){after=-1;message="Errore: "+e.toString()+(attempted?"\nScrittura forse eseguita: verifica con lettura.":"");}
                    final int result=after;final boolean confirmed=valid(after)&&(operation==0||after==target);final String msg=message;
                    handler.post(()->{if(g!=generation||!pending)return;pending=false;release();current=valid(result)?result:-1;uncertain=!confirmed;show(msg);buttons();});
                },"emc-control").start();
            }
            public void onServiceDisconnected(ComponentName n){if(g==generation&&pending){uncertain=true;show("Servizio disconnesso. Attendere esito o riaprire app a vettura ferma.");}}
            public void onNullBinding(ComponentName n){failed(g,"Binder non disponibile");}
            public void onBindingDied(ComponentName n){if(g==generation&&pending){uncertain=true;show("Binding terminato. Verificare impostazioni OEM.");}}
        };
        Intent i=new Intent("com.autoai.rpcservice.cls");i.setClassName("com.autoai.rpcservice","com.autoai.rpcservice.RpcService");
        try{bound=bindService(i,connection,0);if(!bound){failed(g,"Bind rifiutato");return;}
            handler.postDelayed(()->{if(g==generation&&pending){if(!workerStarted){failed(g,"Timeout connessione");}else{uncertain=true;show("RPC in attesa. Nessuna nuova operazione consentita finche non termina.");}}},5000);
        }catch(Exception e){failed(g,"Errore bind: "+e);}
    }
    private void failed(int g,String message){if(g!=generation||!pending)return;pending=false;release();current=-1;uncertain=true;show(message);buttons();}
    private int dp(float x){return Math.round(x*getResources().getDisplayMetrics().density);}
    private GradientDrawable shape(int color,int stroke){
        GradientDrawable d=new GradientDrawable();d.setColor(color);d.setCornerRadius(dp(14));d.setStroke(dp(1),stroke);return d;
    }
    private Button makeButton(String title,int color){
        Button b=new Button(this);b.setText(title);b.setAllCaps(false);b.setTextColor(Color.WHITE);
        b.setTypeface(Typeface.DEFAULT,Typeface.BOLD);b.setGravity(Gravity.CENTER);b.setPadding(dp(6),0,dp(6),0);
        b.setMinHeight(0);b.setMinimumHeight(0);b.setMinWidth(0);b.setMinimumWidth(0);
        StateListDrawable bg=new StateListDrawable();
        bg.addState(new int[]{-android.R.attr.state_enabled},shape(0xff303740,0xff3d4652));
        bg.addState(new int[]{android.R.attr.state_pressed},shape(0xff466a8f,0xffa4caff));
        bg.addState(new int[]{},shape(color,0xff54718c));b.setBackground(bg);return b;
    }
    private TextView label(String t,int c){TextView v=new TextView(this);v.setText(t);v.setTextColor(c);v.setGravity(Gravity.CENTER);v.setIncludeFontPadding(false);v.setSingleLine(true);return v;}
    private LinearLayout.LayoutParams horizontal(float weight,int margin){LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(0,-1,weight);p.setMargins(margin,0,margin,0);return p;}
    public void onCreate(Bundle state){
        super.onCreate(state);
        root=new LinearLayout(this);root.setOrientation(LinearLayout.VERTICAL);root.setBackgroundColor(0xff141c26);root.setPadding(dp(14),dp(8),dp(14),dp(8));
        heading=label("Luminosit\u00e0 quadro",Color.WHITE);heading.setTypeface(Typeface.DEFAULT,Typeface.BOLD);
        root.addView(heading,new LinearLayout.LayoutParams(-1,0,0.19f));
        LinearLayout row=new LinearLayout(this);row.setGravity(Gravity.CENTER_VERTICAL);row.setOrientation(LinearLayout.HORIZONTAL);
        minus=makeButton("\u2212",0xff283a4c);minus.setContentDescription("Diminuisci luminosita quadro");row.addView(minus,horizontal(1,dp(5)));
        plus=makeButton("+",0xff1762a9);plus.setContentDescription("Aumenta luminosita quadro");row.addView(plus,horizontal(1,dp(5)));
        LinearLayout center=new LinearLayout(this);center.setOrientation(LinearLayout.VERTICAL);center.setGravity(Gravity.CENTER);center.setBackground(shape(0xff1d2c3b,0xff54718c));
        value=label("-- / 10",Color.WHITE);value.setTypeface(Typeface.DEFAULT,Typeface.BOLD);
        status=label("Lettura in attesa",0xffb7c8da);
        center.addView(value,new LinearLayout.LayoutParams(-1,0,0.69f));center.addView(status,new LinearLayout.LayoutParams(-1,0,0.31f));
        row.addView(center,horizontal(1.45f,dp(5)));
        root.addView(row,new LinearLayout.LayoutParams(-1,0,0.59f));
        LinearLayout bottom=new LinearLayout(this);bottom.setOrientation(LinearLayout.HORIZONTAL);bottom.setGravity(Gravity.CENTER);bottom.setPadding(dp(5),dp(8),dp(5),0);
        day=makeButton("\u2600\uFE0E  Giorno 7",0xff594523);night=makeButton("\u263E  Notte 1",0xff263954);
        day.setContentDescription("Giorno: luminosita 7");night.setContentDescription("Notte: luminosita 1");
        bottom.addView(day,horizontal(1,dp(5)));bottom.addView(night,horizontal(1,dp(5)));
        root.addView(bottom,new LinearLayout.LayoutParams(-1,0,0.22f));
        minus.setOnClickListener(v->start(-1));plus.setOnClickListener(v->start(1));
        day.setOnClickListener(v->start(PRESET_DAY));night.setOnClickListener(v->start(PRESET_NIGHT));
        value.setContentDescription("Valore luminosita, tocca per rileggere");
        value.setOnClickListener(v->start(0));status.setOnClickListener(v->start(0));
        setContentView(root);
        root.addOnLayoutChangeListener((v,l,t,r,b,ol,ot,orr,ob)->{
            int h=b-t,w=r-l;if(h<=0||w<=0||(h==ob-ot&&w==orr-ol))return;
            heading.setTextSize(TypedValue.COMPLEX_UNIT_PX,Math.min(h*0.095f,w*0.047f));
            value.setTextSize(TypedValue.COMPLEX_UNIT_PX,Math.min(h*0.22f,w*0.085f));
            status.setTextSize(TypedValue.COMPLEX_UNIT_PX,Math.min(h*0.049f,w*0.017f));
            minus.setTextSize(TypedValue.COMPLEX_UNIT_PX,h*0.28f);plus.setTextSize(TypedValue.COMPLEX_UNIT_PX,h*0.28f);
            day.setTextSize(TypedValue.COMPLEX_UNIT_PX,Math.min(h*0.085f,w*0.039f));night.setTextSize(TypedValue.COMPLEX_UNIT_PX,Math.min(h*0.085f,w*0.039f));
        });
        buttons();
    }
    @Override protected void onResume(){super.onResume();if(!pending)start(0);}
    protected void onDestroy(){generation++;pending=false;release();handler.removeCallbacksAndMessages(null);super.onDestroy();}
}
