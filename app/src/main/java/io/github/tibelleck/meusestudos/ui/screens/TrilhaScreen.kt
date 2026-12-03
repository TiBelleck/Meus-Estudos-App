package io.github.tibelleck.meusestudos.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.TabRowDefaults
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import io.github.tibelleck.meusestudos.data.Course
import io.github.tibelleck.meusestudos.data.Library
import io.github.tibelleck.meusestudos.data.Seed
import io.github.tibelleck.meusestudos.data.Stage
import io.github.tibelleck.meusestudos.data.Step
import io.github.tibelleck.meusestudos.ui.AppViewModel
import io.github.tibelleck.meusestudos.util.planWeek
import io.github.tibelleck.meusestudos.util.weekRange
import io.github.tibelleck.meusestudos.util.weeksRange
import java.time.LocalDate

@Composable
fun TrilhaScreen(vm: AppViewModel, nav: StepNav) {
    var tab by rememberSaveable { mutableIntStateOf(0) }
    Column(Modifier.fillMaxSize()) {
        Column(Modifier.padding(start = 16.dp, end = 16.dp, top = 8.dp)) {
            ScreenHeader("Trilha")
        }
        TabRow(
            selectedTabIndex = tab,
            containerColor = MaterialTheme.colorScheme.background,
            indicator = { positions ->
                TabRowDefaults.SecondaryIndicator(
                    Modifier.tabIndicatorOffset(positions[tab]),
                    height = 4.dp,
                    color = MaterialTheme.colorScheme.primary,
                )
            },
        ) {
            Tab(selected = tab == 0, onClick = { tab = 0 }, text = { Text("Cronograma", fontWeight = FontWeight.Bold) })
            Tab(selected = tab == 1, onClick = { tab = 1 }, text = { Text("Cursos", fontWeight = FontWeight.Bold) })
            Tab(selected = tab == 2, onClick = { tab = 2 }, text = { Text("Biblioteca", fontWeight = FontWeight.Bold) })
        }
        when (tab) {
            0 -> Cronograma(vm, nav)
            1 -> CursosList(vm, nav.onCourse)
            else -> BibliotecaList()
        }
    }
}

private sealed interface Row0 {
    data class Header(val stage: Stage, val done: Int, val total: Int) : Row0
    data class Item(val step: Step) : Row0
}

@Composable
private fun Cronograma(vm: AppViewModel, nav: StepNav) {
    val context = LocalContext.current
    val steps by vm.steps.collectAsStateWithLifecycle()
    val settings by vm.settings.collectAsStateWithLifecycle()
    val start = settings.startDate
    val week = planWeek(start, LocalDate.now())

    val rows = remember(steps) {
        Seed.stages.flatMap { st ->
            val list = steps.filter { it.stage == st.number }
            if (list.isEmpty()) emptyList()
            else listOf<Row0>(Row0.Header(st, list.count { it.done }, list.size)) + list.map { Row0.Item(it) }
        }
    }
    val state: LazyListState = rememberLazyListState()
    // Abre já na etapa da semana atual.
    LaunchedEffect(rows.isNotEmpty()) {
        if (rows.isEmpty()) return@LaunchedEffect
        val current = Seed.stages.firstOrNull { week in it.firstWeek..it.lastWeek }
            ?: Seed.stages.firstOrNull { st -> steps.any { it.stage == st.number && !it.done } }
        val index = rows.indexOfFirst { it is Row0.Header && it.stage.number == current?.number }
        if (index > 0) state.scrollToItem(index)
    }

    LazyColumn(state = state, modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp)) {
        item {
            Text(
                "Uma etapa por vez. Marque cada tarefa quando terminar; se atrasar, siga a ordem e ajuste a data de início em Ajustes.",
                fontSize = 14.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(top = 12.dp),
            )
        }
        items(rows, key = { r -> if (r is Row0.Header) "h${r.stage.number}" else (r as Row0.Item).step.id }) { r ->
            when (r) {
                is Row0.Header -> StageHeader(r, start, week)
                is Row0.Item -> {
                    val s = r.step
                    val caption = when {
                        s.week <= 0 -> "quando quiser"
                        else -> "semana ${s.week} · ${weekRange(start, s.week)}"
                    }
                    StepRow(
                        step = s,
                        caption = caption,
                        onToggle = { vm.toggleStep(s) },
                        onOpen = stepOpener(s, nav) { openUrl(context, it) },
                    )
                }
            }
        }
        item { Spacer(Modifier.height(24.dp)) }
    }
}

