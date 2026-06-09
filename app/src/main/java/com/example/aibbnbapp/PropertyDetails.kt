package com.example.aibbnbapp

import android.graphics.Color
import android.os.Bundle
import android.util.Log
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.bumptech.glide.Glide
import com.example.aibbnbapp.db.AuthRepository
import com.example.aibbnbapp.db.FirestoreRepository
import kotlinx.coroutines.launch

class PropertyDetails : AppCompatActivity() {

    private lateinit var propertyImageImageView: ImageView
    private lateinit var propertyNameTextView: TextView
    private lateinit var priceNameTextView: TextView
    private lateinit var addressNameTextView: TextView
    private lateinit var isAvailableTextView: TextView
    private lateinit var descriptionTextView: TextView


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_details_property)

        //1. bind widgets
        bindWidgets()

        // property details function
        displayPropertyDetails()

        // 3. call recyclerview
//        setUpRecyclerView()

    }

    private fun  bindWidgets(){
        propertyImageImageView = findViewById<ImageView>(R.id.property_image_image_view)
        propertyNameTextView = findViewById<TextView>(R.id.property_name_text_view)
        priceNameTextView = findViewById<TextView>(R.id.price_name_text_view)
        addressNameTextView = findViewById<TextView>(R.id.address_name_text_view)
        isAvailableTextView = findViewById<TextView>(R.id.isAvailable_text_view)
        descriptionTextView  = findViewById<TextView>(R.id.description_text_view)

        Log.d("DETAILS", "${propertyImageImageView}")
        Log.d("DETAILS", "${propertyNameTextView}")
        Log.d("DETAILS", "${priceNameTextView}")
        Log.d("DETAILS", "${addressNameTextView}")
        Log.d("DETAILS", "${isAvailableTextView}")
        Log.d("DETAILS", "${descriptionTextView}")



    }

   private fun getIntentValue() : String? {
        val propertyId = intent.getStringExtra("EXTRA_PROPERTY_ID")
       Log.d("ID", "${propertyId}")
       return propertyId
    }


    private fun displayPropertyDetails() {

        val propertyId = getIntentValue()
        if (propertyId == null){
            displayMessage("No intent was passed")
            finish()
            return
        }

        lifecycleScope.launch {
           val property = FirestoreRepository.getPropertyById(propertyId)

            if(property == null){
                displayMessage("No property was found")
                finish()
                return@launch
            }

            propertyNameTextView.text = property.name
            propertyNameTextView.setTextColor(Color.GRAY)

            descriptionTextView.setText(property.description)
            descriptionTextView.setTextColor(Color.GRAY)


            priceNameTextView.text = "$${property.nightlyCost.toString()}"
            priceNameTextView.setTextColor(Color.GRAY)

            addressNameTextView.text = "${property.street }, ${property.city}"
            addressNameTextView.setTextColor(Color.GRAY)


            if (property.isBooked){
                isAvailableTextView.text= "Booked"
                isAvailableTextView.setTextColor(Color.RED)

            } else {
                isAvailableTextView.text = "Available"
                isAvailableTextView.setTextColor(Color.parseColor("#4CAF50")) // Green

            }

            /**
             * Glide is used to load images from a URL into an ImageView.
             *
             * Why we use Glide:
             * - Handles downloading images from the internet
             * - Manages caching and memory efficiently
             * - Prevents UI freezing (runs in background)
             */

            Glide.with(this@PropertyDetails)
                .load(property.imageUrl)
                .placeholder(R.mipmap.ic_launcher)
                .error(R.mipmap.ic_launcher)
                .into(propertyImageImageView)
        }
    }


    private fun displayMessage(message:String){
        Toast.makeText(this, message, Toast.LENGTH_LONG).show()
    }


    }



