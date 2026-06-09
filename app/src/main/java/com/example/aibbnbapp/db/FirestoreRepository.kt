package com.example.aibbnbapp.db

import android.util.Log
import android.widget.Toast
import com.example.aibbnbapp.model.Booking
import com.example.aibbnbapp.model.Property
import com.example.aibbnbapp.model.User
import com.google.firebase.Firebase
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.firestore
import kotlinx.coroutines.tasks.await
import kotlin.math.log

object FirestoreRepository {

    private val db = Firebase.firestore

    private val COLLECTION_NAME = "properties"
    private val BOOKING_COLLECTION = "history"
    private val USERS_COLLECTION = "users"

    fun getDB() : FirebaseFirestore {
        return db
    }


    suspend fun createUserProfile(user: User) {
        db.collection(USERS_COLLECTION).document(user.uid).set(user).await()
    }


    suspend fun fetchUserProfile(uid: String): User? {

        try {

            Log.d("FETCH", "Before Firestore get")

            val doc = db.collection(USERS_COLLECTION)
                .document(uid)
                .get()
                .await()

            Log.d("FETCH", "After Firestore get")

            Log.d("FETCH", doc.data.toString())

            return doc.toObject(User::class.java)

        } catch (e: Exception) {

            Log.e("FETCH_ERROR", "Error", e)
        }

        return null
    }


    // OWNER FUNCTIONS
    suspend fun addProperty(property: Property): Property{
        val documentRef = db.collection(COLLECTION_NAME).add(property).await()
        Log.d("FIREBASE", "${documentRef}")

        // attach the generated document an id to the property id,
        // we need this for future purpose like updating and getting a single property by ID

        property.id = documentRef.id
        Log.d("FIREBASE", "${documentRef}")

        // Return the property so the UI can use the ID
        return property
    }


    suspend fun viewAllListing(): MutableList<Property>{
        val snapshot = db.collection(COLLECTION_NAME).get().await()

        val allListing = mutableListOf<Property>()
        for (document in snapshot.documents){
            val listing = document.toObject<Property>(Property::class.java)
            if(listing != null){
                listing.id = document.id
                allListing.add(listing)
            }
        }
        return allListing
    }


    suspend fun isPropertyBooked(propertyId: String, travellerId: String) : Boolean{
        val snapshot = db.collection(COLLECTION_NAME)
            .document(propertyId).get().await()

        val property = snapshot.toObject<Property>(Property::class.java)

            // Check if the property exists and is marked as booked
        if (property != null && property.isBooked == true){
            if (property.bookedByUserId == travellerId ){
                return true
            } else {
                return false
            }
        } else {
            // If property is null or not booked at all
            return false
        }

    }

    // UPDATE PROPERTY FUNCTION
    suspend fun updateProperty(id: String, property: Property) : Property {
        // Ensure the superhero object has the correct ID
        property.id = id

        // update (overwrite) the existing document in firestore
        db.collection(COLLECTION_NAME).document(id).set(property).await()
            return property
    }


    suspend fun deleteProperty(propertyId: String){
        db.collection(COLLECTION_NAME).document(propertyId).delete().await()
    }





    // TRAVELLERS FUNCTIONS

    suspend fun bookProperty(propertyId:String, travellerId: String){
        try {
            val snapShot = db.collection(COLLECTION_NAME).
            document(propertyId)
                .update("bookedByUserId", travellerId,"isBooked", true).await()
            Log.d("FIREBASE", "Booking was successful")
        } catch (e: Exception){
            Log.d("FIREBASE", "Booking failed ${e.message}")
        }
    }


    suspend fun getAllProperties(): MutableList<Property>{
        // Fetch all documents from the properties collection
        val snapShot = db.collection(COLLECTION_NAME).get().await()

        // Create a list to store the converted properties objects
        val listOfProperty = mutableListOf<Property>()

        // Loop through each document in the snapshot
        for ( document in snapShot.documents){
            Log.d(
                "FETCH_CHECK",
                "${document.getString("name")} -> ${document.getBoolean("isBooked")}"
            )
            // Convert Firestore document into a Property object
            val property = document.toObject<Property>(Property::class.java)
            Log.d("MAPPING", "Mapped value = ${property?.name} -> ${property?.isBooked}")

            // Ensure conversion was successful (not null)
            if (property != null){
                property.isBooked = document.getBoolean("isBooked") ?: false

                // IMPORTANT:
                // Firestore does NOT include the document ID inside the object,
                // so we must manually attach it
                property.id = document.id
                listOfProperty.add(property)
            }
        }
        return listOfProperty
    }


