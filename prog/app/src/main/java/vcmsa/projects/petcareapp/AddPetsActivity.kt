package vcmsa.projects.petcareapp

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import vcmsa.projects.petcareapp.databinding.ActivityAddPetsBinding

class AddPetsActivity : AppCompatActivity() {

    private lateinit var binding: ActivityAddPetsBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityAddPetsBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.addPetBackButton.setOnClickListener {
            finish() // Go back to previous activity (Home or Profile)
        }

        binding.savePetButton.setOnClickListener {
            // When the app is fully functional, the pet data will be saved here.
            finish() // navigate to HomeActivity
        }
    }
}

