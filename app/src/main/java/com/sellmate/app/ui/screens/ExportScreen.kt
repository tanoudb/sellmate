package com.sellmate.app.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.sellmate.app.domain.model.Platform
import com.sellmate.app.domain.model.labelFr
import com.sellmate.app.domain.usecase.ExportPayload
import com.sellmate.app.ui.viewmodel.CatalogViewModel

@Composable
@OptIn(ExperimentalLayoutApi::class)
fun ExportScreen(
    viewModel: CatalogViewModel,
    isAdmin: Boolean
) {
    val context = LocalContext.current
    val preview by viewModel.exportPreview.collectAsStateWithLifecycle()
    val bulkExportText by viewModel.bulkExportText.collectAsStateWithLifecycle()
    val info by viewModel.exportInfo.collectAsStateWithLifecycle()
    val error by viewModel.error.collectAsStateWithLifecycle()

    var articleIdsInput by remember { mutableStateOf("") }
    var selectedPlatform by remember { mutableStateOf(Platform.LEBONCOIN) }
    var lbcPrice by remember { mutableStateOf("") }
    var ebayPrice by remember { mutableStateOf("") }
    var vintedPrice by remember { mutableStateOf("") }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            Text("Export annonces", style = MaterialTheme.typography.headlineSmall)
        }

        item {
            OutlinedTextField(
                value = articleIdsInput,
                onValueChange = { articleIdsInput = it },
                label = { Text("ID d'articles (ex : 12,13,14)") },
                modifier = Modifier.fillMaxWidth()
            )
        }

        item {
            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Platform.entries.forEach { platform ->
                    Button(onClick = { selectedPlatform = platform }) {
                        Text(platform.labelFr())
                    }
                }
            }
        }

        item {
            OutlinedTextField(
                value = lbcPrice,
                onValueChange = { lbcPrice = it },
                label = { Text("Prix LeBonCoin (€)") },
                modifier = Modifier.fillMaxWidth()
            )
        }
        item {
            OutlinedTextField(
                value = ebayPrice,
                onValueChange = { ebayPrice = it },
                label = { Text("Prix eBay (€)") },
                modifier = Modifier.fillMaxWidth()
            )
        }
        item {
            OutlinedTextField(
                value = vintedPrice,
                onValueChange = { vintedPrice = it },
                label = { Text("Prix Vinted (€)") },
                modifier = Modifier.fillMaxWidth()
            )
        }

        val articleIds = parseArticleIds(articleIdsInput)
        val firstArticleId = articleIds.firstOrNull()
        val currentPriceCents = when (selectedPlatform) {
            Platform.LEBONCOIN -> (lbcPrice.toDoubleOrNull()?.times(100))?.toInt()
            Platform.EBAY -> (ebayPrice.toDoubleOrNull()?.times(100))?.toInt()
            Platform.VINTED -> (vintedPrice.toDoubleOrNull()?.times(100))?.toInt()
        }

        item {
            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(
                    onClick = {
                        if (firstArticleId != null) {
                            viewModel.setPrices(
                                articleId = firstArticleId,
                                lebc = (lbcPrice.toDoubleOrNull()?.times(100))?.toInt(),
                                ebay = (ebayPrice.toDoubleOrNull()?.times(100))?.toInt(),
                                vinted = (vintedPrice.toDoubleOrNull()?.times(100))?.toInt()
                            )
                        }
                    }
                ) {
                    Text("Enregistrer prix #1")
                }
                Button(
                    onClick = {
                        if (firstArticleId != null) {
                            viewModel.buildExport(firstArticleId, selectedPlatform)
                        }
                    }
                ) {
                    Text("Prévisualiser #1")
                }
                Button(
                    onClick = { viewModel.buildBulkExport(articleIds, selectedPlatform) }
                ) {
                    Text("Exporter lot")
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
                    onClick = {
                        if (currentPriceCents != null) {
                            viewModel.markManyAsPublished(articleIds, selectedPlatform, currentPriceCents)
                        }
                    }
                ) {
                    Text("Publier lot")
                }
                Button(
                    onClick = {
                        if (currentPriceCents != null) {
                            viewModel.markManyAsSold(articleIds, selectedPlatform, currentPriceCents)
                        }
                    }
                ) {
                    Text("Vendre lot")
                }
            }
        }

        item {
            if (isAdmin) {
                info?.let { Text(it) }
            }
            error?.let { Text(it, color = MaterialTheme.colorScheme.error) }
        }

        preview?.let { payload ->
            item {
                Card(modifier = Modifier.fillMaxWidth()) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text("Prévisualisation article #1", style = MaterialTheme.typography.titleMedium)
                        Text("Titre: ${payload.title}")
                        Text("Description: ${payload.description}")
                        Text("Catégorie: ${payload.categoryNativeHint}")
                        Text("Prix: ${payload.priceLabel}")
                        Text("Photos: ${payload.photoUris.size}")
                    }
                }
            }

            item {
                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(onClick = { copyToClipboard(context, formatPayloadText(payload)) }) {
                        Text("Copier #1")
                    }
                    Button(onClick = { sharePayload(context, formatPayloadText(payload), selectedPlatform) }) {
                        Text("Partager #1")
                    }
                    Button(
                        onClick = {
                            if (firstArticleId != null && currentPriceCents != null) {
                                viewModel.markAsPublished(firstArticleId, selectedPlatform, currentPriceCents)
                            }
                        }
                    ) {
                        Text("Publier #1")
                    }
                    Button(
                        onClick = {
                            if (firstArticleId != null && currentPriceCents != null) {
                                viewModel.markAsSold(firstArticleId, selectedPlatform, currentPriceCents)
                            }
                        }
                    ) {
                        Text("Vendre #1")
                    }
                }
            }
        }

        bulkExportText?.let { bulk ->
            item {
                Card(modifier = Modifier.fillMaxWidth()) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text("Export lot généré", style = MaterialTheme.typography.titleMedium)
                        Text("Longueur: ${bulk.length} caractères")
                        Text(
                            text = bulk.take(450),
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                }
            }

            item {
                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(onClick = { copyToClipboard(context, bulk) }) {
                        Text("Copier lot")
                    }
                    Button(onClick = { sharePayload(context, bulk, selectedPlatform) }) {
                        Text("Partager lot")
                    }
                }
            }
        }
    }
}

