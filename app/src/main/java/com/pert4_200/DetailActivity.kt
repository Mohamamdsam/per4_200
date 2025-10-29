
package com.pert4_200

import android.os.Bundle
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import com.pert4_200.databinding.ActivityDetailBinding

class DetailActivity : AppCompatActivity() {
    private lateinit var binding: ActivityDetailBinding
    private lateinit var appExecutors: AppExecutor
    private lateinit var wargaDao: WargaDao
    private var currentWarga: Warga? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityDetailBinding.inflate(layoutInflater)
        setContentView(binding.root)

        appExecutors = AppExecutor()
        wargaDao = DatabaseWarga.getDatabase(this@DetailActivity).wargaDao()

        setupSpinner()
        loadWargaData()
        setupButtons()
    }

    private fun setupSpinner() {
        val statusOptions = arrayOf("Belum Menikah", "Menikah", "Cerai")
        val adapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, statusOptions)
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        binding.spinnerStatus.adapter = adapter
    }

    private fun loadWargaData() {
        val wargaId = intent.getIntExtra("warga_id", -1)
        if (wargaId != -1) {
            appExecutors.diskIO.execute {
                val selectedWarga = wargaDao.getWargaById(wargaId)
                currentWarga = selectedWarga

                appExecutors.mainThread.execute {
                    binding.apply {
                        etNamaLengkap.setText(selectedWarga.namaLengkap)
                        etNik.setText(selectedWarga.nik)
                        etKabupaten.setText(selectedWarga.kabupaten)
                        etKecamatan.setText(selectedWarga.kecamatan)
                        etDesa.setText(selectedWarga.desa)
                        etRt.setText(selectedWarga.rt)
                        etRw.setText(selectedWarga.rw)

                        // Set radio button
                        if (selectedWarga.jenisKelamin == "Laki-Laki") {
                            rbLaki.isChecked = true
                        } else {
                            rbPerempuan.isChecked = true
                        }

                        // Set spinner
                        val statusPosition = when (selectedWarga.statusPernikahan) {
                            "Belum Menikah" -> 0
                            "Menikah" -> 1
                            "Cerai" -> 2
                            else -> 0
                        }
                        spinnerStatus.setSelection(statusPosition)
                    }
                }
            }
        }
    }

    private fun setupButtons() {
        binding.btnUpdate.setOnClickListener {
            updateData()
        }
        binding.btnDelete.setOnClickListener {
            showDeleteConfirmation()
        }
    }

    private fun updateData() {
        val namaLengkap = binding.etNamaLengkap.text.toString()
        val nik = binding.etNik.text.toString()
        val kabupaten = binding.etKabupaten.text.toString()
        val kecamatan = binding.etKecamatan.text.toString()
        val desa = binding.etDesa.text.toString()
        val rt = binding.etRt.text.toString()
        val rw = binding.etRw.text.toString()

        if (namaLengkap.isEmpty() || nik.isEmpty() || kabupaten.isEmpty() ||
            kecamatan.isEmpty() || desa.isEmpty() || rt.isEmpty() || rw.isEmpty()) {
            Toast.makeText(this, "Semua field harus diisi!", Toast.LENGTH_SHORT).show()
            return
        }

        val jenisKelamin = when {
            binding.rbLaki.isChecked -> "Laki-Laki"
            binding.rbPerempuan.isChecked -> "Perempuan"
            else -> {
                Toast.makeText(this, "Pilih jenis kelamin!", Toast.LENGTH_SHORT).show()
                return
            }
        }

        val statusPernikahan = binding.spinnerStatus.selectedItem.toString()

        currentWarga?.let { warga ->
            val updatedWarga = warga.copy(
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
                wargaDao.update(updatedWarga)
                appExecutors.mainThread.execute {
                    Toast.makeText(this, "Data berhasil diupdate!", Toast.LENGTH_SHORT).show()
                    finish()
                }
            }
        }
    }

    private fun showDeleteConfirmation() {
        AlertDialog.Builder(this)
            .setTitle("Hapus Data")
            .setMessage("Apakah Anda yakin ingin menghapus data ini?")
            .setPositiveButton("Ya") { _, _ ->
                deleteData()
            }
            .setNegativeButton("Tidak", null)
            .show()
    }

    private fun deleteData() {
        currentWarga?.let { warga ->
            appExecutors.diskIO.execute {
                wargaDao.delete(warga)
                appExecutors.mainThread.execute {
                    Toast.makeText(this, "Data berhasil dihapus!", Toast.LENGTH_SHORT).show()
                    finish()
                }
            }
        }
    }
}
