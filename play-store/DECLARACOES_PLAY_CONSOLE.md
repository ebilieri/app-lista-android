# Declarações e Formulários — Google Play Console (v1.0)

Use este guia na seção **Política → Conteúdo do app** do Google Play Console. Todas as respostas abaixo foram verificadas diretamente contra o código-fonte e o `AndroidManifest.xml` da versão `1.0` (`br.com.ebilieri.anotai`).

---

## 1. Política de Privacidade e Termos de Serviço

- **URL da Política de Privacidade:**
  ```text
  https://ebilieri.github.io/app-lista-android/politica-de-privacidade.html
  ```
- **URL dos Termos de Serviço:**
  ```text
  https://ebilieri.github.io/app-lista-android/termos-de-uso.html
  ```
- **Status de comerciante no nível do app (DSA / DMCCA):**
  - Se o **Anotaí** for ofertado estritamente como projeto acadêmico/pessoal sem fins comerciais (gratuito, sem anúncios, sem vendas): **`Não, meu status de comerciante não se aplica a este app`** (sua conta de desenvolvedor continua como comerciante para outros apps).
  - Se o **Anotaí** fizer parte da sua atividade profissional de desenvolvedor ou houver plano de monetização: **`Sim, meu status de comerciante se aplica a este app`** (e informe a URL dos Termos de Serviço acima).
- **Como ativar as URLs (GitHub Pages):**
  1. Faça `git push` da branch `main` contendo a pasta `docs/` (`docs/index.html`, `docs/politica-de-privacidade.html` e `docs/termos-de-uso.html`).
  2. No GitHub (`github.com/ebilieri/app-lista-android`), abra **Settings → Pages**.
  3. Em **Build and deployment**, selecione **Source: Deploy from a branch**, **Branch: `main`** e **Folder: `/docs`**.
  4. Salve e aguarde ~1–2 minutos até as URLs abrirem com status HTTP `200`.

---

## 2. Acesso ao app (*App Access*)

- **Todas as funcionalidades estão disponíveis sem acesso especial?**
  - **Sim** — *Todas as funcionalidades do app estão disponíveis sem restrições de acesso* (não exige login, cadastro, assinatura ou credenciais de teste).

---

## 3. Anúncios (*Ads*)

- **Seu app contém anúncios?**
  - **Não** — *Não, meu app não contém anúncios*.

---

## 4. ID de publicidade (*Advertising ID*)

- **Seu app usa o ID de publicidade?**
  - **Não** (o manifesto mesclado de release **não** declara `com.google.android.gms.permission.AD_ID` nem inclui SDKs de publicidade ou analytics).

---

## 5. Classificação indicativa (*Content Rating — IARC*)

- **E-mail para receber o certificado:** `ebilieri@gmail.com`
- **Categoria do app no questionário:** **Utilitário, produtividade, comunicação ou outro** (*Utility, Productivity, Communication, or Other*)
- **Respostas do questionário:**
  - Violência, medo, sexualidade, linguagem imprópria, drogas, jogos de azar simulados: **Não** (todas).
  - Permite que usuários interajam ou troquem conteúdo nativamente dentro do app (chat/fórum/rede social)? **Não** (o app apenas dispara o `Intent.ACTION_SEND` padrão do Android sob ação explícita do usuário).
  - Compartilha a localização física atual do usuário com outros usuários? **Não**.
  - Permite comprar bens digitais dentro do app? **Não**.
  - É um navegador da web ou mecanismo de busca? **Não**.
  - É principalmente um agregador de notícias ou conteúdo educativo? **Não**.
- **Resultado esperado:** Classificação **Livre (`L`)** no Brasil / **Everyone** (ESRB) / **PEGI 3**.

---

## 6. Público-alvo e conteúdo (*Target Audience and Content*)

> **ATENÇÃO CRÍTICA:** Não confunda **Classificação indicativa (Livre)** com **Público-alvo (*Target Audience*)**. Marcar faixas etárias abaixo de 13 anos enquadra o app na **Política para Famílias (*Families Policy*)** e pode gerar rejeição imediata (especialmente por causa do compartilhamento com WhatsApp e da tela de donativos).

- **Grupo(s) etário(s) de destino:**
  - Marque **13–15**, **16–17** e **18 anos ou mais** *(ou apenas **18 anos ou mais**, se preferir ainda menos escrutínio regulatório)*.
  - **NÃO marque** `5 anos ou menos`, `6–8`, nem `9–12`.
- **A página Detalhes do app na loja pode atrair crianças de forma não intencional?**
  - **Não** (o app tem visual sóbrio de produtividade, sem personagens infantis, jogos ou apelo infantil).

