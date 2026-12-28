package app.vault7th

import org.json.JSONObject
import java.security.SecureRandom

/**
 * Formato do Heaven Cloud ("hv1"): tudo que o app guarda sobre um arquivo ou pasta fica nas mensagens do Telegram neste formato.
 *
 * ARQUIVO (legenda da mensagem), uma linha:
 *     hv1 f=<id> d=<idDaPasta> p=<parte>/<total> l=<a>,<b> o=<origem> fav=1 file=1
 *   f    ID estável do arquivo (obrigatório). Todas as partes de um arquivo dividido repetem o mesmo f.
 *   d    ID da PASTA (não o caminho). Omitido = raiz.
 *   p    parte (a partir de 0) / total, só em arquivos divididos.
 *   l    etiquetas separadas por vírgula; o resto vai em %XX.
 *   o    pasta do celular de onde veio o arquivo.
 *   fav  favorito.   file  só na aba Arquivos (não aparece na Galeria).
 *   del  LIXEIRA: momento (segundos desde 1970) em que foi para a Lixeira. Some das telas e é apagado de vez
 *        por exclusão manual. Fica na legenda, então vale em todos os aparelhos.
 *   Chaves desconhecidas (de versões futuras) são lidas e regravadas sem perder nada.
 *
 * PASTA (mensagem de texto nas Mensagens salvas), uma mensagem por pasta:
 *     {"hv":1,"k":"dir","id":"<id>","name":"Filmes","parent":"<idDoPai>"}
 *     📁 Filmes
 *   Renomear ou mover uma pasta = EDITAR essa mensagem. Nenhuma legenda de arquivo muda.
 *   "cover" = ID (f=) do arquivo escolhido como miniatura da pasta; também sincroniza entre aparelhos.
 */
object Hv {
    const val VERSION = 1

    /** Limite de legenda do Telegram é 1024; deixa folga. */
    const val MAX_CAPTION = 1000

    private const val ALPHABET = "0123456789abcdefghjkmnpqrstvwxyz" // base32 minúsculo, sem i, l, o, u
    private val rng = SecureRandom()

    /** ID aleatório (16 caracteres = 80 bits por padrão). */
    fun newId(len: Int = 16): String {
        val sb = StringBuilder(len)
        repeat(len) { sb.append(ALPHABET[rng.nextInt(ALPHABET.length)]) }
        return sb.toString()
    }
}

/** Escapa só o que quebraria a legenda: espaço, %, vírgula, = e caracteres de controle. */
internal object HvEsc {
    private const val HEX = "0123456789ABCDEF"

    fun enc(s: String): String {
        val sb = StringBuilder(s.length)
        for (c in s) {
            if (c == ' ' || c == '%' || c == ',' || c == '=' || c.code < 0x20) {
                sb.append('%').append(HEX[c.code shr 4]).append(HEX[c.code and 15])
            } else {
                sb.append(c)
            }
        }
        return sb.toString()
    }

    fun dec(s: String): String {
        if ('%' !in s) return s
        val sb = StringBuilder(s.length)
        var i = 0
        while (i < s.length) {
            val c = s[i]
            if (c == '%' && i + 2 < s.length) {
                val v = s.substring(i + 1, i + 3).toIntOrNull(16)
                if (v != null) {
                    sb.append(v.toChar())
                    i += 3
                    continue
                }
            }
            sb.append(c)
            i++
        }
        return sb.toString()
    }
}