private fun parseArticleIds(input: String): List<Long> {
    return input
        .split(',', ' ', '\n', ';')
        .mapNotNull { it.trim().toLongOrNull() }
        .distinct()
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
        payload.photoUris.forEach { uri ->
            appendLine(uri)
        }
    }
}

private fun copyToClipboard(context: Context, value: String) {
    val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
    clipboard.setPrimaryClip(ClipData.newPlainText("Export SellMate", value))
}

private fun sharePayload(context: Context, value: String, platform: Platform?) {
    val intent = Intent(Intent.ACTION_SEND).apply {
        type = "text/plain"
        putExtra(Intent.EXTRA_TEXT, value)
    }
    if (platform == null) {
        context.startActivity(Intent.createChooser(intent, "Partager l'annonce"))
        return
    }

    val targetedIntent = Intent(intent).setPackage(platformPackage(platform))
    val launchedTarget = runCatching {
        context.startActivity(targetedIntent)
    }.isSuccess

    if (launchedTarget) return

    copyToClipboard(context, value)
    Toast.makeText(
        context,
        "${platform.labelFr()} non détecté. Export copié, ouverture web.",
        Toast.LENGTH_SHORT
    ).show()
    val webIntent = Intent(Intent.ACTION_VIEW, Uri.parse(platformSellUrl(platform)))
    runCatching {
        context.startActivity(webIntent)
    }.onFailure {
        context.startActivity(Intent.createChooser(intent, "Partager l'annonce"))
    }
}

private fun platformPackage(platform: Platform): String {
    return when (platform) {
        Platform.LEBONCOIN -> "fr.leboncoin"
        Platform.EBAY -> "com.ebay.mobile"
        Platform.VINTED -> "com.vinted"
    }
}

private fun platformSellUrl(platform: Platform): String {
    return when (platform) {
        Platform.LEBONCOIN -> "https://www.leboncoin.fr/deposer-une-annonce/"
        Platform.EBAY -> "https://www.ebay.fr/sl/sell"
        Platform.VINTED -> "https://www.vinted.fr/items/new"
    }
}
