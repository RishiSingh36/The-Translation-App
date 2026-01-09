package com.example.translatorapp

import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.ProgressBar
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import com.google.mlkit.common.model.DownloadConditions
import com.google.mlkit.nl.languageid.LanguageIdentification
import com.google.mlkit.nl.translate.TranslateLanguage
import com.google.mlkit.nl.translate.Translation
import com.google.mlkit.nl.translate.Translator
import com.google.mlkit.nl.translate.TranslatorOptions

class MainActivity : AppCompatActivity() {

    private var translator: Translator? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)

        val inputEditText = findViewById<EditText>(R.id.inputEditText)
        val translateButton = findViewById<Button>(R.id.translateButton)
        val outputText = findViewById<TextView>(R.id.outputText)
        val progressBar = findViewById<ProgressBar>(R.id.progressBar)

        translateButton.setOnClickListener {
            val textToTranslate = inputEditText.text.toString().trim()
            if (textToTranslate.isNotEmpty()) {
                progressBar.visibility = View.VISIBLE
                outputText.text = ""
                detectAndTranslate(textToTranslate, outputText, progressBar)
            } else {
                outputText.text = "Please enter text"
            }
        }
    }

    private fun detectAndTranslate(
        inputText: String,
        outputTextView: TextView,
        progressBar: ProgressBar
    ) {
        val languageIdentifier = LanguageIdentification.getClient()

        languageIdentifier.identifyLanguage(inputText)
            .addOnSuccessListener { languageCode ->
                if (languageCode == "und") {
                    progressBar.visibility = View.GONE
                    outputTextView.text = "Unable to detect language"
                } else {
                    val targetLanguage =
                        if (languageCode == TranslateLanguage.HINDI) TranslateLanguage.ENGLISH
                        else TranslateLanguage.HINDI

                    val options = TranslatorOptions.Builder()
                        .setSourceLanguage(languageCode)
                        .setTargetLanguage(targetLanguage)
                        .build()

                    translator = Translation.getClient(options)

                    val conditions = DownloadConditions.Builder().build()

                    translator!!.downloadModelIfNeeded(conditions)
                        .addOnSuccessListener {
                            translator!!.translate(inputText)
                                .addOnSuccessListener { translatedText ->
                                    progressBar.visibility = View.GONE
                                    outputTextView.text = translatedText
                                }
                                .addOnFailureListener {
                                    progressBar.visibility = View.GONE
                                    outputTextView.text = "Translation failed"
                                }
                        }
                        .addOnFailureListener {
                            progressBar.visibility = View.GONE
                            outputTextView.text = "Model download failed"
                        }
                }
            }
            .addOnFailureListener {
                progressBar.visibility = View.GONE
                outputTextView.text = "Language detection failed"
            }
    }

    override fun onDestroy() {
        super.onDestroy()
        translator?.close()
    }
}
