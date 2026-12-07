package ro.aideskassistant

import android.content.Context
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.RectF
import android.view.View
import kotlin.math.min

class FaceView(context: Context) : View(context) {
    var listening = false
    var speaking = false
    var mouthLevel = 0f
    private val glow = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0xFF53D8FF.toInt(); style = Paint.Style.FILL }
    private val eye = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0xFFEAFBFF.toInt(); style = Paint.Style.FILL }
    private val mouth = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0xFF53D8FF.toInt(); style = Paint.Style.STROKE; strokeWidth = 12f; strokeCap = Paint.Cap.ROUND }
    private val line = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0xFF17384C.toInt(); style = Paint.Style.STROKE; strokeWidth = 3f }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        val cx = width / 2f
        val cy = height / 2f
        val scale = min(width, height) / 360f
        canvas.save()
        canvas.translate(cx, cy)
        canvas.scale(scale, scale)
        canvas.drawRoundRect(RectF(-158f, -138f, 158f, 138f), 48f, 48f, line)
        val eyeY = -30f
        val eyeR = if (listening) 31f else 25f
        canvas.drawCircle(-65f, eyeY, eyeR + 9f, glow.apply { alpha = 45 })
        canvas.drawCircle(65f, eyeY, eyeR + 9f, glow.apply { alpha = 45 })
        glow.alpha = 255
        canvas.drawCircle(-65f, eyeY, eyeR, eye)
        canvas.drawCircle(65f, eyeY, eyeR, eye)
        val mouthHeight = if (speaking) 10f + mouthLevel * 32f else 3f
        canvas.drawRoundRect(RectF(-38f, 58f, 38f, 58f + mouthHeight), 18f, 18f, mouth)
        canvas.restore()
        if (listening || speaking) postInvalidateDelayed(120)
    }
}
