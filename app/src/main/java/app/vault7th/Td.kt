package app.vault7th

import android.app.Application
import android.content.Context
import android.os.Build
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import kotlinx.coroutines.CancellableContinuation
import kotlinx.coroutines.channels.BufferOverflow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.suspendCancellableCoroutine
import org.drinkless.tdlib.Client
import org.drinkless.tdlib.TdApi
import java.io.File
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException

class TdException(val code: Int, message: String) : Exception(message)

sealed interface AuthState {
    data object Init : AuthState
    data object NeedCredentials : AuthState
    data object WaitPhone : AuthState
    data object WaitCode : AuthState
    data class WaitPassword(val hint: String) : AuthState
    data object Ready : AuthState
    data class Unsupported(val what: String) : AuthState
}

class Prefs(ctx: Context) {
    private val sp = ctx.getSharedPreferences("vault", Context.MODE_PRIVATE)
    var apiId: Int
        get() = sp.getInt("apiId", 0).let { if (it != 0) it else BuildConfig.TG_API_ID }
        set(v) = sp.edit().putInt("apiId", v).apply()
    var apiHash: String
        get() = (sp.getString("apiHash", "") ?: "").ifBlank { BuildConfig.TG_API_HASH }
        set(v) = sp.edit().putString("apiHash", v).apply()
    var chatId: Long
        get() = sp.getLong("chatId", 0L)
        set(v) = sp.edit().putLong("chatId", v).apply()
    /** Bloqueio do app (digital/rosto/padrão/PIN do aparelho). */
    var lockEnabled: Boolean
        get() = sp.getBoolean("lockOn", false)
        set(v) = sp.edit().putBoolean("lockOn", v).apply()
    /** Segundos em segundo plano antes de pedir de novo (0 = sempre). */
    var lockDelay: Int
        get() = sp.getInt("lockDelay", 60)
        set(v) = sp.edit().putInt("lockDelay", v).apply()
    /** Já passou pelas 3 telas de apresentação (mostradas só no primeiro acesso, antes do login). */
    var onboarded: Boolean
        get() = sp.getBoolean("onboarded", false)
        set(v) = sp.edit().putBoolean("onboarded", v).apply()
    var secureScreen: Boolean
        get() = sp.getBoolean("secureScreen", false)
        set(v) = sp.edit().putBoolean("secureScreen", v).apply()
    /** Versão nova: verificar ao abrir, mostrar janela e qual versão já foi dispensada. */
    var updateNotify: Boolean
        get() = sp.getBoolean("updNotify", true)
        set(v) = sp.edit().putBoolean("updNotify", v).apply()
    var updatePopup: Boolean
        get() = sp.getBoolean("updPopup", true)
        set(v) = sp.edit().putBoolean("updPopup", v).apply()
    var updateDismissed: String
        get() = sp.getString("updSkip", "") ?: ""
        set(v) = sp.edit().putString("updSkip", v).apply()
    /** Última versão que já gerou notificação (para não repetir). */
    var updateNotified: String
        get() = sp.getString("updNotified", "") ?: ""
        set(v) = sp.edit().putString("updNotified", v).apply()
    fun clearLegacyAi() { sp.edit().remove("aiMode").remove("geminiKey").apply() }
    /** Velocidade (estilo Nagram): mais downloads / envios ao mesmo tempo. Pode pesar a rede; vem desligado. */
    var speedDownload: Boolean
        get() = sp.getBoolean("speedDownload", false)
        set(v) = sp.edit().putBoolean("speedDownload", v).apply()
    /** Experimental: tocar vídeos e músicas enquanto baixam. */
    var streamMedia: Boolean
        get() = sp.getBoolean("streamMedia", false)
        set(v) = sp.edit().putBoolean("streamMedia", v).apply()
    var speedUpload: Boolean
        get() = sp.getBoolean("speedUpload", false)
        set(v) = sp.edit().putBoolean("speedUpload", v).apply()
    /** Pastas do aparelho (RELATIVE_PATH) cujo backup foi feito pela aba Buscar: continuam na lista, com a nuvem, até liberar o espaço. */
    var bkAlbums: Set<String>
        get() = sp.getStringSet("bkAlbums", emptySet())?.toSet() ?: emptySet()
        set(v) = sp.edit().putStringSet("bkAlbums", v.toSet()).apply()
    private var pinnedFoldersState by androidx.compose.runtime.mutableStateOf(sp.getStringSet("pinnedFolders", emptySet())?.toSet() ?: emptySet())
    /** Pastas do aparelho fixadas: aparecem primeiro na aba Buscar. */
    var pinnedFolders: Set<String>
        get() = pinnedFoldersState
        set(v) { pinnedFoldersState = v; sp.edit().putStringSet("pinnedFolders", v.toSet()).apply() }
    private var backedAlbumsState by androidx.compose.runtime.mutableStateOf(sp.getBoolean("showBackedAlbums", true))
    /** Mostra na seção "Álbuns" também os álbuns/pastas que já foram para o backup na nuvem (como no Google Fotos). */
    var showBackedAlbums: Boolean
        get() = backedAlbumsState
        set(v) { backedAlbumsState = v; sp.edit().putBoolean("showBackedAlbums", v).apply() }
    private var createdAlbumsState by androidx.compose.runtime.mutableStateOf(sp.getStringSet("createdAlbums", emptySet())?.toSet() ?: emptySet())
    /** Nomes dos álbuns criados pela pessoa (Galeria › selecionar › Criar álbum): só esses aparecem na seção "Álbuns" da aba Buscar. */
    var createdAlbums: Set<String>
        get() = createdAlbumsState
        set(v) { createdAlbumsState = v.toSet(); sp.edit().putStringSet("createdAlbums", v.toSet()).apply() }
    /** Backup automático só com Wi-Fi (em dados móveis fica esperando). */
    var syncWifiOnly: Boolean
        get() = sp.getBoolean("syncWifiOnly", false)
        set(v) = sp.edit().putBoolean("syncWifiOnly", v).apply()
    var syncEnabled: Boolean
        get() = sp.getBoolean("syncEnabled", true)
        set(v) = sp.edit().putBoolean("syncEnabled", v).apply()
    private var backupOffState by androidx.compose.runtime.mutableStateOf(sp.getStringSet("backupOff", emptySet())?.toSet() ?: emptySet())
    /** Pastas em que a pessoa desligou o backup: mostram a nuvem cortada, mesmo com tudo já enviado. */
    var backupOff: Set<String>
        get() = backupOffState
        set(v) { backupOffState = v.toSet(); sp.edit().putStringSet("backupOff", v.toSet()).apply() }
    private var autoBackupState by androidx.compose.runtime.mutableStateOf(sp.getString("autoBackupList", "").orEmpty().split('\n').filter { it.isNotEmpty() }.toSet())
    /** Pastas do aparelho (RELATIVE_PATH) com o botão "Backup" ligado, na ordem em que foram ligadas. */
    var autoBackup: Set<String>
        get() = autoBackupState
        set(v) { autoBackupState = v.toSet(); sp.edit().putString("autoBackupList", v.joinToString("\n")).apply() }
    /** JSON: [{"u": uri da pasta, "s": enviar só o que for mais novo que isso (ms)}] */
    var syncFolders: String
        get() = sp.getString("syncFolders", "") ?: ""
        set(v) = sp.edit().putString("syncFolders", v).apply()
    /** Como a aba Arquivos / Galeria foi deixada. */
    var filesGrid: Boolean
        get() = sp.getBoolean("filesGrid", false)
        set(v) = sp.edit().putBoolean("filesGrid", v).apply()
    var filesSort: Int
        get() = sp.getInt("filesSort", 0)
        set(v) = sp.edit().putInt("filesSort", v).apply()
    var filesAsc: Boolean
        get() = sp.getBoolean("filesAsc", false)
        set(v) = sp.edit().putBoolean("filesAsc", v).apply()
    /** Visual da aba Arquivos por local: "estilo,zoomLista,colunas" (estilo 0 compacto, 1 detalhado, 2 grade). Chave: caminho da pasta. */
    fun viewFor(key: String): IntArray? = sp.getString("fv:$key", null)?.split(",")?.mapNotNull { it.toIntOrNull() }?.takeIf { it.size == 3 }?.toIntArray()
    fun setViewFor(key: String, v: IntArray) { sp.edit().putString("fv:$key", v.joinToString(",")).apply() }
    var filesCompact: Boolean
        get() = sp.getBoolean("filesCompact", false)
        set(v) = sp.edit().putBoolean("filesCompact", v).apply()
    var filesCols: Int
        get() = sp.getInt("filesCols", 3)
        set(v) = sp.edit().putInt("filesCols", v).apply()
    var trashGrid: Boolean
        get() = sp.getBoolean("trashGrid", false)
        set(v) = sp.edit().putBoolean("trashGrid", v).apply()
    /** Colunas (zoom de pinça) lembradas por card da aba Buscar. */
    fun colsFor(key: String): Int? = sp.getInt("gc:$key", 0).takeIf { it in 2..7 }
    fun setColsFor(key: String, v: Int) { sp.edit().putInt("gc:$key", v).apply() }
    var galleryCols: Int
        get() = sp.getInt("galleryCols", 4)
        set(v) = sp.edit().putInt("galleryCols", v).apply()
    /** Cor de destaque em ARGB; 0 = "Padrão" (Lavanda). */
    var accent: Int
        get() {
            val c: Int = sp.getInt("accent", 0)
            return if (c == 0xFFA884FF.toInt()) 0 else c
        }
        set(v) = sp.edit().putInt("accent", v).apply()
    private var themeState by androidx.compose.runtime.mutableIntStateOf(sp.getInt("theme", 0))
    /** 0 = automático (sistema), 1 = escuro, 2 = branco (claro) */
    var theme: Int
        get() = themeState
        set(v) { themeState = v; sp.edit().putInt("theme", v).apply() }

