package com.silentai.app;
import android.Manifest;
import android.app.*;
import android.app.role.RoleManager;
import android.content.*;
import android.content.pm.PackageManager;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.media.*;
import android.os.*;
import android.view.*;
import android.widget.*;
import org.json.*;
import java.io.*;
import java.text.DateFormat;
import java.util.*;
public class MainActivity extends Activity {
    final int BG=0xff10121a, PANEL=0xff202635, INK=0xfff0f2fb, MUTED=0xffb3bed5, ACCENT=0xffa9bbff;
    final Handler refresh=new Handler(Looper.getMainLooper());
    final Runnable expireRefresh=new Runnable(){public void run(){if(!recording){Store.all(MainActivity.this);render();}refresh.postDelayed(this,60000);}};
    LinearLayout root; GreetingRecorder recorder; MediaPlayer player; boolean recording=false;
    final BroadcastReceiver mode=new BroadcastReceiver(){public void onReceive(Context c,Intent i){render();}};
    @Override public void onCreate(Bundle b){super.onCreate(b);MorningReceiver.schedule(this);handleShare(getIntent());}
    @Override protected void onNewIntent(Intent i){super.onNewIntent(i);setIntent(i);handleShare(i);}
    void handleShare(Intent i){if(Intent.ACTION_SEND.equals(i.getAction())){String s=i.getStringExtra(Intent.EXTRA_TEXT);i.setAction(null);if(s!=null)editMessage(s);}}
    @Override protected void onResume(){super.onResume();render();refresh.postDelayed(expireRefresh,60000);IntentFilter f=new IntentFilter(AudioManager.RINGER_MODE_CHANGED_ACTION);if(Build.VERSION.SDK_INT>=33)registerReceiver(mode,f,Context.RECEIVER_EXPORTED);else registerReceiver(mode,f);}
    @Override protected void onPause(){super.onPause();refresh.removeCallbacks(expireRefresh);unregisterReceiver(mode);if(recording)stopRecording();if(player!=null){player.release();player=null;}}
    int dp(float n){return (int)(n*getResources().getDisplayMetrics().density+.5f);}
    TextView label(String text,int size,int color,boolean bold){TextView t=new TextView(this);t.setText(text);t.setTextSize(size);t.setTextColor(color);if(bold)t.setTypeface(Typeface.DEFAULT,Typeface.BOLD);t.setPadding(0,dp(4),0,dp(4));return t;}
    GradientDrawable shape(int color,int radius){GradientDrawable d=new GradientDrawable();d.setColor(color);d.setCornerRadius(dp(radius));return d;}
    LinearLayout panel(){LinearLayout p=new LinearLayout(this);p.setOrientation(1);p.setPadding(dp(16),dp(12),dp(16),dp(12));p.setBackground(shape(PANEL,18));LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(-1,-2);lp.bottomMargin=dp(12);root.addView(p,lp);return p;}
    void btn(LinearLayout p,String s,Runnable action){Button b=new Button(this);b.setText(s);b.setAllCaps(false);b.setTextColor(BG);b.setBackground(shape(ACCENT,12));LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(-1,dp(48));lp.topMargin=dp(8);p.addView(b,lp);b.setOnClickListener(v->action.run());}
    File greeting(){File wav=new File(getFilesDir(),"greeting.wav");return wav.exists()?wav:new File(getFilesDir(),"greeting.m4a");}
    File wavGreeting(){return new File(getFilesDir(),"greeting.wav");}
    void exportGreeting(){
        Intent i=new Intent(Intent.ACTION_CREATE_DOCUMENT);i.setType("audio/wav");i.addCategory(Intent.CATEGORY_OPENABLE);i.putExtra(Intent.EXTRA_TITLE,"SilentAI-greeting.wav");startActivityForResult(i,17);
    }
    @Override protected void onActivityResult(int request,int result,Intent data){
        super.onActivityResult(request,result,data);
        if(request!=17||result!=RESULT_OK||data==null||data.getData()==null)return;
        try(InputStream in=new FileInputStream(wavGreeting());OutputStream out=getContentResolver().openOutputStream(data.getData())){
            if(out==null)throw new IOException("Cannot write file");
            byte[] buf=new byte[4096];int n;while((n=in.read(buf))!=-1)out.write(buf,0,n);
            toast("Voice greeting exported. Upload only to a provider you trust.");
        }catch(IOException|SecurityException e){toast("Unable to export greeting");}
    }
    boolean role(){RoleManager r=getSystemService(RoleManager.class);return r!=null&&r.isRoleHeld(RoleManager.ROLE_CALL_SCREENING);}
    boolean silent(){return getSystemService(AudioManager.class).getRingerMode()==AudioManager.RINGER_MODE_SILENT;}
    void render(){
        ScrollView scroll=new ScrollView(this);scroll.setFillViewport(true);scroll.setBackgroundColor(BG);root=new LinearLayout(this);root.setOrientation(1);root.setPadding(dp(20),dp(18),dp(20),dp(24));scroll.addView(root);setContentView(scroll); if(Build.VERSION.SDK_INT>=35){scroll.setOnApplyWindowInsetsListener((v,insets)->{android.graphics.Insets bars=insets.getInsets(WindowInsets.Type.systemBars());v.setPadding(bars.left,bars.top,bars.right,bars.bottom);return insets;});scroll.requestApplyInsets();}
        root.addView(label("SilentAI",32,INK,true));root.addView(label("Your private voicemail companion",15,MUTED,false));
        LinearLayout p=panel();p.addView(label(Store.enabled(this)?(silent()?"●  Silent mode detected":"○  Silent mode is off"):"○  Monitoring paused",19,ACCENT,true));
        p.addView(label(role()?"Call observation enabled":"Call observation not configured",14,MUTED,false));
        Switch sw=new Switch(this);sw.setText("Monitor silent mode only");sw.setTextColor(INK);sw.setChecked(Store.enabled(this));p.addView(sw);sw.setOnCheckedChangeListener((v,b)->{getSharedPreferences(Store.PREF,0).edit().putBoolean("enabled",b).apply();render();});
        p=panel();p.addView(label("Silent calls · last 24 hours",21,INK,true));p.addView(label(Store.digest(this),17,ACCENT,true));p.addView(label("Only calls received while silent. Messages expire 24 hours after the call.",13,MUTED,false));btn(p,"Paste Samsung Text Call transcript",()->{
            String copied=readCopiedText();if(copied!=null)editMessage(copied);
        });
        btn(p,"Enter transcript manually",()->editMessage(""));
        p.addView(label("Samsung Phone → Recents → Text Call transcript → Copy. Return here, paste and select the original silent call.",13,MUTED,false));
        p=panel();p.addView(label("Your voice greeting",20,INK,true));p.addView(label("“Hi, this is my automated voicemail. Please tell me why you called. Your message will be recorded.”",15,MUTED,false));
        p.addView(label(greeting().exists()?"Greeting saved locally":"No greeting recorded",13,ACCENT,false));btn(p,recording?"Stop recording":"Record greeting",()->{if(recording)stopRecording();else startRecording();render();});
        if(greeting().exists()&&!recording)btn(p,"Listen to greeting",()->playGreeting());
        if(wavGreeting().exists()&&!recording)btn(p,"Export telephony greeting (.wav)",()->exportGreeting());
        p.addView(label("Record up to 60 seconds: a greeting in your own voice for a voicemail provider. Nothing is uploaded automatically.",13,MUTED,false));
        p=panel();p.addView(label("Call integration",20,INK,true));p.addView(label("Samsung Text Call is the free option. Start it manually from an incoming call and copy the saved text afterwards. Automatic answer and background transcript access are not supported yet.",14,MUTED,false));p.addView(label("Android can route eligible silent-mode calls to configured carrier voicemail, but cannot play our local greeting into cellular calls or capture their audio. Voicemail must be activated and tested with your carrier. Normal and vibrate calls are untouched.",14,MUTED,false));
        Switch route=new Switch(this);route.setText("Send silent calls to carrier voicemail");route.setTextColor(INK);route.setChecked(Store.routeEnabled(this));p.addView(route);route.setOnCheckedChangeListener((v,b)->{
            if(!b){getSharedPreferences(Store.PREF,0).edit().putBoolean("routeVoicemail",false).apply();return;}
            new AlertDialog.Builder(this).setTitle("Enable voicemail routing?").setMessage("Only enable after your carrier voicemail is configured and you have tested it. Android may block calls without a voicemail if your carrier does not support this route. Urgent callers may also be diverted. This cannot play your local greeting or confirm delivery.").setPositiveButton("I have tested voicemail",(d,w)->getSharedPreferences(Store.PREF,0).edit().putBoolean("routeVoicemail",true).apply()).setNegativeButton("Cancel",(d,w)->route.setChecked(false)).setOnCancelListener(d->route.setChecked(false)).show();
        });
        if(!role())btn(p,"Enable call screening role",()->{RoleManager r=getSystemService(RoleManager.class);if(r!=null&&r.isRoleAvailable(RoleManager.ROLE_CALL_SCREENING))startActivityForResult(r.createRequestRoleIntent(RoleManager.ROLE_CALL_SCREENING),10);else toast("Screening role unavailable");});
        if(checkSelfPermission(Manifest.permission.READ_CONTACTS)!=PackageManager.PERMISSION_GRANTED)btn(p,"Allow saved-contact call coverage",()->requestPermissions(new String[]{Manifest.permission.READ_CONTACTS},11));
        if(Build.VERSION.SDK_INT>=33&&checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS)!=PackageManager.PERMISSION_GRANTED)btn(p,"Enable morning notifications",()->requestPermissions(new String[]{Manifest.permission.POST_NOTIFICATIONS},12));
        root.addView(label("Inbox",23,INK,true)); JSONArray a=Store.all(this);
        if(a.length()==0)root.addView(label("No silent-mode incoming calls yet.",15,MUTED,false));
        for(int z=0;z<a.length();z++){JSONObject j=a.optJSONObject(z);if(j==null)continue;LinearLayout item=panel();String msg=j.optString("text");item.addView(label(j.optString("number","Unknown"),18,INK,true));item.addView(label(DateFormat.getDateTimeInstance().format(new Date(j.optLong("time"))),12,MUTED,false));item.addView(label(msg.isEmpty()?(j.optBoolean("routed")?"Voicemail routing requested • delivery unverified":"Observed silent incoming call • voicemail status unknown"):(Store.urgent(msg)?"Urgency hint • ":"Imported message • ")+Store.summary(msg),15,ACCENT,false));item.addView(label("Auto-deletes "+DateFormat.getDateTimeInstance().format(new Date(CallPolicy.expiresAt(j.optLong("time")))),12,MUTED,false));btn(item,msg.isEmpty()?"Attach message":"Edit message",()->editForCall(j.optString("id"),msg));if(!msg.isEmpty())btn(item,"Read full transcript",()->new AlertDialog.Builder(this).setTitle("Transcript").setMessage(msg).setPositiveButton("Close",null).show());}
        p=panel();p.addView(label("Privacy",20,INK,true));p.addView(label("SilentAI stores only eligible silent calls and attached messages, for 24 hours from call arrival. Expired entries are hidden and purged when Android permits background cleanup. Your greeting stays saved. Carrier and Phone app history are not deleted. Morning notification near 8 AM.",14,MUTED,false));btn(p,"Delete all saved data",()->new AlertDialog.Builder(this).setTitle("Delete all saved data?").setMessage("This removes call observations, transcripts and your greeting.").setPositiveButton("Delete",(d,w)->{Store.clear(this);wavGreeting().delete();new File(getFilesDir(),"greeting.m4a").delete();render();}).setNegativeButton("Cancel",null).show());
    }
    // Clipboard reads are always user-initiated on a visible screen.
    // Never monitor the clipboard or fetch non-text URI content.
    String readCopiedText(){
        ClipboardManager clipboard=getSystemService(ClipboardManager.class);
        if(clipboard==null){toast("Clipboard unavailable");return null;}
        try{
            ClipData clip=clipboard.getPrimaryClip();
            if(clip==null){toast("Copy the Samsung transcript first");return null;}
            StringBuilder copied=new StringBuilder();
            for(int i=0;i<clip.getItemCount();i++){
                CharSequence text=clip.getItemAt(i).getText();
                if(text==null)continue;
                if(copied.length()>0)copied.append('\n');
                if(text.length()>64000-copied.length()){toast("Transcript is too long; copy a shorter section");return null;}
                copied.append(text);
            }
            String message=copied.toString().trim();
            if(message.isEmpty()){toast("Copy text from Samsung Phone first");return null;}
            return message;
        }catch(SecurityException e){toast("Clipboard unavailable while app lacks focus");return null;}
    }
    void editMessage(String initial){
        JSONArray calls=Store.all(this);
        if(calls.length()==0){toast("No eligible silent-mode call to attach this transcript to");return;}
        String[] names=new String[calls.length()];String[] ids=new String[calls.length()];
        for(int i=0;i<calls.length();i++){JSONObject j=calls.optJSONObject(i);names[i]=j.optString("number")+" · "+DateFormat.getDateTimeInstance().format(new Date(j.optLong("time")));ids[i]=j.optString("id");}
        new AlertDialog.Builder(this).setTitle("Select the original silent call").setItems(names,(d,w)->editForCall(ids[w],initial)).setNegativeButton("Cancel",null).show();
    }
    void editForCall(String id,String initial){
        EditText text=new EditText(this);text.setHint("Review copied transcript or type a message");text.setFilters(new android.text.InputFilter[]{new android.text.InputFilter.LengthFilter(64000)});text.setText(initial);text.setMinLines(4);
        LinearLayout form=new LinearLayout(this);form.setOrientation(1);form.setPadding(dp(20),dp(8),dp(20),0);form.addView(label("Review the text before saving. Only this selected silent-mode call will be updated.",13,MUTED,false));form.addView(text);
        btn(form,"Paste copied text",()->{String copied=readCopiedText();if(copied!=null)text.setText(copied);});
        AlertDialog d=new AlertDialog.Builder(this).setTitle("Review and attach transcript").setView(form).setPositiveButton("Save",null).setNegativeButton("Cancel",null).create();
        d.show();d.getButton(-1).setOnClickListener(v->{String msg=text.getText().toString().trim();if(msg.isEmpty()){text.setError("Enter a transcript");return;}if(!Store.attach(this,id,msg)){toast("This call has expired");}d.dismiss();render();});
    }
    void startRecording(){
        if(checkSelfPermission(Manifest.permission.RECORD_AUDIO)!=PackageManager.PERMISSION_GRANTED){requestPermissions(new String[]{Manifest.permission.RECORD_AUDIO},13);return;}
        try{if(player!=null){player.release();player=null;}recorder=new GreetingRecorder(new File(getFilesDir(),"pending.wav"));recording=true;}
        catch(Exception e){recorder=null;toast("Could not record an 8 kHz greeting");}
    }
    void stopRecording(){try{if(!recorder.stopAndSave(wavGreeting()))toast("Unable to save; record at least half a second");}finally{recorder=null;recording=false;}}
    void playGreeting(){try{if(player!=null)player.release();player=new MediaPlayer();player.setDataSource(greeting().getAbsolutePath());player.prepare();player.start();}catch(Exception e){toast("Unable to play greeting");}}
    void toast(String s){Toast.makeText(this,s,Toast.LENGTH_SHORT).show();}
}
