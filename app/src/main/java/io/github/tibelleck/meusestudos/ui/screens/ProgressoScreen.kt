package io.github.tibelleck.meusestudos.ui.screens

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import io.github.tibelleck.meusestudos.data.Seed
import io.github.tibelleck.meusestudos.ui.AppViewModel
import io.github.tibelleck.meusestudos.util.formatMinutes
import io.github.tibelleck.meusestudos.util.minutesInWeek
import io.github.tibelleck.meusestudos.util.mondayOf
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.format.DateTimeFormatter

@Composable
fun ProgressoScreen(vm: AppViewModel, onSettings: () -> Unit) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val courses by vm.courses.collectAsStateWithLifecycle()
    val sessions by vm.sessions.collectAsStateWithLifecycle()
    val settings by vm.settings.collectAsStateWithLifecycle()

    val total = courses.size
    val done = courses.count { it.done }
    val certificates = courses.count { it.done && it.phase < 4 }
    val attached = courses.count { it.certUri != null }
    val pct = if (total > 0) done * 100 / total else 0
    val totalMinutes = sessions.sumOf { it.minutes }

    val exporter = rememberLauncherForActivityResult(
        ActivityResultContracts.CreateDocument("text/csv"),
    ) { uri ->
        if (uri != null) {
            scope.launch {
                val ok = vm.exportCsv(uri)
                toast(context, if (ok) "Planilha exportada" else "Não foi possível exportar")
            }
        }
    }

    Column(
        Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 8.dp),
    ) {
        ScreenHeader("Progresso")

        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(top = 12.dp)) {
            Text(
                "$pct%",
                fontSize = 80.sp,
                lineHeight = 80.sp,
                fontWeight = FontWeight.Black,
                color = MaterialTheme.colorScheme.primary,
            )
            Spacer(Modifier.width(16.dp))
            Column {
                Text(
                    when (certificates) {
                        0 -> "Nenhum certificado ainda"
                        1 -> "1 certificado conquistado"
                        else -> "$certificates certificados conquistados"
                    },
                    fontSize = 20.sp,
                    lineHeight = 24.sp,
                    fontWeight = FontWeight.ExtraBold,
                )
                Text("$done de $total cursos concluídos", color = MaterialTheme.colorScheme.onSurfaceVariant)
                Text("$attached certificados anexados", color = MaterialTheme.colorScheme.onSurfaceVariant)
                Text("${formatMinutes(totalMinutes)} estudadas no total", color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }

        SectionTitle("Por fase")
        Seed.phases.forEach { phase ->
            val list = courses.filter { it.phase == phase.number }
            val d = list.count { it.done }
            LabeledBar(
                label = "Fase ${phase.number} — ${phase.title}",
                value = "$d/${list.size}",
                fraction = if (list.isNotEmpty()) d.toFloat() / list.size else 0f,
            )
        }

        SectionTitle("Últimas 6 semanas (meta: ${settings.goalHours} h)")
        val fmt = DateTimeFormatter.ofPattern("dd/MM")
        val thisMonday = mondayOf(LocalDate.now())
        for (i in 0 until 6) {
            val monday = thisMonday.minusWeeks(i.toLong())
            val minutes = minutesInWeek(sessions, monday)
            LabeledBar(
                label = if (i == 0) "Esta semana" else "Semana de ${monday.format(fmt)}",
                value = formatMinutes(minutes),
                fraction = minutes / (settings.goalHours * 60f),
            )
        }

        SectionTitle("Seus dados")
        Text(
            "Exporte suas horas de estudo em planilha (CSV). Dá para abrir no Excel ou montar um painel no Power BI.",
            fontSize = 14.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Button(
            onClick = { exporter.launch("meus-estudos-sessoes.csv") },
            shape = RectangleShape,
            modifier = Modifier.padding(top = 10.dp),
        ) { Text("Exportar planilha") }
        OutlinedButton(
            onClick = onSettings,
            shape = RectangleShape,
            modifier = Modifier.padding(top = 10.dp, bottom = 24.dp).fillMaxWidth().height(48.dp),
        ) { Text("Ajustes e lembretes") }
    }
}
