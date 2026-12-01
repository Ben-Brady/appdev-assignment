package uk.ac.bournemouth.ap.dotsandboxes

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.util.AttributeSet
import android.util.Log
import android.view.MotionEvent
import android.view.View
import org.example.student.dotsboxgame.HardComputerPlayer
import org.example.student.dotsboxgame.ImpossibleComputerPlayer
import org.example.student.dotsboxgame.SimpleHumanPlayer
import org.example.student.dotsboxgame.StudentDotsBoxGame
import kotlin.math.pow
import kotlin.math.sqrt


typealias Game = StudentDotsBoxGame
typealias Line = StudentDotsBoxGame.StudentLine
typealias Box = StudentDotsBoxGame.StudentBox


class DotsBoxView: View {
    constructor(context: Context?) : super(context)
    constructor(context: Context?, attrs: AttributeSet?) : super(context, attrs)
    constructor(context: Context?, attrs: AttributeSet?, defStyleAttr: Int) :
            super(context, attrs, defStyleAttr)

    private val players = listOf(SimpleHumanPlayer(), ImpossibleComputerPlayer())
    var columns = 5
    var rows = 5
    var game = StudentDotsBoxGame(columns, rows, players)

    init {
        game.addOnGameChangeListener { invalidate() }
        game.addOnGameOverListener { it, players ->
            invalidate()
        }
    }

    private val margin = 8f
    private val gridSize
        get() = minOf(
            (width - margin) / columns,
            (height - margin) / rows
        )
    private val boxSize
        get() = (gridSize - (margin * 0.5)).toFloat()

    private val unclaimedBoxPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.GRAY
    }
    private val playerAPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.RED
    }
    private val playerBPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.BLUE
    }
    private val undrawnLinePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.DKGRAY
    }
    private val drawnLinePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.BLACK
    }

    override fun onTouchEvent(event: MotionEvent): Boolean {
        val (line, distance) = getClosestLineDistance(event.x, event.y)
        if (line.isDrawn) return true

        val lineRadius = gridSize / 2
        if (distance < lineRadius) {
            line.drawLine()
        }
        return true

    }

    private fun getClosestLineDistance(x: Float, y: Float): Pair<Line, Float> {
        val position = Pair(x, y)
        return game.lines
            .map { Pair(it, distance(position, it.getMidpoint())) }
            .minByOrNull { it -> it.second }!!
    }

    override fun onDraw(canvas: Canvas) {
        for (box in game.boxes) {
            renderBox(canvas, box)
        }

        for (line in game.lines) {
            renderLine(canvas, line)
        }
    }

    private fun Line.getStart(): Pair<Float, Float> {
        val x = (gridSize * lineX + (margin * 0.5)).toFloat()
        val y = if (isHorizontal()) {
            (gridSize * (lineY / 2)) + margin
        } else {
            (gridSize * ((lineY - 1) / 2)) + margin
        }
        return Pair(x, y)
    }

    private fun Line.getEnd(): Pair<Float, Float> {
        val (startX, startY) = getStart()
        return if (isHorizontal())
            Pair(startX + boxSize, startY)
        else
            Pair(startX, startY + boxSize)
    }

    private fun Line.getMidpoint(): Pair<Float, Float> {
        val (startX, startY) = getStart()
        val (endX, endY) = getEnd()

        return Pair(
            (startX + endX) / 2,
            (startY + endY) / 2,
        )
    }

    private fun Line.isHorizontal(): Boolean {
        return lineY % 2 == 0
    }

    private fun renderBox(canvas: Canvas, box: Box) {
        val paint = when (box.owningPlayer) {
            game.players[0] -> playerAPaint
            game.players[1] -> playerBPaint
            else -> unclaimedBoxPaint
        }
        val x = (gridSize * box.boxX) + margin
        val y = (gridSize * box.boxY) + margin
        canvas.drawRect(
            x, y, x + boxSize, y + boxSize,
            paint
        )
    }

    private fun renderLine(canvas: Canvas, line: Line) {
        val paint = if (line.isDrawn) drawnLinePaint else undrawnLinePaint
        paint.strokeWidth = margin * 2

        val (startX, startY) = line.getStart()
        val (endX, endY) = line.getEnd()
        canvas.drawLine(
            startX, startY,
            endX, endY,
            paint
        )
    }
}

fun distance(a: Pair<Float, Float>, b: Pair<Float, Float>): Float {
    return sqrt(
        (a.first - b.first).pow(2) +
        (a.second - b.second).pow(2)
    )
}
