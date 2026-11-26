package com.example.jetpackcours

import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.jetpackcours.ui.theme.JetpackCoursTheme

private const val TAG = "Campus"

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        // ===== Exercice 02.1 — Diagnostiquer Campus =====
        //
        // Étape 1 : val capacity: Int = "12"
        //   -> Famille : ERREUR DE COMPILATION (erreur de typage, détectée par le compilateur Kotlin).
        //   -> Fenêtre : onglet "Build" d'Android Studio :
        //      "Initializer type mismatch: expected 'Int', actual 'String'."
        //   -> L'application NE s'installe PAS (le build échoue avant le déploiement).
        //
        // Étape 2 : val capacity = "douze".toInt()
        //   -> Famille : ERREUR D'EXÉCUTION (crash au runtime, le build passe et l'app s'installe).
        //   -> Logcat : FATAL EXCEPTION: main
        //      java.lang.NumberFormatException: For input string: "douze"
        //      at com.example.jetpackcours.MainActivity.onCreate(MainActivity.kt:<ligne de capacity>)
        //
        // Étape 3 : correction avec toIntOrNull() ?: 0
        //   -> toIntOrNull() renvoie null au lieu de lever une exception, et ?: 0 fournit une valeur par défaut.
        val capacity = "douze".toIntOrNull() ?: 0

        // Étapes 4 et 5 : filtrer Logcat sur "tag:Campus" ; en tournant l'émulateur,
        // l'Activity est recréée, onCreate est rappelé et le message « Places » réapparaît.
        Log.d(TAG, "Places : $capacity")
        setContent {
            JetpackCoursTheme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    EventHeader(
                        title = "Conférence Jetpack Compose",
                        category = "Atelier",
                        location = "Amphi A",
                        modifier = Modifier.padding(innerPadding)
                    )
                }
            }
        }
    }
}

@Composable
fun EventHeader(
    title: String,
    category: String,
    location: String?,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier.padding(16.dp)) {
        Text(text = title, style = MaterialTheme.typography.headlineSmall)
        Text(text = category, style = MaterialTheme.typography.labelLarge)
        Text(
            text = location ?: "Lieu à confirmer",
            style = MaterialTheme.typography.bodyMedium
        )
    }
}

@Preview(showBackground = true)
@Composable
fun EventHeaderPreview() {
    JetpackCoursTheme {
        EventHeader(
            title = "Conférence Jetpack Compose",
            category = "Atelier",
            location = null
        )
    }
}
