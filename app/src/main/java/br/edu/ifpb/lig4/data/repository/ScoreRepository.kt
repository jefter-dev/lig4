package br.edu.ifpb.lig4.data.repository

import br.edu.ifpb.lig4.domain.model.ScoreBoard

interface ScoreRepository {
    fun load(): ScoreBoard
    fun save(scoreBoard: ScoreBoard)
    fun clear()
}
