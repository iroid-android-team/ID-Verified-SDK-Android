package com.idverified.sample

import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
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

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setListener(this)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        val documentFlowConfig = IDVerifiedConfig.DocumentFlowConfig.Builder()
            .withFront(isManualEnable = true, isCameraEnable = true)
            .withBack(isManualEnable = true, isCameraEnable = true)
            .withFace(isManualEnable = true, isCameraEnable = true)
            .build()

        val captureConfig = IDVerifiedConfig.CaptureConfig.Builder()
            .addDocumentType(DocumentType.DriverLicense)
            .addDocumentType(DocumentType.Passport)
            .build()


        val bConfig = IDVerifiedConfig.Builder(
            licenseKey = SECRET_KEY,
            email = "example@mail.com"
        ).setDocumentFlowConfig(documentFlowConfig)
            .setCaptureConfig(captureConfig)
            .build()

        binding.btnUploadDoc.setOnClickListener {
            IDVerifiedActivity.start(this, config = bConfig)
        }

        binding.btnFaceVerification.setOnClickListener {
            SelfieVerifiedActivity.start(this, config = bConfig)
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
}