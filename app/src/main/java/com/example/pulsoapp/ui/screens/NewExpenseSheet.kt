package com.example.pulsoapp.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.pulsoapp.model.Expense
import com.example.pulsoapp.model.ExpenseCategory
import com.example.pulsoapp.ui.components.CustomNumericKeypad
import com.example.pulsoapp.ui.theme.CardWhite
import com.example.pulsoapp.ui.theme.LimeBorder
import com.example.pulsoapp.ui.theme.LimePrimary
import com.example.pulsoapp.ui.theme.LimeSoftSurface
import com.example.pulsoapp.ui.theme.TextPrimary
import com.example.pulsoapp.ui.theme.TextSecondary
import com.example.pulsoapp.util.digitsToLong
import com.example.pulsoapp.util.formatClpInputDigits
import com.example.pulsoapp.util.fullDateLabel
import java.time.LocalDate

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun NewExpenseSheet(
    onDismiss: () -> Unit,
    onSave: (amount: Long, category: ExpenseCategory, description: String) -> Unit,
    editingExpense: Expense? = null,
    onDelete: (() -> Unit)? = null,
    saveError: String? = null,
    onDraftChanged: () -> Unit = {},
) {


    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var digits by remember(editingExpense?.id) {
        mutableStateOf(
            when {
                editingExpense == null -> "0"
                editingExpense.amount == 0L -> "0"
                else -> editingExpense.amount.toString()
            }
        )
    }
    var selectedCategory by remember(editingExpense?.id) { mutableStateOf(editingExpense?.category) }
    var description by remember(editingExpense?.id) { mutableStateOf(editingExpense?.description.orEmpty()) }

    val amount = digitsToLong(digits)
    val canSave = amount > 0L && selectedCategory != null
    val isEditing = editingExpense != null
    val dateLabel = fullDateLabel(editingExpense?.date ?: LocalDate.now())

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = CardWhite,
        dragHandle = {
            Box(
                modifier = Modifier
                    .padding(top = 12.dp, bottom = 4.dp)
                    .size(width = 40.dp, height = 4.dp)
                    .clip(RoundedCornerShape(2.dp))
                    .background(Color(0xFFD1D5DB))
            )
        }
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
        ) {
            Column(
                modifier = Modifier
                    .weight(1f, fill = false)
                    .verticalScroll(rememberScrollState())
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.Top,
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            if (isEditing) "Editar gasto" else "Nuevo gasto",
                            fontSize = 22.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = TextPrimary,
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(dateLabel, fontSize = 13.sp, color = TextSecondary)
                    }
                    if (isEditing && onDelete != null) {
                        IconButton(
                            onClick = onDelete,
                            modifier = Modifier
                                .size(36.dp)
                                .clip(CircleShape)
                                .background(Color(0xFFFDECEC))
                        ) {
                            Icon(Icons.Outlined.DeleteOutline, contentDescription = "Eliminar gasto", tint = Color(0xFFDC2626))
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                    }
                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(Color(0xFFF3F4F6))
                    ) {
                        Icon(Icons.Outlined.Close, contentDescription = "Cerrar", tint = TextPrimary)
                    }
                }

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 8.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(LimeSoftSurface)
                        .border(1.5.dp, LimeBorder, RoundedCornerShape(16.dp))
                        .padding(16.dp)
                ) {
                    Column {
                        Text("IMPORTE", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color(0xFF4D6B1D), letterSpacing = 0.5.sp)
                        Spacer(modifier = Modifier.height(8.dp))
                        Row(verticalAlignment = Alignment.Bottom) {
                            Text("$", fontSize = 24.sp, fontWeight = FontWeight.Bold, color = Color(0xFF658C26))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(formatClpInputDigits(digits), fontSize = 36.sp, fontWeight = FontWeight.ExtraBold, color = TextPrimary)
                            Spacer(modifier = Modifier.width(2.dp))
                            Box(
                                modifier = Modifier
                                    .padding(bottom = 6.dp)
                                    .size(width = 2.dp, height = 28.dp)
                                    .background(Color(0xFF658C26))
                            )
                        }
                    }
                }

                Text(
                    "Categoría",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextPrimary,
                    modifier = Modifier.padding(horizontal = 20.dp, vertical = 8.dp)
                )

                val topRow = listOf(
                    ExpenseCategory.GASTOS_COMUNES,
                    ExpenseCategory.ALQUILER,
                    ExpenseCategory.SUSCRIPCIONES,
                    ExpenseCategory.AHORRO,
                )
                val bottomRow = listOf(
                    ExpenseCategory.TRANSPORTE,
                    ExpenseCategory.COMIDA,
                    ExpenseCategory.GASTO_LIBRE,
                )

                Column(
                    modifier = Modifier.padding(horizontal = 20.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        topRow.forEach { cat ->
                            CategoryChip(
                                category = cat,
                                selected = selectedCategory == cat,
                                onClick = {
                                    selectedCategory = cat
                                    onDraftChanged()
                                },
                            )
                        }
                    }
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        bottomRow.forEach { cat ->
                            CategoryChip(
                                category = cat,
                                selected = selectedCategory == cat,
                                onClick = {
                                    selectedCategory = cat
                                    onDraftChanged()
                                },
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                OutlinedTextField(
                    value = description,
                    onValueChange = {
                        description = it
                        onDraftChanged()
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp),
                    placeholder = { Text("Descripción (opcional)", color = TextSecondary) },
                    leadingIcon = { Icon(Icons.Outlined.Edit, contentDescription = null, tint = TextSecondary) },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = LimeBorder,
                        unfocusedBorderColor = Color(0xFFD1D5DB),
                        focusedContainerColor = CardWhite,
                        unfocusedContainerColor = CardWhite,
                    )
                )

                Spacer(modifier = Modifier.height(14.dp))

                if (saveError != null) {
                    Text(
                        text = saveError,
                        color = Color(0xFFDC2626),
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Medium,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp)
                            .padding(bottom = 10.dp),
                    )
                }

                Button(
                    onClick = {
                        val cat = selectedCategory ?: return@Button
                        onSave(amount, cat, description.trim())
                    },
                    enabled = canSave,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp)
                        .height(52.dp),
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = LimePrimary,
                        contentColor = TextPrimary,
                        disabledContainerColor = LimePrimary.copy(alpha = 0.45f),
                        disabledContentColor = TextPrimary.copy(alpha = 0.5f),
                    ),
                ) {
                    Text(
                        if (isEditing) "✓ Guardar cambios" else "✓ Guardar gasto",
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 16.sp,
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))
            }

            CustomNumericKeypad(
                onDigit = { d ->
                    digits = when {
                        digits == "0" && d == "000" -> "0"
                        digits == "0" -> d
                        else -> (digits + d).take(12)
                    }
                    onDraftChanged()
                },
                onBackspace = {
                    digits = if (digits.length <= 1) "0" else digits.dropLast(1)
                    onDraftChanged()
                }
            )
        }
    }
}

@Composable
private fun CategoryChip(
    category: ExpenseCategory,
    selected: Boolean,
    onClick: () -> Unit,
) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(10.dp))
            .background(if (selected) LimeSoftSurface else CardWhite)
            .border(
                width = 1.dp,
                color = if (selected) LimeBorder else Color(0xFFD1D5DB),
                shape = RoundedCornerShape(10.dp),
            )
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 10.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(category.label, fontSize = 12.sp, color = TextPrimary, fontWeight = if (selected) FontWeight.Medium else FontWeight.Normal)
            if (selected) {
                Spacer(modifier = Modifier.width(6.dp))
                Icon(Icons.Outlined.Check, contentDescription = null, tint = Color(0xFF658C26), modifier = Modifier.size(14.dp))
            }
        }
    }
}
