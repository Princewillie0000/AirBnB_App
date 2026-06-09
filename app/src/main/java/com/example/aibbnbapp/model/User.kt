package com.example.aibbnbapp.model

data class User(

    var uid: String = "",
    var email: String? = "",
    var name: String= "",
    var userType: String = ""
) {
    companion object {
        const val TYPE_OWNER = "OWNER"
        const val TYPE_TRAVELLER = "TRAVELLER"
    }
}
