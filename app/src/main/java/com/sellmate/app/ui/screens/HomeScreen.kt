package com.sellmate.app.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.content.FileProvider
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import com.sellmate.app.domain.model.ArticleCondition
import com.sellmate.app.domain.model.Platform
import com.sellmate.app.domain.model.labelFr
import com.sellmate.app.domain.usecase.ExportPayload
import com.sellmate.app.media.ImageStorage
import com.sellmate.app.ui.viewmodel.CatalogViewModel
import kotlinx.coroutines.launch
import java.io.File
import kotlin.math.roundToInt

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun HomeScreen(
    viewModel: CatalogViewModel
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val categories by viewModel.categories.collectAsStateWithLifecycle()
    val articles by viewModel.articles.collectAsStateWithLifecycle()
    val createdArticleId by viewModel.createdArticleId.collectAsStateWithLifecycle()
    val exportPreview by viewModel.exportPreview.collectAsStateWithLifecycle()
    val exportInfo by viewModel.exportInfo.collectAsStateWithLifecycle()
    val error by viewModel.error.collectAsStateWithLifecycle()

    var title by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var categoryCode by remember { mutableStateOf("LIV") }
    var purchasePriceInput by remember { mutableStateOf("") }
    var salePriceInput by remember { mutableStateOf("") }
    var selectedPlatform by remember { mutableStateOf(Platform.LEBONCOIN) }
    var cameraTempUri by remember { mutableStateOf<Uri?>(null) }
    var photoProcessing by remember { mutableStateOf(false) }
    var photoError by remember { mutableStateOf<String?>(null) }
    var formError by remember { mutableStateOf<String?>(null) }
    val photoUris = remember { mutableStateListOf<String>() }
    var currentArticleId by remember { mutableStateOf<Long?>(null) }

    val galleryLauncher = rememberLauncherForActivityResult(ActivityResultContracts.GetMultipleContents()) { selectedUris ->
        if (selectedUris.isEmpty()) return@rememberLauncherForActivityResult
        scope.launch {
            photoProcessing = true
            photoError = null
            selectedUris.forEach { source ->
                runCatching { ImageStorage.compressToAppStorage(context, source) }
                    .onSuccess { photoUris.add(it) }
                    .onFailure { photoError = it.message ?: "Erreur photo galerie" }
            }
            photoProcessing = false
        }
    }

    val cameraLauncher = rememberLauncherForActivityResult(ActivityResultContracts.TakePicture()) { success ->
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
                .onFailure { photoError = it.message ?: "Erreur photo caméra" }
            cameraTempUri = null
            photoProcessing = false
        }
    }

    LaunchedEffect(createdArticleId) {
        if (createdArticleId != null) {
            currentArticleId = createdArticleId
            viewModel.consumeCreatedArticle()
        }
    }

    val currentReference = currentArticleId?.let { id ->
        articles.firstOrNull { it.article.id == id }?.article?.internalReference
    }

    FuturisticBackground {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp),
            contentPadding = PaddingValues(vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Text("Atelier d'annonces", style = MaterialTheme.typography.headlineSmall)
                Text(
                    "Créez, enrichissez, publiez. Un seul flux pour toutes les plateformes.",
                    style = MaterialTheme.typography.bodySmall,
                    color = Color(0xFF64748B)
                )
            }

            item {
                SectionCard(title = "Détails de l'annonce") {
                    OutlinedTextField(
                        value = title,
                        onValueChange = { title = it },
                        label = { Text("Titre") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )
                    OutlinedTextField(
                        value = description,
                        onValueChange = { description = it },
                        label = { Text("Description") },
                        modifier = Modifier.fillMaxWidth(),
                        minLines = 3
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = purchasePriceInput,
                            onValueChange = { purchasePriceInput = it },
                            label = { Text("Achat (€)") },
                            modifier = Modifier.weight(1f),
                            singleLine = true
                        )
                        OutlinedTextField(
                            value = salePriceInput,
                            onValueChange = { salePriceInput = it },
                            label = { Text("Vente (€)") },
                            modifier = Modifier.weight(1f),
                            singleLine = true
                        )
                    }
                }
            }

            item {
                SectionCard(title = "Catégorie et diffusion") {
                    Text("Catégorie", style = MaterialTheme.typography.bodySmall)
                    FlowRow(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        categories.forEach { category ->
                            SelectChip(
                                selected = categoryCode == category.code,
                                text = "${category.code} · ${category.label}"
                            ) { categoryCode = category.code }
                        }
                    }

                    Text("Plateforme d'export", style = MaterialTheme.typography.bodySmall)
                    FlowRow(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Platform.entries.forEach { platform ->
                            SelectChip(
                                selected = selectedPlatform == platform,
                                text = platform.labelFr()
                            ) { selectedPlatform = platform }
                        }
                    }
                }
            }

            item {
                SectionCard(title = "Photos") {
                    FlowRow(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedButton(
                            onClick = { galleryLauncher.launch("image/*") },
                            enabled = !photoProcessing
                        ) { Text("Galerie") }
                        OutlinedButton(
                            onClick = {
                                val temp = ImageStorage.createCameraTempUri(context)
                                cameraTempUri = temp
                                cameraLauncher.launch(temp)
                            },
                            enabled = !photoProcessing
                        ) { Text("Appareil photo") }
                        OutlinedButton(
                            onClick = { if (photoUris.isNotEmpty()) photoUris.removeLast() },
                            enabled = photoUris.isNotEmpty() && !photoProcessing
                        ) { Text("Annuler") }
                        OutlinedButton(
                            onClick = { photoUris.clear() },
                            enabled = photoUris.isNotEmpty() && !photoProcessing
                        ) { Text("Effacer") }
                    }

                    Text(
                        "Photos: ${photoUris.size}",
                        style = MaterialTheme.typography.bodySmall,
                        fontFamily = FontFamily.Monospace
                    )
                    photoError?.let { Text(it, color = MaterialTheme.colorScheme.error) }
                    if (photoProcessing) {
                        Text("Compression en cours...", style = MaterialTheme.typography.bodySmall)
                    }

                    if (photoUris.isNotEmpty()) {
                        FlowRow(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            photoUris.forEachIndexed { index, uri ->
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    AsyncImage(
                                        model = uri,
                                        contentDescription = "Photo ${index + 1}",
                                        modifier = Modifier
                                            .size(84.dp)
                                            .clip(RoundedCornerShape(10.dp)),
                                        contentScale = ContentScale.Crop
                                    )
                                    Text("#${index + 1}", style = MaterialTheme.typography.bodySmall)
                                }
                            }
                        }
                    }
                }
            }

            item {
                SectionCard(title = "Actions") {
                    Button(
                        onClick = {
                            val purchaseCents = euroInputToCents(purchasePriceInput)
                            if (title.isBlank() || description.isBlank()) {
                                formError = "Titre et description obligatoires"
                                return@Button
                            }
                            if (purchaseCents < 0) {
                                formError = "Prix d'achat ne peut pas être négatif"
                                return@Button
                            }
                            formError = null
                            viewModel.createArticle(
                                title = title,
                                description = description,
                                categoryCode = categoryCode,
                                condition = ArticleCondition.GOOD,
                                internalNotes = "",
                                purchasePriceCents = purchaseCents,
                                photoUris = photoUris.toList()
                            )
                        },
                        modifier = Modifier.fillMaxWidth(),
                        enabled = !photoProcessing
                    ) {
                        Text("Créer l'annonce")
                    }

                    Button(
                        onClick = {
                            val id = currentArticleId ?: return@Button
                            val saleCents = euroInputToCents(salePriceInput)
                            if (saleCents < 0) {
                                formError = "Prix de vente ne peut pas être négatif"
                                return@Button
                            }
                            formError = null
                            val priceMap = when (selectedPlatform) {
                                Platform.LEBONCOIN -> mapOf(Platform.LEBONCOIN to saleCents)
                                Platform.EBAY -> mapOf(Platform.EBAY to saleCents)
                                Platform.VINTED -> mapOf(Platform.VINTED to saleCents)
                            }
                            viewModel.setPrices(
                                articleId = id,
                                lebc = priceMap[Platform.LEBONCOIN],
                                ebay = priceMap[Platform.EBAY],
                                vinted = priceMap[Platform.VINTED]
                            )
                            viewModel.buildExport(id, selectedPlatform)
                        },
                        modifier = Modifier.fillMaxWidth(),
                        enabled = currentArticleId != null
                    ) {
                        Text("Préparer l'export")
                    }
                }
            }

            if (currentReference != null || formError != null || error != null || exportInfo != null) {
                item {
                    SectionCard(title = "Statut") {
                        currentReference?.let { ref ->
                            Text(
                                "Créé: ${toReadableReference(ref)}",
                                color = Color(0xFF0F766E),
                                fontWeight = FontWeight.Bold
                            )
                        }
                        formError?.let { Text(it, color = MaterialTheme.colorScheme.error) }
                        error?.let { Text(it, color = MaterialTheme.colorScheme.error) }
                        exportInfo?.let { Text(it, style = MaterialTheme.typography.bodySmall) }
                    }
                }
            }

            exportPreview?.let { payload ->
                item {
                    ExportPreviewCard(
                        payload = payload,
                        platform = selectedPlatform,
                        onShare = { sharePayloadWithPhotos(context, payload) },
                        onCopy = { copyToClipboard(context, formatPayloadText(payload)) },
                        onPublish = {
                            val id = currentArticleId ?: return@ExportPreviewCard
                            val saleCents = euroInputToCents(salePriceInput)
                            if (saleCents < 0) {
                                formError = "Prix de vente ne peut pas être négatif"
                                return@ExportPreviewCard
                            }
                            val launched = if (selectedPlatform == Platform.VINTED) {
                                exportToVinted(context, payload)
                            } else {
                                sharePayloadWithPhotos(context, payload)
                            }
                            if (launched) {
                                viewModel.markAsPublished(id, selectedPlatform, saleCents)
                            }
                        }
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ExportPreviewCard(
    payload: ExportPayload,
    platform: Platform,
    onShare: () -> Unit,
    onCopy: () -> Unit,
    onPublish: () -> Unit
) {
    SectionCard(title = "Aperçu de l'export") {
        Text("Titre: ${payload.title}")
        Text("Description: ${payload.description}")
        Text("Catégorie: ${payload.categoryNativeHint}")
        Text("Prix: ${payload.priceLabel}")
        Text("Photos: ${payload.photoUris.size}")
        FlowRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OutlinedButton(onClick = onCopy) { Text("Copier") }
            OutlinedButton(onClick = onShare) { Text("Partager") }
            Button(onClick = onPublish) { Text("Exporter vers ${platform.labelFr()}") }
        }
    }
}

@Composable
private fun SectionCard(
    title: String,
    content: @Composable ColumnScope.() -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 5.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White.copy(alpha = 0.96f))
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
            content = {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    color = Color(0xFF0F172A),
                    fontWeight = FontWeight.Bold
                )
                content()
            }
        )
    }
}

