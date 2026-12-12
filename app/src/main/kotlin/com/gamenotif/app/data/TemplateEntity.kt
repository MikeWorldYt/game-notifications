// Room row for per-game default params; params holds TemplateParams encoded by TemplateParamsCodec.
package com.gamenotif.app.data

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "templates")
data class TemplateEntity(
    @PrimaryKey val id: String,
    val game: String,
    val name: String,
    val type: String,
    val params: String,
    @ColumnInfo(name = "updated_at") val updatedAt: Long,
)
