package com.github.thiagosouzaads.progressbarptintellij

import java.awt.Color
import java.awt.Font
import java.awt.Graphics
import java.awt.Graphics2D
import java.awt.GraphicsEnvironment
import java.awt.RenderingHints
import java.awt.Shape
import java.awt.geom.AffineTransform
import java.awt.geom.Path2D
import javax.swing.JComponent
import javax.swing.Timer
import javax.swing.plaf.ComponentUI
import javax.swing.plaf.basic.BasicProgressBarUI

class RedStarProgressBarUIFactory {
    companion object {
        @JvmStatic
        @Suppress("UNUSED_PARAMETER")
        fun createUI(c: JComponent?): ComponentUI = RedStarProgressBarUI()
    }
}

class RedStarProgressBarUI : BasicProgressBarUI() {

    private enum class Variant {
        PT_STAR_TRAVEL,
        PT_LEFT_TEXT,
        LULA_LA,
        FAZ_O_L,
        MAO_L,
        RAINBOW,
        CONSTRUINDO,
        MARQUEE,
        HISTORIA,
        VITORIA
    }

    private val variant = Variant.entries.random()
    private val ptLeftMessage = listOf(
        "PT: Estrela que Brilha!",
        "Por um Brasil de Esperança: LULA",
        "Progresso do Amor"
    ).random()

    private var position = 0f
    private var direction = 1f
    private var phase = 0L
    private var animTimer: Timer? = null

    override fun installUI(c: JComponent) {
        super.installUI(c)
        animTimer = Timer(30) {
            position += 0.015f * direction
            if (position >= 1f) { position = 1f; direction = -1f }
            if (position <= 0f) { position = 0f; direction = 1f }
            phase++
            c.repaint()
        }.apply { start() }
    }

    override fun uninstallUI(c: JComponent) {
        animTimer?.stop()
        animTimer = null
        super.uninstallUI(c)
    }

    override fun paintIndeterminate(g: Graphics, c: JComponent) = paintByVariant(g, c)
    override fun paintDeterminate(g: Graphics, c: JComponent) = paintByVariant(g, c)

