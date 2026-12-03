package io.github.tibelleck.meusestudos.ui.screens

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import io.github.tibelleck.meusestudos.data.MonthReview
import io.github.tibelleck.meusestudos.ui.AppViewModel
import io.github.tibelleck.meusestudos.util.formatMinutes
import io.github.tibelleck.meusestudos.util.monthKey
import io.github.tibelleck.meusestudos.util.monthLabel
import io.github.tibelleck.meusestudos.util.toLocalDate
import java.time.LocalDate

/** Revisão do fim do mês: 4 perguntas, respondidas por escrito. */
@Composable
fun RevisaoScreen(vm: AppViewModel, onBack: () -> Unit) {
    val context = LocalContext.current
    val reviews by vm.reviews.collectAsStateWithLifecycle()
    val sessions by vm.sessions.collectAsStateWithLifecycle()
    val month = monthKey(LocalDate.now())
    val current = reviews.firstOrNull { it.month == month }

    var milestones by remember { mutableStateOf("") }
    var published by remember { mutableStateOf("") }
    var stuck by remember { mutableStateOf("") }
    var adjust by remember { mutableStateOf("") }
    var loaded by remember { mutableStateOf(false) }
    LaunchedEffect(current) {
        if (!loaded && current != null) {
            milestones = current.milestones
            published = current.published
            stuck = current.stuck
            adjust = current.adjust
            loaded = true
        }
    }
    val minutesThisMonth = sessions.filter { monthKey(it.startedAt.toLocalDate()) == month }.sumOf { it.minutes }

    Column(
        Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 8.dp),
    ) {
        BackRow(onBack)
        ScreenHeader("Revisão do mês")
        Text(monthLabel(month), fontSize = 22.sp, fontWeight = FontWeight.ExtraBold, modifier = Modifier.padding(top = 4.dp))
        Text(
            "Horas registradas no mês: ${formatMinutes(minutesThisMonth)}. Conte pelo app, não pela memória: a memória sempre arredonda para cima.",
            fontSize = 14.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(top = 4.dp),
        )

        Question("1. Quais marcos eu bati?", "Marco batido é o que você faz sem consultar, não o que você já viu.", milestones) { milestones = it }
        Question("2. O que eu publiquei?", "Commits, projeto no ar, README, post. Se foi nada, é a primeira coisa a corrigir.", published) { published = it }
        Question("3. Onde travei mais de uma semana?", "Quase sempre falta um passo anterior. Volte nele.", stuck) { stuck = it }
        Question(
            "4. O que vou ajustar?",
            "Fez menos da metade das horas? Reduza o ritmo e mude a data de início. Entende a aula mas não faz sozinho? Menos aula, mais projeto. " +
                "Projeto parado no quase pronto? Corte funcionalidades e publique.",
            adjust,
        ) { adjust = it }

        Button(
            onClick = {
                vm.saveReview(MonthReview(month, milestones, published, stuck, adjust))
                toast(context, "Revisão salva")
            },
            shape = RectangleShape,
            modifier = Modifier.padding(top = 14.dp),
        ) { Text("Salvar revisão") }

        val past = reviews.filter { it.month != month }
        if (past.isNotEmpty()) {
            SectionTitle("Revisões anteriores")
            past.forEach { r ->
                Text(monthLabel(r.month), fontWeight = FontWeight.Bold, modifier = Modifier.padding(top = 8.dp))
                listOf(
                    "Marcos" to r.milestones, "Publiquei" to r.published,
                    "Travei" to r.stuck, "Ajuste" to r.adjust,
                ).filter { it.second.isNotBlank() }.forEach { (k, v) ->
                    Text("$k: $v", fontSize = 14.sp)
                }
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant, modifier = Modifier.padding(top = 8.dp))
            }
        }
        Spacer(Modifier.height(32.dp))
    }
}

@Composable
private fun Question(title: String, hint: String, value: String, onChange: (String) -> Unit) {
    Text(title, fontWeight = FontWeight.Bold, fontSize = 17.sp, modifier = Modifier.padding(top = 18.dp))
    Text(hint, fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
    OutlinedTextField(
        value = value,
        onValueChange = onChange,
        minLines = 2,
        shape = RectangleShape,
        modifier = Modifier.fillMaxWidth().padding(top = 6.dp),
    )
}
