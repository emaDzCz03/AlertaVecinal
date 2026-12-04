package com.example.alertavecinal.domain.repository

// Indica si hay conexión a internet. La implementación con Android vive en data.
interface ConnectivityChecker {
    fun isOnline(): Boolean
}
