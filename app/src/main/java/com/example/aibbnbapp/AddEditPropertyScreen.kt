package com.example.aibbnbapp

import android.os.Bundle
import android.util.Log
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.aibbnbapp.db.FirestoreRepository
import com.example.aibbnbapp.model.Property
import kotlinx.coroutines.launch


class AddEditPropertyScreen : AppCompatActivity() {
    private lateinit var addPropertyTextView : TextView
    private lateinit var postingTitleEditText: EditText
    private lateinit var descriptionEditText: EditText
    private lateinit var cityEditText: EditText
    private lateinit var addressEditText: EditText
    private lateinit var propertyImageEditText: EditText
    private lateinit var priceEditText: EditText
    private lateinit var btnSavePosting: Button


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_add_property)

        //1. bind widgets
        bindWidgets()

        // 2. wire up all event listeners
       wireUpEvents()

        populateFormIfEditing()

        // 3. call recyclerview
//        setUpRecyclerView()

    }


     fun bindWidgets(){
        addPropertyTextView = findViewById<EditText>(R.id.add_property_edit_text)
        postingTitleEditText = findViewById<EditText>(R.id.posting_title_edit_text)
        descriptionEditText = findViewById<EditText>(R.id.description_edit_text)
        cityEditText = findViewById<EditText>(R.id.city_edit_text)
        addressEditText = findViewById<EditText>(R.id.address_edit_text)
        propertyImageEditText = findViewById<EditText>(R.id.property_image_edit_text)
        priceEditText = findViewById<EditText>(R.id.price_edit_text)
        btnSavePosting = findViewById<Button>(R.id.btn_save_posting)

        Log.d("TAGS", "All widgets${addPropertyTextView}")
        Log.d("TAGS", "All widgets${postingTitleEditText}")
        Log.d("TAGS", "All widgets${descriptionEditText}")
        Log.d("TAGS", "All widgets${cityEditText}")
        Log.d("TAGS", "All widgets${addressEditText}")
        Log.d("TAGS", "All widgets${propertyImageEditText}")
        Log.d("TAGS", "All widgets${priceEditText}")
        Log.d("TAGS", "All widgets${btnSavePosting}")

    }

    private fun wireUpEvents(){
        btnSavePosting.setOnClickListener {
        processSaveClick()
        }

    }


    private fun getIntentValue() :String? {
        val selectedId = intent.getStringExtra("EXTRA_PROPERTY_ID")
        return selectedId
    }


    private fun populateFormIfEditing(){
        val propertyId = getIntentValue()

        if (propertyId == null){
            addPropertyTextView.text = "ADD PROPERTY"
            return
        }

        addPropertyTextView.text = "EDIT PROPERTY"

        lifecycleScope.launch {
            // get the property from FIRESTORE DATABASE
            val property = FirestoreRepository.getPropertyById(propertyId)


            //VALIDATE TO BE SURE WE HAVE THE PROPERTY IN THE DATABASE
            if (property == null){
                displayMessage("Property not found")
                return@launch
            }

            // SET THE FORM INPUTS WITH THE VALUES FROM FIRESTORE DATABASE
            postingTitleEditText.setText(property.name)
            descriptionEditText.setText(property.description)
            cityEditText.setText(property.city)
            addressEditText.setText(property.street)
            propertyImageEditText.setText(property.imageUrl)
            priceEditText.setText(property.nightlyCost.toString())
        }
    }


    private fun getUserValidatedInput() : Property? {
      val title =  postingTitleEditText.text.toString().trim()
       val description =  descriptionEditText.text.toString().trim()
        val city = cityEditText.text.toString().trim()
        val address = addressEditText.text.toString().trim()
        val imageUrl = propertyImageEditText.text.toString().trim()
        val price = priceEditText.text.toString().trim()


        if (title.isEmpty()){
            displayMessage("Sorry, you have to provide a TITLE for your posting.")
        }

        if(description.isEmpty()){
            displayMessage("Sorry, you have to provide a DESCRIPTION for your posting.")
        }

        if(city.isEmpty()){
            displayMessage("Sorry, you have to provide a CITY for your posting.")
        }
        if(address.isEmpty()){
            displayMessage("Sorry, you have to provide a ADDRESS for your posting.")
        }
        if(imageUrl.isEmpty()){
            displayMessage("Sorry, you have to provide a IMAGE for your posting.")
        }

        val propertyPrice = price.toDouble()
        if(propertyPrice == null){
            displayMessage("Sorry, you have to provide a TITLE for your posting.")
        }


        /**
         * If no property id was passed (Add mode), default to "".
         * The Firestore database will generate the actual id when adding a new property.
         */

        var selectedPropertyId = getIntentValue()
        if(selectedPropertyId == null){
            selectedPropertyId = ""
        }


        val newProperty : Property = Property(
            id = selectedPropertyId,
            name = title,
            imageUrl = imageUrl,
            city = city,
            street = address,
            description = description,
            nightlyCost = propertyPrice
        )
        return newProperty
    }


    private fun processSaveClick(){
        val property = getUserValidatedInput()
        if(property ==null){
            return
        }

        val selectedId = getIntentValue()


        lifecycleScope.launch {
            if (selectedId != null){
                FirestoreRepository.updateProperty(selectedId, property)
                displayMessage("The property ${property .name} updated successfully")
            } else {
                FirestoreRepository.addProperty(property)
                displayMessage("Property successfully added")
            }
        }
        finish()
    }


    private fun displayMessage(message: String){
        Toast.makeText(this, message, Toast.LENGTH_LONG).show()
    }
}