package com.ninevastudios.fancycards.data

import kotlinx.coroutines.flow.Flow

interface FancyCardsRepository {

    suspend fun addUser(vararg user: User): List<Long>

    suspend fun addCard(vararg card: Card): List<Long>

    suspend fun addBrand(vararg brand: Brand): List<Long>

    suspend fun addCardBrandReference(vararg ref: CardBrandCrossRef): List<Long>

    suspend fun getUserById(userId: Long): Flow<User?>

    suspend fun getUserCardsWithBrandById(userId: Long): Flow<UserWithBrandedCard?>

    suspend fun getCardsWithBrandsForActiveUser(): Flow<UserWithBrandedCard?>

    suspend fun getCurrentUser(): Flow<User?>

    suspend fun getAllUsers(): Flow<List<User>>

    suspend fun getAllBrands(): Flow<List<Brand>>

    suspend fun deleteUserById(userId: Long)

    suspend fun deleteAllUsers()

    suspend fun cacheActiveUser(user: User)

    suspend fun updateCurrentUser(user: User): Int

    suspend fun updateCard(card: Card): Int

    suspend fun deleteCard(card: Card): Int
}