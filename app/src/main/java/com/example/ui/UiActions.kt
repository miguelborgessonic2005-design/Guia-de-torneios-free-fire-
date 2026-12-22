package com.example.ui

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast

object UiActions {

    fun openSafeLink(context: Context, rawUrl: String) {
        val url = rawUrl.trim()
        if (!url.startsWith("https://")) {
            Toast.makeText(
                context,
                "Link bloqueado por segurança (precisa ser HTTPS).",
                Toast.LENGTH_SHORT
            ).show()
            return
        }
        try {
            val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url)).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
        } catch (_: Exception) {
            Toast.makeText(
                context,
                "Não foi possível abrir o link neste aparelho.",
                Toast.LENGTH_SHORT
            ).show()
        }
    }

    fun copyLink(context: Context, rawUrl: String) {
        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
        clipboard?.setPrimaryClip(ClipData.newPlainText("Link de inscrição", rawUrl.trim()))
        Toast.makeText(context, "Link copiado!", Toast.LENGTH_SHORT).show()
    }

    fun shareTournament(
        context: Context,
        title: String,
        prizeLabel: String,
        dateLabel: String,
        url: String
    ) {
        val message = buildString {
            append("🔥 $title\n")
            append("💰 Prêmio: $prizeLabel\n")
            append("📅 $dateLabel\n")
            append("🔗 Inscrição direta: $url\n")
            append("\nEnviado via Guia FF Campeonatos")
        }
        try {
            val sendIntent = Intent(Intent.ACTION_SEND).apply {
                type = "text/plain"
                putExtra(Intent.EXTRA_TEXT, message)
            }
            context.startActivity(Intent.createChooser(sendIntent, "Compartilhar torneio"))
        } catch (_: Exception) {
            Toast.makeText(context, "Não foi possível compartilhar agora.", Toast.LENGTH_SHORT).show()
        }
    }
}
