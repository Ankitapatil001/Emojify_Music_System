package com.example.emojifymusicsystem

import android.content.Intent
import android.os.Bundle
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.button.MaterialButton
import com.google.android.material.textfield.TextInputEditText
import com.google.android.material.textfield.TextInputLayout

class SignupActivity : AppCompatActivity() {

    private lateinit var firstNameInputLayout: TextInputLayout
    private lateinit var lastNameInputLayout: TextInputLayout
    private lateinit var emailInputLayout: TextInputLayout
    private lateinit var passwordInputLayout: TextInputLayout
    private lateinit var confirmPasswordInputLayout: TextInputLayout
    
    private lateinit var firstNameEditText: TextInputEditText
    private lateinit var lastNameEditText: TextInputEditText
    private lateinit var emailEditText: TextInputEditText
    private lateinit var passwordEditText: TextInputEditText
    private lateinit var confirmPasswordEditText: TextInputEditText
    
    private lateinit var signupButton: MaterialButton
    private lateinit var loginPromptTextView: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_signup)

        initializeViews()
        setupClickListeners()
    }

    private fun initializeViews() {
        firstNameInputLayout = findViewById(R.id.firstNameInputLayout)
        lastNameInputLayout = findViewById(R.id.lastNameInputLayout)
        emailInputLayout = findViewById(R.id.emailInputLayout)
        passwordInputLayout = findViewById(R.id.passwordInputLayout)
        confirmPasswordInputLayout = findViewById(R.id.confirmPasswordInputLayout)

        firstNameEditText = findViewById(R.id.firstNameEditText)
        lastNameEditText = findViewById(R.id.lastNameEditText)
        emailEditText = findViewById(R.id.emailEditText)
        passwordEditText = findViewById(R.id.passwordEditText)
        confirmPasswordEditText = findViewById(R.id.confirmPasswordEditText)

        signupButton = findViewById(R.id.signupButton)
        loginPromptTextView = findViewById(R.id.loginPromptTextView)
    }

    private fun setupClickListeners() {
        signupButton.setOnClickListener {
            if (validateInput()) {
                performSignup()
            }
        }

        loginPromptTextView.setOnClickListener {
            // Navigate back to login screen
            startActivity(Intent(this, LoginActivity::class.java))
            finish()
        }
    }

    private fun validateInput(): Boolean {
        var isValid = true

        // Validate First Name
        val firstName = firstNameEditText.text.toString().trim()
        if (firstName.isEmpty()) {
            firstNameInputLayout.error = "First name is required"
            isValid = false
        } else {
            firstNameInputLayout.error = null
        }

        // Validate Last Name
        val lastName = lastNameEditText.text.toString().trim()
        if (lastName.isEmpty()) {
            lastNameInputLayout.error = "Last name is required"
            isValid = false
        } else {
            lastNameInputLayout.error = null
        }

        // Validate Email
        val email = emailEditText.text.toString().trim()
        if (email.isEmpty()) {
            emailInputLayout.error = "Email is required"
            isValid = false
        } else if (!android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            emailInputLayout.error = "Invalid email format"
            isValid = false
        } else {
            emailInputLayout.error = null
        }

        // Validate Password
        val password = passwordEditText.text.toString()
        if (password.isEmpty()) {
            passwordInputLayout.error = "Password is required"
            isValid = false
        } else if (password.length < 6) {
            passwordInputLayout.error = "Password must be at least 6 characters"
            isValid = false
        } else {
            passwordInputLayout.error = null
        }

        // Validate Confirm Password
        val confirmPassword = confirmPasswordEditText.text.toString()
        if (confirmPassword.isEmpty()) {
            confirmPasswordInputLayout.error = "Please confirm your password"
            isValid = false
        } else if (confirmPassword != password) {
            confirmPasswordInputLayout.error = "Passwords do not match"
            isValid = false
        } else {
            confirmPasswordInputLayout.error = null
        }

        return isValid
    }

    private fun performSignup() {
        val firstName = firstNameEditText.text.toString().trim()
        val lastName = lastNameEditText.text.toString().trim()
        val email = emailEditText.text.toString().trim()
        val password = passwordEditText.text.toString()

        // TODO: Implement actual signup logic with your backend
        // For now, we'll just simulate a successful signup

        // Show success message
        Toast.makeText(this, "Account created successfully!", Toast.LENGTH_SHORT).show()
        
        // Navigate to login screen
        startActivity(Intent(this, LoginActivity::class.java))
        finish()
    }
}