    private var amoledState by androidx.compose.runtime.mutableStateOf(sp.getBoolean("amoled", true))
    /** Modo AMOLED: no tema escuro o fundo é preto puro; desligado, usa um cinza bem escuro. */
    var amoled: Boolean
        get() = amoledState
        set(v) { amoledState = v; sp.edit().putBoolean("amoled", v).apply() }

    private var fontModeState by androidx.compose.runtime.mutableIntStateOf(sp.getInt("fontMode", 0))
    /** 0 = padrão do sistema, 1 = serifada, 2 = monoespaçada, 3 = arquivo escolhido pela pessoa. */
    var fontMode: Int
        get() = fontModeState
        set(v) { fontModeState = v; sp.edit().putInt("fontMode", v).apply() }

    /** Sobe quando o arquivo da fonte personalizada é trocado (força recarregar). */
    var fontRev by androidx.compose.runtime.mutableIntStateOf(0)

    private var mosaicState by androidx.compose.runtime.mutableStateOf(sp.getBoolean("galleryMosaic", false))
    /** Exibição da Galeria: false = grade quadrada, true = Mosaico (linhas justificadas, respeitando a proporção de cada foto). */
    var galleryMosaic: Boolean
        get() = mosaicState
        set(v) { mosaicState = v; sp.edit().putBoolean("galleryMosaic", v).apply() }

