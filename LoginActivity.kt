
package com.example.ud9cp1

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import androidx.lifecycle.lifecycleScope
import com.example.ud9cp1.databinding.ActivityLoginBinding
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch


// Instancia del DataStore
val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "settings")

class LoginActivity : AppCompatActivity() {

    private lateinit var binding: ActivityLoginBinding

    companion object {
        val EMAIL_KEY = stringPreferencesKey("email")
        val PASSWORD_KEY = stringPreferencesKey("password")
        val RECORDAR_KEY = booleanPreferencesKey("recordar")
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityLoginBinding.inflate(layoutInflater)
        setContentView(binding.root)

        supportActionBar?.hide()

        verificarSesionGuardada()

        binding.btnLogin.setOnClickListener {
            val email = binding.etEmail.text.toString().trim() //
            val password = binding.etPassword.text.toString().trim()


            if (ValidacionUtils.esEmailValido(email) && ValidacionUtils.esPasswordValida(password)) {

                guardarPreferencias(email, password)
                irAMainActivity()

            } else {
                // Feedback para el usuario
                if (!ValidacionUtils.esEmailValido(email)) {
                    binding.etEmail.error = "Email incorrecto"
                }
                if (!ValidacionUtils.esPasswordValida(password)) {
                    binding.etPassword.error = "Contraseña muy corta"
                }
                Toast.makeText(this, "Revisa los campos marcados", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun verificarSesionGuardada() {
        lifecycleScope.launch {

            val preferences = dataStore.data.first()
            val recordar = preferences[RECORDAR_KEY] ?: false
            val email = preferences[EMAIL_KEY] ?: ""
            val password = preferences[PASSWORD_KEY] ?: ""

            if (recordar && email.isNotEmpty()) {
                binding.etEmail.setText(email)
                binding.etPassword.setText(password)
                binding.swRecordar.isChecked = true
            }
        }
    }

    private fun guardarPreferencias(email: String, pass: String) {
        lifecycleScope.launch {
            dataStore.edit { preferences ->
                if (binding.swRecordar.isChecked) {
                    preferences[EMAIL_KEY] = email
                    preferences[PASSWORD_KEY] = pass
                    preferences[RECORDAR_KEY] = true
                } else {
                    preferences.clear()
                    preferences[RECORDAR_KEY] = false
                }
            }
        }
    }

    private fun irAMainActivity() {
        val intent = Intent(this, MainActivity::class.java)
        intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        startActivity(intent)
        finish()
    }
}