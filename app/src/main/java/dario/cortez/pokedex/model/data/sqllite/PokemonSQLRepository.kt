package dario.cortez.pokedex.model.data.sqllite

import dario.cortez.pokedex.model.data.interfaces.IPokemonDAO
import dario.cortez.pokedex.model.data.interfaces.IPokemonRepository
import dario.cortez.pokedex.model.domain.Pokemon

// Puente entre el ViewModel y la DAO. El hilo (Dispatchers.IO) ya lo maneja la DAO.
class PokemonSQLRepository(private val dao: IPokemonDAO) : IPokemonRepository {

    override suspend fun addPokemon(pokemon: Pokemon) {
        // Validación básica antes de llegar a la base de datos
        if (pokemon.name.isBlank() || pokemon.number <= 0) return
        dao.insertPokemon(pokemon)
    }

    override suspend fun getPokemons(): List<Pokemon> {
        return dao.getAllPokemons()
    }

    override suspend fun getFavoritePokemons(): List<Pokemon> {
        return dao.getFavoritePokemons()
    }

    override suspend fun getPokemonsByType(type: String): List<Pokemon> {
        if (type.isBlank()) return emptyList()
        return dao.getPokemonsByType(type)
    }

    override suspend fun updatePokemon(pokemon: Pokemon) {
        dao.updatePokemon(pokemon)
    }

    override suspend fun deletePokemon(id: Int) {
        val pokemon = dao.getPokemonById(id) ?: return
        dao.deletePokemon(pokemon)
    }
}