@Composable
private fun SelectChip(
    selected: Boolean,
    text: String,
    onClick: () -> Unit
) {
    if (selected) {
        Button(onClick = onClick) { Text(text) }
    } else {
        OutlinedButton(
            onClick = onClick,
            modifier = Modifier.background(Color.Transparent)
        ) {
            Text(text)
        }
    }
}

private fun copyToClipboard(context: Context, value: String) {
    val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
    clipboard.setPrimaryClip(ClipData.newPlainText("Export SellMate", value))
}

private fun sharePayloadWithPhotos(
    context: Context,
    payload: ExportPayload
): Boolean {
    val text = formatPayloadText(payload)
    val uris = payload.photoUris.mapNotNull { resolveShareUri(context, it) }.distinct()
    if (uris.isEmpty()) {
        val textIntent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_TEXT, text)
            putExtra(Intent.EXTRA_SUBJECT, payload.title)
        }
        return runCatching {
            context.startActivity(Intent.createChooser(textIntent, "Partager l'annonce"))
        }.isSuccess
    }

    if (uris.size == 1) {
        val singleIntent = Intent(Intent.ACTION_SEND).apply {
            type = "image/*"
            putExtra(Intent.EXTRA_STREAM, uris.first())
            putExtra(Intent.EXTRA_TEXT, text)
            putExtra(Intent.EXTRA_SUBJECT, payload.title)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            clipData = ClipData.newUri(context.contentResolver, "photo", uris.first())
        }
        grantReadPermissionToTargets(context, singleIntent, uris)
        return runCatching {
            context.startActivity(Intent.createChooser(singleIntent, "Partager l'annonce"))
        }.isSuccess
    }

    val singleIntent = Intent(Intent.ACTION_SEND).apply {
        type = "image/*"
        putExtra(Intent.EXTRA_STREAM, uris.first())
        putExtra(Intent.EXTRA_TEXT, text)
        putExtra(Intent.EXTRA_SUBJECT, payload.title)
        addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        clipData = ClipData.newUri(context.contentResolver, "photo", uris.first())
    }
    val multipleIntent = Intent(Intent.ACTION_SEND_MULTIPLE).apply {
        type = "image/*"
        putParcelableArrayListExtra(Intent.EXTRA_STREAM, ArrayList(uris))
        putExtra(Intent.EXTRA_TEXT, text)
        putExtra(Intent.EXTRA_SUBJECT, payload.title)
        addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        clipData = ClipData.newUri(context.contentResolver, "photo", uris.first()).apply {
            uris.drop(1).forEach { addItem(ClipData.Item(it)) }
        }
    }
    grantReadPermissionToTargets(context, singleIntent, uris)
    grantReadPermissionToTargets(context, multipleIntent, uris)
    val chooser = Intent.createChooser(singleIntent, "Partager l'annonce").apply {
        putExtra(Intent.EXTRA_INITIAL_INTENTS, arrayOf(multipleIntent))
    }
    return runCatching { context.startActivity(chooser) }.isSuccess
}

