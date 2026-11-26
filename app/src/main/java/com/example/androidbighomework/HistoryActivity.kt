package com.example.androidbighomework

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class HistoryActivity : ComponentActivity() {

    private var historyList by mutableStateOf(listOf<BrowseHistory>())

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            DrinkGuideTheme {
                Surface(modifier = Modifier.fillMaxSize(), color = AppColors.Cream) {
                    HistoryScreen()
                }
            }
        }
    }

    override fun onResume() {
        super.onResume()
        loadHistory()
    }

    // only load the newest 100 records
    private fun loadHistory() {
        val dao = DrinkDatabase.getDatabase(this).drinkDao()
        historyList = dao.getHistory()
    }

    private fun clearHistory() {
        val dao = DrinkDatabase.getDatabase(this).drinkDao()
        dao.clearHistory()
        loadHistory()
        Toast.makeText(this, "History cleared", Toast.LENGTH_SHORT).show()
    }

    // tap a row and open the same detail page
    private fun openDrink(id: Int) {
        val intent = Intent(this, DetailActivity::class.java)
        intent.putExtra("drink_id", id)
        startActivity(intent)
    }

    @Composable
    private fun HistoryScreen() {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(20.dp)
        ) {
            Text(text = "Browsing History", fontSize = 26.sp, fontWeight = FontWeight.Bold, color = AppColors.Green)
            Spacer(modifier = Modifier.height(4.dp))
            Text(text = "Drinks you recently viewed", fontSize = 13.sp, color = AppColors.Green)
            Spacer(modifier = Modifier.height(12.dp))
            if (historyList.isEmpty()) {
                Text(
                    text = "No browsing history yet",
                    fontSize = 16.sp,
                    color = AppColors.Green,
                    modifier = Modifier.padding(18.dp)
                )
            } else {
                LazyColumn(modifier = Modifier.weight(1f)) {
                    items(historyList) { history ->
                        HistoryRow(history = history)
                    }
                }
            }
            Spacer(modifier = Modifier.height(12.dp))
            Button(onClick = { clearHistory() }, modifier = Modifier.fillMaxWidth()) {
                Text(text = "Clear History")
            }
            Spacer(modifier = Modifier.height(8.dp))
            Button(onClick = { finish() }, modifier = Modifier.fillMaxWidth()) {
                Text(text = "Back")
            }
        }
    }

    @Composable
    private fun HistoryRow(history: BrowseHistory) {
        val dateFormat = SimpleDateFormat("d MMM HH:mm", Locale.ENGLISH)
        val dateText = dateFormat.format(Date(history.createdAt))
        Card(
            onClick = { openDrink(history.drinkId) },
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 4.dp),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
        ) {
            Column(modifier = Modifier.padding(14.dp)) {
                Text(text = history.name, fontSize = 18.sp, fontWeight = FontWeight.Bold, color = AppColors.Green)
                Spacer(modifier = Modifier.height(4.dp))
                Text(text = dateText, fontSize = 13.sp, color = AppColors.GrayText)
            }
        }
    }
}
