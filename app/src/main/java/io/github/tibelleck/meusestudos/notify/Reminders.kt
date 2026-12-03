package io.github.tibelleck.meusestudos.notify

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import androidx.work.CoroutineWorker
import androidx.work.ExistingWorkPolicy
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import io.github.tibelleck.meusestudos.MainActivity
import io.github.tibelleck.meusestudos.R
import io.github.tibelleck.meusestudos.data.AppDatabase
import io.github.tibelleck.meusestudos.data.Prefs
import java.time.DayOfWeek
import java.time.Duration
import java.time.LocalDate
import java.time.LocalDateTime
import java.util.concurrent.TimeUnit

/**
 * Lembretes de estudo: segunda a sexta num horário, sábado em outro.
 * Domingo é folga. Cada aviso agenda o próximo.
 */
object Reminders {

    const val CHANNEL_ID = "lembretes_estudo"
    private const val WORK_NAME = "lembrete_estudo"
    private const val NOTIFICATION_ID = 1001

    fun createChannel(context: Context) {
        val manager = context.getSystemService(NotificationManager::class.java)
        val channel = NotificationChannel(
            CHANNEL_ID,
            "Lembretes de estudo",
            NotificationManager.IMPORTANCE_DEFAULT,
        ).apply { description = "Avisa nos dias e horários de estudo do seu plano" }
        manager.createNotificationChannel(channel)
    }

    /** Próximo horário de estudo depois de [now], ou null se não houver. */
    fun nextTrigger(prefs: Prefs, now: LocalDateTime = LocalDateTime.now()): LocalDateTime? {
        val slots = mapOf(
            DayOfWeek.MONDAY to prefs.weekdayTime,
            DayOfWeek.TUESDAY to prefs.weekdayTime,
            DayOfWeek.WEDNESDAY to prefs.weekdayTime,
            DayOfWeek.THURSDAY to prefs.weekdayTime,
            DayOfWeek.FRIDAY to prefs.weekdayTime,
            DayOfWeek.SATURDAY to prefs.saturdayTime,
        )
        for (i in 0..7) {
            val date = now.toLocalDate().plusDays(i.toLong())
            val time = slots[date.dayOfWeek] ?: continue
            val candidate = LocalDateTime.of(date, time)
            if (candidate.isAfter(now)) return candidate
        }
        return null
    }

    /** Agenda (ou cancela) o próximo lembrete conforme as preferências. */
    fun schedule(context: Context) {
        val workManager = WorkManager.getInstance(context)
        val prefs = Prefs(context)
        if (!prefs.remindersOn) {
            workManager.cancelUniqueWork(WORK_NAME)
            return
        }
        val next = nextTrigger(prefs) ?: return
        val delayMs = Duration.between(LocalDateTime.now(), next).toMillis().coerceAtLeast(0L)
        val request = OneTimeWorkRequestBuilder<ReminderWorker>()
            .setInitialDelay(delayMs, TimeUnit.MILLISECONDS)
            .build()
        workManager.enqueueUniqueWork(WORK_NAME, ExistingWorkPolicy.REPLACE, request)
    }

    fun canNotify(context: Context): Boolean =
        Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU ||
            ContextCompat.checkSelfPermission(
                context, Manifest.permission.POST_NOTIFICATIONS,
            ) == PackageManager.PERMISSION_GRANTED

    fun show(context: Context, text: String) {
        if (!canNotify(context)) return
        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val pending = PendingIntent.getActivity(
            context, 0, intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_notification)
            .setContentTitle("Hora de estudar")
            .setContentText(text)
            .setStyle(NotificationCompat.BigTextStyle().bigText(text))
            .setContentIntent(pending)
            .setAutoCancel(true)
            .build()
        try {
            NotificationManagerCompat.from(context).notify(NOTIFICATION_ID, notification)
        } catch (e: SecurityException) {
            // Permissão retirada pelo usuário: apenas não mostra.
        }
    }
}

class ReminderWorker(
    context: Context,
    params: WorkerParameters,
) : CoroutineWorker(context, params) {

    override suspend fun doWork(): Result {
        val today = LocalDate.now()
        val text = when (today.dayOfWeek) {
            DayOfWeek.TUESDAY, DayOfWeek.THURSDAY ->
                "Hoje é dia da Formação em Análise de Dados. 1 hora e anotações."
            DayOfWeek.SATURDAY ->
                "Sábado de projeto: 3 horas seguidas. Abra o app e veja o projeto da semana."
            else -> {
                val next = AppDatabase.get(applicationContext).dao()
                    .allSteps()
                    .firstOrNull { !it.done && it.week > 0 }
                if (next != null) "Próxima tarefa: ${next.title}"
                else "Você terminou o cronograma! Hora de escolher o próximo passo."
            }
        }
        Reminders.show(applicationContext, text)
        Reminders.schedule(applicationContext)
        return Result.success()
    }
}
