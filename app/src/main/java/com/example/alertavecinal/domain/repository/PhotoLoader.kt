package com.example.alertavecinal.domain.repository

// Descarga los bytes de una foto ya subida. La implementación con HTTP vive en data.
interface PhotoLoader {
    suspend fun download(url: String): Result<ByteArray>
}
