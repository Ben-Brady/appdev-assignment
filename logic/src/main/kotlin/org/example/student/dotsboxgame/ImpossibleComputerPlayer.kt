package org.example.student.dotsboxgame

import uk.ac.bournemouth.ap.dotsandboxeslib.ComputerPlayer
import uk.ac.bournemouth.ap.dotsandboxeslib.DotsAndBoxesGame

typealias Box = DotsAndBoxesGame.Box
typealias Line = DotsAndBoxesGame.Line

class ImpossibleComputerPlayer : ComputerPlayer {
    val evaluatedLines: MutableMap<Line, Float> = HashMap()

    override fun makeMove(game: DotsAndBoxesGame) {
        val lines = game.lines.filter { line -> !line.isDrawn }.shuffled() // To stop the bot being predictable
        evaluatedLines.clear()
        val chosenLine = lines.maxBy { line -> evaulate(line) }
        check(!chosenLine.isDrawn) {
            "Cannot draw an already drawn line at ${chosenLine.lineX}, ${chosenLine.lineY}"
        }
        chosenLine.drawLine()
    }

    private fun Box.uncheckedLines(): List<Line> {
        return boundingLines.filter {line -> !line.isDrawn }
    }

    private fun evaulate(line: Line, depth: Int = 0, checkedLines: MutableSet<Line>? = null): Float {
        val existingScore = evaluatedLines[line]
        if (existingScore != null) return existingScore
        println("EVALUATION", "Evaluating ${line.lineX}, ${line.lineX}")


        val alreadyCheckedLines = checkedLines ?: HashSet()
        alreadyCheckedLines.add(line)
        if (depth > 5) return 0f

        var score = 0f
        val neighbourBoxes = line.adjacentBoxes.toList().filterNotNull()

        for (box in neighbourBoxes) {
            if (box.uncheckedLines().count() == 1) {
                score += 1f
            } else if (box.uncheckedLines().count() == 2) {
                score += -1f
            } else if (box.uncheckedLines().count() == 3) {
                score += 0.5f
            } else {
                score += 0.25f
            }
            val otherLines = box.uncheckedLines().filter { !alreadyCheckedLines.contains(it) }
            score += otherLines.map { evaulate(it, depth + 1) }.sum()
        }

        evaluatedLines[line] = score
        return score
    }
}
