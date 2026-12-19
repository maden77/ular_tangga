package ular.android

import android.app.Activity
import android.app.AlertDialog
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.view.Gravity
import android.view.View
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.Spinner
import android.widget.TextView
import ular.android.view.BoardView
import ular.android.view.DiceView
import ular.engine.GameEngine

/**
 * APK Ular Tangga versi Kotlin, TANPA SERVER: satu HP dipakai bergantian
 * (hot-seat) oleh 2-4 pemain. Tampilan kartun mengikuti papan fisik:
 * papan 10x10 berwarna, ular & tangga digambar di kanvas, token pemain
 * berwarna, dan dadu bergambar pip. Mesin game berasal dari
 * src/main/kotlin/ular/engine (berbagi dengan versi console).
 */
class MainActivity : Activity() {

    private lateinit var spCount: Spinner
    private lateinit var nameInputs: List<EditText>
    private lateinit var panelSetup: View
    private lateinit var panelGame: View
    private lateinit var tvTurn: TextView
    private lateinit var boardView: BoardView
    private lateinit var diceView: DiceView
    private lateinit var legendContainer: LinearLayout
    private lateinit var tvChat: TextView
    private lateinit var etChat: EditText
    private lateinit var btnRoll: Button

    private val engine = GameEngine()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)
        bindViews()
        boardView.engine = engine
        setupSpinner()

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
        boardView = findViewById(R.id.boardView)
        diceView = findViewById(R.id.diceView)
        legendContainer = findViewById(R.id.legendContainer)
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
        diceView.value = 0
        renderChat()
        buildLegend()
        boardView.invalidate()
        appendLine("[sistem] Permainan dimulai: ${names.joinToString(", ")}")
        updateBanner()
    }

    private fun roll() {
        if (engine.isOver) return
        val events = engine.roll()
        events.forEach { appendLine("• ${it.message}") }
        diceView.value = engine.lastDice
        boardView.invalidate()
        buildLegend()
        updateBanner()
        if (engine.isOver) {
            val winner = engine.players[engine.winnerIndex]
            AlertDialog.Builder(this)
                .setTitle(R.string.winner_title)
                .setMessage(getString(R.string.winner_message, winner.name))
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

    private fun renderChat() {
        val sb = StringBuilder()
        engine.chatLog.forEach { sb.append("${it.time} [${it.author}]: ${it.text}\n") }
        tvChat.text = sb.toString()
    }

    private fun appendLine(line: String) {
        tvChat.append(line + "\n")
    }

    private fun buildLegend() {
        legendContainer.removeAllViews()
        val dm = resources.displayMetrics.density
        engine.players.forEachIndexed { i, p ->
            val color = BoardView.PLAYER_COLORS[i % BoardView.PLAYER_COLORS.size]
            val chip = LinearLayout(this).apply {
                orientation = LinearLayout.HORIZONTAL
                background = getDrawable(R.drawable.bg_chip)
                val padH = (10 * dm).toInt()
                val padV = (6 * dm).toInt()
                setPadding(padH, padV, padH, padV)
                val lp = LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.WRAP_CONTENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
                )
                lp.marginEnd = (8 * dm).toInt()
                layoutParams = lp
            }

            val dot = View(this)
            val oval = GradientDrawable().apply {
                shape = GradientDrawable.OVAL
                setColor(color)
            }
            dot.background = oval
            val dotSize = (14 * dm).toInt()
            val dotLp = LinearLayout.LayoutParams(dotSize, dotSize)
            dotLp.gravity = Gravity.CENTER_VERTICAL
            dotLp.marginEnd = (6 * dm).toInt()
            dot.layoutParams = dotLp

            val label = TextView(this).apply {
                text = "${i + 1}. ${p.name} · kotak ${p.position}"
                textSize = 12f
                setTextColor(0xFF33261A.toInt())
            }

            chip.addView(dot)
            chip.addView(label)
            legendContainer.addView(chip)
        }
    }

    private fun updateBanner() {
        btnRoll.isEnabled = !engine.isOver
        if (engine.isOver) {
            val winner = engine.players[engine.winnerIndex]
            tvTurn.text = "Pemenang: ${winner.name}!"
            tvTurn.setTextColor(
                BoardView.PLAYER_COLORS[engine.winnerIndex % BoardView.PLAYER_COLORS.size]
            )
        } else {
            val p = engine.current()
            val color = BoardView.PLAYER_COLORS[engine.turn % BoardView.PLAYER_COLORS.size]
            tvTurn.text = "Giliran: ${p.name}   ·   dadu ${engine.lastDice}"
            tvTurn.setTextColor(color)
        }
    }
}
