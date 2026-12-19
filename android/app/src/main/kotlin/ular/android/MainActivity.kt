package ular.android

import android.app.Activity
import android.app.AlertDialog
import android.os.Bundle
import android.view.Gravity
import android.view.View
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.EditText
import android.widget.GridLayout
import android.widget.Spinner
import android.widget.TextView
import ular.common.Board
import ular.engine.GameEngine

/**
 * APK Ular Tangga versi Kotlin, TANPA SERVER: satu HP dipakai bergantian
 * (hot-seat) oleh 2-4 pemain. Ada papan, dadu, dan chat lokal yang
 * ditampilkan bersama. Mesin game berasal dari src/main/kotlin/ular/engine.
 */
class MainActivity : Activity() {

    private lateinit var spCount: Spinner
    private lateinit var nameInputs: List<EditText>
    private lateinit var panelSetup: View
    private lateinit var panelGame: View
    private lateinit var tvTurn: TextView
    private lateinit var boardGrid: GridLayout
    private lateinit var tvChat: TextView
    private lateinit var etChat: EditText
    private lateinit var btnRoll: Button

    private val boardCells = arrayOfNulls<TextView>(101)
    private val engine = GameEngine(Board())

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)
        bindViews()
        setupSpinner()
        buildBoard()

        findViewById<Button>(R.id.btnStart).setOnClickListener { startGame() }
        findViewById<Button>(R.id.btnSend).setOnClickListener { sendChat() }
        btnRoll.setOnClickListener { roll() }
        findViewById<Button>(R.id.btnQuit).setOnClickListener { finishAffinity() }
    }

    private fun bindViews() {
        spCount = findViewById(R.id.spCount)
        panelSetup = findViewById(R.id.panelSetup)
        panelGame = findViewById(R.id.panelGame)
        tvTurn = findViewById(R.id.tvTurn)
        boardGrid = findViewById(R.id.boardGrid)
        tvChat = findViewById(R.id.tvChat)
        etChat = findViewById(R.id.etChat)
        btnRoll = findViewById(R.id.btnRoll)
        nameInputs = listOf(
            findViewById(R.id.etName1),
            findViewById(R.id.etName2),
            findViewById(R.id.etName3),
            findViewById(R.id.etName4)
        )
    }

    private fun setupSpinner() {
        val items = listOf("2 pemain", "3 pemain", "4 pemain")
        val adapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, items)
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        spCount.adapter = adapter
        spCount.setSelection(2)
        spCount.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>?, view: View?, position: Int, id: Long) {
                toggleNameFields(position + 2)
            }
            override fun onNothingSelected(parent: AdapterView<*>?) = Unit
        }
        toggleNameFields(4)
    }

    private fun toggleNameFields(count: Int) {
        nameInputs.forEachIndexed { i, field ->
            field.visibility = if (i < count) View.VISIBLE else View.GONE
        }
    }

    private fun startGame() {
        val count = spCount.selectedItemPosition + 2
        val names = nameInputs.take(count).mapIndexed { i, field ->
            field.text.toString().trim().ifBlank { "Pemain ${i + 1}" }
        }
        engine.setup(names)
        panelSetup.visibility = View.GONE
        panelGame.visibility = View.VISIBLE
        renderAll()
        appendLine("[sistem] Permainan dimulai: ${names.joinToString(", ")}")
        updateBanner()
    }

    private fun buildBoard() {
        boardGrid.removeAllViews()
        for (r in 0 until 10) {
            val low = (9 - r) * 10 + 1
            val high = (9 - r) * 10 + 10
            for (c in 0 until 10) {
                val num = if (r % 2 == 0) high - c else low + c
                val tv = TextView(this)
                tv.gravity = Gravity.CENTER
                tv.textSize = 9f
                tv.setPadding(2, dip(4), 2, 4)
                tv.setBackgroundColor(when {
                    engine.board.hasSnake(num) -> 0xFFFFCDD2.toInt()
                    engine.board.hasLadder(num) -> 0xFFC8E6C9.toInt()
                    else -> 0xFFFFFFFF.toInt()
                })
                val lp = GridLayout.LayoutParams()
                lp.columnSpec = GridLayout.spec(c, 1f)
                lp.rowSpec = GridLayout.spec(r, 1f)
                lp.width = 0
                lp.height = dip(30)
                tv.layoutParams = lp
                tv.text = num.toString()
                boardGrid.addView(tv)
                boardCells[num] = tv
            }
        }
    }

    private fun dip(v: Int): Int = (v * resources.displayMetrics.density).toInt()

    private fun renderAll() {
        renderBoard()
        renderChat()
    }

    private fun renderBoard() {
        for (num in 1..100) {
            val b = StringBuilder(num.toString())
            if (engine.board.hasLadder(num)) b.append("T")
            if (engine.board.hasSnake(num)) b.append("U")
            engine.players.forEachIndexed { i, p -> if (p.position == num) b.append(i + 1) }
            boardCells[num]?.text = b.toString()
        }
    }

    private fun renderChat() {
        val sb = StringBuilder()
        engine.chatLog.forEach { sb.append("${it.time} [${it.author}]: ${it.text}\n") }
        tvChat.text = sb.toString()
    }

    private fun appendLine(line: String) {
        tvChat.append(line + "\n")
    }

    private fun updateBanner() {
        btnRoll.isEnabled = !engine.isOver
        tvTurn.text = if (engine.isOver) {
            "Pemenang: ${engine.players[engine.winnerIndex].name}!"
        } else {
            "Giliran: ${engine.current().name}   (dadu terakhir: ${engine.lastDice})"
        }
    }

    private fun roll() {
        if (engine.isOver) return
        val events = engine.roll()
        events.forEach { appendLine("• ${it.message}") }
        renderBoard()
        updateBanner()
        if (engine.isOver) {
            val winner = engine.players[engine.winnerIndex]
            AlertDialog.Builder(this)
                .setTitle("Pemenang!")
                .setMessage("${winner.name} mencapai kotak 100 dan menang!")
                .setCancelable(false)
                .setPositiveButton("OK") { dialog, _ -> dialog.dismiss() }
                .show()
        }
    }

    private fun sendChat() {
        val text = etChat.text.toString().trim()
        if (text.isEmpty()) return
        engine.sendChat(engine.current().name, text)
        etChat.setText("")
        renderChat()
    }
}
