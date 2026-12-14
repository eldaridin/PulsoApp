package com.example.pulsoapp.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.example.pulsoapp.model.ExpenseCategory
import com.example.pulsoapp.ui.theme.BorderSubtle

data class CategorySlice(val category: ExpenseCategory, val amount: Long)

@Composable
fun CategoryProgressBar(
    slices: List<CategorySlice>,
    modifier: Modifier = Modifier,
) {
    val total = slices.sumOf { it.amount }
    val shape = RoundedCornerShape(8.dp)
    if (total <= 0L) {
        Box(
            modifier = modifier
                .fillMaxWidth()
                .height(8.dp)
                .clip(shape)
                .background(BorderSubtle)
        )
        return
    }
    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(8.dp)
            .clip(shape)
    ) {
        slices.filter { it.amount > 0L }.forEach { slice ->
            val fraction = slice.amount.toFloat() / total.toFloat()
            Box(
                modifier = Modifier
                    .weight(fraction)
                    .fillMaxHeight()
                    .background(slice.category.dotColor)
            )
        }
    }
}
