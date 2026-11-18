package dario.cortez.pokedex.model.data.sqllite

import android.provider.BaseColumns

object Contract {
    object Pokemons : BaseColumns {
        const val TABLE_NAME = "Pokemons"
        const val COLUMN_ID = BaseColumns._ID
        const val COLUMN_NAME_NUMBER = "number"
        const val COLUMN_NAME_NAME = "name"
        const val COLUMN_NAME_TYPE = "type"
        const val COLUMN_NAME_DESCRIPTION = "description"
    }
}
