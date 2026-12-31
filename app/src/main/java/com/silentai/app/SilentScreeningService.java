package com.silentai.app;
import android.media.AudioManager;
import android.telecom.Call;
import android.telecom.CallScreeningService;
public class SilentScreeningService extends CallScreeningService {
    @Override public void onScreenCall(Call.Details details) {
        if(details.getCallDirection()!=Call.Details.DIRECTION_INCOMING)return;
        respondToCall(details,new CallResponse.Builder().setDisallowCall(false).setRejectCall(false).setSkipCallLog(false).setSkipNotification(false).build());
        AudioManager audio=getSystemService(AudioManager.class);
        if(Store.enabled(this)&&audio!=null&&audio.getRingerMode()!=AudioManager.RINGER_MODE_NORMAL){
            String number=details.getHandle()==null?"Unknown":details.getHandle().getSchemeSpecificPart();
            Store.add(this,number,"","call");
        }
    }
}