private fun grantReadPermissionToTargets(
    context: Context,
    intent: Intent,
    uris: List<Uri>
) {
    if (uris.isEmpty()) return
    val activities = context.packageManager.queryIntentActivities(intent, 0)
    activities.forEach { resolveInfo ->
        uris.forEach { uri ->
            context.grantUriPermission(
                resolveInfo.activityInfo.packageName,
                uri,
                Intent.FLAG_GRANT_READ_URI_PERMISSION
            )
        }
    }
}

private fun resolveShareUri(context: Context, value: String): Uri? {
    return runCatching {
        val uri = Uri.parse(value)
        when (uri.scheme) {
            "content" -> uri
            "file" -> {
                val file = uri.path?.let { File(it) } ?: return null
                FileProvider.getUriForFile(
                    context,
                    "${context.packageName}.fileprovider",
                    file
                )
            }
            null -> {
                val file = File(value)
                if (!file.exists()) return null
                FileProvider.getUriForFile(
                    context,
                    "${context.packageName}.fileprovider",
                    file
                )
            }
            else -> null
        }
    }.getOrNull()
}

private fun exportToVinted(
    context: Context,
    payload: ExportPayload
): Boolean {
    val text = formatPayloadText(payload)
    copyToClipboard(context, text)
    val uris = payload.photoUris.mapNotNull { resolveShareUri(context, it) }.distinct()
    val packages = detectVintedPackages(context)

    if (uris.isNotEmpty()) {
        val shareIntents = buildList {
            add(
                Intent(Intent.ACTION_SEND_MULTIPLE).apply {
                    type = "image/*"
                    putParcelableArrayListExtra(Intent.EXTRA_STREAM, ArrayList(uris))
                    addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                    clipData = ClipData.newUri(context.contentResolver, "photo", uris.first()).apply {
                        uris.drop(1).forEach { addItem(ClipData.Item(it)) }
                    }
                }
            )
            add(
                Intent(Intent.ACTION_SEND).apply {
                    type = "image/*"
                    putExtra(Intent.EXTRA_STREAM, uris.first())
                    addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                    clipData = ClipData.newUri(context.contentResolver, "photo", uris.first())
                }
            )
        }

        shareIntents.forEach { base ->
            packages.forEach { packageName ->
                grantReadPermissionToPackage(context, packageName, uris)
                val launched = runCatching {
                    context.startActivity(Intent(base).setPackage(packageName))
                }.isSuccess
                if (launched) {
                    Toast.makeText(
                        context,
                        "Vinted ouvert avec les photos. Texte copié pour collage.",
                        Toast.LENGTH_SHORT
                    ).show()
                    return true
                }
            }
        }

        val chooserSingleIntent = Intent(Intent.ACTION_SEND).apply {
            type = "image/*"
            putExtra(Intent.EXTRA_STREAM, uris.first())
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            clipData = ClipData.newUri(context.contentResolver, "photo", uris.first())
        }
        val chooserMultipleIntent = Intent(Intent.ACTION_SEND_MULTIPLE).apply {
            type = "image/*"
            putParcelableArrayListExtra(Intent.EXTRA_STREAM, ArrayList(uris))
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            clipData = ClipData.newUri(context.contentResolver, "photo", uris.first()).apply {
                uris.drop(1).forEach { addItem(ClipData.Item(it)) }
            }
        }
        grantReadPermissionToTargets(context, chooserSingleIntent, uris)
        grantReadPermissionToTargets(context, chooserMultipleIntent, uris)
        val chooser = Intent.createChooser(chooserSingleIntent, "Choisis Vinted pour importer les photos").apply {
            putExtra(Intent.EXTRA_INITIAL_INTENTS, arrayOf(chooserMultipleIntent))
        }
        val launchedChooser = runCatching {
            context.startActivity(chooser)
        }.isSuccess
        if (launchedChooser) {
            Toast.makeText(
                context,
                "Choisis Vinted dans la liste. Texte copié pour collage.",
                Toast.LENGTH_SHORT
            ).show()
            return true
        }
    }

    val deepLinks = listOf(
        "vinted://sell",
        "vintedapp://sell",
        "https://www.vinted.fr/items/new",
        "https://www.vinted.fr/sell"
    )
    deepLinks.forEach { url ->
        val launched = runCatching {
            context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
        }.isSuccess
        if (launched) {
            Toast.makeText(
                context,
                "Vinted ouvert. Texte copié.",
                Toast.LENGTH_SHORT
            ).show()
            return true
        }
    }

    Toast.makeText(
        context,
        "Impossible d'ouvrir Vinted automatiquement. Texte copié.",
        Toast.LENGTH_SHORT
    ).show()
    return false
}

