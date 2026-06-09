package com.example.aibbnbapp.db

//import android.util.Log
//import com.example.aibbnbapp.model.User
//import com.google.firebase.Firebase
//import com.google.firebase.auth.FirebaseUser
//import com.google.firebase.auth.auth
//import com.google.firebase.auth.FirebaseAuth
//import com.google.firebase.firestore.FirebaseFirestore
//import com.google.firebase.firestore.firestore
//import kotlinx.coroutines.tasks.await

import android.util.Log
import com.example.aibbnbapp.model.User
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.FirebaseAuth

//import com.google.firebase.auth.ktx.auth
//import com.google.firebase.ktx.Firebase
import kotlinx.coroutines.tasks.await
object AuthRepository {
    private val auth = FirebaseAuth.getInstance()
//    private val auth = Firebase.auth
//    private val auth = FirebaseAuth.getInstance()
//   private val db = Firebase.firestore


    val currentUser: FirebaseUser?
        get() = auth.currentUser


    private const val USERS_COLLECTION = "users"

    suspend fun registerUser(email: String, pass: String, type: String, name:String): User? {
         try {
            // 1. Create the account
            val result = auth.createUserWithEmailAndPassword(email, pass).await()
            val firebaseUser = result.user

            if (firebaseUser != null) {
                // 2. Create the profile object
                val newUser = User(uid = firebaseUser.uid, email = firebaseUser.email, name = name ,userType  = type)

                // cal FirestoreRepository to save it
                FirestoreRepository.createUserProfile(newUser)
                return newUser

            } else {
                Log.e("AUTH", "Auth failed: User is null")
                null
            }
        } catch (e: Exception) {
            Log.e("AUTH", "Error: ${e.message}")
        }
        return null
    }


    // login
    suspend fun loginUser(email: String, pass: String): User? {
        Log.d("STEP", "Before Firebase login")

        var foundUser: User? = null

        try {
            // 1. Check credentials with Auth

            val result = auth.signInWithEmailAndPassword(email, pass).await()
            Log.d("STEP", "After Firebase login")

            val firebaseUser = result.user
            Log.d("STEP", "User: ${firebaseUser?.uid}")

            if (firebaseUser != null) {
                Log.d("STEP", "Before Firestore fetch")

                Log.e("AUTHss", "Login Error: ${firebaseUser}")
                // 2. Pass the UID to FirestoreRepo and "catch" the result
                foundUser = FirestoreRepository.fetchUserProfile(firebaseUser.uid)
                Log.d("STEP", "After Firestore fetch")

                Log.e("FOUND", "Login Error: ${foundUser}")

            }
        } catch (e: Exception) {
            Log.e("AUTHss", "Login Error", e)
        }

        return foundUser
    }

    suspend fun logout(){
        auth.signOut()
    }

}