---

## 7. Segurança dos dados (*Data Safety*)

| Pergunta no Play Console | Resposta |
| :--- | :--- |
| **Seu app coleta ou compartilha algum dos tipos de dados de usuário obrigatórios?** | **Não** |
| **Justificativa técnica** | O app funciona 100% offline. Listas, tarefas e agendamentos ficam exclusivamente no banco SQLite/Room local do aparelho. Não há rede (`INTERNET` nem sequer é declarada no manifesto), não há analytics, crashlytics nem SDK de terceiros que colete dados. |

> *Observação sobre `allowBackup="true"` e compartilhamento via `ACTION_SEND`:* backups gerenciados pelo próprio sistema operacional Android e ações iniciadas explicitamente pelo usuário via Intent do Android (*System Share / WhatsApp*) não são classificados como coleta de dados pelo desenvolvedor no formulário *Data Safety*.

---

## 8. Declarações setoriais obrigatórias

| Declaração no Play Console | Resposta |
| :--- | :--- |
| **Apps de notícias** | Não |
| **Apps de saúde** | Meu app não tem recursos de saúde |
| **Apps governamentais** | Não |
| **Recursos financeiros** | Meu app não oferece recursos financeiros |
| **Rastreamento de contatos / COVID-19** | Meu app não é um app de rastreamento de contatos ou status da COVID-19 disponível publicamente |

---

## 9. Permissões do `AndroidManifest.xml` (verificação de conformidade)

Permissões presentes no manifesto mesclado de release (`app/build/outputs/logs/manifest-merger-release-report.txt`):

| Permissão | Exige formulário restrito no Play Console? | Conformidade verificada |
| :--- | :--- | :--- |
| `android.permission.POST_NOTIFICATIONS` | Não | Solicitada em tempo de execução (Android 13+) apenas no momento em que o usuário agenda um lembrete. |
| `android.permission.SCHEDULE_EXACT_ALARM` | Não | Permitida para apps de produtividade/lembretes; possui checagem `canScheduleExactAlarms()` e fallback gracioso para `setAndAllowWhileIdle()` em `ListaReminderScheduler.kt`. |
| `android.permission.RECEIVE_BOOT_COMPLETED` | Não | Usada apenas para reagendar lembretes futuros salvos localmente após reinicialização. |
| `android.permission.USE_EXACT_ALARM` | *(Restrita)* | **NÃO declarada** (verificado no manifesto mesclado). |
| `android.permission.INTERNET` | Não | **NÃO declarada** (confirma funcionamento 100% offline). |
| `com.google.android.gms.permission.AD_ID` | *(Declaração Ad ID)* | **NÃO declarada** (verificado no manifesto mesclado). |

---

## 10. Alerta de Política de Pagamentos — Tela "Sobre o sistema" (Donativos via PIX)

O arquivo `app/src/main/java/com/listaapp/ui/screens/SobreScreen.kt` exibe uma seção **Donativos** com chave PIX e botão **"Copiar chave PIX"**.

- **Posição da Política de Pagamentos do Google Play:** Contribuições voluntárias *peer-to-peer* / gorjetas ao desenvolvedor que **não desbloqueiam nenhum recurso, benefício ou conteúdo digital** no app podem se enquadrar na exceção de pagamentos P2P.
- **Risco prático na revisão:** Revisores automáticos e manuais do Google Play frequentemente sinalizam telas com PIX/doações externas por suspeita de contorno ao *Google Play Billing*, podendo atrasar ou rejeitar a primeira publicação.
- **Status atual na v1.0:**
  - O card `DonativosCard` em `SobreScreen.kt` foi mantido na v1.0 com o aviso explícito: *"A contribuição é 100% voluntária e não desbloqueia nenhum recurso extra — o Anotaí é totalmente gratuito e idêntico para todos os usuários."*
  - Caso o app seja sinalizado na revisão, use a justificativa abaixo no recurso (*Appeal*) — ou, se preferir eliminar o risco em uma revisão futura, remova o card na build da Play Store e mantenha o apoio apenas no GitHub/site externo:

```text
O aplicativo Anotaí é 100% gratuito, offline e não possui recursos pagos, planos premium, assinaturas, anúncios nem bens digitais desbloqueáveis. Todas as funcionalidades são idênticas para todos os usuários. A chave PIX exibida apenas como texto informativo na tela "Sobre o sistema" refere-se exclusivamente a uma contribuição voluntária opcional (gorjeta/apoio peer-to-peer ao autor de um projeto acadêmico), sem processamento de pagamento dentro do aplicativo e sem entrega de qualquer conteúdo, privilégio ou recurso digital em troca.
```
