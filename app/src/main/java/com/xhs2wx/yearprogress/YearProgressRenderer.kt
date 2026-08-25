package com.xhs2wx.yearprogress

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import android.graphics.Shader
import android.graphics.Typeface
import java.util.Calendar

/**
 * 用 Canvas 自绘"今年已经过去"进度图 —— 玻璃拟态(Glassmorphism)风格
 *
 * 设计要点:
 * - 卡片半透明(暗玻璃), 四周透明 → 桌面壁纸透出, 形成毛玻璃质感
 * - 白色文字 + 柔和阴影, 在任意壁纸上都清晰
 * - 顶部标题: "今年已经过去"
 * - 中间一行 12 个圆角方块 = 12 个月, 已过=亮白, 未来=白低透明, 当前月=绿色斜纹
 * - 下方大号百分比 + 副标题
 * - 卡片带白色半透明边框 + 对角高光, 模拟玻璃光泽
 */
object YearProgressRenderer {

    /**
     * 计算"年度进度"数据
     */
    fun computeYearProgress(cal: Calendar): YearData {
        val year = cal.get(Calendar.YEAR)
        val isLeap = isLeapYear(year)
        val totalDays = if (isLeap) 366 else 365

        val dayOfYear = cal.get(Calendar.DAY_OF_YEAR)
        val month = cal.get(Calendar.MONTH) + 1
        val dayOfMonth = cal.get(Calendar.DAY_OF_MONTH)
        val daysInMonth = daysInMonth(year, month)

        val monthFraction = dayOfMonth.toFloat() / daysInMonth
        val yearFraction = dayOfYear.toFloat() / totalDays
        val percent = (yearFraction * 100).toInt()

        val today = "${month}月${dayOfMonth}日"
        val daysLeft = totalDays - dayOfYear
        val subtitle = "$today · 今年已过 $dayOfYear 天 · 还剩 $daysLeft 天"

        return YearData(
            year = year,
            totalDays = totalDays,
            dayOfYear = dayOfYear,
            month = month,
            dayOfMonth = dayOfMonth,
            daysInMonth = daysInMonth,
            monthFraction = monthFraction,
            yearFraction = yearFraction,
            percent = percent,
            todayLabel = today,
            subtitle = subtitle
        )
    }

    /**
     * 在指定尺寸上渲染进度图为 Bitmap
     */
    fun render(
        width: Int,
        height: Int,
        data: YearData,
        isDark: Boolean = false
    ): Bitmap {
        val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)

        // ===== 玻璃拟态调色板(白色文字体系, 壁纸通吃) =====
        val glassFill = Color.argb(74, 16, 16, 20)        // 暗玻璃卡片填充
        val glassBorder = Color.argb(120, 255, 255, 255)  // 白色半透明边框
        val glassHighlight = Color.argb(40, 255, 255, 255)// 玻璃高光(从左上)
        val passedColor = Color.argb(242, 255, 255, 255)  // 已过月份 = 亮白
        val futureColor = Color.argb(48, 255, 255, 255)   // 未来月份 = 白低透明
        val stripeColor = Color.parseColor("#3DDC84")      // 当前月 = 鲜绿斜纹
        val titleColor = Color.parseColor("#FFFFFF")
        val textColor = Color.parseColor("#FFFFFF")
        val subTextColor = Color.argb(210, 255, 255, 255)
        val shadow = Color.argb(130, 0, 0, 0)             // 文字阴影(黑低透明)

        // ===== 玻璃卡片(占满画布, 圆角处透明透出壁纸) =====
        val corner = width * 0.075f
        val card = RectF(0f, 0f, width.toFloat(), height.toFloat())

