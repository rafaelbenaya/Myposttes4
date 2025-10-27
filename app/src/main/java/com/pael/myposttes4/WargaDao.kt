package com.pael.myposttes4

import androidx.lifecycle.LiveData
import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query

@Dao
interface WargaDao {
    @Insert
    fun insert(warga: Warga)

    @Query("DELETE FROM warga")
    fun deleteAll()

    // Nama fungsi diperbaiki menjadi getAllWarga
    @Query("SELECT * FROM warga ORDER BY id DESC")
    fun getAllWarga(): LiveData<List<Warga>>
}