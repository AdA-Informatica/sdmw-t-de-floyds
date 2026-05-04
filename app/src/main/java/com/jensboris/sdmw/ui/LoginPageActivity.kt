package com.jensboris.sdmw.ui

import android.content.Intent
import android.os.Bundle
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
import com.jensboris.sdmw.entity.Event
import com.jensboris.sdmw.entity.EventType
import com.jensboris.sdmw.service.SessionManager
import com.jensboris.sdmw.ui.event.EventDetailsPageActivity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.time.LocalDateTime

class LoginPageActivity : AppCompatActivity() {

    private lateinit var usernameTextField: EditText
    private lateinit var passwordTextField: EditText
    private lateinit var usernameErrorTextView: TextView
    private lateinit var passwordErrorTextView: TextView
    private lateinit var formSubmitButton: Button
    private lateinit var loadingScreen: RelativeLayout
    private lateinit var registerRedirectText: LinearLayout

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_login_page)

        // Views inladen.
        usernameTextField = findViewById(R.id.et_login_page_form_username)
        passwordTextField = findViewById(R.id.et_login_page_form_password)
        usernameErrorTextView = findViewById(R.id.tv_login_page_form_username_error_text)
        passwordErrorTextView = findViewById(R.id.tv_login_page_form_password_error_text)
        formSubmitButton = findViewById(R.id.btn_login_page_submit_button)
        loadingScreen = findViewById(R.id.rl_login_page_loading_screen)
        registerRedirectText = findViewById(R.id.ll_login_page_register_redirect_button)

        // Klik event instellen op de submit knop.
        formSubmitButton.setOnClickListener { handleFormSubmit() }

        // Navigeren naar register pagina wanneer de gebruiker op de registratie redirect text klikt.
        registerRedirectText.setOnClickListener {
            startActivity(Intent(this, RegisterPageActivity::class.java))
            finish()
        }

    }

    private fun handleFormSubmit() {
        resetFormErrors() // Errors van vorige submits resetten.
        loadingScreen.visibility = RelativeLayout.VISIBLE // Laadscherm tonen.

        lifecycleScope.launch {

            // Wanneer 1 van de velden leeg is, worden de errors getoond en het laadscherm verborgen.
            if (areFieldsEmpty()) {
                loadingScreen.visibility = RelativeLayout.GONE // Laadscherm verbergen.
                return@launch
            }

            var foundAccount: Account?

            withContext(Dispatchers.IO) {
                foundAccount = AccountDao.findByUsername(usernameTextField.text.toString())
            }

            if (foundAccount == null || foundAccount.password != passwordTextField.text.toString()) {
                // EditText's rood maken.
                usernameTextField.setBackgroundResource(R.drawable.form_error_input_field)
                passwordTextField.setBackgroundResource(R.drawable.form_error_input_field)

                // Juiste error tekst instellen.
                usernameErrorTextView.text = getString(R.string.login_page_form_error_incorrect_login)
                passwordErrorTextView.text = getString(R.string.login_page_form_error_incorrect_login)

                // Errors tonen.
                usernameErrorTextView.visibility = TextView.VISIBLE
                passwordErrorTextView.visibility = TextView.VISIBLE

                // Laadscherm verbergen.
                loadingScreen.visibility = RelativeLayout.GONE
                return@launch
            }

            // De account opslaan in de session manager, zodat deze in de rest van de app gebruikt kan worden.
            SessionManager.loggedInAccount = foundAccount

            // Navigeren naar de homepagina.
            startActivity(Intent(this@LoginPageActivity, MainActivity::class.java))
            finish() // Zodat ze niet kunnen terug klikken.

        }
    }

    private fun resetFormErrors() {
        usernameTextField.setBackgroundResource(R.drawable.form_input_field)
        passwordTextField.setBackgroundResource(R.drawable.form_input_field)
        usernameErrorTextView.visibility = TextView.GONE
        passwordErrorTextView.visibility = TextView.GONE
    }

    private fun areFieldsEmpty(): Boolean {
        var areFieldsEmpty = false

        if (usernameTextField.text.isNullOrEmpty()) {
            usernameTextField.setBackgroundResource(R.drawable.form_error_input_field)
            usernameErrorTextView.visibility = TextView.VISIBLE
            areFieldsEmpty = true
        }

        if (passwordTextField.text.isNullOrEmpty()) {
            passwordTextField.setBackgroundResource(R.drawable.form_error_input_field)
            passwordErrorTextView.visibility = TextView.VISIBLE
            areFieldsEmpty = true
        }

        return areFieldsEmpty
    }

}