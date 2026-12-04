package com.example.alertavecinal.presentation.map

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.drawable.BitmapDrawable
import android.graphics.drawable.Drawable
import com.example.alertavecinal.domain.model.Category
import com.example.alertavecinal.domain.model.IncidentStatus

// Iconos de marcador: el color indica el estado y la letra indica la categoría.
// Se generan una vez por combinación y se reutilizan en el mapa.
object IncidentMarkerIcons {

    private const val SIZE_PX = 72
    private val cache = HashMap<Pair<IncidentStatus, Category>, Drawable>()

    fun get(context: Context, status: IncidentStatus, category: Category): Drawable =
        cache.getOrPut(status to category) { create(context, status, category) }

    private fun create(context: Context, status: IncidentStatus, category: Category): Drawable {
        val bitmap = Bitmap.createBitmap(SIZE_PX, SIZE_PX, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        val radius = SIZE_PX / 2f

        val fill = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = colorFor(status)
            style = Paint.Style.FILL
        }
        val border = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.WHITE
            style = Paint.Style.STROKE
            strokeWidth = 6f
        }
        val letter = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.WHITE
            textSize = 36f
            textAlign = Paint.Align.CENTER
            isFakeBoldText = true
        }

        canvas.drawCircle(radius, radius, radius - 4f, fill)
        canvas.drawCircle(radius, radius, radius - 4f, border)
        val baseline = radius - (letter.descent() + letter.ascent()) / 2f
        canvas.drawText(letterFor(category), radius, baseline, letter)

        return BitmapDrawable(context.resources, bitmap)
    }

    private fun colorFor(status: IncidentStatus): Int = when (status) {
        IncidentStatus.PENDIENTE -> Color.parseColor("#E53935")
        IncidentStatus.EN_REVISION -> Color.parseColor("#FB8C00")
        IncidentStatus.RESUELTO -> Color.parseColor("#43A047")
    }

    private fun letterFor(category: Category): String = when (category) {
        Category.BACHE -> "B"
        Category.ALUMBRADO -> "L"
        Category.BASURA -> "S"
        Category.INSEGURIDAD -> "I"
        Category.FUGA_AGUA -> "F"
        Category.OTRO -> "O"
    }
}
