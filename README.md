# Meus Estudos — app Android para organizar estudos e certificações

App nativo para Android que organiza um plano de estudos de **IA, dados e TI**: mostra o próximo curso, lembra a hora de estudar, cronometra as sessões, guarda os certificados e exporta as horas estudadas para análise no Excel ou no Power BI.

Feito por **Tiago** ([@TiBelleck](https://github.com/TiBelleck)) como projeto de portfólio, durante a transição de carreira para a área de dados e automação com IA.

![Android](https://img.shields.io/badge/Android-8.0%2B-3DDC84?logo=android&logoColor=white)
![Kotlin](https://img.shields.io/badge/Kotlin-2.0-7F52FF?logo=kotlin&logoColor=white)
![Jetpack Compose](https://img.shields.io/badge/Jetpack%20Compose-Material%203-4285F4?logo=jetpackcompose&logoColor=white)

---

## O que o app faz

| Tela | Funções |
| --- | --- |
| **Hoje** | Dia e plano do dia, próximo curso com botão para abrir o site, horas estudadas na semana contra a meta |
| **Cursos** | 26 cursos em 4 fases, com checklist, duração, idioma e tipo de certificado |
| **Curso** | Anotações próprias, anexo do certificado (foto ou PDF), link de verificação, compartilhar |
| **Estudar** | Cronômetro que continua contando com o app fechado, lançamento manual de minutos, histórico |
| **Progresso** | Percentual do plano, progresso por fase, horas das últimas 6 semanas, exportação em CSV |
| **Ajustes** | Lembretes por notificação (seg, qua, sex e sáb), horários e meta semanal |

Os dados ficam só no celular. O app não usa internet, exceto para abrir o site de cada curso.

## Tecnologias

- **Kotlin** e **Jetpack Compose** com Material 3, a forma atual de criar telas no Android
- **Room** (SQLite): banco de dados local, com consultas SQL para cursos e sessões de estudo
- **WorkManager**: agenda os lembretes, que continuam funcionando depois de reiniciar o celular
- **Navigation Compose** e **ViewModel** com `StateFlow`, numa arquitetura simples de camadas (dados → ViewModel → telas)
- **GitHub Actions**: compila o APK automaticamente a cada envio de código

## Como instalar no celular

1. Abra a aba **[Releases](../../releases)** deste repositório e baixe o arquivo `MeusEstudos.apk`.
2. No Android, abra o arquivo. Se o celular pedir, autorize a **instalação de apps desconhecidos** para o navegador ou o gerenciador de arquivos.
3. Abra o app **Meus Estudos** e, em **Ajustes**, ative os lembretes.

> Enquanto ainda não houver release, o APK de cada build fica em **Actions** → último build → **Artifacts**.

## Como compilar

Requisitos: Android Studio (Koala ou mais novo) ou JDK 17.

```bash
git clone https://github.com/TiBelleck/Meus-Estudos-App.git
cd Meus-Estudos-App
./gradlew assembleDebug
# APK em app/build/outputs/apk/debug/app-debug.apk
```

A cada envio para a branch `main`, o GitHub Actions compila o app e publica o APK na release da versão definida em `versionName` (`app/build.gradle.kts`). Para lançar uma versão nova, aumente `versionCode` e `versionName`.

## Estrutura do código

```
app/src/main/java/io/github/tibelleck/meusestudos/
├── MainActivity.kt
├── data/            # Room: entidades, DAO, banco, lista de cursos (Seed) e preferências
├── notify/          # Lembretes: canal de notificação e WorkManager
├── ui/
│   ├── AppViewModel.kt
│   ├── MeusEstudosApp.kt   # navegação e barra de abas
│   ├── screens/            # Hoje, Cursos, Curso, Estudar, Progresso, Ajustes
│   └── theme/
└── util/            # datas, semana, formatação
```

## Dados para análise

Em **Progresso → Exportar planilha**, o app gera `meus-estudos-sessoes.csv`, separado por ponto e vírgula:

| coluna | exemplo |
| --- | --- |
| data | 2026-12-02 |
| dia_semana | quarta-feira |
| hora_inicio | 20:05 |
| curso | Claude 101 |
| organizacao | Anthropic |
| fase | 1 |
| minutos | 55 |

Esse arquivo serve de base para um painel no Power BI sobre a rotina de estudos (horas por semana, por fase, por dia da semana).

## Próximos passos

- [ ] Prints das telas neste README
- [ ] Widget na tela inicial com o próximo curso
- [ ] Painel de horas no Power BI a partir do CSV
- [ ] Backup e restauração dos dados

## Sobre os cursos

O app guarda apenas o **nome, o link e as informações públicas** de cada curso. O conteúdo das aulas pertence a cada plataforma (Anthropic, Google, Fundação Bradesco, Enap, Cisco, IBM, Microsoft, MIT e outras) e é acessado no site delas, onde o certificado é emitido.

## Licença

[MIT](LICENSE)
