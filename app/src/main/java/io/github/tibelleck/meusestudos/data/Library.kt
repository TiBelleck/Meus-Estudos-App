package io.github.tibelleck.meusestudos.data

/**
 * Biblioteca: onde estudar de graça, livros abertos, ferramentas e como entrar em cada site.
 * Fica só no código (não no banco). Para atualizar, edite as listas abaixo.
 */
object Library {

    data class Resource(val name: String, val url: String, val note: String, val stage: String = "")
    data class Group(val title: String, val intro: String, val items: List<Resource>)
    data class Account(val site: String, val url: String, val login: String, val how: String)

    val groups = listOf(
        Group(
            "Aulas e cursos grátis", "Os da trilha e outros bons para reforçar.",
            listOf(
                Resource("Curso em Vídeo", "https://www.cursoemvideo.com", "Python, lógica, Git, HTML e CSS em português.", "Etapa 1"),
                Resource("Rocketseat Discover", "https://app.rocketseat.com.br/journey/discover", "Fundamentos de programação e web, em português, com certificado.", "Etapa 2"),
                Resource("CS50x (Harvard)", "https://cs50.harvard.edu/x", "A melhor introdução à computação. Em inglês, com legenda.", "Reforço"),
                Resource("Kaggle Learn", "https://www.kaggle.com/learn", "Python, pandas, SQL, gráficos e machine learning, com certificado.", "Etapas 3, 4 e 9"),
                Resource("Fundação Bradesco (Escola Virtual)", "https://www.ev.org.br", "Excel, SQL e banco de dados em português, com certificado.", "Etapas 3 e 4"),
                Resource("Escola Virtual de Governo (Enap)", "https://www.escolavirtual.gov.br", "Power BI, dados e gestão. Entra com o gov.br.", "Etapa 5"),
                Resource("Microsoft Learn", "https://learn.microsoft.com/pt-br/training/", "Power BI, Excel e Azure em português.", "Etapa 5"),
                Resource("Anthropic Academy", "https://anthropic.skilljar.com", "Claude, Claude Code e MCP, com certificado.", "Etapas 0 e 7"),
                Resource("Google Skills", "https://www.skills.google", "IA generativa e nuvem do Google.", "Etapa 1"),
                Resource("Hugging Face Learn", "https://huggingface.co/learn", "Modelos de linguagem e agentes.", "Etapa 9"),
                Resource("Machine Learning Crash Course (Google)", "https://developers.google.com/machine-learning/crash-course", "Fundamentos de machine learning.", "Etapa 9"),
                Resource("freeCodeCamp", "https://www.freecodecamp.org/learn", "Trilhas com projetos e certificados.", "Reforço"),
                Resource("The Odin Project", "https://www.theodinproject.com", "Currículo completo de web, em inglês.", "Opcional"),
            ),
        ),
        Group(
            "Exercícios e prática", "Lógica e SQL se aprendem fazendo.",
            listOf(
                Resource("Exercism", "https://exercism.org/tracks/python", "Exercícios de Python com correção automática e mentoria grátis.", "Etapa 1"),
                Resource("Beecrowd", "https://judge.beecrowd.com", "Problemas de lógica, muitos em português.", "Etapa 1"),
                Resource("Learn Git Branching", "https://learngitbranching.js.org/?locale=pt_BR", "Git visual e interativo, em português.", "Etapa 1"),
                Resource("SQLBolt", "https://sqlbolt.com", "SQL interativo, do zero.", "Etapa 3"),
                Resource("Select Star SQL", "https://selectstarsql.com", "Livro interativo de SQL com dados reais.", "Etapa 3"),
                Resource("Frontend Mentor", "https://www.frontendmentor.io", "Desafios de páginas com design pronto.", "Etapa 2"),
            ),
        ),
        Group(
            "Livros grátis e legais", "Disponíveis de graça pelos próprios autores.",
            listOf(
                Resource("Pense em Python (Allen Downey)", "https://github.com/PenseAllen/PensePython2e", "Tradução livre do Think Python, para quem nunca programou.", "Etapa 1"),
                Resource("Automate the Boring Stuff with Python", "https://automatetheboringstuff.com", "Python para automatizar tarefas do dia a dia. Em inglês.", "Etapas 1 e 7"),
                Resource("Python for Data Analysis (Wes McKinney)", "https://wesmckinney.com/book/", "Do criador do pandas, grátis no site dele. Em inglês.", "Etapa 4"),
                Resource("Python Data Science Handbook", "https://jakevdp.github.io/PythonDataScienceHandbook/", "pandas, NumPy, gráficos e machine learning. Em inglês.", "Etapas 4 e 9"),
                Resource("OpenIntro Statistics", "https://www.openintro.org/book/os/", "Estatística introdutória, PDF grátis. Em inglês.", "Etapa 5"),
            ),
        ),
        Group(
            "Documentação e mapas de estudo", "Para consultar, não para ler de capa a capa.",
            listOf(
                Resource("MDN Web Docs", "https://developer.mozilla.org/pt-BR/", "Referência de web: HTML, CSS, JavaScript e HTTP.", "Etapa 2"),
                Resource("Documentação do Python", "https://docs.python.org/pt-br/3/", "Tutorial oficial em português.", "Etapa 1"),
                Resource("Documentação do pandas", "https://pandas.pydata.org/docs/", "Guia oficial do pandas.", "Etapa 4"),
                Resource("roadmap.sh", "https://roadmap.sh", "Mapas de estudo por função (dados, IA, back-end).", "Consulta"),
                Resource("Khan Academy: estatística", "https://pt.khanacademy.org/math/statistics-probability", "Estatística em português, com exercícios.", "Etapa 5"),
            ),
        ),
        Group(
            "Dados para praticar", "Bases reais para os projetos.",
            listOf(
                Resource("Base dos Dados", "https://basedosdados.org", "Dados públicos brasileiros já tratados.", "Etapa 4"),
                Resource("dados.gov.br", "https://dados.gov.br", "Portal de dados abertos do governo.", "Etapa 4"),
                Resource("Kaggle Datasets", "https://www.kaggle.com/datasets", "Milhares de bases, incluindo vendas de varejo.", "Etapa 5"),
            ),
        ),
        Group(
            "Ferramentas (todas grátis)", "O que instalar ou usar no navegador.",
            listOf(
                Resource("VS Code", "https://code.visualstudio.com", "Editor de código.", "Etapa 0"),
                Resource("Python", "https://www.python.org/downloads/", "No Windows, marque Add Python to PATH.", "Etapa 0"),
                Resource("Git", "https://git-scm.com/downloads", "Controle de versões.", "Etapa 0"),
                Resource("GitHub", "https://github.com/TiBelleck", "Seu perfil: todo projeto vai para lá.", "Sempre"),
                Resource("Google Colab", "https://colab.research.google.com", "Python e pandas no navegador, sem instalar.", "Etapa 4"),
                Resource("DB Browser for SQLite", "https://sqlitebrowser.org", "Abrir e consultar bancos SQLite.", "Etapa 3"),
                Resource("Power BI Desktop", "https://www.microsoft.com/pt-br/power-platform/products/power-bi/desktop", "Painéis no Windows.", "Etapa 5"),
                Resource("Looker Studio", "https://lookerstudio.google.com", "Painéis no navegador, com conta Google.", "Etapa 5"),
                Resource("Obsidian", "https://obsidian.md", "Notas em Markdown (projeto Jarvis).", "Etapa 7"),
            ),
        ),
        Group(
            "Guias de carreira usados na trilha", "Leitura de apoio.",
            listOf(
                Resource("Guias gratuitos 1% Programador", "https://guias.umporcentoprogramador.com.br", "Mapa da Programação, Biblioteca de Projetos e Jarvis. Pedem cadastro.", "Apoio"),
                Resource("Guia Salarial da Robert Half", "https://www.roberthalf.com/br/pt/insights/guia-salarial/tecnologia", "Faixas salariais de tecnologia por cargo.", "Etapa 6"),
            ),
        ),
    )

