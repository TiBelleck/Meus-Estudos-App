# Como atualizar o app sem perder o progresso

Toda atualização segue estas regras. Elas existem para que quem já usa o app só precise instalar o APK novo por cima.

## 1. Publicar uma versão nova

Basta enviar o código para a branch `main`. O GitHub Actions:

1. recria a **chave fixa** a partir do segredo `MEUSESTUDOS_KEYSTORE`;
2. compila o APK assinado com ela;
3. numera a versão sozinho (`2.0.<número do build>`, com `versionCode` sempre maior);
4. publica em **Releases** como a versão mais recente.

Não é preciso mexer no número da versão à mão.

Se a compilação falhar, os erros aparecem como aviso na página do build (aba **Actions**).

### Sobre a chave fixa

O Android só aceita instalar por cima se a versão nova tiver a mesma assinatura da instalada. Por isso todas as versões usam a mesma chave.

- A chave **não fica no repositório**. Ela está guardada em **Settings → Secrets and variables → Actions**, no segredo `MEUSESTUDOS_KEYSTORE` (o arquivo `.jks` convertido em base64).
- Sem o segredo, o build compila mas **não publica**, para ninguém receber um APK que não instala por cima.
- **Guarde uma cópia do arquivo da chave** fora do GitHub (Google Drive, por exemplo). Se ela se perder, todo mundo vai ter de desinstalar o app para receber a próxima versão.
- Para recriar o segredo a partir do arquivo: `base64 -w0 meusestudos.jks` e cole o resultado no segredo.

## 2. Mudar o plano (cursos, tarefas, semanas, projetos)

Edite só `data/Seed.kt`. Na próxima abertura, o app sincroniza sozinho (`SeedSync.kt`):

- item novo aparece;
- texto, link, semana ou ordem mudados são atualizados;
- item que saiu do plano é removido;
- o que a pessoa marcou, anotou ou ligou ao item continua igual.

**Regra de ouro: nunca troque o id de um item que já existe.** O progresso fica guardado pelo id. Para "substituir" uma tarefa, apague a antiga e crie outra com id novo.

Depois de editar, rode a conferência e gere o cronograma em texto:

```bash
python3 tools/check_seed.py app/src/main/java/io/github/tibelleck/meusestudos/data/Seed.kt
```

## 3. Mudar o banco (campo novo, tabela nova)

1. Mude a classe em `Entities.kt`.
2. Suba `AppDatabase.VERSION` em 1.
3. Escreva a migração em `Migrations.kt` (há um exemplo no próprio arquivo) e acrescente em `Migrations.ALL`.
4. Campos novos precisam de valor padrão (`DEFAULT`) na migração.

Sem migração, o app fecha ao abrir para quem já usa. **Nunca** use `fallbackToDestructiveMigration()` para versões novas: ele apaga tudo.

## 4. Antes de cada versão

- [ ] `check_seed.py` sem avisos
- [ ] Build verde no GitHub Actions
- [ ] Instalar por cima de uma versão anterior e conferir que o progresso continua
- [ ] Testar a cópia de segurança: salvar e restaurar
