package io.github.tibelleck.meusestudos.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import io.github.tibelleck.meusestudos.data.Course
import io.github.tibelleck.meusestudos.data.Seed
import io.github.tibelleck.meusestudos.ui.AppViewModel

@Composable
fun CursosScreen(vm: AppViewModel, onOpenCourse: (String) -> Unit) {
    val courses by vm.courses.collectAsStateWithLifecycle()

    LazyColumn(
        Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
    ) {
        item { ScreenHeader("Cursos", Modifier.padding(top = 8.dp)) }
        Seed.phases.forEach { phase ->
            val list = courses.filter { it.phase == phase.number }
            val done = list.count { it.done }
            item(key = "fase-${phase.number}") {
                Column {
                    SectionTitle("Fase ${phase.number} — ${phase.title}  ($done/${list.size})")
                    Text(
                        "${phase.period}. ${phase.note}",
                        fontSize = 14.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
            items(list, key = { it.id }) { course ->
                CourseRow(
                    course = course,
                    onToggle = { vm.toggleDone(course) },
                    onOpen = { onOpenCourse(course.id) },
                )
            }
        }
        item { Column(Modifier.padding(bottom = 24.dp)) {} }
    }
}

@Composable
private fun CourseRow(course: Course, onToggle: () -> Unit, onOpen: () -> Unit) {
    Column {
        Row(
            Modifier
                .fillMaxWidth()
                .clickable(onClick = onOpen)
                .padding(vertical = 10.dp),
            verticalAlignment = Alignment.Top,
        ) {
            Checkbox(
                checked = course.done,
                onCheckedChange = { onToggle() },
                colors = CheckboxDefaults.colors(checkedColor = MaterialTheme.colorScheme.primary),
            )
            Column(Modifier.weight(1f).padding(top = 10.dp)) {
                Text(
                    course.name,
                    fontWeight = FontWeight.Bold,
                    fontSize = 17.sp,
                    lineHeight = 21.sp,
                    textDecoration = if (course.done) TextDecoration.LineThrough else null,
                    color = if (course.done) MaterialTheme.colorScheme.onSurfaceVariant
                    else MaterialTheme.colorScheme.onSurface,
                )
                Text(
                    "${course.org} · ${course.duration} · ${course.language}",
                    fontSize = 14.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Text(
                    buildString {
                        append("Certificado: ${course.certificate}")
                        if (course.certUri != null) append(" · anexado")
                        if (course.notes.isNotBlank()) append(" · com anotações")
                    },
                    fontSize = 13.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
    }
}
