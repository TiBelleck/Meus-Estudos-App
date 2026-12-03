# Meus Estudos — app Android para uma trilha de estudos em dados e IA

App nativo para Android que guia uma transição de carreira para **análise de dados e automação com IA**, semana a semana: mostra a tarefa do dia, lembra a hora de estudar, cronometra as sessões, acompanha cursos, certificados e projetos de portfólio, e exporta as horas estudadas para análise no Power BI.

Feito por **Tiago** ([@TiBelleck](https://github.com/TiBelleck)) como projeto de portfólio.

![Android](https://img.shields.io/badge/Android-8.0%2B-3DDC84?logo=android&logoColor=white)
![Kotlin](https://img.shields.io/badge/Kotlin-2.0-7F52FF?logo=kotlin&logoColor=white)
![Jetpack Compose](https://img.shields.io/badge/Jetpack%20Compose-Material%203-4285F4?logo=jetpackcompose&logoColor=white)

---

## Baixar e instalar

1. No celular, abra **[MeusEstudos.apk (versão mais recente)](https://github.com/TiBelleck/Meus-Estudos-App/releases/latest/download/MeusEstudos.apk)** no Chrome.
2. Toque no arquivo baixado. Se o Android pedir, autorize a **instalação de apps desconhecidos** para o Chrome.
3. Se o Play Protect avisar que não conhece o app, toque em **Mais detalhes → Instalar mesmo assim** (o app não vem da Play Store).
4. Abra o app, vá em **Ajustes** (engrenagem) e ative os lembretes.

**Atualizar:** baixe o APK novo pelo mesmo link e instale por cima. O progresso continua.

> Quem instalou a versão 1.0.0 precisa desinstalá-la uma única vez antes de instalar a 2.0, porque a 2.0 passou a usar uma chave de assinatura fixa.

## O que o app faz

| Tela | Funções |
| --- | --- |
| **Hoje** | Dia e rotina do dia, semana e etapa do cronograma, próxima tarefa (com aviso de atraso), tarefas da semana, horas contra a meta, aviso da revisão do mês |
| **Trilha** | Cronograma em 10 etapas e 49 semanas, com datas reais; 36 cursos por etapa; **Biblioteca** com aulas grátis, livros abertos, bases de dados, ferramentas e como entrar em cada site |
| **Estudar** | Cronômetro por curso ou projeto, que continua contando com o app fechado; lançamento manual; histórico |
| **Projetos** | 10 projetos de portfólio com checklist em 3 ciclos (funciona, polido, apresentável), links e anotações |
| **Progresso** | Percentual do cronograma, por etapa, horas das últimas 8 semanas, revisão do mês, prompts para estudar com IA, planilha CSV e cópia de segurança |
| **Ajustes** | Lembretes (seg a sáb), horários, meta semanal e data de início do cronograma |

O cronograma inteiro está em **[docs/CRONOGRAMA.md](docs/CRONOGRAMA.md)**.

Os dados ficam só no celular. O app não usa internet, exceto para abrir os sites dos cursos.

## Tecnologias

- **Kotlin** e **Jetpack Compose** com Material 3
- **Room** (SQLite): cursos, tarefas, projetos, checklist, sessões e revisões, com consultas SQL
- **WorkManager**: lembretes que continuam funcionando depois de reiniciar o celular
- **Navigation Compose** e **ViewModel** com `StateFlow` (dados → ViewModel → telas)
- **GitHub Actions**: compila e publica o APK sozinho a cada atualização

## Dados para análise

Em **Progresso → Exportar planilha**, o app gera `meus-estudos-sessoes.csv`, separado por ponto e vírgula:

| coluna | exemplo |
| --- | --- |
| data | 2026-12-09 |
| dia_semana | quarta-feira |
| hora_inicio | 20:05 |
| tipo | curso |
| assunto | SQLBolt |
| organizacao | SQLBolt |
| etapa | 3 |
| minutos | 55 |

É a base do projeto *Painel das suas horas de estudo* (Power BI), que está na própria trilha.

## Como compilar

Requisitos: Android Studio (Koala ou mais novo) ou JDK 17.

```bash
git clone https://github.com/TiBelleck/Meus-Estudos-App.git
cd Meus-Estudos-App
./gradlew assembleRelease
# APK em app/build/outputs/apk/release/app-release.apk
```

## Estrutura do código

```
app/src/main/java/io/github/tibelleck/meusestudos/
├── data/
│   ├── Seed.kt        # o plano: etapas, cursos, tarefas por semana, projetos
│   ├── SeedSync.kt    # leva o plano ao banco sem perder o progresso
│   ├── Entities.kt    # tabelas do Room
│   ├── StudyDao.kt    # consultas SQL
│   ├── Migrations.kt  # migrações do banco para versões futuras
│   ├── Backup.kt      # cópia de segurança em JSON
│   └── Prefs.kt       # preferências (lembretes, meta, data de início)
├── notify/            # lembretes
├── ui/                # navegação, ViewModel e telas
└── util/              # datas, semanas do cronograma, rotina do dia
```

## Atualizações futuras

As regras para mudar o plano ou o banco sem perder o progresso de ninguém estão em **[docs/ATUALIZACOES.md](docs/ATUALIZACOES.md)**.

## Próximos passos

- [ ] Prints das telas neste README
- [ ] Widget na tela inicial com a tarefa do dia
- [ ] Painel de horas no Power BI a partir do CSV

## Sobre os cursos

O app guarda apenas o **nome, o link e as informações públicas** de cada curso. O conteúdo das aulas pertence a cada plataforma e é acessado no site delas, onde o certificado é emitido. O cronograma foi montado com base em guias públicos de carreira em tecnologia e na experiência do autor; os textos do app são próprios.
