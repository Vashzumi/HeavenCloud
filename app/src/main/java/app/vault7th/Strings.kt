package app.vault7th

import android.content.Context
import androidx.annotation.StringRes

/** Definido em [VaultApp.onCreate]; o Android escolhe o idioma pelas pastas res/values-*. */
internal lateinit var stringsContext: Context

/** Texto do strings.xml. [args] entram em %1$s, %2$s… */
internal fun tr(@StringRes id: Int, vararg args: Any?): String =
    if (args.isEmpty()) stringsContext.getString(id) else stringsContext.getString(id, *args)
