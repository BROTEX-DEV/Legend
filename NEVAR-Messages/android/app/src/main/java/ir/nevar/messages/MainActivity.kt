package ir.nevar.messages

import android.Manifest
import android.app.Activity
import android.content.ContentValues
import android.content.pm.PackageManager
import android.database.Cursor
import android.net.Uri
import android.os.Bundle
import android.provider.Telephony
import android.view.Gravity
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import org.json.JSONArray
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.UUID

class MainActivity : Activity() {
    private lateinit var urlInput: EditText
    private lateinit var keyInput: EditText
    private lateinit var emailInput: EditText
    private lateinit var passwordInput: EditText
    private lateinit var status: TextView
    private val prefs by lazy { getSharedPreferences("nevar_messages", MODE_PRIVATE) }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        buildUi()
    }

    private fun buildUi() {
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER_HORIZONTAL
            setPadding(36, 34, 36, 24)
            setBackgroundColor(0xFF09090F.toInt())
        }
        fun label(text: String, size: Float = 15f) = TextView(this).apply {
            this.text = text
            textSize = size
            setTextColor(0xFFF4F2FF.toInt())
            setPadding(0, 10, 0, 10)
        }
        fun field(hint: String, secret: Boolean = false) = EditText(this).apply {
            this.hint = hint
            textSize = 14f
            setSingleLine(true)
            setTextColor(0xFFFFFFFF.toInt())
            setHintTextColor(0xFF9994AD.toInt())
            setPadding(18, 12, 18, 12)
            if (secret) inputType = 129
        }
        root.addView(label("NEVAR Messages", 27f))
        root.addView(label("همگام‌سازی پیامک‌های جدید گوشی با حساب شخصی شما"))
        root.addView(label("نکتهٔ حریم خصوصی: با ادامه، پیامک‌های انتخاب‌شده از صندوق ورودی گوشی به پروژهٔ Supabase شما ارسال می‌شوند. از این برنامه فقط روی گوشی خودتان استفاده کنید. پیامک‌های حاوی کد یک‌بارمصرف و عبارت‌های بانکی/امنیتی به‌طور پیش‌فرض نادیده گرفته می‌شوند.", 13f))
        urlInput = field("Supabase Project URL")
        keyInput = field("Supabase anon / publishable key")
        emailInput = field("ایمیل حساب Supabase")
        passwordInput = field("رمز عبور حساب", true)
        listOf(urlInput, keyInput, emailInput, passwordInput).forEach { root.addView(it) }
        val sync = Button(this).apply {
            text = "ورود و همگام‌سازی پیامک‌های جدید"
            setOnClickListener { startSync() }
        }
        root.addView(sync)
        status = label("برای شروع، اطلاعات پروژه و حساب خودتان را وارد کنید.", 13f)
        root.addView(status)
        setContentView(root)
    }

    private fun startSync() {
        val projectUrl = urlInput.text.toString().trim().trimEnd('/')
        val anonKey = keyInput.text.toString().trim()
        val email = emailInput.text.toString().trim()
        val password = passwordInput.text.toString()
        if (!projectUrl.startsWith("https://") || anonKey.isBlank() || email.isBlank() || password.isBlank()) {
            show("اطلاعات Supabase را کامل و صحیح وارد کنید.")
            return
        }
        if (checkSelfPermission(Manifest.permission.READ_SMS) != PackageManager.PERMISSION_GRANTED) {
            requestPermissions(arrayOf(Manifest.permission.READ_SMS), 41)
            show("برای خواندن پیامک‌ها باید اجازهٔ اندروید را تأیید کنید؛ سپس دوباره دکمه را بزنید.")
            return
        }
        Thread {
            try {
                runOnUiThread { show("در حال ورود امن به حساب...") }
                val auth = JSONObject().put("email", email).put("password", password)
                val login = request("$projectUrl/auth/v1/token?grant_type=password", "POST", anonKey, null, auth.toString())
                val token = login.getString("access_token")
                val userId = login.getJSONObject("user").getString("id")
                val deviceId = prefs.getString("device_id", null) ?: UUID.randomUUID().toString().also {
                    prefs.edit().putString("device_id", it).apply()
                }
                val lastSync = prefs.getLong("last_sync", 0L)
                val rows = JSONArray()
                var newest = lastSync
                val cursor: Cursor? = contentResolver.query(
                    Telephony.Sms.Inbox.CONTENT_URI,
                    arrayOf(Telephony.Sms.ADDRESS, Telephony.Sms.BODY, Telephony.Sms.DATE),
                    "${Telephony.Sms.DATE} > ?",
                    arrayOf(lastSync.toString()),
                    "${Telephony.Sms.DATE} ASC"
                )
                cursor?.use {
                    val addressCol = it.getColumnIndexOrThrow(Telephony.Sms.ADDRESS)
                    val bodyCol = it.getColumnIndexOrThrow(Telephony.Sms.BODY)
                    val dateCol = it.getColumnIndexOrThrow(Telephony.Sms.DATE)
                    while (it.moveToNext()) {
                        val sender = it.getString(addressCol) ?: "Unknown"
                        val body = it.getString(bodyCol) ?: ""
                        val date = it.getLong(dateCol)
                        if (isSensitive(body)) {
                            if (date > newest) newest = date
                            continue
                        }
                        rows.put(JSONObject()
                            .put("user_id", userId)
                            .put("device_id", deviceId)
                            .put("sender", sender)
                            .put("body", body)
                            .put("received_at", SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSSXXX", Locale.US).format(Date(date))))
                        if (date > newest) newest = date
                    }
                }
                if (rows.length() > 0) {
                    request("$projectUrl/rest/v1/sms_messages", "POST", anonKey, token, rows.toString(),
                        mapOf("Prefer" to "return=minimal"))
                }
                prefs.edit().putLong("last_sync", newest).apply()
                runOnUiThread { show("همگام‌سازی انجام شد؛ ${rows.length()} پیامک جدید ارسال شد.") }
            } catch (e: Exception) {
                runOnUiThread { show("خطا: ${e.message ?: "ارتباط برقرار نشد"}") }
            }
        }.start()
    }

    private fun isSensitive(body: String): Boolean {
        val text = body.lowercase(Locale.ROOT)
        val patterns = listOf(
            Regex("""\b\d{4,8}\b"""),
            Regex("""(otp|one.?time|verification|verify|رمز|کد تایید|کد تأیید|رمز پویا|بانک|bank|موجودی|برداشت|واریز)""")
        )
        return patterns.any { it.containsMatchIn(text) }
    }

    private fun request(
        endpoint: String,
        method: String,
        anonKey: String,
        bearer: String?,
        body: String,
        extraHeaders: Map<String, String> = emptyMap()
    ): JSONObject {
        val connection = (URL(endpoint).openConnection() as HttpURLConnection).apply {
            requestMethod = method
            connectTimeout = 15000
            readTimeout = 20000
            setRequestProperty("apikey", anonKey)
            setRequestProperty("Content-Type", "application/json")
            if (bearer != null) setRequestProperty("Authorization", "Bearer $bearer")
            extraHeaders.forEach { (k, v) -> setRequestProperty(k, v) }
            doOutput = true
        }
        connection.outputStream.use { it.write(body.toByteArray(Charsets.UTF_8)) }
        val code = connection.responseCode
        val stream = if (code in 200..299) connection.inputStream else connection.errorStream
        val response = stream?.bufferedReader()?.use { it.readText() } ?: ""
        connection.disconnect()
        if (code !in 200..299) throw IllegalStateException("HTTP $code: $response")
        return if (response.isBlank()) JSONObject() else JSONObject(response)
    }

    private fun show(message: String) {
        status.text = message
        Toast.makeText(this, message, Toast.LENGTH_LONG).show()
    }

    override fun onRequestPermissionsResult(requestCode: Int, permissions: Array<out String>, grantResults: IntArray) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        if (requestCode == 41) {
            show(if (grantResults.firstOrNull() == PackageManager.PERMISSION_GRANTED)
                "اجازه داده شد. برای همگام‌سازی دوباره دکمه را بزنید."
            else "بدون اجازهٔ خواندن پیامک، همگام‌سازی ممکن نیست.")
        }
    }
}
