package com.example.aibbnbapp.model

import com.google.firebase.firestore.Exclude
import com.google.firebase.firestore.PropertyName

data class Booking(

    @get:Exclude
    var id: String = "",

    @get:PropertyName("name") @set:PropertyName("name")
    var propertyName: String = "",

    @get:PropertyName("street") @set:PropertyName("street")
    var propertyAddress: String = "",

    @get:PropertyName("imageUrl") @set:PropertyName("imageUrl")
    var propertyImage: String = "",

    @get:PropertyName("bookedByUserId") @set:PropertyName("bookedByUserId")
    var travellerId: String = "",

    @get:PropertyName("totalPrice") @set:PropertyName("totalPrice")
    var dbTotalPrice: Any = 0.0,

    @get:PropertyName("tax") @set:PropertyName("tax")
    var dbTax: Any = 0.0,

    // Map the missing fields from Firestore
    var description: String = "",

    @get:PropertyName("nightlyCost") @set:PropertyName("nightlyCost")
    var dbNightlyCost: Any = 0.0,

    var travellerName: String = "",
    var ownerName: String = "",
    var checkInDate: String = "",
    var checkOutDate: String = "",
    var noOfAdults: Int = 0,
    var noOfChildren: Int = 0,
    var status: String = "Confirmed"
) {
    @get:Exclude
    val totalPrice: Double get() = (dbTotalPrice as? Number)?.toDouble() ?: 0.0

    @get:Exclude
    val tax: Double get() = (dbTax as? Number)?.toDouble() ?: 0.0

    @get:Exclude
    val nightlyCost: Double get() = (dbNightlyCost as? Number)?.toDouble() ?: 0.0
}