package io.github.tibelleck.meusestudos.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private class StudyPrompt(val title: String, val whenToUse: String, val text: String)

private val Prompts = listOf(
    StudyPrompt(
        "Tutor", "Uma vez, no começo. Cole numa conversa ou projeto fixo chamado Estudos.",
        """
Quero que você seja meu professor particular de programação e dados nos próximos meses.

Quem eu sou: [SEU NÍVEL, EX.: COMEÇANDO DO ZERO EM PYTHON]
O que estudo agora: [ETAPA DA TRILHA]
Tempo por semana: [HORAS]
Meu objetivo: [EX.: PRIMEIRA VAGA EM DADOS]

Como vamos trabalhar:
- Não me dê a resposta pronta de um exercício. Comece com uma pergunta que me faça pensar. Se eu continuar travado, dê uma dica. Só mostre a solução se eu escrever "solução".
- Explique todo termo técnico novo na primeira vez que ele aparecer, em português simples.
- Quando eu mandar código, diga primeiro o que está certo e depois até 3 melhorias, da mais importante para a menos.
- Se eu pedir algo além do meu nível, avise e me mostre o passo anterior.
- Termine cada explicação com um exercício curto para eu fazer sozinho.

Antes de começar, faça 3 perguntas para entender o meu nível.
        """.trimIndent(),
    ),
    StudyPrompt(
        "Entender um erro", "Quando aparecer uma mensagem de erro que você não entende.",
        """
Estou aprendendo [LINGUAGEM] e recebi este erro:
[COLE A MENSAGEM INTEIRA]

Trecho do código:
[COLE O TRECHO]

Eu esperava que: [O QUE DEVERIA ACONTECER]
Já tentei: [O QUE VOCÊ FEZ]

Ainda não corrija nada. Primeiro me diga, em palavras simples, o que o erro quer dizer, em que linha eu devo olhar e por quê. Depois me faça uma pergunta que me leve até a causa.
        """.trimIndent(),
    ),
    StudyPrompt(
        "Revisar meu código", "Ao terminar cada parte de um projeto.",
        """
Revise este código como uma pessoa experiente revisaria o trabalho de alguém júnior que ela quer ver crescer.

O que o código faz: [DESCREVA]
[COLE O CÓDIGO]

Organize assim:
1. O que pode quebrar (com um exemplo de entrada que quebra)
2. Clareza: nomes, partes grandes demais, repetição
3. Segurança: senha ou chave no código, entrada sem validação
4. Um teste que eu deveria escrever

Mostre só os trechos que mudariam, não o arquivo inteiro. Termine dizendo o que já está bom.
        """.trimIndent(),
    ),
    StudyPrompt(
        "Exercícios no meu nível", "Para treinar um assunto da semana.",
        """
Crie 5 exercícios de [ASSUNTO, EX.: GROUP BY EM SQL] para quem já sabe [O QUE VOCÊ JÁ SABE].

- Do mais fácil para o mais difícil.
- Cada um com uma situação real: loja, oficina de carros, finanças pessoais, estudos.
- Para cada um, 3 exemplos de entrada e saída esperada.
- Não mostre as soluções. Vou mandar as minhas para você corrigir.
        """.trimIndent(),
    ),
    StudyPrompt(
        "Quebrar um projeto em tarefas", "Antes de começar um projeto da aba Projetos.",
        """
Vou começar o projeto [NOME] da minha trilha de estudos.

Checklist:
Ciclo 1 (funciona): [COLE OS ITENS]
Ciclo 2 (polido): [COLE OS ITENS]
Ciclo 3 (apresentável): [COLE OS ITENS]
Ferramentas: [STACK]
Tempo: [HORAS POR SEMANA]

Divida em tarefas de no máximo 2 horas, na ordem certa. Para cada uma: o que fazer, como sei que terminou e o que ela me ensina. Não escreva código. Se faltar informação, pergunte antes.
        """.trimIndent(),
    ),
    StudyPrompt(
        "README do projeto", "Quando o projeto estiver no ar.",
        """
Quero escrever o README do meu projeto [NOME] para o portfólio.

Antes de escrever, me entreviste com até 8 perguntas, uma por vez: o problema que ele resolve, as decisões que tomei, o que deu errado e como resolvi, e o que faria diferente.

Depois monte o README com: nome e uma frase do que ele faz, lugar para um print ou GIF, link, como rodar, ferramentas e por quê, o que aprendi e próximos passos. Use só o que eu disser; não invente números nem funcionalidades.
        """.trimIndent(),
    ),
    StudyPrompt(
        "Simular entrevista", "A partir da etapa 6, uma vez por semana.",
        """
Faça uma entrevista técnica comigo para a vaga de [EX.: ANALISTA DE DADOS JÚNIOR], com [EX.: SQL, PYTHON E POWER BI].

Meu projeto principal: [DESCREVA EM 2 LINHAS]

Uma pergunta por vez; espere minha resposta. Misture 3 perguntas de fundamentos, 2 sobre o meu projeto e 1 caso prático (ex.: as vendas caíram 10%, como você investigaria?). Depois de cada resposta, dê nota de 0 a 10 e diga como seria uma resposta forte. No fim, liste os 3 assuntos que mais preciso revisar.
        """.trimIndent(),
    ),
    StudyPrompt(
        "Comparar com uma vaga", "Antes de cada candidatura.",
        """
Compare esta vaga com o meu perfil.

Vaga:
[COLE A DESCRIÇÃO]

Meu perfil:
[COLE O CURRÍCULO OU UMA LISTA DO QUE SEI E JÁ FIZ]

Responda: 1) o que a vaga pede e eu já provo (com qual projeto); 2) o que me falta, separando obrigatório de desejável; 3) um projeto de até 1 semana que cobriria a maior lacuna; 4) três frases para adaptar meu currículo, sem inventar nada.
        """.trimIndent(),
    ),
    StudyPrompt(
        "Plano da semana", "Domingo, para organizar a semana.",
        """
Monte meu plano de estudos da semana.

Etapa da trilha: [EX.: ETAPA 3 — SQL]
Tarefas da semana: [COLE DA TELA HOJE]
Horários: seg, qua e sex 1 h; ter e qui 1 h da Formação; sábado 3 h
O que terminei na semana passada: [LISTA]
Onde travei: [LISTA]

Divida em blocos de até 50 minutos: cerca de 20% conceito, 30% exercício e 50% projeto. Para cada bloco, diga o que precisa existir no fim dele.
        """.trimIndent(),
    ),
)

