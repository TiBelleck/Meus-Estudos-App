package io.github.tibelleck.meusestudos.ui.screens

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

fun openUrl(context: Context, url: String) {
    try {
        context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
    } catch (e: ActivityNotFoundException) {
        Toast.makeText(context, "Nenhum navegador encontrado", Toast.LENGTH_SHORT).show()
    }
}

fun toast(context: Context, text: String) {
    Toast.makeText(context, text, Toast.LENGTH_SHORT).show()
}

/** Régua grossa + título, como num quadro de horários. */
@Composable
fun ScreenHeader(
    title: String,
    modifier: Modifier = Modifier,
    actions: @Composable () -> Unit = {},
) {
    Column(modifier.fillMaxWidth()) {
        HorizontalDivider(thickness = 6.dp, color = MaterialTheme.colorScheme.onBackground)
        Row(
            Modifier
                .fillMaxWidth()
                .padding(top = 12.dp, bottom = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                title,
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.ExtraBold,
                modifier = Modifier.weight(1f),
            )
            actions()
        }
    }
}

@Composable
fun SectionTitle(text: String, modifier: Modifier = Modifier) {
    Column(modifier.fillMaxWidth().padding(top = 24.dp, bottom = 8.dp)) {
        HorizontalDivider(thickness = 3.dp, color = MaterialTheme.colorScheme.onBackground)
        Spacer(Modifier.height(8.dp))
        Text(text, fontSize = 20.sp, fontWeight = FontWeight.ExtraBold)
    }
}

/** Barra de progresso com rótulo à esquerda e valor à direita. */
@Composable
fun LabeledBar(label: String, value: String, fraction: Float, modifier: Modifier = Modifier) {
    Column(modifier.fillMaxWidth().padding(vertical = 6.dp)) {
        Row(Modifier.fillMaxWidth()) {
            Text(label, fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(1f))
            Box(Modifier.width(8.dp))
            Text(value, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Spacer(Modifier.height(6.dp))
        LinearProgressIndicator(
            progress = { fraction.coerceIn(0f, 1f) },
            modifier = Modifier.fillMaxWidth().height(12.dp),
            color = MaterialTheme.colorScheme.primary,
            trackColor = MaterialTheme.colorScheme.surfaceVariant,
            strokeCap = StrokeCap.Butt,
        )
    }
}

@Composable
fun BackRow(onBack: () -> Unit) {
    androidx.compose.foundation.layout.Row(verticalAlignment = Alignment.CenterVertically) {
        androidx.compose.material3.IconButton(onClick = onBack) {
            androidx.compose.material3.Icon(
                androidx.compose.material.icons.Icons.AutoMirrored.Filled.ArrowBack,
                contentDescription = "Voltar",
            )
        }
        Text("Voltar", fontWeight = FontWeight.SemiBold)
    }
}

fun kindLabel(kind: String): String = when (kind) {
    io.github.tibelleck.meusestudos.data.Kind.CURSO -> "CURSO"
    io.github.tibelleck.meusestudos.data.Kind.PROJETO -> "PROJETO"
    io.github.tibelleck.meusestudos.data.Kind.MARCO -> "MARCO"
    io.github.tibelleck.meusestudos.data.Kind.REVISAO -> "REVISÃO"
    else -> "TAREFA"
}

/** Etiqueta pequena com borda, como numa placa de horário. */
@Composable
fun Tag(text: String, strong: Boolean = false) {
    val color = if (strong) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
    Text(
        text,
        fontSize = 11.sp,
        fontWeight = FontWeight.Bold,
        letterSpacing = 0.5.sp,
        color = color,
        modifier = Modifier
            .border(1.dp, color)
            .padding(horizontal = 5.dp, vertical = 1.dp),
    )
}

/** Quadrado de marcar, grande o bastante para o dedo. */
@Composable
fun CheckSquare(checked: Boolean, label: String, onToggle: () -> Unit) {
    val red = MaterialTheme.colorScheme.primary
    Box(
        Modifier
            .size(44.dp)
            .border(2.dp, if (checked) red else MaterialTheme.colorScheme.onBackground)
            .background(if (checked) red else Color.Transparent)
            .clickable(onClickLabel = label, onClick = onToggle)
            .semantics { stateDescription = if (checked) "feito" else "não feito" },
        contentAlignment = Alignment.Center,
    ) {
        if (checked) Text("OK", color = Color.White, fontWeight = FontWeight.ExtraBold, fontSize = 14.sp)
    }
}

/** Uma linha do cronograma: quadrado de marcar, etiqueta, título e detalhe. */
@Composable
fun StepRow(
    step: io.github.tibelleck.meusestudos.data.Step,
    caption: String?,
    onToggle: () -> Unit,
    onOpen: (() -> Unit)?,
) {
    Row(
        Modifier
            .fillMaxWidth()
            .then(if (onOpen != null) Modifier.clickable(onClick = onOpen) else Modifier)
            .padding(vertical = 12.dp),
        verticalAlignment = Alignment.Top,
    ) {
        CheckSquare(step.done, "Marcar ${step.title}", onToggle)
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Tag(kindLabel(step.kind), strong = step.kind == io.github.tibelleck.meusestudos.data.Kind.MARCO)
                if (caption != null) {
                    Spacer(Modifier.width(8.dp))
                    Text(caption, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
            Spacer(Modifier.height(4.dp))
            Text(
                step.title,
                fontWeight = FontWeight.SemiBold,
                fontSize = 16.sp,
                lineHeight = 21.sp,
                color = if (step.done) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.onBackground,
                textDecoration = if (step.done) TextDecoration.LineThrough else null,
            )
            if (step.detail.isNotBlank() && !step.done) {
                Text(step.detail, fontSize = 14.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            if (onOpen != null && !step.done) {
                Text(
                    "Abrir →",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.padding(top = 4.dp),
                )
            }
        }
    }
    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
}