    private var storyCardsState by androidx.compose.runtime.mutableStateOf(sp.getBoolean("storyCards", true))
    /** Aparência: cartões de história no topo da Galeria. */
    private var storyOrderState by androidx.compose.runtime.mutableStateOf(sp.getString("storyOrder", "").orEmpty())
    var storyOrder: String
        get() = storyOrderState
        set(v) { storyOrderState = v; sp.edit().putString("storyOrder", v).apply() }
    private var storyOffState by androidx.compose.runtime.mutableStateOf(sp.getStringSet("storyOff", emptySet())?.toSet() ?: emptySet())
    var storyOff: Set<String>
        get() = storyOffState
        set(v) { storyOffState = v.toSet(); sp.edit().putStringSet("storyOff", v.toSet()).apply() }
    var storyCards: Boolean
        get() = storyCardsState
        set(v) { storyCardsState = v; sp.edit().putBoolean("storyCards", v).apply() }

    private var liteModeState by androidx.compose.runtime.mutableIntStateOf(sp.getInt("liteMode", 0))
    /** 0 = automático (economia de bateria / aparelho fraco), 1 = sempre leve, 2 = nunca. */
    var liteMode: Int
        get() = liteModeState
        set(v) { liteModeState = v; sp.edit().putInt("liteMode", v).apply() }
}

class TdService(private val app: Application, private val prefs: Prefs) {
    companion object {
        init {
            System.loadLibrary("tdjni")
        }
    }

    @Volatile private var client: Client? = null
    val auth = MutableStateFlow<AuthState>(AuthState.Init)
    val updates = MutableSharedFlow<TdApi.Object>(extraBufferCapacity = 512, onBufferOverflow = BufferOverflow.DROP_OLDEST)

