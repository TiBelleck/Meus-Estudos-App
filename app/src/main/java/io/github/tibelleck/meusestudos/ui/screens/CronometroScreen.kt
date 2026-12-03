package io.github.tibelleck.meusestudos.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.Button
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import io.github.tibelleck.meusestudos.ui.AppViewModel
import io.github.tibelleck.meusestudos.util.formatClock
import io.github.tibelleck.meusestudos.util.formatMinutes
import kotlinx.coroutines.delay
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter

@Composable
fun CronometroScreen(vm: AppViewModel) {
    val context = LocalContext.current
    val courses by vm.courses.collectAsStateWithLifecycle()
    val sessions by vm.sessions.collectAsStateWithLifecycle()
    val start by vm.timerStart.collectAsStateWithLifecycle()
    val projects by vm.projects.collectAsStateWithLifecycle()
    val topic by vm.timerTopic.collectAsStateWithLifecycle()

    var now by remember { mutableLongStateOf(System.currentTimeMillis()) }
    LaunchedEffect(start) {
        while (start > 0L) {
            now = System.currentTimeMillis()
            delay(1_000)
        }
    }
    val running = start > 0L
    val elapsed = if (running) now - start else 0L
    val courseById = remember(courses) { courses.associateBy { it.id } }
    val projectById = remember(projects) { projects.associateBy { it.id } }
    val t = topic
    val selectedName = when {
        t == null -> null
        t.startsWith("c:") -> courseById[t.removePrefix("c:")]?.name
        t.startsWith("p:") -> projectById[t.removePrefix("p:")]?.let { "Projeto: ${it.title}" }
        else -> null
    }

    Column(
        Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 8.dp),
    ) {
        ScreenHeader("Estudar")

        // Escolha do curso
        var expanded by remember { mutableStateOf(false) }
        Text(
            "O que você vai estudar",
            fontSize = 14.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(top = 12.dp, bottom = 6.dp),
        )
        Box {
            OutlinedButton(
                onClick = { expanded = true },
                shape = RectangleShape,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text(selectedName ?: "Escolher curso ou projeto", maxLines = 2)
            }
            DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
                DropdownMenuItem(
                    text = { Text("Formação em Análise de Dados (Alex Lage)") },
                    onClick = { vm.selectTopic("c:alexlage"); expanded = false },
                )
                courses.filter { (!it.done || "c:${it.id}" == topic) && it.id != "alexlage" && !it.optional }.forEach { course ->
                    DropdownMenuItem(
                        text = { Text("E${course.stage} · ${course.name}") },
                        onClick = { vm.selectTopic("c:${course.id}"); expanded = false },
                    )
                }
                projects.forEach { p ->
                    DropdownMenuItem(
                        text = { Text("Projeto · ${p.title}") },
                        onClick = { vm.selectTopic("p:${p.id}"); expanded = false },
                    )
                }
                DropdownMenuItem(
                    text = { Text("Outro (exercícios, revisão, leitura)") },
                    onClick = { vm.selectTopic(null); expanded = false },
                )
            }
        }

        // Relógio grande
        Text(
            formatClock(elapsed),
            fontSize = 64.sp,
            fontWeight = FontWeight.Black,
            color = if (running) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onBackground,
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 24.dp),
        )

        if (!running) {
            Button(
                onClick = { vm.startTimer() },
                shape = RectangleShape,
                modifier = Modifier.fillMaxWidth().height(56.dp),
            ) { Text("Iniciar", fontSize = 18.sp, fontWeight = FontWeight.Bold) }
        } else {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Button(
                    onClick = {
                        val saved = vm.stopTimer(save = true)
                        toast(
                            context,
                            if (saved > 0) "Salvo: ${formatMinutes(saved)}" else "Menos de 1 minuto: não foi salvo",
                        )
                    },
                    shape = RectangleShape,
                    modifier = Modifier.weight(1f).height(56.dp),
                ) { Text("Parar e salvar", fontWeight = FontWeight.Bold) }
                OutlinedButton(
                    onClick = { vm.stopTimer(save = false) },
                    shape = RectangleShape,
                    modifier = Modifier.height(56.dp),
                ) { Text("Descartar") }
            }
        }
        Text(
            "O cronômetro continua contando mesmo se você fechar o app.",
            fontSize = 13.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(top = 8.dp),
        )

        // Lançar tempo à mão
        SectionTitle("Esqueceu de ligar o cronômetro?")
        var manual by remember { mutableStateOf("") }
        Row(verticalAlignment = Alignment.CenterVertically) {
            OutlinedTextField(
                value = manual,
                onValueChange = { v -> manual = v.filter { it.isDigit() }.take(3) },
                label = { Text("Minutos") },
                singleLine = true,
                shape = RectangleShape,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier.width(140.dp),
            )
            Box(Modifier.width(10.dp))
            Button(
                onClick = {
                    val m = manual.toIntOrNull() ?: 0
                    vm.addManualSession(m)
                    manual = ""
                    toast(context, "Adicionado: ${formatMinutes(m)}")
                },
                enabled = (manual.toIntOrNull() ?: 0) > 0,
                shape = RectangleShape,
            ) { Text("Adicionar") }
        }

        // Histórico
        SectionTitle("Últimas sessões")
        if (sessions.isEmpty()) {
            Text("Nenhuma sessão ainda. Escolha o que vai estudar e toque em Iniciar.",
                color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        val fmt = remember { DateTimeFormatter.ofPattern("dd/MM HH:mm") }
        sessions.take(20).forEach { s ->
            val date = Instant.ofEpochMilli(s.startedAt).atZone(ZoneId.systemDefault()).format(fmt)
            Row(
                Modifier.fillMaxWidth().padding(vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(Modifier.weight(1f)) {
                    val label = s.courseId?.let { courseById[it]?.name }
                        ?: s.projectId?.let { projectById[it]?.title?.let { t -> "Projeto: $t" } }
                        ?: "Estudo geral"
                    Text(label, fontWeight = FontWeight.SemiBold, maxLines = 1)
                    Text(date, fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                Text(formatMinutes(s.minutes), fontWeight = FontWeight.Bold)
                IconButton(onClick = { vm.deleteSession(s.id) }) {
                    Icon(Icons.Filled.Delete, contentDescription = "Apagar sessão")
                }
            }
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
        }
        Box(Modifier.height(24.dp))
    }
}
