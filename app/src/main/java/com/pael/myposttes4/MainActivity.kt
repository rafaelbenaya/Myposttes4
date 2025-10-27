package com.pael.myposttes4

import android.os.Bundle
import android.widget.ArrayAdapter
import android.widget.RadioButton
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.LiveData
import androidx.lifecycle.Observer
import com.pael.myposttes4.databinding.ActivityMainBinding

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private lateinit var db: AppDatabase
    private lateinit var dao: WargaDao
    private lateinit var appExecutors: AppExecutor

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        appExecutors = AppExecutor()
        db = AppDatabase.getDatabase(applicationContext)
        dao = db.wargaDao()

        setupSpinner()
        setupListeners()
        observeData()
    }

    private fun setupSpinner() {
        ArrayAdapter.createFromResource(
            this,
            R.array.status_pernikahan_array,
            android.R.layout.simple_spinner_item
        ).also { adapter ->
            adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
            binding.spinnerStatusNikah.adapter = adapter
        }
    }

    private fun observeData() {
        // PERBAIKAN UTAMA: Menggunakan nama fungsi yang benar -> getAllWarga()
        val dataList: LiveData<List<Warga>> = dao.getAllWarga()
        dataList.observe(this, Observer { list ->
            if (list.isEmpty()) {
                binding.tvHasilData.text = "Belum ada data warga yang tersimpan."
            } else {
                val stringBuilder = StringBuilder()
                list.forEach { data ->
                    stringBuilder.append(
                        "ID: ${data.id}\n" +
                                "Nama: ${data.namaLengkap}\n" +
                                "NIK: ${data.nik}\n" +
                                "Alamat: ${data.desa}, ${data.kecamatan}, ${data.kabupaten}\n" +
                                "RT/RW: ${data.rt}/${data.rw}\n" +
                                "Jenis Kelamin: ${data.jenisKelamin}\n" +
                                "Status: ${data.statusPernikahan}\n\n"
                    )
                }
                binding.tvHasilData.text = stringBuilder.toString()
            }
        })
    }

    private fun setupListeners() {
        binding.btnSimpan.setOnClickListener {
            simpanData()
        }

        binding.btnReset.setOnClickListener {
            resetDatabase()
        }
    }


    private fun simpanData() {
        val nama = binding.etNamaLengkap.text.toString().trim()
        val nik = binding.etNIK.text.toString().trim()
        val kabupaten = binding.etKabupaten.text.toString().trim()
        val kecamatan = binding.etKecamatan.text.toString().trim()
        val desa = binding.etDesa.text.toString().trim()
        val rt = binding.etRT.text.toString().trim()
        val rw = binding.etRW.text.toString().trim()
        val statusNikah = binding.spinnerStatusNikah.selectedItem.toString()

        val selectedKelaminId = binding.rgJenisKelamin.checkedRadioButtonId
        if (nama.isEmpty() || nik.isEmpty() || selectedKelaminId == -1) {
            Toast.makeText(this, "Semua Data Wajib Diisi", Toast.LENGTH_SHORT).show()
            return
        }
        val jenisKelamin = findViewById<RadioButton>(selectedKelaminId).text.toString()

        val warga = Warga().apply {
            this.namaLengkap = nama
            this.nik = nik
            this.kabupaten = kabupaten
            this.kecamatan = kecamatan
            this.desa = desa
            this.rt = rt
            this.rw = rw
            this.jenisKelamin = jenisKelamin
            this.statusPernikahan = statusNikah
        }

        appExecutors.diskIO.execute {
            dao.insert(warga)
            appExecutors.mainThread.execute {
                Toast.makeText(this@MainActivity, "Data berhasil disimpan!", Toast.LENGTH_SHORT).show()
                clearForm()
            }
        }
    }

    private fun resetDatabase() {
        appExecutors.diskIO.execute {
            dao.deleteAll()
            appExecutors.mainThread.execute {
                Toast.makeText(this@MainActivity, "Semua data telah dihapus!", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun clearForm() {
        binding.etNamaLengkap.text?.clear()
        binding.etNIK.text?.clear()
        binding.etKabupaten.text?.clear()
        binding.etKecamatan.text?.clear()
        binding.etDesa.text?.clear()
        binding.etRT.text?.clear()
        binding.etRW.text?.clear()
        binding.rgJenisKelamin.clearCheck()
        binding.spinnerStatusNikah.setSelection(0)
    }
}