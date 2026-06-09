package com.example.aibbnbapp

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.aibbnbapp.db.AuthRepository
import com.example.aibbnbapp.model.User
import kotlinx.coroutines.launch

class LoginScreen : AppCompatActivity() {

    private lateinit var emailEditText: EditText
    private lateinit var passwordEditText: EditText
    private lateinit var loginButton: Button
    private  lateinit var goToRegisterTextView: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_login)

        //1. bind widgets
        bindWidgets()

        // wires up all click events
        wireUpEvents()


    }


    fun bindWidgets(){
        emailEditText = findViewById<EditText>(R.id.email_edit_text)
        passwordEditText = findViewById<EditText>(R.id.password_edit_text)
        loginButton = findViewById<Button>(R.id.login_button)
        goToRegisterTextView = findViewById<TextView>(R.id.go_to_register_text_view)
    }


    fun wireUpEvents(){
        loginButton.setOnClickListener {
            loginUser()
        }

        goToRegisterTextView.setOnClickListener {
            navigateToRegisterScreen()
        }
    }

    fun loginUser(){
        val email = emailEditText.text.toString().trim()
        val password = passwordEditText.text.toString().trim()

        if (email.isEmpty() || password.isEmpty()){
            displayMessage("Please fill in all fields")
            return
        }

        lifecycleScope.launch {
            val loggedInUser = AuthRepository.loginUser(email, password)
            Log.d("USER", "${loggedInUser?.userType}")

            if (loggedInUser != null){
                if (loggedInUser.userType == User.TYPE_OWNER){
                    navigateToOwnerScreen()
                } else if(loggedInUser.userType == User.TYPE_TRAVELLER) {
                    navigateToTravellerScreen()
                }
            } else {
                displayMessage("Login failed: Invalid email or password")
            }
        }
    }

    private fun navigateToOwnerScreen(){
        val intent : Intent = Intent(this, MainActivity::class.java)
        startActivity(intent)
    }

    private fun navigateToTravellerScreen() {
        val intent: Intent = Intent(this, TravellerScreen::class.java)
        startActivity(intent)
    }

    private fun navigateToRegisterScreen(){
        val intent: Intent = Intent(this, RegisterScreen::class.java)
        startActivity(intent)
    }



    private fun displayMessage(msg: String){
        Toast.makeText(this, msg, Toast.LENGTH_SHORT).show()
    }
}