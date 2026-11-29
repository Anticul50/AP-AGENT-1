package ai.accesspower.mobile
import com.k2fsa.sherpa.onnx.OfflineRecognizer
import com.k2fsa.sherpa.onnx.OfflineRecognizerConfig

/** Local PCM adapter. Caller supplies a compatible model config and native JNI libraries. */
object SherpaVoiceBridge {
    fun transcribe(samples: FloatArray, sampleRate: Int, config: OfflineRecognizerConfig): Result<String> = runCatching {
        require(sampleRate > 0 && samples.isNotEmpty())
        val recognizer = OfflineRecognizer(config = config)
        try {
            val stream = recognizer.createStream()
            try {
                stream.acceptWaveform(samples, sampleRate)
                recognizer.decode(stream)
                recognizer.getResult(stream).text
            } finally { stream.release() }
        } finally { recognizer.release() }
    }
}
