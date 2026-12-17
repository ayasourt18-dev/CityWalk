package com.example.citywalk

import android.os.Bundle
import android.widget.Button
import android.widget.ProgressBar
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import android.util.Log
class MainActivity : AppCompatActivity() {

    private lateinit var tvStatus: TextView
    private lateinit var progressBar: ProgressBar
    private lateinit var tvCounter: TextView

    private var counter = 0
    private var loadJob: Job? = null
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        tvStatus = findViewById(R.id.tvStatus)
        progressBar = findViewById(R.id.progressBar)
        tvCounter = findViewById(R.id.tvCounter)
        findViewById<Button>(R.id.btnBlocking)
            .setOnClickListener {
                loadBlocking()
            }
        findViewById<Button>(R.id.btnThread)
            .setOnClickListener {
                loadWithThread()
            }

        findViewById<Button>(R.id.btnCounter)
            .setOnClickListener {
                counter++
                tvCounter.text = "Clics : $counter"
            }
        findViewById<Button>(R.id.btnCoroutine)
            .setOnClickListener {
                loadWithCoroutine()
            }
        findViewById<Button>(R.id.btnCancel)
            .setOnClickListener {
                cancelLoading()
            }
    }
    private fun loadBlocking() {
        Log.d("CityWalk", "Blocking : ${Thread.currentThread().name}")
        tvStatus.text = "Chargement…"

        for (i in 1..10) {
            Thread.sleep(800)
            progressBar.progress = i * 10
        }

        tvStatus.text = "Parcours chargé (bloquant)"
    }
    private fun loadWithThread() {

        tvStatus.text = "Chargement (Thread)…"

        Thread {

            for (i in 1..10) {

                Thread.sleep(500)

                runOnUiThread {
                    progressBar.progress = i * 10
                }
            }
            Log.d("CityWalk", "Thread : ${Thread.currentThread().name}")

            runOnUiThread {
                tvStatus.text = "Parcours chargé (Thread) ✅"
            }

        }.start()
    }
    private fun loadWithCoroutine() {

        loadJob?.cancel()

        val btn = findViewById<Button>(R.id.btnCoroutine)

        btn.isEnabled = false

        progressBar.progress = 0
        tvStatus.text = "Chargement (Coroutine)…"

        loadJob = lifecycleScope.launch {

            try {
                for (i in 1..10) {

                    downloadStep()

                    progressBar.progress = i * 10
                }

                tvStatus.text = "Parcours chargé (Coroutine) ✅"

            } finally {
                btn.isEnabled = true
            }
        }
    }

    private suspend fun downloadStep() =
        withContext(Dispatchers.IO) {

            Log.d(
                "CityWalk",
                "Coroutine : ${Thread.currentThread().name}"
            )

            Thread.sleep(500)
        }
    private fun cancelLoading() {

        loadJob?.cancel()

        progressBar.progress = 0

        tvStatus.text = "Chargement annulé"
    }
}