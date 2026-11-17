package com.example.data

import android.content.Context
import androidx.room.Dao
import androidx.room.Database
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface RoutineDao {
    @Query("SELECT * FROM routines ORDER BY isFavorite DESC, priority DESC, updatedAt DESC")
    fun observeAllRoutines(): Flow<List<RoutineEntity>>

    @Query("SELECT * FROM routines ORDER BY isFavorite DESC, priority DESC")
    suspend fun getAllRoutinesOnce(): List<RoutineEntity>

    @Query("SELECT * FROM routines WHERE id = :id LIMIT 1")
    suspend fun getRoutineById(id: String): RoutineEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertRoutine(routine: RoutineEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAllRoutines(routines: List<RoutineEntity>)

    @Update
    suspend fun updateRoutine(routine: RoutineEntity)

    @Query("DELETE FROM routines WHERE id = :id")
    suspend fun deleteRoutineById(id: String)

    @Query("UPDATE routines SET enabled = :enabled, updatedAt = :timestamp WHERE id = :id")
    suspend fun setRoutineEnabled(id: String, enabled: Boolean, timestamp: Long = System.currentTimeMillis())

    @Query("UPDATE routines SET isFavorite = :isFavorite, updatedAt = :timestamp WHERE id = :id")
    suspend fun setRoutineFavorite(id: String, isFavorite: Boolean, timestamp: Long = System.currentTimeMillis())

    @Query("SELECT * FROM routines WHERE groupId = :groupId ORDER BY isFavorite DESC, priority DESC, updatedAt DESC")
    fun observeRoutinesByGroup(groupId: String): Flow<List<RoutineEntity>>

    @Query("UPDATE routines SET groupId = :groupId, groupName = :groupName, updatedAt = :timestamp WHERE id = :routineId")
    suspend fun updateRoutineGroupAssignment(
        routineId: String,
        groupId: String,
        groupName: String,
        timestamp: Long = System.currentTimeMillis()
    )

    @Query("UPDATE routines SET groupId = :fallbackGroupId, groupName = :fallbackGroupName WHERE groupId = :deletedGroupId")
    suspend fun reassignRoutinesFromDeletedGroup(
        deletedGroupId: String,
        fallbackGroupId: String = "group_productivity",
        fallbackGroupName: String = "Productivity"
    )

    @Query("UPDATE routines SET enabled = 0")
    suspend fun disableAllRoutines()
}

@Dao
interface RoutineGroupDao {
    @Query("SELECT * FROM routine_groups ORDER BY displayOrder ASC, name ASC")
    fun observeAllGroups(): Flow<List<RoutineGroupEntity>>

    @Query("SELECT * FROM routine_groups ORDER BY displayOrder ASC, name ASC")
    suspend fun getAllGroupsOnce(): List<RoutineGroupEntity>

    @Query("SELECT * FROM routine_groups WHERE id = :id LIMIT 1")
    suspend fun getGroupById(id: String): RoutineGroupEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertGroup(group: RoutineGroupEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAllGroups(groups: List<RoutineGroupEntity>)

    @Query("DELETE FROM routine_groups WHERE id = :id AND isBuiltIn = 0")
    suspend fun deleteCustomGroupById(id: String)
}

@Dao
interface ModeDao {
    @Query("SELECT * FROM modes ORDER BY isFavorite DESC, isActive DESC, priority DESC, name ASC")
    fun observeAllModes(): Flow<List<ModeEntity>>

    @Query("SELECT * FROM modes ORDER BY isFavorite DESC, priority DESC")
    suspend fun getAllModesOnce(): List<ModeEntity>

    @Query("SELECT * FROM modes WHERE id = :id LIMIT 1")
    suspend fun getModeById(id: String): ModeEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertMode(mode: ModeEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAllModes(modes: List<ModeEntity>)

    @Query("UPDATE modes SET isFavorite = :isFavorite WHERE id = :id")
    suspend fun setModeFavorite(id: String, isFavorite: Boolean)

    @Query("DELETE FROM modes WHERE id = :id AND isBuiltIn = 0")
    suspend fun deleteCustomModeById(id: String)

    @Query("UPDATE modes SET isActive = 0, activatedAt = NULL")
    suspend fun deactivateAllModes()
}

@Dao
interface ExecutionLogDao {
    @Query("SELECT * FROM execution_logs ORDER BY startedAt DESC LIMIT 200")
    fun observeExecutionLogs(): Flow<List<ExecutionLogEntity>>

    @Query("SELECT * FROM execution_logs ORDER BY startedAt DESC LIMIT 50")
    suspend fun getRecentLogsOnce(): List<ExecutionLogEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertLog(log: ExecutionLogEntity)

    @Query("DELETE FROM execution_logs")
    suspend fun clearAllLogs()
}

@Dao
interface VariableDao {
    @Query("SELECT * FROM saved_variables ORDER BY key ASC")
    fun observeAllVariables(): Flow<List<VariableEntity>>

    @Query("SELECT * FROM saved_variables WHERE key = :key LIMIT 1")
    suspend fun getVariable(key: String): VariableEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun setVariable(variable: VariableEntity)

    @Query("DELETE FROM saved_variables WHERE key = :key")
    suspend fun deleteVariable(key: String)
}

@Dao
interface SavedLocationDao {
    @Query("SELECT * FROM saved_locations ORDER BY label ASC")
    fun observeAllLocations(): Flow<List<SavedLocationEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertLocation(location: SavedLocationEntity)

    @Query("DELETE FROM saved_locations WHERE id = :id")
    suspend fun deleteLocation(id: String)
}

@Database(
    entities = [
        RoutineEntity::class,
        RoutineGroupEntity::class,
        ModeEntity::class,
        ExecutionLogEntity::class,
        VariableEntity::class,
        SavedLocationEntity::class
    ],
    version = 4,
    exportSchema = false
)
@TypeConverters(AutomationConverters::class)
abstract class HyperRoutinesDatabase : RoomDatabase() {
    abstract fun routineDao(): RoutineDao
    abstract fun routineGroupDao(): RoutineGroupDao
    abstract fun modeDao(): ModeDao
    abstract fun executionLogDao(): ExecutionLogDao
    abstract fun variableDao(): VariableDao
    abstract fun savedLocationDao(): SavedLocationDao

    companion object {
        @Volatile
        private var INSTANCE: HyperRoutinesDatabase? = null

        fun getInstance(context: Context): HyperRoutinesDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    HyperRoutinesDatabase::class.java,
                    "hyperroutines_db"
                )
                    .fallbackToDestructiveMigration()
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
