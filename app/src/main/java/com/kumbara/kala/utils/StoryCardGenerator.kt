package com.kumbara.kala.utils

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Shader
import android.graphics.Typeface
import com.kumbara.kala.models.Artisan
import com.kumbara.kala.models.Product

/**
 * StoryCardGenerator creates a beautiful shareable image card entirely
 * using Android's Canvas drawing API.
 *
 * WHY not use an XML layout and convert it to a bitmap?
 * We could inflate an XML view and call view.drawToBitmap() —
 * but that approach requires the view to be attached and measured,
 * which is complex and error-prone. Drawing directly on Canvas gives
 * us pixel-perfect control and works reliably in all situations.
 *
 * The card is drawn in layers (like Photoshop layers), bottom to top:
 * Layer 1: White background
 * Layer 2: Header bar (terracotta)
 * Layer 3: Product image (centered, cropped to fit)
 * Layer 4: Semi-transparent overlay on image (for readability)
 * Layer 5: Product name over image
 * Layer 6: Decorative divider
 * Layer 7: Benefit bullet points
 * Layer 8: Footer bar with artisan name and brand
 */
object StoryCardGenerator {

    /*
     * Card dimensions in pixels.
     * WHY 1080 wide? This is a standard social media square size —
     * looks sharp on WhatsApp and Instagram without being too large.
     * We'll scale it down to display on screen but share the full resolution.
     *
     * We calculate HEIGHT dynamically based on content so benefit
     * lists of different lengths don't get cut off.
     */
    private const val CARD_WIDTH = 1080
    private const val HEADER_HEIGHT = 130
    private const val IMAGE_HEIGHT = 420
    private const val FOOTER_HEIGHT = 120
    private const val PADDING = 60f
    private const val BENEFIT_ROW_HEIGHT = 70f

    /**
     * Generates the story card Bitmap.
     *
     * @param context   Android context — needed to decode drawable resources
     * @param product   The product whose data fills the card
     * @param artisan   The artisan who made this product
     * @return          A Bitmap object containing the finished card image
     */
    fun generate(context: Context, product: Product, artisan: Artisan): Bitmap {

        // ── Step 1: Calculate total card height based on benefit count ──

        /*
         * The card height changes based on how many benefits this product has.
         * We take up to 5 benefits to keep the card readable.
         * More than 5 benefits would make the text too small.
         */
        val benefitsToShow = product.allBenefits.take(5)
        val benefitsBlockHeight = (benefitsToShow.size * BENEFIT_ROW_HEIGHT + 100).toInt()

        // Total height = header + image + benefits section + footer + padding
        val cardHeight = HEADER_HEIGHT + IMAGE_HEIGHT + benefitsBlockHeight +
                FOOTER_HEIGHT + (PADDING * 2).toInt()

        // ── Step 2: Create the blank Bitmap ──

        /*
         * Bitmap.createBitmap() allocates a grid of pixels in memory.
         * ARGB_8888 = each pixel uses 4 bytes (Alpha, Red, Green, Blue).
         * This gives us full color depth — 16 million colors.
         * Lower quality like RGB_565 uses less memory but looks worse on gradients.
         */
        val bitmap = Bitmap.createBitmap(CARD_WIDTH, cardHeight, Bitmap.Config.ARGB_8888)

        // ── Step 3: Create a Canvas attached to our Bitmap ──

        /*
         * Canvas wraps the Bitmap. Every draw call on the Canvas
         * modifies pixels in the Bitmap.
         * Think of Canvas as a ruler and brush that draws INTO the bitmap.
         */
        val canvas = Canvas(bitmap)

        // ── Step 4: Draw all layers ──

        drawBackground(canvas, cardHeight)
        drawHeader(canvas)

        // Track where the next section should start (Y coordinate)
        var currentY = HEADER_HEIGHT.toFloat()

        currentY = drawProductImage(context, canvas, product, currentY)
        currentY = drawProductNameOverImage(canvas, product, currentY)
        currentY = drawDecorativeDivider(canvas, currentY)
        currentY = drawBenefits(canvas, benefitsToShow, currentY)
        drawFooter(canvas, artisan, cardHeight)

        return bitmap
    }