data class HvCaption(
    val file: String,
    val dir: String = "",
    val part: Int = -1,
    val parts: Int = 0,
    val labels: List<String> = emptyList(),
    val origin: String = "",
    val fav: Boolean = false,
    val asFile: Boolean = false,
    val trashedAt: Long = 0L,   // segundos; 0 = fora da Lixeira
    val ver: Int = Hv.VERSION,
    val extra: Map<String, String> = emptyMap(),
) {
    /** A linha da legenda. Se passar do limite do Telegram, descarta etiquetas do fim até caber. */
    fun encode(): String {
        var ls = labels
        var out = build(ls)
        while (out.length > Hv.MAX_CAPTION && ls.isNotEmpty()) {
            ls = ls.dropLast(1)
            out = build(ls)
        }
        return out
    }

    private fun build(ls: List<String>): String {
        val sb = StringBuilder("hv").append(ver).append(" f=").append(HvEsc.enc(file))
        if (dir.isNotEmpty()) sb.append(" d=").append(HvEsc.enc(dir))
        if (part >= 0 && parts > 1) sb.append(" p=").append(part).append('/').append(parts)
        if (ls.isNotEmpty()) sb.append(" l=").append(ls.joinToString(",") { HvEsc.enc(it) })
        if (origin.isNotEmpty()) sb.append(" o=").append(HvEsc.enc(origin))
        if (fav) sb.append(" fav=1")
        if (asFile) sb.append(" file=1")
        if (trashedAt > 0) sb.append(" del=").append(trashedAt)
        for ((k, v) in extra) sb.append(' ').append(k).append('=').append(HvEsc.enc(v))
        return sb.toString()
    }

    companion object {
        private val HEAD = Regex("""^hv(\d{1,3})(?:\s+(.*))?$""")

        /** Lê o bloco hv da legenda (em qualquer linha). Null se não for do Heaven. */
        fun parse(caption: String?): HvCaption? {
            if (caption.isNullOrEmpty()) return null
            for (raw in caption.lineSequence()) {
                val line = raw.trim()
                if (!line.startsWith("hv")) continue
                val m = HEAD.find(line) ?: continue
                val ver = m.groupValues[1].toInt()
                var file = ""
                var dir = ""
                var part = -1
                var parts = 0
                var labels: List<String> = emptyList()
                var origin = ""
                var fav = false
                var asFile = false
                var trashedAt = 0L
                val extra = LinkedHashMap<String, String>()
                for (tok in m.groupValues[2].split(' ')) {
                    if (tok.isEmpty()) continue
                    val eq = tok.indexOf('=')
                    if (eq <= 0) continue
                    val k = tok.substring(0, eq)
                    val v = tok.substring(eq + 1)
                    when (k) {
                        "f" -> file = HvEsc.dec(v)
                        "d" -> dir = HvEsc.dec(v)
                        "p" -> {
                            val a = v.substringBefore('/').toIntOrNull()
                            val b = v.substringAfter('/', "").toIntOrNull()
                            if (a != null && b != null) { part = a; parts = b }
                        }
                        "l" -> labels = v.split(',').filter { it.isNotEmpty() }.map { HvEsc.dec(it) }
                        "o" -> origin = HvEsc.dec(v)
                        "fav" -> fav = v == "1"
                        "file" -> asFile = v == "1"
                        "del" -> trashedAt = v.toLongOrNull() ?: 0L
                        else -> extra[k] = HvEsc.dec(v)
                    }
                }
                if (file.isEmpty()) continue
                return HvCaption(file, dir, part, parts, labels, origin, fav, asFile, trashedAt, ver, extra)
            }
            return null
        }

        /** Troca o bloco hv da legenda por [hv], preservando as outras linhas. Sem bloco, põe na primeira linha. */
        fun replaceIn(caption: String, hv: HvCaption): String {
            val lines = caption.lines().toMutableList()
            val i = lines.indexOfFirst { l -> parse(l.trim()) != null }
            if (i >= 0) lines[i] = hv.encode() else lines.add(0, hv.encode())
            return lines.joinToString("\n").trim()
        }
    }
}

/** Registro de uma pasta: vive numa mensagem de texto; [msgId] é a mensagem onde está (para editar). */
data class HvFolder(
    val id: String,
    val name: String,
    val parent: String = "",
    val msgId: Long = 0L,
    val ver: Int = Hv.VERSION,
    val cover: String = "",   // ID (f=) do arquivo que serve de miniatura da pasta
    val fav: Boolean = false, // favorita na aba Arquivos (campo "ff")
    val sec: Boolean = false, // guardada no Cofre (campo "sec")
) {
    fun encode(): String {
        val o = JSONObject().put("hv", ver).put("k", "dir").put("id", id).put("name", name)
        if (parent.isNotEmpty()) o.put("parent", parent)
        if (cover.isNotEmpty()) o.put("cover", cover)
        if (fav) o.put("ff", 1)
        if (sec) o.put("sec", 1)
        // O JSON fica numa linha só (quebras viram \n escapado); a segunda linha é só para quem abre o Telegram.
        return o.toString() + "\n\uD83D\uDCC1 " + name.replace('\n', ' ')
    }

    companion object {
        fun parse(text: String?, msgId: Long = 0L): HvFolder? {
            if (text.isNullOrEmpty()) return null
            val first = text.lineSequence().first().trim()
            if (!first.startsWith("{") || !first.endsWith("}")) return null
            val o = try { JSONObject(first) } catch (_: Throwable) { return null }
            val ver = o.optInt("hv", 0)
            if (ver < 1 || o.optString("k") != "dir") return null
            val id = o.optString("id")
            if (id.isBlank()) return null
            return HvFolder(id, o.optString("name"), o.optString("parent"), msgId, ver, o.optString("cover"), o.optInt("ff", 0) == 1, o.optInt("sec", 0) == 1)
        }
    }
}

