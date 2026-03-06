package com.sellmate.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import com.sellmate.app.data.local.ArticleWithRelations
import com.sellmate.app.domain.model.ArticleStatus
import com.sellmate.app.domain.model.labelFr
import com.sellmate.app.ui.viewmodel.CatalogSort
import com.sellmate.app.ui.viewmodel.CatalogViewModel

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun CatalogScreen(
    viewModel: CatalogViewModel,
    isAdmin: Boolean,
    onOpenArticle: (Long) -> Unit
) {
    val categories by viewModel.categories.collectAsStateWithLifecycle()
    val articles by viewModel.articles.collectAsStateWithLifecycle()
    var search by remember { mutableStateOf("") }
    var selectedStatus by remember { mutableStateOf<ArticleStatus?>(null) }
    var selectedCategoryCode by remember { mutableStateOf<String?>(null) }
    var selectedSort by remember { mutableStateOf(CatalogSort.DATE_DESC) }

    FuturisticBackground {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp),
            contentPadding = PaddingValues(top = 18.dp, bottom = 18.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Text(
                    text = "Catalogue intelligent",
                    style = MaterialTheme.typography.headlineSmall
                )
            }
            item {
                OutlinedTextField(
                    value = search,
                    onValueChange = {
                        search = it
                        viewModel.updateSearch(it)
                    },
                    label = { Text("Rechercher titre, référence, catégorie...") },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Outlined.Search,
                            contentDescription = "Rechercher"
                        )
                    },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    singleLine = true
                )
            }
            item {
                Text(
                    text = "Filtres rapides",
                    style = MaterialTheme.typography.titleMedium
                )
                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(
                        onClick = {
                            selectedStatus = null
                            viewModel.updateStatus(null)
                        }
                    ) {
                        Text(if (selectedStatus == null) "Tous statuts ✓" else "Tous statuts")
                    }
                    ArticleStatus.entries.forEach { status ->
                        OutlinedButton(
                            onClick = {
                                selectedStatus = status
                                viewModel.updateStatus(status)
                            }
                        ) {
                            val active = selectedStatus == status
                            val label = status.labelFr()
                            Text(if (active) "$label ✓" else label)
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
                    OutlinedButton(
                        onClick = {
                            selectedCategoryCode = null
                            viewModel.updateCategory(null)
                        }
                    ) {
                        Text(if (selectedCategoryCode == null) "Toutes catégories ✓" else "Toutes catégories")
                    }
                    categories.forEach { category ->
                        OutlinedButton(
                            onClick = {
                                selectedCategoryCode = category.code
                                viewModel.updateCategory(category.code)
                            }
                        ) {
                            val active = selectedCategoryCode == category.code
                            Text(if (active) "${category.code} ✓" else category.code)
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
                    CatalogSort.entries.forEach { sort ->
                        OutlinedButton(
                            onClick = {
                                selectedSort = sort
                                viewModel.updateSort(sort)
                            }
                        ) {
                            val active = selectedSort == sort
                            val label = when (sort) {
                                CatalogSort.DATE_DESC -> "Date"
                                CatalogSort.TARGET_PRICE_DESC -> "Prix"
                                CatalogSort.MARGIN_DESC -> "Marge"
                                CatalogSort.STATUS -> "Statut"
                            }
                            Text(if (active) "$label ✓" else label)
                        }
                    }
                }
            }
            item {
                Text(
                    text = "${articles.size} résultat(s)",
                    style = MaterialTheme.typography.bodySmall,
                    color = Color(0xFF475569)
                )
            }

            items(articles, key = { it.article.id }) { article ->
                CatalogCard(
                    article = article,
                    isAdmin = isAdmin,
                    onOpen = { onOpenArticle(article.article.id) }
                )
            }
        }
    }
}

@Composable
private fun CatalogCard(
    article: ArticleWithRelations,
    isAdmin: Boolean,
    onOpen: () -> Unit
) {
    val thumbnailUri = article.photos.firstOrNull()?.contentUri
    val displayPrice = article.listingPrices.maxOfOrNull { it.targetPriceCents }?.toLong()
        ?: article.article.purchasePriceCents.toLong()
    val (statusLabel, statusBg, statusFg) = statusChipColors(article.article.status)

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onOpen() },
        shape = RoundedCornerShape(18.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 5.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White.copy(alpha = 0.96f))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (thumbnailUri.isNullOrBlank()) {
                Box(
                    modifier = Modifier
                        .size(80.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color(0xFFE2E8F0)),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "PHOTO",
                        color = Color(0xFF475569),
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            } else {
                AsyncImage(
                    model = thumbnailUri,
                    contentDescription = "Image article",
                    modifier = Modifier
                        .size(80.dp)
                        .clip(RoundedCornerShape(12.dp)),
                    contentScale = ContentScale.Crop
                )
            }

            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                Text(
                    text = article.article.title,
                    style = MaterialTheme.typography.titleMedium,
                    color = Color(0xFF0F172A),
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "REF: ${toReadableReference(article.article.internalReference)}",
                    style = MaterialTheme.typography.bodySmall,
                    fontFamily = FontFamily.Monospace,
                    color = Color(0xFF64748B)
                )

                Spacer(modifier = Modifier.height(6.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(999.dp))
                            .background(statusBg)
                            .padding(horizontal = 10.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = statusLabel,
                            style = MaterialTheme.typography.bodySmall,
                            color = statusFg,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Spacer(modifier = Modifier.weight(1f))
                    Text(
                        text = toEuroLabel(displayPrice),
                        style = MaterialTheme.typography.titleMedium,
                        color = Color(0xFF1E293B),
                        fontWeight = FontWeight.Bold
                    )
                }

                if (isAdmin) {
                    Text(
                        text = "Achat: ${toEuroLabel(article.article.purchasePriceCents.toLong())}",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color(0xFF64748B)
                    )
                }
            }
        }
    }
}

private fun statusChipColors(status: ArticleStatus): Triple<String, Color, Color> {
    return when (status) {
        ArticleStatus.IN_STOCK -> Triple("EN STOCK", Color(0xFFE0F7FA), Color(0xFF006064))
        ArticleStatus.PUBLISHED -> Triple("PUBLIÉ", Color(0xFFFFE0B2), Color(0xFFE65100))
        ArticleStatus.SOLD -> Triple("VENDU", Color(0xFFEEEEEE), Color(0xFF616161))
        ArticleStatus.ARCHIVED -> Triple("ARCHIVÉ", Color(0xFFE2E8F0), Color(0xFF334155))
    }
}
