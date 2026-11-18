package dario.cortez.pokedex.model.data.sqllite

import dario.cortez.pokedex.model.data.interfaces.IPokemonDAO
import dario.cortez.pokedex.model.domain.Pokemon
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class PokemonDAO(private val helper: DataBaseHelper) : IPokemonDAO {

    val mapper = PokemonMapper()

    override suspend fun insertPokemon(pokemon: Pokemon) {
        withContext(Dispatchers.IO) {
            val db = helper.writableDatabase
            db.insert(Contract.Pokemons.TABLE_NAME, null, mapper.getContentValues(pokemon))
            db.close()
        }
    }

    override suspend fun getAllPokemons(): List<Pokemon> {
        return withContext(Dispatchers.IO) {
            val db = helper.readableDatabase
            val query = "SELECT * FROM ${Contract.Pokemons.TABLE_NAME}"

            val cursor = db.rawQuery(query, null)
            cursor.use { c ->
                buildList {
                    while (c.moveToNext()) {
                        add(mapper.getPokemon(c))
                    }
                }
            }
        }
    }

    override suspend fun getPokemonById(id: Int): Pokemon? {
        return withContext(Dispatchers.IO) {
            val db = helper.readableDatabase
            val cursor = db.query(
                Contract.Pokemons.TABLE_NAME,
                null,                                   // todas las columnas
                "${Contract.Pokemons.COLUMN_ID} = ?",   // WHERE
                arrayOf(id.toString()),                 // valores para el ?
                null, null, null
            )
            cursor.use { c ->
                if (c.moveToFirst()) mapper.getPokemon(c) else null
            }
        }
    }

    // Todavía no se guarda en la base de datos si un pokemon es favorito
    override suspend fun getFavoritePokemons(): List<Pokemon> {
        return emptyList()
    }

    override suspend fun getPokemonsByType(type: String): List<Pokemon> {
        return withContext(Dispatchers.IO) {
            val db = helper.readableDatabase
            // LIKE para que "Poison" también encuentre a los de tipo "Grass/Poison"
            val cursor = db.query(
                Contract.Pokemons.TABLE_NAME,
                null,
                "${Contract.Pokemons.COLUMN_NAME_TYPE} LIKE ?",
                arrayOf("%$type%"),
                null, null, null
            )
            cursor.use { c ->
                buildList {
                    while (c.moveToNext()) {
                        add(mapper.getPokemon(c))
                    }
                }
            }
        }
    }

    // Pokemon no tiene id, así que se identifica por su número
    override suspend fun updatePokemon(pokemon: Pokemon) {
        withContext(Dispatchers.IO) {
            val db = helper.writableDatabase
            db.update(
                Contract.Pokemons.TABLE_NAME,
                mapper.getContentValues(pokemon),
                "${Contract.Pokemons.COLUMN_NAME_NUMBER} = ?",
                arrayOf(pokemon.number.toString())
            )
            db.close()
        }
    }

    override suspend fun deletePokemon(pokemon: Pokemon) {
        withContext(Dispatchers.IO) {
            val db = helper.writableDatabase
            db.delete(
                Contract.Pokemons.TABLE_NAME,
                "${Contract.Pokemons.COLUMN_NAME_NUMBER} = ?",
                arrayOf(pokemon.number.toString())
            )
            db.close()
        }
    }
}
