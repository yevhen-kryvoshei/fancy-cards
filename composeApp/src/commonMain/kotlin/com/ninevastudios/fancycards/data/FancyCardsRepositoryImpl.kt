package com.ninevastudios.fancycards.data

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.longPreferencesKey
import com.ninevastudios.fancycards.domain.FancyCardsRepository
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flatMapMerge
import kotlinx.coroutines.flow.map

private const val ACTIVE_USER_ID_KEY = "current_active_user_id"

class FancyCardsRepositoryImpl(
    private val fancyCardsDao: FancyCardsDao,
    private val dataStore: DataStore<Preferences>
): FancyCardsRepository {

    override suspend fun addUser(vararg user: User) {
        fancyCardsDao.insertUser(*user)
    }

    override suspend fun addCard(vararg card: Card) {
        fancyCardsDao.insertCard(*card)
    }

    override suspend fun addBrand(vararg brand: Brand) {
        fancyCardsDao.insertBrand(*brand)
    }

    override suspend fun addCardBrandReference(vararg ref: CardBrandCrossRef) {
        fancyCardsDao.insertCardBrandRef(*ref)
    }

    override suspend fun getUserById(userId: Long): Flow<User?> {
        return fancyCardsDao.getUserById(userId)
    }

    override suspend fun getUserCardsWithBrandById(userId: Long): Flow<UserWithBrandedCard?> {
        return fancyCardsDao.getUserCardsWithBrandById(userId)
    }

    @OptIn(ExperimentalCoroutinesApi::class)
    override suspend fun getCardsWithBrandsForActiveUser(): Flow<UserWithBrandedCard?> {
        val key = longPreferencesKey(ACTIVE_USER_ID_KEY)
        val userIdFlow = dataStore.data.map { prefs ->
            prefs[key] ?: 0L
        }
        return userIdFlow.flatMapMerge { userId ->
            fancyCardsDao.getUserCardsWithBrandById(userId)
        }
    }

    override suspend fun getAllUsers(): Flow<List<User>> {
        return fancyCardsDao.getAllUsers()
    }

    override suspend fun deleteUserById(userId: Long) {
        fancyCardsDao.deleteUserById(userId)
    }

    override suspend fun deleteAllUsers() {
        fancyCardsDao.deleteAllUsed()
    }

    override suspend fun cacheActiveUser(user: User) {
        val key = longPreferencesKey(ACTIVE_USER_ID_KEY)
        dataStore.edit { prefs ->
            prefs[key] = user.userId
        }
    }

    override suspend fun updateCard(card: Card): Int {
        return fancyCardsDao.updateCard(card)
    }

    override suspend fun deleteCard(card: Card): Int {
        return fancyCardsDao.deleteCard(card)
    }
}
