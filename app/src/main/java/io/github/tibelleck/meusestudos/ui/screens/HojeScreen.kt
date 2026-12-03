package io.github.tibelleck.meusestudos.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.material3.HorizontalDivider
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
import io.github.tibelleck.meusestudos.data.Kind
import io.github.tibelleck.meusestudos.data.Seed
import io.github.tibelleck.meusestudos.data.Step
import io.github.tibelleck.meusestudos.ui.AppViewModel
import io.github.tibelleck.meusestudos.util.dayName
import io.github.tibelleck.meusestudos.util.formatMinutes
import io.github.tibelleck.meusestudos.util.minutesInWeek
import io.github.tibelleck.meusestudos.util.mondayOf
import io.github.tibelleck.meusestudos.util.monthKey
import io.github.tibelleck.meusestudos.util.monthName
import io.github.tibelleck.meusestudos.util.planFor
import io.github.tibelleck.meusestudos.util.planWeek
import io.github.tibelleck.meusestudos.util.shortDate
import io.github.tibelleck.meusestudos.util.weekRange
import java.time.LocalDate

/** Para onde leva o toque numa tarefa. */
class StepNav(
    val onCourse: (String) -> Unit,
    val onProject: (String) -> Unit,
    val onReview: () -> Unit,
)

fun stepOpener(step: Step, nav: StepNav, openLink: (String) -> Unit): (() -> Unit)? {
    if (step.kind == Kind.REVISAO) return nav.onReview
    val projectId = step.projectId
    if (projectId != null) return { nav.onProject(projectId) }
    val courseId = step.courseId
    if (courseId != null) return { nav.onCourse(courseId) }
    val url = step.url
    if (url.isNotBlank()) return { openLink(url) }
    return null
}

