package com.silentai.app;
import android.media.AudioManager;
import android.telecom.Call;
import android.telecom.CallScreeningService;
public class SilentScreeningService extends CallScreeningService {
    @Override public void onScreenCall(Call.Details details) {
        if(details.getCallDirection()!=Call.Details.DIRECTION_INCOMING)return;
        long received=System.currentTimeMillis();
        AudioManager audio=getSystemService(AudioManager.class);
        boolean eligible=audio!=null && CallPolicy.eligible(Store.enabled(this),true,audio.getRingerMode());
        // Android screening can request existing carrier voicemail, but cannot guarantee delivery.
        // Never reject, answer with an open microphone, or change carrier forwarding settings.
        boolean route=eligible && Store.routeEnabled(this);
        respondToCall(details,new CallResponse.Builder().setDisallowCall(route).setRejectCall(false).setSkipCallLog(false).setSkipNotification(false).build());
        if(eligible){
            String number=details.getHandle()==null?"Unknown":details.getHandle().getSchemeSpecificPart();
            Store.addSilentCall(this,number,received,route);
        }
    }
}
