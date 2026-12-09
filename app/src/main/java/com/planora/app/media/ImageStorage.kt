package com.planora.app.media

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.util.UUID

/**
 * Gère les photos jointes aux tâches (ex. photo de l'énoncé d'un devoir).
 *
 * Sécurité et performance :
 * - la photo est copiée dans le dossier PRIVÉ de l'application (aucune autre application n'y a accès) ;
 * - seuls les fichiers image sont acceptés et leur taille est limitée ;
 * - l'image est réduite (1600 px max.) et recompressée en JPEG pour économiser l'espace ;
 * - tout le travail se fait sur [Dispatchers.IO] pour ne pas figer l'interface.
 */
class ImageStorage(private val context: Context) {

    private val imageDir: File get() = File(context.filesDir, "images").apply { mkdirs() }

    /**
     * Copie l'image désignée par [uri] dans le stockage privé.
     * @return le chemin du fichier créé, ou `null` si le fichier n'est pas une image valide.
     */
    suspend fun importImage(uri: Uri): String? = withContext(Dispatchers.IO) {
        val resolver = context.contentResolver
        val mime = resolver.getType(uri) ?: return@withContext null
        if (!mime.startsWith("image/")) return@withContext null

        // 1re lecture : seulement les dimensions, pour calculer le facteur de réduction.
        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        resolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, bounds) }
        if (bounds.outWidth <= 0 || bounds.outHeight <= 0) return@withContext null

        // 2e lecture : décodage réduit.
        val options = BitmapFactory.Options().apply {
            inSampleSize = sampleSizeFor(bounds.outWidth, bounds.outHeight, MAX_DIMENSION)
        }
        val bitmap = resolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, options) }
            ?: return@withContext null

        val file = File(imageDir, "task_${UUID.randomUUID()}.jpg")
        file.outputStream().use { bitmap.compress(Bitmap.CompressFormat.JPEG, JPEG_QUALITY, it) }
        bitmap.recycle()
        file.absolutePath
    }

    /** Charge une miniature de l'image (sur un fil d'arrière-plan). */
    suspend fun loadThumbnail(path: String, maxSize: Int = 800): Bitmap? = withContext(Dispatchers.IO) {
        val file = safeFile(path) ?: return@withContext null
        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        BitmapFactory.decodeFile(file.absolutePath, bounds)
        val options = BitmapFactory.Options().apply {
            inSampleSize = sampleSizeFor(bounds.outWidth, bounds.outHeight, maxSize)
        }
        BitmapFactory.decodeFile(file.absolutePath, options)
    }

    /** Supprime une image ; refuse tout chemin situé hors du dossier privé des images. */
    suspend fun delete(path: String) = withContext(Dispatchers.IO) {
        safeFile(path)?.delete()
        Unit
    }

    /**
     * Vérifie que [path] pointe bien dans le dossier des images de l'application
     * (protection contre la traversée de répertoires du type « ../../ »).
     */
    private fun safeFile(path: String): File? {
        val file = File(path).canonicalFile
        val root = imageDir.canonicalFile
        return if (file.parentFile == root && file.exists()) file else null
    }

    companion object {
        private const val MAX_DIMENSION = 1600
        private const val JPEG_QUALITY = 85

        /** Plus grande puissance de 2 qui garde l'image au-dessus de [maxSize] pixels (algorithme d'Android). */
        fun sampleSizeFor(width: Int, height: Int, maxSize: Int): Int {
            var sample = 1
            while (width / (sample * 2) >= maxSize || height / (sample * 2) >= maxSize) {
                sample *= 2
            }
            return sample
        }
    }
}
