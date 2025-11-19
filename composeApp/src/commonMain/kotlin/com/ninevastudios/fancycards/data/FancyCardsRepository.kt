package com.ninevastudios.fancycards.data

import kotlinx.coroutines.flow.Flow

interface FancyCardsRepository {

    suspend fun addUser(vararg user: User)

    suspend fun addCard(vararg card: Card)

    suspend fun addBrand(vararg brand: Brand )

    suspend fun addCardBrandReference(vararg ref: CardBrandCrossRef)

    suspend fun getUserById(userId: Long): Flow<User?>

    suspend fun getUserCardsWithBrandById(userId: Long): Flow<UserWithBrandedCard?>

    suspend fun getCardsWithBrandsForActiveUser(): Flow<UserWithBrandedCard?>

    suspend fun getAllUsers(): Flow<List<User>>

    suspend fun deleteUserById(userId: Long)

    suspend fun deleteAllUsers()

    suspend fun cacheActiveUser(user: User)

    suspend fun updateCard(card: Card): Int

    suspend fun deleteCard(card: Card): Int
}