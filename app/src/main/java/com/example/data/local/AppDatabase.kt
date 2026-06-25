package com.example.data.local

import android.content.Context
import androidx.room.*
import com.example.data.User
import com.example.data.UserAddress
import com.example.data.UserRole
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

@Entity(tableName = "cached_users")
data class CachedUser(
    @PrimaryKey val id: String,
    val phoneNumber: String,
    val phoneVerified: Boolean,
    val email: String?,
    val emailVerified: Boolean,
    val username: String?,
    val fullName: String,
    val role: String,
    val isActive: Boolean,
    val accountStatus: String
)

@Entity(tableName = "cached_user_addresses")
data class CachedUserAddress(
    @PrimaryKey val id: String,
    val user_id: String,
    val full_name: String,
    val phone_number: String,
    val division_id: Long,
    val district_id: Long,
    val area: String,
    val road_or_village: String,
    val house_or_holding: String?,
    val landmark: String?,
    val postal_code: String?,
    val address_type: String,
    val is_default: Boolean,
    val created_at: String?,
    val updated_at: String?
)

@Dao
interface CacheDao {
    // User profile caching methods
    @Query("SELECT * FROM cached_users LIMIT 1")
    fun getCachedUser(): Flow<CachedUser?>

    @Query("SELECT * FROM cached_users LIMIT 1")
    suspend fun getCachedUserOnce(): CachedUser?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertUser(user: CachedUser)

    @Query("DELETE FROM cached_users")
    suspend fun clearUser()

    // Address caching methods
    @Query("SELECT * FROM cached_user_addresses WHERE user_id = :userId")
    fun getCachedAddressesForUser(userId: String): Flow<List<CachedUserAddress>>

    @Query("SELECT * FROM cached_user_addresses WHERE user_id = :userId")
    suspend fun getCachedAddressesOnce(userId: String): List<CachedUserAddress>

    @Query("SELECT * FROM cached_user_addresses WHERE id = :id LIMIT 1")
    suspend fun getCachedAddressById(id: String): CachedUserAddress?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAddress(address: CachedUserAddress)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAddresses(addresses: List<CachedUserAddress>)

    @Query("DELETE FROM cached_user_addresses WHERE id = :id")
    suspend fun deleteAddressById(id: String)

    @Query("DELETE FROM cached_user_addresses WHERE user_id = :userId")
    suspend fun clearAddressesForUser(userId: String)
}

@Database(
    entities = [CachedUser::class, CachedUserAddress::class],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun cacheDao(): CacheDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "murir_tin_offline_db"
                )
                .fallbackToDestructiveMigration()
                .build()
                INSTANCE = instance
                instance
            }
        }
    }
}

class LocalCacheRepository(private val cacheDao: CacheDao) {

    val cachedUser: Flow<User?> = cacheDao.getCachedUser().map { cached ->
        cached?.let {
            User(
                id = it.id,
                phoneNumber = it.phoneNumber,
                phoneVerified = it.phoneVerified,
                email = it.email,
                emailVerified = it.emailVerified,
                username = it.username,
                fullName = it.fullName,
                role = try { UserRole.valueOf(it.role) } catch (e: Exception) { UserRole.PASSENGER },
                isActive = it.isActive,
                accountStatus = it.accountStatus
            )
        }
    }

    suspend fun getCachedUserOnce(): User? {
        return cacheDao.getCachedUserOnce()?.let {
            User(
                id = it.id,
                phoneNumber = it.phoneNumber,
                phoneVerified = it.phoneVerified,
                email = it.email,
                emailVerified = it.emailVerified,
                username = it.username,
                fullName = it.fullName,
                role = try { UserRole.valueOf(it.role) } catch (e: Exception) { UserRole.PASSENGER },
                isActive = it.isActive,
                accountStatus = it.accountStatus
            )
        }
    }

    fun getCachedAddresses(userId: String): Flow<List<UserAddress>> {
        return cacheDao.getCachedAddressesForUser(userId).map { list ->
            list.map {
                UserAddress(
                    id = it.id,
                    user_id = it.user_id,
                    full_name = it.full_name,
                    phone_number = it.phone_number,
                    division_id = it.division_id,
                    district_id = it.district_id,
                    area = it.area,
                    road_or_village = it.road_or_village,
                    house_or_holding = it.house_or_holding,
                    landmark = it.landmark,
                    postal_code = it.postal_code,
                    address_type = it.address_type,
                    is_default = it.is_default,
                    created_at = it.created_at,
                    updated_at = it.updated_at
                )
            }
        }
    }

    suspend fun getCachedAddressesOnce(userId: String): List<UserAddress> {
        return cacheDao.getCachedAddressesOnce(userId).map {
            UserAddress(
                id = it.id,
                user_id = it.user_id,
                full_name = it.full_name,
                phone_number = it.phone_number,
                division_id = it.division_id,
                district_id = it.district_id,
                area = it.area,
                road_or_village = it.road_or_village,
                house_or_holding = it.house_or_holding,
                landmark = it.landmark,
                postal_code = it.postal_code,
                address_type = it.address_type,
                is_default = it.is_default,
                created_at = it.created_at,
                updated_at = it.updated_at
            )
        }
    }

    suspend fun saveUser(user: User) {
        cacheDao.insertUser(
            CachedUser(
                id = user.id,
                phoneNumber = user.phoneNumber,
                phoneVerified = user.phoneVerified,
                email = user.email,
                emailVerified = user.emailVerified,
                username = user.username,
                fullName = user.fullName,
                role = user.role.name,
                isActive = user.isActive,
                accountStatus = user.accountStatus
            )
        )
    }

    suspend fun clearUser() {
        cacheDao.clearUser()
    }

    suspend fun saveAddress(address: UserAddress) {
        cacheDao.insertAddress(
            CachedUserAddress(
                id = address.id,
                user_id = address.user_id,
                full_name = address.full_name,
                phone_number = address.phone_number,
                division_id = address.division_id,
                district_id = address.district_id,
                area = address.area,
                road_or_village = address.road_or_village,
                house_or_holding = address.house_or_holding,
                landmark = address.landmark,
                postal_code = address.postal_code,
                address_type = address.address_type,
                is_default = address.is_default,
                created_at = address.created_at,
                updated_at = address.updated_at
            )
        )
    }

    suspend fun saveAddresses(addresses: List<UserAddress>) {
        cacheDao.insertAddresses(addresses.map { address ->
            CachedUserAddress(
                id = address.id,
                user_id = address.user_id,
                full_name = address.full_name,
                phone_number = address.phone_number,
                division_id = address.division_id,
                district_id = address.district_id,
                area = address.area,
                road_or_village = address.road_or_village,
                house_or_holding = address.house_or_holding,
                landmark = address.landmark,
                postal_code = address.postal_code,
                address_type = address.address_type,
                is_default = address.is_default,
                created_at = address.created_at,
                updated_at = address.updated_at
            )
        })
    }

    suspend fun deleteAddress(id: String) {
        cacheDao.deleteAddressById(id)
    }

    suspend fun clearAddressesForUser(userId: String) {
        cacheDao.clearAddressesForUser(userId)
    }
}
