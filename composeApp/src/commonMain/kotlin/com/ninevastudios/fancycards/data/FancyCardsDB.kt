package com.ninevastudios.fancycards.data

import androidx.room.AutoMigration
import androidx.room.ColumnInfo
import androidx.room.ConstructedBy
import androidx.room.Dao
import androidx.room.Database
import androidx.room.Delete
import androidx.room.Embedded
import androidx.room.Entity
import androidx.room.Index
import androidx.room.Insert
import androidx.room.Junction
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.Relation
import androidx.room.RoomDatabase
import androidx.room.RoomDatabaseConstructor
import androidx.room.Transaction
import androidx.room.Update
import androidx.room.migration.Migration
import androidx.sqlite.SQLiteConnection
import androidx.sqlite.execSQL
import kotlinx.coroutines.flow.Flow

@Database(
    version = 9,
    entities = [
        User::class,
        Card::class,
        Brand::class,
        CardBrandCrossRef::class
    ],
    autoMigrations = [
        AutoMigration(from = 1, to = 5),
        AutoMigration(from = 6, to = 9),
    ]
)
@ConstructedBy(FancyCardsDBConstructor::class)
abstract class FancyCardsDB : RoomDatabase() {
    abstract fun getDao(): FancyCardsDao
}

@Suppress("KotlinNoActualForExpect", "EXPECT_ACTUAL_CLASSIFIERS_ARE_IN_BETA_WARNING")
expect object FancyCardsDBConstructor: RoomDatabaseConstructor<FancyCardsDB> {
    override fun initialize(): FancyCardsDB
}

@Dao
interface FancyCardsDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertUser(vararg user: User): List<Long>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCard(vararg card: Card): List<Long>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBrand(vararg brand: Brand): List<Long>

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertCardBrandRef(vararg ref: CardBrandCrossRef): List<Long>

    @Query("SELECT * FROM User WHERE userId = :userId")
    fun getUserById(userId: Long): Flow<User?>

    @Query("SELECT * FROM User")
    fun getAllUsers(): Flow<List<User>>

    @Query("SELECT * FROM Brand")
    fun getAllBrands(): Flow<List<Brand>>

    @Transaction
    @Query("SELECT * FROM User WHERE userId = :userId")
    fun getUserCardsWithBrandById(userId: Long): Flow<UserWithBrandedCard?>

    @Query("DELETE FROM User WHERE userId = :userId")
    suspend fun deleteUserById(userId: Long)

    @Query("DELETE FROM User")
    suspend fun deleteAllUsed()

    @Update(onConflict = OnConflictStrategy.REPLACE)
    suspend fun updateCard(card: Card): Int

    @Delete
    suspend fun deleteCard(card: Card): Int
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
    val name: String? = "my_card_name",
    @ColumnInfo(defaultValue = "0") val hasGradient: Boolean = false,
    @ColumnInfo(defaultValue = "0") val hasRotationBySensor: Boolean = false,
    @ColumnInfo(defaultValue = "0") val isFavorite: Boolean = false
)

@Entity
data class Brand(
    @PrimaryKey val brandId: Long,
    val name: String,
    val smallLogoUrl: String,
    val largeLogoUrl: String,
    @ColumnInfo(defaultValue = "0xFF9fa8da") val accentColor: Long,
    @ColumnInfo(defaultValue = "0") val isCustom: Boolean = false,
)

@Entity(
    primaryKeys = ["cardId", "brandId"],
    indices = [Index("cardId"), Index("brandId")]
)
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

val migration_5_6 = object : Migration(5, 6) {
    override fun migrate(connection: SQLiteConnection) {
        connection.execSQL("ALTER TABLE Brand RENAME COLUMN logoUri TO smallLogoUrl")
        connection.execSQL("ALTER TABLE Brand ADD largeLogoUrl TEXT NOT NULL DEFAULT 'url'")
    }
}
