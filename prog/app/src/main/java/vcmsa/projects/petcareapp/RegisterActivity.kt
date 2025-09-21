package vcmsa.projects.petcareapp

import android.content.Intent
import android.os.Bundle
import android.util.Patterns
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.android.gms.auth.api.signin.GoogleSignIn
import com.google.android.gms.auth.api.signin.GoogleSignInAccount
import com.google.android.gms.auth.api.signin.GoogleSignInClient
import com.google.android.gms.auth.api.signin.GoogleSignInOptions
import com.google.android.gms.common.api.ApiException
import com.google.android.gms.common.api.CommonStatusCodes
import com.google.android.gms.tasks.Task
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseAuthInvalidCredentialsException
import com.google.firebase.auth.FirebaseAuthUserCollisionException
import com.google.firebase.auth.FirebaseAuthWeakPasswordException
import com.google.firebase.auth.GoogleAuthProvider
import com.google.firebase.auth.UserProfileChangeRequest
import vcmsa.projects.petcareapp.databinding.ActivtyRegisterBinding

class RegisterActivity : AppCompatActivity() {

    private lateinit var binding: ActivtyRegisterBinding
    private lateinit var firebaseAuth: FirebaseAuth
    private lateinit var googleSignInClient: GoogleSignInClient
    private val RC_GOOGLE_SIGN_IN = 123

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivtyRegisterBinding.inflate(layoutInflater)
        setContentView(binding.root)

        firebaseAuth = FirebaseAuth.getInstance()
        setupGoogleSignIn()

        binding.loginLink.setOnClickListener {
            val intent = Intent(this, LoginActivity::class.java)
            startActivity(intent)
            finish()
        }

        binding.registerButton.setOnClickListener {
            val firstName = binding.registerFname.text.toString().trim()
            val lastName = binding.registerLname.text.toString().trim()
            val email = binding.registerEmail.text.toString().trim()
            val password = binding.registerPassword.text.toString()
            val confirmPassword = binding.registerCpassword.text.toString()

            val fullName = "$firstName $lastName"

            if (validateInput(fullName, email, password, confirmPassword)) {
                registerUser(fullName, email, password)
            }
        }

