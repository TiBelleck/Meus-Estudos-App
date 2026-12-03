package io.github.tibelleck.meusestudos.ui.screens

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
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
import io.github.tibelleck.meusestudos.ui.AppViewModel
import io.github.tibelleck.meusestudos.util.formatMinutes
import io.github.tibelleck.meusestudos.util.minutesInWeek
import io.github.tibelleck.meusestudos.util.mondayOf
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.format.DateTimeFormatter

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ProgressoScreen(
    vm: AppViewModel,
    onSettings: () -> Unit,
    onReview: () -> Unit,
    onPrompts: () -> Unit,
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val courses by vm.courses.collectAsStateWithLifecycle()
    val steps by vm.steps.collectAsStateWithLifecycle()
    val items by vm.items.collectAsStateWithLifecycle()
    val projects by vm.projects.collectAsStateWithLifecycle()
    val sessions by vm.sessions.collectAsStateWithLifecycle()
    val settings by vm.settings.collectAsStateWithLifecycle()

    val planned = steps.filter { it.week > 0 }
    val doneSteps = planned.count { it.done }
    val pct = if (planned.isNotEmpty()) doneSteps * 100 / planned.size else 0
    val certificates = courses.count { it.done && it.id != "alexlage" && !it.certificate.startsWith("Sem") }
    val milestones = steps.filter { it.kind == Kind.MARCO }
    val projectsDone = projects.count { p -> items.filter { it.projectId == p.id }.let { l -> l.isNotEmpty() && l.all { it.done } } }
    val totalMinutes = sessions.sumOf { it.minutes }

    val csvExporter = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("text/csv")) { uri ->
        if (uri != null) scope.launch {
            toast(context, if (vm.exportCsv(uri)) "Planilha exportada" else "Não foi possível exportar")
        }
    }
    val backupExporter = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("application/json")) { uri ->
        if (uri != null) scope.launch {
            toast(context, if (vm.exportBackup(uri)) "Cópia salva. Guarde no Google Drive." else "Não foi possível salvar a cópia")
        }
    }
    var askRestore by remember { mutableStateOf(false) }
    val backupImporter = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) scope.launch {
            val error = vm.importBackup(uri)
            toast(context, error ?: "Progresso restaurado")
        }
    }

    Column(
        Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 8.dp),
    ) {
        ScreenHeader("Progresso") {
            IconButton(onClick = onSettings) { Icon(Icons.Filled.Settings, contentDescription = "Ajustes") }
        }

        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(top = 12.dp)) {
            Text(
                "$pct%",
                fontSize = 80.sp,
                lineHeight = 80.sp,
                fontWeight = FontWeight.Black,
                color = MaterialTheme.colorScheme.primary,
            )
            Spacer(Modifier.width(14.dp))
            Column {
                Text("do cronograma", fontSize = 20.sp, fontWeight = FontWeight.ExtraBold)
                Text("$doneSteps de ${planned.size} tarefas", color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
        Text(
            "Certificados: $certificates · Projetos completos: $projectsDone de ${projects.size} · " +
                "Marcos: ${milestones.count { it.done }} de ${milestones.size} · Estudo total: ${formatMinutes(totalMinutes)}",
            fontSize = 15.sp,
            modifier = Modifier.padding(top = 6.dp),
        )

        SectionTitle("Por etapa")
        Seed.stages.filter { it.firstWeek > 0 }.forEach { st ->
            val list = steps.filter { it.stage == st.number }
            LabeledBar(
                label = "${st.number}. ${st.title}",
                value = "${list.count { it.done }}/${list.size}",
                fraction = if (list.isEmpty()) 0f else list.count { it.done } / list.size.toFloat(),
            )
        }

        SectionTitle("Horas por semana")
        val goal = settings.goalHours * 60f
        val fmt = remember { DateTimeFormatter.ofPattern("dd/MM") }
        val monday = mondayOf(LocalDate.now())
        for (i in 0 until 8) {
            val m = monday.minusWeeks(i.toLong())
            val min = minutesInWeek(sessions, m)
            LabeledBar(
                label = if (i == 0) "Esta semana" else "Semana de ${m.format(fmt)}",
                value = formatMinutes(min),
                fraction = min / goal,
            )
        }

        SectionTitle("Revisão e ajuda")
        FlowRow(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(onClick = onReview, shape = RectangleShape) { Text("Revisão do mês") }
            OutlinedButton(onClick = onPrompts, shape = RectangleShape) { Text("Prompts para estudar com IA") }
        }

        SectionTitle("Planilha para o Power BI")
        Text(
            "Exporta todas as sessões de estudo (data, dia, assunto, etapa e minutos). É a base do projeto do painel de horas.",
            fontSize = 14.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        OutlinedButton(
            onClick = { csvExporter.launch("meus-estudos-sessoes.csv") },
            shape = RectangleShape,
            modifier = Modifier.padding(top = 8.dp),
        ) { Text("Exportar planilha") }

        SectionTitle("Cópia de segurança")
        Text(
            "Salve uma cópia do seu progresso de vez em quando (por exemplo, no Google Drive). " +
                "Se trocar de celular ou reinstalar o app, é só restaurar. As fotos dos certificados não vão na cópia: guarde os arquivos.",
            fontSize = 14.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.padding(top = 8.dp),
        ) {
            OutlinedButton(
                onClick = { backupExporter.launch("meus-estudos-copia-${LocalDate.now()}.json") },
                shape = RectangleShape,
            ) { Text("Salvar cópia") }
            TextButton(onClick = { askRestore = true }) { Text("Restaurar cópia") }
        }
        Spacer(Modifier.height(28.dp))
    }

    if (askRestore) {
        AlertDialog(
            onDismissRequest = { askRestore = false },
            title = { Text("Restaurar cópia?") },
            text = { Text("O progresso deste celular será trocado pelo da cópia. Sessões e revisões atuais serão substituídas.") },
            confirmButton = {
                TextButton(onClick = {
                    askRestore = false
                    backupImporter.launch(arrayOf("application/json", "application/octet-stream", "text/plain"))
                }) { Text("Escolher arquivo") }
            },
            dismissButton = { TextButton(onClick = { askRestore = false }) { Text("Cancelar") } },
        )
    }
}
