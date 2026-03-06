package com.sellmate.app.ui.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.sellmate.app.domain.model.ArticleCondition
import com.sellmate.app.domain.model.labelFr
import com.sellmate.app.media.ImageStorage
import com.sellmate.app.ui.viewmodel.CatalogViewModel
import kotlinx.coroutines.launch

@Composable
@OptIn(ExperimentalLayoutApi::class)
fun CreateArticleScreen(
    viewModel: CatalogViewModel,
    onDone: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    val categories by viewModel.categories.collectAsStateWithLifecycle()
    val error by viewModel.error.collectAsStateWithLifecycle()
    val createdArticleId by viewModel.createdArticleId.collectAsStateWithLifecycle()

    var title by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var internalNotes by remember { mutableStateOf("") }
    var priceInput by remember { mutableStateOf("") }
    var categoryCode by remember { mutableStateOf("LIV") }
    var condition by remember { mutableStateOf(ArticleCondition.GOOD) }
    var cameraTempUri by remember { mutableStateOf<Uri?>(null) }
    var photoProcessing by remember { mutableStateOf(false) }
    var photoError by remember { mutableStateOf<String?>(null) }
    val photoUris = remember { mutableStateListOf<String>() }

    val galleryLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetMultipleContents()
    ) { selectedUris ->
        if (selectedUris.isEmpty()) return@rememberLauncherForActivityResult

        scope.launch {
            photoProcessing = true
            photoError = null
            selectedUris.forEach { sourceUri ->
                runCatching { ImageStorage.compressToAppStorage(context, sourceUri) }
                    .onSuccess { photoUris.add(it) }
                    .onFailure { photoError = it.message ?: "Erreur compression galerie" }
            }
            photoProcessing = false
        }
    }

    val cameraLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicture()
    ) { success ->
        val capturedUri = cameraTempUri
        if (!success || capturedUri == null) {
            cameraTempUri = null
            return@rememberLauncherForActivityResult
        }

        scope.launch {
            photoProcessing = true
            photoError = null
            runCatching { ImageStorage.compressToAppStorage(context, capturedUri) }
                .onSuccess { photoUris.add(it) }
                .onFailure { photoError = it.message ?: "Erreur compression photo caméra" }
            photoProcessing = false
            cameraTempUri = null
        }
    }

    LaunchedEffect(createdArticleId) {
        if (createdArticleId != null) {
            viewModel.consumeCreatedArticle()
            onDone()
        }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            Text("Créer un article", style = MaterialTheme.typography.headlineSmall)
        }

        item {
            OutlinedTextField(
                value = title,
                onValueChange = { title = it },
                label = { Text("Titre") },
                modifier = Modifier.fillMaxWidth()
            )
        }

        item {
            OutlinedTextField(
                value = description,
                onValueChange = { description = it },
                label = { Text("Description") },
                modifier = Modifier.fillMaxWidth()
            )
        }

        item {
            OutlinedTextField(
                value = internalNotes,
                onValueChange = { internalNotes = it },
                label = { Text("Notes internes (non exportées)") },
                modifier = Modifier.fillMaxWidth()
            )
        }

        item {
            OutlinedTextField(
                value = categoryCode,
                onValueChange = { categoryCode = it.uppercase().take(3) },
                label = { Text("Code catégorie (${categories.joinToString { cat -> cat.code }})") },
                modifier = Modifier.fillMaxWidth()
            )
        }

        item {
            OutlinedTextField(
                value = priceInput,
                onValueChange = { priceInput = it },
                label = { Text("Prix d'achat (€)") },
                modifier = Modifier.fillMaxWidth()
            )
        }

        item {
            Text("État: ${condition.labelFr()}")
        }
        item {
            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                ArticleCondition.entries.forEach { value ->
                    Button(onClick = { condition = value }) {
                        Text(value.labelFr())
                    }
                }
            }
        }

        item {
            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(
                    onClick = { galleryLauncher.launch("image/*") },
                    enabled = !photoProcessing
                ) {
                    Text("Importer galerie")
                }
                Button(
                    onClick = {
                        val tempUri = ImageStorage.createCameraTempUri(context)
                        cameraTempUri = tempUri
                        cameraLauncher.launch(tempUri)
                    },
                    enabled = !photoProcessing
                ) {
                    Text("Prendre photo")
                }
                Button(
                    onClick = { photoUris.clear() },
                    enabled = photoUris.isNotEmpty() && !photoProcessing
                ) {
                    Text("Vider")
                }
            }
        }

        item {
            Text("Photos compressées: ${photoUris.size}")
        }
        item {
            Text("Objectif recommandé: 5 photos")
        }
        items(photoUris.takeLast(3), key = { it }) { uri ->
            Text(uri, style = MaterialTheme.typography.bodySmall)
        }

        item {
            if (photoProcessing) {
                Text("Compression des photos en cours...")
            }
            photoError?.let { Text(it, color = MaterialTheme.colorScheme.error) }
            error?.let { Text(it, color = MaterialTheme.colorScheme.error) }
        }

        item {
            Button(
                onClick = {
                    val cents = ((priceInput.toDoubleOrNull() ?: 0.0) * 100).toInt()
                    viewModel.createArticle(
                        title = title,
                        description = description,
                        categoryCode = categoryCode,
                        condition = condition,
                        internalNotes = internalNotes,
                        purchasePriceCents = cents,
                        photoUris = photoUris.toList()
                    )
                },
                enabled = !photoProcessing,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Enregistrer")
            }
        }
    }
}
