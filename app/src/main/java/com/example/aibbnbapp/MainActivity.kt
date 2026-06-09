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
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.aibbnbapp.adapter.PropertyAdapter
import com.example.aibbnbapp.db.FirestoreRepository
import com.example.aibbnbapp.model.User
import com.google.android.gms.location.FusedLocationProviderClient
import com.google.android.gms.location.LocationServices
import kotlinx.coroutines.launch
import org.w3c.dom.Text
import java.util.Locale

class MainActivity : AppCompatActivity() {
    private lateinit var propertyListRecyclerView: RecyclerView
    private lateinit var propertyAdapter: PropertyAdapter
    private lateinit var addButton: Button
//    private lateinit var historyButton: Button




//    private lateinit var getUserLocationBtn: Button
    private lateinit var resultsTextView: TextView

    // GET THE USER CURRENT LOCATION WITH
    private lateinit var fusedLocationProviderClient: FusedLocationProviderClient
    private lateinit var geocoder : Geocoder

    // list of permissIons. This matches AndroidManifest.xml
    private val APP_PERMISSIONS_LIST = arrayOf(
        android.Manifest.permission.ACCESS_COARSE_LOCATION,
        android.Manifest.permission.ACCESS_FINE_LOCATION)

    private val multiplePermissionsResultLauncher = registerForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()) {
            resultsList:Map<String, Boolean> ->


        // what did the user choose?  (yes, no)
        // if they choose yes, both variables are set to true
        // if they choose no, then both variables are set to false
        val coarseLocationPermission = resultsList.get("android.permission.ACCESS_COARSE_LOCATION") ?: false
        val fineLocationPermission = resultsList.get("android.permission.ACCESS_FINE_LOCATION")  ?: false


        // if the variables are set to false, then this means the person pressed deny
        // do something in the situation when they deny permission
        if (coarseLocationPermission == false) {
            Log.e("TAG", "One or more permissions denied!")
            resultsTextView.text = "Some permissions denied!"


            // exit and do not proceed
            return@registerForActivityResult
        }


        // if your code comes here instead, it means both variables are TRUE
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
        setContentView(R.layout.activity_main)

        //1. bind widgets
        bindWidgets()

        // 2. wire up all event listeners
       wireUpEvents()

        // 3. call recyclerview
        setUpRecyclerView()

        // 4. request permissions
        requestPermissions()

        // 5. call set up  setupFusedLocationProviderClient function
        setupFusedLocationProviderClient()

        // 6. call set up geocoder function
        setGeocoder()

        Log.d("firestore", "${FirestoreRepository.getDB()}")
    }


    override fun onResumeFragments() {
        super.onResumeFragments()
        setUpRecyclerView()
//        propertyAdapter.updateData(updatedProperties)
        propertyAdapter.notifyDataSetChanged()
    }


    private fun bindWidgets(){
        propertyListRecyclerView = findViewById<RecyclerView>(R.id.property_list_recycler_view)
//        getUserLocationBtn = findViewById<Button>(R.id.get_user_location_btn)
        resultsTextView= findViewById<TextView>(R.id.results_text_view)
        addButton = findViewById<Button>(R.id.add_button)


//        historyButton=findViewById<Button>(R.id.history_button)

        Log.d("tags", "These is: ${propertyListRecyclerView}")
        Log.d("tags", "These is: ${resultsTextView}")
        Log.d("tags", "These is: ${addButton}")


    }


    private fun wireUpEvents(){
        addButton.setOnClickListener {
            goToNextScreen()
        }

//        historyButton.setOnClickListener {
//            navigateToHistory()
//        }


//        getUserLocationBtn.setOnClickListener {
//            getUserLocation()
//        }
    }

    private fun setupFusedLocationProviderClient(){
        fusedLocationProviderClient =  LocationServices.getFusedLocationProviderClient(this)
    }

    private fun setGeocoder(){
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
                if(address != null && address.isNotEmpty()){
                    val cityName = address[0].locality // it will get toronto
                    resultsTextView.text = "Searching for properties in $cityName"
                    // call the firestore search properties
                    lifecycleScope.launch {
                        val filteredProperties = FirestoreRepository.searchByCity(cityName)
                        // update the UI
                       propertyAdapter = PropertyAdapter(filteredProperties, User.TYPE_OWNER)
                        propertyListRecyclerView.adapter = propertyAdapter
                        resultsTextView.text = ""

                    }
                } else{
                    resultsTextView.text = "Could not find city name for this location"
                }

            } catch (e: Exception){
                resultsTextView.text = "Geocoder failed: ${e.message}"
            }
        }.addOnFailureListener { exception ->
            // An error occurred when making the request
            resultsTextView.text = "ERROR: when getting location!: ${exception.message}"
        }
    }


    private fun goToNextScreen(){
            val intent : Intent = Intent(this, AddEditPropertyScreen::class.java)
             startActivity(intent)
    }


    fun setUpRecyclerView(){
        lifecycleScope.launch {
            val allPropertyFromFirestore = FirestoreRepository.getAllProperties()
            Log.d("PROPERTIES", "${allPropertyFromFirestore.size}")
            propertyAdapter = PropertyAdapter(allPropertyFromFirestore, User.TYPE_OWNER)
            propertyListRecyclerView.layoutManager = LinearLayoutManager(this@MainActivity)
            propertyListRecyclerView.adapter = propertyAdapter
        }

    }


    private fun navigateToHistory(){
        val intent : Intent = Intent(this, BookingHistoryScreen::class.java)
        startActivity(intent)

//                Toast.makeText(this, "I was clicked", Toast.LENGTH_LONG).show()

    }
}