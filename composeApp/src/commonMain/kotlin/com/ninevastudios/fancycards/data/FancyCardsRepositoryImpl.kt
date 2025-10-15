package com.ninevastudios.fancycards.data

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import com.ninevastudios.fancycards.domain.FancyCardsRepository
import kotlinx.coroutines.flow.Flow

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

    override suspend fun getUserById(userId: Long): Flow<User?> {
        return fancyCardsDao.getUserById(userId)
    }

    override suspend fun getUserCardsWithBrandById(userId: Long): Flow<UserWithBrandedCard?> {
        return fancyCardsDao.getUserCardsWithBrandById(userId)
    }

    override suspend fun getCardsWithBrandsForActiveUser(): Flow<UserWithBrandedCard?> {
        val userId = 0L //Get current userId from data store
        return fancyCardsDao.getUserCardsWithBrandById(userId)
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
        // use data store for storing long value of userId
    }
}