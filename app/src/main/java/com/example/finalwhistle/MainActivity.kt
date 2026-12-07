package com.example.finalwhistle

import android.animation.Animator
import android.animation.AnimatorListenerAdapter
import android.animation.AnimatorSet
import android.animation.ValueAnimator
import android.animation.ValueAnimator.AnimatorUpdateListener
import android.app.Activity
import android.app.AlertDialog
import android.content.Intent
import android.content.res.ColorStateList
import android.graphics.Color
import android.os.Bundle
import android.view.MenuItem
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import android.widget.Toolbar
import java.util.Arrays
import java.util.Random

class MainActivity : Activity() {
    private val random = Random()
    private val outcomes = arrayOfNulls<String>(5)
    private var attempts = 0
    private var goals = 0
    private var player = "Player"
    private var message = "Choose where to shoot!"
    private var busy = false
    private var animation: AnimatorSet? = null
    private var score: TextView? = null
    private var status: TextView? = null
    private var history: TextView? = null
    private var best: TextView? = null
    private var name: EditText? = null
    private var pitch: PitchView? = null
    private val shots: Array<Button?> = arrayOfNulls<Button>(3)
    private var results: Button? = null
    fun dp(n: Float): Int {
        return (n * getResources().getDisplayMetrics().density + .5f).toInt()
    }

