package io.github.tibelleck.meusestudos.data

/**
 * O plano inteiro: etapas, cursos, tarefas semana a semana e projetos.
 *
 * Para mudar o plano numa atualização, edite só este arquivo:
 * - pode mudar textos, links, semanas e a ordem à vontade;
 * - pode acrescentar itens com id novo;
 * - NUNCA reaproveite ou troque o id de um item que já existe.
 * A sincronização (SeedSync) leva as mudanças para o celular sem perder o progresso.
 *
 * Rotina-base: 8 h por semana (seg, qua, sex: trilha; ter e qui: Formação em Análise de Dados;
 * sábado: 3 h de projeto). Proporção: 20% conceito, 30% exercício, 50% projeto.
 */
object Seed {

    // =====================================================================
    // Etapas
    // =====================================================================
    val stages = listOf(
        Stage(0, "Preparação", "Ambiente instalado, IA configurada como tutora e horários na agenda.", 1, 1),
        Stage(1, "Lógica com Python e Git", "Escrever programas pequenos sozinho e guardar tudo no GitHub.", 2, 6),
        Stage(2, "Como a web funciona", "Entender HTTP e publicar sua página pessoal.", 7, 8),
        Stage(3, "SQL", "A habilidade mais pedida em vaga de dados.", 9, 12),
        Stage(4, "Python para dados", "pandas, gráficos e a primeira análise de verdade.", 13, 16),
        Stage(5, "Estatística e BI", "Power BI, indicadores e painéis que alguém de fora entende.", 17, 20),
        Stage(6, "Portfólio e primeiras candidaturas", "Projetos apresentáveis, currículo e as primeiras vagas.", 21, 23),
        Stage(7, "Automação e IA na prática", "Claude Code, n8n e projetos que trabalham sozinhos.", 24, 29),
        Stage(8, "Projeto de entrevista", "Um projeto avançado e candidaturas toda semana.", 30, 37),
        Stage(9, "Segundo roteiro: IA aplicada", "RAG, avaliação e IA nos seus projetos.", 38, 49),
        Stage(10, "Complementares (opcional)", "Cursos extras para quando sobrar tempo ou a vaga pedir.", 0, 0),
    )

    fun stage(n: Int): Stage = stages.firstOrNull { it.number == n } ?: stages.first()

    // =====================================================================
    // Cursos
    // =====================================================================
    private var coursePos = 0
    private fun c(
        id: String, stage: Int, name: String, org: String, url: String,
        duration: String, language: String, certificate: String, optional: Boolean = false,
    ) = Course(id, stage, coursePos++, name, org, url, duration, language, certificate, optional)

