//package com.example.aibbnbapp
//
//import android.content.Intent
//import android.os.Build
//import android.os.Bundle
//import android.util.Log
//import android.view.View
//import android.widget.Button
//import android.widget.EditText
//import android.widget.TextView
//import android.widget.Toast
//import androidx.activity.enableEdgeToEdge
//import androidx.annotation.RequiresApi
//import androidx.appcompat.app.AppCompatActivity
//import androidx.lifecycle.lifecycleScope
//import com.example.aibbnbapp.adapter.PropertyAdapter
//import com.example.aibbnbapp.db.AuthRepository
//import com.example.aibbnbapp.db.FirestoreRepository
//import com.example.aibbnbapp.model.Invoice
//import com.example.aibbnbapp.model.User
//import kotlinx.coroutines.launch
//import java.time.LocalDate
//import java.time.format.DateTimeFormatter
//import java.time.temporal.ChronoUnit
//
//class BookingFormScreen: AppCompatActivity() {
//
//    // storing the cost globally within the class
//    private var propertyNightlyCost: Double = 0.0
//    private lateinit var  firstNameEditText : EditText
//    private lateinit var  lastNameEditText : EditText
//    private lateinit var  addressEditText : EditText
//    private lateinit var  noOfAdultsEditText : EditText
//    private lateinit var  noOfChildrenEditText : EditText
//    private lateinit var  phoneNumEditText : EditText
//    private lateinit var  signatureEditText : EditText
//    private lateinit var checkInEditText: EditText
//    private lateinit var checkOutEditText: EditText
//    private lateinit var totalNumStayTextView: TextView
//    private lateinit var totalNumGuestsEditText : EditText
//    private lateinit var  taxTextView : TextView
//    private lateinit var nightlyRateTextView: TextView
//    private lateinit var  discountTextView : TextView
//    private lateinit var  resultTextView : TextView
//    private lateinit var  saveBookingButton : Button
//
//    @RequiresApi(Build.VERSION_CODES.O)
//    override fun onCreate(savedInstanceState: Bundle?) {
//        super.onCreate(savedInstanceState)
//        enableEdgeToEdge()
//        setContentView(R.layout.activity_booking_form)
//
//        bindWidgets()
//        wireUpEvents()
//    }
//
//    private fun bindWidgets(){
//        firstNameEditText = findViewById<EditText>(R.id.first_name_edit_text)
//        lastNameEditText = findViewById<EditText>(R.id.last_name_edit_text)
//        addressEditText = findViewById<EditText>(R.id.address_edit_text)
//        noOfAdultsEditText = findViewById<EditText>(R.id.no_of_adults_edit_text)
//        noOfChildrenEditText = findViewById<EditText>(R.id.no_of_children_edit_text)
//        phoneNumEditText = findViewById<EditText>(R.id.phone_num_edit_text)
//        signatureEditText = findViewById<EditText>(R.id.signature_edit_text)
//        nightlyRateTextView = findViewById<TextView>(R.id.nightly_rate_text_view)
//        taxTextView = findViewById<TextView>(R.id.tax_text_view)
//        discountTextView = findViewById<TextView>(R.id.discount_text_view)
//        resultTextView = findViewById<TextView>(R.id.result_text_view)
//        checkInEditText = findViewById<EditText>(R.id.check_in_edit_text)
//        checkOutEditText = findViewById<EditText>(R.id.check_out_edit_text)
//        totalNumStayTextView = findViewById<TextView>(R.id.total_num_stay_text_view)
//        totalNumGuestsEditText = findViewById<EditText>(R.id.total_num_guests_edit_text)
//        saveBookingButton = findViewById<Button>(R.id.save_booking_button)
//    }
//
//    @RequiresApi(Build.VERSION_CODES.O)
//    private fun wireUpEvents(){
//        saveBookingButton.setOnClickListener {
//            navigateToCheckoutScreen()
////            book()
//        }
//        populateNeededField()
//    }
//
//    fun getIntentValue() : String? {
//        val propertyId = intent.getStringExtra("EXTRA_ID")
//        Log.d("BOOKID", "${propertyId}")
//        return propertyId
//    }
//
//    fun populateNeededField() {
//        val propertyId = getIntentValue()
//        if (propertyId == null) return
//
//        lifecycleScope.launch {
//            val property = FirestoreRepository.getPropertyById(propertyId)
//            if (property == null){
//                displayMsg("Property not found")
//                finish()
//                return@launch
//            }
//
//            nightlyRateTextView.text = "Nightly rate: $${property.nightlyCost}"
//            propertyNightlyCost = property.nightlyCost.toDouble()
//        }
//    }
//
//    @RequiresApi(Build.VERSION_CODES.O)
//    fun getValidatedUserInput() : Int? {
//        val firstName = firstNameEditText.text.toString().trim()
//        val lastName = lastNameEditText.text.toString().trim()
//        val address = addressEditText.text.toString().trim()
//        val numOfAdults = noOfAdultsEditText.text.toString().trim()
//        val numOfChildren = noOfChildrenEditText.text.toString().trim()
//        val phoneNum = phoneNumEditText.text.toString().trim()
//        val signature = signatureEditText.text.toString().trim()
//        val checkInDateStr = checkInEditText.text.toString().trim()
//        val checkOutDateStr = checkOutEditText.text.toString().trim()
//
//        if (firstName.isEmpty()){ displayMsg("Please provide your first name."); return null }
//        if (lastName.isEmpty()){ displayMsg("Please provide your last name."); return null }
//        if (address.isEmpty()){ displayMsg("Please provide your address."); return null }
//        if (numOfAdults.isEmpty()){ displayMsg("Please provide number of adults."); return null }
//        if (numOfChildren.isEmpty()){ displayMsg("Please provide number of children"); return null }
//        if (phoneNum.isEmpty()){ displayMsg("Please provide your phone number."); return null }
//        if (signature.isEmpty()){ displayMsg("Please provide your signature."); return null }
//        if (checkInDateStr.isEmpty()){ displayMsg("Please provide check in date."); return null }
//        if (checkOutDateStr.isEmpty()){ displayMsg("Please provide check out date."); return null }
//
//        try {
//            val formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd")
//            val checkInDate = LocalDate.parse(checkInDateStr, formatter)
//            val checkOutDate = LocalDate.parse(checkOutDateStr, formatter)
//
//            if (!checkOutDate.isAfter(checkInDate)) {
//                displayMsg("Check-out date must be after the check-in date.")
//                return null
//            }
//
//            return ChronoUnit.DAYS.between(checkInDate, checkOutDate).toInt()
//        } catch (e: Exception) {
//            displayMsg("Invalid date format. Please use YYYY-MM-DD (e.g., 2026-05-17)")
//            return null
//        }
//    }
//
//    @RequiresApi(Build.VERSION_CODES.O)
//    fun calculateInvoice(): Invoice? {
//
//        val nights = getValidatedUserInput() ?: return null
//
//        val propertyId = getIntentValue() ?: return null
//
//        val checkInDate = checkInEditText.text.toString().trim()
//        val checkOutDate = checkOutEditText.text.toString().trim()
//
//        val adults =
//            noOfAdultsEditText.text.toString()
//                .trim()
//                .toIntOrNull() ?: 0
//
//        val children =
//            noOfChildrenEditText.text.toString()
//                .trim()
//                .toIntOrNull() ?: 0
//
//        val baseCost = propertyNightlyCost * nights
//
//        val discount =
//            if (nights >= 7)
//                baseCost * 0.15
//            else
//                0.0
//
//        val subtotal = baseCost - discount
//
//        val tax = subtotal * 0.20
//
//        val cleaningFee = 75.0
//
//        val securityDeposit = 250.0
//
//        val total =
//            subtotal +
//                    tax +
//                    cleaningFee +
//                    securityDeposit
//
//        return Invoice(
//            propertyId = propertyId,
//            checkInDate = checkInDate,
//            checkOutDate = checkOutDate,
//            adults = adults,
//            children = children,
//            nights = nights,
//            subtotal = subtotal,
//            discount = discount,
//            tax = tax,
//            cleaningFee = cleaningFee,
//            securityDeposit = securityDeposit,
//            total = total
//        )
//    }
//
//    @RequiresApi(Build.VERSION_CODES.O)
//    fun book(){
//        // 1. Run local calculations and read final values
//        val invoiceDetails = calculateInvoice() ?: return
//        val totalNights = invoiceDetails.first
//        val calculatedTax = invoiceDetails.second
//        val calculatedTotal = invoiceDetails.third
//
//        val propertyId = getIntentValue() ?: return
//        val currentUserId = AuthRepository.currentUser?.uid ?: return
//        Log.d("DEBUG_BOOKING", "Current User ID: $currentUserId")
//
//        val checkIn = checkInEditText.text.toString().trim()
//        val checkOut = checkOutEditText.text.toString().trim()
//        val adults = noOfAdultsEditText.text.toString().trim().toIntOrNull() ?: 1
//        val children = noOfChildrenEditText.text.toString().trim().toIntOrNull() ?: 0
//        val travellerFullName = "${firstNameEditText.text.toString().trim()} ${lastNameEditText.text.toString().trim()}"
//
//        lifecycleScope.launch {
//            try {
//                // 2. Lock structural booking field flags inside active listings
//                FirestoreRepository.bookProperty(propertyId, currentUserId)
//
//                // -======================= -//
//                val updatedList = FirestoreRepository.getAllProperties()
//                runOnUiThread {
//                    // send result back
//                    setResult(RESULT_OK)
//                    finish()
//                }
//
//                // -======================= -//
//
//
//                // 3. Feed the expanded parameters directly into history records
//                FirestoreRepository.copyBookedPropToHistory(
//                    propertyId = propertyId,
//                    checkInDate = checkIn,
//                    checkOutDate = checkOut,
//                    noOfAdults = adults,
//                    noOfChildren = children,
//                    tax = calculatedTax,
//                    totalPrice = calculatedTotal,
//                    travellerName = travellerFullName,
//                    ownerName = "Host"
//                )
//
//                displayMsg("PROPERTY SUCCESSFULLY BOOKED")
//                finish()
//            } catch (e: Exception) {
//                displayMsg("BOOKING TRANSACTION FAILED: ${e.message}")
//            }
//
//        }
//    }
//
//    @RequiresApi(Build.VERSION_CODES.O)
//    fun navigateToCheckoutScreen() {
//
//        val invoice = calculateInvoice() ?: return
//
//        val intent = Intent(this, PaymentScreen::class.java)
//
//        intent.putExtra("INVOICE", invoice)
//
//        startActivity(intent)
//    }
//
////    @RequiresApi(Build.VERSION_CODES.O)
////    fun navigateToCheckoutScreen(){
////        val invoice = calculateInvoice() ?: return
////
////        val intent = Intent(this, PaymentScreen::class.java)
////
////        intent.putExtra("PROPERTY_ID", invoice.propertyId)
////        intent.putExtra("CHECK_IN", invoice.checkInDate)
////        intent.putExtra("CHECK_OUT", invoice.checkOutDate)
////        intent.putExtra("ADULTS", invoice.adults)
////        intent.putExtra("CHILDREN", invoice.children)
////        intent.putExtra("NIGHTS", invoice.nights)
////        intent.putExtra("SUBTOTAL", invoice.subtotal)
////        intent.putExtra("DISCOUNT", invoice.discount)
////        intent.putExtra("TAX", invoice.tax)
////        intent.putExtra("CLEANING_FEE", invoice.cleaningFee)
////        intent.putExtra("SECURITY_DEPOSIT", invoice.securityDeposit)
////        intent.putExtra("TOTAL", invoice.total)
////
////        startActivity(intent)
////    }
//
//
////    intent.putExtra("EXTRA_PROPERTY_ID", property.id)
////    view.context.startActivity(intent)
//
//    fun displayMsg(msg:String){
//        Toast.makeText(this, msg, Toast.LENGTH_LONG).show()
//    }
//}


