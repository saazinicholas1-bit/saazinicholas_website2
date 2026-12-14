package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.data.model.CurriculumGradingConfig
import kotlinx.coroutines.flow.Flow

@Dao
interface CurriculumConfigDao {

  @Query("SELECT * FROM curriculum_grading_config WHERE id = 1 LIMIT 1")
  fun getConfig(): Flow<CurriculumGradingConfig?>

  @Query("SELECT * FROM curriculum_grading_config WHERE id = 1 LIMIT 1")
  suspend fun getConfigDirect(): CurriculumGradingConfig?

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun upsertConfig(config: CurriculumGradingConfig)
}
