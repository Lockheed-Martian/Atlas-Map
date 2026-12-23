package app.vela.ui

/** User-facing pages belong to this distribution. Vela still supplies the map services. */
internal object ProjectLinks {
    private const val SLUG = "Lockheed-Martian/Orestro-Maps"
    const val SITE = "https://orestro.com/orestro-maps/"
    const val REPO = "https://github.com/$SLUG"
    const val PRIVACY = "$REPO/blob/main/PRIVACY.md"
    fun release(version: String) = "$REPO/releases/tag/v$version"
    fun notes(version: String) = "https://api.github.com/repos/$SLUG/releases/tags/v$version"
}
