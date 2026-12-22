package com.example.expensetracker

import android.service.notification.NotificationListenerService
import android.service.notification.StatusBarNotification
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class NotificationListener : NotificationListenerService() {
    override fun onNotificationPosted(sbn: StatusBarNotification) {
        val extras = sbn.notification.extras
        val title = extras.getString("android.title") ?: ""
        val text = extras.getCharSequence("android.text")?.toString() ?: ""
        val combined = "$title $text"
        val amount = parseAmount(combined) ?: return
        val source = sbn.packageName
        CoroutineScope(Dispatchers.IO).launch {
            val db = DatabaseProvider.get(applicationContext)
            db.transactionDao().insert(
                Transaction(amount = amount, source = source, text = combined)
            )
        }
    }

    private fun parseAmount(text: String): Double? {
        val regex = Regex("""(?:Rp|IDR)\s*[\d.,]+""")
        val match = regex.find(text, 0) ?: return null
        val raw = match.value.replace(Regex("(?i)(Rp|IDR)\\s*"), "").trim()
        val cleaned = raw.replace(".", "").replace(",", ".")
        return cleaned.toDoubleOrNull()
    }
}
