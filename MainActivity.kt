package ro.aideskassistant

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Color
import android.os.Bundle
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import android.speech.tts.TextToSpeech
import android.view.Gravity
import android.view.View
import android.view.WindowManager
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageCapture
import androidx.camera.core.ImageCaptureException
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import java.io.File
import java.util.Locale
import java.util.concurrent.ExecutorService
import java.util.concurrent.Executors

class MainActivity : AppCompatActivity(), TextToSpeech.OnInitListener {
    private lateinit var face: FaceView
    private lateinit var status: TextView
    private lateinit var previewView: PreviewView
    private lateinit var tts: TextToSpeech
    private var recognizer: SpeechRecognizer? = null
    private var imageCapture: ImageCapture? = null
    private var cameraProvider: ProcessCameraProvider? = null
    private var waitingForCommand = false
    private var cameraVisible = false
    private lateinit var cameraExecutor: ExecutorService

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        tts = TextToSpeech(this, this)
        cameraExecutor = Executors.newSingleThreadExecutor()
        buildScreen()
        requestPermissionsIfNeeded()
    }

    private fun buildScreen() {
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setPadding(28, 20, 28, 24)
            setBackgroundColor(Color.rgb(8, 13, 24))
        }
        val title = TextView(this).apply {
            text = "AI DESK ASSISTANT"
            textSize = 14f
            setTextColor(Color.rgb(126, 207, 238))
            gravity = Gravity.CENTER
        }
        face = FaceView(this)
        status = TextView(this).apply {
            text = "Pregătit • spune «Salut, asistent»"
            textSize = 16f
            setTextColor(Color.WHITE)
            gravity = Gravity.CENTER
            setPadding(0, 18, 0, 18)
        }
        previewView = PreviewView(this).apply {
            visibility = View.GONE
            layoutParams = LinearLayout.LayoutParams(-1, 260)
        }
        val talk = makeButton("Vorbește") { startListening(false) }
        val look = makeButton("Privește") { activateCameraAndCapture() }
        val stop = makeButton("Oprește ascultarea") { stopListening(); sayStatus("Ascultarea a fost oprită") }
        root.addView(title)
        root.addView(face, LinearLayout.LayoutParams(-1, 0, 1f))
        root.addView(status)
        root.addView(previewView)
        root.addView(talk)
        root.addView(look)
        root.addView(stop)
        setContentView(root)
    }

    private fun makeButton(label: String, action: () -> Unit) = Button(this).apply {
        text = label
        setOnClickListener { action() }
    }

    private fun requestPermissionsIfNeeded() {
        val needed = mutableListOf(Manifest.permission.RECORD_AUDIO)
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA) != PackageManager.PERMISSION_GRANTED) needed.add(Manifest.permission.CAMERA)
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.RECORD_AUDIO) != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this, needed.toTypedArray(), 41)
        } else startListening(true)
    }

    override fun onRequestPermissionsResult(requestCode: Int, permissions: Array<out String>, grantResults: IntArray) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        if (requestCode == 41 && grantResults.isNotEmpty() && grantResults[0] == PackageManager.PERMISSION_GRANTED) startListening(true)
        else if (requestCode == 42 && grantResults.isNotEmpty() && grantResults[0] == PackageManager.PERMISSION_GRANTED) activateCameraAndCapture()
        else sayStatus("Permisiunea solicitată nu a fost acordată")
    }

    private fun startListening(wakeMode: Boolean) {
        if (!SpeechRecognizer.isRecognitionAvailable(this)) {
            sayStatus("Recunoașterea vocală nu este disponibilă pe acest telefon")
            return
        }
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.RECORD_AUDIO) != PackageManager.PERMISSION_GRANTED) return
        waitingForCommand = !wakeMode
        recognizer?.destroy()
        recognizer = SpeechRecognizer.createSpeechRecognizer(this).also { sr ->
            sr.setRecognitionListener(object : RecognitionListener {
                override fun onReadyForSpeech(params: Bundle?) { runOnUiThread { face.listening = true; sayStatus(if (waitingForCommand) "Te ascult…" else "Aștept «Salut, asistent»") } }
                override fun onResults(results: Bundle?) {
                    val words = results?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)?.firstOrNull()?.lowercase(Locale("ro", "RO")).orEmpty()
                    runOnUiThread { handleSpeech(words) }
                }
                override fun onError(error: Int) { runOnUiThread { face.listening = false; if (!isFinishing) startListening(!waitingForCommand) } }
                override fun onBeginningOfSpeech() { runOnUiThread { face.listening = true } }
                override fun onRmsChanged(rmsdB: Float) { runOnUiThread { face.mouthLevel = (rmsdB / 12f).coerceIn(0f, 1f); face.invalidate() } }
                override fun onEndOfSpeech() { runOnUiThread { face.listening = false } }
                override fun onBufferReceived(buffer: ByteArray?) {}
                override fun onPartialResults(partialResults: Bundle?) {}
                override fun onEvent(eventType: Int, params: Bundle?) {}
            })
        }
        val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
            putExtra(RecognizerIntent.EXTRA_LANGUAGE, "ro-RO")
            putExtra(RecognizerIntent.EXTRA_PARTIAL_RESULTS, true)
            putExtra(RecognizerIntent.EXTRA_MAX_RESULTS, 1)
        }
        recognizer?.startListening(intent)
    }

    private fun handleSpeech(words: String) {
        face.listening = false
        if (words.isBlank()) { startListening(!waitingForCommand); return }
        if (!waitingForCommand) {
            if (words.contains("salut asistent") || words.contains("hei asistent") || words.contains("bună asistent")) {
                waitingForCommand = true
                speak("Te ascult. Cu ce te pot ajuta?")
                startListening(false)
            } else startListening(true)
            return
        }
        waitingForCommand = false
        when {
            words.contains("privește") || words.contains("uita-te") || words.contains("uită-te") -> {
                speak("Activez camera. Ce dorești să observ?")
                activateCameraAndCapture()
            }
            words.contains("oprește") || words.contains("stop") -> { stopListening(); sayStatus("Am oprit ascultarea") }
            else -> {
                sayStatus("Am auzit: $words • conectarea AI se configurează în etapa următoare")
                speak("Am auzit. Pentru răspunsuri inteligente, conectează serverul OpenAI conform instrucțiunilor proiectului.")
                startListening(true)
            }
        }
    }

    private fun activateCameraAndCapture() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA) != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this, arrayOf(Manifest.permission.CAMERA), 42)
            return
        }
        previewView.visibility = View.VISIBLE
        cameraVisible = true
        sayStatus("CAMERA ACTIVĂ • indicator vizibil")
        val providerFuture = ProcessCameraProvider.getInstance(this)
        providerFuture.addListener({
            try {
                val provider = providerFuture.get()
                cameraProvider = provider
                val preview = Preview.Builder().build().also { it.surfaceProvider = previewView.surfaceProvider }
                imageCapture = ImageCapture.Builder().setCaptureMode(ImageCapture.CAPTURE_MODE_MINIMIZE_LATENCY).build()
                provider.unbindAll()
                provider.bindToLifecycle(this, CameraSelector.DEFAULT_BACK_CAMERA, preview, imageCapture)
                previewView.postDelayed({ capturePhoto() }, 900)
            } catch (_: Exception) { sayStatus("Nu am putut porni camera") }
        }, ContextCompat.getMainExecutor(this))
    }

    private fun capturePhoto() {
        val capture = imageCapture ?: return
        val file = File(cacheDir, "desk_view.jpg")
        val options = ImageCapture.OutputFileOptions.Builder(file).build()
        capture.takePicture(options, cameraExecutor, object : ImageCapture.OnImageSavedCallback {
            override fun onImageSaved(output: ImageCapture.OutputFileResults) {
                runOnUiThread { sayStatus("Imagine capturată. Analiza AI necesită configurarea serverului securizat.") }
            }
            override fun onError(exception: ImageCaptureException) { runOnUiThread { sayStatus("Eroare la capturarea imaginii") } }
        })
    }

    private fun stopListening() {
        recognizer?.cancel()
        recognizer?.destroy()
        recognizer = null
        face.listening = false
    }

    private fun speak(text: String) {
        sayStatus(text)
        if (::tts.isInitialized) tts.speak(text, TextToSpeech.QUEUE_FLUSH, null, "assistant_reply")
        face.speaking = true
        face.invalidate()
        face.postDelayed({ face.speaking = false; face.invalidate() }, 1800)
    }

    private fun sayStatus(text: String) { status.text = text }

    override fun onInit(statusCode: Int) {
        if (statusCode == TextToSpeech.SUCCESS) tts.language = Locale("ro", "RO")
    }

    override fun onDestroy() {
        stopListening()
        if (::tts.isInitialized) tts.shutdown()
        if (::cameraExecutor.isInitialized) cameraExecutor.shutdown()
        super.onDestroy()
    }
}
