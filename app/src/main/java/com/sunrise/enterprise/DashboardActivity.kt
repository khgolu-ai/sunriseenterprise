package com.sunrise.enterprise

import android.os.Bundle
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.floatingactionbutton.FloatingActionButton
import com.sunrise.enterprise.data.api.RetrofitClient
import com.sunrise.enterprise.ui.finance.AddTransactionSheet
import com.sunrise.enterprise.ui.finance.TransactionAdapter
import kotlinx.coroutines.launch

class DashboardActivity : AppCompatActivity() {

    private lateinit var tvTodayIn:  TextView
    private lateinit var tvTodayOut: TextView
    private lateinit var tvBalance:  TextView
    private lateinit var rv:         RecyclerView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_dashboard)

        tvTodayIn  = findViewById(R.id.tvTodayIn)
        tvTodayOut = findViewById(R.id.tvTodayOut)
        tvBalance  = findViewById(R.id.tvBalance)
        rv         = findViewById(R.id.rvTransactions)
        rv.layoutManager = LinearLayoutManager(this)

        loadData()

        findViewById<FloatingActionButton>(R.id.fab).setOnClickListener {
            val sheet = AddTransactionSheet()
            sheet.onTransactionAdded = { loadData() }
            sheet.show(supportFragmentManager, "add")
        }
    }

    private fun loadData() {
        lifecycleScope.launch {
            try {
                // Load summary
                val sumRes = RetrofitClient.api.getTodaySummary()
                if (sumRes.isSuccessful) {
                    val s = sumRes.body()!!
                    tvTodayIn.text  = "₹%,.0f".format(s.today_in)
                    tvTodayOut.text = "₹%,.0f".format(s.today_out)
                    tvBalance.text  = "₹%,.0f".format(s.balance)
                }

                // Load transactions
                val txnRes = RetrofitClient.api.getTransactions()
                if (txnRes.isSuccessful) {
                    rv.adapter = TransactionAdapter(txnRes.body() ?: emptyList())
                }
            } catch (e: Exception) {
                Toast.makeText(this@DashboardActivity,
                    "Cannot reach server", Toast.LENGTH_SHORT).show()
            }
        }
    }
}