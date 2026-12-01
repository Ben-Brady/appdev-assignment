package org.example.student.dotsboxgame

import uk.ac.bournemouth.ap.dotsandboxeslib.*
import uk.ac.bournemouth.ap.lib.matrix.Matrix
import uk.ac.bournemouth.ap.lib.matrix.SparseMatrix
import uk.ac.bournemouth.ap.lib.matrix.ArrayMatrix
import uk.ac.bournemouth.ap.lib.matrix.ArraySparseMatrix

class StudentDotsBoxGame(
        private val columns: Int,
        private val rows: Int,
        playerList: List<Player>
    ) : AbstractDotsAndBoxesGame() {
    override val players = playerList.toList()
    override val currentPlayer: Player get() = players[currentPlayerIndex]
    private var currentPlayerIndex: Int = 0

    override val boxes: Matrix<StudentBox> = ArrayMatrix(columns, rows) { x, y -> StudentBox(x, y) }
    override var lines: SparseMatrix<StudentLine> = ArraySparseMatrix(
        columns + 1, (rows * 2) + 1,
        validator={ x, y -> isValidLinePosition(x, y) },
    ) { x, y -> StudentLine(x, y) }


    override val isFinished: Boolean
        get() = boxes.all { it.owningPlayer !== null }


    override fun playComputerTurns() {
        var current = currentPlayer
        while (current is ComputerPlayer && ! isFinished) {
            current.makeMove(this)
            current = currentPlayer
        }
    }

    fun nextPlayerTurn() {
        currentPlayerIndex = (currentPlayerIndex + 1) % players.count()
    }

    fun getPlayerScores(): List<Pair<Player, Int>> {
        return players.map { player ->
            val score = boxes.count { it.owningPlayer == player }
            Pair(player, score)
        }
    }

    private fun isValidLinePosition(x: Int, y: Int): Boolean {
        val isHorizontal = y % 2 == 0

        val maxX = if (isHorizontal) columns - 1 else columns
        val maxY = rows * 2
        return (
            x in 0..maxX &&
            y in 0..maxY
        )
    }

    private fun endGame() {
        val scores = getPlayerScores()
        fireGameOver(scores)
    }

    /**
     * This is an inner class as it needs to refer to the game to be able to look up the correct
     * lines and boxes. Alternatively you can have a game property that does the same thing without
     * it being an inner class.
     */
    inner class StudentLine(lineX: Int, lineY: Int) : AbstractLine(lineX, lineY) {
        private val isHorizontal: Boolean = lineY % 2 == 1 // Event lines are horiztonal

        override var isDrawn: Boolean = false
            private set

        override val adjacentBoxes: Pair<StudentBox?, StudentBox?>
            get() {
                return if (isHorizontal) {
                    val rightBoxX = lineX
                    val rightBoxY = (lineY - 1) / 2
                    Pair (
                        boxes.nullableGet(rightBoxX, rightBoxY),
                        boxes.nullableGet(rightBoxX - 1, rightBoxY),
                    )
                } else {
                    val bottomBoxX = lineX
                    val bottomBoxY = lineY / 2
                    Pair(
                        boxes.nullableGet(bottomBoxX, bottomBoxY - 1),
                        boxes.nullableGet(bottomBoxX, bottomBoxY),
                    )
                }
            }

        override fun drawLine() {
            check(!isDrawn) { "Attempted to draw an already drawn line" }
            isDrawn = true
            var hasFinishedABox = false

            val neighboursBoxes = adjacentBoxes.toList().filterNotNull()
            for (box in neighboursBoxes) {
                if (box.isSurounded) {
                    box.owningPlayer = currentPlayer
                    hasFinishedABox = true
                }
            }

            val endOfTurn = !hasFinishedABox
            if (endOfTurn) nextPlayerTurn()

            playComputerTurns()
            if (isFinished) endGame()
            fireGameChange()
        }
    }


    inner class StudentBox(boxX: Int, boxY: Int) : AbstractBox(boxX, boxY) {
        override var owningPlayer: Player? = null

        val isSurounded
            get() = boundingLines.all { it.isDrawn }
        /**
         * This must be lazy or a getter, otherwise there is a chicken/egg problem with the boxes
         */
        override val boundingLines: Iterable<DotsAndBoxesGame.Line>
            get() = arrayOf(
                    lines[boxX, boxY * 2], // Top
                    lines[boxX, (boxY * 2) + 1], // Left
                    lines[boxX + 1, (boxY * 2) + 1], // Right
                    lines[boxX, (boxY * 2) + 2], // Bottom
                ).asIterable()
    }
}

fun <T> SparseMatrix<T>.nullableGet(x: Int, y: Int): T? {
    return if (isValid(x, y)) {
        this[x, y]
    } else {
        null
    }
}
