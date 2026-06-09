package com.example.aibbnbapp.model

data class Property(
    var id: String = "",
    var imageUrl: String = "",
    var name: String = "",
    var street: String = "",
    var city: String = "",
    var description: String = "",
    var nightlyCost: Double = 0.0,

    // RELATIONSHIPS (Using IDs, not Objects)
    var ownerId: String = "",        // The UID of the OWNER , this links back to the owner
    var bookedByUserId: String? = null, // The UID of the TRAVELLER (null if not booked)

    var isBooked: Boolean = false,

    // future enhancement
//    var latitude : Double = 0.0,
//    var longitude : Double = 0.0
)
