package air.book.android.develop

import android.app.Application
import android.os.Build
import android.util.Log
import com.mixpush.core.GetRegisterIdCallback
import com.mixpush.core.MixPushClient
import com.mixpush.core.MixPushLogger
import com.mixpush.core.MixPushPlatform

class MyApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        Log.d("当前平台是：", Build.MANUFACTURER)
        MixPushClient.getInstance().setLogger(object : MixPushLogger {
            override fun log(tag: String, content: String, throwable: Throwable?) {
                Log.e(tag, content)
                throwable?.printStackTrace()
            }

            override fun log(tag: String, content: String) {
                Log.e(tag, content)
            }
        });
        MixPushClient.getInstance().setPushReceiver(MyMixPushReceiver())
        MixPushClient.getInstance().register(this)
        MixPushClient.getInstance().getRegisterId(this, object : GetRegisterIdCallback() {
            override fun callback(platform: MixPushPlatform?) {
                Log.e("GetRegisterIdCallback", "notification $platform")
            }
        })
    }
}