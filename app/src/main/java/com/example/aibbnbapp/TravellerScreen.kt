package com.example.aibbnbapp

import android.content.Intent
import android.location.Geocoder
import android.location.Location
import android.os.Bundle
import android.util.Log
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.aibbnbapp.adapter.PropertyAdapter
import com.example.aibbnbapp.db.AuthRepository
import com.example.aibbnbapp.db.FirestoreRepository
import com.example.aibbnbapp.model.User
import com.google.android.gms.location.FusedLocationProviderClient
import com.google.android.gms.location.LocationServices
import kotlinx.coroutines.launch
import java.util.Locale
import kotlin.math.log

class TravellerScreen : AppCompatActivity() {

    private lateinit var resultsTextView: TextView
    private lateinit var propertyListRecyclerView: RecyclerView
    private var propertyAdapter: PropertyAdapter? = null
    private lateinit var historyButton: Button
    private lateinit var usernameTextView: TextView
    private lateinit var logoutBtn: Button

    // GET THE USER CURRENT LOCATION WITH
    private lateinit var fusedLocationProviderClient: FusedLocationProviderClient
    private lateinit var geocoder: Geocoder

    // list of permissIons. This matches AndroidManifest.xml
    private val APP_PERMISSIONS_LIST = arrayOf(
        android.Manifest.permission.ACCESS_COARSE_LOCATION,
        android.Manifest.permission.ACCESS_FINE_LOCATION
    )


    private val multiplePermissionsResultLauncher = registerForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { resultsList: Map<String, Boolean> ->


        // what did the user choose?  (yes, no)
        // if they choose yes, both variables are set to true
        // if they choose no, then both variables are set to false
        val coarseLocationPermission =
            resultsList.get("android.permission.ACCESS_COARSE_LOCATION") ?: false
        val fineLocationPermission =
            resultsList.get("android.permission.ACCESS_FINE_LOCATION") ?: false


        // if the variables are set to false, then this means the person pressed deny
        // do something in the situation when they deny permission
        if (coarseLocationPermission == false) {
            Log.e("TAG", "One or more permissions denied!")
            resultsTextView.text = "Some permissions denied!"


            // exit and do not proceed
            return@registerForActivityResult
        }


        // if my code gets here instead, it means both variables are TRUE
        // user gave you permission!
        // do something in response to the user giving you permission


        // TODO: All permissions granted, so do something now
//        resultsTextView.text = "All permissions granted!"
        // enable that button
        // TODO: What is the code to enable that button
//        getUserLocationBtn.isEnabled = true
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_traveller)

        //1. bind widgets
        bindWidgets()

        // 2. logged in user
        currentUser()


        // 3. call recyclerview
//        setUpRecyclerView()

        // wires up all click events
        wireUpEvent()
        // 4. request permissions
        requestPermissions()

        // 5. call set up  setupFusedLocationProviderClient function
        setupFusedLocationProviderClient()

        // 6. call set up geocoder function
        setGeocoder()
        setUpRecyclerView()

    }

    override fun onResume() {
        super.onResume()
        loadProperties()
    }


    fun bindWidgets() {
        resultsTextView = findViewById<TextView>(R.id.results_text_view)
        propertyListRecyclerView = findViewById<RecyclerView>(R.id.property_list_recycler_view)
        historyButton = findViewById<Button>(R.id.history_button)
        usernameTextView = findViewById<TextView>(R.id.username_Text_View)
        logoutBtn = findViewById<Button>(R.id.logout_btn)


        Log.d("Ttags", "These is: ${propertyListRecyclerView}")
        Log.d("Ttags", "These is: ${resultsTextView}")
        Log.d("Ttags", "These is: ${historyButton}")
    }

    fun wireUpEvent() {
        historyButton.setOnClickListener {
            navigateToHistory()
        }

        logoutBtn.setOnClickListener {
            logout()
        }
//        getUserLocationBtn.setOnClickListener {
//            getUserLocation()
//        }
    }


    private fun setupFusedLocationProviderClient() {
        fusedLocationProviderClient = LocationServices.getFusedLocationProviderClient(this)
    }

    private fun setGeocoder() {
        geocoder = Geocoder(this, Locale.getDefault())
    }


    fun requestPermissions() {
        // .launch = function that shows the popup box
        // AND handles the result of that popup box
        multiplePermissionsResultLauncher.launch(APP_PERMISSIONS_LIST)
    }

    private fun getUserLocation() {
        // TODO: Code to get location
        fusedLocationProviderClient.lastLocation.addOnSuccessListener { location: Location ->
            Log.d("LOCATION", "${location.altitude}")
            try {
                val address = geocoder.getFromLocation(location.latitude, location.longitude, 1)
                if (address != null && address.isNotEmpty()) {
                    val cityName = address[0].locality // it will get toronto
                    resultsTextView.text = "Searching for properties in $cityName"
                    // call the firestore search properties
                    lifecycleScope.launch {
                        val filteredProperties = FirestoreRepository.searchByCity(cityName)
                        // update the UI
                        propertyAdapter = PropertyAdapter(filteredProperties, User.TYPE_TRAVELLER)
                        propertyListRecyclerView.adapter = propertyAdapter
                        resultsTextView.text = ""

                    }
                } else {
                    resultsTextView.text = "Could not find city name for this location"
                }

            } catch (e: Exception) {
                resultsTextView.text = "Geocoder failed: ${e.message}"
            }
        }.addOnFailureListener { exception ->
            // An error occurred when making the request
            resultsTextView.text = "ERROR: when getting location!: ${exception.message}"
        }
    }


    private fun navigateToHistory() {
        val intent: Intent = Intent(this, BookingHistoryScreen::class.java)
       startActivity(intent)
   //            Toast.makeText(this, "I was clicked", Toast.LENGTH_LONG).show()

    }

    fun currentUser() {
        val uid = AuthRepository.currentUser?.uid ?: return

        lifecycleScope.launch {
          val user =  FirestoreRepository.fetchUserProfile(uid)
            usernameTextView.text = "Welcome ${user?.name ?: ""}"
        }
    }


    private fun loadProperties() {
        lifecycleScope.launch {
            val allPropertyFromFirestore = FirestoreRepository.getAllProperties()

            allPropertyFromFirestore.forEach {
                Log.d("BOOKED_CHECK", "${it.name} -> ${it.isBooked}")
            }
            Log.d("PROPERTIES", "${allPropertyFromFirestore.size}")

            propertyAdapter?.updateProperties(allPropertyFromFirestore)
        }

    }

    fun logout(){
        lifecycleScope.launch {
            AuthRepository.logout()
            navigateToLoginScreen()
        }
    }

    private val bookingLauncher =
        registerForActivityResult(
            androidx.activity.result.contract.ActivityResultContracts.StartActivityForResult()
        ) { result ->
            if (result.resultCode == RESULT_OK) {
                loadProperties() // refresh list after booking
            }
        }

    private fun navigateToLoginScreen() {
        val intent: Intent = Intent(this, LoginScreen::class.java)
        startActivity(intent)
        //            Toast.makeText(this, "I was clicked", Toast.LENGTH_LONG).show()

    }

    fun setUpRecyclerView() {

        propertyAdapter =
            PropertyAdapter(mutableListOf(), User.TYPE_TRAVELLER)

        propertyListRecyclerView.layoutManager =
            LinearLayoutManager(this@TravellerScreen)

        propertyListRecyclerView.adapter = propertyAdapter

        loadProperties()
    }



}