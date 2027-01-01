package com.jarvis.assistant

import android.Manifest
import android.app.Activity
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Bundle
import android.speech.RecognizerIntent
import android.speech.tts.TextToSpeech
import android.view.Gravity
import android.widget.Button
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import android.widget.Toast
import java.util.Locale

class MainActivity : Activity(), TextToSpeech.OnInitListener {
    private lateinit var tts: TextToSpeech
    private lateinit var status: TextView
    private lateinit var answer: TextView
    private val requestAudio = 41
    private val requestSpeech = 42

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        tts = TextToSpeech(this, this)

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setPadding(48, 64, 48, 48)
            setBackgroundColor(android.graphics.Color.rgb(7, 17, 31))
        }
        val title = TextView(this).apply {
            text = "J.A.R.V.I.S"
            textSize = 32f
            setTextColor(android.graphics.Color.rgb(0, 215, 255))
            gravity = Gravity.CENTER
            setTypeface(typeface, android.graphics.Typeface.BOLD)
        }
        status = TextView(this).apply {
            text = "नमस्ते बॉस, आपका JARVIS तैयार है।"
            textSize = 19f
            setTextColor(android.graphics.Color.WHITE)
            gravity = Gravity.CENTER
            setPadding(0, 32, 0, 24)
        }
        answer = TextView(this).apply {
            text = "मुझसे बात करने के लिए नीचे बटन दबाएँ।"
            textSize = 17f
            setTextColor(android.graphics.Color.LTGRAY)
            gravity = Gravity.CENTER
            setPadding(8, 20, 8, 36)
        }
        val listen = Button(this).apply {
            text = "🎙  JARVIS से बात करें"
            textSize = 18f
            setPadding(24, 32, 24, 32)
            setOnClickListener { checkAndListen() }
        }
        val greet = Button(this).apply {
            text = "🔊 नमस्ते बोलो"
            setPadding(24, 28, 24, 28)
            setOnClickListener { speak("नमस्ते बॉस, मैं आपका जार्विस हूँ। बताइए, मैं आपकी क्या मदद कर सकता हूँ?") }
        }
        root.addView(title)
        root.addView(status)
        root.addView(answer)
        root.addView(listen)
        root.addView(greet)
        setContentView(ScrollView(this).apply {
            addView(root)
            isFillViewport = true
        })

        status.text = "नमस्ते बॉस, आपका JARVIS तैयार है।"
        speak("नमस्ते बॉस, आपका जार्विस तैयार है।")
    }

    override fun onInit(result: Int) {
        if (result == TextToSpeech.SUCCESS) {
            val hindi = tts.setLanguage(Locale("hi", "IN"))
            if (hindi == TextToSpeech.LANG_MISSING_DATA || hindi == TextToSpeech.LANG_NOT_SUPPORTED) {
                tts.language = Locale("en", "US")
            }
        }
    }

    private fun checkAndListen() {
        if (checkSelfPermission(Manifest.permission.RECORD_AUDIO) != PackageManager.PERMISSION_GRANTED) {
            requestPermissions(arrayOf(Manifest.permission.RECORD_AUDIO), requestAudio)
        } else startListening()
    }

    private fun startListening() {
        try {
            val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
                putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
                putExtra(RecognizerIntent.EXTRA_LANGUAGE, "hi-IN")
                putExtra(RecognizerIntent.EXTRA_PROMPT, "बोलिए बॉस…")
            }
            startActivityForResult(intent, requestSpeech)
        } catch (e: Exception) {
            Toast.makeText(this, "फोन में Speech Recognition उपलब्ध नहीं है।", Toast.LENGTH_LONG).show()
        }
    }

    @Deprecated("Deprecated by Android, retained for broad device compatibility")
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == requestSpeech && resultCode == RESULT_OK) {
            val words = data?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)
            val query = words?.firstOrNull().orEmpty()
            answer.text = "आपने कहा: $query"
            val reply = makeReply(query)
            status.text = reply
            speak(reply)
            handleAction(query)
        }
    }

    private fun makeReply(text: String): String {
        val q = text.lowercase(Locale.ROOT)
        return when {
            q.contains("समय") || q.contains("टाइम") || q.contains("time") ->
                "बॉस, अभी समय ${java.text.SimpleDateFormat("hh:mm a", Locale.getDefault()).format(java.util.Date())} है।"
            q.contains("तारीख") || q.contains("date") ->
                "आज ${java.text.SimpleDateFormat("dd MMMM yyyy", Locale("hi", "IN")).format(java.util.Date())} है।"
            q.contains("नमस्ते") || q.contains("हेलो") || q.contains("hello") ->
                "नमस्ते बॉस! मैं आपकी मदद के लिए तैयार हूँ।"
            q.contains("तुम कौन") || q.contains("नाम") ->
                "बॉस, मेरा नाम JARVIS है। मैं आपका वॉइस असिस्टेंट हूँ।"
            q.contains("यूट्यूब") || q.contains("youtube") ->
                "बॉस, मैं यूट्यूब खोल रहा हूँ।"
            q.contains("सर्च") || q.contains("खोज") || q.contains("search") ->
                "बॉस, मैं आपकी खोज के लिए ब्राउज़र खोल रहा हूँ।"
            q.contains("धन्यवाद") || q.contains("थैंक") ->
                "आपका स्वागत है बॉस।"
            else ->
                "बॉस, मैंने आपकी बात सुनी: $text। इस शुरुआती संस्करण में मेरे पास सीमित जवाब हैं। इंटरनेट आधारित AI जवाब अगली सुविधा के रूप में जोड़ेंगे।"
        }
    }

    private fun handleAction(text: String) {
        val q = text.lowercase(Locale.ROOT)
        when {
            q.contains("यूट्यूब") || q.contains("youtube") ->
                openBrowser("https://www.youtube.com/")
            q.contains("सर्च") || q.contains("खोज") || q.contains("search") -> {
                val query = text
                    .replace(Regex("(?i)(सर्च|खोज|search)"), "")
                    .trim()
                if (query.isNotBlank()) openBrowser("https://www.google.com/search?q=" + Uri.encode(query))
            }
        }
    }

    private fun openBrowser(url: String) {
        try {
            startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
        } catch (_: Exception) {
            Toast.makeText(this, "ब्राउज़र खोलने में समस्या हुई।", Toast.LENGTH_LONG).show()
        }
    }

    private fun speak(message: String) {
        if (::tts.isInitialized) tts.speak(message, TextToSpeech.QUEUE_FLUSH, null, "jarvis_reply")
    }

    override fun onRequestPermissionsResult(requestCode: Int, permissions: Array<out String>, grantResults: IntArray) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        if (requestCode == requestAudio && grantResults.isNotEmpty() && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
            startListening()
        } else if (requestCode == requestAudio) {
            Toast.makeText(this, "JARVIS को सुनने के लिए माइक्रोफोन अनुमति दें।", Toast.LENGTH_LONG).show()
        }
    }

    override fun onDestroy() {
        if (::tts.isInitialized) {
            tts.stop()
            tts.shutdown()
        }
        super.onDestroy()
    }
}
