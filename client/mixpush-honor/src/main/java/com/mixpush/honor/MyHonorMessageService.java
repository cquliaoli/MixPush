
package com.mixpush.honor;

import android.util.Log;

import com.hihonor.push.sdk.HonorMessageService;
import com.hihonor.push.sdk.HonorPushDataMsg;
import com.mixpush.core.MixPushClient;
import com.mixpush.core.MixPushHandler;
import com.mixpush.core.MixPushMessage;
import com.mixpush.core.MixPushPlatform;

public class MyHonorMessageService extends HonorMessageService {

    MixPushHandler handler = MixPushClient.getInstance().getHandler();
    @Override
    public void onNewToken(String token) {
        Log.d("HonorMessageService", "onNewToken: " + token);
        HonorPushProvider.regId = token;
        MixPushPlatform mixPushPlatform = new MixPushPlatform(HonorPushProvider.HONOR, token);
        MixPushClient.getInstance().getHandler().getPushReceiver().onRegisterSucceed(getApplicationContext(), mixPushPlatform);
    }

    @Override
    public void onMessageReceived(HonorPushDataMsg msg) {
        Log.d("HonorMessageService", "onMessageReceived: " + msg.getData());
        MixPushMessage mixPushMessage = new MixPushMessage();
        mixPushMessage.setPayload(msg.getData());
        handler.getPassThroughReceiver().onReceiveMessage(this, mixPushMessage);
    }
}
