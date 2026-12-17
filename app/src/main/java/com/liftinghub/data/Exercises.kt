package com.liftinghub.data

import android.content.Context

/**
 * One row of the packaged exercise catalogue. Fields mirror the asset's columns; [ordinal] is
 * the row's zero-based position in file order, so the two duplicate names stay distinct.
 */
data class Exercise(
    val name: String,
    val category: String,
    val youtubeUrl: String,
    val catalystUrl: String,
    val description: String,
    val ordinal: Int,
)

/** One category with the number of exercises that name it, in first-seen file order. */
data class CategorySummary(
    val name: String,
    val exerciseCount: Int,
)

/**
 * The packaged 624-exercise catalogue and the stdlib reader that parses it. Nothing here names a
 * category, row or count: the asset is the only source.
 */
object Exercises {
    private const val AssetName = "exercises.csv"

    /**
     * Parses [csv] in file order, skipping the header row. Quoted fields may contain commas and
     * doubled `""` quotes; a trailing newline leaves no empty row behind. Every row's ordinal is
     * its zero-based position in the parsed rows.
     */
    fun parse(csv: String): List<Exercise> {
        val records = readRecords(csv).drop(1)
        return records.mapIndexed { ordinal, fields ->
            Exercise(
                name = fields.getOrElse(0) { "" },
                category = fields.getOrElse(1) { "" },
                youtubeUrl = fields.getOrElse(2) { "" },
                catalystUrl = fields.getOrElse(3) { "" },
                description = fields.getOrElse(4) { "" },
                ordinal = ordinal,
            )
        }
    }

    /** Reads and parses the packaged CSV asset. */
    fun load(context: Context): List<Exercise> = context.assets.open(AssetName)
        .bufferedReader(Charsets.UTF_8)
        .use { parse(it.readText()) }

    /** Summarises [exercises] by category, keeping each category's first-seen file order. */
    fun categories(exercises: List<Exercise>): List<CategorySummary> {
        val counts = LinkedHashMap<String, Int>()
        exercises.forEach { exercise ->
            counts[exercise.category] = (counts[exercise.category] ?: 0) + 1
        }
        return counts.map { (category, count) -> CategorySummary(category, count) }
    }

    /** The exercises of one category, matched by exact name, in first-seen file order. */
    fun inCategory(exercises: List<Exercise>, category: String): List<Exercise> =
        exercises.filter { it.category == category }

    /** Splits [csv] into records, honouring quoted fields and their `""` escape. */
    private fun readRecords(csv: String): List<List<String>> {
        val records = mutableListOf<List<String>>()
        var fields = mutableListOf<String>()
        val field = StringBuilder()
        var quoted = false
        var index = 0
        while (index < csv.length) {
            val char = csv[index]
            when {
                quoted && char == '"' && csv.getOrNull(index + 1) == '"' -> {
                    field.append('"')
                    index += 2
                    continue
                }
                char == '"' -> quoted = !quoted
                quoted -> field.append(char)
                char == ',' -> {
                    fields.add(field.toString())
                    field.setLength(0)
                }
                char == '\n' -> {
                    fields.add(field.toString())
                    field.setLength(0)
                    records.add(fields)
                    fields = mutableListOf()
                }
                char != '\r' -> field.append(char)
            }
            index++
        }
        // Only a line that actually carried a field becomes a record, so a trailing newline does
        // not add a phantom empty row.
        if (field.isNotEmpty() || fields.isNotEmpty()) {
            fields.add(field.toString())
            records.add(fields)
        }
        return records
    }
}