    @Synchronized
    fun start() {
        if (prefs.apiId == 0 || prefs.apiHash.isBlank()) {
            auth.value = AuthState.NeedCredentials
            return
        }
        if (client != null) return
        try {
            Client.execute(TdApi.SetLogVerbosityLevel().apply { newVerbosityLevel = 1 })
        } catch (_: Throwable) {
        }
        auth.value = AuthState.Init
        client = Client.create(Client.ResultHandler { onUpdate(it) }, null, null)
    }

    private fun onUpdate(o: TdApi.Object) {
        if (o is TdApi.UpdateAuthorizationState) handleAuth(o.authorizationState) else updates.tryEmit(o)
    }

    private fun handleAuth(s: TdApi.AuthorizationState) {
        when (s) {
            is TdApi.AuthorizationStateWaitTdlibParameters -> {
                val p = TdApi.SetTdlibParameters()
                p.useTestDc = false
                p.databaseDirectory = File(app.filesDir, "td").absolutePath
                p.filesDirectory = File(app.filesDir, "tdfiles").absolutePath
                p.databaseEncryptionKey = ByteArray(0)
                p.useFileDatabase = true
                p.useChatInfoDatabase = true
                p.useMessageDatabase = true
                p.useSecretChats = false
                p.apiId = prefs.apiId
                p.apiHash = prefs.apiHash
                p.systemLanguageCode = "pt"
                p.deviceModel = Build.MODEL ?: "Android"
                p.systemVersion = Build.VERSION.RELEASE ?: ""
                p.applicationVersion = "1.2.1"
                client?.send(p, Client.ResultHandler { r ->
                    if (r is TdApi.Error) auth.value = AuthState.Unsupported(tr(R.string.tdlib_error_x, r.message))
                })
            }
            is TdApi.AuthorizationStateWaitPhoneNumber -> auth.value = AuthState.WaitPhone
            is TdApi.AuthorizationStateWaitCode -> auth.value = AuthState.WaitCode
            is TdApi.AuthorizationStateWaitPassword -> auth.value = AuthState.WaitPassword(s.passwordHint ?: "")
            is TdApi.AuthorizationStateReady -> auth.value = AuthState.Ready
            is TdApi.AuthorizationStateLoggingOut, is TdApi.AuthorizationStateClosing -> Unit
            is TdApi.AuthorizationStateClosed -> {
                client = null
                auth.value = AuthState.Init
                start()
            }
            else -> auth.value = AuthState.Unsupported(s.javaClass.simpleName)
        }
    }

    suspend fun <T : TdApi.Object> call(fn: TdApi.Function<T>): T =
        suspendCancellableCoroutine { c: CancellableContinuation<T> ->
            val cl = client
            if (cl == null) {
                c.resumeWithException(IllegalStateException(tr(R.string.tdlib_not_started)))
            } else {
                cl.send(fn, Client.ResultHandler { r ->
                    if (r is TdApi.Error) {
                        val fname = fn.javaClass.simpleName
                        if (r.code != 404 && r.code != 429 && !fname.contains("Authentication")) AppLog.error("Erro do Telegram em $fname", "${r.code}: ${r.message}")
                        c.resumeWithException(TdException(r.code, r.message ?: "erro"))
                    } else {
                        @Suppress("UNCHECKED_CAST")
                        c.resume(r as T)
                    }
                })
            }
        }

    suspend fun setCredentials(id: Int, hash: String) {
        prefs.apiId = id
        prefs.apiHash = hash.trim()
        if (client != null) runCatching { call(TdApi.Close()) } else start()
    }

    suspend fun sendPhone(phone: String) {
        call(TdApi.SetAuthenticationPhoneNumber().apply { phoneNumber = phone.trim(); settings = null })
    }

    suspend fun sendCode(code: String) {
        call(TdApi.CheckAuthenticationCode().apply { this.code = code.trim() })
    }

    suspend fun sendPassword(pw: String) {
        call(TdApi.CheckAuthenticationPassword().apply { password = pw })
    }

    suspend fun resetCredentials() {
        prefs.apiId = 0
        prefs.apiHash = ""
        call(TdApi.Close())
    }

    suspend fun logout() {
        prefs.chatId = 0L
        call(TdApi.LogOut())
    }
}
