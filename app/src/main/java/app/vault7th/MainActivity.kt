package app.vault7th

import android.os.Bundle
import android.view.WindowManager
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.fragment.app.FragmentActivity

class MainActivity : FragmentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val app = application as VaultApp
        if (app.prefs.secureScreen) window.setFlags(WindowManager.LayoutParams.FLAG_SECURE, WindowManager.LayoutParams.FLAG_SECURE)
        setContent { VaultRoot(app) }
    }

    override fun onStart() {
        super.onStart()
        (application as VaultApp).lock.onStart()
    }

    override fun onStop() {
        super.onStop()
        (application as VaultApp).lock.onStop()
    }
}
