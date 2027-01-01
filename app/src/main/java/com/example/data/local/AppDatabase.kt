package com.example.data.local

import android.content.Context
import androidx.room.*
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import com.example.data.TransitApi
import com.example.data.UserAddress
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject

@Entity(tableName = "address_cache", primaryKeys = ["owner", "id"])
data class AddressEntry(val owner: String, val id: String, val ciphertext: String, val fetched: Long)

@Dao
abstract class CacheDao {
    @Query("SELECT * FROM address_cache WHERE owner=:owner AND fetched>=:since ORDER BY id")
    abstract suspend fun entries(owner: String, since: Long): List<AddressEntry>

    @Query("DELETE FROM address_cache WHERE owner=:owner AND fetched>0")
    abstract suspend fun clear(owner: String)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    abstract suspend fun insert(entries: List<AddressEntry>)

    @Transaction
    open suspend fun replace(owner: String, entries: List<AddressEntry>) {
        clear(owner)
        insert(entries)
    }
}

@Database(entities = [AddressEntry::class], version = 2, exportSchema = false)
abstract class AppDatabase : RoomDatabase() {
    abstract fun cacheDao(): CacheDao

    companion object {
        // Legacy rows included unverified guest IDs. Preserve the data encrypted and
        // quarantined (fetched = 0). Never grant access based on a v1 profile.
        val migration = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("CREATE TABLE address_cache (owner TEXT NOT NULL, id TEXT NOT NULL, ciphertext TEXT NOT NULL, fetched INTEGER NOT NULL, PRIMARY KEY(owner,id))")
                for (table in listOf("cached_users", "cached_user_addresses")) {
                    db.query("SELECT * FROM $table").use { rows ->
                        while (rows.moveToNext()) {
                            val json = JSONObject()
                            rows.columnNames.forEachIndexed { i, field -> json.put(field, rows.getString(i) ?: JSONObject.NULL) }
                            val id = json.getString("id")
                            val owner = "legacy:$table:" + json.optString("user_id", id)
                            val ciphertext = PrivateStorage.seal(json.toString(), "$owner:$id")
                            db.execSQL("INSERT INTO address_cache VALUES(?,?,?,0)", arrayOf(owner, id, ciphertext))
                        }
                    }
                    db.execSQL("DROP TABLE $table")
                }
            }
        }

        @Volatile private var instance: AppDatabase? = null
        fun getDatabase(context: Context): AppDatabase = instance ?: synchronized(this) {
            instance ?: Room.databaseBuilder(context.applicationContext, AppDatabase::class.java, "murir_tin_offline_db")
                .addMigrations(migration).build().also { instance = it }
        }
    }
}

class LocalCacheRepository(private val dao: CacheDao) {
    private val adapter by lazy { TransitApi.moshi.adapter(UserAddress::class.java) }
    private fun purpose(owner: String, id: String) = com.example.BuildConfig.API_ORIGIN + ":$owner:$id"

    suspend fun replace(owner: String, addresses: List<UserAddress>) = withContext(Dispatchers.IO) {
        require(addresses.all { it.user_id == owner && it.id.isNotBlank() })
        val entries = addresses.map {
            AddressEntry(owner, it.id, PrivateStorage.seal(adapter.toJson(it), purpose(owner, it.id)), System.currentTimeMillis())
        }
        dao.replace(owner, entries)
    }

    suspend fun recent(owner: String): List<UserAddress> = withContext(Dispatchers.IO) {
        dao.entries(owner, System.currentTimeMillis() - 86400000L).mapNotNull {
            adapter.fromJson(PrivateStorage.open(it.ciphertext, purpose(owner, it.id)))
                ?.takeIf { row -> row.user_id == owner && row.id == it.id }
        }
    }

    suspend fun clear(owner: String) = dao.clear(owner)
}
