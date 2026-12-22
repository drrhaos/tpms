package com.tpms.app.ui.settings

import android.graphics.Bitmap
import android.graphics.Color
import io.nayuki.qrcodegen.QrCode

/** QR code of the compatibility report link, to be scanned with a phone when the head unit has no browser. */
object CompatibilityQrCode {

    /** White border in modules around the code; scanners need 4. */
    const val QUIET_ZONE = 4

    /**
     * Dark modules of [text] with the quiet zone, `[y][x]`. Low error correction keeps the code as
     * sparse as possible (the encoder raises it when that costs no extra size); a screen does not get
     * dirty like a printed code.
     */
    fun modules(text: String): Array<BooleanArray> {
        val qr = QrCode.encodeText(text, QrCode.Ecc.LOW)
        val size = qr.size + 2 * QUIET_ZONE
        return Array(size) { y ->
            BooleanArray(size) { x -> qr.getModule(x - QUIET_ZONE, y - QUIET_ZONE) }
        }
    }

    /**
     * One pixel per module, black on white whatever the theme (scanners expect dark on light).
     * Scale it up with nearest-neighbour filtering so the module edges stay sharp.
     */
    fun bitmap(text: String): Bitmap {
        val modules = modules(text)
        val size = modules.size
        val pixels = IntArray(size * size) { i -> if (modules[i / size][i % size]) Color.BLACK else Color.WHITE }
        return Bitmap.createBitmap(pixels, size, size, Bitmap.Config.ARGB_8888)
    }
}
