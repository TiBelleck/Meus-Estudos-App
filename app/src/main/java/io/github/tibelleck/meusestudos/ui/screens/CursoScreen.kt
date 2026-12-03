package io.github.tibelleck.meusestudos.ui.screens

import android.content.ActivityNotFoundException
import android.content.Intent
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import io.github.tibelleck.meusestudos.data.Course
import io.github.tibelleck.meusestudos.ui.AppViewModel

@Composable
fun CursoScreen(vm: AppViewModel, courseId: String, onBack: () -> Unit) {
    val flow = remember(courseId) { vm.course(courseId) }
    val course by flow.collectAsStateWithLifecycle(initialValue = null)

    Column(
        Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 8.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Voltar")
            }
            Text("Voltar", fontWeight = FontWeight.SemiBold)
        }
        val c = course
        if (c == null) {
            Text("Carregando…", modifier = Modifier.padding(16.dp))
        } else {
            CourseDetail(vm, c)
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun CourseDetail(vm: AppViewModel, c: Course) {
    val context = LocalContext.current

    val stage = io.github.tibelleck.meusestudos.data.Seed.stage(c.stage)
    ScreenHeader("Etapa ${stage.number} — ${stage.title}")
    Text(c.name, fontSize = 26.sp, lineHeight = 30.sp, fontWeight = FontWeight.ExtraBold)
    Text(c.org, fontSize = 17.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
    Spacer(Modifier.height(8.dp))
    Text("Duração: ${c.duration} · Idioma: ${c.language}")
    Text("Certificado: ${c.certificate}")
    if (c.optional) Text("Opcional: faça se sobrar tempo ou se a vaga pedir.", color = MaterialTheme.colorScheme.onSurfaceVariant)

    Spacer(Modifier.height(14.dp))
    FlowRow(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        if (c.url.isNotBlank()) {
            Button(onClick = { openUrl(context, c.url) }, shape = RectangleShape) { Text("Abrir site do curso") }
        }
        OutlinedButton(onClick = { vm.toggleCourse(c) }, shape = RectangleShape) {
            Text(if (c.done) "Desmarcar concluído" else "Marcar como concluído")
        }
    }

    // ---------- Anotações ----------
    SectionTitle("Minhas anotações")
    Text(
        "Escreva com as suas palavras o que aprendeu. Serve para revisar e para montar seu portfólio.",
        fontSize = 14.sp,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
    var notes by remember(c.id) { mutableStateOf(c.notes) }
    OutlinedTextField(
        value = notes,
        onValueChange = { notes = it },
        modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
        minLines = 5,
        shape = RectangleShape,
        placeholder = { Text("Ex.: Aula 3 — o que é um prompt bem escrito…") },
    )
    Button(
        onClick = {
            vm.saveNotes(c, notes)
            toast(context, "Anotações salvas")
        },
        enabled = notes != c.notes,
        shape = RectangleShape,
        modifier = Modifier.padding(top = 8.dp),
    ) { Text("Salvar anotações") }

    // ---------- Certificado ----------
    SectionTitle("Certificado")
    val picker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri: Uri? ->
        if (uri != null) {
            try {
                context.contentResolver.takePersistableUriPermission(uri, Intent.FLAG_GRANT_READ_URI_PERMISSION)
            } catch (e: SecurityException) {
                // Alguns provedores não oferecem acesso permanente; seguimos assim mesmo.
            }
            vm.setCertificate(c, uri.toString())
            toast(context, "Certificado anexado")
        }
    }

    val certUri = c.certUri
    if (certUri == null) {
        Text(
            "Quando terminar, anexe a foto ou o PDF do certificado.",
            fontSize = 14.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Button(
            onClick = { picker.launch(arrayOf("image/*", "application/pdf")) },
            shape = RectangleShape,
            modifier = Modifier.padding(top = 8.dp),
        ) { Text("Anexar certificado") }
    } else {
        val uri = Uri.parse(certUri)
        val mime = context.contentResolver.getType(uri) ?: "*/*"
        FlowRow(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(
                onClick = {
                    val intent = Intent(Intent.ACTION_VIEW).apply {
                        setDataAndType(uri, mime)
                        addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                    }
                    try {
                        context.startActivity(intent)
                    } catch (e: ActivityNotFoundException) {
                        toast(context, "Nenhum app para abrir este arquivo")
                    } catch (e: SecurityException) {
                        toast(context, "Sem acesso ao arquivo. Anexe de novo.")
                    }
                },
                shape = RectangleShape,
            ) { Text("Abrir") }
            OutlinedButton(
                onClick = {
                    val send = Intent(Intent.ACTION_SEND).apply {
                        type = mime
                        putExtra(Intent.EXTRA_STREAM, uri)
                        putExtra(Intent.EXTRA_TEXT, "Concluí o curso ${c.name} (${c.org}).")
                        addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                    }
                    context.startActivity(Intent.createChooser(send, "Compartilhar certificado"))
                },
                shape = RectangleShape,
            ) { Text("Compartilhar") }
            TextButton(onClick = { picker.launch(arrayOf("image/*", "application/pdf")) }) { Text("Trocar") }
            TextButton(onClick = { vm.setCertificate(c, null) }) { Text("Remover") }
        }
    }

    var verify by remember(c.id) { mutableStateOf(c.certVerifyUrl) }
    OutlinedTextField(
        value = verify,
        onValueChange = { verify = it },
        label = { Text("Link de verificação (opcional)") },
        singleLine = true,
        shape = RectangleShape,
        modifier = Modifier.fillMaxWidth().padding(top = 14.dp),
    )
    Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.padding(top = 6.dp)) {
        TextButton(
            onClick = {
                vm.setVerifyUrl(c, verify)
                toast(context, "Link salvo")
            },
            enabled = verify.trim() != c.certVerifyUrl,
        ) { Text("Salvar link") }
        if (c.certVerifyUrl.startsWith("http")) {
            TextButton(onClick = { openUrl(context, c.certVerifyUrl) }) { Text("Abrir link") }
        }
    }

    Text(
        "Dica: no LinkedIn, adicione em Licenças e certificados e cole este link no campo URL da credencial. " +
            "Desligue o compartilhamento com a rede, se não quiser que vire publicação.",
        fontSize = 14.sp,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier.padding(top = 10.dp, bottom = 32.dp),
    )
}
