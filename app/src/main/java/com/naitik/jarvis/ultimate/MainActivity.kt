
package com.naitik.jarvis.ultimate

import android.app.Activity
import android.provider.AlarmClock.
import android.content.Intent
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.net.Uri
import android.os.Bundle
import android.speech.RecognizerIntent
import android.speech.tts.TextToSpeech
import android.view.Gravity
import android.view.ViewGroup
import android.widget.*
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class MainActivity : Activity(), TextToSpeech.OnInitListener {

    private lateinit var tts: TextToSpeech
    private lateinit var output: TextView
    private lateinit var status: TextView
    private lateinit var command: EditText

    private var hindi = false
    private var ttsReady = false
    private var gamingMode = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        window.statusBarColor = Color.rgb(2, 10, 25)
        window.navigationBarColor = Color.rgb(2, 10, 25)

        tts = TextToSpeech(this, this)

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(22, 28, 22, 24)
            background = GradientDrawable(
                GradientDrawable.Orientation.TL_BR,
                intArrayOf(
                    Color.rgb(2, 8, 22),
                    Color.rgb(5, 30, 65),
                    Color.rgb(2, 8, 22)
                )
            )
        }

        val scroll = ScrollView(this)
        val content = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER_HORIZONTAL
        }

        fun add(view: android.view.View, height: Int) {
            content.addView(view, LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, height
            ).apply {
                bottomMargin = 10
            })
        }

        val title = TextView(this).apply {
            text = "N A I T I K"
            textSize = 18f
            letterSpacing = 0.5f
            gravity = Gravity.CENTER
            setTextColor(Color.CYAN)
        }
        add(title, 45)

        val reactor = TextView(this).apply {
            text = "◉"
            textSize = 95f
            gravity = Gravity.CENTER
            setTextColor(Color.CYAN)
        }
        add(reactor, 135)

        val heading = TextView(this).apply {
            text = "J.A.R.V.I.S"
            textSize = 34f
            typeface = Typeface.DEFAULT_BOLD
            gravity = Gravity.CENTER
            setTextColor(Color.CYAN)
        }
        add(heading, 65)

        status = TextView(this).apply {
            text = "● SYSTEM ONLINE"
            textSize = 14f
            gravity = Gravity.CENTER
            setTextColor(Color.GREEN)
        }
        add(status, 40)

        output = TextView(this).apply {
            text = "Hello! I am Naitik JARVIS.\nYour assistant is ready."
            textSize = 17f
            gravity = Gravity.CENTER
            setTextColor(Color.WHITE)
            setPadding(12, 18, 12, 18)
        }
        add(output, 115)

        command = EditText(this).apply {
            hint = "Type a command..."
            setHintTextColor(Color.LTGRAY)
            setTextColor(Color.WHITE)
            textSize = 16f
            setSingleLine(true)
            setPadding(15, 10, 15, 10)
            background = GradientDrawable().apply {
                setColor(Color.rgb(12, 35, 62))
                setStroke(2, Color.CYAN)
                cornerRadius = 18f
            }
        }
        add(command, 58)

        fun button(label: String, action: () -> Unit) {
            val b = Button(this).apply {
                text = label
                textSize = 14f
                isAllCaps = false
                setTextColor(Color.CYAN)
                background = GradientDrawable().apply {
                    setColor(Color.rgb(8, 35, 65))
                    setStroke(2, Color.CYAN)
                    cornerRadius = 20f
                }
                setOnClickListener { action() }
            }
            add(b, 58)
        }

        button("EXECUTE COMMAND") {
            process(command.text.toString())
        }

        button("🎙 VOICE COMMAND") {
            listen()
        }

        button("ENGLISH / HINDI") {
            hindi = !hindi
            val message = if (hindi)
                "हिंदी मोड चालू हो गया है।"
            else
                "English mode activated."
            say(message)
        }

        button("TIME AND DATE") {
            val now = SimpleDateFormat(
                "hh:mm a, EEEE, dd MMMM yyyy",
                Locale.getDefault()
            ).format(Date())
            say("The current date and time is $now")
        }

        button("SET TIMER") {
            setTimer(60)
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

        button("FREE FIRE GAMING MODE") {
            gamingMode = true
            status.text = "● GAMING ASSISTANT ACTIVE"
            say(
                "Gaming assistant activated. " +
                "I can provide tips and open your game. " +
                "I will not automatically play matches."
            )
        }

        button("OPEN FREE FIRE INDIA / MAX") {
            openFreeFire()
        }

        button("FREE FIRE TACTICAL TIPS") {
            showGamingTips()
        }

        button("STOP GAMING ASSISTANCE") {
            gamingMode = false
            status.text = "● SYSTEM ONLINE"
            say("Gaming assistance stopped.")
        }

        button("ANDROID SETTINGS") {
            startActivity(
                Intent(android.provider.Settings.ACTION_SETTINGS)
            )
        }

        button("CLEAR SCREEN") {
            command.setText("")
            output.text = "SYSTEM READY"
            status.text = "● SYSTEM ONLINE"
        }

        scroll.addView(content)

        root.addView(
            scroll,
            LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT
            )
        )

        setContentView(root)
    }

    private fun listen() {
        try {
            status.text = "● LISTENING..."

            val intent = Intent(
                RecognizerIntent.ACTION_RECOGNIZE_SPEECH
            ).apply {
                putExtra(
                    RecognizerIntent.EXTRA_LANGUAGE_MODEL,
                    RecognizerIntent.LANGUAGE_MODEL_FREE_FORM
                )
                putExtra(
                    RecognizerIntent.EXTRA_LANGUAGE,
                    if (hindi) "hi-IN" else "en-IN"
                )
                putExtra(
                    RecognizerIntent.EXTRA_PROMPT,
                    if (hindi) "JARVIS को अपना आदेश बताएं"
                    else "Speak to JARVIS"
                )
            }

            startActivityForResult(intent, 101)

        } catch (e: Exception) {
            status.text = "● VOICE UNAVAILABLE"
            say("Speech recognition is unavailable.")
        }
    }

    @Deprecated("Legacy speech recognition callback")
    override fun onActivityResult(
        requestCode: Int,
        resultCode: Int,
        data: Intent?
    ) {
        super.onActivityResult(requestCode, resultCode, data)

        if (requestCode == 101 && resultCode == RESULT_OK) {
            val words = data?.getStringArrayListExtra(
                RecognizerIntent.EXTRA_RESULTS
            )
            val result = words?.firstOrNull()

            if (result != null) {
                command.setText(result)
                process(result)
            }
        } else {
            status.text = "● SYSTEM ONLINE"
        }
    }

    private fun process(raw: String) {
        val c = raw.lowercase(Locale.ROOT).trim()

        output.text = "YOU: $raw"

        when {
            c.contains("hello") ||
            c.contains("hi jarvis") ||
            c.contains("नमस्ते") -> {
                say(
                    if (hindi) "नमस्ते! मैं आपका जार्विस हूं।"
                    else "Hello! I am Naitik JARVIS."
                )
            }

            c.contains("your name") ||
            c == "name" -> {
                say("I am Naitik JARVIS Ultimate.")
            }

            c.contains("time") ||
            c.contains("समय") -> {
                say(
                    SimpleDateFormat(
                        "hh:mm a",
                        Locale.getDefault()
                    ).format(Date())
                )
            }

            c.contains("date") ||
            c.contains("तारीख") -> {
                say(
                    SimpleDateFormat(
                        "EEEE, dd MMMM yyyy",
                        Locale.getDefault()
                    ).format(Date())
                )
            }

            c.contains("open youtube") ||
            c.contains("youtube") -> {
                openUrl("https://www.youtube.com")
            }

            c.contains("open google") ||
            c.contains("google") -> {
                openUrl("https://www.google.com")
            }

            c.contains("open maps") ||
            c.contains("open map") -> {
                openUrl("https://maps.google.com")
            }

            c.contains("search ") -> {
                val query = raw.substringAfter("search ", "").trim()
                if (query.isNotEmpty()) {
                    openUrl(
                        "https://www.google.com/search?q=" +
                        Uri.encode(query)
                    )
                } else {
                    say("Please tell me what to search.")
                }
            }

            c.contains("open free fire") ||
            c.contains("start free fire") ||
            c.contains("free fire kholo") -> {
                openFreeFire()
            }

            c.contains("gaming mode") -> {
                gamingMode = true
                status.text = "● GAMING ASSISTANT ACTIVE"
                say("Gaming assistant is active.")
            }

            c.contains("stop gaming") ||
            c.contains("stop assistance") -> {
                gamingMode = false
                status.text = "● SYSTEM ONLINE"
                say("Gaming assistance stopped.")
            }

            c.contains("gaming tips") ||
            c.contains("free fire tips") -> {
                showGamingTips()
            }

            c.startsWith("timer") ||
            c.contains("set timer") -> {
                handleTimer(c)
            }

            c.contains("calculate") ||
            c.contains("what is") ||
            c.matches(Regex("""\d+\s*[+\-*/]\s*\d+""")) -> {
                val answer = calculate(c)
                if (answer != null) say(answer)
                else say("I could not understand that calculation.")
            }

            else -> {
                say(
                    if (hindi)
                        "क्षमा करें, यह सुविधा अभी उपलब्ध नहीं है।"
                    else
                        "I heard you, but that feature is not available yet. " +
                        "Try a supported command."
                )
            }
        }
    }

    private fun handleTimer(c: String) {
        val match = Regex(
            """(\d+)\s*(second|seconds|minute|minutes|hour|hours)"""
        ).find(c)

        if (match == null) {
            say("Say timer 5 minutes or timer 30 seconds.")
            return
        }

        val amount = match.groupValues[1].toIntOrNull() ?: return
        val unit = match.groupValues[2]

        val seconds = when {
            unit.startsWith("hour") -> amount * 3600
            unit.startsWith("minute") -> amount * 60
            else -> amount
        }

        setTimer(seconds)
    }

    private fun setTimer(seconds: Int) {
        try {
            val intent = Intent(AlarmClock.ACTION_SET_TIMER).apply {
                putExtra(AlarmClock.EXTRA_LENGTH, seconds)
                putExtra(AlarmClock.EXTRA_SKIP_UI, false)
                putExtra(
                    AlarmClock.EXTRA_MESSAGE,
                    "Naitik JARVIS Timer"
                )
            }

            startActivity(intent)
            say("Opening your clock app to set the timer.")

        } catch (e: Exception) {
            say("Unable to open the clock application.")
        }
    }

    private fun openFreeFire() {
        try {
            val intent = Intent(Intent.ACTION_MAIN).apply {
                addCategory(Intent.CATEGORY_LAUNCHER)
            }

            val apps = packageManager.queryIntentActivities(
                intent, 0
            )

            val game = apps.firstOrNull {
                val label = it.loadLabel(packageManager)
                    .toString().lowercase(Locale.ROOT)
                label.contains("free fire")
            }

            if (game != null) {
                val packageName = game.activityInfo.packageName
                val launch = packageManager.getLaunchIntentForPackage(
                    packageName
                )

                if (launch != null) {
                    startActivity(launch)
                    say("Opening Free Fire.")
                } else {
                    say("I could not launch the game.")
                }
            } else {
                say(
                    "Free Fire was not found. " +
                    "Please install the game first."
                )
            }

        } catch (e: Exception) {
            say("Unable to find or open Free Fire.")
        }
    }

    private fun showGamingTips() {
        val tips = listOf(
            "Use cover before engaging an opponent.",
            "Keep an eye on the safe zone.",
            "Use headphones to identify nearby sounds.",
            "Avoid running in open areas for too long.",
            "Keep your aim settings comfortable.",
            "Communicate with your squad.",
            "Check your surroundings before collecting loot."
        )

        val tip = tips.random()
        say("Free Fire tactical tip. $tip")
    }

    private fun calculate(c: String): String? {
        val expression = c
            .removePrefix("calculate")
            .removePrefix("what is")
            .trim()

        val match = Regex(
            """^(-?\d+(?:\.\d+)?)\s*([+\-*/])\s*(-?\d+(?:\.\d+)?)$"""
        ).matchEntire(expression) ?: return null

        val a = match.groupValues[1].toDoubleOrNull() ?: return null
        val b = match.groupValues[3].toDoubleOrNull() ?: return null

        val result = when (match.groupValues[2]) {
            "+" -> a + b
            "-" -> a - b
            "*" -> a * b
            "/" -> if (b != 0.0) a / b else
                return "Cannot divide by zero."
            else -> return null
        }

        return "The answer is ${result.toString().removeSuffix(".0")}."
    }

    private fun openUrl(url: String) {
        try {
            startActivity(
                Intent(Intent.ACTION_VIEW, Uri.parse(url))
            )
            say("Opening your requested page.")
        } catch (e: Exception) {
            say("Unable to open this page.")
        }
    }

    private fun say(message: String) {
        output.text = message
        status.text = if (gamingMode)
            "● GAMING ASSISTANT ACTIVE"
        else
            "● SYSTEM ONLINE"

        if (ttsReady) {
            val locale = if (hindi)
                Locale("hi", "IN")
            else
                Locale("en", "IN")

            val result = tts.setLanguage(locale)

            if (result >= TextToSpeech.LANG_AVAILABLE) {
                tts.speak(
                    message,
                    TextToSpeech.QUEUE_FLUSH,
                    null,
                    "jarvis"
                )
            }
        }
    }

    override fun onInit(result: Int) {
        if (result == TextToSpeech.SUCCESS) {
            ttsReady = true
            tts.setLanguage(Locale("en", "IN"))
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
