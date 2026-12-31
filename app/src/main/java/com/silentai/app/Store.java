package com.silentai.app;
import android.content.Context;
import org.json.*;
import java.util.*;
final class Store {
    static final String PREF = "silentai";
    static synchronized JSONArray all(Context c) {
        try { return new JSONArray(c.getSharedPreferences(PREF,0).getString("entries","[]")); }
        catch(JSONException e){return new JSONArray();}
    }
    static synchronized void add(Context c,String number,String text,String kind) {
        JSONArray old=all(c), a=new JSONArray();
        try {
            JSONObject item=new JSONObject();
            item.put("number",number); item.put("text",text); item.put("kind",kind); item.put("time",System.currentTimeMillis());
            a.put(item);
            for(int i=0;i<Math.min(old.length(),499);i++) a.put(old.optJSONObject(i));
            c.getSharedPreferences(PREF,0).edit().putString("entries",a.toString()).commit();
        } catch(JSONException ignored){}
    }
    static void clear(Context c){c.getSharedPreferences(PREF,0).edit().remove("entries").apply();}
    static boolean enabled(Context c){return c.getSharedPreferences(PREF,0).getBoolean("enabled",true);}
    static boolean urgent(String s){return s.toLowerCase(Locale.ROOT).matches("(?s).*\\b(urgent|emergency|accident|hospital|asap|immediately|emergency|jaldi)\\b.*");}
    static String summary(String s) {
        if(s.trim().isEmpty())return "No message captured.";
        String clean=s.trim().replaceAll("\\s+"," ");
        return clean.length()>180?clean.substring(0,177)+"…":clean;
    }
    static String digest(Context c) {
        JSONArray a=all(c);int calls=0,messages=0,urgent=0;
        long cutoff=System.currentTimeMillis()-86400000L;
        for(int i=0;i<a.length();i++){
            JSONObject j=a.optJSONObject(i);if(j==null||j.optLong("time")<cutoff)continue;
            if(j.optString("kind").equals("call"))calls++;
            else {messages++;if(urgent(j.optString("text")))urgent++;}
        }
        return calls+" observed calls • "+messages+" messages • "+urgent+" urgent hints";
    }
}