    suspend fun searchByCity(cityName:String) : MutableList<Property>{
        val propertyList = mutableListOf<Property>()
        try {
            val snapshot = db.collection(COLLECTION_NAME)
                .whereEqualTo("city", cityName).get().await()

            for (document in snapshot.documents){
                val property = document.toObject<Property>(Property::class.java)

                if (property != null){
                    propertyList.add(property)
                }
            }
        } catch (e:Exception){
            Log.d("ERROR", "${e.message}")

        }
        return propertyList
    }


    suspend fun getMyBookings(travellerId: String) : MutableList<Property>{
        try {
            val snapshot = db.collection(COLLECTION_NAME)
                .whereEqualTo("bookedByUserId", travellerId).get().await()

            val allBookings = mutableListOf<Property>()

            for (document in snapshot.documents){
                val bookings = document.toObject<Property>(Property::class.java)

                if (bookings != null){
                    allBookings.add(bookings)
                }
            }
            return  allBookings
        } catch (e: Exception){
            Log.d("ERROR", "${e.message}")
            return mutableListOf()
        }
    }


    suspend fun getPropertyById(propertyId: String) : Property?{
        val snapshot = db.collection(COLLECTION_NAME)
            .document(propertyId).get().await()

        val property = snapshot.toObject<Property>(Property::class.java)
        if(property == null){
          return null
        }
        property.id = snapshot.id

        return property
    }


    suspend fun cancelBooking(id:String){
        try {
            db.collection(BOOKING_COLLECTION)
                .document(id)
                .update("isBooked", false, "bookedByUserId", null).await()
            Log.d("CANCEL", "Booking has been canceled successfully")
        } catch (e:Exception){
            Log.d("CANCEL", "Error occured: ${e.message}")
            throw e
        }

    }


    // clear booking history
    suspend fun clearBookingHistory(userId: String) {

        try {

            val snapshot = db.collection(BOOKING_COLLECTION)
                .whereEqualTo("bookedByUserId", userId)
                .get()
                .await()

            val batch = db.batch()

            for (doc in snapshot.documents) {
                batch.delete(doc.reference)
            }

            batch.commit().await()
            Log.d("CANCEL", "History successfully cleared")
            Log.d("CANCEL", "Deleted ${snapshot.size()} bookings")

        } catch (e: Exception) {

            Log.e("BATCH", "Batch delete failed", e)
        }
    }



    // BOOKINGS
    // ==========================================
    // BOOKINGS & HISTORY FUNCTIONS
    // ==========================================

    suspend fun fetchUserBookings(userId: String): MutableList<Booking> {
        val bookingList = mutableListOf<Booking>()

        try {
            val snapshot = db.collection(BOOKING_COLLECTION)
                .whereEqualTo("bookedByUserId", userId)
                .get()
                .await()

            for (document in snapshot.documents) {

                val booking =
                    document.toObject(Booking::class.java)

                // ✅ ADD THIS
                booking?.id = document.id

                if (booking != null) {

                    bookingList.add(booking)
                }
            }

        } catch (e: Exception) {

            e.printStackTrace()
        }
        return bookingList
    }



    suspend fun copyBookedPropToHistory(
        propertyId: String,
        checkInDate: String,
        checkOutDate: String,
        noOfAdults: Int,
        noOfChildren: Int,
        tax: Double,
        totalPrice: Double,
        travellerName: String,
        ownerName: String
    ) {
        try {
            // FIXED: Read explicitly from COLLECTION_NAME ("properties") to fetch name, image, and street address!
            val propertyDoc = db.collection(COLLECTION_NAME)
                .document(propertyId)
                .get()
                .await()

            if (!propertyDoc.exists()) {
                Log.e("FIRESTORE", "Property document layout data not found in listings database!")
                return
            }

            // Extract the listing data safely as a mutable map
            val propertyData = propertyDoc.data?.toMutableMap() ?: mutableMapOf()

            // Merge your explicit form checkout variables cleanly into the document payload map
            propertyData["checkInDate"] = checkInDate
            propertyData["checkOutDate"] = checkOutDate
            propertyData["noOfAdults"] = noOfAdults
            propertyData["noOfChildren"] = noOfChildren
            propertyData["tax"] = tax
            propertyData["totalPrice"] = totalPrice
            propertyData["travellerName"] = travellerName
//            propertyData["ownerName"] = ownerName

            // Track transaction timeline signature metrics
            propertyData["copiedToHistoryAt"] = com.google.firebase.Timestamp.now()

            // Stage an atomic write pipeline directly to the BOOKING_COLLECTION ("history")
            val batch = db.batch()
            val historyDocRef = db.collection(BOOKING_COLLECTION).document(propertyId)

            batch.set(historyDocRef, propertyData)
            batch.commit().await()

            Log.d("FIRESTORE", "Successfully duplicated listing invoice cleanly to History paths!")

        } catch (e: Exception) {
            Log.e("FIRESTORE", "Failed to compile snapshot history bundle details: ${e.message}")
            throw e
        }
    }
}






