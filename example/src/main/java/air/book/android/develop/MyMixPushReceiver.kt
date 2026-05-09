package air.book.android.develop

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Handler
import android.os.Looper
import android.provider.Settings
import android.util.Log
import android.widget.Toast
import com.mixpush.core.MixPushMessage
import com.mixpush.core.MixPushPlatform
import com.mixpush.core.MixPushReceiver
import okhttp3.Call
import okhttp3.Callback
import okhttp3.HttpUrl.Companion.toHttpUrlOrNull
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.Response
import org.json.JSONException
import org.json.JSONObject
import java.io.IOException
import java.util.UUID

class MyMixPushReceiver : MixPushReceiver() {

    companion object {
        private const val TAG = "MyMixPushReceiver"
        private const val PREFS_FILE = "device_id_prefs"
        private const val PREFS_KEY_ID = "unique_id"

        // 服务器接口地址的固定部分
        private const val SERVER_URL = "http://192.168.1.148:9876/ytora/notificationToken/pushToken"
    }

    override fun onRegisterSucceed(context: Context, platform: MixPushPlatform) {
        // 1. 获取我们自己生成的设备唯一ID
        val deviceId = getUniqueId(context)

        // 2. 将注册信息发送到服务器
        sendRegistrationToServer(context, platform, deviceId)
    }

    private fun sendRegistrationToServer(context: Context, platform: MixPushPlatform, deviceId: String) {
        val client = OkHttpClient()

        // 使用HttpUrl.Builder来构建带参数的URL
        val url = SERVER_URL.toHttpUrlOrNull()?.newBuilder()
            ?.addQueryParameter("deviceId", deviceId)
            ?.addQueryParameter("platformName", platform.platformName)
            ?.addQueryParameter("regId", platform.regId)
            ?.build()

        if (url == null) {
            Log.e(TAG, "URL构建失败")
            return
        }

        val request = Request.Builder().url(url).build()

        Log.d(TAG, "正在向服务器发送注册信息: $url")

        // 异步执行请求
        client.newCall(request).enqueue(object : Callback {
            override fun onFailure(call: Call, e: IOException) {
                Log.e(TAG, "发送注册信息到服务器失败", e)
                showToast(context, "网络请求失败: ${e.message}")
            }

            override fun onResponse(call: Call, response: Response) {
                response.use { // 使用 'use' 自动关闭 response body
                    if (it.isSuccessful) {
                        val responseBody = it.body?.string()
                        if (responseBody != null) {
                            try {
                                val json = JSONObject(responseBody)
                                // 提取 'data' 字段用于显示
                                val msg = json.optString("data", "上传成功但无消息")
                                showToast(context, msg)
                            } catch (e: JSONException) {
                                showToast(context, "解析响应失败")
                                Log.e(TAG, "解析JSON响应失败", e)
                            }
                        } else {
                            showToast(context, "上传成功但响应体为空")
                        }
                    } else {
                        val errorMsg = "上传失败: ${it.code} ${it.message}"
                        Log.w(TAG, "服务器响应错误: $errorMsg")
                        showToast(context, errorMsg)
                    }
                }
            }
        })
    }

    override fun onNotificationMessageClicked(context: Context, message: MixPushMessage) {
        var intent: Intent? = null
        if (message.payload == null) {
            // 启动APP
            intent = context.packageManager.getLaunchIntentForPackage(context.packageName)
        } else {
            val json = JSONObject(message.payload)
            val url = json.optString("url", "")
            if (url == "") {
                // 启动APP
                intent = context.packageManager.getLaunchIntentForPackage(context.packageName)
            } else {
                val uri = Uri.parse(json.getString("url"))
                // 打开浏览器
                if (uri.scheme!!.contains("http")) {
                    intent = Intent(context, WebViewActivity::class.java).putExtra("url", url)
                } else if (uri.path == "/user") {
                    val userId = uri.getQueryParameter("userId")
                    intent = Intent(context, UserActivity::class.java).putExtra("userId", userId)
                }
            }
        }
        if (intent != null) {
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            context.startActivity(intent)
        }
    }

    @Synchronized
    fun getUniqueId(context: Context): String {
        // 优先使用 ANDROID_ID，它在应用卸载后能保持不变
        val androidId = Settings.Secure.getString(context.contentResolver, Settings.Secure.ANDROID_ID)
        if (!androidId.isNullOrEmpty() && "9774d56d682e549c" != androidId) {
            return androidId
        }

        // 如果 ANDROID_ID 不可用，则使用之前的方法作为后备，确保总能获得一个ID
        val sharedPrefs = context.getSharedPreferences(PREFS_FILE, Context.MODE_PRIVATE)
        var uniqueID = sharedPrefs.getString(PREFS_KEY_ID, null)
        if (uniqueID == null) {
            uniqueID = UUID.randomUUID().toString()
            sharedPrefs.edit().putString(PREFS_KEY_ID, uniqueID).apply()
        }
        return uniqueID
    }

    /**
     * 在主线程中显示一个Toast
     */
    private fun showToast(context: Context, message: String) {
        Handler(Looper.getMainLooper()).post {
            Toast.makeText(context.applicationContext, message, Toast.LENGTH_LONG).show()
        }
    }
}
