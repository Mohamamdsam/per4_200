package com.pert4_200

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.LiveData
import androidx.lifecycle.Observer
import com.pert4_200.databinding.ActivityMainBinding

class MainActivity : AppCompatActivity() {
    private lateinit var binding: ActivityMainBinding
    private lateinit var dbWarga: DatabaseWarga
    private lateinit var wargaDao: WargaDao
    private lateinit var appExecutors: AppExecutor
    private var wargaListData: List<Warga> = listOf()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        appExecutors = AppExecutor()
        dbWarga = DatabaseWarga.getDatabase(applicationContext)
        wargaDao = dbWarga.wargaDao()

        setupSpinner()
        setupButtons()
        observeData()
    }

    private fun setupSpinner() {
        // Setup Spinner Status Pernikahan
        val statusOptions = arrayOf("Belum Menikah", "Menikah", "Cerai")
        val adapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, statusOptions)
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        binding.spinnerStatus.adapter = adapter
    }

    private fun setupButtons() {
        binding.btnSimpan.setOnClickListener {
            simpanData()
        }

        binding.btnReset.setOnClickListener {
            resetData()
        }
    }

    private fun simpanData() {
        val namaLengkap = binding.etNamaLengkap.text.toString()
        val nik = binding.etNik.text.toString()
        val kabupaten = binding.etKabupaten.text.toString()
        val kecamatan = binding.etKecamatan.text.toString()
        val desa = binding.etDesa.text.toString()
        val rt = binding.etRt.text.toString()
        val rw = binding.etRw.text.toString()

        // Validasi input
        if (namaLengkap.isEmpty() || nik.isEmpty() || kabupaten.isEmpty() ||
            kecamatan.isEmpty() || desa.isEmpty() || rt.isEmpty() || rw.isEmpty()) {
            Toast.makeText(this, "Semua field harus diisi!", Toast.LENGTH_SHORT).show()
            return
        }

        // Cek jenis kelamin
        val jenisKelamin = when {
            binding.rbLaki.isChecked -> "Laki-Laki"
            binding.rbPerempuan.isChecked -> "Perempuan"
            else -> {
                Toast.makeText(this, "Pilih jenis kelamin!", Toast.LENGTH_SHORT).show()
                return
            }
        }

        val statusPernikahan = binding.spinnerStatus.selectedItem.toString()

        val warga = Warga(
            namaLengkap = namaLengkap,
            nik = nik,
            kabupaten = kabupaten,
            kecamatan = kecamatan,
            desa = desa,
            rt = rt,
            rw = rw,
            jenisKelamin = jenisKelamin,
            statusPernikahan = statusPernikahan
        )

        appExecutors.diskIO.execute {
            wargaDao.insert(warga)
            appExecutors.mainThread.execute {
                Toast.makeText(this, "Data berhasil disimpan!", Toast.LENGTH_SHORT).show()
                clearForm()
            }
        }
    }

    private fun resetData() {
        appExecutors.diskIO.execute {
            wargaDao.deleteAll()
            appExecutors.mainThread.execute {
                Toast.makeText(this, "Semua data berhasil dihapus!", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun clearForm() {
        binding.etNamaLengkap.text?.clear()
        binding.etNik.text?.clear()
        binding.etKabupaten.text?.clear()
        binding.etKecamatan.text?.clear()
        binding.etDesa.text?.clear()
        binding.etRt.text?.clear()
        binding.etRw.text?.clear()
        binding.radioGroup.clearCheck()
        binding.spinnerStatus.setSelection(0)
    }

    private fun observeData() {
        val wargaList: LiveData<List<Warga>> = wargaDao.getAllWarga()
        wargaList.observe(this, Observer { list ->
            wargaListData = list
            if (list.isNotEmpty()) {
                val namaWargaList = list.map {
                    "${it.namaLengkap} \nNIK :${it.nik} - ${it.statusPernikahan} \n" + "RT ${it.rt}/RW${it.rt} ${it.desa} ${it.kecamatan} ${it.kabupaten}"


                }
                binding.lvDaftarWarga.adapter = ArrayAdapter(
                    this,
                    android.R.layout.simple_list_item_1,
                    namaWargaList
                )


                binding.lvDaftarWarga.setOnItemClickListener { _, _, position, _ ->
                    val selectedWarga = list[position]

                    val detailIntent = Intent(this@MainActivity, DetailActivity::class.java)
                    detailIntent.putExtra("warga_id", selectedWarga.id)
                    startActivity(detailIntent)
                }

                binding.tvDaftarWarga.visibility = View.VISIBLE
                binding.lvDaftarWarga.visibility = View.VISIBLE
            } else {
                binding.tvDaftarWarga.visibility = View.GONE
                binding.lvDaftarWarga.visibility = View.GONE
            }
        })
    }
}