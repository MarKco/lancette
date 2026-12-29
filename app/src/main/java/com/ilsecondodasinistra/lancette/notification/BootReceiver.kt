package com.ilsecondodasinistra.lancette.notification

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class BootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action == Intent.ACTION_BOOT_COMPLETED || intent.action == Intent.ACTION_MY_PACKAGE_REPLACED) {
            // Riprogrammiamo tutte le notifiche salvate in un colpo solo
            val helper = AlarmSchedulerHelper(context)
            // goAsync: senza, appena onReceive ritorna Android può chiudere il processo a metà lavoro
            val pending = goAsync()
            CoroutineScope(Dispatchers.IO).launch {
                try {
                    helper.rescheduleAll()
                } finally {
                    pending.finish()
                }
            }
        }
    }
}