package com.example.aibbnbapp

import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.util.Log
import android.widget.*
import androidx.activity.enableEdgeToEdge
import androidx.annotation.RequiresApi
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.aibbnbapp.db.FirestoreRepository
import com.example.aibbnbapp.model.Invoice
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.time.temporal.ChronoUnit

class BookingFormScreen : AppCompatActivity() {

    private var propertyNightlyCost: Double = 0.0

    private lateinit var firstNameEditText: EditText
    private lateinit var lastNameEditText: EditText
    private lateinit var addressEditText: EditText
    private lateinit var noOfAdultsEditText: EditText
    private lateinit var noOfChildrenEditText: EditText
    private lateinit var phoneNumEditText: EditText
    private lateinit var signatureEditText: EditText
    private lateinit var checkInEditText: EditText
    private lateinit var checkOutEditText: EditText
    private lateinit var nightlyRateTextView: TextView
    private lateinit var saveBookingButton: Button

    @RequiresApi(Build.VERSION_CODES.O)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_booking_form)

        bindWidgets()
        wireUpEvents()
    }

    private fun bindWidgets() {
        firstNameEditText = findViewById(R.id.first_name_edit_text)
        lastNameEditText = findViewById(R.id.last_name_edit_text)
        addressEditText = findViewById(R.id.address_edit_text)
        noOfAdultsEditText = findViewById(R.id.no_of_adults_edit_text)
        noOfChildrenEditText = findViewById(R.id.no_of_children_edit_text)
        phoneNumEditText = findViewById(R.id.phone_num_edit_text)
        signatureEditText = findViewById(R.id.signature_edit_text)
        checkInEditText = findViewById(R.id.check_in_edit_text)
        checkOutEditText = findViewById(R.id.check_out_edit_text)
        nightlyRateTextView = findViewById(R.id.nightly_rate_text_view)
        saveBookingButton = findViewById(R.id.save_booking_button)
    }

    @RequiresApi(Build.VERSION_CODES.O)
    private fun wireUpEvents() {
        saveBookingButton.setOnClickListener {
            navigateToCheckoutScreen()
        }
        populateNeededField()
    }

    fun getIntentValue(): String? {
        return intent.getStringExtra("EXTRA_ID")
    }

    fun populateNeededField() {
        val propertyId = getIntentValue() ?: return

        lifecycleScope.launch {
            val property = FirestoreRepository.getPropertyById(propertyId)
            if (property == null) {
                Toast.makeText(this@BookingFormScreen, "Property not found", Toast.LENGTH_LONG).show()
                finish()
                return@launch
            }

            propertyNightlyCost = property.nightlyCost.toDouble()
            nightlyRateTextView.text = "Nightly rate: $${property.nightlyCost}"
        }
    }

    @RequiresApi(Build.VERSION_CODES.O)
    private fun getNights(): Int? {
        val checkIn = checkInEditText.text.toString().trim()
        val checkOut = checkOutEditText.text.toString().trim()

        return try {
            val formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd")
            val inDate = LocalDate.parse(checkIn, formatter)
            val outDate = LocalDate.parse(checkOut, formatter)

            if (!outDate.isAfter(inDate)) return null

            ChronoUnit.DAYS.between(inDate, outDate).toInt()
        } catch (e: Exception) {
            null
        }
    }

    @RequiresApi(Build.VERSION_CODES.O)
    private fun calculateInvoice(): Invoice? {

        val propertyId = getIntentValue() ?: return null
        val nights = getNights() ?: return null

        val adults = noOfAdultsEditText.text.toString().toIntOrNull() ?: 0
        val children = noOfChildrenEditText.text.toString().toIntOrNull() ?: 0

        val checkIn = checkInEditText.text.toString().trim()
        val checkOut = checkOutEditText.text.toString().trim()

        val baseCost = propertyNightlyCost * nights
        val discount = if (nights >= 7) baseCost * 0.15 else 0.0
        val subtotal = baseCost - discount
        val tax = subtotal * 0.20
        val cleaningFee = 75.0
        val securityDeposit = 250.0

        val total = subtotal + tax + cleaningFee + securityDeposit

        return Invoice(
            propertyId = propertyId,
            checkInDate = checkIn,
            checkOutDate = checkOut,
            adults = adults,
            children = children,
            nights = nights,
            subtotal = subtotal,
            discount = discount,
            tax = tax,
            cleaningFee = cleaningFee,
            securityDeposit = securityDeposit,
            total = total
        )
    }

    @RequiresApi(Build.VERSION_CODES.O)
    fun navigateToCheckoutScreen() {

        val invoice = calculateInvoice() ?: return

        val intent = Intent(this, PaymentScreen::class.java)
        intent.putExtra("INVOICE", invoice)

        startActivity(intent)
    }
}