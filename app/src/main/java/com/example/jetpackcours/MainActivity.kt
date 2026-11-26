package com.example.jetpackcours

import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.jetpackcours.ui.theme.JetpackCoursTheme

private const val TAG = "Campus"

data class Event(
    val title: String,
    val category: String,
    val location: String?
)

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
                    EventCard(
                        event = Event(
                            title = "Conférence Kotlin",
                            category = "TECH",
                            location = "Salle 204"
                        ),
                        onClick = { Log.d(TAG, "Clic sur l'événement") },
                        modifier = Modifier
                            .padding(innerPadding)
                            .padding(16.dp)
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

// ===== Exercice 02.2 — EventCard =====
@Composable
fun EventCard(
    event: Event,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(onClick = onClick, modifier = modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            // Étape 1 : titre + catégorie sur une ligne.
            // weight(1f) donne au titre l'espace restant : la catégorie est mesurée
            // en premier et reste toujours visible, même avec un titre très long.
            Row(verticalAlignment = Alignment.Top) {
                Text(
                    text = event.title,
                    style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier.weight(1f)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = event.category,
                    style = MaterialTheme.typography.labelLarge
                )
            }
            // Étape 2 : lieu en dessous, ou « Lieu à confirmer » si null.
            Text(
                text = event.location ?: "Lieu à confirmer",
                style = MaterialTheme.typography.bodyMedium
            )
            // Étape 3 : bouton « Voir » à droite, même onClick que la carte.
            TextButton(
                onClick = onClick,
                modifier = Modifier.align(Alignment.End)
            ) {
                Text("Voir →")
            }
        }
    }
}

@Preview(showBackground = true, name = "Titre long")
@Composable
fun EventCardLongTitlePreview() {
    JetpackCoursTheme {
        EventCard(
            event = Event(
                title = "Conférence Kotlin Multiplatform : partager le code métier entre Android, iOS et le Web",
                category = "TECH",
                location = "Salle 204"
            ),
            onClick = {},
            modifier = Modifier.padding(16.dp)
        )
    }
}

@Preview(showBackground = true, name = "Sans lieu")
@Composable
fun EventCardNoLocationPreview() {
    JetpackCoursTheme {
        EventCard(
            event = Event(
                title = "Conférence Kotlin",
                category = "TECH",
                location = null
            ),
            onClick = {},
            modifier = Modifier.padding(16.dp)
        )
    }
}
