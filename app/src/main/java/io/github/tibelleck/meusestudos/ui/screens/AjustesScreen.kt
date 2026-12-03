package io.github.tibelleck.meusestudos.ui.screens

import android.Manifest
import android.app.DatePickerDialog
import android.app.TimePickerDialog
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import io.github.tibelleck.meusestudos.BuildConfig
import io.github.tibelleck.meusestudos.notify.Reminders
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import io.github.tibelleck.meusestudos.ui.AppViewModel

@Composable
fun AjustesScreen(vm: AppViewModel, onBack: () -> Unit) {
    val context = LocalContext.current
    val s by vm.settings.collectAsStateWithLifecycle()

    val permission = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        vm.setRemindersOn(granted)
        if (!granted) toast(context, "Sem permissão, o app não consegue avisar")
    }

    fun pickTime(hour: Int, minute: Int, onPicked: (Int, Int) -> Unit) {
        TimePickerDialog(context, { _, h, m -> onPicked(h, m) }, hour, minute, true).show()
    }

    Column(
        Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 8.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Voltar")
            }
            Text("Voltar", fontWeight = FontWeight.SemiBold)
        }
        ScreenHeader("Ajustes")

        SectionTitle("Lembretes de estudo")
        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
            Column(Modifier.weight(1f)) {
                Text("Avisar nos dias de estudo", fontWeight = FontWeight.SemiBold)
                Text(
                    "Segunda a sábado. Domingo é folga.",
                    fontSize = 14.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Switch(
                checked = s.remindersOn,
                onCheckedChange = { on ->
                    if (on && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
                        !Reminders.canNotify(context)
                    ) {
                        permission.launch(Manifest.permission.POST_NOTIFICATIONS)
                    } else {
                        vm.setRemindersOn(on)
                    }
                },
                colors = SwitchDefaults.colors(checkedTrackColor = MaterialTheme.colorScheme.primary),
            )
        }

        TimeRow(
            label = "Segunda a sexta",
            hour = s.weekdayHour,
            minute = s.weekdayMinute,
            onClick = { pickTime(s.weekdayHour, s.weekdayMinute) { h, m -> vm.setWeekdayTime(h, m) } },
        )
        TimeRow(
            label = "Sábado",
            hour = s.saturdayHour,
            minute = s.saturdayMinute,
            onClick = { pickTime(s.saturdayHour, s.saturdayMinute) { h, m -> vm.setSaturdayTime(h, m) } },
        )

        SectionTitle("Meta semanal")
        Row(verticalAlignment = Alignment.CenterVertically) {
            OutlinedButton(onClick = { vm.setGoalHours(s.goalHours - 1) }, shape = RectangleShape) { Text("−") }
            Text(
                "${s.goalHours} horas por semana",
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(horizontal = 16.dp),
            )
            OutlinedButton(onClick = { vm.setGoalHours(s.goalHours + 1) }, shape = RectangleShape) { Text("+") }
        }
        Text(
            "O cronograma foi pensado para 8 h por semana: 3 h de trilha (seg, qua, sex), 2 h da Formação (ter, qui) e 3 h de projeto no sábado. " +
                "Com menos horas, mude a data de início ou aceite que algumas semanas vão se esticar.",
            fontSize = 14.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(top = 8.dp),
        )

        SectionTitle("Início do cronograma")
        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
            Text(
                "Começa na segunda, " + s.startDate.format(DateTimeFormatter.ofPattern("dd/MM/yyyy")),
                modifier = Modifier.weight(1f),
            )
            OutlinedButton(
                onClick = {
                    DatePickerDialog(
                        context,
                        { _, y, m, d -> vm.setStartDate(LocalDate.of(y, m + 1, d)) },
                        s.startDate.year, s.startDate.monthValue - 1, s.startDate.dayOfMonth,
                    ).show()
                },
                shape = RectangleShape,
            ) { Text("Mudar") }
        }
        Text(
            "Atrasou ou vai pausar? Mude a data de início: as semanas de todas as tarefas andam juntas e nada do que você marcou se perde. " +
                "Qualquer dia escolhido vira a segunda-feira daquela semana.",
            fontSize = 14.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(top = 8.dp),
        )

        SectionTitle("Sobre")
        Text(
            "Meus Estudos ${BuildConfig.VERSION_NAME} — app de código aberto feito em Kotlin com Jetpack Compose e Room. " +
                "Seus dados ficam só neste celular. Faça uma cópia de segurança em Progresso de vez em quando.",
            fontSize = 14.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        OutlinedButton(
            onClick = { openUrl(context, "https://github.com/TiBelleck/Meus-Estudos-App") },
            shape = RectangleShape,
            modifier = Modifier.padding(top = 10.dp, bottom = 24.dp),
        ) { Text("Ver o código no GitHub") }
    }
}

@Composable
private fun TimeRow(label: String, hour: Int, minute: Int, onClick: () -> Unit) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.fillMaxWidth().padding(top = 12.dp),
    ) {
        Text(label, modifier = Modifier.weight(1f))
        Row(Modifier.width(8.dp)) {}
        OutlinedButton(onClick = onClick, shape = RectangleShape) {
            Text("%02d:%02d".format(hour, minute), fontWeight = FontWeight.Bold)
        }
    }
}
