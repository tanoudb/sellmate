package com.sellmate.app.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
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
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import com.sellmate.app.domain.model.Platform
import com.sellmate.app.domain.model.ArticleStatus
import com.sellmate.app.domain.model.labelFr
import com.sellmate.app.ui.viewmodel.ArticleDetailViewModel
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.roundToInt

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ArticleDetailScreen(
    articleId: Long,
    isAdmin: Boolean,
    viewModel: ArticleDetailViewModel,
    onBack: () -> Unit
) {
    val article by viewModel.article.collectAsStateWithLifecycle()
    val message by viewModel.message.collectAsStateWithLifecycle()
    val error by viewModel.error.collectAsStateWithLifecycle()
    var saleError by remember { mutableStateOf<String?>(null) }
    var showSoldDialog by remember { mutableStateOf(false) }
    var soldPlatform by remember { mutableStateOf<Platform?>(null) }
    var soldPriceInput by remember { mutableStateOf("") }

    LaunchedEffect(articleId) {
        viewModel.setArticleId(articleId)
    }

    FuturisticBackground {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp),
            contentPadding = PaddingValues(vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            item {
                Button(onClick = onBack) { Text("Retour") }
            }

            if (message != null || error != null || saleError != null) {
                item {
                    DetailCard(title = "Statut") {
                        message?.let { Text(it, color = Color(0xFF0F766E), fontWeight = FontWeight.SemiBold) }
                        error?.let { Text(it, color = MaterialTheme.colorScheme.error) }
                        saleError?.let { Text(it, color = MaterialTheme.colorScheme.error) }
                    }
                }
            }

            val current = article
            if (current == null) {
                item {
                    DetailCard(title = "Article") {
                        Text("Article introuvable")
                    }
                }
                return@LazyColumn
            }

            val activePublicationByPlatform = current.publications
                .filter { it.isActive }
                .groupBy { it.platform }
                .mapValues { (_, publications) ->
                    publications.maxByOrNull { it.publishedAtEpochMs }!!
                }

            if (showSoldDialog) {
                item {
                    AlertDialog(
                        onDismissRequest = { showSoldDialog = false },
                        title = { Text("Marquer vendu") },
                        text = {
                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                if (activePublicationByPlatform.isEmpty()) {
                                    Text("Aucune annonce active à clôturer.")
                                } else {
                                    Text("Plateforme")
                                    FlowRow(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                        verticalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        activePublicationByPlatform.keys.forEach { platform ->
                                            val selected = soldPlatform == platform
                                            if (selected) {
                                                Button(onClick = { soldPlatform = platform }) {
                                                    Text(platform.labelFr())
                                                }
                                            } else {
                                                OutlinedButton(
                                                    onClick = {
                                                        soldPlatform = platform
                                                        soldPriceInput = centsToEuroInput(
                                                            activePublicationByPlatform[platform]?.publishedPriceCents ?: 0
                                                        )
                                                    }
                                                ) {
                                                    Text(platform.labelFr())
                                                }
                                            }
                                        }
                                    }
                                    OutlinedTextField(
                                        value = soldPriceInput,
                                        onValueChange = { soldPriceInput = it },
                                        label = { Text("Prix final après négo (€)") },
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                }
                            }
                        },
                        confirmButton = {
                            Button(
                                onClick = {
                                    val platform = soldPlatform
                                    if (platform == null) {
                                        saleError = "Choisis une plateforme"
                                        return@Button
                                    }
                                    val soldCents = parseEuroInputToCents(soldPriceInput)
                                    if (soldCents == null || soldCents < 0) {
                                        saleError = "Prix de vente final invalide"
                                        return@Button
                                    }
                                    saleError = null
                                    showSoldDialog = false
                                    viewModel.markSold(platform, soldCents)
                                },
                                enabled = activePublicationByPlatform.isNotEmpty()
                            ) {
                                Text("Valider")
                            }
                        },
                        dismissButton = {
                            OutlinedButton(onClick = { showSoldDialog = false }) {
                                Text("Annuler")
                            }
                        }
                    )
                }
            }

            item {
                DetailCard(title = "Vue d'ensemble") {
                    Text(
                        text = "${toReadableReference(current.article.internalReference)} • ${current.article.title}",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Text("Statut: ${current.article.status.labelFr()}")
                    Text("Catégorie: ${current.article.categoryCode}")
                    Text("État: ${current.article.condition.labelFr()}")
                    Text("Description: ${current.article.description}")
                    Text("Notes internes: ${current.article.internalNotes.ifBlank { "-" }}")
                    Text("Photos: ${current.photos.size}")
                    if (isAdmin) {
                        Text("Prix achat: ${toEuroLabel(current.article.purchasePriceCents.toLong())}")
                    }
                }
            }

            if (current.photos.isNotEmpty()) {
                item {
                    DetailCard(title = "Miniatures") {
                        FlowRow(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            current.photos.forEach { photo ->
                                AsyncImage(
                                    model = photo.contentUri,
                                    contentDescription = "Photo ${photo.position + 1}",
                                    modifier = Modifier
                                        .size(90.dp)
                                        .clip(RoundedCornerShape(10.dp)),
                                    contentScale = ContentScale.Crop
                                )
                            }
                        }
                    }
                }
            }

            item {
                DetailCard(title = "Prix cibles") {
                    if (current.listingPrices.isEmpty()) {
                        Text("Aucun prix configuré")
                    } else {
                        current.listingPrices.forEach { price ->
                            val margin = price.targetPriceCents - current.article.purchasePriceCents
                            val marginLabel = if (isAdmin) " • marge ${toEuroLabel(margin.toLong())}" else ""
                            Text("${price.platform.labelFr()}: ${toEuroLabel(price.targetPriceCents.toLong())}$marginLabel")
                        }
                    }
                }
            }

            item {
                DetailCard(title = "Statut rapide") {
                    FlowRow(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(onClick = { viewModel.updateStatus(ArticleStatus.IN_STOCK) }) { Text("En stock") }
                        Button(onClick = { viewModel.updateStatus(ArticleStatus.PUBLISHED) }) { Text("Publié") }
                        Button(
                            onClick = {
                                if (activePublicationByPlatform.isEmpty()) {
                                    saleError = "Aucune annonce active à clôturer"
                                    return@Button
                                }
                                val defaultPlatform = activePublicationByPlatform.keys.first()
                                soldPlatform = defaultPlatform
                                soldPriceInput = centsToEuroInput(
                                    activePublicationByPlatform[defaultPlatform]?.publishedPriceCents ?: 0
                                )
                                saleError = null
                                showSoldDialog = true
                            }
                        ) {
                            Text("Vendu")
                        }
                        Button(onClick = { viewModel.updateStatus(ArticleStatus.ARCHIVED) }) { Text("Archivé") }
                    }
                    Button(
                        onClick = { viewModel.archiveOrDelete() },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Supprimer / Archiver (règle métier)")
                    }
                }
            }

            item {
                Text("Historique publications", style = MaterialTheme.typography.titleMedium)
            }

            if (current.publications.isEmpty()) {
                item {
                    DetailCard(title = "Historique") {
                        Text("Aucune publication enregistrée")
                    }
                }
            }

            items(
                current.publications.sortedByDescending { it.publishedAtEpochMs },
                key = { it.id }
            ) { publication ->
                DetailCard(title = publication.platform.labelFr()) {
                    val beforeNegoPrice = if (!publication.isActive) {
                        current.publications
                            .filter {
                                it.isActive &&
                                    it.platform == publication.platform &&
                                    it.publishedAtEpochMs <= publication.publishedAtEpochMs
                            }
                            .maxByOrNull { it.publishedAtEpochMs }
                            ?.publishedPriceCents
                    } else {
                        null
                    }

                    Text("Prix: ${toEuroLabel(publication.publishedPriceCents.toLong())}", fontWeight = FontWeight.SemiBold)
                    Text("Date: ${formatEpoch(publication.publishedAtEpochMs)}")
                    Text("Statut annonce: ${if (publication.isActive) "ouverte" else "clôturée"}")

                    if (publication.isActive) {
                        Text("Prix publié: ${toEuroLabel(publication.publishedPriceCents.toLong())}")
                    } else {
                        Text("Prix vendu final: ${toEuroLabel(publication.publishedPriceCents.toLong())}")
                        if (beforeNegoPrice != null) {
                            val delta = publication.publishedPriceCents - beforeNegoPrice
                            val deltaLabel = if (delta >= 0) "+${toEuroLabel(delta.toLong())}" else toEuroLabel(delta.toLong())
                            Text("Impact négo: $deltaLabel")
                        }
                    }

                    publication.externalUrl?.let { url ->
                        Text("Lien: $url")
                    }

                    FlowRow(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = {
                                viewModel.republish(publication.platform, publication.publishedPriceCents)
                            }
                        ) {
                            Text("Republier")
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun DetailCard(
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
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Text(title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            content()
        }
    }
}

private fun formatEpoch(value: Long): String {
    val fmt = SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault())
    return fmt.format(Date(value))
}

private fun centsToEuroInput(cents: Int): String {
    val value = cents.toDouble() / 100.0
    return if (value % 1.0 == 0.0) value.toInt().toString() else value.toString()
}

private fun parseEuroInputToCents(input: String): Int? {
    val normalized = input.trim().replace(',', '.')
    val asDouble = normalized.toDoubleOrNull() ?: return null
    return (asDouble * 100).roundToInt()
}