    val courses: List<Course> = listOf(
        c("alexlage", 0, "Formação em Análise de Dados", "Alex Lage School", "", "Durante toda a trilha", "Português", "Da escola"),
        c("claude101", 0, "Claude 101", "Anthropic", "https://anthropic.skilljar.com", "Poucas horas", "Inglês", "Grátis"),

        c("python", 1, "Python 3 — Mundos 1 a 3", "Curso em Vídeo", "https://www.cursoemvideo.com", "Cerca de 40 h por mundo", "Português", "Pago à parte"),
        c("learngit", 1, "Learn Git Branching", "Comunidade", "https://learngitbranching.js.org/?locale=pt_BR", "Por níveis", "Português", "Sem certificado"),
        c("exercism", 1, "Trilha de Python", "Exercism", "https://exercism.org/tracks/python", "Contínuo", "Inglês", "Sem certificado"),
        c("googlegenai", 1, "Introduction to Generative AI", "Google", "https://www.skills.google", "45 min", "Inglês com legenda", "Selo grátis"),

        c("sqlbolt", 3, "SQLBolt", "SQLBolt", "https://sqlbolt.com", "Cerca de 6 h", "Inglês", "Sem certificado"),
        c("sql", 3, "Trilha de Banco de Dados (SQL)", "Fundação Bradesco", "https://www.ev.org.br/trilhas-de-conhecimento/banco-de-dados", "Varia", "Português", "Grátis"),
        c("kagglesql", 3, "Intro to SQL", "Kaggle Learn", "https://www.kaggle.com/learn/intro-to-sql", "Cerca de 3 h", "Inglês", "Grátis"),

        c("kagglepython", 4, "Python", "Kaggle Learn", "https://www.kaggle.com/learn/python", "Cerca de 5 h", "Inglês", "Grátis"),
        c("kagglepandas", 4, "Pandas", "Kaggle Learn", "https://www.kaggle.com/learn/pandas", "Cerca de 4 h", "Inglês", "Grátis"),
        c("kaggleviz", 4, "Data Visualization", "Kaggle Learn", "https://www.kaggle.com/learn/data-visualization", "Cerca de 4 h", "Inglês", "Grátis"),
        c("excel", 4, "Excel na Prática", "Fundação Bradesco", "https://www.ev.org.br", "16 h", "Português", "Grátis"),

        c("powerbienap", 5, "Aplicação do Power BI para Aprimoramento da Gestão", "Enap", "https://www.escolavirtual.gov.br/curso/840", "25 h", "Português", "Grátis"),
        c("pbims", 5, "Trilhas de Power BI", "Microsoft Learn", "https://learn.microsoft.com/pt-br/training/powerplatform/power-bi", "Por módulos", "Português", "Conquistas Microsoft"),

        c("cc101", 7, "Claude Code 101", "Anthropic", "https://anthropic.skilljar.com", "Cerca de 2 h", "Inglês", "Grátis"),
        c("ccaction", 7, "Claude Code in Action", "Anthropic", "https://anthropic.skilljar.com", "Algumas horas", "Inglês", "Grátis"),
        c("mcpintro", 7, "Introduction to Model Context Protocol", "Anthropic", "https://anthropic.skilljar.com", "Algumas horas", "Inglês", "Grátis"),
        c("n8n", 7, "Introduction to Workflow Automation with n8n", "DataCamp", "https://www.datacamp.com/pt/courses/introduction-to-workflow-automation-with-n8n", "3 h", "Inglês", "Grátis"),
        c("ibm", 7, "Artificial Intelligence Fundamentals", "IBM SkillsBuild", "https://skillsbuild.org", "Cerca de 10 h", "Tem português", "Selo grátis"),
        c("ciscoia", 7, "Introdução à IA Moderna", "Cisco", "https://www.netacad.com", "Curto", "Português", "Grátis"),

        c("awsprompt", 9, "Foundations of Prompt Engineering", "AWS", "https://skillbuilder.aws", "Curto", "Inglês", "Grátis"),
        c("kaggleml", 9, "Intro to Machine Learning", "Kaggle Learn", "https://www.kaggle.com/learn/intro-to-machine-learning", "Cerca de 3 h", "Inglês", "Grátis"),

        c("ciscocyber", 10, "Introdução à Cibersegurança", "Cisco", "https://www.netacad.com", "6 h", "Português", "Grátis", true),
        c("mscareer", 10, "Career Essentials in Generative AI", "Microsoft e LinkedIn", "https://opportunity.linkedin.com/skills-for-jobs", "Algumas horas", "Inglês", "Aparece no LinkedIn", true),
        c("html", 10, "HTML5 e CSS3 — Módulo 1", "Curso em Vídeo", "https://www.cursoemvideo.com", "40 h", "Português", "Pago à parte", true),
        c("ux", 10, "UX: Como Melhorar a Experiência do Usuário no Serviço Público Digital", "Enap", "https://www.escolavirtual.gov.br/curso/537", "25 h", "Português", "Grátis", true),
        c("sebrae", 10, "Marketing digital para sua empresa: primeiros passos", "Sebrae", "https://loja.sebrae.com.br", "6 a 9 h", "Português", "Grátis", true),
        c("salesforce", 10, "Trilhas de IA (Agentforce)", "Salesforce", "https://trailhead.salesforce.com", "Varia", "Inglês", "Selos grátis", true),
        c("mit1", 10, "IA 101: o primeiro passo (RES.6-013)", "MIT", "https://ocw.mit.edu", "—", "Inglês", "Sem certificado", true),
        c("mit2", 10, "Modelos fundacionais e IA generativa (6.S087)", "MIT", "https://ocw.mit.edu", "—", "Inglês", "Sem certificado", true),
        c("mit3", 10, "Introdução ao aprendizado de máquina (6.036)", "MIT", "https://ocw.mit.edu", "—", "Inglês", "Sem certificado", true),
        c("mit4", 10, "Introdução a algoritmos (6.006)", "MIT", "https://ocw.mit.edu", "—", "Inglês", "Sem certificado", true),
        c("mit5", 10, "Inteligência artificial (6.034)", "MIT", "https://ocw.mit.edu", "—", "Inglês", "Sem certificado", true),
        c("mit6", 10, "Introdução ao aprendizado profundo (6.S191)", "MIT", "http://introtodeeplearning.com", "—", "Inglês", "Sem certificado", true),
        c("mit7", 10, "Como usar IA em (quase) tudo (MAS.S60)", "MIT", "https://ocw.mit.edu", "—", "Inglês", "Sem certificado", true),
    )

