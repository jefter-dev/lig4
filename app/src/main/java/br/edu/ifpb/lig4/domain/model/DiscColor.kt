package br.edu.ifpb.lig4.domain.model

enum class DiscColor {
    RED,
    BLUE;

    fun opponent(): DiscColor = if (this == RED) BLUE else RED
}
