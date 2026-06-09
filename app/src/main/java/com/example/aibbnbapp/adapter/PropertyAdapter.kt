package com.example.aibbnbapp.adapter

import android.content.Intent
import android.graphics.Color
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.lifecycle.findViewTreeLifecycleOwner
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.example.aibbnbapp.AddEditPropertyScreen
import com.example.aibbnbapp.BookingFormScreen
import com.example.aibbnbapp.BookingHistoryScreen
import com.example.aibbnbapp.PropertyDetails
import com.example.aibbnbapp.R
import com.example.aibbnbapp.db.FirestoreRepository
import com.example.aibbnbapp.model.Property
import com.example.aibbnbapp.model.User
import kotlinx.coroutines.launch

class PropertyAdapter(private val properties: MutableList<Property>, private val currentUserType: String ) :
    RecyclerView.Adapter<PropertyAdapter.ViewHolder>() {

    /**
     * ViewHolder holds references to all views in a single row.
     * This prevents repeated calls to findViewById() and improves performance.
     */
    class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {

        val ivPropertyImageView : ImageView
        val tvPropertyNameTextView: TextView
        val tvPropertyPriceTextView: TextView
        val tvPropertyAddressTextView : TextView
        val tvBookingStatusTextView: TextView
        val tvPropertyDetailsTextView : TextView
        val editBtn: Button
        val deleteBtn: Button
        val bookBtn: Button

        init {
            // Define click listener for the ViewHolder's View
            ivPropertyImageView = view.findViewById(R.id.iv_property_image_View)
            tvPropertyNameTextView = view.findViewById(R.id.tv_property_name_Text_View)
            tvPropertyPriceTextView = view.findViewById(R.id.tv_property_price_text_view)
            tvPropertyAddressTextView = view.findViewById(R.id.tv_property_address_text_view)
            tvBookingStatusTextView = view.findViewById(R.id.tv_booking_status_text_view)
            tvPropertyDetailsTextView = view.findViewById<TextView>(R.id.tv_property_details_text_view)
            editBtn = view.findViewById<Button>(R.id.edit_btn)
            deleteBtn = view.findViewById<Button>(R.id.delete_btn)
            bookBtn = view.findViewById<Button>(R.id.book_btn)
        }
    }

    /**
     * Called when your RecyclerView needs to create a NEW row.
     *
     * "Inflate" means converting the XML layout into a real View object
     * that can be displayed on the screen.
     */
    override fun onCreateViewHolder(viewGroup: ViewGroup, viewType: Int): ViewHolder {
        // Create a new view, which defines the UI of the list item
        val view = LayoutInflater.from(viewGroup.context)
            .inflate(R.layout.row_property_activity, viewGroup, false)

        return ViewHolder(view)
    }

    /**
     * Called when RecyclerView needs to DISPLAY data in a row.
     *
     * This is where we:
     * 1. Get the current superhero from the list
     * 2. Bind the data to the UI (TextViews, ImageView)
     * 3. Attach click events
     *
     * Inflate builds the row.
     * Bind fills the row with data.
     */
    override fun onBindViewHolder(viewHolder: ViewHolder, position: Int) {
        val currentProperty = properties[position]

        // SETS COMMON DATA
        var STRING_LIMIT : Int = 19
        var DESCRIPTION_LIMIT : Int = 100
        viewHolder.tvPropertyNameTextView.text = if (currentProperty.name.length > 20){
            "${currentProperty.name.take(STRING_LIMIT)}..."
        } else {
            currentProperty.name
        }

        viewHolder.tvPropertyPriceTextView.text = "$${currentProperty.nightlyCost}/ngt"
        viewHolder.tvPropertyAddressTextView.text = "${currentProperty.street} ${currentProperty.city}"

        viewHolder.tvPropertyDetailsTextView.text = if (currentProperty.description.length > DESCRIPTION_LIMIT){
            "${ currentProperty.description.take(DESCRIPTION_LIMIT)}..."
        } else {
            currentProperty.description
        }

        // 1. Wire up general items (ItemView click, Edit, Delete)
        wireUpEvents(viewHolder, position)

        // 2. EXPLICIT BUTTON CONTROL BLOCK

        if (currentProperty.isBooked) {

            viewHolder.tvBookingStatusTextView.text = "BOOKED"
            viewHolder.tvBookingStatusTextView.setTextColor(Color.RED)

            viewHolder.bookBtn.isEnabled = false
            viewHolder.bookBtn.alpha = 0.5f
            viewHolder.bookBtn.text = "NOT AVAILABLE"

            Log.d("c", currentProperty.isBooked.toString())
        } else {

            viewHolder.tvBookingStatusTextView.text = "AVAILABLE"

            viewHolder.tvBookingStatusTextView.setTextColor(
                Color.parseColor("#4CAF50")
            )

            viewHolder.bookBtn.isEnabled = true
            viewHolder.bookBtn.alpha = 1.0f
            viewHolder.bookBtn.text = "BOOK"

            viewHolder.bookBtn.setOnClickListener {

                navigateToBookScreen(
                    viewHolder.itemView,
                    BookingFormScreen::class.java,
                    currentProperty
                )
            }
        }

        // 3. CONDITIONAL ROLE RENDERING
        if (currentUserType == User.TYPE_OWNER) {
            viewHolder.bookBtn.visibility = View.GONE
            viewHolder.editBtn.visibility = View.VISIBLE
            viewHolder.deleteBtn.visibility = View.VISIBLE
        } else {
            viewHolder.bookBtn.visibility = View.VISIBLE
            viewHolder.editBtn.visibility = View.GONE
            viewHolder.deleteBtn.visibility = View.GONE
        }

        Log.d(
            "BOOK_UI",
            "${currentProperty.name} -> ${currentProperty.isBooked}"
        )

        // 4. GLIDE FOR IMAGES
        Glide.with(viewHolder.itemView.context)
            .load(currentProperty.imageUrl)
            .placeholder(R.mipmap.ic_launcher)
            .error(R.mipmap.ic_launcher)
            .into(viewHolder.ivPropertyImageView)
    }

    /**
     * Returns the total number of properties in the list.
     */
    override fun getItemCount() = properties.size


    //Helper functions

    /**
     * Wires up all click events for a row.
     *
     * - Row click -> Go To Property Details Screen
     * - Edit button -> Go To edit screen
     * - Delete button -> Deletes a Property
     */
    fun wireUpEvents(holder: ViewHolder, position: Int){

        val currentProperty = properties[position]

      holder.itemView.setOnClickListener {
          navigateToNextScreen(holder.itemView, PropertyDetails::class.java, currentProperty)
      }

        holder.editBtn.setOnClickListener {
            navigateToNextScreen(holder.itemView, AddEditPropertyScreen::class.java,currentProperty)
        }

        holder.deleteBtn.setOnClickListener {
            processDeleteClick(holder.itemView,position,currentProperty)
        }

//        holder.bookBtn.setOnClickListener {
//            navigateToBookScreen(holder.itemView, BookingFormScreen::class.java, currentProperty)
//        }
    }

    /**
     * Navigates to another screen and passes the property id.
     * @param view The current view (used for context)
     * @param destinationActivity The activity to navigate to
     * @param property The selected property
     */

    private fun navigateToNextScreen(view:View, destinationActivity: Class<*>, property: Property){
        val intent: Intent = Intent(view.context, destinationActivity)
        intent.putExtra("EXTRA_PROPERTY_ID", property.id)
        view.context.startActivity(intent)

    }

    private fun navigateToBookScreen(view:View, destinationActivity: Class<*>, property:Property){
        val intent : Intent = Intent(view.context, destinationActivity)
        intent.putExtra("EXTRA_ID", property.id)
        view.context.startActivity(intent)
    }


    fun updateProperties(newList: List<Property>) {
        properties.clear()
        properties.addAll(newList)
        notifyDataSetChanged()
    }


    /**
     * Controller function that handles deleting a property.
     *
     * This function performs two main tasks:
     * 1. Deletes the property from Firestore (remote database)
     * 2. Updates the local list and RecyclerView to reflect the change
     *
     * Since the Firestore operation (deleteProperty) is asynchronous (network call),
     * it must be executed inside a coroutine.
     *
     * @param view The current view (used to obtain lifecycle scope and context)
     * @param position The position of the property in the RecyclerView
     * @param property The property object to delete
     */
    private fun processDeleteClick(view: View, position: Int, property: Property) {

        // Launch a coroutine tied to the view's lifecycle
        view.findViewTreeLifecycleOwner()?.lifecycleScope?.launch {

            // Delete the property from Firestore
            FirestoreRepository.deleteProperty(property.id)

            // Step 2: Remove the property from the local list (in-memory data)
            properties.removeAt(position)

            //Notify RecyclerView that an item was removed
            // This updates the UI efficiently
            notifyItemRemoved(position)

            //Show confirmation message to the user
            showMessage(view, "The property was deleted successfully")
        }
    }

    /**
     * Displays a message to the user.
     */
    private fun showMessage(view:View,message:String){
        Toast.makeText(view.context,message, Toast.LENGTH_SHORT).show()
    }


}