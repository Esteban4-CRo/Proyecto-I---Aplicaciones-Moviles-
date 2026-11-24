package com.dogapp

import android.os.Bundle
import androidx.activity.viewModels
import androidx.activity.enableEdgeToEdge
import androidx.activity.SystemBarStyle
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.ViewModel
import androidx.navigation.fragment.NavHostFragment

class SessionViewModel : ViewModel() {
    var authenticated = false
}

class MainActivity : AppCompatActivity(R.layout.activity_main) {
    private val session: SessionViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val charcoal = getColor(R.color.charcoal)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(charcoal),
            navigationBarStyle = SystemBarStyle.dark(charcoal)
        )
        // Survives rotation, but is intentionally absent from saved state after process death.
        if (savedInstanceState != null && !session.authenticated) {
            (supportFragmentManager.findFragmentById(R.id.nav_host) as NavHostFragment)
                .navController
                .setGraph(R.navigation.nav_graph)
        }
        val root = findViewById<android.view.View>(R.id.nav_host)
        root.setBackgroundColor(charcoal)
        ViewCompat.setOnApplyWindowInsetsListener(root) { view, insets ->
            val safe =
                insets.getInsets(
                    WindowInsetsCompat.Type.systemBars() or WindowInsetsCompat.Type.ime()
                )
            view.setPadding(safe.left, safe.top, safe.right, safe.bottom)
            insets
        }
    }
}
