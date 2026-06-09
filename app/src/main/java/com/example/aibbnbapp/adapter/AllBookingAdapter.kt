package com.example.aibbnbapp.adapter

import android.graphics.Color
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.example.aibbnbapp.R
import com.example.aibbnbapp.model.Booking
import java.util.Locale

class AllBookingAdapter(
    private val bookings: MutableList<Booking>,
    private val onCancelClick: (Booking) -> Unit
) : RecyclerView.Adapter<AllBookingAdapter.ViewHolder>() {

    class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {

        val ivPropertyImageView: ImageView =
            view.findViewById(R.id.iv_property_image_View)

        val tvPropertyNameTextView: TextView =
            view.findViewById(R.id.tv_property_name_Text_View)

        val tvPropertyPriceTextView: TextView =
            view.findViewById(R.id.tv_property_price_text_view)

        val tvPropertyAddressTextView: TextView =
            view.findViewById(R.id.tv_property_address_text_view)

        val tvCheckInTextView: TextView =
            view.findViewById(R.id.tv_check_in_text_view)

        val tvCheckOutTextView: TextView =
            view.findViewById(R.id.tv_check_out_text_view)

        val tvNoOfAdultsTextView: TextView =
            view.findViewById(R.id.tv_no_of_adults_text_view)

        val tvNoOfChildrenTextView: TextView =
            view.findViewById(R.id.tv_no_of_children_text_view)

        val tvTotalGuestsTextView: TextView =
            view.findViewById(R.id.tv_total_guests_text_view)

        val tvTotalPriceTextView: TextView =
            view.findViewById(R.id.tv_total_price_text_view)

        val tvTaxTextView: TextView =
            view.findViewById(R.id.tv_tax_text_view)

        val tvBookingStatusTextView: TextView =
            view.findViewById(R.id.tv_booking_status_text_view)

        val tvOwnerNameTextView: TextView =
            view.findViewById(R.id.tv_owner_name_text_view)

        val tvTravellerNameTextView: TextView =
            view.findViewById(R.id.tv_traveller_name_text_view)

        val tvDescriptionTextView: TextView =
            view.findViewById(R.id.tv_description_text_view)

        val cancelBookingBtn: Button =
            view.findViewById(R.id.cancel_booking_btn)
    }

    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int
    ): ViewHolder {

        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.row_booking_activity, parent, false)

        return ViewHolder(view)
    }

    override fun onBindViewHolder(
        holder: ViewHolder,
        position: Int
    ) {

        val currentBooking = bookings[position]

        bindBookingData(holder, currentBooking)

        wireUpEvents(holder, currentBooking)
    }

    private fun bindBookingData(
        holder: ViewHolder,
        booking: Booking
    ) {

        val STRING_LIMIT = 19

        // Property Name
        val rawName = booking.propertyName ?: "Unknown Property"

        holder.tvPropertyNameTextView.text =
            if (rawName.length > 20) {
                "${rawName.take(STRING_LIMIT)}..."
            } else {
                rawName
            }

        // Pricing
        holder.tvPropertyPriceTextView.text =
            "$${
                String.format(
                    Locale.US,
                    "%.2f",
                    booking.nightlyCost
                )
            } / night"

        // Address & Description
        holder.tvPropertyAddressTextView.text =
            "ADDRESS: ${booking.propertyAddress ?: "N/A"}"

        holder.tvDescriptionTextView.text =
            "DESCRIPTION: ${booking.description ?: "No description provided."}"

        // Names
        holder.tvOwnerNameTextView.text =
            "OWNER: ${booking.ownerName ?: "Host"}"

        holder.tvTravellerNameTextView.text =
            "TRAVELLER: ${booking.travellerName ?: "Guest"}"

        // Dates
        holder.tvCheckInTextView.text =
            "CHECK-IN DATE: ${booking.checkInDate ?: "YYYY-MM-DD"}"

        holder.tvCheckOutTextView.text =
            "CHECK-OUT DATE: ${booking.checkOutDate ?: "YYYY-MM-DD"}"

        // Guests
        val adults = booking.noOfAdults
        val children = booking.noOfChildren

        holder.tvNoOfAdultsTextView.text =
            "NO OF ADULTS: $adults"

        holder.tvNoOfChildrenTextView.text =
            "NO OF CHILDREN: $children"

        holder.tvTotalGuestsTextView.text =
            "TOTAL NO OF GUESTS: ${adults + children}"

        // Tax & Total
        try {

            holder.tvTaxTextView.text =
                "TAX 13%: $${
                    String.format(
                        Locale.US,
                        "%.2f",
                        booking.tax
                    )
                }"

            holder.tvTotalPriceTextView.text =
                "TOTAL PRICE: $${
                    String.format(
                        Locale.US,
                        "%.2f",
                        booking.totalPrice
                    )
                }"

        } catch (e: Exception) {

            holder.tvTaxTextView.text = "TAX 13%: $0.00"
            holder.tvTotalPriceTextView.text = "TOTAL PRICE: $0.00"
        }

        // Status
        val currentStatus = booking.status ?: "Confirmed"

        holder.tvBookingStatusTextView.text =
            "STATUS: $currentStatus"

        if (currentStatus.equals("Confirmed", ignoreCase = true)) {

            holder.tvBookingStatusTextView.setTextColor(
                Color.parseColor("#4CAF50")
            )

        } else {

            holder.tvBookingStatusTextView.setTextColor(Color.RED)
        }

        // Image
        Glide.with(holder.itemView.context)
            .load(booking.propertyImage)
            .placeholder(R.mipmap.ic_launcher)
            .error(R.mipmap.ic_launcher)
            .into(holder.ivPropertyImageView)
    }

    private fun wireUpEvents(
        holder: ViewHolder,
        booking: Booking
    ) {

        holder.cancelBookingBtn.setOnClickListener {

            onCancelClick(booking)
        }
    }

    fun updateBookings(newBookings: List<Booking>) {

        bookings.clear()
        bookings.addAll(newBookings)

        //Notify RecyclerView that an item was removed
        // This updates the UI efficiently
        notifyDataSetChanged()
    }

    override fun getItemCount(): Int {

        return bookings.size
    }

    private fun showMessage(view:View,message:String){
        Toast.makeText(view.context,message, Toast.LENGTH_SHORT).show()
    }
}



