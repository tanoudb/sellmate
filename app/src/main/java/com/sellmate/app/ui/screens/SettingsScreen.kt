package com.sellmate.app.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.sellmate.app.domain.model.UserRole
import com.sellmate.app.domain.model.labelFr
import com.sellmate.app.ui.viewmodel.SettingsViewModel

@Composable
fun SettingsScreen(
    isAdmin: Boolean,
    currentUserEmail: String,
    viewModel: SettingsViewModel
) {
    val categories by viewModel.categories.collectAsStateWithLifecycle()
    val users by viewModel.users.collectAsStateWithLifecycle()
    val message by viewModel.message.collectAsStateWithLifecycle()
    val error by viewModel.error.collectAsStateWithLifecycle()

    var categoryCode by remember { mutableStateOf("") }
    var categoryLabel by remember { mutableStateOf("") }
    var newUserEmail by remember { mutableStateOf("") }
    var newUserPassword by remember { mutableStateOf("") }
    var newUserRole by remember { mutableStateOf(UserRole.SELLER) }

    FuturisticBackground {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp),
            contentPadding = PaddingValues(vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            item {
                Text("Paramètres", style = MaterialTheme.typography.headlineSmall)
                Text("Session locale: $currentUserEmail")
                Text("Mode local sécurisé activé")
            }

            item {
                message?.let { Text(it, color = MaterialTheme.colorScheme.primary) }
                error?.let { Text(it, color = MaterialTheme.colorScheme.error) }
            }

            if (isAdmin) {
                item {
                    Text("Catégories", style = MaterialTheme.typography.titleMedium)
                }
                item {
                    OutlinedTextField(
                        value = categoryCode,
                        onValueChange = { categoryCode = it.uppercase().take(3) },
                        label = { Text("Code (3)") },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
                item {
                    OutlinedTextField(
                        value = categoryLabel,
                        onValueChange = { categoryLabel = it },
                        label = { Text("Libellé") },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
                item {
                    Button(
                        onClick = { viewModel.saveCategory(categoryCode, categoryLabel) },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Enregistrer catégorie")
                    }
                }
                items(categories, key = { it.code }) { cat ->
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text("${cat.code} - ${cat.label} (${if (cat.isActive) "actif" else "inactif"})")
                        Button(
                            onClick = { viewModel.disableOrDeleteCategory(cat.code) },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(if (cat.isSystem) "Désactiver" else "Supprimer")
                        }
                    }
                }

                item {
                    Text("Utilisateurs", style = MaterialTheme.typography.titleMedium)
                }
                item {
                    OutlinedTextField(
                        value = newUserEmail,
                        onValueChange = { newUserEmail = it },
                        label = { Text("Email utilisateur") },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
                item {
                    OutlinedTextField(
                        value = newUserPassword,
                        onValueChange = { newUserPassword = it },
                        label = { Text("Mot de passe (8+ caractères)") },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedButton(
                            onClick = { newUserRole = UserRole.SELLER },
                            modifier = Modifier.weight(1f)
                        ) {
                            Text(if (newUserRole == UserRole.SELLER) "Vendeur ✓" else "Vendeur")
                        }
                        OutlinedButton(
                            onClick = { newUserRole = UserRole.ADMIN },
                            modifier = Modifier.weight(1f)
                        ) {
                            Text(if (newUserRole == UserRole.ADMIN) "Admin ✓" else "Admin")
                        }
                    }
                }
                item {
                    Button(
                        onClick = {
                            viewModel.createUser(
                                email = newUserEmail,
                                password = newUserPassword,
                                role = newUserRole
                            )
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Créer utilisateur")
                    }
                }
                items(users, key = { it.id }) { user ->
                    Text(
                        text = "${user.email} - ${user.role.labelFr()} (${if (user.isActive) "actif" else "inactif"})",
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            } else {
                item {
                    Text("Accès limité")
                }
            }
        }
    }
}
