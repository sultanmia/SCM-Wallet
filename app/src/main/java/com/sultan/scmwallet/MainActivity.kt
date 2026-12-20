package com.sultan.scmwallet

import android.app.Activity
import android.graphics.Color
import android.os.Bundle
import android.view.Gravity
import android.widget.LinearLayout
import android.widget.TextView

class MainActivity : Activity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setPadding(28, 32, 28, 32)
            setBackgroundColor(Color.rgb(248, 249, 252))
        }

        val title = TextView(this).apply {
            text = "SultanCoin Wallet"
            textSize = 27f
            setTextColor(Color.rgb(24, 35, 56))
            gravity = Gravity.CENTER
        }

        val network = TextView(this).apply {
            text = "BNB Smart Chain • Chain ID 56"
            textSize = 14f
            setTextColor(Color.rgb(90, 101, 120))
            gravity = Gravity.CENTER
            setPadding(0, 12, 0, 28)
        }

        val status = TextView(this).apply {
            text = "Wallet not connected"
            textSize = 16f
            setTextColor(Color.rgb(70, 80, 98))
            gravity = Gravity.CENTER
        }

        val token = TextView(this).apply {
            text = "SCM Balance: —"
            textSize = 18f
            setTextColor(Color.rgb(24, 35, 56))
            gravity = Gravity.CENTER
            setPadding(0, 30, 0, 8)
        }

        val bnb = TextView(this).apply {
            text = "BNB Balance: —"
            textSize = 18f
            setTextColor(Color.rgb(24, 35, 56))
            gravity = Gravity.CENTER
        }

        root.addView(title)
        root.addView(network)
        root.addView(status)
        root.addView(token)
        root.addView(bnb)

        setContentView(root)
    }
}
