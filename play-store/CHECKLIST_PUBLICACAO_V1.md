# Checklist de Publicação — Anotaí v1.0 (Google Play Store)

Checklist técnico e operacional completo para publicar a primeira versão do **Anotaí** (`br.com.ebilieri.anotai`, `versionCode = 1`, `versionName = "1.0"`).

---

## 1. Resumo da Auditoria dos Arquivos de Publicação

### Itens corrigidos nesta revisão
- **Gráfico de recursos (`02_grafico_recursos_1024x500.png`) e Capturas de tela (`03` a `06`):** estavam em PNG 32-bit RGBA (`ColorType=6`, com canal alfa), formato sujeito a rejeição no Google Play Console. **Convertidos sem perdas para PNG 24-bit RGB sem canal alfa (`ColorType=2`)**.
- **Ícone do app (`01_icone_512x512.png`):** validado em `512×512`, PNG 32-bit RGBA (`ColorType=6`), `28,46 KB` (limite: 1 MB), preenchimento quadrado completo sem cantos arredondados — **conforme**.
- **`DESCRICAO_PLAY_STORE.md`:**
  - Corrigido o campo **Público-alvo** (separado de *Classificação indicativa Livre* para **13 anos ou mais**, evitando acionamento indevido da Política para Famílias).
  - Descrição curta atualizada (`79/80` caracteres) removendo marca de terceiros ("WhatsApp") e destacando o agendamento de lembretes.
  - Adicionado aviso de não afiliação às marcas WhatsApp / WhatsApp Business na descrição completa (`2.390/4.000` caracteres).
  - Completada a tabela de campos obrigatórios do Play Console (`AD_ID`, declarações setoriais, teste fechado).
- **`POLITICA_DE_PRIVACIDADE.md`:** atualizada para documentar todas as permissões reais da v1.0 (`POST_NOTIFICATIONS`, `SCHEDULE_EXACT_ALARM`, `RECEIVE_BOOT_COMPLETED`, `<queries>` para WhatsApp e escrita na área de transferência), armazenamento de agendamentos, contribuições voluntárias e público-alvo.
- **Páginas web prontas para GitHub Pages:** criadas [`docs/politica-de-privacidade.html`](../docs/politica-de-privacidade.html), [`docs/termos-de-uso.html`](../docs/termos-de-uso.html) e [`docs/index.html`](../docs/index.html) com suporte a Modo Claro/Escuro na paleta Verde Sálvia do aplicativo.
- **Formulários do Play Console:** criado [`DECLARACOES_PLAY_CONSOLE.md`](DECLARACOES_PLAY_CONSOLE.md) com respostas prontas pergunta por pergunta.
- **Script automatizado de empacotamento:** criado [`gerar-release.ps1`](gerar-release.ps1) (com workaround de locale `en_US` para o bug `pt_BR` do `keytool` no JDK 21) e executado com sucesso sobre o build assinado.
- **Build de release assinado (`v1.0`):** `anotai-upload.jks` e `keystore.properties` configurados localmente (protegidos no `.gitignore`) e pacote validado gerado em `play-store/dist-v1.0/anotai-v1.0-vc1-release.aab`.
- **Arquivos web enviados ao repositório:** pasta `docs/` (`index.html` e `politica-de-privacidade.html`) já enviada para `origin/main` (commit `34cb044`).

### Verificações técnicas do projeto Android

| Item verificado | Status | Detalhes |
| :--- | :---: | :--- |
| `applicationId` | OK | `br.com.ebilieri.anotai` |
| `versionCode` / `versionName` | OK | `1` / `"1.0"` |
| `minSdk` / `targetSdk` / `compileSdk` | OK | `26` / `36` / `36` (atende com folga o mínimo exigido pelo Google Play) |
| Ofuscação R8 e `proguard.map` | OK | `isMinifyEnabled = true`, `isShrinkResources = true`; `proguard.map` já embutido automaticamente em `BUNDLE-METADATA/com.android.tools.build.obfuscation/proguard.map` |
| Alinhamento de páginas de memória de 16 KB | OK | Verificado nos binários ELF (`arm64-v8a` e `x86_64`) de `libandroidx.graphics.path.so`: todos os segmentos `PT_LOAD` possuem `p_align = 0x4000` (16 KB) |
| Permissões restritas (`USE_EXACT_ALARM`, `AD_ID`, `INTERNET`) | OK | Nenhuma presente no manifesto mesclado de release |
| **Assinatura de release (`keystore.properties` / `.jks`)** | **RECOMPILAR AAB** | `keystore.properties` e `anotai-upload.jks` já configurados (`CN=Emerson Bilieri`, válido até `13/12/2051`). Após o ajuste de texto em `SobreScreen.kt`, **reexecute `gerar-release.ps1`** para gerar o `.aab` atualizado com essa mudança |
| **URL pública da Política de Privacidade** | **VERIFICAR NO GITHUB** | `docs/` já foi enviado para `origin/main` (commit `34cb044`). Falta apenas confirmar no GitHub que **Settings → Pages → Branch `main` → Folder `/docs`** está ativo e que a URL responde HTTP `200` |
| **Tela "Sobre o sistema" — PIX (`SobreScreen.kt`)** | **AJUSTADO (REVISÃO)** | O card de PIX em `SobreScreen.kt` foi atualizado deixando explícito que a contribuição é 100% voluntária e não desbloqueia nenhum recurso extra (app totalmente gratuito e idêntico para todos). Caso o revisor questione, use a justificativa pronta em `DECLARACOES_PLAY_CONSOLE.md` |
| **Símbolos nativos (`libandroidx.graphics.path.so`)** | **OPCIONAL (NÃO BLOQUEANTE)** | O app não possui código C/C++ próprio (apenas `libandroidx.graphics.path.so` do AndroidX Compose) e o NDK não está instalado neste ambiente. O aviso amarelo do Play Console **não bloqueia** a publicação e pode ser ignorado com segurança na v1.0 |
| **Captura de tela de agendamento** | **OPCIONAL (NÃO BLOQUEANTE)** | As 4 capturas atuais (`03`–`06`) já superam o mínimo exigido pelo Google Play (2 telas) e estão validadas em PNG 24-bit. Uma 5ª tela destacando o lembrete agendado pode ser adicionada depois diretamente na ficha da loja (sem precisar gerar novo `.aab`) |

