package com.prishainfotec.mandir.data.model

data class GodItem(
    val name: String,
    val image: Int,
    val banner: Int
)

data class FlowerParticle(
    val id: Int,
    val startX: Float,
    val size: Float,
    val duration: Int
)