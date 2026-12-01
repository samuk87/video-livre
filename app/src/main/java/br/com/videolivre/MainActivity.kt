package br.com.videolivre

import android.app.Activity
import android.app.DownloadManager
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.net.Uri
import android.os.Bundle
import android.os.Environment
import android.view.Gravity
import android.view.View
import android.view.inputmethod.InputMethodManager
import android.widget.*

class MainActivity : Activity() {
    private val bg = Color.rgb(15, 17, 22)
    private val panel = Color.rgb(29, 32, 40)
    private val white = Color.rgb(245, 246, 250)
    private val muted = Color.rgb(164, 171, 184)
    private val red = Color.rgb(229, 57, 53)
    private lateinit var urlInput: EditText
    private lateinit var status: TextView
    private lateinit var quality: Spinner

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        buildScreen()
        if (intent?.action == Intent.ACTION_SEND) {
            val shared = intent.getStringExtra(Intent.EXTRA_TEXT)
            if (!shared.isNullOrBlank()) urlInput.setText(shared)
        }
    }

    private fun buildScreen() {
        val scroll = ScrollView(this).apply { setBackgroundColor(bg) }
        val page = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(22), dp(30), dp(22), dp(24))
        }
        scroll.addView(page)
        setContentView(scroll)

        val header = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
        }
        val logo = TextView(this).apply {
            text = "▶"
            textSize = 23f
            setTextColor(Color.WHITE)
            gravity = Gravity.CENTER
            setBackgroundColor(red)
            setPadding(dp(12), dp(8), dp(12), dp(8))
        }
        header.addView(logo)
        val brand = TextView(this).apply {
            text = "  VÍDEO LIVRE"
            textSize = 19f
            setTextColor(white)
            typeface = android.graphics.Typeface.DEFAULT_BOLD
        }
        header.addView(brand)
        page.addView(header)

        val title = TextView(this).apply {
            text = "Seus vídeos,\nmais acessíveis."
            textSize = 29f
            setTextColor(white)
            typeface = android.graphics.Typeface.DEFAULT_BOLD
            setPadding(0, dp(34), 0, dp(8))
        }
        page.addView(title)
        page.addView(label("Baixe arquivos de vídeo e áudio de fontes que autorizam o download."))

        val card = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(16), dp(18), dp(16), dp(18))
            setBackgroundColor(panel)
        }
        val cardParams = LinearLayout.LayoutParams(-1, -2).apply { topMargin = dp(28) }
        page.addView(card, cardParams)
        card.addView(label("LINK DO VÍDEO OU ARQUIVO"))
        urlInput = EditText(this).apply {
            hint = "https://exemplo.com/video.mp4"
            setHintTextColor(muted)
            setTextColor(white)
            textSize = 15f
            singleLine = true
            setPadding(dp(12), dp(12), dp(12), dp(12))
            setBackgroundColor(Color.rgb(42, 46, 56))
        }
        val inputParams = LinearLayout.LayoutParams(-1, dp(54)).apply { topMargin = dp(10) }
        card.addView(urlInput, inputParams)

        val paste = button("COLAR LINK", panel, white)
        val pasteParams = LinearLayout.LayoutParams(-1, dp(46)).apply { topMargin = dp(10) }
        card.addView(paste, pasteParams)
        paste.setOnClickListener {
            val cm = getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
            val clip: ClipData? = cm.primaryClip
            if (clip != null && clip.itemCount > 0) urlInput.setText(clip.getItemAt(0).coerceToText(this))
            else showStatus("A área de transferência está vazia.")
        }

        card.addView(label("QUALIDADE / FORMATO").apply { setPadding(0, dp(18), 0, dp(6)) })
        quality = Spinner(this).apply {
            adapter = ArrayAdapter(this@MainActivity, android.R.layout.simple_spinner_dropdown_item,
                listOf("Original (recomendado)", "MP4 — se fornecido pela fonte", "MP3 — se fornecido pela fonte"))
        }
        card.addView(quality)

        val download = button("BAIXAR ARQUIVO", red, Color.WHITE)
        val downloadParams = LinearLayout.LayoutParams(-1, dp(52)).apply { topMargin = dp(18) }
        card.addView(download, downloadParams)
        download.setOnClickListener { startDownload() }

        val yt = button("ABRIR LINK DO YOUTUBE", Color.rgb(48, 51, 60), white)
        val ytParams = LinearLayout.LayoutParams(-1, dp(48)).apply { topMargin = dp(12) }
        page.addView(yt, ytParams)
        yt.setOnClickListener {
            val raw = urlInput.text.toString().trim()
            if (raw.isBlank()) showStatus("Cole primeiro um link do YouTube.")
            else if (isYoutube(raw)) openYoutube(raw)
            else showStatus("O link informado não parece ser do YouTube.")
        }

        val info = TextView(this).apply {
            text = "COMO FUNCIONA\n• Links do YouTube são abertos no app oficial.\n• Para baixar, use um link direto de arquivo (por exemplo, .mp4 ou .mp3) cuja fonte permita o download.\n• O app não remove proteções nem contorna restrições de plataformas."
            textSize = 13f
            setTextColor(muted)
            setLineSpacing(dp(5).toFloat(), 1f)
            setPadding(0, dp(24), 0, dp(10))
        }
        page.addView(info)
        status = TextView(this).apply {
            textSize = 14f
            setTextColor(Color.rgb(255, 204, 128))
            setPadding(0, dp(12), 0, dp(8))
        }
        page.addView(status)
    }

    private fun startDownload() {
        val raw = urlInput.text.toString().trim()
        val uri = try { Uri.parse(raw) } catch (_: Exception) { null }
        if (uri == null || (uri.scheme != "https" && uri.scheme != "http") || uri.host.isNullOrBlank()) {
            showStatus("Informe um endereço HTTP ou HTTPS válido.")
            return
        }
        if (isYoutube(raw)) {
            openYoutube(raw)
            showStatus("O YouTube foi aberto. Este app não baixa vídeos dessa plataforma.")
            return
        }
        try {
            val request = DownloadManager.Request(uri)
                .setTitle(uri.lastPathSegment?.takeIf { it.isNotBlank() } ?: "Vídeo baixado")
                .setDescription("Download solicitado pelo Vídeo Livre")
                .setNotificationVisibility(DownloadManager.Request.VISIBILITY_VISIBLE_NOTIFY_COMPLETED)
                .setDestinationInExternalPublicDir(Environment.DIRECTORY_DOWNLOADS,
                    safeFilename(uri.lastPathSegment ?: "arquivo-video"))
                .setAllowedOverMetered(true)
                .setAllowedOverRoaming(false)
            val manager = getSystemService(DOWNLOAD_SERVICE) as DownloadManager
            manager.enqueue(request)
            hideKeyboard()
            showStatus("Download iniciado. Acompanhe a notificação do Android.")
        } catch (e: Exception) {
            showStatus("Não foi possível iniciar: ${e.localizedMessage ?: "erro desconhecido"}")
        }
    }

    private fun safeFilename(name: String): String =
        name.substringAfterLast('/').substringBefore('?').replace(Regex("[^A-Za-z0-9._-]"), "_")
            .ifBlank { "arquivo-video" }

    private fun isYoutube(value: String): Boolean {
        val host = try { Uri.parse(value).host?.lowercase() ?: "" } catch (_: Exception) { "" }
        return host == "youtu.be" || host == "youtube.com" ||
            host.endsWith(".youtube.com") || host == "youtube-nocookie.com" ||
            host.endsWith(".youtube-nocookie.com")
    }

    private fun openYoutube(value: String) {
        val intent = Intent(Intent.ACTION_VIEW, Uri.parse(value)).apply {
            setPackage("com.google.android.youtube")
        }
        try { startActivity(intent) }
        catch (_: Exception) { startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(value))) }
    }

    private fun hideKeyboard() {
        (getSystemService(INPUT_METHOD_SERVICE) as InputMethodManager)
            .hideSoftInputFromWindow(urlInput.windowToken, 0)
    }

    private fun showStatus(message: String) { status.text = message }

    private fun label(text: String) = TextView(this).apply {
        this.text = text
        textSize = 12f
        setTextColor(muted)
    }

    private fun button(text: String, color: Int, textColor: Int) = TextView(this).apply {
        this.text = text
        textSize = 13f
        typeface = android.graphics.Typeface.DEFAULT_BOLD
        gravity = Gravity.CENTER
        setTextColor(textColor)
        setBackgroundColor(color)
        isClickable = true
        isFocusable = true
    }

    private fun dp(value: Int): Int = (value * resources.displayMetrics.density).toInt()
}
