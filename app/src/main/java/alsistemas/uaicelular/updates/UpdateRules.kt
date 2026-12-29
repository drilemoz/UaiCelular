package alsistemas.uaicelular.updates

/** Regras determinísticas usadas antes de qualquer download. */
object UpdateRules {
    private val versionTitle = Regex("(?m)^#\\s+\\d+\\.\\d+\\.\\d+")

    /** Mantém só o primeiro bloco de versão das notas publicadas. */
    fun latestNotes(notes: String): String {
        val titles = versionTitle.findAll(notes).take(2).toList()
        return (if (titles.size < 2) notes else notes.substring(0, titles[1].range.first)).trim()
    }

    const val REPOSITORY = "drilemoz/UaiCelular"
    const val PACKAGE = "alsistemas.uaicelular"
    const val MANIFEST_NAME = "uai-celular-update.json"
    const val MAX_APK_BYTES = 250L * 1024 * 1024
    val VALID_VERSION = Regex("[0-9]+\\.[0-9]+\\.[0-9]+(?:-(?:alpha|beta|rc)\\.[1-9][0-9]*)?")
    private val SHA256 = Regex("[0-9a-fA-F]{64}")

    fun alphaCodeFromTag(tag: String): Int? {
        val version = tag.removePrefix("v")
        if (!tag.startsWith("v") || !VALID_VERSION.matches(version) || "-alpha." !in version) return null
        return version.substringAfterLast('.').toIntOrNull()
    }

    fun apkName(version: String): String? = if (VALID_VERSION.matches(version))
        "UaiCelular-v$version.apk" else null

    fun isValidRelease(version: String, code: Int, currentCode: Int, sha256: String,
        packageName: String, stableSigned: Boolean, tag: String, assetName: String): Boolean =
        code > currentCode && code > 0 && code <= 2_100_000_000 &&
            VALID_VERSION.matches(version) &&
            (!version.contains("-alpha.") || version.substringAfterLast('.').toIntOrNull() == code) &&
            sha256.matches(SHA256) && packageName == PACKAGE && stableSigned &&
            tag == "v$version" && assetName == apkName(version)

    /** Bloqueia links arbitrários e domínios parecidos com GitHub. */
    fun allowedAssetUrl(url: String, tag: String, assetName: String): Boolean =
        url == "https://github.com/$REPOSITORY/releases/download/$tag/$assetName"
}
