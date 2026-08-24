package com.example.smsbook.parser

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject

object RuleLoader {

    fun load(context: Context): BankRules {
        val json = context.assets.open("bank_rules.json").bufferedReader().use { it.readText() }
        val root = JSONObject(json)
        val arr = root.getJSONArray("banks")
        val banks = (0 until arr.length()).map { i ->
            val obj = arr.getJSONObject(i)
            BankRule(
                bankCode = obj.getString("bankCode"),
                bankName = obj.getString("bankName"),
                senders = obj.optJSONArray("senders")?.asStringList() ?: emptyList(),
                bankMarkers = obj.optJSONArray("bankMarkers")?.asStringList() ?: emptyList(),
                outKeywords = obj.optJSONArray("outKeywords")?.asStringList() ?: emptyList(),
                inKeywords = obj.optJSONArray("inKeywords")?.asStringList() ?: emptyList(),
                noiseKeywords = obj.optJSONArray("noiseKeywords")?.asStringList() ?: emptyList()
            )
        }
        return BankRules(banks)
    }

    private fun JSONArray.asStringList(): List<String> =
        (0 until length()).map { getString(it) }
}
