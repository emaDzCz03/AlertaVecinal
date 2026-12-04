package com.example.alertavecinal.domain.repository

// Prepara la foto antes de subirla (lectura y compresión). La implementación usa Android y vive en data.
interface MediaRepository {
    suspend fun compressedJpeg(source: String): Result<ByteArray>
}
