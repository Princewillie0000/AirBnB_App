package com.example.aibbnbapp

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.widget.Button
import android.widget.EditText
import android.widget.RadioButton
import android.widget.RadioGroup
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.aibbnbapp.db.AuthRepository
import com.example.aibbnbapp.model.User
import kotlinx.coroutines.launch
import org.w3c.dom.Text

class RegisterScreen : AppCompatActivity() {
    private lateinit var emailEditText: EditText
    private lateinit var passwordEditText: EditText
    private lateinit var confirmPasswordEditText: EditText
    private lateinit var fullNameEditText: EditText
    private lateinit var userTypeRadioGroup: RadioGroup
    private lateinit var ownerRadioButton: RadioButton
    private lateinit var travellerRadioButton: RadioButton
    private lateinit var registerButton: Button
    private lateinit var goToLoginTextView: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_register_user)

        //1. bind widgets
        bindWidgets()

        // 2. register user


        // wires up all click events
        wireUpEvent()

    }

    fun bindWidgets() {
        emailEditText = findViewById<EditText>(R.id.email_edit_text)
        passwordEditText = findViewById<EditText>(R.id.password_edit_text)
        confirmPasswordEditText = findViewById<EditText>(R.id.confirm_password_edit_text)
        fullNameEditText = findViewById<EditText>(R.id.full_name_edit_text)
        ownerRadioButton = findViewById<RadioButton>(R.id.owner_radio_button)
        travellerRadioButton = findViewById<RadioButton>(R.id.traveller_radio_button)
        registerButton = findViewById<Button>(R.id.register_button)
        goToLoginTextView = findViewById<TextView>(R.id.go_to_login_text_view)
        userTypeRadioGroup = findViewById<RadioGroup>(R.id.user_type_radio_group)

        Log.d("WIDGETS", "widg: ${emailEditText}")
        Log.d("WIDGETS", "widg: ${passwordEditText}")
        Log.d("WIDGETS", "widg: ${confirmPasswordEditText}")
        Log.d("WIDGETS", "widg: ${ownerRadioButton}")
        Log.d("WIDGETS", "widg: ${travellerRadioButton}")
        Log.d("WIDGETS", "widg: ${registerButton}")
        Log.d("WIDGETS", "widg: ${goToLoginTextView}")

    }


    fun wireUpEvent() {
        registerButton.setOnClickListener {
            registerUser()
            //   Toast.makeText(this, "i was clicked", Toast.LENGTH_LONG).show()
        }

        goToLoginTextView.setOnClickListener {
            navigateToLoginScreen()
        }
    }

    fun getUserInfo(): User? {
        val email = emailEditText.text.toString().trim()
        val password = passwordEditText.text.toString().trim()
        val confirmPassword = confirmPasswordEditText.text.toString().trim()
        val fullName = fullNameEditText.text.toString().trim()
        val userType = when {
            ownerRadioButton.isChecked -> User.TYPE_OWNER
            travellerRadioButton.isChecked -> User.TYPE_TRAVELLER
            else -> ""
        }

        if (email.isEmpty()) {
            displayMsg("Please provide an email address")
            return null
        }

        if (password.isEmpty()) {
            displayMsg("Please provide a password address")
            return null
        }

        if (confirmPassword.isEmpty() || confirmPassword != password) {
            displayMsg("Confirm password do not match password or is empty.")
            return null
        }

        if (fullName.isEmpty()) {
            displayMsg("Please provide your full name")
            return null
        }

        if (userType.isEmpty()) {
            displayMsg("Please select if you are an Owner or a Traveller")
            return null
        }

//        lifecycleScope.launch {
//            AuthRepository.registerUser(email, password, userType)
//            navigateToOwnerScreen()
//
//        }
        return User(
            uid = "",
            email = email,
            name = fullName,
            userType = userType
        )
    }


    fun registerUser() {
        val userInfo = getUserInfo()
        if (userInfo == null) {
            return
        }

        lifecycleScope.launch {

            try {
                 val registeredUser = AuthRepository.registerUser(
                    userInfo.email!!,
                    passwordEditText.text.toString(),
                    userInfo.userType,
                     userInfo.name,
                )


                Log.d("DEBUG_REGi", "Repository returned: $registeredUser") // Check this in Logcat!
                if (registeredUser != null) {

                    Log.d("USER", "${registeredUser}")
                    // role based navigation
                    if (registeredUser.userType == User.TYPE_OWNER) {
                        Log.d("REG", "${registeredUser}")
                       navigateToOwnerScreen()
                    } else if (registeredUser.userType == User.TYPE_TRAVELLER){
                       navigateToTravellerScreen()
                                           }
                } else {
                    displayMsg("Registration failed. Please try again.")
                }
            } catch (e: Exception) {
                displayMsg("${e.message}")
            }
        }
    }

    private fun navigateToOwnerScreen() {
        val intent: Intent = Intent(this, MainActivity::class.java)
        startActivity(intent)
    }

    private fun navigateToTravellerScreen() {
        val intent: Intent = Intent(this, TravellerScreen::class.java)
        startActivity(intent)
    }

    private fun navigateToLoginScreen() {
        val intent: Intent = Intent(this, LoginScreen::class.java)
        startActivity(intent)
    }

    private fun displayMsg(msg: String) {
        Toast.makeText(this, msg, Toast.LENGTH_LONG).show()
    }

}