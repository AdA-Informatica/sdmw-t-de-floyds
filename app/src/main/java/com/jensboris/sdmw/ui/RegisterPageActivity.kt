package com.jensboris.sdmw.ui

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.RelativeLayout
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.jensboris.sdmw.R
import com.jensboris.sdmw.dao.AccountDao
import com.jensboris.sdmw.entity.Account
import com.jensboris.sdmw.entity.AccountRole
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class RegisterPageActivity : AppCompatActivity() {

    private lateinit var loginRedirectText: LinearLayout
    private lateinit var nameTextField: EditText
    private lateinit var usernameTextField: EditText
    private lateinit var passwordTextField: EditText
    private lateinit var registerSubmitButton: Button
    private lateinit var nameErrorTextView: TextView
    private lateinit var usernameErrorTextView: TextView
    private lateinit var passwordErrorTextView: TextView
    private lateinit var loadingScreen: RelativeLayout

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_register_page)

        // Views ophalen
        loginRedirectText = findViewById(R.id.ll_register_page_login_redirect_button)
        nameTextField = findViewById(R.id.et_register_page_form_name)
        usernameTextField = findViewById(R.id.et_register_page_form_username)
        passwordTextField = findViewById(R.id.et_register_page_form_password)
        registerSubmitButton = findViewById(R.id.btn_register_page_submit_button)
        nameErrorTextView = findViewById(R.id.tv_register_page_form_name_error_text)
        usernameErrorTextView = findViewById(R.id.tv_register_page_form_username_error_text)
        passwordErrorTextView = findViewById(R.id.tv_register_page_form_password_error_text)
        loadingScreen = findViewById(R.id.rl_register_page_loading_screen)

        // Click event instellen op de knop.
        registerSubmitButton.setOnClickListener { handleFormSubmit() }

        // Navigeren naar login pagina wanneer de gebruiker op de login redirect text klikt.
        loginRedirectText.setOnClickListener {
            startActivity(Intent(this, LoginPageActivity::class.java))
            finish()
        }
    }

    private fun handleFormSubmit() {
        resetFormErrors()
        loadingScreen.visibility = View.VISIBLE

        lifecycleScope.launch {

            var hasErrors = false

            // Simple validatie uitvoeren op de formuliervelden.
            if (!isNameValid()) hasErrors = true
            if (isUsernameEmpty()) hasErrors = true
            if (!isPasswordValid()) hasErrors = true

            if (hasErrors) {
                loadingScreen.visibility = View.GONE
                return@launch
            }

            val username = usernameTextField.text.toString()

            // Controleren of er al een account bestaat met dezelfde username.
            val existingAccount = withContext(Dispatchers.IO) {
                AccountDao.findByUsername(username)
            }

            if (existingAccount != null) {
                usernameTextField.setBackgroundResource(R.drawable.form_error_input_field)
                usernameErrorTextView.text = getString(R.string.register_page_form_error_taken_username_message)
                usernameErrorTextView.visibility = View.VISIBLE
                loadingScreen.visibility = View.GONE
                return@launch
            }

            // Account maken.
            val account = Account(
                name = nameTextField.text.toString(),
                username = username,
                password = passwordTextField.text.toString(),
                role = AccountRole.USER,
            )

            // Account opslaan.
            withContext(Dispatchers.IO) {
                AccountDao.save(account)
            }

            // Navigeren naar login pagina.
            loadingScreen.visibility = View.GONE
            startActivity(Intent(this@RegisterPageActivity, LoginPageActivity::class.java))
            finish()
        }
    }

    private fun isUsernameEmpty(): Boolean {

        if (usernameTextField.text.isNullOrBlank()) {
            usernameTextField.setBackgroundResource(R.drawable.form_error_input_field)
            usernameErrorTextView.visibility = View.VISIBLE
            return true
        }

        return false
    }

    private fun resetFormErrors() {
        nameTextField.setBackgroundResource(R.drawable.form_input_field)
        usernameTextField.setBackgroundResource(R.drawable.form_input_field)
        passwordTextField.setBackgroundResource(R.drawable.form_input_field)

        nameErrorTextView.visibility = View.GONE
        usernameErrorTextView.visibility = View.GONE
        passwordErrorTextView.visibility = View.GONE
    }

    private fun isNameValid(): Boolean {
        if (nameTextField.text.isNullOrBlank()) {
            nameTextField.setBackgroundResource(R.drawable.form_error_input_field)
            nameErrorTextView.visibility = View.VISIBLE
            return false
        }

        return true
    }

    private fun isPasswordValid(): Boolean {

        if (passwordTextField.text.isNullOrBlank()) {
            passwordTextField.setBackgroundResource(R.drawable.form_error_input_field)
            passwordErrorTextView.visibility = View.VISIBLE
            return false
        }

        if (passwordTextField.text.length < 8) {
            passwordTextField.setBackgroundResource(R.drawable.form_error_input_field)
            passwordErrorTextView.text = getString(R.string.register_page_form_error_invalid_password_message)
            passwordErrorTextView.visibility = View.VISIBLE
            return false
        }

        return true
    }
}