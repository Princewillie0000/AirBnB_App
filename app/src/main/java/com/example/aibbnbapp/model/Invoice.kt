//package com.example.aibbnbapp.model
//
//data class Invoice(
//
//val propertyId: String,
//val checkInDate: String,
//val checkOutDate: String,
//val adults: Int,
//val children: Int,
//val nights: Int,
//val subtotal: Double,
//val discount: Double,
//val tax: Double,
//val cleaningFee: Double,
//val securityDeposit: Double,
//val total: Double
//)
//


package com.example.aibbnbapp.model

import kotlinx.parcelize.Parcelize
import android.os.Parcelable
@Parcelize
data class Invoice(
    val propertyId: String,
    val checkInDate: String,
    val checkOutDate: String,
    val adults: Int,
    val children: Int,
    val nights: Int,
    val subtotal: Double,
    val discount: Double,
    val tax: Double,
    val cleaningFee: Double,
    val securityDeposit: Double,
    val total: Double
) : Parcelable