    public override fun onCreate(state: Bundle?) {
        super.onCreate(state)
        if (state != null) {
            attempts = state.getInt("attempts")
            goals = state.getInt("goals")
            player = state.getString("player", "Player")
            message = state.getString("message", message)
            val saved = state.getStringArray("outcomes")
            if (saved != null) System.arraycopy(saved, 0, outcomes, 0, 5)
        }
        val root = LinearLayout(this)
        root.orientation = LinearLayout.VERTICAL
        root.setBackgroundColor(BG)
        val bar = Toolbar(this)
        bar.setTitle("Final Whistle")
        bar.setTitleTextColor(Color.WHITE)
        bar.getMenu().add("Help").setShowAsAction(MenuItem.SHOW_AS_ACTION_ALWAYS)
        bar.getMenu().add("Restart")
        bar.setOnMenuItemClickListener(Toolbar.OnMenuItemClickListener { item: MenuItem? ->
            if (item!!.getTitle() == "Help") AlertDialog.Builder(this).setTitle("How to play")
                .setMessage("Enter your name and choose a direction. Score at least 3 of 5 penalties to win. The keeper chooses a random direction.")
                .setPositiveButton("OK", null).show() else restart()
            true
        })
        root.addView(bar, LinearLayout.LayoutParams(-1, dp(56f)))
        val scroll = ScrollView(this)
        root.addView(scroll, LinearLayout.LayoutParams(-1, 0, 1f))
        val content = LinearLayout(this)
        content.setOrientation(LinearLayout.VERTICAL)
        content.setPadding(dp(16f), dp(8f), dp(16f), dp(20f))
        scroll.addView(content)
        content.addView(text("PENALTY SHOOTOUT", 24))
        name = EditText(this)
        name!!.setSingleLine(true)
        name!!.setHint("Enter player name")
        name!!.setTextColor(Color.WHITE)
        name!!.setHintTextColor(-0x4a3640)
        name!!.setText(if (state == null) "" else state.getString("draft", ""))
        content.addView(name)
        score = text("", 22)
        content.addView(score)
        best = text("", 14)
        content.addView(best)
        pitch = PitchView(this)
        pitch!!.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO)
        content.addView(pitch, LinearLayout.LayoutParams(-1, dp(260f)))
        status = text("", 18)
        status!!.setAccessibilityLiveRegion(View.ACCESSIBILITY_LIVE_REGION_POLITE)
        content.addView(status)
        val row = LinearLayout(this)
        content.addView(row)
        val directions = arrayOf<String?>("Left", "Center", "Right")
        for (i in 0..2) {
            val direction = i
            shots[i] = button(directions[i])
            row.addView(shots[i], LinearLayout.LayoutParams(0, dp(52f), 1f))
            shots[i]?.setOnClickListener { shoot(direction) }
        }
        history = text("", 16)
        content.addView(history)
        results = button("View results")
        content.addView(results)
        results!!.setOnClickListener(View.OnClickListener { v: View? -> showResults() })
        val reset = button("Restart game")
        content.addView(reset)
        reset.setOnClickListener(View.OnClickListener { v: View? -> restart() })
        setContentView(root)
        render()
    }

    private fun text(s: String?, size: Int): TextView {
        val t = TextView(this)
        t.setText(s)
        t.setTextSize(size.toFloat())
        t.setTextColor(Color.WHITE)
        t.setPadding(0, dp(7f), 0, dp(7f))
        return t
    }

    private fun button(s: String?): Button {
        val b = Button(this)
        b.setText(s)
        b.setTextColor(BG)
        b.setBackgroundTintList(ColorStateList.valueOf(GREEN))
        return b
    }

    private fun shoot(direction: Int) {
        if (busy || attempts >= 5) return
        if (attempts == 0) {
            player = name!!.getText().toString().trim { it <= ' ' }
            if (player.isEmpty()) player = "Player"
        }
        var keeper = random.nextInt(3)
        if (player.equals("GoldenBoot", ignoreCase = true)) keeper = (direction + 1) % 3
        val goal = direction != keeper
        attempts++
        if (goal) goals++
        outcomes[attempts - 1] = if (goal) "GOAL" else "SAVED"
        message = if (goal) "GOAL! Great finish, " + player + "!" else "Saved by the goalkeeper!"
        if (attempts == 5) {
            message += (if (goals >= 3) " You win!" else " You lose.")
            val old = getPreferences(0).getInt("best", 0)
            if (goals > old) getPreferences(0).edit().putInt("best", goals).apply()
        }
        busy = true
        pitch!!.prepare(direction, keeper)
        render()
        val ball = ValueAnimator.ofFloat(0f, 1f)
        ball.setDuration(650)
        ball.addUpdateListener(AnimatorUpdateListener { a: ValueAnimator? -> pitch!!.setBall(a!!.getAnimatedValue() as Float) })
        val dive = ValueAnimator.ofFloat(0f, 1f)
        dive.setDuration(500)
        dive.addUpdateListener(AnimatorUpdateListener { a: ValueAnimator? -> pitch!!.setKeeper(a!!.getAnimatedValue() as Float) })
        animation = AnimatorSet()
        animation!!.playTogether(ball, dive)
        animation!!.addListener(object : AnimatorListenerAdapter() {
            override fun onAnimationEnd(a: Animator) {
                busy = false
                render()
            }
        })
        animation!!.start()
    }

    private fun render() {
        score!!.setText("Goals: " + goals + " / 5   |   Shots: " + attempts + " / 5")
        best!!.setText("Personal best: " + getPreferences(0).getInt("best", 0))
        status!!.setText(if (busy) "Taking the shot…" else message)
        val h = StringBuilder("Shot history: ")
        for (i in 0..4) {
            if (i > 0) h.append(" • ")
            h.append(if (outcomes[i] == null) "—" else outcomes[i])
        }
        history!!.setText(h)
        for (b in shots) b?.setEnabled(!busy && attempts < 5)
        name!!.setEnabled(attempts == 0)
        results!!.setVisibility(if (attempts == 5 && !busy) View.VISIBLE else View.GONE)
    }

    private fun restart() {
        if (animation != null) {
            animation!!.removeAllListeners()
            animation!!.cancel()
            animation = null
        }
        busy = false
        goals = 0
        attempts = goals
        Arrays.fill(outcomes, null)
        message = "Choose where to shoot!"
        pitch!!.prepare(1, 1)
        render()
    }

    private fun showResults() {
        val i = Intent(this, ResultsActivity::class.java)
        i.putExtra("player", player)
        i.putExtra("goals", goals)
        i.putExtra("best", getPreferences(0).getInt("best", 0))
        startActivityForResult(i, 10)
    }

    override fun onActivityResult(request: Int, result: Int, data: Intent?) {
        super.onActivityResult(request, result, data)
        if (request == 10 && result == RESULT_OK) restart()
    }

    override fun onSaveInstanceState(out: Bundle) {
        super.onSaveInstanceState(out)
        out.putInt("attempts", attempts)
        out.putInt("goals", goals)
        out.putString("player", player)
        out.putString("message", message)
        out.putStringArray("outcomes", outcomes)
        out.putString("draft", name!!.getText().toString())
    }

    override fun onDestroy() {
        if (animation != null) {
            animation!!.removeAllListeners()
            animation!!.cancel()
        }
        super.onDestroy()
    }

    companion object {
        val GREEN: Int = Color.rgb(188, 232, 155)
        @JvmField
        val BG: Int = Color.rgb(18, 43, 41)
    }
}
