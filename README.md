# Anotaí — Lista de Tarefas Android

Aplicativo Android nativo desenvolvido em **Kotlin** e **Jetpack Compose** para criar, organizar e acompanhar listas de tarefas, compras e compromissos do dia a dia de forma simples, leve e totalmente offline.

> **Projeto acadêmico** criado com auxílio de IA e orquestrado pelo desenvolvedor **Emerson Bilieri**.

---

## Funcionalidades

### Gestão de Listas
- **Criar, renomear e excluir listas** com validação de entrada via *bottom sheet* e diálogo de confirmação para exclusão.
- **Agendamento de execução com notificação única**: defina data e hora para executar uma lista (com atalhos rápidos e seletores Material 3) e receba **uma única notificação discreta** no horário agendado, com permissão solicitada apenas no momento do agendamento, abertura direta da lista ao tocar no aviso e reagendamento automático após reinicialização do aparelho.
- **Resumo e progresso**: exibe o total de listas, quantidade de tarefas pendentes, barra de progresso individual e data amigável de criação.
- **Ordenação de listas**: alterne rapidamente entre **Recentes** e **A–Z**.
- **Menu principal**: acesso direto à tela **Sobre o sistema** pela barra superior.

### Gestão de Itens da Lista
- **Adicionar, editar e concluir tarefas**: marcação animada de conclusão, indicador de progresso geral da lista e seção expansível/recolhível de **Concluídas**.
- **Prevenção de itens duplicados**: bloqueia a inserção, edição e restauração de tarefas duplicadas na mesma lista (comparação normalizada sem diferenciar maiúsculas/minúsculas ou espaços extras), com feedback em tempo real no campo de texto diferenciando itens pendentes e concluídos.
- **Exclusão com desfazer**: exclusão via menu do item ou gesto *swipe-to-dismiss* acompanhada de `Snackbar` com ação **Desfazer**.
- **Ordenação persistida por lista**: escolha entre **Manual**, **A–Z** (ordenação alfabética `pt-BR`) e **Recentes**, com o critério salvo no banco de dados para cada lista.
- **Reordenação manual**: reorganize tarefas pendentes arrastando e soltando (*drag-and-drop* com resposta tátil e rolagem automática nas bordas) ou pelas opções **Mover para cima / Mover para baixo**, com gravação transacional no Room.

### Exportação para WhatsApp
- **Compartilhamento formatado**: exporta a lista com tarefas pendentes e concluídas respeitando a ordenação salva da lista.
- **Suporte inteligente**: detecta **WhatsApp** e **WhatsApp Business** (permitindo escolher quando ambos estão instalados) e usa o compartilhamento padrão do Android caso não estejam disponíveis.

### Interface e Tela Sobre o Sistema
- **Tela de abertura animada** (*LaunchScreen*).
- **Material Design 3** com paleta **Verde Sálvia**, suporte a **Modo Claro e Modo Escuro** e layout *edge-to-edge*.
- **Tela Sobre o sistema**: apresenta a versão do aplicativo, breve descrição, informações do projeto acadêmico e seção de donativos com cópia rápida da chave PIX.

---

## Tecnologias Utilizadas

| Categoria | Tecnologia / Biblioteca | Versão |
| :--- | :--- | :--- |
| Linguagem | Kotlin (JVM Toolchain 21) | `2.3.10` |
| Interface (UI) | Jetpack Compose (Compose BOM) + Material 3 | `2026.03.00` |
| Ícones | Material Icons Extended | via Compose BOM |
| Navegação | Navigation Compose | `2.9.7` |
| Arquitetura / Estado | MVVM, Lifecycle ViewModel & Runtime Compose | `2.10.0` |
| Assincronismo | Kotlin Coroutines & StateFlow | `1.10.2` |
| Banco de Dados Local | Room (`room-runtime`, `room-ktx`) + SQLite | `2.8.4` |
| Geração de Código | KSP (Kotlin Symbol Processing) | `2.3.6` |
| Build | Android Gradle Plugin / Gradle | `9.5.3` / `9.9.3` |
| SDK Android | `minSdk 26` · `targetSdk 36` · `compileSdk 36` | Android 8.0+ |

---

## Arquitetura e Estrutura do Projeto

O aplicativo segue uma arquitetura em camadas inspirada em **MVVM + Repository**, separando persistência, domínio e interface:

