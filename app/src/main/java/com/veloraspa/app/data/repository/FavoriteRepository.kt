package com.veloraspa.app.data.repository

import com.veloraspa.app.data.local.Favorite
import com.veloraspa.app.data.local.FavoriteDao
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first

class FavoriteRepository(private val dao: FavoriteDao) {

    fun getFavorites(userId: Int): Flow<List<Favorite>> = dao.getFavoritesByUser(userId)

    fun getFavoriteServices(userId: Int): Flow<List<Favorite>> =
        dao.getFavoritesByType(userId, Favorite.TYPE_SERVICE)

    fun getFavoriteSpecialists(userId: Int): Flow<List<Favorite>> =
        dao.getFavoritesByType(userId, Favorite.TYPE_SPECIALIST)

    fun isFavorite(userId: Int, itemId: Int, itemType: String): Flow<Boolean> =
        dao.isFavorite(userId, itemId, itemType)

    suspend fun addFavorite(userId: Int, itemId: Int, itemType: String) {
        dao.insert(Favorite(userId = userId, itemId = itemId, itemType = itemType))
    }

    suspend fun removeFavorite(userId: Int, itemId: Int, itemType: String) {
        dao.removeFavorite(userId, itemId, itemType)
    }

    // Adds the item if it is not a favorite yet, otherwise removes it
    suspend fun toggleFavorite(userId: Int, itemId: Int, itemType: String) {
        if (dao.isFavorite(userId, itemId, itemType).first()) {
            removeFavorite(userId, itemId, itemType)
        } else {
            addFavorite(userId, itemId, itemType)
        }
    }
}