    // ─────────────────────────────────────────
    // DRAWING FUNCTIONS — one per card section
    // ─────────────────────────────────────────

    /**
     * Layer 1: Fills the entire card with a warm cream background.
     * This is always the first draw call — it's the base layer.
     */
    private fun drawBackground(canvas: Canvas, cardHeight: Int) {
        /*
         * Paint is the "ink settings" object.
         * style = FILL means the rectangle is filled (not just outlined).
         * We create a new Paint object for each logical section
         * to keep settings isolated and clear.
         */
        val paint = Paint().apply {
            color = Color.parseColor("#FDF5E6") // surface_cream
            style = Paint.Style.FILL
        }

        /*
         * drawRect(left, top, right, bottom, paint)
         * We draw a rectangle covering the ENTIRE canvas.
         * This effectively "fills" the background color.
         */
        canvas.drawRect(0f, 0f, CARD_WIDTH.toFloat(), cardHeight.toFloat(), paint)
    }

    /**
     * Layer 2: Draws the terracotta header bar at the top.
     * Contains the app name and tagline.
     */
    private fun drawHeader(canvas: Canvas) {

        // Draw the filled header rectangle
        val bgPaint = Paint().apply {
            color = Color.parseColor("#8B4513") // clay_primary
            style = Paint.Style.FILL
        }
        canvas.drawRect(0f, 0f, CARD_WIDTH.toFloat(), HEADER_HEIGHT.toFloat(), bgPaint)

        // Draw the app name text
        val titlePaint = Paint().apply {
            color = Color.parseColor("#FDF5E6")
            textSize = 52f
            typeface = Typeface.SERIF           // serif font — traditional feel
            isFakeBoldText = true
            isAntiAlias = true                  // smooth text edges — always set this!
            textAlign = Paint.Align.CENTER      // center horizontally
        }

        /*
         * drawText(text, x, y, paint)
         * x = CARD_WIDTH / 2f because textAlign = CENTER (text centers on x)
         * y = 80f (roughly center of the 130px header)
         *
         * WHY y=80? Paint draws text with y as the BASELINE (bottom of letters),
         * not the top. So we pick a y that centers the text visually.
         * For a 52px font in a 130px bar: (130 + 52) / 2 ≈ 91. Adjusted to 80
         * to leave room for the subtitle below.
         */
        canvas.drawText("🏺 Kumbara-Kala", CARD_WIDTH / 2f, 80f, titlePaint)

        // Tagline below the title
        val subPaint = Paint().apply {
            color = Color.parseColor("#E8A87C")
            textSize = 28f
            typeface = Typeface.DEFAULT
            isAntiAlias = true
            textAlign = Paint.Align.CENTER
            letterSpacing = 0.1f
        }
        canvas.drawText(
            "KARNATAKA'S LIVING CLAY TRADITION",
            CARD_WIDTH / 2f, 115f, subPaint
        )
    }

    /**
     * Layer 3: Draws the product image.
     * Scales and crops the image to fill the image area.
     *
     * @return The Y coordinate immediately after the image area ends
     */
    private fun drawProductImage(
        context: Context,
        canvas: Canvas,
        product: Product,
        startY: Float
    ): Float {

        val imageEndY = startY + IMAGE_HEIGHT

        // First fill the image area with a warm background color
        // (shown if image fails to load or is transparent)
        val bgPaint = Paint().apply {
            color = Color.parseColor("#E8D5B7")
            style = Paint.Style.FILL
        }
        canvas.drawRect(0f, startY, CARD_WIDTH.toFloat(), imageEndY, bgPaint)

        /*
         * Decode the product's drawable resource into a Bitmap.
         *
         * BitmapFactory.decodeResource() reads a drawable resource ID
         * and converts it to a Bitmap object we can draw with.
         *
         * context.resources — needed to locate the drawable file
         * product.imageResId — the R.drawable.xxx integer ID
         *
         * The result can be null if the resource doesn't exist —
         * we handle that with ?: return to skip drawing if null.
         */
        val productBitmap = BitmapFactory.decodeResource(
            context.resources,
            product.imageResId
        ) ?: return imageEndY // Safe: if image not found, skip to end of image area

        /*
         * Scale the bitmap to fill our image area while maintaining aspect ratio.
         * Bitmap.createScaledBitmap(source, newWidth, newHeight, filter)
         * filter=true means use bilinear filtering for smooth scaling
         * (avoids pixelation when scaling up).
         */
        val scaledBitmap = Bitmap.createScaledBitmap(
            productBitmap,
            CARD_WIDTH,
            IMAGE_HEIGHT,
            true
        )

        // Draw the scaled image starting at startY
        canvas.drawBitmap(scaledBitmap, 0f, startY, null)

        /*
         * Draw a gradient overlay on the bottom half of the image.
         * This darkens the image bottom so product name text is readable.
         *
         * LinearGradient creates a gradient shader:
         * - from y=(startY + IMAGE_HEIGHT/2) = middle of image (transparent)
         * - to y=(imageEndY) = bottom of image (semi-dark)
         * Colors: transparent → dark brown with 70% opacity
         */
        val gradientPaint = Paint().apply {
            shader = LinearGradient(
                0f, startY + IMAGE_HEIGHT * 0.5f,  // gradient start point
                0f, imageEndY,                      // gradient end point
                intArrayOf(
                    Color.TRANSPARENT,
                    Color.parseColor("#B32C1810")    // B3 = 70% opacity
                ),
                null,
                Shader.TileMode.CLAMP
            )
        }
        canvas.drawRect(0f, startY, CARD_WIDTH.toFloat(), imageEndY, gradientPaint)

        return imageEndY
    }

