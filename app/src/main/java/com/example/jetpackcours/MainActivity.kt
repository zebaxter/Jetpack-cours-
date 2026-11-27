package com.example.jetpackcours

import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.text.input.clearText
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.foundation.text.input.setTextAndPlaceCursorAtEnd
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TextField
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.jetpackcours.ui.theme.JetpackCoursTheme

private const val TAG = "Campus"

// ===== Exercice 02.3 — Campus v0.2 =====
// Étape 1 : data class Event (+ id pour la clé de la LazyColumn, + capacity).
data class Event(
    val id: Int,
    val title: String,
    val category: String,
    val location: String?,
    val capacity: Int
)

// Catalogue écrit dans le code (pas encore d'API) : un sans lieu, un complet.
val events = listOf(
    Event(1, "Conférence Kotlin", "TECH", "Salle 204", 40),
    Event(2, "Atelier Jetpack Compose", "ATELIER", "Labo 3", 12),
    Event(3, "Afterwork des étudiants", "SOCIAL", null, 60),
    Event(4, "Hackathon IA générative", "TECH", "Amphi A", 0),
    Event(5, "Forum entreprises", "CARRIÈRE", "Hall principal", 150)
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
                EventListScreen(events = events)
            }
        }
    }
}

// ===== Exercice 02.3 (étapes 4-5) + Exercice 03.1 — écran catalogue =====
// EventListScreen possède tout l'état de l'écran (state hoisting) :
// la recherche, la catégorie choisie et les favoris. Les enfants (SearchField,
// CategoryRow, EventCard) ne font qu'afficher et signaler les clics.
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EventListScreen(
    events: List<Event>,
    modifier: Modifier = Modifier
) {
    // 03.1 — Étape 1 : la recherche. rememberTextFieldState est sauvegardé
    // dans le Bundle, il résiste donc à la rotation.
    val queryState = rememberTextFieldState()
    // 03.1 — Étape 3 : la catégorie choisie (null = toutes).
    var selectedCategory by rememberSaveable { mutableStateOf<String?>(null) }
    // 03.1 — Étape 5 : les favoris = de simples Int (ids), qui tiennent dans le Bundle.
    // On remplace la liste (favoriteIds + id) au lieu de la modifier : c'est
    // l'affectation que Compose observe.
    var favoriteIds by rememberSaveable { mutableStateOf(listOf<Int>()) }

    // Valeurs dérivées : recalculées à chaque recomposition, jamais stockées à part.
    val categories = events.map { it.category }.distinct()
    val visibleEvents = events.filter { event ->
        event.title.contains(queryState.text, ignoreCase = true) &&
            (selectedCategory == null || event.category == selectedCategory)
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = { TopAppBar(title = { Text("Campus") }) }
    ) { innerPadding ->
        Column(modifier = Modifier.padding(innerPadding)) {
            SearchField(
                state = queryState,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
            )
            // Nombre de résultats sous le champ.
            Text(
                text = "${visibleEvents.size} résultat(s)",
                style = MaterialTheme.typography.bodySmall,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp)
            )
            CategoryRow(
                categories = categories,
                selected = selectedCategory,
                onCategorySelect = { category ->
                    // Toucher la catégorie déjà choisie la désélectionne.
                    selectedCategory = if (category == selectedCategory) null else category
                    Log.d(TAG, "Catégorie : $selectedCategory")
                }
            )
            LazyColumn(
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // 03.1 — Étape 5 : compteur de favoris en tête de liste.
                item {
                    Text(
                        text = "Mes favoris : ${favoriteIds.size}",
                        style = MaterialTheme.typography.titleSmall
                    )
                }
                // Chaque carte a une clé (son id).
                items(visibleEvents, key = { it.id }) { event ->
                    val isFavorite = event.id in favoriteIds
                    EventCard(
                        event = event,
                        isFavorite = isFavorite,
                        onFavoriteClick = {
                            favoriteIds = if (isFavorite) favoriteIds - event.id
                            else favoriteIds + event.id
                            Log.d(TAG, "Favori : ${event.title} -> ${!isFavorite}")
                        },
                        // 02.3 — Étape 5 : chaque clic est loggé (filtrer Logcat sur "tag:Campus").
                        onClick = { Log.d(TAG, "Clic sur la carte : ${event.title}") },
                        onBook = { Log.d(TAG, "Réservation : ${event.title}") }
                    )
                }
            }
        }
    }
}