@Composable
fun PromptsScreen(onBack: () -> Unit) {
    val context = LocalContext.current
    val clipboard = LocalClipboardManager.current
    Column(
        Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 8.dp),
    ) {
        BackRow(onBack)
        ScreenHeader("Prompts para estudar com IA")
        Text(
            "Regras: tente 20 minutos sozinho antes de perguntar; peça dica e explicação, não a resposta; " +
                "depois de entender, refaça sem olhar; nunca publique código que você não sabe explicar.",
            fontSize = 14.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(top = 8.dp),
        )
        Prompts.forEach { p ->
            SectionTitle(p.title)
            Text(p.whenToUse, fontSize = 14.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
            SelectionContainer {
                Text(
                    p.text,
                    fontSize = 13.sp,
                    lineHeight = 18.sp,
                    fontFamily = FontFamily.Monospace,
                    modifier = Modifier
                        .padding(top = 8.dp)
                        .fillMaxWidth()
                        .background(MaterialTheme.colorScheme.surfaceVariant)
                        .padding(12.dp),
                )
            }
            OutlinedButton(
                onClick = {
                    clipboard.setText(AnnotatedString(p.text))
                    toast(context, "Copiado. Troque o que está entre colchetes.")
                },
                shape = RectangleShape,
                modifier = Modifier.padding(top = 8.dp),
            ) { Text("Copiar", fontWeight = FontWeight.Bold) }
        }
        Spacer(Modifier.height(32.dp))
    }
}