    /**
     * Layer 4: Draws the product name and price over the image gradient.
     * The gradient from Layer 3 ensures this text is always readable.
     *
     * @return Y coordinate after the image + text area
     */
    private fun drawProductNameOverImage(
        canvas: Canvas,
        product: Product,
        imageEndY: Float
    ): Float {

        // Product name — large white serif text
        val namePaint = Paint().apply {
            color = Color.WHITE
            textSize = 68f
            typeface = Typeface.SERIF
            isFakeBoldText = true
            isAntiAlias = true
            textAlign = Paint.Align.CENTER
            /*
             * setShadowLayer adds a text shadow for extra readability.
             * Parameters: radius, dx offset, dy offset, shadow color
             */
            setShadowLayer(8f, 2f, 2f, Color.parseColor("#99000000"))
        }

        // Draw name slightly above image bottom (imageEndY - 90)
        canvas.drawText(product.name, CARD_WIDTH / 2f, imageEndY - 90f, namePaint)

        // Price in golden color below name
        val pricePaint = Paint().apply {
            color = Color.parseColor("#F5C06A")
            textSize = 44f
            typeface = Typeface.DEFAULT_BOLD
            isAntiAlias = true
            textAlign = Paint.Align.CENTER
        }
        canvas.drawText(product.displayPrice, CARD_WIDTH / 2f, imageEndY - 35f, pricePaint)

        return imageEndY
    }

    /**
     * Layer 5: Draws a traditional ornamental divider between image and benefits.
     * Creates the visual rhythm of the card — separates sections elegantly.
     *
     * @return Y coordinate after the divider
     */
    private fun drawDecorativeDivider(canvas: Canvas, startY: Float): Float {

        val dividerY = startY + 50f

        // Horizontal line — left side
        val linePaint = Paint().apply {
            color = Color.parseColor("#D4873A") // clay_accent
            strokeWidth = 3f
            isAntiAlias = true
        }
        canvas.drawLine(PADDING, dividerY, CARD_WIDTH / 2f - 60f, dividerY, linePaint)

        // Horizontal line — right side
        canvas.drawLine(CARD_WIDTH / 2f + 60f, dividerY, CARD_WIDTH - PADDING, dividerY, linePaint)

        // Center ornament diamond ❖
        val ornamentPaint = Paint().apply {
            color = Color.parseColor("#8B4513")
            textSize = 48f
            isAntiAlias = true
            textAlign = Paint.Align.CENTER
        }
        canvas.drawText("❖", CARD_WIDTH / 2f, dividerY + 18f, ornamentPaint)

        return dividerY + 50f
    }