@Composable
fun HojeScreen(vm: AppViewModel, nav: StepNav, onStudy: () -> Unit, onSettings: () -> Unit) {
    val context = LocalContext.current
    val steps by vm.steps.collectAsStateWithLifecycle()
    val sessions by vm.sessions.collectAsStateWithLifecycle()
    val reviews by vm.reviews.collectAsStateWithLifecycle()
    val settings by vm.settings.collectAsStateWithLifecycle()

    val today = LocalDate.now()
    val start = settings.startDate
    val week = planWeek(start, today)
    val planned = steps.filter { it.week > 0 }
    val next = planned.firstOrNull { !it.done }
    val stage = Seed.stages.firstOrNull { week in it.firstWeek..it.lastWeek }
    val openLink: (String) -> Unit = { openUrl(context, it) }

    Column(
        Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 8.dp),
    ) {
        ScreenHeader("Meus Estudos") {
            IconButton(onClick = onSettings) { Icon(Icons.Filled.Settings, contentDescription = "Ajustes") }
        }

        // ---------- Dia em letra grande ----------
        Row(verticalAlignment = Alignment.Bottom, modifier = Modifier.padding(top = 8.dp)) {
            Text(
                "%02d".format(today.dayOfMonth),
                fontSize = 96.sp,
                lineHeight = 88.sp,
                fontWeight = FontWeight.Black,
                color = MaterialTheme.colorScheme.primary,
            )
            Spacer(Modifier.width(14.dp))
            Column(Modifier.padding(bottom = 10.dp)) {
                Text(dayName(today), fontSize = 28.sp, fontWeight = FontWeight.ExtraBold)
                Text("${monthName(today)} de ${today.year}", color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
        HorizontalDivider(thickness = 3.dp, color = MaterialTheme.colorScheme.onBackground)
        Text(
            buildPlanText(today),
            fontSize = 17.sp,
            modifier = Modifier.padding(vertical = 12.dp),
        )

        // ---------- Onde estou no cronograma ----------
        val where = when {
            week <= 0 -> "O cronograma começa na segunda, ${shortDate(start)}. Até lá, instale o ambiente com calma."
            stage != null -> "Semana $week · ${weekRange(start, week)}\nEtapa ${stage.number} — ${stage.title}"
            next == null -> "Cronograma concluído."
            else -> "Semana $week · além do cronograma. Termine as tarefas que ficaram."
        }
        Text(where, fontWeight = FontWeight.SemiBold, fontSize = 15.sp)

        // ---------- Próxima tarefa ----------
        if (next != null) {
            val late = if (week > 0) week - next.week else 0
            Column(
                Modifier
                    .padding(top = 14.dp)
                    .fillMaxWidth()
                    .background(MaterialTheme.colorScheme.inverseSurface)
                    .padding(18.dp),
            ) {
                val onDark = MaterialTheme.colorScheme.inverseOnSurface
                Text("Próxima tarefa · ${kindLabel(next.kind)}", fontSize = 13.sp, color = onDark.copy(alpha = 0.75f))
                Text(next.title, fontSize = 23.sp, lineHeight = 27.sp, fontWeight = FontWeight.ExtraBold, color = onDark)
                if (next.detail.isNotBlank()) {
                    Text(next.detail, fontSize = 14.sp, color = onDark.copy(alpha = 0.85f), modifier = Modifier.padding(top = 4.dp))
                }
                Text(
                    when {
                        late >= 2 -> "Prevista para a semana ${next.week}. Está $late semanas atrás — tudo bem, siga a ordem e, se precisar, mude a data de início em Ajustes."
                        late == 1 -> "Prevista para a semana passada."
                        else -> "Prevista para a semana ${next.week} (${weekRange(start, next.week)})."
                    },
                    fontSize = 13.sp,
                    color = onDark.copy(alpha = 0.75f),
                    modifier = Modifier.padding(top = 8.dp),
                )
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.padding(top = 12.dp)) {
                    val open = stepOpener(next, nav, openLink)
                    if (open != null) {
                        Button(
                            onClick = open,
                            shape = RectangleShape,
                            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                        ) { Text("Abrir") }
                    }
                    OutlinedButton(
                        onClick = { vm.toggleStep(next) },
                        shape = RectangleShape,
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = onDark),
                    ) { Text("Feito") }
                }
            }
        }

        // ---------- Horas da semana ----------
        val minutes = minutesInWeek(sessions, mondayOf(today))
        LabeledBar(
            label = "Horas desta semana",
            value = "${formatMinutes(minutes)} de ${settings.goalHours} h",
            fraction = minutes / (settings.goalHours * 60f),
            modifier = Modifier.padding(top = 18.dp),
        )
        OutlinedButton(
            onClick = onStudy,
            shape = RectangleShape,
            modifier = Modifier.fillMaxWidth().padding(top = 6.dp).height(48.dp),
        ) { Text("Ligar o cronômetro", fontWeight = FontWeight.Bold) }

        // ---------- Revisão do mês ----------
        val reviewed = reviews.any { it.month == monthKey(today) }
        if (today.dayOfMonth >= 25 && !reviewed) {
            Column(
                Modifier
                    .padding(top = 16.dp)
                    .fillMaxWidth()
                    .background(MaterialTheme.colorScheme.surfaceVariant)
                    .padding(14.dp),
            ) {
                Text("Fim de mês: hora da revisão", fontWeight = FontWeight.Bold)
                Text(
                    "30 minutos para ver o que andou, o que travou e o que ajustar.",
                    fontSize = 14.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                OutlinedButton(onClick = nav.onReview, shape = RectangleShape, modifier = Modifier.padding(top = 8.dp)) {
                    Text("Fazer a revisão")
                }
            }
        }

        // ---------- Tarefas desta semana ----------
        val thisWeek = if (week > 0) planned.filter { it.week == week || (it.week < week && !it.done) } else
            planned.filter { it.week == 1 }
        SectionTitle(if (week > 0) "Tarefas desta semana" else "Tarefas da primeira semana")
        if (thisWeek.isEmpty()) {
            Text(
                "Nada previsto para esta semana. Avance na próxima tarefa ou num curso complementar.",
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        thisWeek.forEach { s ->
            StepRow(
                step = s,
                caption = if (s.week < week) "atrasada · semana ${s.week}" else null,
                onToggle = { vm.toggleStep(s) },
                onOpen = stepOpener(s, nav, openLink),
            )
        }
        Box(Modifier.height(24.dp))
    }
}

private fun buildPlanText(today: LocalDate): String = "Hoje: " + planFor(today.dayOfWeek)
