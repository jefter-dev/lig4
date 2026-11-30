package br.edu.ifpb.lig4.domain.player

import br.edu.ifpb.lig4.domain.model.DiscColor

class HumanPlayer(
    name: String = "Você"
) : Player(name = name, color = DiscColor.RED)
