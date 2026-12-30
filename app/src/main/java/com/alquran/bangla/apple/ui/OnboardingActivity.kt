package com.alquran.bangla.apple.ui

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.view.View
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import com.alquran.bangla.apple.alarm.AdhanAlarmScheduler
import com.alquran.bangla.apple.data.AreaItem
import com.alquran.bangla.apple.data.PrefsManager
import com.alquran.bangla.apple.data.QuranDatabaseHelper
import com.alquran.bangla.apple.databinding.ActivityOnboardingBinding
import com.alquran.bangla.apple.utils.FontHelper
import com.google.android.gms.location.LocationServices

class OnboardingActivity : AppCompatActivity() {

    private lateinit var binding: ActivityOnboardingBinding
    private lateinit var prefs: PrefsManager
    private lateinit var db: QuranDatabaseHelper

    private var divisions: List<AreaItem> = emptyList()
    private var districts: List<AreaItem> = emptyList()
    private var upazilas: List<AreaItem> = emptyList()

    private val permLauncher = registerForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { grants ->
        val fine = grants[Manifest.permission.ACCESS_FINE_LOCATION] == true
        val coarse = grants[Manifest.permission.ACCESS_COARSE_LOCATION] == true
        if (fine || coarse) detectGpsLocation()
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        prefs = PrefsManager(this)
        val forceSetup = intent.getBooleanExtra("force_setup", false)
        if (prefs.onboardingDone && !forceSetup) {
            startActivity(Intent(this, MainActivity::class.java))
            finish()
            return
        }

        binding = ActivityOnboardingBinding.inflate(layoutInflater)
        setContentView(binding.root)
        FontHelper.applyBanglaFont(this, binding.root)

        db = QuranDatabaseHelper.getInstance(this)
        setupAreaSpinners()

        binding.btnAutoGps.setOnClickListener { requestPermissionsAndDetect() }
        binding.btnContinue.setOnClickListener { saveAndProceed() }
    }

    private fun setupAreaSpinners() {
        divisions = db.getDivisions()
        binding.spDivision.adapter = ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item, divisions)
        binding.spDivision.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>?, view: View?, pos: Int, id: Long) {
                if (pos in divisions.indices) loadDistricts(divisions[pos].id)
            }
            override fun onNothingSelected(parent: AdapterView<*>?) {}
        }
    }

    private fun loadDistricts(divisionId: Int, selectDistrictId: Int? = null, selectUpazilaId: Int? = null) {
        districts = db.getDistricts(divisionId)
        binding.spDistrict.adapter = ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item, districts)
        binding.spDistrict.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>?, view: View?, pos: Int, id: Long) {
                if (pos in districts.indices) loadUpazilas(districts[pos].id, selectUpazilaId)
            }
            override fun onNothingSelected(parent: AdapterView<*>?) {}
        }
        if (selectDistrictId != null) {
            val idx = districts.indexOfFirst { it.id == selectDistrictId }
            if (idx >= 0) binding.spDistrict.setSelection(idx)
        }
    }

    private fun loadUpazilas(districtId: Int, selectUpazilaId: Int? = null) {
        upazilas = db.getUpazilas(districtId)
        binding.spUpazila.adapter = ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item, upazilas)
        if (selectUpazilaId != null) {
            val idx = upazilas.indexOfFirst { it.id == selectUpazilaId }
            if (idx >= 0) binding.spUpazila.setSelection(idx)
        }
    }

    private fun requestPermissionsAndDetect() {
        val perms = mutableListOf(
            Manifest.permission.ACCESS_FINE_LOCATION,
            Manifest.permission.ACCESS_COARSE_LOCATION
        )
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            perms.add(Manifest.permission.POST_NOTIFICATIONS)
        }
        permLauncher.launch(perms.toTypedArray())
    }

    private fun detectGpsLocation() {
        val granted = ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED ||
            ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED
        if (!granted) return

        val fused = LocationServices.getFusedLocationProviderClient(this)
        fused.lastLocation.addOnSuccessListener { loc ->
            if (loc != null) {
                val (div, dist, up) = db.findNearestUpazila(loc.latitude, loc.longitude)
                if (div != null && dist != null && up != null) {
                    val divIdx = divisions.indexOfFirst { it.id == div.id }
                    if (divIdx >= 0) {
                        binding.spDivision.setSelection(divIdx)
                        loadDistricts(div.id, dist.id, up.id)
                    }
                    prefs.latitude = loc.latitude
                    prefs.longitude = loc.longitude
                    Toast.makeText(this, "${up.nameBn}, ${dist.nameBn}", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    private fun saveAndProceed() {
        val up = upazilas.getOrNull(binding.spUpazila.selectedItemPosition)
        val dist = districts.getOrNull(binding.spDistrict.selectedItemPosition)
        if (up != null && dist != null) {
            prefs.areaNameBn = "${up.nameBn}, ${dist.nameBn}"
            prefs.areaNameEn = "${up.nameEn}, ${dist.nameEn}"
            if (up.lat != 0.0 && up.lon != 0.0) {
                prefs.latitude = up.lat
                prefs.longitude = up.lon
            }
        }
        prefs.onboardingDone = true
        AdhanAlarmScheduler.scheduleAll(this)
        startActivity(Intent(this, MainActivity::class.java))
        finish()
    }
}
