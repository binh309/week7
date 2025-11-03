package com.example.calendarview

import android.graphics.Color
import android.graphics.drawable.Drawable
import android.os.Bundle
import android.util.Patterns
import android.view.View
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import java.text.SimpleDateFormat
import java.util.*

class MainActivity : AppCompatActivity() {

    private lateinit var etFirstName: EditText
    private lateinit var etLastName: EditText
    private lateinit var rgGender: RadioGroup
    private lateinit var etBirthday: EditText
    private lateinit var btnSelectDate: Button
    private lateinit var calendarView: CalendarView
    private lateinit var etAddress: EditText
    private lateinit var etEmail: EditText
    private lateinit var cbTerms: CheckBox
    private lateinit var btnRegister: Button

    // Caching original backgrounds and defining error color
    private val originalBg = HashMap<Int, Drawable?>()
    private val lightRed = Color.parseColor("#FFCDD2")

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        bindViews()
        cacheOriginalBackgrounds()
        setupErrorClearingListeners()

        // 1. Ensure birthday field cannot be manually typed into
        etBirthday.keyListener = null

        // 2. Logic to hide/show CalendarView
        // Handles toggle via the "Select" button
        btnSelectDate.setOnClickListener {
            toggleCalendarView()
        }
        // Handles toggle via clicking the "Date of Birth" EditText
        etBirthday.setOnClickListener {
            toggleCalendarView()
        }

        // 3. Logic to update date when a day is selected
        calendarView.setOnDateChangeListener { _, year, month, dayOfMonth ->
            val cal = Calendar.getInstance().apply {
                set(year, month, dayOfMonth)
            }
            // Use Locale.US for consistent date format dd/MM/yyyy
            val fmt = SimpleDateFormat("dd/MM/yyyy", Locale.US)
            etBirthday.setText(fmt.format(cal.time))
            calendarView.visibility = View.GONE
            clearError(etBirthday)
        }

        // 4. Logic for Register button
        btnRegister.setOnClickListener {
            validateAndSubmit()
        }
    }

    // --- View and Setup Helpers ---

    private fun bindViews() {
        etFirstName = findViewById(R.id.etFirstName)
        etLastName = findViewById(R.id.etLastName)
        rgGender = findViewById(R.id.rgGender)
        etBirthday = findViewById(R.id.etBirthday)
        btnSelectDate = findViewById(R.id.btnSelectDate)
        calendarView = findViewById(R.id.calendarView)
        etAddress = findViewById(R.id.etAddress)
        etEmail = findViewById(R.id.etEmail)
        cbTerms = findViewById(R.id.cbTerms)
        btnRegister = findViewById(R.id.btnRegister)
    }

    private fun toggleCalendarView() {
        calendarView.visibility =
            if (calendarView.visibility == View.GONE)
                View.VISIBLE else View.GONE
    }

    private fun cacheOriginalBackgrounds() {
        // Cache backgrounds for all views that might receive an error highlight
        listOf(etFirstName, etLastName, etBirthday, etAddress, etEmail, rgGender).forEach { v ->
            if (v is EditText) originalBg[v.id] = v.background
            if (v is RadioGroup) originalBg[v.id] = v.background
        }
    }

    private fun setupErrorClearingListeners() {
        // Clear errors automatically when user starts typing
        etFirstName.addTextChangedListener(ErrorClearer(etFirstName))
        etLastName.addTextChangedListener(ErrorClearer(etLastName))
        etAddress.addTextChangedListener(ErrorClearer(etAddress))
        etEmail.addTextChangedListener(ErrorClearer(etEmail))

        // Clear error on RadioGroup when a choice is made
        rgGender.setOnCheckedChangeListener { _, _ ->
            clearError(rgGender)
        }
    }

    // --- Error Marking Functions ---

    private fun markError(view: View) {
        when (view) {
            is EditText -> view.setBackgroundColor(lightRed)
            is RadioGroup -> view.setBackgroundColor(lightRed)
        }
    }

    private fun clearError(view: View) {
        val bg = originalBg[view.id]
        if (bg != null) {
            when (view) {
                is EditText -> view.background = bg
                is RadioGroup -> view.background = bg
            }
        }
    }

    private inner class ErrorClearer(private val view: View) : android.text.TextWatcher {
        override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
        override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
            clearError(view)
        }
        override fun afterTextChanged(s: android.text.Editable?) {}
    }

    // --- Validation Functions ---

    private fun checkEmpty(et: EditText, errorMessage: String): Boolean {
        val ok = et.text.toString().trim().isNotEmpty()
        if (!ok) {
            markError(et)
            Toast.makeText(this, errorMessage, Toast.LENGTH_SHORT).show()
        } else {
            clearError(et)
        }
        return ok
    }

    private fun checkEmail(et: EditText): Boolean {
        val email = et.text.toString().trim()
        if (email.isEmpty()) return checkEmpty(et, "Email is required.")

        val ok = Patterns.EMAIL_ADDRESS.matcher(email).matches()
        if (!ok) {
            markError(et)
            Toast.makeText(this, "Invalid email format.", Toast.LENGTH_SHORT).show()
        } else {
            clearError(et)
        }
        return ok
    }

    private fun validateAndSubmit() {
        // Run all checks to ensure ALL empty/invalid fields are highlighted
        val v1 = checkEmpty(etFirstName, "First Name is required.")
        val v2 = checkEmpty(etLastName, "Last Name is required.")
        val v4 = checkEmpty(etBirthday, "Birthday is required.")
        val v5 = checkEmpty(etAddress, "Address is required.")
        val v6 = checkEmail(etEmail)

        // Gender Validation (Visual mark applied in this block)
        val v3 = rgGender.checkedRadioButtonId != -1
        if (!v3) {
            markError(rgGender)
            Toast.makeText(this, "Please select gender.", Toast.LENGTH_SHORT).show()
        } else {
            clearError(rgGender)
        }

        // Terms Checkbox
        val v7 = cbTerms.isChecked
        if (!v7)
            Toast.makeText(this, "You must agree to Terms of Use", Toast.LENGTH_SHORT).show()

        val valid = v1 && v2 && v3 && v4 && v5 && v6 && v7

        if (valid) {
            Toast.makeText(this, "Register success!", Toast.LENGTH_SHORT).show()
        } else {
            Toast.makeText(this, "Please check the highlighted fields!", Toast.LENGTH_LONG).show()
        }
    }
}