    val accounts = listOf(
        Account("anthropic.skilljar.com", "https://anthropic.skilljar.com", "Conta Skilljar (só e-mail)", "Toque em Sign up, escolha o curso e depois Register. Não precisa assinar o Claude."),
        Account("skills.google", "https://www.skills.google", "Conta Google (Gmail)", "Toque em Sign in e busque o nome do curso."),
        Account("kaggle.com", "https://www.kaggle.com/learn", "Conta Google", "Entre com o Google. O certificado aparece no fim de cada curso."),
        Account("exercism.org", "https://exercism.org", "Conta GitHub", "Entre com o GitHub e escolha a trilha de Python."),
        Account("escolavirtual.gov.br", "https://www.escolavirtual.gov.br", "Conta gov.br", "Abra o link do curso, toque em Inscreva-se e entre com o gov.br."),
        Account("ev.org.br", "https://www.ev.org.br", "Cadastro com e-mail e CPF", "Não precisa ser cliente do banco. Prazo de 60 dias por curso; faça um de cada vez."),
        Account("cursoemvideo.com", "https://www.cursoemvideo.com", "Cadastro no site", "Crie a conta, busque o curso e inscreva-se. As aulas são grátis; o certificado é pago à parte."),
        Account("rocketseat.com.br", "https://app.rocketseat.com.br/journey/discover", "Conta Rocketseat", "Crie a conta e abra a jornada Discover."),
        Account("learn.microsoft.com", "https://learn.microsoft.com/pt-br/training/powerplatform/power-bi", "Conta Microsoft", "Entre para salvar o progresso e as conquistas."),
        Account("skillsbuild.org", "https://skillsbuild.org", "IBMid (grátis)", "Sign in cria o IBMid. Procure Artificial Intelligence Fundamentals."),
        Account("netacad.com", "https://www.netacad.com", "Conta Cisco NetAcad", "Busque o curso e escolha Português quando houver."),
        Account("datacamp.com", "https://www.datacamp.com/pt/courses/introduction-to-workflow-automation-with-n8n", "Conta DataCamp (grátis)", "Entre com o Google e toque em Iniciar curso gratuito."),
        Account("skillbuilder.aws", "https://skillbuilder.aws", "AWS Builder ID (grátis)", "Não pede cartão de crédito nos cursos grátis."),
        Account("trailhead.salesforce.com", "https://trailhead.salesforce.com", "Conta Trailhead", "Entre com o Google ou com e-mail."),
        Account("loja.sebrae.com.br", "https://loja.sebrae.com.br", "Cadastro Sebrae (CPF)", "Busque o nome do curso e toque em Inscreva-se."),
        Account("ocw.mit.edu", "https://ocw.mit.edu", "Sem cadastro", "Material aberto (vídeos, notas e exercícios). Não emite certificado."),
    )

    val tips = listOf(
        "Site em inglês: no Chrome, toque nos três pontinhos e em Traduzir.",
        "Vídeo em inglês: ative a legenda (CC) e, no YouTube, a tradução automática para português.",
        "Use sempre o mesmo e-mail nos cadastros e deixe o Gerenciador de Senhas do Google guardar as senhas.",
        "Baixou um certificado? Anexe na tela do curso e coloque no LinkedIn em Licenças e certificados.",
    )
}
