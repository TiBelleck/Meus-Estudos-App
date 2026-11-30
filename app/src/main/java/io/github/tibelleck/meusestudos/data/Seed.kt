package io.github.tibelleck.meusestudos.data

/** Plano de certificações: fases e cursos na ordem recomendada. */
object Seed {

    val phases = listOf(
        PhaseInfo(1, "Começo", "Dezembro de 2026 a janeiro de 2027",
            "Cursos curtos, com certificado grátis, ligados à análise de dados."),
        PhaseInfo(2, "Programação e dados", "Fevereiro a junho de 2027",
            "Python e SQL primeiro; depois Claude Code e o resto."),
        PhaseInfo(3, "Complementares", "Junho de 2027",
            "Opcionais. Escolha conforme as vagas que estiver mirando."),
        PhaseInfo(4, "Aprofundamento MIT", "Depois de terminar as fases 1 a 3",
            "Sem certificado e em inglês. Material de estudo em ocw.mit.edu."),
    )

    private val raw = listOf(
        // id, fase, nome, organização, link, duração, idioma, certificado
        listOf("claude101", "1", "Claude 101", "Anthropic", "https://anthropic.skilljar.com", "Poucas horas", "Inglês", "Grátis"),
        listOf("googlegenai", "1", "Introduction to Generative AI", "Google", "https://www.skills.google", "45 min", "Inglês com legenda", "Selo grátis"),
        listOf("excel", "1", "Excel na Prática", "Fundação Bradesco", "https://www.ev.org.br", "16 h", "Português", "Grátis"),
        listOf("powerbienap", "1", "Aplicação do Power BI para Aprimoramento da Gestão", "Enap", "https://www.escolavirtual.gov.br/curso/840", "25 h", "Português", "Grátis"),

        listOf("python", "2", "Python 3 — Mundo 1", "Curso em Vídeo", "https://www.cursoemvideo.com", "40 h", "Português", "Pago à parte"),
        listOf("sql", "2", "Trilha de Banco de Dados (SQL)", "Fundação Bradesco", "https://www.ev.org.br/trilhas-de-conhecimento/banco-de-dados", "Varia", "Português", "Grátis"),
        listOf("cc101", "2", "Claude Code 101", "Anthropic", "https://anthropic.skilljar.com/claude-code-101", "~2 h", "Inglês", "Grátis"),
        listOf("ccaction", "2", "Claude Code in Action", "Anthropic", "https://anthropic.skilljar.com", "Algumas horas", "Inglês", "Grátis"),
        listOf("pbims", "2", "Trilhas de Power BI", "Microsoft Learn", "https://learn.microsoft.com/pt-br/training/powerplatform/power-bi", "Por módulos", "Português", "Conquistas Microsoft"),
        listOf("ibm", "2", "Artificial Intelligence Fundamentals", "IBM SkillsBuild", "https://skillsbuild.org", "~10 h", "Tem português", "Selo grátis"),
        listOf("ciscoia", "2", "Introdução à IA Moderna", "Cisco", "https://www.netacad.com", "Curto", "Português", "Grátis"),

        listOf("ciscocyber", "3", "Introdução à Cibersegurança", "Cisco", "https://www.netacad.com", "6 h", "Português", "Grátis"),
        listOf("n8n", "3", "Introduction to Workflow Automation with n8n", "DataCamp", "https://www.datacamp.com/pt/courses/introduction-to-workflow-automation-with-n8n", "3 h", "Inglês", "Grátis"),
        listOf("mscareer", "3", "Career Essentials in Generative AI", "Microsoft e LinkedIn", "https://opportunity.linkedin.com/skills-for-jobs", "Algumas horas", "Inglês", "Aparece no LinkedIn"),
        listOf("awsprompt", "3", "Foundations of Prompt Engineering", "AWS", "https://skillbuilder.aws", "Curto", "Inglês", "Grátis"),
        listOf("html", "3", "HTML5 e CSS3 — Módulo 1", "Curso em Vídeo", "https://www.cursoemvideo.com", "40 h", "Português", "Pago à parte"),
        listOf("ux", "3", "UX: Como Melhorar a Experiência do Usuário no Serviço Público Digital", "Enap", "https://www.escolavirtual.gov.br/curso/537", "25 h", "Português", "Grátis"),
        listOf("sebrae", "3", "Marketing digital para sua empresa: primeiros passos", "Sebrae", "https://loja.sebrae.com.br", "6 a 9 h", "Português", "Grátis"),
        listOf("salesforce", "3", "Trilhas de IA (Agentforce)", "Salesforce", "https://trailhead.salesforce.com", "Varia", "Inglês", "Selos grátis"),

        listOf("mit1", "4", "IA 101: o primeiro passo (RES.6-013)", "MIT", "https://ocw.mit.edu", "—", "Inglês", "Sem certificado"),
        listOf("mit2", "4", "Modelos fundacionais e IA generativa (6.S087)", "MIT", "https://ocw.mit.edu", "—", "Inglês", "Sem certificado"),
        listOf("mit3", "4", "Introdução ao aprendizado de máquina (6.036)", "MIT", "https://ocw.mit.edu", "—", "Inglês", "Sem certificado"),
        listOf("mit4", "4", "Introdução a algoritmos (6.006)", "MIT", "https://ocw.mit.edu", "—", "Inglês", "Sem certificado"),
        listOf("mit5", "4", "Inteligência artificial (6.034)", "MIT", "https://ocw.mit.edu", "—", "Inglês", "Sem certificado"),
        listOf("mit6", "4", "Introdução ao aprendizado profundo (6.S191)", "MIT", "http://introtodeeplearning.com", "—", "Inglês", "Sem certificado"),
        listOf("mit7", "4", "Como usar IA em (quase) tudo (MAS.S60)", "MIT", "https://ocw.mit.edu", "—", "Inglês", "Sem certificado"),
    )

    val courses: List<Course> = raw.mapIndexed { index, r ->
        Course(
            id = r[0],
            phase = r[1].toInt(),
            position = index,
            name = r[2],
            org = r[3],
            url = r[4],
            duration = r[5],
            language = r[6],
            certificate = r[7],
        )
    }
}