        val fillPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = glassFill }
        canvas.drawRoundRect(card, corner, corner, fillPaint)

        // 对角高光渐变(左上亮点 → 透明), 模拟玻璃光泽
        val grad = LinearGradient(
            0f, 0f, width * 0.7f, height * 0.7f,
            glassHighlight, Color.argb(0, 255, 255, 255), Shader.TileMode.CLAMP
        )
        val hlPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { shader = grad }
        canvas.drawRoundRect(card, corner, corner, hlPaint)

        // 白色半透明细边框
        val borderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = glassBorder
            style = Paint.Style.STROKE
            strokeWidth = width * 0.004f
        }
        canvas.drawRoundRect(
            RectF(
                borderPaint.strokeWidth / 2, borderPaint.strokeWidth / 2,
                width - borderPaint.strokeWidth / 2, height - borderPaint.strokeWidth / 2
            ),
            corner, corner, borderPaint
        )

        // ===== 内容区域(加大留白, 排版更舒展) =====
        val padX = width * 0.085f
        val padTop = height * 0.12f
        val padBot = height * 0.10f
        val contentW = width - padX * 2

        // ========== 标题 ==========
        val titleSize = contentW * 0.058f
        val titlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = titleColor
            textSize = titleSize
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
            setShadowLayer(width * 0.006f, 0f, height * 0.004f, shadow)
        }
        val titleBaseline = padTop + titleSize
        canvas.drawText("今年已经过去", padX, titleBaseline, titlePaint)

        // ========== 12 个方块(单行) ==========
        val blockGap = contentW * 0.014f
        val blockW = (contentW - blockGap * 11) / 12f
        val blockH = blockW                    // 方形
        val blocksTop = titleBaseline + height * 0.075f   // 标题→方块间距加大,更透气
        val blockRadius = blockW * 0.22f

        val blockPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.FILL
        }
        for (i in 0 until 12) {
            val left = padX + i * (blockW + blockGap)
            val rect = RectF(left, blocksTop, left + blockW, blocksTop + blockH)
            blockPaint.color = if (i < data.month - 1) passedColor else futureColor
            canvas.drawRoundRect(rect, blockRadius, blockRadius, blockPaint)
        }

        // 在当月方块上叠加斜线纹理(整块 ///,标记当前月)
        val ci = data.month - 1
        val curLeft = padX + ci * (blockW + blockGap)
        val curRect = RectF(curLeft, blocksTop, curLeft + blockW, blocksTop + blockH)
        drawDiagonalStripes(canvas, curRect, 1f, stripeColor, blockRadius)

        val blocksBottom = blocksTop + blockH

        // ========== 副标题(贴底) ==========
        val subSize = contentW * 0.040f
        val subPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = subTextColor
            textSize = subSize
            typeface = Typeface.SANS_SERIF
            setShadowLayer(width * 0.004f, 0f, height * 0.003f, shadow)
        }
        val subBaselineY = height - padBot

        // ========== 百分比(自适应填满中段, 不挤不顶) ==========
        val gapSub = subSize * 0.7f                       // 副标题上方间距
        val percentBaselineY = subBaselineY - subSize - gapSub
        val safeTop = blocksBottom + height * 0.035f      // 方块下方安全留白
        val avail = percentBaselineY - safeTop
        val maxByWidth = contentW * 0.20f                 // 宽度约束(秀气)
        val maxByHeight = avail / 0.78f                   // 高度约束(字高约占 78%)
        val percentSize = (if (maxByWidth < maxByHeight) maxByWidth else maxByHeight)
            .coerceAtLeast(contentW * 0.10f)

        val percentPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = textColor
            textSize = percentSize
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
            setShadowLayer(width * 0.006f, 0f, height * 0.004f, shadow)
        }

        canvas.drawText("${data.percent}%", padX, percentBaselineY, percentPaint)
        canvas.drawText(data.subtitle, padX, subBaselineY, subPaint)

        return bitmap
    }

    /**
     * 在 rect 上画斜线纹理(用于当月方块)
     */
    private fun drawDiagonalStripes(
        canvas: Canvas,
        rect: RectF,
        passedRatio: Float,
        stripeColor: Int,
        cornerRadius: Float
    ) {
        val ratio = passedRatio.coerceIn(0f, 1f)
        if (ratio <= 0f) return
        val passedW = rect.width() * ratio
        if (passedW <= 0f) return

        val clipPath = Path().apply {
            addRoundRect(
                RectF(rect.left, rect.top, rect.left + passedW, rect.bottom),
                cornerRadius, cornerRadius,
                Path.Direction.CW
            )
        }
        canvas.save()
        canvas.clipPath(clipPath)

        val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = stripeColor
            strokeWidth = rect.height() * 0.20f
            style = Paint.Style.STROKE
        }
        val spacing = rect.height() * 0.34f
        val diag = rect.height() + rect.width()
        var x = -diag
        while (x < diag) {
            canvas.drawLine(
                rect.left + x, rect.bottom,
                rect.left + x + rect.height(), rect.top,
                paint
            )
            x += spacing
        }
        canvas.restore()
    }

    // ---- 工具 ----
    private fun isLeapYear(year: Int): Boolean =
        (year % 4 == 0 && year % 100 != 0) || (year % 400 == 0)

    private fun daysInMonth(year: Int, month: Int): Int = when (month) {
        1, 3, 5, 7, 8, 10, 12 -> 31
        4, 6, 9, 11 -> 30
        2 -> if (isLeapYear(year)) 29 else 28
        else -> 30
    }

    data class YearData(
        val year: Int,
        val totalDays: Int,
        val dayOfYear: Int,
        val month: Int,
        val dayOfMonth: Int,
        val daysInMonth: Int,
        val monthFraction: Float,
        val yearFraction: Float,
        val percent: Int,
        val todayLabel: String,
        val subtitle: String
    )
}
