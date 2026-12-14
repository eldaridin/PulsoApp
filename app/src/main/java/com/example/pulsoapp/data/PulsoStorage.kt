package com.example.pulsoapp.data

import android.content.Context
import com.example.pulsoapp.model.Expense
import com.example.pulsoapp.model.ExpenseCategory
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.time.LocalDate
import java.time.YearMonth

data class PulsoSnapshot(
    val expenses: List<Expense> = emptyList(),
    val incomeByMonth: Map<YearMonth, Long> = emptyMap(),
)

class PulsoStorage(context: Context) {
    private val file = File(context.filesDir, "pulso_state.json")

    fun load(): PulsoSnapshot {
        if (!file.exists()) return PulsoSnapshot()
        return runCatching {
            val root = JSONObject(file.readText())
            val expensesArr = root.optJSONArray("expenses") ?: JSONArray()
            val expenses = buildList {
                for (i in 0 until expensesArr.length()) {
                    val o = expensesArr.optJSONObject(i) ?: continue
                    val id = o.optString("id")
                    val amount = o.optLong("amount", 0L)
                    val categoryName = o.optString("category")
                    val description = o.optString("description")
                    val dateStr = o.optString("date")
                    val category = runCatching { ExpenseCategory.valueOf(categoryName) }.getOrNull() ?: continue
                    val date = runCatching { LocalDate.parse(dateStr) }.getOrNull() ?: continue
                    if (id.isBlank()) continue
                    add(Expense(id = id, amount = amount, category = category, description = description, date = date))
                }
            }

            val incomeObj = root.optJSONObject("incomeByMonth") ?: JSONObject()
            val income = mutableMapOf<YearMonth, Long>()
            val keys = incomeObj.keys()
            while (keys.hasNext()) {
                val k = keys.next()
                val ym = runCatching { YearMonth.parse(k) }.getOrNull() ?: continue
                income[ym] = incomeObj.optLong(k, 0L)
            }
            PulsoSnapshot(expenses = expenses, incomeByMonth = income)
        }.getOrElse { PulsoSnapshot() }
    }

    fun save(snapshot: PulsoSnapshot) {
        runCatching {
            val root = JSONObject()
            val expensesArr = JSONArray()
            snapshot.expenses.forEach { e ->
                expensesArr.put(
                    JSONObject().apply {
                        put("id", e.id)
                        put("amount", e.amount)
                        put("category", e.category.name)
                        put("description", e.description)
                        put("date", e.date.toString())
                    }
                )
            }
            val incomeObj = JSONObject()
            snapshot.incomeByMonth.forEach { (ym, amount) ->
                incomeObj.put(ym.toString(), amount)
            }
            root.put("expenses", expensesArr)
            root.put("incomeByMonth", incomeObj)

            val tmp = File(file.parentFile, file.name + ".tmp")
            tmp.writeText(root.toString())
            if (!tmp.renameTo(file)) {
                file.writeText(root.toString())
                tmp.delete()
            }
        }
    }
}
