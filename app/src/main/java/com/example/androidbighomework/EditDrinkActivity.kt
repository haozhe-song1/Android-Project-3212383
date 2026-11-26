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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

class EditDrinkActivity : ComponentActivity() {

    private var drinkId = 0
    private var screenTitle by mutableStateOf("Add Drink")
    private var nameText by mutableStateOf("")
    private var caloriesText by mutableStateOf("")
    private var sugarText by mutableStateOf("")
    private var caffeineText by mutableStateOf("")
    private var descriptionText by mutableStateOf("")
    private var stepsText by mutableStateOf("")
    private var nameError by mutableStateOf("")
    private var showDeleteDialog by mutableStateOf(false)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        drinkId = intent.getIntExtra("drink_id", 0)
        if (drinkId > 0) {
            val drink = DrinkData.getById(this, drinkId)
            if (drink == null || !drink.isCustom) {
                finish()
                return
            }
            screenTitle = "Edit Drink"
            nameText = drink.name
            caloriesText = drink.calories.toString()
            sugarText = drink.sugar.toString()
            caffeineText = drink.caffeine.toString()
            descriptionText = drink.description
            stepsText = drink.steps
        }
        setContent {
            DrinkGuideTheme {
                Surface(modifier = Modifier.fillMaxSize(), color = AppColors.Cream) {
                    EditScreen()
                }
            }
        }
    }

    // new drink or edit: drinkId 0 means new
    private fun saveDrink() {
        val name = nameText.trim()
        if (name.isEmpty()) {
            nameError = "Please enter a drink name"
            return
        }
        nameError = ""

        // Number fields may be left blank (treated as 0), but must not be invalid or negative.
        val caloriesValue = caloriesText.trim()
        val sugarValue = sugarText.trim()
        val caffeineValue = caffeineText.trim()
        val calories = if (caloriesValue.isEmpty()) 0.0 else caloriesValue.toDoubleOrNull()
        val sugar = if (sugarValue.isEmpty()) 0.0 else sugarValue.toDoubleOrNull()
        val caffeine = if (caffeineValue.isEmpty()) 0.0 else caffeineValue.toDoubleOrNull()

        if (calories == null || sugar == null || caffeine == null ||
            calories < 0 || sugar < 0 || caffeine < 0) {
            Toast.makeText(this, "Please enter valid numbers greater than or equal to 0", Toast.LENGTH_LONG).show()
            return
        }

        val drink = CustomDrink(
            id = drinkId,
            name = name,
            calories = calories,
            sugar = sugar,
            caffeine = caffeine,
            description = descriptionText.trim(),
            steps = stepsText.trim()
        )
        val dao = DrinkDatabase.getDatabase(this).drinkDao()
        if (drinkId == 0) {
            dao.insertDrink(drink)
            Toast.makeText(this, "Drink added", Toast.LENGTH_SHORT).show()
        } else {
            dao.updateDrink(drink)
            Toast.makeText(this, "Drink updated", Toast.LENGTH_SHORT).show()
        }
        finish()
    }

    private fun deleteDrink() {
        val drink = DrinkData.getById(this, drinkId)
        if (drink != null && drink.isCustom) {
            val dao = DrinkDatabase.getDatabase(this).drinkDao()
            dao.deleteDrink(
                CustomDrink(drink.id, drink.name, drink.calories, drink.sugar,
                    drink.caffeine, drink.description, drink.steps)
            )
            dao.deleteRating(DrinkData.getKey(drink))
            Toast.makeText(this, "Drink deleted", Toast.LENGTH_SHORT).show()
        }
        finish()
    }

    @Composable
    private fun EditScreen() {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(20.dp)
        ) {
            Text(text = screenTitle, fontSize = 25.sp, fontWeight = FontWeight.Bold, color = AppColors.Green)
            Spacer(modifier = Modifier.height(12.dp))
            OutlinedTextField(
                value = nameText,
                onValueChange = { newText -> nameText = newText },
                modifier = Modifier.fillMaxWidth(),
                label = { Text(text = "Drink name (required)") },
                singleLine = true
            )
            if (nameError.isNotEmpty()) {
                Text(text = nameError, fontSize = 13.sp, color = Color.Red)
            }
            Spacer(modifier = Modifier.height(8.dp))
            OutlinedTextField(
                value = caloriesText,
                onValueChange = { newText -> caloriesText = newText },
                modifier = Modifier.fillMaxWidth(),
                label = { Text(text = "Calories (kcal)") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                singleLine = true
            )
            Spacer(modifier = Modifier.height(8.dp))
            OutlinedTextField(
                value = sugarText,
                onValueChange = { newText -> sugarText = newText },
                modifier = Modifier.fillMaxWidth(),
                label = { Text(text = "Sugar (g)") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                singleLine = true
            )
            Spacer(modifier = Modifier.height(8.dp))
            OutlinedTextField(
                value = caffeineText,
                onValueChange = { newText -> caffeineText = newText },
                modifier = Modifier.fillMaxWidth(),
                label = { Text(text = "Caffeine (mg)") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                singleLine = true
            )
            Spacer(modifier = Modifier.height(8.dp))
            OutlinedTextField(
                value = descriptionText,
                onValueChange = { newText -> descriptionText = newText },
                modifier = Modifier.fillMaxWidth(),
                label = { Text(text = "Description") },
                minLines = 3
            )
            Spacer(modifier = Modifier.height(8.dp))
            OutlinedTextField(
                value = stepsText,
                onValueChange = { newText -> stepsText = newText },
                modifier = Modifier.fillMaxWidth(),
                label = { Text(text = "Steps (one per line)") },
                minLines = 5
            )
            Spacer(modifier = Modifier.height(12.dp))
            Button(onClick = { saveDrink() }, modifier = Modifier.fillMaxWidth()) {
                Text(text = "Save")
            }
            if (drinkId > 0) {
                Spacer(modifier = Modifier.height(8.dp))
                Button(onClick = { showDeleteDialog = true }, modifier = Modifier.fillMaxWidth()) {
                    Text(text = "Delete Drink")
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
            Button(onClick = { finish() }, modifier = Modifier.fillMaxWidth()) {
                Text(text = "Back")
            }
            Spacer(modifier = Modifier.height(8.dp))
            Button(
                onClick = { startActivity(Intent(this@EditDrinkActivity, MoreActivity::class.java)) },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(text = "More")
            }
        }
        if (showDeleteDialog) {
            AlertDialog(
                onDismissRequest = { showDeleteDialog = false },
                title = { Text(text = "Delete Drink") },
                text = { Text(text = "Are you sure you want to delete this drink you added?") },
                confirmButton = {
                    TextButton(onClick = {
                        showDeleteDialog = false
                        deleteDrink()
                    }) {
                        Text(text = "Delete")
                    }
                },
                dismissButton = {
                    TextButton(onClick = { showDeleteDialog = false }) {
                        Text(text = "Cancel")
                    }
                }
            )
        }
    }
}