    /**
     * Layer 6: Draws the benefit bullet points.
     * Each benefit gets a colored dot, indented text, and spacing.
     *
     * @param benefits  The list of benefit strings to draw
     * @return Y coordinate after the last benefit row
     */
    private fun drawBenefits(
        canvas: Canvas,
        benefits: List<String>,
        startY: Float
    ): Float {

        var currentY = startY + 30f

        /*
         * Paint for the bullet dot circle.
         * style = FILL fills the circle solid (not just outline).
         */
        val dotPaint = Paint().apply {
            color = Color.parseColor("#8B4513")
            style = Paint.Style.FILL
            isAntiAlias = true
        }

        // Paint for the benefit text
        val textPaint = Paint().apply {
            color = Color.parseColor("#2C1810")
            textSize = 40f
            typeface = Typeface.DEFAULT
            isAntiAlias = true
        }

        benefits.forEachIndexed { index, benefit ->

            val rowCenterY = currentY + BENEFIT_ROW_HEIGHT / 2

            /*
             * Draw a filled circle as the bullet point.
             * drawCircle(centerX, centerY, radius, paint)
             * PADDING + 20f = 20px inside the left padding
             */
            canvas.drawCircle(PADDING + 20f, rowCenterY, 12f, dotPaint)

            /*
             * Draw the benefit text.
             * x = PADDING + 60f (indented past the dot + gap)
             * y = rowCenterY + 14f (baseline adjustment — centers text vertically)
             *
             * WHY +14? Paint draws at the text baseline (bottom of letters).
             * Half of 40px font ≈ 20px. We add 14 to visually center it
             * within the 70px row. This is calibrated by eye.
             */
            canvas.drawText(benefit, PADDING + 60f, rowCenterY + 14f, textPaint)

            // Light separator line between benefits (except after last item)
            if (index < benefits.size - 1) {
                val separatorPaint = Paint().apply {
                    color = Color.parseColor("#F5C06A")
                    strokeWidth = 1.5f
                    alpha = 128 // 50% opacity
                }
                canvas.drawLine(
                    PADDING,
                    currentY + BENEFIT_ROW_HEIGHT,
                    CARD_WIDTH - PADDING,
                    currentY + BENEFIT_ROW_HEIGHT,
                    separatorPaint
                )
            }

            currentY += BENEFIT_ROW_HEIGHT
        }

        return currentY
    }

    /**
     * Layer 7: Draws the footer bar — artisan name, phone, brand name.
     * This is the most important marketing element of the card.
     * The artisan's contact details appear here so potential buyers
     * know exactly who to call.
     */
    private fun drawFooter(canvas: Canvas, artisan: Artisan, cardHeight: Int) {

        val footerTop = cardHeight - FOOTER_HEIGHT.toFloat()

        // Footer background — darkest terracotta
        val bgPaint = Paint().apply {
            color = Color.parseColor("#5C2E0A")
            style = Paint.Style.FILL
        }
        canvas.drawRect(0f, footerTop, CARD_WIDTH.toFloat(), cardHeight.toFloat(), bgPaint)

        // Thin gold accent line at the top of the footer
        val accentLinePaint = Paint().apply {
            color = Color.parseColor("#D4873A")
            strokeWidth = 4f
        }
        canvas.drawLine(0f, footerTop, CARD_WIDTH.toFloat(), footerTop, accentLinePaint)

        // Artisan name — left side, white bold
        val namePaint = Paint().apply {
            color = Color.parseColor("#FDF5E6")
            textSize = 40f
            typeface = Typeface.DEFAULT_BOLD
            isAntiAlias = true
        }
        canvas.drawText(artisan.name, PADDING, footerTop + 52f, namePaint)

        // Artisan phone number — below name, amber color
        val phonePaint = Paint().apply {
            color = Color.parseColor("#E8A87C")
            textSize = 32f
            isAntiAlias = true
        }
        canvas.drawText(artisan.phoneNumber, PADDING, footerTop + 92f, phonePaint)

        // Brand name — right side, right-aligned
        val brandPaint = Paint().apply {
            color = Color.parseColor("#E8A87C")
            textSize = 30f
            isAntiAlias = true
            textAlign = Paint.Align.RIGHT // right-aligned
        }
        canvas.drawText("Kumbara-Kala", CARD_WIDTH - PADDING, footerTop + 52f, brandPaint)
        canvas.drawText("State Pride", CARD_WIDTH - PADDING, footerTop + 92f, brandPaint)
    }
}