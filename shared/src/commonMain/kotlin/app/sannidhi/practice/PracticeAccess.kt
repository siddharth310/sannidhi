package app.sannidhi.practice

/** The player reads practice through this. Application code sets it at startup. */
object PracticeAccess {
    var repository: (() -> PracticeRepository?)? = null
}
