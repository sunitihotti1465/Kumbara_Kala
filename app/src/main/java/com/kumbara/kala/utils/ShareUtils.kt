package com.kumbara.kala.utils

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.net.Uri
import androidx.core.content.FileProvider
import java.io.File
import java.io.FileOutputStream
import java.io.IOException

/**
 * ShareUtils handles saving a Bitmap to the app's cache folder
 * and building the correct Share Intent for WhatsApp.
 *
 * WHY an object (singleton)?
 * These are stateless utility functions — they don't need to hold
 * any data between calls. A singleton object is the cleanest
 * Kotlin pattern for a utility class with no instance state.
 */
object ShareUtils {

    /*
     * The subdirectory name inside cacheDir where we save images.
     * Must match the 'path' attribute in file_paths.xml exactly.
     *
     * file_paths.xml says: path="shared_images/"
     * We save to:          cacheDir/shared_images/
     * These must match — otherwise FileProvider throws
     * IllegalArgumentException: "Failed to find configured root"
     */
    private const val IMAGES_FOLDER = "shared_images"

    /*
     * The filename for the saved card.
     * We use a fixed name so repeated generations overwrite
     * the previous file rather than filling the cache with
     * dozens of story_card_1.png, story_card_2.png etc.
     */
    private const val CARD_FILENAME = "story_card.png"

    /**
     * Saves a Bitmap to the app's cache directory as a PNG file.
     *
     * WHY cache directory and not external storage?
     * 1. No permission needed (we own this folder)
     * 2. Android cleans it automatically when storage is low
     * 3. FileProvider can serve files from here (configured in file_paths.xml)
     * 4. Private to our app — other apps can't browse it
     *
     * @param context  Android context — needed to get cacheDir path
     * @param bitmap   The Bitmap to save
     * @return         The saved File object, or null if saving failed
     */
    fun saveBitmapToCache(context: Context, bitmap: Bitmap): File? {

        return try {

            /*
             * Step 1: Get/create the shared_images subfolder inside cacheDir.
             *
             * context.cacheDir returns the app's private cache directory.
             * On a real device: /data/data/com.kumbara.kala/cache/
             *
             * File(cacheDir, IMAGES_FOLDER) creates a File object representing
             * the path: /data/data/com.kumbara.kala/cache/shared_images/
             * Note: this does NOT create the folder yet — just a File reference.
             */
            val imagesFolder = File(context.cacheDir, IMAGES_FOLDER)

            /*
             * mkdirs() creates the folder AND any missing parent folders.
             * WHY mkdirs() not mkdir()? mkdir() only creates ONE folder.
             * If cacheDir itself doesn't exist for some reason,
             * mkdirs() handles creating the full chain.
             *
             * If the folder already exists, mkdirs() returns false
             * (not an error — it just means "already there").
             */
            imagesFolder.mkdirs()

            /*
             * Step 2: Create a File reference for the image file.
             * File(folder, filename) = folder/filename
             * = /data/data/com.kumbara.kala/cache/shared_images/story_card.png
             */
            val imageFile = File(imagesFolder, CARD_FILENAME)

            /*
             * Step 3: Write the Bitmap to the file using FileOutputStream.
             *
             * FileOutputStream opens the file for writing.
             * If the file exists, it's overwritten.
             * If it doesn't exist, it's created.
             *
             * We use Kotlin's 'use' function which automatically closes
             * the stream when the block finishes — even if an exception
             * is thrown. This prevents resource leaks.
             * (Equivalent to Java's try-with-resources)
             */
            FileOutputStream(imageFile).use { outputStream ->

                /*
                 * Bitmap.compress() encodes the Bitmap as an image file.
                 *
                 * Parameters:
                 * format = PNG — lossless format, preserves all colors perfectly
                 *   WHY PNG over JPEG? Our card has text with sharp edges.
                 *   JPEG compression creates visible artifacts ("blurring")
                 *   around text. PNG keeps text crisp.
                 *   Trade-off: PNG files are larger (typically 300KB-1MB
                 *   for a 1080px card vs ~150KB JPEG). Acceptable for sharing.
                 *
                 * quality = 100 — PNG ignores quality (it's lossless),
                 *   but 100 is the conventional value to pass.
                 *
                 * stream = outputStream — where to write the bytes
                 */
                bitmap.compress(Bitmap.CompressFormat.PNG, 100, outputStream)

                /*
                 * flush() forces any buffered bytes to be written to disk
                 * immediately. Without this, the last few bytes might
                 * stay in the buffer and the file on disk would be incomplete
                 * (corrupted image) if the buffer isn't full yet.
                 */
                outputStream.flush()
            }

            // Return the file reference on success
            imageFile

        } catch (e: IOException) {
            /*
             * IOException can happen if:
             * - Device storage is completely full
             * - App loses permission to its own cache (very rare)
             * - SD card was removed mid-write
             *
             * We return null and let the caller handle the failure.
             * Never crash the app over a sharing failure — it's not critical.
             */
            e.printStackTrace()
            null
        }
    }

