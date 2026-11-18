package dario.cortez.pokedex.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuAnchorType
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import dario.cortez.pokedex.model.data.interfaces.IPokemonRepository
import dario.cortez.pokedex.model.domain.Pokemon
import dario.cortez.pokedex.model.domain.pokemonTypes
import dario.cortez.pokedex.ui.theme.PokedexTheme
import dario.cortez.pokedex.viewmodel.AddPokemonViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddPokemonScreen(innerPadding: PaddingValues, addPokemonViewModel: AddPokemonViewModel) {
    var number by remember { mutableStateOf("") }
    var name by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var openType by remember { mutableStateOf(false) }
    var type by remember { mutableStateOf(pokemonTypes.getOrElse(0) { "" }) }

    // El Flow se usa como estado para tratarlo como una lista
    val pokemonList by addPokemonViewModel.pokemons.collectAsStateWithLifecycle()

    // Al abrir la pantalla se cargan los pokemones guardados en la base de datos
    LaunchedEffect(Unit) { addPokemonViewModel.loadPokemons() }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(innerPadding),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(15.dp)
    ) {
        Text("Agregar Pokemon", style = MaterialTheme.typography.titleLarge)
        Spacer(Modifier.size(20.dp))
        TextField(
            value = number,
            onValueChange = { number = it },
            label = { Text("Numero de pokemon") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
        )
        TextField(value = name, onValueChange = { name = it }, label = { Text("Nombre") })
        ExposedDropdownMenuBox(expanded = openType, onExpandedChange = { openType = it }) {
            OutlinedTextField(
                value = type,
                onValueChange = {},
                readOnly = true,
                label = { Text("Selecciona un tipo") },
                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = openType) },
                modifier = Modifier.menuAnchor(ExposedDropdownMenuAnchorType.PrimaryNotEditable)
            )
            ExposedDropdownMenu(
                expanded = openType,
                onDismissRequest = { openType = false }
            ) {
                pokemonTypes.forEach { t ->
                    DropdownMenuItem(text = { Text(t) }, onClick = {
                        type = t
                        openType = false
                    })
                }
            }
        }
        TextField(value = description, onValueChange = { description = it }, label = { Text("Descripcion") })
        Spacer(Modifier.size(15.dp))
        Button(onClick = {
            // toIntOrNull evita que la app se cierre si el número está vacío o no es válido
            val pokemonNumber = number.toString().toIntOrNull() ?: 0
            addPokemonViewModel.savePokemon(
                name = name.toString(),
                type = type,
                number = pokemonNumber,
                description = description.toString()
            )
        }) {
            Text("Agregar pokemon")
        }
        if (addPokemonViewModel.pokemonSaved) {
            Text("Pokemon guardado", style = MaterialTheme.typography.labelMedium)
        }

        // Solo para demostrar lo que hay en la base de datos
        LazyColumn(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .padding(horizontal = 10.dp)
        ) {
            items(pokemonList) { pokemon ->
                Text(pokemon.toString())
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun AddPokemonScreenPreview() {
    // Repositorio falso, solo para que el Preview funcione sin base de datos
    val fakeRepository = object : IPokemonRepository {
        override suspend fun addPokemon(pokemon: Pokemon) {}
        override suspend fun getPokemons(): List<Pokemon> = emptyList()
        override suspend fun getFavoritePokemons(): List<Pokemon> = emptyList()
        override suspend fun getPokemonsByType(type: String): List<Pokemon> = emptyList()
        override suspend fun updatePokemon(pokemon: Pokemon) {}
        override suspend fun deletePokemon(id: Int) {}
    }
    PokedexTheme {
        AddPokemonScreen(
            innerPadding = PaddingValues(0.dp),
            addPokemonViewModel = AddPokemonViewModel(fakeRepository)
        )
    }
}
