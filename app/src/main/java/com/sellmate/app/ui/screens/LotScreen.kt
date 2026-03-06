package com.sellmate.app.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.sellmate.app.ui.viewmodel.LotViewModel
import kotlin.math.roundToInt

@Composable
fun LotScreen(
    viewModel: LotViewModel
) {
    val lots by viewModel.lots.collectAsStateWithLifecycle()
    val articles by viewModel.articles.collectAsStateWithLifecycle()
    val message by viewModel.message.collectAsStateWithLifecycle()
    val error by viewModel.error.collectAsStateWithLifecycle()

    var name by remember { mutableStateOf("") }
    var cost by remember { mutableStateOf("") }
    var quantity by remember { mutableStateOf("") }
    val autoInputs = remember { mutableStateMapOf<Long, String>() }
    val manualInputs = remember { mutableStateMapOf<Long, String>() }

    FuturisticBackground {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp),
            contentPadding = PaddingValues(vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            item {
                Text("Lots", style = MaterialTheme.typography.headlineSmall)
                Text("Articles disponibles: ${articles.size}")
                Text(
                    "Exemples ID: ${
                        articles.take(8).joinToString { "${it.article.id}:${it.article.internalReference}" }
                    }",
                    style = MaterialTheme.typography.bodySmall
                )
            }

            item {
                message?.let { Text(it, color = MaterialTheme.colorScheme.primary) }
                error?.let { Text(it, color = MaterialTheme.colorScheme.error) }
            }

            item {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Nom lot") },
                    modifier = Modifier.fillMaxWidth()
                )
            }
            item {
                OutlinedTextField(
                    value = cost,
                    onValueChange = { cost = it },
                    label = { Text("Coût total (€)") },
                    modifier = Modifier.fillMaxWidth()
                )
            }
            item {
                OutlinedTextField(
                    value = quantity,
                    onValueChange = { quantity = it },
                    label = { Text("Quantité") },
                    modifier = Modifier.fillMaxWidth()
                )
            }
            item {
                Button(
                    onClick = {
                        viewModel.createLot(
                            name = name,
                            totalCostCents = euroInputToCents(cost),
                            quantity = quantity.toIntOrNull() ?: 0
                        )
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Créer le lot")
                }
            }

            items(lots, key = { it.id }) { lot ->
                Card(modifier = Modifier.fillMaxWidth()) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(lot.name, style = MaterialTheme.typography.titleMedium)
                        Text("Coût: ${toEuroLabel(lot.totalCostCents.toLong())}")
                        Text("Quantité: ${lot.quantity}")

                        OutlinedTextField(
                            value = autoInputs[lot.id] ?: "",
                            onValueChange = { autoInputs[lot.id] = it },
                            label = { Text("Auto: ID articles (ex 1,2,3)") },
                            modifier = Modifier.fillMaxWidth()
                        )
                        Button(
                            onClick = {
                                val ids = parseIdList(autoInputs[lot.id].orEmpty())
                                viewModel.allocateAutomatically(lot.id, ids)
                            },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("Allocation auto")
                        }

                        OutlinedTextField(
                            value = manualInputs[lot.id] ?: "",
                            onValueChange = { manualInputs[lot.id] = it },
                            label = { Text("Manuel: id:cout,id:cout (en centimes)") },
                            modifier = Modifier.fillMaxWidth()
                        )
                        Button(
                            onClick = {
                                val map = parseManualAllocations(manualInputs[lot.id].orEmpty())
                                viewModel.allocateManually(lot.id, map)
                            },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("Allocation manuelle")
                        }
                    }
                }
            }
        }
    }
}

private fun parseIdList(value: String): List<Long> {
    return value.split(',', ';', ' ', '\n')
        .mapNotNull { it.trim().toLongOrNull() }
        .distinct()
}

private fun parseManualAllocations(value: String): Map<Long, Int> {
    return value.split(',', ';', '\n')
        .mapNotNull { token ->
            val pair = token.trim()
            if (pair.isBlank()) return@mapNotNull null
            val parts = pair.split(':')
            if (parts.size != 2) return@mapNotNull null
            val id = parts[0].trim().toLongOrNull() ?: return@mapNotNull null
            val cents = parts[1].trim().toIntOrNull() ?: return@mapNotNull null
            id to cents
        }
        .toMap()
}

private fun euroInputToCents(input: String): Int {
    val normalized = input.trim().replace(',', '.')
    val value = normalized.toDoubleOrNull() ?: 0.0
    return (value * 100).roundToInt()
}