    /**
     * Builds a Content URI from a File using FileProvider.
     *
     * This is the core security transformation:
     * File path:    /data/data/com.kumbara.kala/cache/shared_images/story_card.png
     * Content URI:  content://com.kumbara.kala.fileprovider/shared_images/story_card.png
     *
     * The content URI is safe to share with other apps because:
     * 1. It doesn't reveal the real filesystem path
     * 2. Access is controlled by Android's permission system
     * 3. We can grant/revoke access per-app, per-URI
     *
     * @param context   Android context
     * @param imageFile The file to get a URI for
     * @return          A content:// URI, or null if conversion failed
     */
    private fun getContentUri(context: Context, imageFile: File): Uri? {
        return try {
            /*
             * FileProvider.getUriForFile() performs the path→URI conversion.
             *
             * Parameters:
             * context — needed internally
             * authority — MUST exactly match android:authorities in Manifest.
             *   We use "${context.packageName}.fileprovider" which evaluates
             *   to "com.kumbara.kala.fileprovider" at runtime.
             *   This is safer than hardcoding the string — if the package
             *   name ever changes, this stays correct automatically.
             * file — the File object to convert
             *
             * Throws IllegalArgumentException if the file's path isn't
             * within any of the paths declared in file_paths.xml.
             * That's why file_paths.xml must exactly match where we save.
             */
            FileProvider.getUriForFile(
                context,
                "${context.packageName}.fileprovider",
                imageFile
            )
        } catch (e: IllegalArgumentException) {
            e.printStackTrace()
            null
        }
    }

    /**
     * Shares the story card image directly to WhatsApp.
     *
     * This function:
     * 1. Converts the file to a content URI
     * 2. Builds an ACTION_SEND intent with the image
     * 3. Grants WhatsApp temporary read permission
     * 4. Launches WhatsApp directly (bypassing the chooser)
     * 5. Falls back to the generic chooser if WhatsApp isn't installed
     *
     * @param context    The Activity context (needed to startActivity)
     * @param imageFile  The saved PNG file to share
     * @param productName  Used as the text caption in WhatsApp
     * @return           true if sharing launched, false if it failed
     */
    fun shareToWhatsApp(context: Context, imageFile: File, productName: String): Boolean {

        // Step 1: Get the content URI for our saved file
        val contentUri = getContentUri(context, imageFile) ?: run {
            // URI conversion failed — can't share
            return false
        }

        // Step 2: Build the share Intent
        val shareIntent = Intent(Intent.ACTION_SEND).apply {
            type = "image/png"
            putExtra(Intent.EXTRA_STREAM, contentUri)
            putExtra(
                Intent.EXTRA_TEXT,
                "🏺 $productName\n\nHandcrafted with love by Karnataka's traditional potters.\n\n" +
                        "Discover more at Kumbara-Kala — Reviving Clay, Reconnecting Roots."
            )

            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)

            `package` = "com.whatsapp"
        }

        return try {
            /*
             * startActivity() hands the Intent to Android's Activity Manager.
             * Android finds WhatsApp, verifies our URI permission grant,
             * and opens WhatsApp's share screen with the image pre-loaded.
             */
            context.startActivity(shareIntent)
            true

        } catch (e: ActivityNotFoundException) {
                /*
             * WhatsApp is not installed. We have two options:
             * A) Show an error message and do nothing
             * B) Fall back to the generic share chooser (better UX)
             *
             * We choose B — launch the system chooser so the user
             * can still share the card via any other app.
             */
            shareViaChooser(context, contentUri, productName)
        }
    }

        private fun shareViaChooser(context: Context, contentUri: Uri, productName: String): Boolean {

            val chooserIntent = Intent(Intent.ACTION_SEND).apply {
                type = "image/png"
                putExtra(Intent.EXTRA_STREAM, contentUri)
                putExtra(
                    Intent.EXTRA_TEXT,
                    "🏺 $productName — from Kumbara-Kala"
                )
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            // No setPackage() here — any app can be chosen
            }

            return try {
            /*
             * Intent.createChooser() wraps our intent in a chooser dialog.
             * The second parameter is the title shown at the top
             * of the chooser sheet: "Share via"
             *
             * WHY use createChooser() instead of direct startActivity?
             * Without it, Android picks ONE app silently if only
             * one match exists. createChooser() always shows the sheet,
             * even if only one app matches — giving users full control.
             */
                context.startActivity(
                    Intent.createChooser(chooserIntent, "Share Story Card via")
                )
                true
            } catch (e: ActivityNotFoundException) {
            // No app on the device can handle image sharing at all
            // (extremely rare — basically only happens on bare AOSP builds)
                    false
            }
        }

            /**
            * Convenience function combining saveBitmapToCache() + shareToWhatsApp().
            *
            * ProductDetailActivity calls THIS single function — it doesn't
            * need to know about the intermediate steps.
            * This is the "Facade" pattern: one clean entry point that
            * hides the multi-step internal process.
            *
            * @param context      Activity context
            * @param bitmap       The generated story card Bitmap
            * @param productName  Used in the WhatsApp caption text
            * @return             ShareResult enum indicating what happened
            */
            fun saveAndShare(context: Context, bitmap: Bitmap, productName: String): ShareResult {

            // Step 1: Save bitmap to cache
                val imageFile = saveBitmapToCache(context, bitmap)
                ?: return ShareResult.SAVE_FAILED

                // Step 2: Share the saved file to WhatsApp
                val shared = shareToWhatsApp(context, imageFile, productName)

                return if (shared) ShareResult.SUCCESS else ShareResult.SHARE_FAILED
            }
}

            /**
            * ShareResult is a sealed class of possible outcomes.
            *
            * WHY not just return Boolean?
            * A Boolean can only tell you "it worked" or "it didn't".
            * A sealed class tells you WHY it failed — which lets the UI
            * show a specific, helpful error message to the user.
            *
            * Sealed class = a closed hierarchy. All subclasses are
            * defined here in the same file. The compiler knows every
            * possible case, so 'when(result)' doesn't need an 'else' branch.
            */
sealed class ShareResult {
            /** Card was saved and sharing launched successfully */
    object SUCCESS : ShareResult()

            /** Bitmap could not be written to cache (storage full?) */
    object SAVE_FAILED : ShareResult()

            /** File saved but neither WhatsApp nor any other app could open it */
    object SHARE_FAILED : ShareResult()
}