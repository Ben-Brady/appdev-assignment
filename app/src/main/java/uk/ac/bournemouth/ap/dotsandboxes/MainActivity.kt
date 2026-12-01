package uk.ac.bournemouth.ap.dotsandboxes

import android.content.Intent
import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.EditText
import android.widget.Switch
import android.widget.ToggleButton
import org.example.student.dotsboxgame.SimpleComputerPlayer
import org.example.student.dotsboxgame.SimpleHumanPlayer
import org.example.student.dotsboxgame.StudentDotsBoxGame

class MainActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)
        val players = listOf(
            SimpleHumanPlayer(),
            SimpleComputerPlayer(),
        )
        val game = StudentDotsBoxGame(8, 8, players)
    }

    fun startGame(view: View) {
        Log.d("START", "Starting game")
        val getNumberFromTextId = {
            it: Int -> findViewById<EditText>(it).text.toString().toInt()
        }
        val getBooleanFromEntry = {
            it: Int -> findViewById<EditText>(it).text.toString().toInt()
        }

        val columns = getNumberFromTextId(R.id.columnsNumber)
        val rows = getNumberFromTextId(R.id.rowsNumber)
        val gameType = findViewById<Switch>(R.id.gameTypeSwitch).isChecked

        val intent = Intent(this, PlayGameActivity::class.java).apply {
            putExtra(PlayGameActivity.COLUMNS_MESSAGE, columns)
            putExtra(PlayGameActivity.ROWS_MESSAGE, rows)
            putExtra(PlayGameActivity.GAME_TYPE_MESSAGE, PlayGameActivity.GameType.EASY_AI)
        }
        startActivity(intent)
    }
}
