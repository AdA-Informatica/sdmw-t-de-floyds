package com.jensboris.sdmw.ui

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import com.jensboris.sdmw.R
import com.jensboris.sdmw.dao.AccountDao

class RegisterPageActivity : AppCompatActivity() {

    private lateinit var loginRedirectText: LinearLayout
    private lateinit var nameTextField: EditText
    private lateinit var usernameTextField: EditText
    private lateinit var passwordTextField: EditText
    private lateinit var registerSubmitButton: Button
    private lateinit var nameErrorTextView: TextView
    private lateinit var usernameErrorTextView: TextView
    private lateinit var passwordErrorTextView: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_register_page)

        // Views ophalen.
        loginRedirectText = findViewById(R.id.ll_register_page_login_redirect_button)
        nameTextField = findViewById(R.id.et_register_page_form_name)
        usernameTextField = findViewById(R.id.et_register_page_form_username)
        passwordTextField = findViewById(R.id.et_register_page_form_password)
        registerSubmitButton = findViewById(R.id.btn_register_page_submit_button)
        nameErrorTextView = findViewById(R.id.tv_register_page_form_name_error_text)
        usernameErrorTextView = findViewById(R.id.tv_register_page_form_username_error_text)
        passwordErrorTextView = findViewById(R.id.tv_register_page_form_password_error_text)

        // Klik event instellen.
        registerSubmitButton.setOnClickListener { handleFormSubmit() }

        // Als je op de tekst klikt, de login pagina openen.
        loginRedirectText.setOnClickListener {
            startActivity(Intent(this, LoginPageActivity::class.java))
        }

    }

    private fun handleFormSubmit() {
        registerSubmitButton.text = getString(R.string.register_page_form_submit_button_loading) // Tekst van de knop aanpassen.
        registerSubmitButton.isEnabled = false // Knop uitschakelen om dubbel klikken te voorkomen.
        resetFormErrors()

        // Velden valideren en controleren of er fouten zijn.
        val hasErrors: Boolean = listOf(
            isNameValid(),
            isUsernameValid(),
            isPasswordValid()
        ).contains(true)

        // Code vroegtijdig stoppen als er fouten zijn.
        if (hasErrors) {
            return
        }

        // TODO: Account aanmaken in de database.

    }

    private fun resetFormErrors() {
        // Achtergrond terugzetten naar de standaard.
        nameTextField.setBackgroundResource(R.drawable.form_input_field)
        usernameTextField.setBackgroundResource(R.drawable.form_input_field)
        passwordTextField.setBackgroundResource(R.drawable.form_input_field)

        // Foutmeldingen verbergen.
        nameErrorTextView.visibility = View.GONE
        usernameErrorTextView.visibility = View.GONE
        passwordErrorTextView.visibility = View.GONE
    }

    private fun isNameValid(): Boolean {

        if (nameTextField.text.isNullOrBlank()) { // Als de naam leeg is.
            nameTextField.setBackgroundResource(R.drawable.form_error_input_field) // Rode achtergrond instellen.
            nameErrorTextView.visibility = View.VISIBLE // Foutmelding tonen.
            return false;
        }

        return true;
    }

    private fun isUsernameValid(): Boolean {

        if (usernameTextField.text.isNullOrBlank()) { // Als de gebruikersnaam leeg is.
            usernameTextField.setBackgroundResource(R.drawable.form_error_input_field) // Rode achtergrond instellen.
            usernameErrorTextView.visibility = View.VISIBLE // Foutmelding tonen.
            return false
        }

        val foundAccount = AccountDao.findByUsername(usernameTextField.text.toString())

        if (foundAccount != null) { // Als er al een account is met deze gebruikersnaam.
            usernameTextField.setBackgroundResource(R.drawable.form_error_input_field) // Rode achtergrond instellen.
            usernameTextField.visibility = View.VISIBLE
            usernameErrorTextView.text = getString(R.string.register_page_form_error_taken_username_message) // Foutmelding aanpassen.
            return false;
        }

        return true;
    }

    private fun isPasswordValid(): Boolean {

        if (passwordTextField.text.isNullOrBlank()) { // Als het wachtwoord leeg is.
            passwordTextField.setBackgroundResource(R.drawable.form_error_input_field) // Rode achtergrond instellen.
            passwordErrorTextView.visibility = View.VISIBLE // Foutmelding tonen.
            return false
        }

        if (passwordTextField.text.length < 8) { // Als het wachtwoord korter is dan 8 tekens.
            passwordTextField.setBackgroundResource(R.drawable.form_error_input_field) // Rode achtergrond instellen.
            passwordErrorTextView.text = getString(R.string.register_page_form_error_invalid_password_message) // Foutmelding aanpassen.
            passwordErrorTextView.visibility = View.VISIBLE // Foutmelding tonen.
            return false;
        }

        return true
    }

}