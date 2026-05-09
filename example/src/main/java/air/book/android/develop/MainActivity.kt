package air.book.android.develop

import android.Manifest
import android.content.ClipData
import android.content.ClipboardManager
import android.content.pm.PackageManager
import android.os.Build
import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.view.View
import android.widget.TextView
import android.widget.Toast
import androidx.core.app.NotificationManagerCompat
import com.mixpush.core.GetRegisterIdCallback
import com.mixpush.core.MixPushPlatform
import com.mixpush.core.MixPushClient


class MainActivity : AppCompatActivity() {
    var notificationMixPushPlatform: MixPushPlatform? = null
    var passThroughMixPushPlatform: MixPushPlatform? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)
        findViewById<View>(R.id.copy_reg_id).setOnClickListener {
            if (notificationMixPushPlatform != null) {
                copy(notificationMixPushPlatform!!.regId!!)
            } else {
                Toast.makeText(this, "注册失败", Toast.LENGTH_SHORT).show()
            }
        }
        findViewById<View>(R.id.copy_pass_through_reg_id).setOnClickListener {
            if (passThroughMixPushPlatform != null) {
                copy(passThroughMixPushPlatform!!.regId!!)
            } else {
                Toast.makeText(this, "注册失败", Toast.LENGTH_SHORT).show()
            }
        }
        MixPushClient.getInstance().getRegisterId(this, object : GetRegisterIdCallback() {
            override fun callback(platformMix: MixPushPlatform?) {
                notificationMixPushPlatform = platformMix
                updateRegId()
            }
        })
        findViewById<TextView>(R.id.log).text = "请稍等..."

        updateRegId()
        onRequirePermissions()
    }

    override fun onResume() {
        super.onResume()
        MixPushClient.getInstance().clearBadge(this)


        // 检查并显示通知权限状态
        val notificationStatusTextView = findViewById<TextView>(R.id.log)
        val areNotificationsEnabled = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED
        } else {
            NotificationManagerCompat.from(this).areNotificationsEnabled()
        }
        if (areNotificationsEnabled) {
            findViewById<TextView>(R.id.log).text = "当前应用已成功开启通知"
        } else {
            findViewById<TextView>(R.id.log).text = "当前应用尚未开启通知，请前往设置->应用->权限里面手动开启"
        }
    }

    private fun onRequirePermissions() {
        // 运行时权限仅在 Android 6.0 (M) 及以上版本需要
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            val permissionsToRequest = mutableListOf<String>()

            // 对于 Android 6.0 (M) 及以上版本，需要申请存储权限
            permissionsToRequest.add(Manifest.permission.WRITE_EXTERNAL_STORAGE)

            // 对于 Android 13 (TIRAMISU) 及以上版本，需要申请通知权限
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                permissionsToRequest.add(Manifest.permission.POST_NOTIFICATIONS)
            }

            // 如果列表不为空，则一次性申请所有需要的权限
            if (permissionsToRequest.isNotEmpty()) {
                requestPermissions(permissionsToRequest.toTypedArray(), 101)
            }
        }
    }

    override fun onDestroy() {
        super.onDestroy()
    }

    private fun copy(data: String) {
        val clipboard = getSystemService(CLIPBOARD_SERVICE) as ClipboardManager
        val clipData = ClipData.newPlainText(null, data)
        clipboard.setPrimaryClip(clipData)
        Toast.makeText(this, "已经复制到粘贴板", Toast.LENGTH_SHORT).show()
    }

    fun updateRegId() {
        runOnUiThread {
            if (notificationMixPushPlatform != null) {
                findViewById<TextView>(R.id.text_reg_id).text = notificationMixPushPlatform.toString()
            }
            if (passThroughMixPushPlatform != null) {
                findViewById<TextView>(R.id.text_pass_through_reg_id).text = passThroughMixPushPlatform.toString()
            }
        }
    }
}
