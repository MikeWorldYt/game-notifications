// Projection of the id and local image path, so the list can observe images without the domain Task.
package com.gamenotif.app.data

import androidx.room.ColumnInfo

data class TaskImageRow(
    val id: String,
    @ColumnInfo(name = "image_path") val imagePath: String,
)
