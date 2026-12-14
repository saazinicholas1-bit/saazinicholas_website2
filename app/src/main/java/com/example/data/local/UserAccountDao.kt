package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.data.model.UserAccount
import kotlinx.coroutines.flow.Flow

@Dao
interface UserAccountDao {

  @Query("SELECT * FROM user_accounts ORDER BY displayName ASC")
  fun getAllUsers(): Flow<List<UserAccount>>

  @Query("SELECT * FROM user_accounts WHERE username = :identifier OR email = :identifier LIMIT 1")
  suspend fun findUserByIdentifier(identifier: String): UserAccount?

  @Query("SELECT * FROM user_accounts WHERE (username = :identifier OR email = :identifier) AND password = :pass LIMIT 1")
  suspend fun authenticate(identifier: String, pass: String): UserAccount?

  @Query("SELECT * FROM user_accounts WHERE id = :id LIMIT 1")
  fun getUserById(id: Long): Flow<UserAccount?>

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertUser(user: UserAccount): Long

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertUsers(users: List<UserAccount>)

  @Update
  suspend fun updateUser(user: UserAccount)

  @Query("UPDATE user_accounts SET password = :newPass WHERE id = :userId")
  suspend fun updatePassword(userId: Long, newPass: String)
}