```text
app/src/main/java/com/listaapp/
├── AnotaiApp.kt                      # Inicialização lazy do banco, notificações e repositórios
├── MainActivity.kt                   # Activity principal com edge-to-edge e tema Compose
├── data/
│   ├── database/
│   │   ├── ListaDatabase.kt          # RoomDatabase (v3 com MIGRATION_1_2 e MIGRATION_2_3)
│   │   ├── dao/
│   │   │   ├── ListaDao.kt           # Consultas de listas, contagem, ordenação e agendamento
│   │   │   └── ItemListaDao.kt       # CRUD transacional, anti-duplicidade e reordenação
│   │   └── entity/
│   │       ├── ListaEntity.kt        # Tabela `listas` (id, nome, dataCriacao, ordenacao, dataExecucao, notificacaoEnviada)
│   │       └── ItemListaEntity.kt    # Tabela `itens_lista` (FK CASCADE -> listas.id)
│   ├── mapper/                       # Conversões Entity <-> Domain
│   └── repository/                   # Abstração de acesso aos dados (Lista / ItemLista)
├── domain/
│   └── model/
│       ├── Lista.kt                  # Modelo de domínio de lista e cálculo de progresso
│       ├── ItemLista.kt              # Modelo de item e normalização de descrição
│       └── OrdenacaoItem.kt          # Enum de ordenação e comparadores determinísticos
├── notifications/
│   ├── NotificationHelper.kt         # Canal de notificação e disparo não abusivo (auto-cancel, alerta único)
│   ├── ListaReminderScheduler.kt     # Agendamento via AlarmManager e recuperação pós-boot
│   ├── ListaReminderReceiver.kt      # Disparo único atômico com supressão se tudo já estiver concluído
│   └── BootReceiver.kt               # Reagendamento de lembretes futuros após reinicialização
└── ui/
    ├── components/                   # InputBottomSheet, AgendamentoBottomSheet, ConfirmDialog, EmptyState, DragState
    ├── navigation/                   # Rotas (Screen) e ListaNavHost com transições
    ├── screens/                      # LaunchScreen, HomeScreen, DetalhesListaScreen, SobreScreen
    ├── theme/                        # Paleta Verde Sálvia (claro/escuro), tipografia e formas
    ├── util/                         # Formatação amigável de datas e WhatsAppExporter
    └── viewmodel/                    # ListaViewModel e ItemListaViewModel
```

### Banco de Dados (Room)
- **`listas`**: armazena `id`, `nome`, `dataCriacao`, `ordenacao` (`MANUAL`, `NOME_ASC`, `RECENTES`), `dataExecucao` (nullable) e `notificacaoEnviada`.
- **`itens_lista`**: armazena `id`, `listaId` (chave estrangeira com `ON DELETE CASCADE`), `descricao`, `concluido`, `ordem` e `dataCriacao`.
- **Migração `1 → 2`**: adiciona a coluna `ordenacao` com valor padrão `'MANUAL'` preservando todos os dados existentes.
- **Migração `2 → 3`**: adiciona as colunas `dataExecucao` (`INTEGER DEFAULT NULL`) e `notificacaoEnviada` (`INTEGER NOT NULL DEFAULT 0`) preservando todos os dados existentes.

---

## Como Executar o Projeto

### Pré-requisitos
- **Android Studio** atualizado (compatível com AGP `9.5.3`).
- **JDK 21**.
- **Android SDK 36** instalado.

### Passos
1. Clone o repositório e abra a pasta do projeto no Android Studio (ou use o terminal na raiz do projeto).
2. Compile o APK de debug:

```bash
# Linux / macOS
./gradlew :app:assembleDebug
```

```powershell
# Windows (PowerShell)
.\gradlew.bat :app:assembleDebug
```

3. Instale e execute em um emulador ou dispositivo Android (API 26+).

---

## Autor

Projeto acadêmico criado com auxílio de IA e orquestrado pelo desenvolvedor **Emerson Bilieri**.

---

## Donativos

Este é um projeto acadêmico criado com auxílio de IA e orquestrado pelo desenvolvedor. Se o aplicativo foi útil para você e quiser contribuir com os custos dos tokens de IA utilizados no desenvolvimento e evolução do sistema, qualquer contribuição via PIX é muito bem-vinda!

- **Chave PIX (E-mail):** `ebilieri@gmail.com`
