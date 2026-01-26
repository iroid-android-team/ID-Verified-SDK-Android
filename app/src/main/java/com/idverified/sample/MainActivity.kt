package com.idverified.sample

import android.os.Bundle
import android.util.Log
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.widget.doAfterTextChanged
import com.idverified.idscan.R
import com.idverified.idscan.model.DocumentType
import com.idverified.idscan.model.idscan.Error
import com.idverified.idscan.model.idscan.VerificationResponseWrapper
import com.idverified.idscan.ui.IDVerifiedActivity
import com.idverified.idscan.ui.SelfieVerifiedActivity
import com.idverified.idscan.utils.AppUtils.getAppCatchDir
import com.idverified.idscan.utils.IDVerifiedCallback
import com.idverified.idscan.utils.IDVerifiedCallback.setListener
import com.idverified.idscan.utils.IDVerifiedConfig
import com.idverified.idscan.utils.IDVerifiedListener
import com.idverified.sample.databinding.ActivityMainBinding


private const val SECRET_KEY = "4b7baa530ec8ecc20912d48712c456c125aed0f99fdf92441447430fe9c"

class MainActivity : AppCompatActivity(), IDVerifiedListener {

    private lateinit var binding: ActivityMainBinding
    private var secretKey = SECRET_KEY
    private var email = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setListener(this)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupWindowInsets()
        setupListeners()
    }

    private fun setupWindowInsets() {
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }
    }

    private fun setupListeners() {
        binding.etSecretKey.doAfterTextChanged {
            secretKey = it.toString()
        }

        binding.etEmail.doAfterTextChanged {
            email = it.toString()
        }

        binding.btnUploadDoc.setOnClickListener {
            startVerificationFlow { config ->
                IDVerifiedActivity.start(this, config = config)
            }
        }

        binding.btnFaceVerification.setOnClickListener {
            startVerificationFlow { config ->
                SelfieVerifiedActivity.start(this, config = config)
            }
        }
    }

    private fun startVerificationFlow(startActivity: (config: IDVerifiedConfig) -> Unit) {
        if (!isValidField()) return

        try {

            val documentFlowConfig = IDVerifiedConfig.DocumentFlowConfig.Builder()
                .withFront(isManualEnable = true, isCameraEnable = true)
                .withBack(isManualEnable = true, isCameraEnable = true)
                .withFace(isManualEnable = true, isCameraEnable = true)
                .build()

            val captureConfig = IDVerifiedConfig.CaptureConfig.Builder()
                .addDocumentType(DocumentType.entries)
                .build()

            val buildConfig = IDVerifiedConfig.Builder(
                licenseKey = secretKey,
                email = email
            ).setDocumentFlowConfig(documentFlowConfig)
                .setCaptureConfig(captureConfig)
                .build()

            startActivity(buildConfig)
        } catch (e: Exception) {
            Toast.makeText(this, e.message, Toast.LENGTH_SHORT).show()
        }
    }

    override fun onFaceVarified(verificationResponseWrapper: VerificationResponseWrapper) {
        val isFaceMatched =
            verificationResponseWrapper.data.diveResponse.faceMatchVerificationResult.faceMatchConfidence
        binding.txtResult.text = "Face Matched : ${isFaceMatched > 70}, confidence : $isFaceMatched"
    }


    override fun onFaceVarificationFailed(error: Error?) {
        val mappedMassage = "Possible reasons:\n" +
                error?.message.toString() + "\n" +
                error?.multipleErrors?.mapIndexed { index, error ->
                    "(${index + 1}) ${error.message}"
                }?.joinToString("\n")

        binding.txtResult.text = "Face Varification Failed : $mappedMassage"
    }

    override fun onDocVarified(verificationResponseWrapper: VerificationResponseWrapper) {
        val isFaceMatched =
            verificationResponseWrapper.data.diveResponse.faceMatchVerificationResult.faceMatchConfidence
        binding.txtResult.text = "Doc Varified : ${isFaceMatched > 70}, confidence : $isFaceMatched"
    }

    override fun onDocVarificationFailed(error: Error?) {
        val mappedMassage = "Possible reasons:\n" +
                error?.message.toString() + "\n" +
                error?.multipleErrors?.mapIndexed { index, error ->
                    "(${index + 1}) ${error.message}"
                }?.joinToString("\n")

        binding.txtResult.text = "Doc Varification Result : $mappedMassage"
    }

    override fun onDestroy() {
        super.onDestroy()
        getAppCatchDir(this).deleteRecursively()
        IDVerifiedCallback.unregisterListener()
    }

    private fun isValidField(): Boolean {
        val currentSecretKey = binding.etSecretKey.text.toString().trim()
        val currentEmail = binding.etEmail.text.toString().trim()
        Log.d("MainActivity", "secretKey: $currentSecretKey, email: $currentEmail")
        val isValid = currentEmail.isNotEmpty() && currentSecretKey.isNotEmpty()
        if (!isValid) Toast.makeText(this, "Both fields are required", Toast.LENGTH_SHORT).show()
        return isValid
    }
}