// ===== Exercice 03.1 — Étape 1 : champ de recherche =====
// Stateless : l'état (TextFieldState) est reçu du parent.
// Note : la BOM Compose du projet (material3 1.3) n'a pas encore de TextField
// qui accepte un TextFieldState ; on relie donc le champ à l'état à la main.
@Composable
fun SearchField(
    state: TextFieldState,
    modifier: Modifier = Modifier
) {
    TextField(
        value = state.text.toString(),
        onValueChange = { state.setTextAndPlaceCursorAtEnd(it) },
        label = { Text("Rechercher un événement") },
        singleLine = true,
        // Pour aller plus loin : bouton « Effacer » via trailingIcon.
        trailingIcon = {
            if (state.text.isNotEmpty()) {
                IconButton(onClick = { state.clearText() }) {
                    Icon(Icons.Filled.Clear, contentDescription = "Effacer")
                }
            }
        },
        modifier = modifier
    )
}

// ===== Exercice 03.1 — Étape 2 : rangée de catégories stateless =====
@Composable
fun CategoryRow(
    categories: List<String>,
    selected: String?,
    onCategorySelect: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    LazyRow(
        modifier = modifier,
        contentPadding = PaddingValues(horizontal = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        items(categories, key = { it }) { category ->
            FilterChip(
                selected = category == selected,
                onClick = { onCategorySelect(category) },
                label = { Text(category) }
            )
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

// ===== Exercice 02.2 — EventCard (+ onBook en 02.3, + favori en 03.1) =====
// Stateless : ne reçoit que des données (event, isFavorite) et des callbacks
// (onClick, onBook, onFavoriteClick). Le favori est possédé par EventListScreen.
@Composable
fun EventCard(
    event: Event,
    isFavorite: Boolean,
    onFavoriteClick: () -> Unit,
    onClick: () -> Unit,
    onBook: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(onClick = onClick, modifier = modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            // Titre + catégorie sur une ligne.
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
            // Lieu en dessous, ou « Lieu à confirmer » si null.
            Text(
                text = event.location ?: "Lieu à confirmer",
                style = MaterialTheme.typography.bodyMedium
            )
            Text(
                text = if (event.capacity == 0) "Complet" else "${event.capacity} places",
                style = MaterialTheme.typography.bodySmall
            )
            // « Voir » (même onClick que la carte) et « Réserver » à droite.
            Row(
                modifier = Modifier.align(Alignment.End),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // 03.1 — Étape 4 : la carte affiche le favori et signale le clic.
                TextButton(onClick = onFavoriteClick) {
                    Text(if (isFavorite) "★ Favori" else "☆ Favori")
                }
                TextButton(onClick = onClick) {
                    Text("Voir →")
                }
                // Exercice 02.3 — Étape 2 : désactivé (grisé) quand capacity == 0.
                Button(onClick = onBook, enabled = event.capacity > 0) {
                    Text("Réserver")
                }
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
                id = 1,
                title = "Conférence Kotlin Multiplatform : partager le code métier entre Android, iOS et le Web",
                category = "TECH",
                location = "Salle 204",
                capacity = 40
            ),
            isFavorite = true,
            onFavoriteClick = {},
            onClick = {},
            onBook = {},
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
                id = 2,
                title = "Conférence Kotlin",
                category = "TECH",
                location = null,
                capacity = 40
            ),
            isFavorite = false,
            onFavoriteClick = {},
            onClick = {},
            onBook = {},
            modifier = Modifier.padding(16.dp)
        )
    }
}

// Exercice 02.3 — Étape 3 : Preview d'un événement complet (bouton « Réserver » grisé).
@Preview(showBackground = true, name = "Complet")
@Composable
fun EventCardFullPreview() {
    JetpackCoursTheme {
        EventCard(
            event = Event(
                id = 4,
                title = "Hackathon IA générative",
                category = "TECH",
                location = "Amphi A",
                capacity = 0
            ),
            isFavorite = false,
            onFavoriteClick = {},
            onClick = {},
            onBook = {},
            modifier = Modifier.padding(16.dp)
        )
    }
}

@Preview(showBackground = true, showSystemUi = true, name = "Catalogue")
@Composable
fun EventListScreenPreview() {
    JetpackCoursTheme {
        EventListScreen(events = events)
    }
}