    // =====================================================================
    // Projetos (checklist em 3 ciclos: funciona, polido, apresentável)
    // =====================================================================
    private val projectDefs = listOf(
        P("p_gastos", 1, "Controle de gastos no terminal", "Iniciante", "6 a 10 h", "Python, arquivo CSV, Git",
            "Programa de terminal que registra gastos (data, categoria e valor) num arquivo CSV e mostra o total do mês por categoria.",
            "Funções, arquivos, listas e dicionários, validação do que o usuário digita.",
            "No README, mostre um exemplo de uso copiado do terminal e diga o que faria numa versão 2.",
            listOf("Registrar um gasto com data, categoria e valor", "Salvar e ler os gastos num arquivo CSV", "Mostrar o total do mês por categoria"),
            listOf("Recusar valor inválido sem o programa quebrar", "Filtrar por mês", "Guardar valores em centavos (número inteiro)"),
            listOf("README com exemplo de uso e como rodar", "Repositório público com commits pequenos", "Responder 5 perguntas dos seus gastos em SQL (SQLite)")),
        P("p_pagina", 2, "Página pessoal", "Iniciante", "8 a 12 h", "HTML, CSS, GitHub Pages",
            "Seu site: quem você é, o que estuda e os seus projetos. Cada projeto novo ganha um cartão aqui.",
            "Estrutura de página, layout para celular, publicação de site.",
            "Coloque o link no topo do currículo, no LinkedIn e no perfil do GitHub.",
            listOf("Seções Sobre, Projetos e Contato", "Publicada no GitHub Pages", "Links para GitHub e LinkedIn"),
            listOf("Fica boa no celular", "Nota 90 ou mais de acessibilidade no Lighthouse (Chrome, F12)", "Um cartão por projeto, com print e link"),
            listOf("Texto Sobre curto e revisado", "Atualizada a cada projeto novo")),
        P("p_analise", 4, "Análise de dados públicos", "Iniciante", "15 a 20 h", "SQL, Python (pandas), gráficos",
            "Escolha uma base pública brasileira (Base dos Dados ou dados.gov.br) e responda 5 perguntas com consultas e gráficos.",
            "Fazer boas perguntas, limpar dados, agrupar, visualizar e concluir.",
            "Termine com uma recomendação clara. É isso que separa uma análise de uma tabela de números.",
            listOf("Escolher a base e escrever as 5 perguntas", "Carregar os dados e conferir nulos e tipos", "Responder as perguntas com SQL ou pandas"),
            listOf("Um gráfico por pergunta, com título que diz a conclusão", "Anotar cada decisão de limpeza", "Conferir números estranhos antes de concluir"),
            listOf("Relatório de uma página com recomendação no fim", "Notebook organizado no GitHub, com README", "Post no LinkedIn contando uma descoberta")),
        P("p_painel_estudos", 5, "Painel das suas horas de estudo", "Iniciante", "6 a 10 h", "Power BI, planilha exportada deste app",
            "Exporte a planilha do app (Progresso → Exportar planilha) e monte um painel com horas por semana, por etapa e por dia da semana.",
            "Importar dados, medidas simples, gráficos e filtros no Power BI.",
            "Liga dois projetos seus: o app que você usa e a análise dos dados dele.",
            listOf("Importar a planilha no Power BI", "Gráfico de horas por semana", "Total de horas e média semanal"),
            listOf("Filtro por período", "Horas por dia da semana e por curso", "Títulos e cores limpos"),
            listOf("Print do painel no README do Meus Estudos", "Um parágrafo dizendo o que o painel mostrou")),
        P("p_painel_vendas", 5, "Painel de vendas", "Intermediário", "15 a 20 h", "Power BI ou Looker Studio, base de varejo do Kaggle",
            "Com uma base de vendas pública, monte um painel com faturamento, ticket médio e clientes que voltam a comprar.",
            "Indicadores (KPIs), modelagem simples, filtros e contar uma história com dados.",
            "Ponha no topo do painel as 3 conclusões principais, escritas em frases.",
            listOf("Escolher a base e entender as colunas", "Faturamento por mês", "Ticket médio"),
            listOf("Filtros por período e região", "Taxa de clientes que voltam", "Layout que alguém de fora entende sozinho"),
            listOf("Texto curto explicando o painel", "Prints e link público, se houver", "README com as perguntas que o painel responde")),
        P("p_meus_estudos", 6, "Meus Estudos (este app)", "Intermediário", "Cerca de 6 h", "Kotlin, Jetpack Compose, Room, GitHub Actions",
            "O app que você usa para estudar. Já está no GitHub; falta deixar apresentável.",
            "Ler o código de um app de verdade, versões e publicação.",
            "No post, conte que você usa o app todo dia e mostre o painel das suas horas.",
            listOf("App instalado e em uso"),
            listOf("Prints das telas no README", "Saber explicar como o app guarda os dados"),
            listOf("Post no LinkedIn com prints", "Repositório fixado no perfil do GitHub")),
        P("p_jarvis", 7, "Jarvis pessoal", "Intermediário", "6 a 10 h", "Claude Code, Markdown, Obsidian (opcional)",
            "Uma pasta de notas em Markdown que o Claude Code lê e atualiza: resumo do dia, registros por área e memória entre conversas.",
            "Instruções para agentes (CLAUDE.md), skills, hooks e organização de informação.",
            "Nunca publique a pasta com seus dados. Mostre a estrutura com um exemplo inventado.",
            listOf("Instalar o Claude Code e criar a pasta", "Montar a estrutura com o prompt de setup do guia Jarvis", "Testar o bom dia e um registro"),
            listOf("Áreas: Kavak, Estudos, Finanças e Tudo Útil", "Proteção contra comandos perigosos funcionando", "Revisão da semana feita pelo assistente"),
            listOf("Repositório de exemplo, sem dados reais, com README", "Post contando como você usa")),
        P("p_monitor", 7, "Monitor de preços do Tudo Útil", "Intermediário", "15 a 25 h", "Python, agendamento no GitHub Actions, SQLite",
            "Acompanha o preço dos produtos que você divulga e avisa quando cai. Vira conteúdo para o Tudo Útil.",
            "Coleta de dados, agendamento, histórico e alertas.",
            "Mostre o gráfico real de um produto ao longo de semanas.",
            listOf("Lista de produtos num arquivo", "Coletar o preço em horário agendado", "Guardar o histórico"),
            listOf("Usar a API oficial ou respeitar os termos e o robots.txt do site", "Aviso abaixo do preço-alvo", "Perceber quando a coleta quebrou"),
            listOf("Gráfico do histórico de preços", "README com o porquê e como rodar", "Nenhuma senha ou chave no repositório")),
        P("p_pipeline", 8, "Pipeline diário de cotações", "Avançado", "30 a 45 h", "Python, SQL, DuckDB ou SQLite, GitHub Actions, Power BI",
            "Todo dia, coleta cotações de moedas de uma API pública, grava num banco, transforma e alimenta um painel. É o projeto para abrir na entrevista.",
            "Engenharia de dados básica: coleta, armazenamento, transformação, automação e qualidade.",
            "Escreva no README cada decisão que você tomou e o que faria com mais tempo.",
            listOf("Coletar as cotações do dia numa API pública", "Gravar no banco sem duplicar o mesmo dia", "Rodar sozinho todo dia"),
            listOf("Tabela tratada com variação diária e média móvel", "Aviso quando a coleta falha", "Testes nas funções de transformação"),
            listOf("Painel com a evolução das moedas", "README com desenho do fluxo e as decisões", "Explicar o projeto em 2 minutos")),
        P("p_rag", 9, "Chat com documentos (RAG)", "Intermediário", "30 a 45 h", "Python, API de um modelo de IA, busca vetorial",
            "Perguntas sobre um conjunto de PDFs públicos, com resposta que mostra o trecho e a página de onde veio.",
            "Embeddings, busca, citação da fonte, avaliação de qualidade e custo por resposta.",
            "Uma tabela com a taxa de acerto antes e depois de cada melhoria vale mais que qualquer tela bonita.",
            listOf("Ler os PDFs e dividir em trechos", "Buscar os trechos mais parecidos com a pergunta", "Responder citando trecho e página"),
            listOf("Dizer 'não encontrei' quando não houver trecho", "Teste com 20 perguntas e resposta esperada", "Chave da API fora do código (.env)"),
            listOf("README com taxa de acerto e custo por pergunta", "Vídeo curto de demonstração")),
    )

