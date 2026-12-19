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
- **Página web pronta para GitHub Pages:** criadas [`docs/politica-de-privacidade.html`](../docs/politica-de-privacidade.html) e [`docs/index.html`](../docs/index.html) com suporte a Modo Claro/Escuro na paleta Verde Sálvia do aplicativo.
- **Formulários do Play Console:** criado [`DECLARACOES_PLAY_CONSOLE.md`](DECLARACOES_PLAY_CONSOLE.md) com respostas prontas pergunta por pergunta.
- **Script automatizado de empacotamento:** criado [`gerar-release.ps1`](gerar-release.ps1) para compilar e validar o `.aab` de produção.

### Verificações técnicas do projeto Android

| Item verificado | Status | Detalhes |
| :--- | :---: | :--- |
| `applicationId` | OK | `br.com.ebilieri.anotai` |
| `versionCode` / `versionName` | OK | `1` / `"1.0"` |
| `minSdk` / `targetSdk` / `compileSdk` | OK | `26` / `36` / `36` (atende com folga o mínimo exigido pelo Google Play) |
| Ofuscação R8 e `proguard.map` | OK | `isMinifyEnabled = true`, `isShrinkResources = true`; `proguard.map` já embutido automaticamente em `BUNDLE-METADATA/com.android.tools.build.obfuscation/proguard.map` |
| Alinhamento de páginas de memória de 16 KB | OK | Verificado nos binários ELF (`arm64-v8a` e `x86_64`) de `libandroidx.graphics.path.so`: todos os segmentos `PT_LOAD` possuem `p_align = 0x4000` (16 KB) |
| Permissões restritas (`USE_EXACT_ALARM`, `AD_ID`, `INTERNET`) | OK | Nenhuma presente no manifesto mesclado de release |
| **Assinatura de release (`keystore.properties` / `.jks`)** | **PENDENTE (BLOQUEADOR)** | `keystore.properties` ainda não existe; o `app-release.aab` atual em `app/build/outputs/bundle/release/` está assinado com **`CN=Android Debug`** e **será rejeitado** pelo Google Play Console |
| **URL pública da Política de Privacidade** | **PENDENTE (BLOQUEADOR)** | Necessário dar `git push` da pasta `docs/` e ativar **GitHub Pages (`/docs`)** |
| **Tela "Sobre o sistema" — PIX (`SobreScreen.kt`)** | **ATENÇÃO (RISCO DE REVISÃO)** | Avaliar se mantém o card de PIX (com risco de revisão/recurso pela Política de Pagamentos) ou se remove da versão da Play Store |
| **Símbolos nativos (`libandroidx.graphics.path.so`)** | OPCIONAL (AVISO) | O Play Console pode mostrar aviso amarelo não bloqueante por não haver símbolos de depuração nativos da biblioteca `androidx.graphics.path`. Se quiser zerar esse aviso, configure `ndk { debugSymbolLevel = "FULL" }` em `buildTypes.release` (requer NDK instalado) |
| **Captura de tela de agendamento (opcional)** | OPCIONAL | As 4 capturas atuais (`03`–`06`) estão ótimas, mas não exibem o novo recurso de lembrete agendado; vale adicionar uma 5ª tela real na v1.0 ou v1.1 |

---

## 2. Passo a passo para gerar o `.aab` assinado de produção (BLOQUEADOR #1)

> **IMPORTANTE:** Guarde o arquivo `anotai-upload.jks` e as senhas em um cofre de senhas / backup seguro fora do repositório Git. Nunca faça commit de `keystore.properties` nem de arquivos `.jks` (já protegidos no `.gitignore`).

### Passo 2.1 — Gerar a chave de upload (execute uma única vez na raiz do projeto)

No PowerShell, na pasta `c:\Users\ebili\workspace\app-lista-android`:

```powershell
keytool -genkeypair -v `
  -keystore anotai-upload.jks `
  -alias anotai `
  -keyalg RSA `
  -keysize 2048 `
  -validity 10000
