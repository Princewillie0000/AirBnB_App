package com.example.aibbnbapp

import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.widget.*
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.aibbnbapp.db.AuthRepository
import com.example.aibbnbapp.db.FirestoreRepository
import com.example.aibbnbapp.model.Invoice
import kotlinx.coroutines.launch

class PaymentScreen : AppCompatActivity() {

    private lateinit var invoice: Invoice

    private lateinit var tvBookingDates: TextView
    private lateinit var tvGuestCount: TextView
    private lateinit var tvPriceBreakdown: TextView
    private lateinit var tvCleaningFee: TextView
    private lateinit var tvTax: TextView
    private lateinit var tvTotal: TextView

    private lateinit var etCardHolder: EditText
    private lateinit var etCardNumber: EditText
    private lateinit var etExpiry: EditText
    private lateinit var etCvv: EditText
    private lateinit var etBillingAddress: EditText
    private lateinit var etPostalCode: EditText

    private lateinit var btnConfirmPayment: Button

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_payment)

        bindWidgets()
        getInvoice()
        populateUI()
        wireUpEvents()
    }

    private fun bindWidgets() {
        tvBookingDates = findViewById(R.id.tv_booking_dates)
        tvGuestCount = findViewById(R.id.tv_guest_count)
        tvPriceBreakdown = findViewById(R.id.tv_price_breakdown)
        tvCleaningFee = findViewById(R.id.tv_cleaning_fee)
        tvTax = findViewById(R.id.tv_tax)
        tvTotal = findViewById(R.id.tv_total)

        etCardHolder = findViewById(R.id.et_card_holder)
        etCardNumber = findViewById(R.id.et_card_number)
        etExpiry = findViewById(R.id.et_expiry)
        etCvv = findViewById(R.id.et_cvv)
        etBillingAddress = findViewById(R.id.et_billing_address)
        etPostalCode = findViewById(R.id.et_postal_code)

        btnConfirmPayment = findViewById(R.id.btn_confirm_payment)
    }

    private fun getInvoice() {
        invoice = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            intent.getParcelableExtra("INVOICE", Invoice::class.java)!!
        } else {
            @Suppress("DEPRECATION")
            intent.getParcelableExtra("INVOICE")!!
        }
    }

    private fun populateUI() {

        tvBookingDates.text =
            "${invoice.checkInDate} → ${invoice.checkOutDate} (${invoice.nights} nights)"

        tvGuestCount.text =
            "${invoice.adults + invoice.children} Guests"

        tvPriceBreakdown.text =
            "Subtotal: $${invoice.subtotal}"

        tvCleaningFee.text =
            "Cleaning: $${invoice.cleaningFee}"

        tvTax.text =
            "Tax: $${invoice.tax}"

        tvTotal.text =
            "Total: $${invoice.total}"
    }

    private fun wireUpEvents() {

        btnConfirmPayment.setOnClickListener {
            processPayment()
        }
    }

    private fun processPayment() {
        val cardHolder = etCardHolder.text.toString().trim()

        if (cardHolder.length < 3) {
            Toast.makeText(this, "Invalid card holder", Toast.LENGTH_SHORT).show()
            return
        }
        // call the book function here.
        book()
    }

    private fun book() {

        val userId = AuthRepository.currentUser?.uid ?: return

        lifecycleScope.launch {
            try {
                FirestoreRepository.bookProperty(
                    invoice.propertyId,
                    userId
                )

                FirestoreRepository.copyBookedPropToHistory(
                    propertyId = invoice.propertyId,
                    checkInDate = invoice.checkInDate,
                    checkOutDate = invoice.checkOutDate,
                    noOfAdults = invoice.adults,
                    noOfChildren = invoice.children,
                    tax = invoice.tax,
                    totalPrice = invoice.total,
                    travellerName = "Traveller",
                    ownerName = "Host"
                )

                displayMsg("Booking Successful")
                navigateToTravellerScreen()

            } catch (e: Exception) {
               displayMsg( "Failed: ${e.message}",)
            }
        }
    }

    private fun navigateToTravellerScreen(){
            val intent : Intent = Intent(this, TravellerScreen::class.java)
            startActivity(intent)

    }

    private fun displayMsg(msg:String){
        Toast.makeText( this@PaymentScreen,msg,Toast.LENGTH_LONG).show()
    }
}