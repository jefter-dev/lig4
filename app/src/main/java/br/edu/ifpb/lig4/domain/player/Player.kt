package br.edu.ifpb.lig4.domain.player

import br.edu.ifpb.lig4.domain.model.Disc
import br.edu.ifpb.lig4.domain.model.DiscColor

abstract class Player(
    val name: String,
    val color: DiscColor,
    private val initialDiscs: Int = INITIAL_DISCS
) {
    var remainingDiscs: Int = initialDiscs
        private set

    fun hasDiscs(): Boolean = remainingDiscs > 0

    fun consumeDisc(): Disc {
        check(remainingDiscs > 0) { "O jogador $name não tem mais fichas disponíveis." }
        remainingDiscs--
        return Disc(color)
    }

    fun resetDiscs() {
        remainingDiscs = initialDiscs
    }

    companion object {
        const val INITIAL_DISCS = 21
    }
}
