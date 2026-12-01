package org.example.student.dotsboxgame

import uk.ac.bournemouth.ap.dotsandboxeslib.ComputerPlayer
import uk.ac.bournemouth.ap.dotsandboxeslib.DotsAndBoxesGame

class SimpleComputerPlayer : ComputerPlayer {
    override fun makeMove(game: DotsAndBoxesGame) {
        val unclaimedLines = game.lines.filter { !it.isDrawn }
        val chosenLine = unclaimedLines.random()
        chosenLine.drawLine()
    }
}