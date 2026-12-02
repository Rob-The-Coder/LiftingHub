package com.liftinghub.data

/**
 * The competition lifts and their common assistance work. Names and one-line descriptions
 * only: nothing here is a program, a plan, or a claim about the user's training.
 */
data class Lift(
    val name: String,
    val monogram: String,
    val summary: String,
    /** Competition lift or assistance work. Factual, not a program. */
    val kind: String,
)

object Lifts {
    val catalog = listOf(
        Lift(
            name = "Snatch",
            monogram = "SN",
            summary = "Barbell from the floor to overhead in one movement.",
            kind = "Competition lift",
        ),
        Lift(
            name = "Clean and jerk",
            monogram = "CJ",
            summary = "Barbell to the shoulders, then overhead in two phases.",
            kind = "Competition lift",
        ),
        Lift(
            name = "Back squat",
            monogram = "BS",
            summary = "Barbell on the upper back, squat and stand.",
            kind = "Assistance lift",
        ),
        Lift(
            name = "Front squat",
            monogram = "FS",
            summary = "Barbell racked on the shoulders, squat and stand.",
            kind = "Assistance lift",
        ),
        Lift(
            name = "Power clean",
            monogram = "PC",
            summary = "Clean caught above the parallel, without a full squat.",
            kind = "Assistance lift",
        ),
        Lift(
            name = "Hang snatch",
            monogram = "HS",
            summary = "Snatch started from the hang rather than the floor.",
            kind = "Assistance lift",
        ),
        Lift(
            name = "Overhead press",
            monogram = "OP",
            summary = "Barbell pressed from the shoulders to overhead.",
            kind = "Assistance lift",
        ),
        Lift(
            name = "Push press",
            monogram = "PP",
            summary = "Overhead press driven by a short dip of the legs.",
            kind = "Assistance lift",
        ),
    )
}
