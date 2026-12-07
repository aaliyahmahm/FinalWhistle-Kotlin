package com.example.finalwhistle

import android.app.Activity
import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import android.widget.ScrollView
import android.widget.LinearLayout
import android.view.Gravity
import android.view.View
import android.widget.Button
import android.widget.TextView
import com.example.finalwhistle.MainActivity

class ResultsActivity : Activity() {
    public override fun onCreate(state: Bundle?) {
        super.onCreate(state)
        val player = getIntent().getStringExtra("player")
        val goals = getIntent().getIntExtra("goals", 0)
        val best = getIntent().getIntExtra("best", 0)
        val win = goals >= 3
        val scroll = ScrollView(this)
        val layout = LinearLayout(this)
        layout.orientation = LinearLayout.VERTICAL
        layout.setGravity(Gravity.CENTER_HORIZONTAL)
        val pad = (24 * getResources().getDisplayMetrics().density).toInt()
        layout.setPadding(pad, pad, pad, pad)
        layout.setBackgroundColor(MainActivity.BG)
        scroll.addView(layout)
        setContentView(scroll)
        add(layout, "FINAL WHISTLE", 24)
        add(layout, if (win) "YOU WIN!" else "FULL TIME — TRY AGAIN", 30)
        add(layout, player, 22)
        add(layout, goals.toString() + " / 5 goals", 36)
        add(layout, "Personal best: " + best + " / 5", 18)
        val share = Button(this)
        share.setText("Share score")
        layout.addView(share)
        share.setOnClickListener(View.OnClickListener { v: View? ->
            val i = Intent(Intent.ACTION_SEND)
            i.setType("text/plain")
            i.putExtra(
                Intent.EXTRA_TEXT,
                player + " scored " + goals + "/5 in Final Whistle! " + (if (win) "Victory!" else "Rematch needed!")
            )
            startActivity(Intent.createChooser(i, "Share your score"))
        })
        val again = Button(this)
        again.setText("Play again")
        layout.addView(again)
        again.setOnClickListener(View.OnClickListener { v: View? ->
            setResult(RESULT_OK)
            finish()
        })
    }

    private fun add(l: LinearLayout, s: String?, size: Int) {
        val t = TextView(this)
        t.setText(s)
        t.setTextSize(size.toFloat())
        t.setTextColor(Color.WHITE)
        t.setGravity(Gravity.CENTER)
        t.setPadding(0, 12, 0, 12)
        l.addView(t)
    }
}
