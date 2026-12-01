package uk.ac.bournemouth.ap.dotsandboxes

import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import org.example.student.dotsboxgame.HardComputerPlayer
import org.example.student.dotsboxgame.SimpleComputerPlayer
import org.example.student.dotsboxgame.SimpleHumanPlayer
import org.example.student.dotsboxgame.StudentDotsBoxGame


class PlayGameActivity : AppCompatActivity() {
    enum class GameType {
        PASS_AND_PLAY,
        EASY_AI,
        HARD_AI,
    }

    companion object {
        const val COLUMNS_MESSAGE = "uk.ac.bournemouth.ap.dotsandboxes.COLUMN"
        const val ROWS_MESSAGE = "uk.ac.bournemouth.ap.dotsandboxes.ROWS"
        const val GAME_TYPE_MESSAGE = "uk.ac.bournemouth.ap.dotsandboxes.GAME_TYPE"
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_play_game)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

//        val gameType = intent.getSerializableExtra(GAME_TYPE_MESSAGE, GameType::class.java) ?: GameType.PASS_AND_PLAY
//        val columns = intent.getIntExtra(COLUMNS_MESSAGE, 5)
//        val rows = intent.getIntExtra(ROWS_MESSAGE, 5)

//        val gameView = findViewById<DotsBoxView>(R.id.gameView)
//
//        val players = when (gameType) {
//            GameType.EASY_AI -> listOf(SimpleComputerPlayer(), SimpleComputerPlayer())
//            GameType.HARD_AI -> listOf(SimpleHumanPlayer(), HardComputerPlayer())
//            GameType.PASS_AND_PLAY -> listOf(SimpleHumanPlayer(), SimpleHumanPlayer())
//        }

//        val game = StudentDotsBoxGame(columns, rows, players)
//        gameView.game = game
//        gameView.columns = columns
//        gameView.rows = columns
//        game.addOnGameChangeListener {
//        }
//        game.addOnGameOverListener {
//        }
//        gameView.invalidate()
    }
}