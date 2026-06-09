//package com.example.aibbnbapp
//
//import android.os.Bundle
//import android.util.Log
//import android.widget.Button
//import android.widget.Toast
//import androidx.activity.enableEdgeToEdge
//import androidx.appcompat.app.AppCompatActivity
//import androidx.lifecycle.lifecycleScope
//import androidx.recyclerview.widget.LinearLayoutManager
//import androidx.recyclerview.widget.RecyclerView
//import com.example.aibbnbapp.adapter.AllBookingAdapter
//import com.example.aibbnbapp.db.AuthRepository
//import com.example.aibbnbapp.db.FirestoreRepository
//import com.example.aibbnbapp.model.Booking
//import com.example.aibbnbapp.model.User
//import com.google.firebase.Firebase
//import kotlinx.coroutines.launch
//
//class BookingHistoryScreen: AppCompatActivity() {
//    private lateinit var allBookingListRecyclerView: RecyclerView
//    private lateinit var deleteAllBookingBtn: Button
//    private lateinit var bookingAdapter: AllBookingAdapter
//
//    override fun onCreate(savedInstanceState: Bundle?) {
//        super.onCreate(savedInstanceState)
//        enableEdgeToEdge()
//        setContentView(R.layout.activity_booking_history)
//
//        // 1. bind widgets
//        bindWidgets()
//
//        // 2. wires up all click event.
//        wireUpEvents()
//
//        // 3. call recyclerview
//        setUpRecyclerView()
//
//    }
//
//
//    private fun bindWidgets(){
//        allBookingListRecyclerView= findViewById<RecyclerView>(R.id.all_booking_list_recycler_view)
//        deleteAllBookingBtn = findViewById<Button>(R.id.delete_all_booking_btn)
//    }
//
//    private fun wireUpEvents(){
//        deleteAllBookingBtn.setOnClickListener {
//            clearBookingHistory()
//        }
//    }
//
//    fun clearBookingHistory() {
//
//        val userId = AuthRepository.currentUser?.uid
//
//        if (userId == null) {
//            displayMsg("No user found, login first")
//            return
//        }
//
//        lifecycleScope.launch {
//
//            try {
//
//                FirestoreRepository.clearBookingHistory(userId)
//
//                bookingAdapter.updateBookings(emptyList())
//
//                displayMsg("History cleared")
//
//            } catch (e: Exception) {
//
//                displayMsg("Failed to clear history")
//            }
//        }
//    }
//
//    private fun setUpRecyclerView(){
//        lifecycleScope.launch {
//
//            val currentUserId = AuthRepository.currentUser?.uid
//            Log.d("DEBUG_BOOKING", "Current User ID: $currentUserId")
//
//            if(currentUserId != null){
//                val allBooking = FirestoreRepository.fetchUserBookings(currentUserId)
//
//                Log.d("DEBUG_BOOKING", "Number of bookings found: ${allBooking.size}")
////                Log.d("DEBUG_BOOKING", "Name: ${allBooking[2].checkInDate}")
//
//                if (allBooking.isNotEmpty()) {
//                    Log.d("DEBUG_BOOKING", "First Booking Check-In: ${allBooking[0].checkInDate}")
//                }
//
//                val bookingAdapter = AllBookingAdapter(allBooking)
//                allBookingListRecyclerView.layoutManager = LinearLayoutManager(this@BookingHistoryScreen)
//                allBookingListRecyclerView.adapter = bookingAdapter
//            } else {
//                Log.d("DEBUG_BOOKING", "No user is logged in!")
//            }
//        }
//    }
//
//
//    private fun cancelBooking(booking: Booking) {
//
//        lifecycleScope.launch {
//
//            try {
//
//                FirestoreRepository.cancelBooking(booking.id)
//
//                val updatedBookings =
//                    FirestoreRepository.fetchUserBookings(
//                        AuthRepository.currentUser?.uid ?: return@launch
//                    )
//
//                bookingAdapter.updateBookings(updatedBookings)
//
//                displayMsg("Booking cancelled successfully")
//
//            } catch (e: Exception) {
//
//                displayMsg("Failed: ${e.message}")
//            }
//        }
//    }
//
//    private fun displayMsg(msg:String){
//        Toast.makeText(this, msg, Toast.LENGTH_LONG).show()
//    }
//
//}





package com.example.aibbnbapp

import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.aibbnbapp.adapter.AllBookingAdapter
import com.example.aibbnbapp.db.AuthRepository
import com.example.aibbnbapp.db.FirestoreRepository
import com.example.aibbnbapp.model.Booking
import kotlinx.coroutines.launch

class BookingHistoryScreen : AppCompatActivity() {

    private lateinit var allBookingListRecyclerView: RecyclerView
    private lateinit var deleteAllBookingBtn: Button
    private lateinit var bookingAdapter: AllBookingAdapter
    private lateinit var noBookingTitleTextView: TextView


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_booking_history)

        bindWidgets()
        setupRecyclerView()
        wireUpEvents()
        loadBookings()
    }

    // ---------------- UI BINDING ----------------
    private fun bindWidgets() {
        allBookingListRecyclerView = findViewById(R.id.all_booking_list_recycler_view)
        deleteAllBookingBtn = findViewById(R.id.delete_all_booking_btn)
        noBookingTitleTextView = findViewById<TextView>(R.id.no_booking_title_text_view)
    }

    // ---------------- RECYCLER SETUP ----------------
    private fun setupRecyclerView() {

        bookingAdapter = AllBookingAdapter(mutableListOf()) { booking ->
            cancelBooking(booking)
        }
        allBookingListRecyclerView.apply {
            layoutManager = LinearLayoutManager(this@BookingHistoryScreen)
            adapter = bookingAdapter
//                noBookingTitleTextView.text = " "
        }

    }

    // ---------------- LOAD DATA ----------------
    private fun loadBookings() {

        lifecycleScope.launch {
            val userId = AuthRepository.currentUser?.uid
            if (userId != null) {

                val bookings = FirestoreRepository.fetchUserBookings(userId)
                bookingAdapter.updateBookings(bookings)

                if (bookings.isEmpty()) {
                    noBookingTitleTextView.visibility = View.VISIBLE
                } else {
                    noBookingTitleTextView.visibility = View.GONE
                }
            }
        }
    }


    // ---------------- CLICK EVENTS ----------------
    private fun wireUpEvents() {

        deleteAllBookingBtn.setOnClickListener {
            clearBookingHistory()
        }
    }

    // ---------------- CANCEL SINGLE BOOKING ----------------
    private fun cancelBooking(booking: Booking) {

        lifecycleScope.launch {

            try {

                FirestoreRepository.cancelBooking(booking.id)

                loadBookings() // refresh list

                displayMsg("Booking cancelled")

            } catch (e: Exception) {

                displayMsg("Failed: ${e.message}")
            }
        }
    }

    // ---------------- CLEAR ALL HISTORY ----------------
    private fun clearBookingHistory() {

        val userId = AuthRepository.currentUser?.uid

        if (userId == null) {
            displayMsg("No user found")
            return
        }

        lifecycleScope.launch {

            try {

                FirestoreRepository.clearBookingHistory(userId)

                bookingAdapter.updateBookings(emptyList())

                displayMsg("History cleared")

            } catch (e: Exception) {

                displayMsg("Failed to clear history")
            }
        }
    }

    // ---------------- UTIL ----------------
    private fun displayMsg(msg: String) {
        Toast.makeText(this, msg, Toast.LENGTH_LONG).show()
    }
}