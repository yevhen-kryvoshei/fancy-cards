package com.ninevastudios.fancycards.data

import androidx.room.Dao
import androidx.room.Database
import androidx.room.Embedded
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.Junction
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.Relation
import androidx.room.RoomDatabase
import androidx.room.Transaction

@Database(
    version = 1,
    entities = [
        User::class,
        Card::class,
        Brand::class,
        CardBrandCrossRef::class
    ]
)

abstract class FancyCardsDB : RoomDatabase() {
    abstract fun getDao(): FancyCardsDao
}

@Dao
interface FancyCardsDao {

    @Transaction
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertUser(vararg userWithBrandedCard: UserWithBrandedCard): Long
}

@Entity
data class User(
    @PrimaryKey val userId: Long,
    val name: String,
    val imageUri: String?
)

@Entity
data class Card(
    @PrimaryKey val cardId: Long,
    val ownerId: Long,
    val number: String,
)

@Entity
data class Brand(
    @PrimaryKey val brandId: Long,
    val name: String,
    val logoUri: String
)

@Entity(primaryKeys = ["cardId", "brandId"])
data class CardBrandCrossRef(
    val cardId: Long,
    val brandId: Long
)

data class CardWithBrand(
    @Embedded val card: Card,
    @Relation(
        parentColumn = "cardId",
        entityColumn = "brandId",
        associateBy = Junction(CardBrandCrossRef::class)
    )
    val brand: Brand
)

data class UserWithBrandedCard(
    @Embedded val user: User,
    @Relation(
        entity = Card::class,
        parentColumn = "userId",
        entityColumn = "ownerId"
    )
    val cards: List<CardWithBrand>
)