    private fun paintByVariant(g: Graphics, c: JComponent) {
        if (g !is Graphics2D) return
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON)
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON)
        when (variant) {
            Variant.PT_STAR_TRAVEL -> paintPtStarTravel(g, c)
            Variant.PT_LEFT_TEXT -> paintPtLeftText(g, c, ptLeftMessage)
            Variant.LULA_LA -> paintTextBar(g, c, "Lula Lá! Brilha uma Estrela!  LULA 2026")
            Variant.FAZ_O_L -> paintFazOL(g, c)
            Variant.MAO_L -> paintMaoL(g, c)
            Variant.RAINBOW -> paintRainbow(g, c)
            Variant.CONSTRUINDO -> paintTextBar(g, c, "CONSTRUINDO O FUTURO...")
            Variant.MARQUEE -> paintMarquee(g, c, "  ★ FAZ O L!  LULA 2026.  LULA LÁ BRILHA UMA ESTRELA.  PT SEMPRE.  ")
            Variant.HISTORIA -> paintTextBar(g, c, "LULA 2026: A História Continua.")
            Variant.VITORIA -> paintTextBar(g, c, "A VITÓRIA CONTINUA")
        }
    }

    private fun percent(): Int? {
        val pb = progressBar ?: return null
        if (pb.isIndeterminate) return null
        val max = pb.maximum
        if (max <= 0) return null
        return ((pb.value.toDouble() / max) * 100).toInt().coerceIn(0, 100)
    }

    private fun paintPtStarTravel(g: Graphics2D, c: JComponent) {
        val w = c.width
        val h = c.height
        g.color = Color(45, 45, 50)
        g.fillRect(0, 0, w, h)
        val size = (h - 4).coerceAtLeast(10)
        val x = position * (w - size)
        val y = (h - size) / 2f
        drawPtStar(g, x + size / 2f, y + size / 2f, size / 2f)
    }

    private fun paintPtLeftText(g: Graphics2D, c: JComponent, text: String) {
        val w = c.width
        val h = c.height
        g.color = Color(35, 35, 40)
        g.fillRect(0, 0, w, h)

        val starSize = (h - 4).coerceAtLeast(10)
        val starX = 4f
        val starY = (h - starSize) / 2f
        drawPtStar(g, starX + starSize / 2f, starY + starSize / 2f, starSize / 2f)

        val fontSize = (h * 0.55f).coerceIn(9f, 18f).toInt()
        g.font = Font("SansSerif", Font.BOLD, fontSize)
        val fm = g.fontMetrics
        val textX = starX + starSize + 6f
        val ty = h / 2f + (fm.ascent - fm.descent) / 2f
        g.color = Color.WHITE
        g.drawString(text, textX, ty)

        percent()?.let { pct ->
            val pctText = "$pct%"
            val pctW = fm.stringWidth(pctText)
            g.color = Color(255, 215, 0)
            g.drawString(pctText, w - pctW - 6f, ty)
        }
    }

    private fun paintTextBar(g: Graphics2D, c: JComponent, text: String) {
        val w = c.width
        val h = c.height
        g.color = Color(170, 25, 25)
        g.fillRect(0, 0, w, h)
        g.color = Color(220, 35, 35)
        g.fillRect(0, 0, w, h / 2)

        val fontSize = (h * 0.6f).coerceIn(9f, 18f).toInt()
        g.font = Font("SansSerif", Font.BOLD, fontSize)
        val fm = g.fontMetrics
        val tw = fm.stringWidth(text)
        val tx = ((w - tw) / 2f).coerceAtLeast(4f)
        val ty = h / 2f + (fm.ascent - fm.descent) / 2f

        g.color = Color(0, 0, 0, 120)
        g.drawString(text, tx + 1, ty + 1)
        g.color = Color.WHITE
        g.drawString(text, tx, ty)

        val starSize = (h - 4).coerceAtLeast(8)
        val sx = position * (w - starSize)
        val sy = (h - starSize) / 2f
        drawPtStar(g, sx + starSize / 2f, sy + starSize / 2f, starSize / 2f)
    }

    private fun paintFazOL(g: Graphics2D, c: JComponent) {
        val w = c.width
        val h = c.height
        g.color = Color(170, 25, 25)
        g.fillRect(0, 0, w, h)
        g.color = Color(220, 35, 35)
        g.fillRect(0, 0, w, h / 2)

        val fontSize = (h * 0.65f).coerceIn(10f, 22f).toInt()
        g.font = Font("SansSerif", Font.BOLD, fontSize)
        val fm = g.fontMetrics
        val text = "FAZ O L!"
        val tw = fm.stringWidth(text)
        val tx = ((w - tw) / 2f).coerceAtLeast(4f)
        val ty = h / 2f + (fm.ascent - fm.descent) / 2f
        g.color = Color(0, 0, 0, 120)
        g.drawString(text, tx + 1, ty + 1)
        g.color = Color.WHITE
        g.drawString(text, tx, ty)

        val lFontSize = (h * 0.85f).coerceIn(12f, 28f).toInt()
        g.font = Font("SansSerif", Font.BOLD, lFontSize)
        g.color = Color(255, 215, 0)
        g.drawString("L", 6f, ty)

        percent()?.let { pct ->
            g.font = Font("SansSerif", Font.BOLD, (h * 0.5f).coerceIn(8f, 16f).toInt())
            val pfm = g.fontMetrics
            val pctText = "$pct%"
            val pctW = pfm.stringWidth(pctText)
            g.color = Color.WHITE
            g.drawString(pctText, w - pctW - 6f, ty)
        }
    }

    private fun paintRainbow(g: Graphics2D, c: JComponent) {
        val w = c.width
        val h = c.height
        val hueOffset = (phase % 120L) / 120f
        for (x in 0 until w) {
            val hue = ((x.toFloat() / w) + hueOffset) % 1f
            g.color = Color.getHSBColor(hue, 0.9f, 0.95f)
            g.drawLine(x, 0, x, h)
        }

        val text = "LULA LÁ! "
        val fontSize = (h * 0.6f).coerceIn(9f, 16f).toInt()
        g.font = Font("SansSerif", Font.BOLD, fontSize)
        val fm = g.fontMetrics
        val unitWidth = fm.stringWidth(text).coerceAtLeast(1)
        val ty = h / 2f + (fm.ascent - fm.descent) / 2f
        val offset = -((phase * 2) % unitWidth).toInt()

        g.color = Color(0, 0, 0, 160)
        var x = offset
        while (x < w) {
            g.drawString(text, x.toFloat() + 1, ty + 1)
            x += unitWidth
        }
        g.color = Color.WHITE
        x = offset
        while (x < w) {
            g.drawString(text, x.toFloat(), ty)
            x += unitWidth
        }

        val size = (h - 4).coerceAtLeast(10)
        val sx = position * (w - size)
        val sy = (h - size) / 2f
        drawPtStar(g, sx + size / 2f, sy + size / 2f, size / 2f)
    }

    private fun paintMarquee(g: Graphics2D, c: JComponent, text: String) {
        val w = c.width
        val h = c.height
        g.color = Color(170, 25, 25)
        g.fillRect(0, 0, w, h)
        g.color = Color(220, 35, 35)
        g.fillRect(0, 0, w, h / 2)

        val fontSize = (h * 0.55f).coerceIn(9f, 16f).toInt()
        g.font = Font("SansSerif", Font.BOLD, fontSize)
        val fm = g.fontMetrics
        val unitWidth = fm.stringWidth(text).coerceAtLeast(1)
        val ty = h / 2f + (fm.ascent - fm.descent) / 2f
        val offset = -((phase * 3) % unitWidth).toInt()

        g.color = Color(0, 0, 0, 140)
        var x = offset
        while (x < w) {
            g.drawString(text, x.toFloat() + 1, ty + 1)
            x += unitWidth
        }
        g.color = Color.WHITE
        x = offset
        while (x < w) {
            g.drawString(text, x.toFloat(), ty)
            x += unitWidth
        }
    }

    private fun paintMaoL(g: Graphics2D, c: JComponent) {
        val w = c.width
        val h = c.height

        g.color = Color(170, 25, 25)
        g.fillRect(0, 0, w, h)
        g.color = Color(220, 35, 35)
        g.fillRect(0, 0, w, h / 2)

        val fontSize = (h * 0.6f).coerceIn(10f, 22f).toInt()
        g.font = Font("SansSerif", Font.BOLD, fontSize)
        val fm = g.fontMetrics
        val text = "FAZ O L!"
        val tw = fm.stringWidth(text)
        val tx = ((w - tw) / 2f).coerceAtLeast(4f)
        val ty = h / 2f + (fm.ascent - fm.descent) / 2f
        g.color = Color(0, 0, 0, 120)
        g.drawString(text, tx + 1, ty + 1)
        g.color = Color.WHITE
        g.drawString(text, tx, ty)

        val emojiSize = (h * 0.85f).coerceIn(12f, 28f).toInt()
        val emojiFont = pickEmojiFont(emojiSize)
        if (emojiFont != null) {
            g.font = emojiFont
            val efm = g.fontMetrics
            val emojiText = "👆"
            val emojiW = efm.stringWidth(emojiText)
            val ey = h / 2f + (efm.ascent - efm.descent) / 2f
            val saved = g.transform
            val tr = AffineTransform(saved)
            tr.translate((4 + emojiW).toDouble(), 0.0)
            tr.scale(-1.0, 1.0)
            g.transform = tr
            g.drawString(emojiText, 0f, ey)
            g.transform = saved
        } else {
            g.font = Font("SansSerif", Font.BOLD, emojiSize)
            g.color = Color(255, 215, 0)
            g.drawString("L", 6f, ty)
        }

        percent()?.let { pct ->
            g.font = Font("SansSerif", Font.BOLD, (h * 0.5f).coerceIn(8f, 16f).toInt())
            val pfm = g.fontMetrics
            val pctText = "$pct%"
            val pctW = pfm.stringWidth(pctText)
            g.color = Color.WHITE
            g.drawString(pctText, w - pctW - 6f, ty)
        }
    }

    private fun pickEmojiFont(size: Int): Font? {
        val available = GraphicsEnvironment.getLocalGraphicsEnvironment().availableFontFamilyNames.toSet()
        for (name in listOf("Segoe UI Emoji", "Apple Color Emoji", "Noto Color Emoji")) {
            if (name in available) {
                val font = Font(name, Font.PLAIN, size)
                if (font.canDisplay(0x1F446)) return font
            }
        }
        return null
    }

    private fun drawPtStar(g: Graphics2D, cx: Float, cy: Float, radius: Float) {
        g.color = Color(0, 0, 0, 90)
        g.fill(buildStar(cx + 1, cy + 1, radius, radius / 2f, 5))
        g.color = Color(220, 30, 30)
        g.fill(buildStar(cx, cy, radius, radius / 2f, 5))

        val fontSize = (radius * 0.85f).toInt().coerceAtLeast(7)
        g.font = Font("SansSerif", Font.BOLD, fontSize)
        val fm = g.fontMetrics
        val text = "PT"
        val tw = fm.stringWidth(text)
        val baseline = cy + (fm.ascent - fm.descent) / 2f
        g.color = Color(255, 215, 0)
        g.drawString(text, cx - tw / 2f, baseline)
    }

    private fun buildStar(cx: Float, cy: Float, rOut: Float, rIn: Float, points: Int): Shape {
        val path = Path2D.Float()
        val step = Math.PI / points
        var angle = -Math.PI / 2
        path.moveTo(cx + rOut * Math.cos(angle).toFloat(), cy + rOut * Math.sin(angle).toFloat())
        for (i in 1 until points * 2) {
            angle += step
            val r = if (i % 2 == 0) rOut else rIn
            path.lineTo(cx + r * Math.cos(angle).toFloat(), cy + r * Math.sin(angle).toFloat())
        }
        path.closePath()
        return path
    }
}