---

## 2. Geração do `.aab` assinado de produção

- [x] Chave de upload criada (`anotai-upload.jks`, alias `anotai`, `CN=Emerson Bilieri`, RSA 2048-bit, válida até `13/12/2051`)
- [x] `keystore.properties` configurado na raiz do projeto (ignorado pelo `.gitignore`)
- [ ] Recompilar e revalidar `play-store/dist-v1.0/anotai-v1.0-vc1-release.aab` após a alteração em `SobreScreen.kt`

> **IMPORTANTE:** Mantenha backup seguro do arquivo `anotai-upload.jks` e da senha em um cofre de senhas fora do repositório Git. Nunca faça commit de `keystore.properties` nem de arquivos `.jks`.

### Comando para gerar/atualizar o `.aab`

Execute na raiz do projeto:

```powershell
powershell -ExecutionPolicy Bypass -File .\play-store\gerar-release.ps1
```

O script valida `keystore.properties`, as imagens da loja, compila `.\gradlew.bat clean :app:bundleRelease`, verifica assinatura (bloqueando `Android Debug`), `proguard.map` e alinhamento de `16 KB`, e atualiza `play-store/dist-v<versao>/` com o `.aab`, `mapping.txt` e `SHA256SUMS.txt`.

---

## 3. Ativar Política de Privacidade e Termos de Uso no GitHub Pages

- [ ] Fazer `git push` das atualizações em `docs/` (`docs/index.html`, `docs/politica-de-privacidade.html` e `docs/termos-de-uso.html`) para `origin/main`
- [ ] Ativar o GitHub Pages em `https://github.com/ebilieri/app-lista-android/settings/pages`:
  - **Source:** `Deploy from a branch`
  - **Branch:** `main`
  - **Folder:** `/docs`
- [ ] Clicar em **Save**, aguardar 1–2 minutos e confirmar no navegador (HTTP `200`):
  - `https://ebilieri.github.io/app-lista-android/`
  - `https://ebilieri.github.io/app-lista-android/politica-de-privacidade.html`
  - `https://ebilieri.github.io/app-lista-android/termos-de-uso.html`

---

## 4. Passo a passo no Google Play Console

### Etapa A — Criar o app
1. Acesse o **Google Play Console** → **Todos os apps** → **Criar app**.
2. Preencha:
   - **Nome do app:** `Anotaí — Listas de Tarefas`
   - **Nome do pacote:** `br.com.ebilieri.anotai` *(deve ser idêntico ao `applicationId` em `app/build.gradle.kts`, não usar `com.listaapp`; clique em **Ver disponibilidade**)*
   - **Idioma padrão:** `Português (Brasil) – pt-BR`
   - **App ou jogo:** `App`
   - **Gratuito ou pago:** `Gratuito`
   - Aceite as declarações de Políticas do Programa para Desenvolvedores e Leis de Exportação dos EUA.

### Etapa B — Configurar o app (*Política → Conteúdo do app*)
Preencha todas as tarefas obrigatórias seguindo [`DECLARACOES_PLAY_CONSOLE.md`](DECLARACOES_PLAY_CONSOLE.md):
- [ ] Política de Privacidade (`https://ebilieri.github.io/app-lista-android/politica-de-privacidade.html`)
- [ ] Status de comerciante no nível do app e Termos de Serviço (`https://ebilieri.github.io/app-lista-android/termos-de-uso.html`)
- [ ] Acesso ao app (*todas as funcionalidades disponíveis sem acesso especial*)
- [ ] Anúncios (*Não*)
- [ ] ID de publicidade (*Não*)
- [ ] Classificação indicativa IARC (*Livre*)
- [ ] Público-alvo e conteúdo (*13 anos ou mais; Não atrai crianças de forma não intencional*)
- [ ] Segurança dos dados / *Data Safety* (*Não coleta nem compartilha dados*)
- [ ] Apps de notícias / Saúde / Governo / Finanças (*Não*)

