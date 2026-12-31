package com.silentai.app;
import android.app.NotificationManager;
import android.content.Context;
import org.json.*;
import java.util.*;
final class Store {
    static final String PREF = "silentai";
    static synchronized JSONArray all(Context c) {
        JSONArray raw;
        try { raw = new JSONArray(c.getSharedPreferences(PREF,0).getString("entries","[]")); }
        catch(JSONException e){ raw = new JSONArray(); }
        JSONArray active = new JSONArray();
        long now=System.currentTimeMillis(), expiry=Long.MAX_VALUE;
        for(int i=0;i<raw.length();i++){
            JSONObject j=raw.optJSONObject(i);
            // V1 records did not distinguish silent from vibration. Never include them.
            if(j==null || !j.optBoolean("silentAtArrival") || j.optString("id").isEmpty() ||
                    CallPolicy.expired(j.optLong("time"),now)) continue;
            active.put(j);
            expiry=Math.min(expiry,CallPolicy.expiresAt(j.optLong("time")));
        }
        if(active.length()!=raw.length()){
            write(c,active);
            NotificationManager nm=c.getSystemService(NotificationManager.class);
            if(nm!=null)nm.cancel(71);
        }
        RetentionReceiver.schedule(c,expiry);
        return active;
    }
    private static void write(Context c,JSONArray a){
        c.getSharedPreferences(PREF,0).edit().putString("entries",a.toString()).commit();
    }
    static synchronized void addSilentCall(Context c,String number,long receivedAt,boolean routed) {
        JSONArray old=all(c), a=new JSONArray();
        if(CallPolicy.expired(receivedAt,System.currentTimeMillis())) return;
        try {
            JSONObject item=new JSONObject();
            item.put("id",UUID.randomUUID().toString());item.put("number",number);item.put("text","");
            item.put("silentAtArrival",true);item.put("time",receivedAt);item.put("routed",routed);
            a.put(item);
            for(int i=0;i<old.length();i++) a.put(old.optJSONObject(i));
            write(c,a);all(c);
        } catch(JSONException ignored){}
    }
    /** Transcript must be linked to an existing, non-expired silent call, not its import time. */
    static synchronized boolean attach(Context c,String id,String text){
        JSONArray a=all(c);
        for(int i=0;i<a.length();i++){
            JSONObject j=a.optJSONObject(i);
            if(j!=null && id.equals(j.optString("id"))){
                try{j.put("text",text.trim());write(c,a);return true;}
                catch(JSONException e){return false;}
            }
        }
        return false;
    }
    static synchronized void clear(Context c){
        c.getSharedPreferences(PREF,0).edit().remove("entries").commit();
        RetentionReceiver.schedule(c,Long.MAX_VALUE);
        NotificationManager nm=c.getSystemService(NotificationManager.class);
        if(nm!=null)nm.cancel(71);
    }
    static boolean enabled(Context c){return c.getSharedPreferences(PREF,0).getBoolean("enabled",true);}
    static boolean routeEnabled(Context c){return c.getSharedPreferences(PREF,0).getBoolean("routeVoicemail",false);}
    static boolean urgent(String s){return s.toLowerCase(Locale.ROOT).matches("(?s).*\\b(urgent|emergency|accident|hospital|asap|immediately|jaldi)\\b.*");}
    static String summary(String s) {
        if(s.trim().isEmpty())return "No message captured.";
        String clean=s.trim().replaceAll("\\s+"," ");
        return clean.length()>180?clean.substring(0,177)+"…":clean;
    }
    static String digestDetails(Context c) {
        JSONArray a=all(c);StringBuilder out=new StringBuilder(digest(c));
        int shown=Math.min(a.length(),5);
        for(int i=0;i<shown;i++){JSONObject j=a.optJSONObject(i);if(j==null)continue;String msg=j.optString("text");out.append("\n").append(j.optString("number","Unknown")).append(": ").append(msg.isEmpty()?"No message captured":summary(msg));}
        if(a.length()>shown)out.append("\nOpen SilentAI for remaining calls.");
        return out.toString();
    }
    static String digest(Context c) {
        JSONArray a=all(c);int messages=0,urgent=0;
        for(int i=0;i<a.length();i++){
            JSONObject j=a.optJSONObject(i);if(j==null)continue;
            String msg=j.optString("text");
            if(!msg.isEmpty()){messages++;if(urgent(msg))urgent++;}
        }
        return a.length()+" silent-mode calls • "+messages+" messages • "+urgent+" urgency hints";
    }
}