@Composable
private fun StageHeader(h: Row0.Header, start: LocalDate, week: Int) {
    val st = h.stage
    val isNow = week in st.firstWeek..st.lastWeek
    Column(Modifier.fillMaxWidth().padding(top = 26.dp, bottom = 4.dp)) {
        HorizontalDivider(thickness = 3.dp, color = if (isNow) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onBackground)
        Spacer(Modifier.height(8.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                "Etapa ${st.number} — ${st.title}",
                fontSize = 20.sp,
                fontWeight = FontWeight.ExtraBold,
                modifier = Modifier.weight(1f),
            )
            Text("${h.done}/${h.total}", color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        val period = if (st.firstWeek <= 0) "Sem data fixa" else
            "Semanas ${st.firstWeek} a ${st.lastWeek} · ${weeksRange(start, st.firstWeek, st.lastWeek)}"
        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(top = 2.dp)) {
            if (isNow) {
                Tag("AGORA", strong = true)
                Spacer(Modifier.width(8.dp))
            }
            Text(period, fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Text(st.goal, fontSize = 14.sp, modifier = Modifier.padding(top = 4.dp))
    }
}

@Composable
private fun CursosList(vm: AppViewModel, onOpenCourse: (String) -> Unit) {
    val courses by vm.courses.collectAsStateWithLifecycle()
    LazyColumn(Modifier.fillMaxSize().padding(horizontal = 16.dp)) {
        Seed.stages.forEach { st ->
            val list = courses.filter { it.stage == st.number }
            if (list.isNotEmpty()) {
                item(key = "cs${st.number}") {
                    SectionTitle("Etapa ${st.number} — ${st.title}  ·  ${list.count { it.done }}/${list.size}")
                }
                items(list, key = { it.id }) { c -> CourseRow(c, { vm.toggleCourse(c) }, { onOpenCourse(c.id) }) }
            }
        }
        item { Spacer(Modifier.height(24.dp)) }
    }
}

@Composable
private fun CourseRow(c: Course, onToggle: () -> Unit, onOpen: () -> Unit) {
    Row(
        Modifier.fillMaxWidth().clickable(onClick = onOpen).padding(vertical = 12.dp),
        verticalAlignment = Alignment.Top,
    ) {
        CheckSquare(c.done, "Marcar ${c.name}", onToggle)
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text(
                c.name,
                fontWeight = FontWeight.SemiBold,
                fontSize = 16.sp,
                textDecoration = if (c.done) TextDecoration.LineThrough else null,
                color = if (c.done) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.onBackground,
            )
            Text(
                "${c.org} · ${c.duration} · ${c.language} · Certificado: ${c.certificate}",
                fontSize = 13.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
}

@Composable
private fun BibliotecaList() {
    val context = LocalContext.current
    LazyColumn(Modifier.fillMaxSize().padding(horizontal = 16.dp)) {
        item {
            Text(
                "Tudo grátis. Toque para abrir. A etiqueta diz em que etapa da trilha cada coisa ajuda.",
                fontSize = 14.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(top = 12.dp),
            )
        }
        Library.groups.forEachIndexed { gi, g ->
            item(key = "g$gi") {
                SectionTitle(g.title)
                Text(g.intro, fontSize = 14.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            items(g.items, key = { "g$gi-${it.url}" }) { r ->
                Column(
                    Modifier.fillMaxWidth().clickable { openUrl(context, r.url) }.padding(vertical = 10.dp),
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(r.name, fontWeight = FontWeight.SemiBold, fontSize = 16.sp, modifier = Modifier.weight(1f))
                        if (r.stage.isNotBlank()) Tag(r.stage.uppercase())
                    }
                    Text(r.note, fontSize = 14.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text("Abrir →", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                }
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
            }
        }
        item(key = "acc") {
            SectionTitle("Como entrar em cada site")
        }
        items(Library.accounts, key = { "a-${it.site}" }) { a ->
            Column(Modifier.fillMaxWidth().clickable { openUrl(context, a.url) }.padding(vertical = 10.dp)) {
                Text(a.site, fontWeight = FontWeight.SemiBold, fontSize = 16.sp)
                Text(a.login, fontSize = 13.sp, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
                Text(a.how, fontSize = 14.sp)
            }
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
        }
        item(key = "tips") {
            SectionTitle("Dicas")
            Library.tips.forEach { t -> Text("• $t", fontSize = 15.sp, modifier = Modifier.padding(vertical = 4.dp)) }
            Spacer(Modifier.height(24.dp))
        }
    }
}