        binding.registerGoogle.setOnClickListener {
            signInWithGoogle()
        }
            //i will implement it later
        binding.registerFacebook.setOnClickListener {
            Toast.makeText(this, "Facebook sign-up coming soon", Toast.LENGTH_SHORT).show()
        }
        //i will implement it later
        binding.registerApple.setOnClickListener {
            Toast.makeText(this, "Apple sign-up coming soon", Toast.LENGTH_SHORT).show()
        }
    }

    private fun setupGoogleSignIn() {
        val gso = GoogleSignInOptions.Builder(GoogleSignInOptions.DEFAULT_SIGN_IN)
            .requestIdToken(getString(R.string.default_web_client_id))
            .requestEmail()
            .build()

        googleSignInClient = GoogleSignIn.getClient(this, gso)
    }

    private fun signInWithGoogle() {
        Toast.makeText(this, "Opening Google accounts", Toast.LENGTH_SHORT).show()

        val signInIntent = googleSignInClient.signInIntent
        startActivityForResult(signInIntent, RC_GOOGLE_SIGN_IN)
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)

        if (requestCode == RC_GOOGLE_SIGN_IN) {
            val task = GoogleSignIn.getSignedInAccountFromIntent(data)
            handleGoogleSignInResult(task)
        }
    }

    private fun handleGoogleSignInResult(completedTask: Task<GoogleSignInAccount>) {
        try {
            val account = completedTask.getResult(ApiException::class.java)
            account?.let {
                Toast.makeText(
                    this,
                    "Authenticating with Google account: ${it.email ?: it.displayName}",
                    Toast.LENGTH_SHORT
                ).show()
                firebaseAuthWithGoogle(it.idToken!!)
            }
        } catch (e: ApiException) {

            when (e.statusCode) {
                CommonStatusCodes.CANCELED -> {
                    Toast.makeText(this, "Google sign-in cancelled", Toast.LENGTH_SHORT).show()
                }
                CommonStatusCodes.INTERNAL_ERROR -> {
                    Toast.makeText(this, "Google sign-in failed. Please try again.", Toast.LENGTH_SHORT).show()
                }
                else -> {
                    Toast.makeText(this, "Google sign-in failed: ${e.message}", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    private fun firebaseAuthWithGoogle(idToken: String) {
        Toast.makeText(this, "Authenticating with Google", Toast.LENGTH_SHORT).show()

        val credential = GoogleAuthProvider.getCredential(idToken, null)
        firebaseAuth.signInWithCredential(credential)
            .addOnCompleteListener(this) { task ->
                if (task.isSuccessful) {
                    val user = firebaseAuth.currentUser
                    val welcomeMessage = if (user?.displayName != null) {
                        "Welcome, ${user.displayName}! Google sign-in successful!"
                    } else {
                        "Google sign-in successful! Welcome to PetCare App."
                    }

                    Toast.makeText(this, welcomeMessage, Toast.LENGTH_LONG).show()

                    val intent = Intent(this, HomeActivity::class.java)
                    startActivity(intent)
                    finish()
                } else {
                    val errorMessage = when {
                        task.exception?.message?.contains("network error", ignoreCase = true) == true ->
                            "Network error. Please check your internet connection."
                        task.exception?.message?.contains("invalid credential", ignoreCase = true) == true ->
                            "Invalid Google credential. Please try again."
                        else -> "Google sign-in failed: ${task.exception?.message ?: "Unknown error"}"
                    }

                    Toast.makeText(this, errorMessage, Toast.LENGTH_LONG).show()
                }
            }
    }

    private fun validateInput(
        fullName: String,
        email: String,
        password: String,
        confirmPassword: String
    ): Boolean {
        if (fullName.trim().isEmpty() || fullName == " ") {
            binding.registerFname.error = "Name is required"
            binding.registerFname.requestFocus()
            return false
        }

        if (email.isEmpty()) {
            binding.registerEmail.error = "Email is required"
            binding.registerEmail.requestFocus()
            return false
        }

        if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            binding.registerEmail.error = "Please enter a valid email"
            binding.registerEmail.requestFocus()
            return false
        }

        if (password.isEmpty()) {
            binding.registerPassword.error = "Password is required"
            binding.registerPassword.requestFocus()
            return false
        }

        if (password.length < 6) {
            binding.registerPassword.error = "Password must be at least 6 characters"
            binding.registerPassword.requestFocus()
            return false
        }

        if (confirmPassword.isEmpty()) {
            binding.registerCpassword.error = "Please confirm your password"
            binding.registerCpassword.requestFocus()
            return false
        }

        if (password != confirmPassword) {
            binding.registerCpassword.error = "Passwords do not match"
            binding.registerCpassword.requestFocus()
            return false
        }

        return true
    }

    private fun registerUser(fullName: String, email: String, password: String) {
        Toast.makeText(this, "Creating your account...", Toast.LENGTH_SHORT).show()

        firebaseAuth.createUserWithEmailAndPassword(email, password)
            .addOnCompleteListener { task ->
                if (task.isSuccessful) {
                    val user = firebaseAuth.currentUser
                    val profileUpdates = UserProfileChangeRequest.Builder()
                        .setDisplayName(fullName)
                        .build()

                    user?.updateProfile(profileUpdates)?.addOnCompleteListener { profileTask ->
                        if (profileTask.isSuccessful) {
                            Toast.makeText(
                                this,
                                "Registration successful! Welcome to PetCare App, $fullName!",
                                Toast.LENGTH_LONG
                            ).show()

                            val intent = Intent(this, HomeActivity::class.java)
                            startActivity(intent)
                            finish()
                        } else {
                            Toast.makeText(
                                this,
                                "Account created but failed to set name: ${profileTask.exception?.message}",
                                Toast.LENGTH_SHORT
                            ).show()

                            val intent = Intent(this, HomeActivity::class.java)
                            startActivity(intent)
                            finish()
                        }
                    }
                } else {
                    handleSignupError(task.exception)
                }
            }
    }

    private fun handleSignupError(exception: Exception?) {
        val errorMessage = when (exception) {
            is FirebaseAuthWeakPasswordException -> "Password is too weak. Please choose a stronger password."
            is FirebaseAuthInvalidCredentialsException -> "Invalid email format. Please check your email."
            is FirebaseAuthUserCollisionException -> "This email is already registered. Please login instead."
            else -> "Registration failed: ${exception?.message ?: "Unknown error"}"
        }

        Toast.makeText(this, errorMessage, Toast.LENGTH_LONG).show()
    }
}