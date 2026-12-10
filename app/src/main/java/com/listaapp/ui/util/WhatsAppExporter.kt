package com.listaapp.ui.util

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import com.listaapp.domain.model.ItemLista
import com.listaapp.domain.model.Lista

private const val WHATSAPP_PACKAGE = "com.whatsapp"
private const val WHATSAPP_BUSINESS_PACKAGE = "com.whatsapp.w4b"
private const val SEPARADOR_TITULO = "───────────────"

enum class ResultadoExportacao {
    ABRIU_WHATSAPP,
    ABRIU_COMPARTILHAMENTO_PADRAO,
    ERRO
}

object WhatsAppExporter {

    fun formatarListaParaWhatsApp(
        lista: Lista,
        pendentes: List<ItemLista>,
        concluidos: List<ItemLista>
    ): String {
        val total = pendentes.size + concluidos.size
        return buildString {
            append("*").append(lista.nome.trim()).append("*")
            append("\n").append(SEPARADOR_TITULO)

            if (total == 0) {
                append("\n_Nenhum item na lista._")
                return@buildString
            }

            if (pendentes.isNotEmpty()) {
                append("\n")
                pendentes.forEachIndexed { index, item ->
                    if (index > 0) append("\n")
                    append("⬜ ").append(item.descricao.trim())
                }
            }

            if (concluidos.isNotEmpty()) {
                if (pendentes.isEmpty()) {
                    append("\n_Todas concluídas (${concluidos.size}/$total)_\n\n")
                } else {
                    append("\n\n_Concluídas (${concluidos.size}/$total):_\n")
                }
                concluidos.forEachIndexed { index, item ->
                    if (index > 0) append("\n")
                    append("✅ ~").append(item.descricao.trim()).append("~")
                }
            }
        }
    }

    fun exportarParaWhatsApp(
        context: Context,
        lista: Lista,
        pendentes: List<ItemLista>,
        concluidos: List<ItemLista>
    ): ResultadoExportacao {
        val mensagem = formatarListaParaWhatsApp(lista, pendentes, concluidos)
        val whatsAppInstalado = pacoteDisponivel(context, WHATSAPP_PACKAGE)
        val businessInstalado = pacoteDisponivel(context, WHATSAPP_BUSINESS_PACKAGE)

        return try {
            when {
                whatsAppInstalado && businessInstalado -> {
                    val waIntent = criarIntentTexto(mensagem, WHATSAPP_PACKAGE)
                    val businessIntent = criarIntentTexto(mensagem, WHATSAPP_BUSINESS_PACKAGE)
                    val chooser = Intent.createChooser(waIntent, "Exportar para WhatsApp").apply {
                        putExtra(Intent.EXTRA_INITIAL_INTENTS, arrayOf(businessIntent))
                    }
                    context.startActivity(chooser)
                    ResultadoExportacao.ABRIU_WHATSAPP
                }
                whatsAppInstalado -> {
                    context.startActivity(criarIntentTexto(mensagem, WHATSAPP_PACKAGE))
                    ResultadoExportacao.ABRIU_WHATSAPP
                }
                businessInstalado -> {
                    context.startActivity(criarIntentTexto(mensagem, WHATSAPP_BUSINESS_PACKAGE))
                    ResultadoExportacao.ABRIU_WHATSAPP
                }
                else -> {
                    val fallback = Intent.createChooser(
                        criarIntentTexto(mensagem, targetPackage = null),
                        "Compartilhar lista"
                    )
                    context.startActivity(fallback)
                    ResultadoExportacao.ABRIU_COMPARTILHAMENTO_PADRAO
                }
            }
        } catch (_: ActivityNotFoundException) {
            ResultadoExportacao.ERRO
        }
    }

    private fun criarIntentTexto(mensagem: String, targetPackage: String?): Intent {
        return Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_TEXT, mensagem)
            if (targetPackage != null) {
                setPackage(targetPackage)
            }
        }
    }

    private fun pacoteDisponivel(context: Context, packageName: String): Boolean {
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            setPackage(packageName)
        }
        return intent.resolveActivity(context.packageManager) != null
    }
}
