package com.example.ui.screens

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.db.ExpenseEntity
import com.example.ui.theme.BrandAccent
import com.example.ui.theme.BrandPrimary
import com.example.ui.theme.BrandSecondary
import com.example.util.CurrencyService

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CurrencyBudgetScreen(
    expenses: List<ExpenseEntity>,
    onBack: () -> Unit,
    onAddExpense: (String, Double, String, String, String) -> Unit,
    onDeleteExpense: (Long) -> Unit
) {
    val context = LocalContext.current
    var inputAmount by remember { mutableStateOf("100") }
    var selectedFromCurrency by remember { mutableStateOf("USD") }
    var showAddExpenseDialog by remember { mutableStateOf(false) }

    val parsedAmount = inputAmount.toDoubleOrNull() ?: 0.0

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text("Currency & Budget Tool", fontWeight = FontWeight.Bold, color = Color.White)
                        Text("Accurate budgeting & instant exchange rates", fontSize = 11.sp, color = Color.White.copy(0.8f))
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = Color.White)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = BrandPrimary)
            )
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item { Spacer(modifier = Modifier.height(4.dp)) }

            // Live Currency Converter Calculator Card
            item {
                Card(
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = BrandPrimary)
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(Icons.Default.CurrencyExchange, contentDescription = null, tint = Color.White)
                                Text("LIVE CURRENCY CONVERTER", fontWeight = FontWeight.Bold, fontSize = 12.sp, color = Color.White, letterSpacing = 0.8.sp)
                            }
                            Text("Updated Live", fontSize = 10.sp, color = Color.White.copy(0.7f))
                        }

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            OutlinedTextField(
                                value = inputAmount,
                                onValueChange = { inputAmount = it },
                                label = { Text("Amount", color = Color.White) },
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("currency_amount_input"),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = Color.White,
                                    unfocusedBorderColor = Color.White.copy(0.5f),
                                    focusedTextColor = Color.White,
                                    unfocusedTextColor = Color.White
                                ),
                                singleLine = true
                            )

                            // Currency Dropdown Selector Pills
                            Column {
                                Text("Base Currency", fontSize = 10.sp, color = Color.White.copy(0.8f))
                                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                    listOf("USD", "EUR", "JPY", "GBP").forEach { curr ->
                                        Surface(
                                            shape = RoundedCornerShape(8.dp),
                                            color = if (selectedFromCurrency == curr) BrandAccent else Color.White.copy(0.2f),
                                            modifier = Modifier.clickable { selectedFromCurrency = curr }
                                        ) {
                                            Text(
                                                text = curr,
                                                fontSize = 11.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = Color.White,
                                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        Divider(color = Color.White.copy(0.2f))

                        // Converted Rate Matrix Grid
                        Text("Conversion Breakdown", fontWeight = FontWeight.Bold, fontSize = 13.sp, color = Color.White)

                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            val targetCurrencies = listOf("EUR", "GBP", "JPY", "CAD", "AUD", "INR", "SGD", "THB")
                                .filter { it != selectedFromCurrency }
                                .take(6)

                            targetCurrencies.chunked(2).forEach { pair ->
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    pair.forEach { targetCode ->
                                        val converted = CurrencyService.convert(parsedAmount, selectedFromCurrency, targetCode)
                                        val symbol = CurrencyService.getSymbol(targetCode)

                                        Surface(
                                            shape = RoundedCornerShape(12.dp),
                                            color = Color.White.copy(0.12f),
                                            modifier = Modifier.weight(1f)
                                        ) {
                                            Row(
                                                modifier = Modifier.padding(10.dp),
                                                horizontalArrangement = Arrangement.SpaceBetween,
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Text(targetCode, fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color.White.copy(0.8f))
                                                Text(
                                                    text = "$symbol${String.format("%.2f", converted)}",
                                                    fontWeight = FontWeight.Bold,
                                                    fontSize = 14.sp,
                                                    color = Color.White
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Trip Expenses & Budget Section
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Trip Expenses Tracker", fontWeight = FontWeight.Bold, fontSize = 18.sp)
                    Button(
                        onClick = { showAddExpenseDialog = true },
                        colors = ButtonDefaults.buttonColors(containerColor = BrandAccent),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.testTag("add_expense_button")
                    ) {
                        Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Log Expense", fontSize = 12.sp)
                    }
                }
            }

            if (expenses.isEmpty()) {
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(Icons.Outlined.Receipt, contentDescription = null, modifier = Modifier.size(36.dp), tint = BrandAccent)
                            Text("No logged expenses yet", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                            Text("Log food, stay, flights, or shopping expenses for group splitting.", fontSize = 12.sp, color = Color.Gray)
                        }
                    }
                }
            } else {
                items(expenses, key = { it.id }) { expense ->
                    ExpenseCardItem(
                        expense = expense,
                        onDelete = { onDeleteExpense(expense.id) }
                    )
                }
            }

            item { Spacer(modifier = Modifier.height(40.dp)) }
        }
    }

    if (showAddExpenseDialog) {
        AddExpenseDialog(
            onDismiss = { showAddExpenseDialog = false },
            onAdd = { title, amt, curr, cat, payer ->
                onAddExpense(title, amt, curr, cat, payer)
                Toast.makeText(context, "Expense logged!", Toast.LENGTH_SHORT).show()
                showAddExpenseDialog = false
            }
        )
    }
}

@Composable
fun ExpenseCardItem(
    expense: ExpenseEntity,
    onDelete: () -> Unit
) {
    Card(
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Surface(
                    shape = CircleShape,
                    color = BrandSecondary.copy(alpha = 0.15f),
                    modifier = Modifier.size(38.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(Icons.Default.AccountBalanceWallet, contentDescription = null, tint = BrandSecondary, modifier = Modifier.size(18.dp))
                    }
                }

                Column {
                    Text(expense.title, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                    Text("Category: ${expense.category} • Paid by ${expense.paidBy}", fontSize = 11.sp, color = Color.Gray)
                }
            }

            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "${expense.amount} ${expense.currency}",
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp,
                    color = BrandPrimary
                )
                IconButton(onClick = onDelete, modifier = Modifier.size(24.dp)) {
                    Icon(Icons.Outlined.Delete, contentDescription = "Delete", tint = Color.Gray, modifier = Modifier.size(16.dp))
                }
            }
        }
    }
}

