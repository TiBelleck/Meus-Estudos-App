package io.github.tibelleck.meusestudos.ui.screens

import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import io.github.tibelleck.meusestudos.data.Seed
import io.github.tibelleck.meusestudos.ui.AppViewModel
import io.github.tibelleck.meusestudos.util.dayName
import io.github.tibelleck.meusestudos.util.formatMinutes
import io.github.tibelleck.meusestudos.util.minutesInWeek
import io.github.tibelleck.meusestudos.util.mondayOf
import io.github.tibelleck.meusestudos.util.monthName
import io.github.tibelleck.meusestudos.util.planFor
import java.time.LocalDate

@Composable
fun HojeScreen(
    vm: AppViewModel,
    onOpenCourse: (String) -> Unit,
    onStudy: () -> Unit,
    onSettings: () -> Unit,
) {
    val courses by vm.courses.collectAsStateWithLifecycle()
    val sessions by vm.sessions.collectAsStateWithLifecycle()
    val settings by vm.settings.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val today = LocalDate.now()
    val next = courses.firstOrNull { !it.done }
    val weekMinutes = minutesInWeek(sessions, mondayOf(today))
    val goalMinutes = settings.goalHours * 60

    Column(
        Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 8.dp),
    ) {
        ScreenHeader("Meus Estudos") {
            IconButton(onClick = onSettings) {
                Icon(Icons.Filled.Settings, contentDescription = "Ajustes e lembretes")
            }
        }

        // O dia de hoje, em letra grande
        Row(verticalAlignment = Alignment.Bottom, modifier = Modifier.padding(top = 12.dp)) {
            Text(
                "%02d".format(today.dayOfMonth),
                fontSize = 96.sp,
                lineHeight = 90.sp,
                fontWeight = FontWeight.Black,
                color = MaterialTheme.colorScheme.primary,
            )
            Spacer(Modifier.width(16.dp))
            Column(Modifier.padding(bottom = 10.dp)) {
                Text(dayName(today), fontSize = 30.sp, fontWeight = FontWeight.ExtraBold)
                Text(
                    "${monthName(today)} de ${today.year}",
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
        Text(
            "Plano de hoje: ${planFor(today.dayOfWeek)}",
            fontSize = 17.sp,
            modifier = Modifier.padding(top = 8.dp, bottom = 16.dp),
        )

        // Próximo curso
        Card(
            shape = RectangleShape,
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.inverseSurface,
                contentColor = MaterialTheme.colorScheme.inverseOnSurface,
            ),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                if (next != null) {
                    val phase = Seed.phases.firstOrNull { it.number == next.phase }
                    Text(
                        "Próximo curso · Fase ${next.phase}${phase?.let { " — ${it.title}" } ?: ""}",
                        fontSize = 13.sp,
                    )
                    Text(next.name, fontSize = 24.sp, lineHeight = 28.sp, fontWeight = FontWeight.ExtraBold)
                    Text(
                        "${next.org} · ${next.duration} · ${next.language} · Certificado: ${next.certificate}",
                        fontSize = 14.sp,
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Button(
                            onClick = { openUrl(context, next.url) },
                            shape = RectangleShape,
                        ) { Text("Abrir curso") }
                        OutlinedButton(
                            onClick = { onOpenCourse(next.id) },
                            shape = RectangleShape,
                            colors = ButtonDefaults.outlinedButtonColors(
                                contentColor = MaterialTheme.colorScheme.inverseOnSurface,
                            ),
                        ) { Text("Detalhes") }
                    }
                } else if (courses.isNotEmpty()) {
                    Text("Você concluiu todos os cursos do plano!", fontSize = 22.sp, fontWeight = FontWeight.ExtraBold)
                    Text("Atualize o LinkedIn e escolha os próximos.")
                } else {
                    Text("Carregando o plano…")
                }
            }
        }

        // Semana
        Spacer(Modifier.height(20.dp))
        LabeledBar(
            label = "Esta semana",
            value = "${formatMinutes(weekMinutes)} de ${settings.goalHours} h",
            fraction = if (goalMinutes > 0) weekMinutes.toFloat() / goalMinutes else 0f,
        )
        Spacer(Modifier.height(12.dp))
        Button(
            onClick = onStudy,
            shape = RectangleShape,
            modifier = Modifier.fillMaxWidth().height(52.dp),
        ) { Text("Começar a estudar agora", fontWeight = FontWeight.Bold) }

        Text(
            "Rotina: segunda, quarta e sexta, 1 hora à noite; sábado, 3 horas. " +
                "Terça e quinta ficam para a Formação em Análise de Dados. Domingo é folga.",
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            fontSize = 14.sp,
            modifier = Modifier.padding(top = 14.dp, bottom = 24.dp),
        )
    }
}
