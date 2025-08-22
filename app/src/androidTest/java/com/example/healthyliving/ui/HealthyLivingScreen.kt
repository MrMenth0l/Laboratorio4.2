package com.example.healthyliving.ui

import android.util.Patterns
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.healthyliving.model.RecipeItem


@Composable
fun HealthyLivingScreen() {
    val items = remember { mutableStateListOf<RecipeItem>() }

    var toDelete by remember { mutableStateOf<RecipeItem?>(null) }
    var errorMsg by remember { mutableStateOf<String?>(null) }

    fun addItem(name: String, url: String) {
        val nameTrim = name.trim()
        val urlTrim = url.trim()

        errorMsg = when {
            nameTrim.isEmpty() || urlTrim.isEmpty() -> "No agregues campos vacíos."
            !Patterns.WEB_URL.matcher(urlTrim).matches() -> "La URL no parece válida."
            items.any { it.name.equals(nameTrim, ignoreCase = true) } -> "Ya existe una receta con ese nombre."
            else -> null
        }

        if (errorMsg == null) {
            items.add(RecipeItem(name = nameTrim, imageUrl = urlTrim))
        }
    }

    fun requestDelete(item: RecipeItem) { toDelete = item }
    fun confirmDelete() {
        toDelete?.let { items.remove(it) }
        toDelete = null
    }

    Scaffold(
        topBar = { CenterAlignedTopAppBar(title = { Text("Healthy Living") }) }
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .padding(16.dp)
                .fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            RecipeForm(onAdd = { n, u -> addItem(n, u) })

            if (errorMsg != null) {
                Text(
                    text = errorMsg!!,
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodyMedium
                )
            }

            Divider()

            RecipeList(
                items = items,
                onRequestDelete = { requestDelete(it) }
            )
        }
    }

    if (toDelete != null) {
        AlertDialog(
            onDismissRequest = { toDelete = null },
            confirmButton = {
                TextButton(onClick = { confirmDelete() }) { Text("Eliminar") }
            },
            dismissButton = {
                TextButton(onClick = { toDelete = null }) { Text("Cancelar") }
            },
            title = { Text("Eliminar receta") },
            text = { Text("¿Seguro que deseas eliminar \"${toDelete!!.name}\"?") }
        )
    }
}

@Composable
private fun RecipeForm(
    onAdd: (name: String, url: String) -> Unit
) {
    var name by rememberSaveable { mutableStateOf("") }
    var url by rememberSaveable { mutableStateOf("") }

    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        OutlinedTextField(
            value = name,
            onValueChange = { name = it },
            label = { Text("Nombre de la receta") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )
        OutlinedTextField(
            value = url,
            onValueChange = { url = it },
            label = { Text("URL de imagen (http/https)") },
            singleLine = true,
            keyboardOptions = androidx.compose.ui.text.input.KeyboardOptions(
                keyboardType = KeyboardType.Uri
            ),
            modifier = Modifier.fillMaxWidth()
        )
        Button(
            onClick = {
                onAdd(name, url)
                // limpia siempre (si quieres limpiarlo solo cuando pase validación,
                // mueve esta lógica a HealthyLivingScreen cuando errorMsg == null)
                name = ""
                url = ""
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Agregar")
        }
    }
}

@Composable
private fun RecipeList(
    items: List<RecipeItem>,
    onRequestDelete: (RecipeItem) -> Unit
) {
    if (items.isEmpty()) {
        Text("Agrega tus recetas para verlas aquí.")
        return
    }
    LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        items(items, key = { it.id }) { item ->
            RecipeCard(item = item, onClick = { onRequestDelete(item) })
        }
    }
}

@Composable
private fun RecipeCard(
    item: RecipeItem,
    onClick: () -> Unit
) {
    Card(
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
    ) {
        Row(Modifier.padding(12.dp), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            AsyncImage(
                model = item.imageUrl,
                contentDescription = item.name,
                contentScale = ContentScale.Crop,
                modifier = Modifier.size(72.dp)
            )
            Column(Modifier.weight(1f)) {
                Text(item.name, style = MaterialTheme.typography.titleMedium)
                Text(
                    item.imageUrl,
                    style = MaterialTheme.typography.bodySmall,
                    maxLines = 1
                )
            }
        }
    }
}