    private class P(
        val id: String, val stage: Int, val title: String, val level: String, val hours: String,
        val stack: String, val description: String, val learns: String, val tip: String,
        val c1: List<String>, val c2: List<String>, val c3: List<String>,
    )

    val projects: List<Project> = projectDefs.mapIndexed { i, p ->
        Project(p.id, i, p.stage, p.title, p.level, p.hours, p.stack, p.description, p.learns, p.tip)
    }

    val items: List<ProjectItem> = projectDefs.flatMap { p ->
        listOf(p.c1, p.c2, p.c3).flatMapIndexed { ci, list ->
            list.mapIndexed { i, text -> ProjectItem("${p.id}_${ci + 1}_${i + 1}", p.id, ci + 1, i, text) }
        }
    }

    // =====================================================================
    // Cronograma semana a semana
    // =====================================================================
    private var stepPos = 0
    private fun s(
        id: String, stage: Int, week: Int, kind: String, title: String, detail: String = "",
        url: String = "", course: String? = null, project: String? = null,
    ) = Step(id, stage, stepPos++, week, kind, title, detail, url, course, project)

    private const val T = Kind.TAREFA
    private const val C = Kind.CURSO
    private const val PJ = Kind.PROJETO
    private const val M = Kind.MARCO
    private const val R = Kind.REVISAO

