package org.example.student.dotsboxgame

import uk.ac.bournemouth.ap.dotsandboxeslib.ComputerPlayer
import uk.ac.bournemouth.ap.dotsandboxeslib.DotsAndBoxesGame



class HardComputerPlayer : ComputerPlayer {
    override fun makeMove(game: DotsAndBoxesGame) {
        val boxes = game.boxes.shuffled() // To stop the bot being predictable

        // Boxes we can claim this turn
        val claimableBoxes = boxes.filter { box -> box.uncheckedLines().count() == 1 }

        // Boxes we can add too without letting the opponent claim it
        val singleLineBoxes = boxes.filter { box -> box.uncheckedLines().count() == 3 }


        val chosenLine = if (claimableBoxes.isNotEmpty()) {
            claimableBoxes.random().uncheckedLines().first()
        } else if (singleLineBoxes.isNotEmpty()) {
            singleLineBoxes.random().bestLineOnBox()
        } else {
            // If we can't
            val availableLines = game.lines.filter { !it.isDrawn }
            availableLines.shuffled().first()
        }

        check(!chosenLine.isDrawn) {
            "Cannot draw an already drawn line at ${chosenLine.lineX}, ${chosenLine.lineY}"
        }
        chosenLine.drawLine()
    }

    private fun Box.bestLineOnBox(): DotsAndBoxesGame.Line {
        check(owningPlayer == null) { "Cannot find best line on a finished box, owned by player $owningPlayer" }
        return uncheckedLines().minByOrNull { line ->
            val otherBox = line.adjacentBoxes.toList().first { it !== this }
            if (otherBox == null) {
                0
            } else {
                when (otherBox.uncheckedLines().count()) {
                    3 -> 3 // Claim two boxes in one move
                    2 -> 1 // Means opponent can claim this box next move
                    1 -> 2 // Fills the box without giving the opponent an opportunity
                    else -> 0 // Failsafe
                }
            }
        }!!

    }
    private fun Box.uncheckedLines(): List<DotsAndBoxesGame.Line> {
        return boundingLines.filter {line -> !line.isDrawn }

    }
}