### Etapa C — Preencher a Ficha da loja principal (*Expandir → Presença na loja → Ficha da loja principal*)
Copie os textos de [`DESCRICAO_PLAY_STORE.md`](DESCRICAO_PLAY_STORE.md) e suba os arquivos de `play-store/imagens/`:
- [ ] **Nome do app:** `Anotaí — Listas de Tarefas`
- [ ] **Descrição curta** *(79/80 caracteres)*
- [ ] **Descrição completa** *(2.390/4.000 caracteres)*
- [ ] **Ícone do app:** `play-store/imagens/01_icone_512x512.png` *(512×512, PNG 32-bit)*
- [ ] **Gráfico de recursos:** `play-store/imagens/02_grafico_recursos_1024x500.png` *(1024×500, PNG 24-bit sem alfa)*
- [ ] **Capturas de tela (smartphone):**
  1. `play-store/imagens/03_tela_listas_1080x1920.png`
  2. `play-store/imagens/04_tela_tarefas_ordenacao_1080x1920.png`
  3. `play-store/imagens/05_tela_sem_duplicados_whatsapp_1080x1920.png`
  4. `play-store/imagens/06_tela_modo_escuro_1080x1920.png`
- [ ] **Configurações da loja:** Categoria `Produtividade`, Tags (`Lista de tarefas`, `Produtividade`, `Organização`, `Compras`, `Notas`), E-mail `ebilieri@gmail.com`.

### Etapa D — Upload do `.aab` e Teste Fechado / Produção
1. Ative a **Assinatura de apps do Google Play (*Play App Signing*)** — deixe o Google gerenciar e proteger a chave de assinatura de distribuição (você assina os uploads com sua `anotai-upload.jks`).
2. **Se sua conta pessoal foi criada em ou após 13/11/2023:**
   - Crie primeiro uma versão na faixa **Teste fechado** (*Testes → Teste fechado*).
   - Envie `play-store/dist-v1.0/anotai-v1.0-vc1-release.aab`.
   - Cole as **Notas da versão — v1.0** de [`DESCRICAO_PLAY_STORE.md`](DESCRICAO_PLAY_STORE.md).
   - Cadastre pelo menos **12 testadores** (recomendado 15–18 para margem de segurança) via lista de e-mails ou Grupo do Google.
   - Envie para revisão; após aprovado, compartilhe o link de participação e mantenha **≥ 12 testadores ativos por 14 dias consecutivos**.
   - Ao final dos 14 dias, clique em **Solicitar acesso à Produção** no painel do Play Console.
3. **Se sua conta for corporativa ou pessoal anterior a 13/11/2023:**
   - Você pode enviar `anotai-v1.0-vc1-release.aab` primeiro em **Teste interno** para validar a instalação via Play Store no seu próprio aparelho e, em seguida, promover diretamente para **Produção**.

---

## 5. Mapa Completo de Artefatos Prontos

| Artefato | Caminho | Finalidade |
| :--- | :--- | :--- |
| Textos da loja e guia rápido | `play-store/DESCRICAO_PLAY_STORE.md` | Nome, descrições, notas v1.0 e tabela de metadados |
| Declarações do Play Console | `play-store/DECLARACOES_PLAY_CONSOLE.md` | Respostas para Data Safety, IARC, Público-alvo e Políticas |
| Política de Privacidade (Markdown) | `play-store/POLITICA_DE_PRIVACIDADE.md` | Versão fonte em texto/Markdown |
| Política de Privacidade (Web) | `docs/politica-de-privacidade.html` | Página pública HTTPS via GitHub Pages |
| Termos de Uso (Markdown) | `play-store/TERMOS_DE_USO.md` | Versão fonte em texto/Markdown |
| Termos de Uso (Web) | `docs/termos-de-uso.html` | Página pública HTTPS via GitHub Pages |
| Página institucional (Web) | `docs/index.html` | Raiz do GitHub Pages / site opcional do app |
| Ícone da loja | `play-store/imagens/01_icone_512x512.png` | 512×512 px · PNG 32-bit RGBA |
| Gráfico de recursos | `play-store/imagens/02_grafico_recursos_1024x500.png` | 1024×500 px · PNG 24-bit RGB (sem alfa) |
| Screenshots (4 telas) | `play-store/imagens/03_*.png` a `06_*.png` | 1080×1920 px · PNG 24-bit RGB (sem alfa) |
| App Bundle assinado (`.aab`) | `play-store/dist-v1.0/anotai-v1.0-vc1-release.aab` | Binário de release validado (`4,24 MB`, fora do Git) para upload no Play Console |
| Script de build e validação | `play-store/gerar-release.ps1` | Recompila e valida `play-store/dist-v<versao>/` em futuras atualizações |
