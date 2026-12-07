package com.pdm.dailydev.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.pdm.dailydev.data.local.converter.ListConverter
import com.pdm.dailydev.data.local.dao.AssuntoDao
import com.pdm.dailydev.data.local.dao.LicaoDao
import com.pdm.dailydev.data.local.dao.QuestaoDao
import com.pdm.dailydev.data.local.entity.AssuntoEntity
import com.pdm.dailydev.data.local.entity.LicaoEntity
import com.pdm.dailydev.data.local.entity.QuestaoEntity

@Database(
    entities = [
        AssuntoEntity::class,
        LicaoEntity::class,
        QuestaoEntity::class
    ],
    version = 1,
    exportSchema = false
)
@TypeConverters(ListConverter::class)
abstract class DailyDevDatabase : RoomDatabase() {

    abstract fun assuntoDao(): AssuntoDao

    abstract fun licaoDao(): LicaoDao

    abstract fun questaoDao(): QuestaoDao
}