```

Preencha nome (`Emerson Bilieri`), organização, cidade, estado (`BR`), senha da keystore e senha da chave.

### Passo 2.2 — Criar `keystore.properties` na raiz do projeto

Copie `keystore.properties.example` para `keystore.properties` e preencha suas senhas reais:

```powershell
Copy-Item .\keystore.properties.example .\keystore.properties
notepad .\keystore.properties
```

Conteúdo esperado:
```properties
storeFile=anotai-upload.jks
storePassword=SUA_SENHA_DA_KEYSTORE
keyAlias=anotai
keyPassword=SUA_SENHA_DA_CHAVE
```

### Passo 2.3 — Compilar, validar e empacotar o pacote final da v1.0

Execute o script de validação e empacotamento:

```powershell
powershell -ExecutionPolicy Bypass -File .\play-store\gerar-release.ps1
```

O script vai:
1. Confirmar que `keystore.properties` e o `.jks` existem.
2. Rodar `.\gradlew.bat clean :app:bundleRelease`.
3. Verificar com `keytool` que o `.aab` **NÃO** usa certificado `Android Debug`.
4. Confirmar `proguard.map` embutido e alinhamento de `16 KB` das bibliotecas nativas.
5. Validar dimensões e formato (24-bit/32-bit) de todas as imagens em `play-store/imagens/`.
6. Gerar a pasta pronta para upload em `play-store/dist-v1.0/` contendo:
   - `anotai-v1.0-vc1-release.aab` *(arquivo principal para upload no Play Console)*
   - `mapping-v1.0-vc1.txt` *(backup do mapa de ofuscação R8)*
   - `SHA256SUMS.txt` *(hash SHA-256 dos artefatos)*

---

## 3. Publicar a Política de Privacidade no GitHub Pages (BLOQUEADOR #2)

1. Faça commit e push das alterações (incluindo `docs/index.html` e `docs/politica-de-privacidade.html`):
   ```powershell
   git add docs/ play-store/ .gitignore
   git commit -m "chore(play-store): review assets, privacy policy and v1.0 release docs"
   git push origin main
   ```
2. Acesse `https://github.com/ebilieri/app-lista-android/settings/pages`.
3. Em **Build and deployment**:
   - **Source:** `Deploy from a branch`
   - **Branch:** `main`
   - **Folder:** `/docs`
4. Clique em **Save** e teste no navegador:
   - `https://ebilieri.github.io/app-lista-android/`
   - `https://ebilieri.github.io/app-lista-android/politica-de-privacidade.html`

---

## 4. Passo a passo no Google Play Console

### Etapa A — Criar o app
1. Acesse o **Google Play Console** → **Todos os apps** → **Criar app**.
2. Preencha:
   - **Nome do app:** `Anotaí — Listas de Tarefas`
   - **Idioma padrão:** `Português (Brasil)`
   - **App ou jogo:** `App`
   - **Gratuito ou pago:** `Gratuito`
   - Aceite as declarações de Políticas do Programa para Desenvolvedores e Leis de Exportação dos EUA.

### Etapa B — Configurar o app (*Política → Conteúdo do app*)
Preencha todas as tarefas obrigatórias seguindo [`DECLARACOES_PLAY_CONSOLE.md`](DECLARACOES_PLAY_CONSOLE.md):
- [ ] Política de Privacidade (`https://ebilieri.github.io/app-lista-android/politica-de-privacidade.html`)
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
| Página institucional (Web) | `docs/index.html` | Raiz do GitHub Pages / site opcional do app |
| Ícone da loja | `play-store/imagens/01_icone_512x512.png` | 512×512 px · PNG 32-bit RGBA |
| Gráfico de recursos | `play-store/imagens/02_grafico_recursos_1024x500.png` | 1024×500 px · PNG 24-bit RGB (sem alfa) |
| Screenshots (4 telas) | `play-store/imagens/03_*.png` a `06_*.png` | 1080×1920 px · PNG 24-bit RGB (sem alfa) |
| Script de build e validação | `play-store/gerar-release.ps1` | Gera e valida `play-store/dist-v1.0/anotai-v1.0-vc1-release.aab` |
