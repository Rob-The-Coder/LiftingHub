package com.liftinghub.data

import java.io.File
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ExercisesTest {

    private val header = "name,category,youtube_url,catalyst_url,description"

    private val asset: File = File("src/main/assets/exercises.csv")

    private fun assetExercises(): List<Exercise> =
        Exercises.parse(asset.readText(Charsets.UTF_8))

    @Test
    fun `a quoted description containing commas parses intact`() {
        val text = header + "\n" +
            "Snatch Pull,Snatch,https://example.com/watch,https://example.com/pull," +
            "\"Pull the bar, keep it close, and finish tall\"\n"

        val exercises = Exercises.parse(text)

        assertEquals(1, exercises.size)
        assertEquals(
            "Pull the bar, keep it close, and finish tall",
            exercises.single().description,
        )
    }

    @Test
    fun `a doubled quote escape parses as one quote`() {
        val text = header + "\n" +
            "Power Clean,Clean,https://example.com/watch,https://example.com/clean," +
            "\"He said \"\"go\"\" now, then pull\"\n"

        val exercises = Exercises.parse(text)

        assertEquals(1, exercises.size)
        assertEquals("He said \"go\" now, then pull", exercises.single().description)
    }

    @Test
    fun `the checked-in asset parses to 624 rows in file order`() {
        assertTrue("the packaged asset is missing", asset.isFile)
        val exercises = assetExercises()

        assertEquals(624, exercises.size)
        assertEquals((0 until 624).toList(), exercises.map { it.ordinal })
        assertEquals("1-14 Back Squat", exercises.first().name)
        assertEquals("Tall Muscle Clean", exercises.last().name)
    }

    @Test
    fun `the ten categories appear in first-seen order with their counts`() {
        val categories = Exercises.categories(assetExercises())

        assertEquals(
            listOf(
                "General Exercises" to 39,
                "Trunk (Ab & Back)" to 81,
                "Accessory - Lower/Whole Body" to 49,
                "Accessory - Prep & Prehab" to 52,
                "Snatch" to 96,
                "Carries" to 13,
                "Jumping & Plyometrics" to 19,
                "Jerk" to 53,
                "Accessory - Upper Body" to 132,
                "Clean" to 90,
            ),
            categories.map { it.name to it.exerciseCount },
        )
    }

    @Test
    fun `both duplicate names are kept with distinct ordinals`() {
        val exercises = assetExercises()

        listOf("Dumbbell Press In Squat", "Clean-Jerk").forEach { name ->
            val matches = exercises.filter { it.name == name }
            assertEquals("$name appears twice", 2, matches.size)
            assertEquals(
                "$name keeps two distinct ordinals",
                2,
                matches.map { it.ordinal }.toSet().size,
            )
        }
    }

    @Test
    fun `the category filter returns one category's rows in first-seen file order`() {
        val exercises = assetExercises()

        val snatch = Exercises.inCategory(exercises, "Snatch")
        val clean = Exercises.inCategory(exercises, "Clean")

        assertEquals(96, snatch.size)
        assertEquals(90, clean.size)
        assertTrue("every Snatch row is in Snatch", snatch.all { it.category == "Snatch" })
        assertTrue("every Clean row is in Clean", clean.all { it.category == "Clean" })
        assertEquals(
            "the category keeps file order",
            snatch.map { it.ordinal }.sorted(),
            snatch.map { it.ordinal },
        )
        val duplicates = clean.filter { it.name == "Clean-Jerk" }
        assertEquals("Clean-Jerk keeps both rows", 2, duplicates.size)
        assertEquals(
            "both Clean-Jerk ordinals are present",
            2,
            duplicates.map { it.ordinal }.toSet().size,
        )
    }

    @Test
    fun `no field in any row is blank`() {
        assetExercises().forEach { exercise ->
            val row = "row ${exercise.ordinal}"
            assertTrue("$row has a blank name", exercise.name.isNotBlank())
            assertTrue("$row has a blank category", exercise.category.isNotBlank())
            assertTrue("$row has a blank YouTube URL", exercise.youtubeUrl.isNotBlank())
            assertTrue("$row has a blank Catalyst URL", exercise.catalystUrl.isNotBlank())
            assertTrue("$row has a blank description", exercise.description.isNotBlank())
        }
    }
}
