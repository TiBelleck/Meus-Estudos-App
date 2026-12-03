package io.github.tibelleck.meusestudos.ui.screens

import androidx.compose.foundation.clickable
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
import androidx.compose.material3.Button
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import io.github.tibelleck.meusestudos.data.Project
import io.github.tibelleck.meusestudos.data.ProjectItem
import io.github.tibelleck.meusestudos.data.Seed
import io.github.tibelleck.meusestudos.ui.AppViewModel

private val CycleNames = mapOf(
    1 to "Ciclo 1 · Funciona",
    2 to "Ciclo 2 · Polido",
    3 to "Ciclo 3 · Apresentável",
)

@Composable
fun ProjetosScreen(vm: AppViewModel, onOpenProject: (String) -> Unit) {
    val projects by vm.projects.collectAsStateWithLifecycle()
    val items by vm.items.collectAsStateWithLifecycle()

    Column(
        Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 8.dp),
    ) {
        ScreenHeader("Projetos")
        Text(
            "Portfólio é o que você constrói e sabe explicar. Cada projeto passa por 3 ciclos: funciona, polido e apresentável. " +
                "Só comece um projeto novo depois de levar o atual até o ciclo 3.",
            fontSize = 14.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(top = 8.dp),
        )
        projects.forEach { p ->
            val list = items.filter { it.projectId == p.id }
            Column(
                Modifier
                    .fillMaxWidth()
                    .clickable { onOpenProject(p.id) }
                    .padding(vertical = 14.dp),
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Tag("ETAPA ${p.stage}")
                    Spacer(Modifier.width(8.dp))
                    Text("${p.level} · ${p.hours}", fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                Text(p.title, fontSize = 19.sp, fontWeight = FontWeight.ExtraBold, modifier = Modifier.padding(top = 4.dp))
                Text(p.stack, fontSize = 14.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                (1..3).forEach { cycle ->
                    val c = list.filter { it.cycle == cycle }
                    if (c.isNotEmpty()) {
                        LabeledBar(
                            label = CycleNames.getValue(cycle),
                            value = "${c.count { it.done }}/${c.size}",
                            fraction = c.count { it.done } / c.size.toFloat(),
                        )
                    }
                }
            }
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
        }
        Spacer(Modifier.height(24.dp))
    }
}

@Composable
fun ProjetoScreen(vm: AppViewModel, projectId: String, onBack: () -> Unit) {
    val flow = remember(projectId) { vm.project(projectId) }
    val project by flow.collectAsStateWithLifecycle(initialValue = null)
    val items by vm.items.collectAsStateWithLifecycle()

    Column(
        Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 8.dp),
    ) {
        BackRow(onBack)
        val p = project
        if (p == null) {
            Text("Carregando…", modifier = Modifier.padding(16.dp))
        } else {
            ProjectDetail(vm, p, items.filter { it.projectId == p.id })
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ProjectDetail(vm: AppViewModel, p: Project, items: List<ProjectItem>) {
    val context = LocalContext.current
    val stage = Seed.stage(p.stage)

    ScreenHeader("Etapa ${stage.number} — ${stage.title}")
    Text(p.title, fontSize = 26.sp, lineHeight = 30.sp, fontWeight = FontWeight.ExtraBold)
    Text("${p.level} · ${p.hours}", color = MaterialTheme.colorScheme.onSurfaceVariant)
    Text(p.description, fontSize = 16.sp, modifier = Modifier.padding(top = 10.dp))
    Text("Ferramentas: ${p.stack}", fontSize = 15.sp, modifier = Modifier.padding(top = 8.dp))
    Text("Você aprende: ${p.learns}", fontSize = 15.sp, modifier = Modifier.padding(top = 4.dp))

    (1..3).forEach { cycle ->
        val list = items.filter { it.cycle == cycle }
        if (list.isNotEmpty()) {
            SectionTitle(CycleNames.getValue(cycle))
            list.forEach { item ->
                Row(
                    Modifier.fillMaxWidth().padding(vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    CheckSquare(item.done, "Marcar ${item.text}") { vm.toggleItem(item) }
                    Spacer(Modifier.width(12.dp))
                    Text(
                        item.text,
                        fontSize = 16.sp,
                        textDecoration = if (item.done) TextDecoration.LineThrough else null,
                        color = if (item.done) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.onBackground,
                        modifier = Modifier.weight(1f),
                    )
                }
            }
        }
    }

    SectionTitle("No portfólio")
    Text(p.portfolioTip, fontSize = 15.sp)

    SectionTitle("Links e anotações")
    var repo by remember(p.id) { mutableStateOf(p.repoUrl) }
    var deploy by remember(p.id) { mutableStateOf(p.deployUrl) }
    var notes by remember(p.id) { mutableStateOf(p.notes) }
    OutlinedTextField(
        value = repo, onValueChange = { repo = it },
        label = { Text("Link do repositório no GitHub") },
        singleLine = true, shape = RectangleShape,
        modifier = Modifier.fillMaxWidth(),
    )
    OutlinedTextField(
        value = deploy, onValueChange = { deploy = it },
        label = { Text("Link no ar (site, painel, vídeo)") },
        singleLine = true, shape = RectangleShape,
        modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
    )
    OutlinedTextField(
        value = notes, onValueChange = { notes = it },
        label = { Text("Anotações: decisões, o que deu errado, próximos passos") },
        minLines = 4, shape = RectangleShape,
        modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
    )
    FlowRow(
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
        modifier = Modifier.padding(top = 10.dp, bottom = 32.dp),
    ) {
        Button(
            onClick = {
                vm.saveProject(p, repo, deploy, notes)
                toast(context, "Projeto salvo")
            },
            enabled = repo != p.repoUrl || deploy != p.deployUrl || notes != p.notes,
            shape = RectangleShape,
        ) { Text("Salvar") }
        if (p.repoUrl.startsWith("http")) {
            OutlinedButton(onClick = { openUrl(context, p.repoUrl) }, shape = RectangleShape) { Text("Abrir repositório") }
        }
        if (p.deployUrl.startsWith("http")) {
            OutlinedButton(onClick = { openUrl(context, p.deployUrl) }, shape = RectangleShape) { Text("Abrir link") }
        }
    }
}