private fun detectVintedPackages(context: Context): List<String> {
    val packages = linkedSetOf("com.vinted", "fr.vinted", "com.vinted.android", "com.vinted.market")
    val probes = listOf(
        Intent(Intent.ACTION_SEND).apply { type = "image/*" },
        Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER)
    )
    probes.forEach { probe ->
        context.packageManager.queryIntentActivities(probe, 0)
            .map { it.activityInfo.packageName }
            .filter { it.contains("vinted", ignoreCase = true) }
            .forEach { packages.add(it) }
    }
    return packages.toList()
}

private fun grantReadPermissionToPackage(
    context: Context,
    packageName: String,
    uris: List<Uri>
) {
    if (uris.isEmpty()) return
    uris.forEach { uri ->
        context.grantUriPermission(
            packageName,
            uri,
            Intent.FLAG_GRANT_READ_URI_PERMISSION
        )
    }
}

private fun formatPayloadText(payload: ExportPayload): String {
    return buildString {
        appendLine(payload.title)
        appendLine()
        appendLine(payload.description)
        appendLine()
        appendLine("Catégorie: ${payload.categoryNativeHint}")
        appendLine("Prix: ${payload.priceLabel}")
        appendLine("Photos:")
        payload.photoUris.forEach { uri -> appendLine(uri) }
    }
}

private fun euroInputToCents(input: String): Int {
    val normalized = input.trim().replace(',', '.')
    val value = normalized.toDoubleOrNull() ?: 0.0
    return (value * 100.0).roundToInt()
}