/**
 * Árvore de pastas montada a partir dos registros. Imutável: cada alteração devolve um índice novo.
 * O caminho ("/Filmes/Animes") é sempre derivado dos nomes; o ID é que identifica a pasta.
 */
class HvFolderIndex(records: Collection<HvFolder> = emptyList()) {
    private val byId: Map<String, HvFolder>

    init {
        val m = LinkedHashMap<String, HvFolder>()
        for (r in records) {
            val old = m[r.id]
            if (old == null || r.msgId >= old.msgId) m[r.id] = r
        }
        byId = m
    }

    operator fun get(id: String): HvFolder? = byId[id]
    fun all(): Collection<HvFolder> = byId.values
    fun isEmpty(): Boolean = byId.isEmpty()

    private fun clean(name: String): String = name.trim().replace("/", "-").ifEmpty { "sem nome" }

    /**
     * Caminho da pasta. "" = raiz. Pasta ou ancestral sem registro (ainda não carregado) aparece pelos
     * 8 primeiros caracteres do ID, para o arquivo nunca cair na raiz por engano.
     */
    fun pathOf(id: String): String {
        if (id.isEmpty()) return ""
        val segs = ArrayList<String>()
        val seen = HashSet<String>()
        var cur = id
        while (cur.isNotEmpty() && segs.size < 32) {
            if (!seen.add(cur)) break // ciclo: para
            val r = byId[cur]
            if (r == null) { segs.add(cur.take(8)); break }
            segs.add(clean(r.name))
            cur = r.parent
        }
        segs.reverse()
        return "/" + segs.joinToString("/")
    }

    private val pathIds: Map<String, String> by lazy {
        val m = HashMap<String, String>()
        // Se duas pastas tiverem o mesmo caminho, vale a mais antiga (menor msgId): resultado estável.
        for (r in byId.values.sortedBy { it.msgId }) m.putIfAbsent(pathOf(r.id).lowercase(), r.id)
        m
    }

    fun idOfPath(path: String): String? = pathIds[path.lowercase()]
    fun recordAtPath(path: String): HvFolder? = idOfPath(path)?.let { byId[it] }

    /** Todos os caminhos de pastas registradas (inclui vazias e ancestrais). */
    fun allPaths(): Set<String> = byId.keys.map { pathOf(it) }.toSet()

    /** A pasta [path] e tudo que está dentro dela. */
    fun underPath(path: String): List<HvFolder> = byId.values.filter {
        val p = pathOf(it.id)
        p.equals(path, ignoreCase = true) || p.startsWith("$path/", ignoreCase = true)
    }

    /**
     * Para a pasta [path]: devolve o ID dela (pasta existente ou a última a criar; "" = raiz) e os registros
     * que faltam criar, do mais alto ao mais fundo. Não altera o índice: quem enviar as mensagens chama [withRecord].
     */
    fun plan(path: String): Pair<String, List<HvFolder>> {
        val missing = ArrayList<HvFolder>()
        var parentId = ""
        var cur = ""
        for (seg in path.split('/').map { it.trim() }.filter { it.isNotEmpty() }) {
            val name = clean(seg)
            cur = "$cur/$name"
            val existing = idOfPath(cur)
            if (existing != null && missing.isEmpty()) {
                parentId = existing
            } else {
                val rec = HvFolder(Hv.newId(), name, parentId)
                missing.add(rec)
                parentId = rec.id
            }
        }
        return parentId to missing
    }

    fun withRecord(rec: HvFolder) = HvFolderIndex(byId.values.filter { it.id != rec.id } + rec)
    fun without(ids: Collection<String>) = HvFolderIndex(byId.values.filter { it.id !in ids })

    /** A mensagem foi enviada e ganhou o ID definitivo ([old] era o provisório). */
    fun remapMsg(old: Long, new: Long): HvFolderIndex =
        if (byId.values.none { it.msgId == old }) this
        else HvFolderIndex(byId.values.map { if (it.msgId == old) it.copy(msgId = new) else it })
}
