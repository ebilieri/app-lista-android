# Política de Privacidade — Anotaí

**Última atualização:** Dezembro de 2026  
**Aplicativo:** Anotaí (`br.com.ebilieri.anotai`)  
**Desenvolvedor:** Emerson Bilieri  
**Contato:** ebilieri@gmail.com

---

## 1. Coleta e uso de dados

O **Anotaí** foi desenvolvido para funcionar **100% offline** e respeitar integralmente a sua privacidade.

- **Não coletamos dados pessoais** (como nome, e-mail, telefone, localização, contatos, fotos ou identificadores de dispositivo/publicidade).
- **Não enviamos dados para servidores externos**, não exigimos criação de conta e não utilizamos serviços de análise (*analytics*), telemetria ou rastreamento.
- **Não exibimos anúncios** nem integramos SDKs de publicidade ou de terceiros que coletem dados do usuário.

## 2. Armazenamento local

Todas as informações criadas por você — nomes de listas, descrições de tarefas, status de conclusão, preferências de ordenação e datas/horários de lembretes agendados — são armazenadas **exclusivamente no banco de dados local do seu dispositivo** (SQLite/Room).

O desenvolvedor não possui acesso, cópia ou visibilidade sobre qualquer conteúdo salvo no aplicativo.

## 3. Permissões do sistema utilizadas

O **Anotaí** solicita apenas as permissões estritamente necessárias para o funcionamento de seus recursos locais:

- **Notificações (`POST_NOTIFICATIONS`, Android 13+):** solicitada somente quando você opta por agendar um lembrete para uma lista, utilizada exclusivamente para exibir uma única notificação local no horário escolhido.
- **Agendamento de alarmes (`SCHEDULE_EXACT_ALARM`):** utilizada para disparar lembretes locais com precisão na data e hora configuradas por você. Caso não esteja habilitada no sistema, o aplicativo utiliza agendamento padrão do Android sem coletar dados.
- **Execução após reinicialização (`RECEIVE_BOOT_COMPLETED`):** utilizada apenas para reagendar localmente os lembretes futuros salvos no seu aparelho caso o dispositivo seja reiniciado ou tenha o horário/fuso alterado.
- **Consulta limitada de aplicativos instalados (`<queries>`):** limitada estritamente à verificação da presença do WhatsApp (`com.whatsapp`) e WhatsApp Business (`com.whatsapp.w4b`) para direcionar a exportação quando você aciona o botão de compartilhar. Nenhuma lista de aplicativos instalados é coletada, armazenada ou transmitida.
- **Área de transferência (*Clipboard*):** utilizada exclusivamente em modo de **escrita** quando você toca explicitamente no botão de copiar a chave PIX na tela *Sobre o sistema*. O aplicativo nunca lê o conteúdo da sua área de transferência.

## 4. Compartilhamento voluntário

O aplicativo oferece uma opção manual para exportar o texto formatado de uma lista para o WhatsApp, WhatsApp Business ou outros aplicativos de compartilhamento instalados no seu dispositivo.

O conteúdo só é compartilhado quando você toca explicitamente na opção de exportar e confirma o envio no aplicativo escolhido. A partir desse momento, o tratamento da mensagem enviada segue a política de privacidade do aplicativo destinatário.

## 5. Contribuições voluntárias

A tela *Sobre o sistema* apresenta informações do projeto acadêmico e a chave PIX do desenvolvedor para eventuais contribuições voluntárias realizadas fora do aplicativo. O **Anotaí** não processa pagamentos dentro do aplicativo, não solicita dados bancários nem coleta qualquer dado financeiro do usuário. Todas as funcionalidades do aplicativo são gratuitas e idênticas para todos os usuários.

## 6. Backup do sistema Android

Caso o recurso de backup automático do sistema Android (`allowBackup`) esteja habilitado nas configurações do seu aparelho, o próprio sistema operacional poderá realizar backup dos dados locais do aplicativo na sua conta Google, conforme as configurações de privacidade e backup escolhidas por você no Android.

## 7. Exclusão de dados

Você tem controle total sobre seus dados a qualquer momento:

- Pode excluir tarefas individuais, remover agendamentos ou apagar listas completas diretamente no aplicativo.
- Pode apagar todos os dados definitivamente limpando o armazenamento do aplicativo nas configurações do Android ou desinstalando o **Anotaí**.

## 8. Público-alvo e crianças

O **Anotaí** é um aplicativo de produtividade voltado ao público geral com idade a partir de 13 anos e não é direcionado a crianças. O aplicativo não coleta nenhum tipo de dado pessoal de usuários de nenhuma faixa etária.

## 9. Alterações nesta política

Esta Política de Privacidade pode ser atualizada caso novas funcionalidades que alterem o tratamento de dados sejam adicionadas em versões futuras. Qualquer alteração será publicada nesta página com a data atualizada.

## 10. Contato

Em caso de dúvidas, solicitações ou sugestões sobre esta Política de Privacidade ou sobre o aplicativo **Anotaí**, entre em contato pelo e-mail:

- **E-mail:** ebilieri@gmail.com