@Composable
fun AddExpenseDialog(
    onDismiss: () -> Unit,
    onAdd: (String, Double, String, String, String) -> Unit
) {
    var title by remember { mutableStateOf("") }
    var amount by remember { mutableStateOf("") }
    var currency by remember { mutableStateOf("EUR") }
    var category by remember { mutableStateOf("Food") }
    var paidBy by remember { mutableStateOf("You") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Log Trip Expense", fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Expense Title") },
                    placeholder = { Text("e.g. Bistro Dinner / Taxi") },
                    modifier = Modifier.fillMaxWidth()
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = amount,
                        onValueChange = { amount = it },
                        label = { Text("Amount") },
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = currency,
                        onValueChange = { currency = it.uppercase() },
                        label = { Text("Currency") },
                        modifier = Modifier.weight(0.8f)
                    )
                }
                OutlinedTextField(
                    value = category,
                    onValueChange = { category = it },
                    label = { Text("Category (Food, Stay, Activity, Flight)") },
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = paidBy,
                    onValueChange = { paidBy = it },
                    label = { Text("Paid By") },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (title.isNotBlank() && amount.isNotBlank()) {
                        onAdd(
                            title,
                            amount.toDoubleOrNull() ?: 0.0,
                            currency,
                            category,
                            paidBy
                        )
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = BrandAccent)
            ) {
                Text("Save Expense")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}
