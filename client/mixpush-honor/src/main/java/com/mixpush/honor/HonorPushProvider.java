package com.mixpush.honor;

import android.content.Context;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.widget.Toast;

import com.hihonor.push.sdk.HonorPushCallback;
import com.hihonor.push.sdk.HonorPushClient;
import com.mixpush.core.BaseMixPushProvider;
import com.mixpush.core.MixPushClient;
import com.mixpush.core.MixPushPlatform;
import com.mixpush.core.RegisterType;

public class HonorPushProvider extends BaseMixPushProvider {
    public static final String HONOR = "honor";
    public static String regId;

    private void showToast(Context context, String message) {
        new Handler(Looper.getMainLooper()).post(() -> 
            Toast.makeText(context.getApplicationContext(), message, Toast.LENGTH_LONG).show()
        );
    }

    @Override
    public void register(Context context, RegisterType type) {
        showToast(context, "荣耀推送: 正在执行注册方法...");

        HonorPushClient.getInstance().init(context.getApplicationContext(), true);
        HonorPushClient.getInstance().getPushToken(new HonorPushCallback<String>() {
            @Override
            public void onSuccess(String pushToken) {
                if (pushToken != null && !pushToken.isEmpty()) {
                    showToast(context, "荣耀推送: 注册成功");
                    HonorPushProvider.regId = pushToken;
                    MixPushPlatform mixPushPlatform = new MixPushPlatform(HonorPushProvider.HONOR, pushToken);
                    MixPushClient.getInstance().getHandler().getPushReceiver().onRegisterSucceed(context, mixPushPlatform);
                } else {
                    showToast(context, "荣耀推送: 注册成功但返回Token为空");
                }
            }

            @Override
            public void onFailure(int errorCode, String errorString) {
                String errorMessage = "荣耀推送注册失败: " + errorCode + " - " + errorString;
                showToast(context, errorMessage);
            }
        });
    }

    @Override
    public void unRegister(Context context) {
        HonorPushClient.getInstance().deletePushToken(new HonorPushCallback<Void>() {
            @Override
            public void onSuccess(Void aVoid) {
            }

            @Override
            public void onFailure(int errorCode, String errorString) {
            }
        });
    }

    @Override
    public void clearBadge(Context context) {
        try {
            Bundle bundle = new Bundle();
            bundle.putString("package", context.getPackageName());
            String launchClassName = context.getPackageManager().getLaunchIntentForPackage(context.getPackageName()).getComponent().getClassName();
            bundle.putString("class", launchClassName);
            bundle.putInt("badgenumber", 0);
            context.getContentResolver().call(Uri.parse("content://com.hihonor.android.launcher.settings/badge/"), "change_badge", null, bundle);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @Override
    public boolean isSupport(Context context) {
        String manufacturer = Build.MANUFACTURER;
        return "honor".equalsIgnoreCase(manufacturer);
    }

    @Override
    public String getPlatformName() {
        return HONOR;
    }

    @Override
    public String getRegisterId(Context context) {
        return regId;
    }
}
