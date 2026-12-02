
package com.naitik.jarvis.ultimate

import android.app.Activity
import android.os.Bundle
import android.content.Intent
import android.speech.RecognizerIntent
import android.speech.tts.TextToSpeech
import android.widget.*
import android.graphics.Color
import android.view.Gravity
import android.view.ViewGroup
import java.text.SimpleDateFormat
import java.util.*

class MainActivity : Activity(), TextToSpeech.OnInitListener {

    private lateinit var speech: TextToSpeech
    private lateinit var output: TextView
    private lateinit var command: EditText
    private var hindi = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        speech = TextToSpeech(this, this)

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setPadding(24, 32, 24, 24)
            setBackgroundColor(Color.rgb(3, 12, 28))
        }

        val title = TextView(this).apply {
            text = "N A I T I K   J A R V I S"
            textSize = 25f
            setTextColor(Color.CYAN)
            gravity = Gravity.CENTER
        }

        val reactor = TextView(this).apply {
            text = "\n\n◉\n\n"
            textSize = 65f
            setTextColor(Color.CYAN)
            gravity = Gravity.CENTER
        }

        output = TextView(this).apply {
            text = "SYSTEM ONLINE\nI AM JARVIS. HOW CAN I HELP?"
            textSize = 17f
            setTextColor(Color.WHITE)
            gravity = Gravity.CENTER
        }

        command = EditText(this).apply {
            hint = "Enter your command..."
            setHintTextColor(Color.GRAY)
            setTextColor(Color.WHITE)
            setSingleLine(true)
        }

        fun add(view: android.view.View, height: Int) {
            root.addView(view, ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, height
            ))
        }

        fun button(label: String, action: () -> Unit) {
            val b = Button(this).apply {
                text = label
                setOnClickListener { action() }
            }
            add(b, 58)
        }

        add(title, 65)
        add(reactor, 170)
        add(output, 90)
        add(command, 65)

        button("EXECUTE COMMAND") {
            process(command.text.toString())
        }

        button("VOICE COMMAND") {
            listen()
        }

        button("ENGLISH / HINDI") {
            hindi = !hindi
            say(if (hindi) "हिंदी मोड चालू" else "English mode activated")
        }

        button("TIME AND DATE") {
            val now = SimpleDateFormat(
                "hh:mm a, dd MMMM yyyy", Locale.getDefault()
            ).format(Date())
            say("The current date and time is $now")
        }

        button("OPEN YOUTUBE") {
            openUrl("https://www.youtube.com")
        }

        button("OPEN GOOGLE") {
            openUrl("https://www.google.com")
        }

        button("OPEN MAPS") {
            openUrl("https://maps.google.com")
        }

        button("CLEAR") {
            command.setText("")
            output.text = "SYSTEM READY"
        }

        setContentView(root)
    }

    private fun listen() {
        try {
            val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH)
            intent.putExtra(
                RecognizerIntent.EXTRA_LANGUAGE_MODEL,
                RecognizerIntent.LANGUAGE_MODEL_FREE_FORM
            )
            intent.putExtra(
                RecognizerIntent.EXTRA_LANGUAGE,
                if (hindi) "hi-IN" else "en-IN"
            )
            startActivityForResult(intent, 101)
        } catch (e: Exception) {
            say("Speech recognition is unavailable")
        }
    }

    @Deprecated("Deprecated Android callback")
    override fun onActivityResult(
        requestCode: Int, resultCode: Int, data: Intent?
    ) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == 101 && resultCode == RESULT_OK) {
            val result = data?.getStringArrayListExtra(
                RecognizerIntent.EXTRA_RESULTS
            )?.firstOrNull()
            if (result != null) {
                command.setText(result)
                process(result)
            }
        }
    }

    private fun process(text: String) {
        val c = text.lowercase(Locale.ROOT)

        when {
            c.contains("hello") || c.contains("jarvis") ->
                say("Hello. I am Naitik Jarvis. How can I help you?")

            c.contains("time") ->
                say(SimpleDateFormat("hh:mm a", Locale.getDefault()).format(Date()))

            c.contains("date") ->
                say(SimpleDateFormat("dd MMMM yyyy", Locale.getDefault()).format(Date()))

            c.contains("youtube") -> openUrl("https://www.youtube.com")

            c.contains("google") -> openUrl("https://www.google.com")

            c.contains("maps") -> openUrl("https://maps.google.com")

            c.contains("timer") -> {
                startActivity(Intent("android.intent.action.SET_TIMER").apply {
                    putExtra("android.intent.extra.LENGTH", 60)
                })
            }

            c.matches(Regex("""\d+\s*[\+\-\*/]\s*\d+""")) -> {
                try {
                    val parts = c.split(Regex("""[\+\-\*/]"""))
                    val a = parts[0].trim().toDouble()
                    val b = parts[1].trim().toDouble()
                    val op = c.first { it in "+-*/" }
                    val answer = when (op) {
                        '+' -> a + b
                        '-' -> a - b
                        '*' -> a * b
                        else -> if (b != 0.0) a / b else Double.NaN
                    }
                    say("The answer is $answer")
                } catch (e: Exception) {
                    say("I could not calculate that")
                }
            }

            else -> say(
                if (hindi) "क्षमा करें, मैं यह कमांड अभी नहीं समझ पाया।"
                else "I cannot perform that command yet."
            )
        }
    }

    private fun openUrl(url: String) {
        try {
            startActivity(Intent(Intent.ACTION_VIEW, android.net.Uri.parse(url)))
        } catch (e: Exception) {
            say("Unable to open this application")
        }
    }

    private fun say(message: String) {
        output.text = message
        val locale = if (hindi) Locale("hi", "IN") else Locale.US
        speech.language = locale
        speech.speak(message, TextToSpeech.QUEUE_FLUSH, null, "jarvis")
    }

    override fun onInit(status: Int) {
        if (status == TextToSpeech.SUCCESS) {
            speech.language = Locale.US
        }
    }

    override fun onDestroy() {
        if (::speech.isInitialized) speech.shutdown()
        super.onDestroy()
    }
}
