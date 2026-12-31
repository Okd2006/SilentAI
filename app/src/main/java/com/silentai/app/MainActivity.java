package com.silentai.app;
import android.Manifest;
import android.app.*;
import android.app.role.RoleManager;
import android.content.*;
import android.content.pm.PackageManager;
import android.graphics.Color;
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
    LinearLayout root; MediaRecorder recorder; MediaPlayer player; boolean recording=false;
    final BroadcastReceiver mode=new BroadcastReceiver(){public void onReceive(Context c,Intent i){render();}};
    @Override public void onCreate(Bundle b){super.onCreate(b);MorningReceiver.schedule(this);handleShare(getIntent());}
    @Override protected void onNewIntent(Intent i){super.onNewIntent(i);setIntent(i);handleShare(i);}
    void handleShare(Intent i){if(Intent.ACTION_SEND.equals(i.getAction())){String s=i.getStringExtra(Intent.EXTRA_TEXT);i.setAction(null);if(s!=null)editMessage(s);}}
    @Override protected void onResume(){super.onResume();render();IntentFilter f=new IntentFilter(AudioManager.RINGER_MODE_CHANGED_ACTION);if(Build.VERSION.SDK_INT>=33)registerReceiver(mode,f,Context.RECEIVER_EXPORTED);else registerReceiver(mode,f);}
    @Override protected void onPause(){super.onPause();unregisterReceiver(mode);if(recording)stopRecording();if(player!=null){player.release();player=null;}}
    int dp(float n){return (int)(n*getResources().getDisplayMetrics().density+.5f);}
    TextView label(String text,int size,int color,boolean bold){TextView t=new TextView(this);t.setText(text);t.setTextSize(size);t.setTextColor(color);if(bold)t.setTypeface(Typeface.DEFAULT,Typeface.BOLD);t.setPadding(0,dp(4),0,dp(4));return t;}
    GradientDrawable shape(int color,int radius){GradientDrawable d=new GradientDrawable();d.setColor(color);d.setCornerRadius(dp(radius));return d;}
    LinearLayout panel(){LinearLayout p=new LinearLayout(this);p.setOrientation(1);p.setPadding(dp(16),dp(12),dp(16),dp(12));p.setBackground(shape(PANEL,18));LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(-1,-2);lp.bottomMargin=dp(12);root.addView(p,lp);return p;}
    void btn(LinearLayout p,String s,Runnable action){Button b=new Button(this);b.setText(s);b.setAllCaps(false);b.setTextColor(BG);b.setBackground(shape(ACCENT,12));LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(-1,dp(48));lp.topMargin=dp(8);p.addView(b,lp);b.setOnClickListener(v->action.run());}
    File greeting(){return new File(getFilesDir(),"greeting.m4a");}
    boolean role(){RoleManager r=getSystemService(RoleManager.class);return r!=null&&r.isRoleHeld(RoleManager.ROLE_CALL_SCREENING);}
    boolean silent(){return getSystemService(AudioManager.class).getRingerMode()!=AudioManager.RINGER_MODE_NORMAL;}
    void render(){
        ScrollView scroll=new ScrollView(this);scroll.setFillViewport(true);scroll.setBackgroundColor(BG);root=new LinearLayout(this);root.setOrientation(1);root.setPadding(dp(20),dp(18),dp(20),dp(24));scroll.addView(root);setContentView(scroll); if(Build.VERSION.SDK_INT>=35){scroll.setOnApplyWindowInsetsListener((v,insets)->{android.graphics.Insets bars=insets.getInsets(WindowInsets.Type.systemBars());v.setPadding(bars.left,bars.top,bars.right,bars.bottom);return insets;});scroll.requestApplyInsets();}
        root.addView(label("SilentAI",32,INK,true));root.addView(label("Your private voicemail companion",15,MUTED,false));
        LinearLayout p=panel();p.addView(label(Store.enabled(this)?(silent()?"●  Silent mode detected":"○  Phone rings normally"):"○  Monitoring paused",19,ACCENT,true));
        p.addView(label(role()?"Call observation enabled":"Call observation not configured",14,MUTED,false));
        Switch sw=new Switch(this);sw.setText("Monitor silent and vibrate modes");sw.setTextColor(INK);sw.setChecked(Store.enabled(this));p.addView(sw);sw.setOnCheckedChangeListener((v,b)->{getSharedPreferences(Store.PREF,0).edit().putBoolean("enabled",b).apply();render();});
        p=panel();p.addView(label("Last 24 hours",21,INK,true));p.addView(label(Store.digest(this),17,ACCENT,true));p.addView(label("Local summaries • urgency hints, not verified emergencies",13,MUTED,false));btn(p,"Import voicemail transcript",()->editMessage(""));
        p=panel();p.addView(label("Your voice greeting",20,INK,true));p.addView(label("“Hi, this is my automated voicemail. Please tell me why you called. Your message will be recorded.”",15,MUTED,false));
        p.addView(label(greeting().exists()?"Greeting saved locally":"No greeting recorded",13,ACCENT,false));btn(p,recording?"Stop recording":"Record greeting",()->{if(recording)stopRecording();else startRecording();render();});
        if(greeting().exists()&&!recording)btn(p,"Listen to greeting",()->playGreeting());
        p=panel();p.addView(label("Call integration",20,INK,true));p.addView(label("This MVP can observe eligible incoming calls. Android does not permit ordinary apps to answer with custom audio or record cellular calls. Your calls are never blocked. Import actual voicemail text when available.",14,MUTED,false));
        if(!role())btn(p,"Enable call screening role",()->{RoleManager r=getSystemService(RoleManager.class);if(r!=null&&r.isRoleAvailable(RoleManager.ROLE_CALL_SCREENING))startActivityForResult(r.createRequestRoleIntent(RoleManager.ROLE_CALL_SCREENING),10);else toast("Screening role unavailable");});
        if(checkSelfPermission(Manifest.permission.READ_CONTACTS)!=PackageManager.PERMISSION_GRANTED)btn(p,"Allow saved-contact call coverage",()->requestPermissions(new String[]{Manifest.permission.READ_CONTACTS},11));
        if(Build.VERSION.SDK_INT>=33&&checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS)!=PackageManager.PERMISSION_GRANTED)btn(p,"Enable morning notifications",()->requestPermissions(new String[]{Manifest.permission.POST_NOTIFICATIONS},12));
        root.addView(label("Inbox",23,INK,true)); JSONArray a=Store.all(this);
        if(a.length()==0)root.addView(label("No observed calls or imported messages yet.",15,MUTED,false));
        for(int z=0;z<a.length();z++){JSONObject j=a.optJSONObject(z);if(j==null)continue;LinearLayout item=panel();String msg=j.optString("text");item.addView(label(j.optString("number","Unknown"),18,INK,true));item.addView(label(DateFormat.getDateTimeInstance().format(new Date(j.optLong("time"))),12,MUTED,false));item.addView(label(j.optString("kind").equals("call")?"Observed incoming call • voicemail status unknown":(Store.urgent(msg)?"Urgency hint • ":"Imported message • ")+Store.summary(msg),15,ACCENT,false));if(!msg.isEmpty())btn(item,"Read full transcript",()->new AlertDialog.Builder(this).setTitle("Transcript").setMessage(msg).setPositiveButton("Close",null).show());}
        p=panel();p.addView(label("Privacy",20,INK,true));p.addView(label("Everything stays on this phone. No cloud connection. Daily notification scheduled near 8 AM (Android may delay it).",14,MUTED,false));btn(p,"Delete all saved data",()->new AlertDialog.Builder(this).setTitle("Delete all saved data?").setMessage("This removes call observations, transcripts and your greeting.").setPositiveButton("Delete",(d,w)->{Store.clear(this);greeting().delete();render();}).setNegativeButton("Cancel",null).show());
    }
    void editMessage(String initial){LinearLayout form=new LinearLayout(this);form.setOrientation(1);form.setPadding(dp(20),dp(8),dp(20),0);EditText name=new EditText(this),text=new EditText(this);name.setHint("Caller name or number");text.setHint("Paste actual voicemail transcript");text.setText(initial);text.setMinLines(4);form.addView(name);form.addView(text);AlertDialog d=new AlertDialog.Builder(this).setTitle("Import voicemail").setView(form).setPositiveButton("Save",null).setNegativeButton("Cancel",null).create();d.show();d.getButton(-1).setOnClickListener(v->{if(text.getText().toString().trim().isEmpty()){text.setError("Enter a transcript");return;}Store.add(this,name.getText().toString().trim().isEmpty()?"Unknown":name.getText().toString(),text.getText().toString(),"message");d.dismiss();render();});}
    void startRecording(){if(checkSelfPermission(Manifest.permission.RECORD_AUDIO)!=PackageManager.PERMISSION_GRANTED){requestPermissions(new String[]{Manifest.permission.RECORD_AUDIO},13);return;}try{if(player!=null){player.release();player=null;}recorder=new MediaRecorder();recorder.setAudioSource(MediaRecorder.AudioSource.MIC);recorder.setOutputFormat(MediaRecorder.OutputFormat.MPEG_4);recorder.setAudioEncoder(MediaRecorder.AudioEncoder.AAC);recorder.setOutputFile(new File(getFilesDir(),"pending.m4a").getAbsolutePath());recorder.prepare();recorder.start();recording=true;}catch(Exception e){if(recorder!=null)recorder.release();recorder=null;toast("Could not record greeting");}}
    void stopRecording(){File temp=new File(getFilesDir(),"pending.m4a");try{recorder.stop();if(!temp.renameTo(greeting()))toast("Unable to save recording");}catch(Exception e){temp.delete();toast("Recording was too short");}finally{recorder.release();recorder=null;recording=false;}}
    void playGreeting(){try{if(player!=null)player.release();player=new MediaPlayer();player.setDataSource(greeting().getAbsolutePath());player.prepare();player.start();}catch(Exception e){toast("Unable to play greeting");}}
    void toast(String s){Toast.makeText(this,s,Toast.LENGTH_SHORT).show();}
}
