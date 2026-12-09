package br.edu.ifpb.lig4.domain.board

import br.edu.ifpb.lig4.domain.model.Disc
import br.edu.ifpb.lig4.domain.model.DiscColor
import br.edu.ifpb.lig4.domain.model.Position
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class AlignmentDetectorTest {

    private val detector = AlignmentDetector()

    @Test
    fun `identifies horizontal, vertical, and both diagonal wins`() {
        val horizontalBoard = Board()
        horizontalBoard.dropDisc(0, Disc(DiscColor.RED))
        horizontalBoard.dropDisc(1, Disc(DiscColor.RED))
        horizontalBoard.dropDisc(2, Disc(DiscColor.RED))
        val hLast = horizontalBoard.dropDisc(3, Disc(DiscColor.RED))
        assertEquals(
            listOf(Position(5, 0), Position(5, 1), Position(5, 2), Position(5, 3)),
            detector.findWinningLine(horizontalBoard, hLast)
        )

        val verticalBoard = Board()
        repeat(3) { verticalBoard.dropDisc(4, Disc(DiscColor.BLUE)) }
        val vLast = verticalBoard.dropDisc(4, Disc(DiscColor.BLUE))
        assertEquals(4, detector.findWinningLine(verticalBoard, vLast)?.size)

        // Secondary diagonal (/): (5,0), (4,1), (3,2), (2,3)
        val ascBoard = Board()
        ascBoard.dropDisc(0, Disc(DiscColor.RED))
        ascBoard.dropDisc(1, Disc(DiscColor.BLUE))
        ascBoard.dropDisc(1, Disc(DiscColor.RED))
        repeat(2) { ascBoard.dropDisc(2, Disc(DiscColor.BLUE)) }
        ascBoard.dropDisc(2, Disc(DiscColor.RED))
        repeat(3) { ascBoard.dropDisc(3, Disc(DiscColor.BLUE)) }
        val ascLast = ascBoard.dropDisc(3, Disc(DiscColor.RED))
        assertEquals(4, detector.findWinningLine(ascBoard, ascLast)?.size)

        // Main diagonal (\): (2,0), (3,1), (4,2), (5,3)
        val descBoard = Board()
        repeat(3) { descBoard.dropDisc(0, Disc(DiscColor.RED)) }
        descBoard.dropDisc(0, Disc(DiscColor.BLUE))
        repeat(2) { descBoard.dropDisc(1, Disc(DiscColor.RED)) }
        descBoard.dropDisc(1, Disc(DiscColor.BLUE))
        descBoard.dropDisc(2, Disc(DiscColor.RED))
        descBoard.dropDisc(2, Disc(DiscColor.BLUE))
        val descLast = descBoard.dropDisc(3, Disc(DiscColor.BLUE))
        assertEquals(4, detector.findWinningLine(descBoard, descLast)?.size)
    }

    @Test
    fun `returns every aligned position when connecting 5 discs`() {
        val board = Board()
        board.dropDisc(1, Disc(DiscColor.RED))
        board.dropDisc(2, Disc(DiscColor.RED))
        board.dropDisc(4, Disc(DiscColor.RED))
        board.dropDisc(5, Disc(DiscColor.RED))
        val bridgeMove = board.dropDisc(3, Disc(DiscColor.RED))

        assertEquals(5, detector.findWinningLine(board, bridgeMove)?.size)
    }

    @Test
    fun `returns null for three aligned discs, mixed colors, or an empty origin`() {
        val board = Board()
        board.dropDisc(0, Disc(DiscColor.RED))
        board.dropDisc(1, Disc(DiscColor.RED))
        val third = board.dropDisc(2, Disc(DiscColor.RED))
        assertNull(detector.findWinningLine(board, third))

        val blocked = board.dropDisc(3, Disc(DiscColor.BLUE))
        assertNull(detector.findWinningLine(board, blocked))

        assertNull(detector.findWinningLine(board, Position(0, 6)))
    }
}
