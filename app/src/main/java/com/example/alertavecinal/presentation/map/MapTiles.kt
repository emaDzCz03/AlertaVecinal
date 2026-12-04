package com.example.alertavecinal.presentation.map

import org.osmdroid.tileprovider.tilesource.XYTileSource

object MapTiles {
    // Estilo "streets" de MapTiler, con teselas basadas en OpenStreetMap
    fun create(apiKey: String): XYTileSource =
        object : XYTileSource(
            "MapTilerStreets",
            0, 20, 256, ".png",
            arrayOf("https://api.maptiler.com/maps/streets-v2/"),
            "© MapTiler © OpenStreetMap contributors"
        ) {
            override fun getTileURLString(pMapTileIndex: Long): String =
                "${super.getTileURLString(pMapTileIndex)}?key=$apiKey"
        }
}