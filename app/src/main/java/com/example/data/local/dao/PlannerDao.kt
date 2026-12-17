package com.example.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.data.local.entity.CalendarEventEntity
import com.example.data.local.entity.ExternalTrendEntity
import com.example.data.local.entity.MasterVideoEntity
import com.example.data.local.entity.PerformanceSnapshotEntity
import com.example.data.local.entity.PlatformPublishingEntity
import com.example.data.local.entity.UploadTargetEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface PlannerDao {

    // Master Videos
    @Query("SELECT * FROM master_videos ORDER BY updatedAt DESC, id DESC")
    fun getAllMasterVideos(): Flow<List<MasterVideoEntity>>

    @Query("SELECT * FROM master_videos WHERE id = :id")
    suspend fun getMasterVideoById(id: Long): MasterVideoEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMasterVideo(video: MasterVideoEntity): Long

    @Update
    suspend fun updateMasterVideo(video: MasterVideoEntity)

    @Delete
    suspend fun deleteMasterVideo(video: MasterVideoEntity)

    @Query("DELETE FROM master_videos")
    suspend fun clearAllMasterVideos()

    // Platform Publishing Records
    @Query("SELECT * FROM platform_publishing_records ORDER BY updatedAt DESC, id DESC")
    fun getAllPublishingRecords(): Flow<List<PlatformPublishingEntity>>

    @Query("SELECT * FROM platform_publishing_records WHERE masterVideoId = :masterVideoId ORDER BY createdAt ASC, id ASC")
    fun getPublishingRecordsForVideo(masterVideoId: Long): Flow<List<PlatformPublishingEntity>>

    @Query("SELECT * FROM platform_publishing_records WHERE id = :id")
    suspend fun getPublishingRecordById(id: Long): PlatformPublishingEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPublishingRecord(record: PlatformPublishingEntity): Long

    @Update
    suspend fun updatePublishingRecord(record: PlatformPublishingEntity)

    @Delete
    suspend fun deletePublishingRecord(record: PlatformPublishingEntity)

    @Query("DELETE FROM platform_publishing_records")
    suspend fun clearAllPublishingRecords()

    // Performance Snapshots
    @Query("SELECT * FROM performance_snapshots ORDER BY snapshotDate ASC, id ASC")
    fun getAllPerformanceSnapshots(): Flow<List<PerformanceSnapshotEntity>>

    @Query("SELECT * FROM performance_snapshots WHERE publishingRecordId = :publishingRecordId ORDER BY snapshotDate DESC, id DESC LIMIT 1")
    suspend fun getLatestSnapshotForRecord(publishingRecordId: Long): PerformanceSnapshotEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPerformanceSnapshot(snapshot: PerformanceSnapshotEntity): Long

    @Delete
    suspend fun deletePerformanceSnapshot(snapshot: PerformanceSnapshotEntity)

    @Query("DELETE FROM performance_snapshots")
    suspend fun clearAllPerformanceSnapshots()

    // Calendar Events
    @Query("SELECT * FROM calendar_events ORDER BY scheduledDate ASC, scheduledTime ASC, id ASC")
    fun getAllCalendarEvents(): Flow<List<CalendarEventEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCalendarEvent(event: CalendarEventEntity): Long

    @Update
    suspend fun updateCalendarEvent(event: CalendarEventEntity)

    @Delete
    suspend fun deleteCalendarEvent(event: CalendarEventEntity)

    @Query("DELETE FROM calendar_events")
    suspend fun clearAllCalendarEvents()

    // Upload Targets (Daily / Weekly / Monthly global or per platform)
    @Query("SELECT * FROM upload_targets ORDER BY targetType ASC, platformName ASC")
    fun getAllUploadTargets(): Flow<List<UploadTargetEntity>>

    @Query("SELECT * FROM upload_targets WHERE LOWER(platformName) = LOWER(:platformName) AND targetType = :targetType LIMIT 1")
    suspend fun getUploadTarget(platformName: String, targetType: String): UploadTargetEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertUploadTarget(target: UploadTargetEntity): Long

    @Delete
    suspend fun deleteUploadTarget(target: UploadTargetEntity)

    @Query("DELETE FROM upload_targets")
    suspend fun clearAllUploadTargets()

    // External Trend Research
    @Query("SELECT * FROM external_trend_research ORDER BY researchDate DESC, id DESC")
    fun getAllExternalTrends(): Flow<List<ExternalTrendEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertExternalTrend(trend: ExternalTrendEntity): Long

    @Update
    suspend fun updateExternalTrend(trend: ExternalTrendEntity)

    @Delete
    suspend fun deleteExternalTrend(trend: ExternalTrendEntity)

    @Query("DELETE FROM external_trend_research")
    suspend fun clearAllExternalTrends()

    // Direct fetches & bulk inserts for Backup/Restore
    @Query("SELECT * FROM master_videos")
    suspend fun getAllMasterVideosDirect(): List<MasterVideoEntity>

    @Query("SELECT * FROM platform_publishing_records")
    suspend fun getAllPublishingRecordsDirect(): List<PlatformPublishingEntity>

    @Query("SELECT * FROM performance_snapshots")
    suspend fun getAllPerformanceSnapshotsDirect(): List<PerformanceSnapshotEntity>

    @Query("SELECT * FROM calendar_events")
    suspend fun getAllCalendarEventsDirect(): List<CalendarEventEntity>

    @Query("SELECT * FROM upload_targets")
    suspend fun getAllUploadTargetsDirect(): List<UploadTargetEntity>

    @Query("SELECT * FROM external_trend_research")
    suspend fun getAllExternalTrendsDirect(): List<ExternalTrendEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAllMasterVideos(videos: List<MasterVideoEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAllPublishingRecords(records: List<PlatformPublishingEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAllPerformanceSnapshots(snapshots: List<PerformanceSnapshotEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAllCalendarEvents(events: List<CalendarEventEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAllUploadTargets(targets: List<UploadTargetEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAllExternalTrends(trends: List<ExternalTrendEntity>)
}
