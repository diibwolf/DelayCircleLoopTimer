package com.littlelemon.circleanimation

import android.animation.Animator
import android.animation.ValueAnimator
import android.app.Activity
import android.os.Bundle
import android.view.View
import android.view.animation.LinearInterpolator
import android.view.animation.OvershootInterpolator
import android.widget.Button
import android.widget.TextView
import kotlin.math.cos
import kotlin.math.sin

class MainActivity : Activity() {

    private lateinit var movingCircle: View
    private lateinit var circleContainer: View
    private lateinit var text12: TextView
    private lateinit var startButton: Button

    private var isAnimating = false
    private var cycleCount = 0
    private var currentAnimator: ValueAnimator? = null
    private var radius = 0f
    private var centerX = 0f
    private var centerY = 0f

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        movingCircle = findViewById(R.id.movingCircle)
        circleContainer = findViewById(R.id.circleContainer)
        text12 = findViewById(R.id.text12)
        startButton = findViewById(R.id.startButton)

        circleContainer.post {
            centerX = circleContainer.width / 2f
            centerY = circleContainer.height / 2f

            radius = (circleContainer.width / 2f) - 155f

            positionCircleAtAngle(-90.0)
        }

        startButton.setOnClickListener {
            if (!isAnimating) {
                animateButtonClick(startButton)

                startButton.isEnabled = false
                startButton.alpha = 0.5f

                isAnimating = true
                cycleCount = 0
                startCircularAnimation()
            }
        }
    }

    private fun positionCircleAtAngle(angleDegrees: Double) {
        val angle = Math.toRadians(angleDegrees)
        val x = centerX + (radius * cos(angle)).toFloat() - (movingCircle.width / 2)
        val y = centerY + (radius * sin(angle)).toFloat() - (movingCircle.height / 2)
        movingCircle.x = x
        movingCircle.y = y
    }

    private fun animateButtonClick(button: Button) {
        button.animate()
            .scaleX(0.85f)
            .scaleY(0.85f)
            .setDuration(100)
            .withEndAction {
                button.animate()
                    .scaleX(1f)
                    .scaleY(1f)
                    .setInterpolator(OvershootInterpolator())
                    .setDuration(200)
                    .start()
            }
            .start()
    }

    private fun startCircularAnimation() {
        val totalDuration = 54000L

        val startAngle = -90.0

        currentAnimator = ValueAnimator.ofFloat(0f, 1f).apply {
            duration = totalDuration
            interpolator = LinearInterpolator()

            addUpdateListener { animation ->
                val progress = animation.animatedValue as Float

                val currentAngle = startAngle + (progress * 360)
                positionCircleAtAngle(currentAngle)
            }

            addListener(object : Animator.AnimatorListener {
                override fun onAnimationStart(animation: Animator) {}
                override fun onAnimationEnd(animation: Animator) {
                    positionCircleAtAngle(-90.0)

                    cycleCount++
                    if (cycleCount >= 1) {
                        isAnimating = false
                        startButton.isEnabled = true
                        startButton.alpha = 1f
                        startButton.text = "RESTART"
                    } else {
                        startCircularAnimation()
                    }
                }
                override fun onAnimationCancel(animation: Animator) {}
                override fun onAnimationRepeat(animation: Animator) {}
            })

            start()
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        currentAnimator?.cancel()
    }
}