    private const val REVIEW_DETAIL =
        "Abra Progresso → Revisão do mês e responda: quais marcos bati, o que publiquei, onde travei e o que vou ajustar."

    val steps: List<Step> = listOf(
        // ---------- Etapa 0 · Preparação ----------
        s("e0_instalar", 0, 1, T, "Instalar VS Code, Python e Git",
            "Rode um print('olá, mundo') no VS Code. No Windows, marque a opção 'Add Python to PATH' ao instalar.",
            "https://code.visualstudio.com"),
        s("e0_tutor", 0, 1, T, "Configurar a IA como tutora",
            "Crie um projeto 'Estudos' no Claude e cole o prompt Tutor (Progresso → Prompts). Use essa conversa para todas as dúvidas."),
        s("e0_agenda", 0, 1, T, "Colocar os horários de estudo na agenda",
            "Seg, qua e sex: 1 h de trilha. Ter e qui: 1 h da Formação. Sábado: 3 h de projeto. Ative os lembretes em Ajustes."),
        s("e0_comunidade", 0, 1, T, "Entrar numa comunidade de quem está começando",
            "Um grupo de estudo, servidor no Discord ou meetup. Rede segura a motivação e abre vaga."),
        s("e0_claude101", 0, 1, C, "Fazer o Claude 101", "Curso curto da Anthropic, com certificado grátis.", course = "claude101"),

        // ---------- Etapa 1 · Lógica com Python e Git ----------
        s("e1_variaveis", 1, 2, T, "Python: variáveis, tipos e entrada de dados",
            "Curso em Vídeo, Mundo 1. Digite cada exemplo no VS Code; não só assista.", course = "python"),
        s("e1_git1", 1, 2, T, "Learn Git Branching: primeiros níveis",
            "Commit, branch e merge de forma visual.", course = "learngit"),
        s("e1_repo", 1, 2, T, "Criar o repositório 'estudos-python' e fazer o primeiro commit",
            "A partir daqui, pelo menos um commit por dia de estudo.", "https://github.com/new"),
        s("e1_condicoes", 1, 3, T, "Python: condições (if, elif, else)",
            "Semana de Natal: se não der a meta inteira, faça pelo menos 2 h.", course = "python"),
        s("e1_ex10", 1, 3, T, "10 exercícios de lógica no Exercism",
            "Antes de pedir ajuda, tente 20 minutos sozinho. Cada solução vai para o GitHub.", course = "exercism"),
        s("e1_lacos", 1, 4, T, "Python: laços (for e while)",
            "Semana de Ano-Novo: meta reduzida, mas não pare.", course = "python"),
        s("e1_rev_dez", 1, 4, R, "Revisão do mês: dezembro", REVIEW_DETAIL),
        s("e1_git2", 1, 5, T, "Git: branch e pull request no seu próprio repositório",
            "Abra um PR para cada exercício novo e faça o merge você mesmo.", course = "learngit"),
        s("e1_listas", 1, 5, T, "Python: listas, dicionários e funções",
            "Fim do Mundo 1 e começo dos Mundos 2 e 3 do Curso em Vídeo.", course = "python"),
        s("e1_ex20", 1, 5, T, "Mais 10 exercícios no Exercism (20 no total)", course = "exercism"),
        s("e1_googlegenai", 1, 6, C, "Fazer o Introduction to Generative AI", "Curso de 45 minutos do Google.", course = "googlegenai"),
        s("e1_gastos", 1, 6, PJ, "Projeto: controle de gastos no terminal (ciclos 1 e 2)",
            "Use o sábado inteiro. Abra a tela do projeto e siga o checklist.", project = "p_gastos"),
        s("e1_ex30", 1, 6, T, "Mais 10 exercícios (30 no total)", course = "exercism"),
        s("e1_m1", 1, 6, M, "Marco: resolvo um exercício simples sem olhar a solução"),
        s("e1_m2", 1, 6, M, "Marco: tenho commits no GitHub em 4 semanas seguidas"),
        s("e1_m3", 1, 6, M, "Marco: leio uma mensagem de erro e acho a linha do problema"),

        // ---------- Etapa 2 · Como a web funciona ----------
        s("e2_http", 2, 7, T, "Como a web funciona: cliente, servidor, DNS, HTTP e JSON",
            "Leia no MDN (em português) e explique para a IA tutora com as suas palavras.",
            "https://developer.mozilla.org/pt-BR/"),
        s("e2_devtools", 2, 7, T, "Olhar as requisições de um site no DevTools",
            "No Chrome do computador, aperte F12 e abra a aba Network. Ache um código 200 e um 404 e anote o que significam."),
        s("e2_htmlcss", 2, 7, T, "HTML e CSS básicos para a sua página",
            "Estrutura, títulos, links, imagens e layout simples.", "https://developer.mozilla.org/pt-BR/"),
        s("e2_rev_jan", 2, 8, R, "Revisão do mês: janeiro", REVIEW_DETAIL),
        s("e2_pagina", 2, 8, PJ, "Projeto: página pessoal no GitHub Pages", project = "p_pagina"),
        s("e2_linkedin", 2, 8, T, "Pôr o link da página no LinkedIn e no perfil do GitHub"),
        s("e2_m1", 2, 8, M, "Marco: explico o que é uma requisição HTTP e o que significa um 404"),

        // ---------- Etapa 3 · SQL ----------
        s("e3_sqlbolt1", 3, 9, T, "SQLBolt: SELECT, WHERE e ORDER BY", course = "sqlbolt"),
        s("e3_sqlite", 3, 9, T, "Instalar o DB Browser for SQLite",
            "Programa grátis para abrir e consultar bancos SQLite no computador.", "https://sqlitebrowser.org"),
        s("e3_sqlbolt2", 3, 10, T, "SQLBolt: JOIN e agregações (GROUP BY)", course = "sqlbolt"),
        s("e3_bradesco", 3, 10, T, "Começar a Trilha de Banco de Dados (Fundação Bradesco)",
            "Prazo de 60 dias por curso na Fundação Bradesco.", course = "sql"),
        s("e3_gastos_sql", 3, 11, T, "As 5 perguntas dos seus gastos em SQL",
            "Importe o CSV do controle de gastos no SQLite. Onde gastei mais? Qual mês foi pior? Guarde as consultas no GitHub.",
            project = "p_gastos"),
        s("e3_kagglesql", 3, 11, C, "Fazer o Intro to SQL (Kaggle)", course = "kagglesql"),
        s("e3_sqlbolt", 3, 12, C, "Terminar o SQLBolt", course = "sqlbolt"),
        s("e3_sql", 3, 12, C, "Concluir a trilha de SQL (Bradesco) e baixar o certificado", course = "sql"),
        s("e3_rev_fev", 3, 12, R, "Revisão do mês: fevereiro", REVIEW_DETAIL),
        s("e3_m1", 3, 12, M, "Marco: escrevo uma consulta com JOIN e GROUP BY sem consultar"),

        // ---------- Etapa 4 · Python para dados ----------
        s("e4_colab", 4, 13, T, "Abrir o Google Colab ou instalar o Jupyter",
            "O Colab roda no navegador, sem instalar nada.", "https://colab.research.google.com"),
        s("e4_kagglepython", 4, 13, C, "Fazer o Python do Kaggle (revisão rápida)", course = "kagglepython"),
        s("e4_pandas", 4, 14, C, "Fazer o Pandas do Kaggle", course = "kagglepandas"),
        s("e4_viz", 4, 15, C, "Fazer o Data Visualization do Kaggle", course = "kaggleviz"),
        s("e4_excel", 4, 15, C, "Fazer o Excel na Prática (Bradesco)",
            "Faça aos poucos, junto com o resto da etapa.", course = "excel"),
        s("e4_analise1", 4, 16, PJ, "Projeto: análise de dados públicos (ciclo 1)",
            "Base dos Dados: basedosdados.org", project = "p_analise"),
        s("e4_python", 4, 16, C, "Concluir o Python do Curso em Vídeo", "Se faltar só o certificado pago, pode marcar.", course = "python"),
        s("e4_rev_mar", 4, 16, R, "Revisão do mês: março", REVIEW_DETAIL),
        s("e4_m1", 4, 16, M, "Marco: limpo uma base suja com pandas e explico cada decisão"),

        // ---------- Etapa 5 · Estatística e BI ----------
        s("e5_estat", 5, 17, T, "Estatística básica: média, mediana, dispersão e correlação",
            "Junte com as aulas da Formação. Correlação não é causa.",
            "https://pt.khanacademy.org/math/statistics-probability"),
        s("e5_enap1", 5, 17, T, "Começar o curso de Power BI da Enap", course = "powerbienap"),
        s("e5_msl", 5, 18, C, "Trilhas de Power BI (Microsoft Learn)", course = "pbims"),
        s("e5_painel_estudos", 5, 18, PJ, "Projeto: painel das suas horas de estudo", project = "p_painel_estudos"),
        s("e5_analise23", 5, 19, PJ, "Projeto: análise de dados públicos (ciclos 2 e 3)", project = "p_analise"),
        s("e5_enap", 5, 19, C, "Concluir o Power BI da Enap e baixar o certificado", course = "powerbienap"),
        s("e5_vendas", 5, 20, PJ, "Projeto: painel de vendas (ciclos 1 e 2)", project = "p_painel_vendas"),
        s("e5_rev_abr", 5, 20, R, "Revisão do mês: abril", REVIEW_DETAIL),
        s("e5_m1", 5, 20, M, "Marco: monto um painel que alguém de fora entende sem eu explicar"),

        // ---------- Etapa 6 · Portfólio e primeiras candidaturas ----------
        s("e6_relatorio", 6, 21, T, "Relatório de uma página: pergunta, método, resultado e recomendação",
            "Use a análise de dados públicos.", project = "p_analise"),
        s("e6_readme", 6, 21, T, "README completo nos seus 3 melhores projetos",
            "Use o prompt README (Progresso → Prompts). Print ou GIF, link e como rodar."),
        s("e6_vendas3", 6, 21, PJ, "Projeto: painel de vendas (ciclo 3)", project = "p_painel_vendas"),
        s("e6_curriculo", 6, 22, T, "Currículo de uma página em PDF",
            "Links do GitHub e da página no topo. Conte a experiência da Kavak e da sua loja de informática."),
        s("e6_linkedin", 6, 22, T, "LinkedIn: título claro e projetos em destaque",
            "Exemplo: Analista de Dados em formação | SQL · Python · Power BI."),
        s("e6_app", 6, 22, PJ, "Projeto: deixar o Meus Estudos apresentável", project = "p_meus_estudos"),
        s("e6_vagas", 6, 23, T, "Primeiras candidaturas: 5 vagas de estágio ou júnior em dados",
            "Compare cada vaga com seu perfil usando o prompt Vaga. Não espere se sentir pronto."),
        s("e6_ingles", 6, 23, T, "Inglês técnico: 30 minutos por semana lendo documentação",
            "Use o tradutor só onde travar. Leve esse hábito para as próximas etapas."),
        s("e6_m1", 6, 23, M, "Marco: escrevo um relatório de uma página que termina numa recomendação"),

        // ---------- Etapa 7 · Automação e IA na prática ----------
        s("e7_cc101", 7, 24, C, "Fazer o Claude Code 101", course = "cc101"),
        s("e7_ccaction", 7, 25, C, "Fazer o Claude Code in Action", course = "ccaction"),
        s("e7_jarvis", 7, 25, PJ, "Projeto: Jarvis pessoal", project = "p_jarvis"),
        s("e7_rev_mai", 7, 25, R, "Revisão do mês: maio", REVIEW_DETAIL),
        s("e7_n8n", 7, 26, C, "Fazer a introdução ao n8n (DataCamp)", course = "n8n"),
        s("e7_mcp", 7, 26, C, "Fazer o Introduction to Model Context Protocol", course = "mcpintro"),
        s("e7_monitor12", 7, 27, PJ, "Projeto: monitor de preços do Tudo Útil (ciclos 1 e 2)",
            "Use dois sábados. Comece pela lista de produtos e pela coleta.", project = "p_monitor"),
        s("e7_ibm", 7, 28, C, "Fazer o AI Fundamentals (IBM)", course = "ibm"),
        s("e7_cisco", 7, 28, C, "Fazer a Introdução à IA Moderna (Cisco)", course = "ciscoia"),
        s("e7_monitor3", 7, 29, PJ, "Projeto: monitor de preços (ciclo 3)", project = "p_monitor"),
        s("e7_rev_jun", 7, 29, R, "Revisão do mês: junho", REVIEW_DETAIL),
        s("e7_m1", 7, 29, M, "Marco: tenho uma automação rodando sozinha no GitHub"),

        // ---------- Etapa 8 · Projeto de entrevista ----------
        s("e8_pipe1", 8, 30, PJ, "Projeto: pipeline diário de cotações (ciclo 1)", project = "p_pipeline"),
        s("e8_cand", 8, 30, T, "Candidaturas toda semana (pelo menos 3)",
            "Adapte o currículo a cada vaga, sem inventar nada. Contato direto com alguém do time também vale."),
        s("e8_pipe2", 8, 32, PJ, "Projeto: pipeline (ciclo 2)", project = "p_pipeline"),
        s("e8_sim", 8, 32, T, "Simular uma entrevista técnica com a IA", "Use o prompt Entrevista (Progresso → Prompts)."),
        s("e8_rev_jul", 8, 33, R, "Revisão do mês: julho", REVIEW_DETAIL),
        s("e8_classicas", 8, 34, T, "Treinar as perguntas clássicas de dados",
            "WHERE × HAVING, LEFT × INNER JOIN, achar duplicados, top 3 por categoria (função de janela), média × mediana."),
        s("e8_pipe3", 8, 35, PJ, "Projeto: pipeline (ciclo 3)", project = "p_pipeline"),
        s("e8_historias", 8, 36, T, "Preparar 3 histórias reais para a entrevista",
            "Um problema difícil que resolveu, um prazo apertado e uma crítica que recebeu. Situação, o que fez e resultado."),
        s("e8_atualizar", 8, 37, T, "Atualizar currículo, LinkedIn e página com o projeto de entrevista"),
        s("e8_rev_ago", 8, 37, R, "Revisão do mês: agosto", REVIEW_DETAIL),
        s("e8_m1", 8, 37, M, "Marco: respondo uma pergunta de negócio com SQL de 3 ou mais tabelas"),
        s("e8_m2", 8, 37, M, "Marco: explico o projeto de entrevista em 2 minutos"),

        // ---------- Etapa 9 · Segundo roteiro: IA aplicada ----------
        s("e9_api", 9, 38, T, "Chamar a API de um modelo de IA e receber JSON validado",
            "Comece pelo modelo mais barato e ponha um limite de gasto no painel do provedor."),
        s("e9_aws", 9, 39, C, "Fazer o Foundations of Prompt Engineering (AWS)", course = "awsprompt"),
        s("e9_rag1", 9, 40, PJ, "Projeto: chat com documentos (ciclo 1)", project = "p_rag"),
        s("e9_rev_set", 9, 42, R, "Revisão do mês: setembro", REVIEW_DETAIL),
        s("e9_rag2", 9, 43, PJ, "Projeto: chat com documentos (ciclo 2)", project = "p_rag"),
        s("e9_eval", 9, 43, T, "Teste com 20 perguntas: medir antes e depois de cada mudança"),
        s("e9_kaggleml", 9, 45, C, "Fazer o Intro to Machine Learning (Kaggle)", course = "kaggleml"),
        s("e9_rag3", 9, 46, PJ, "Projeto: chat com documentos (ciclo 3)", project = "p_rag"),
        s("e9_rev_out", 9, 46, R, "Revisão do mês: outubro", REVIEW_DETAIL),
        s("e9_m1", 9, 49, M, "Marco: sei explicar se o meu RAG errou na busca ou na resposta"),
        s("e9_proximo", 9, 49, T, "Escolher o próximo passo: engenharia de dados ou IA aplicada mais a fundo",
            "Decida com base nas entrevistas e nas vagas que mais apareceram."),
    ) + courses.filter { it.stage == 10 }.map { course ->
        // ---------- Etapa 10 · Complementares (quando quiser) ----------
        s("e10_${course.id}", 10, 0, C, course.name, course.org, course = course.id)
    }
}
