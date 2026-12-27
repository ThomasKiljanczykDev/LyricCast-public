package dev.thomas_kiljanczyk.lyriccast.detekt

import dev.detekt.api.Config
import dev.detekt.api.Configuration
import dev.detekt.api.Entity
import dev.detekt.api.Finding
import dev.detekt.api.Rule
import dev.detekt.api.config
import org.jetbrains.kotlin.psi.KtImportDirective

/** Import bans for every source set; `style > ForbiddenImport` is limited to `commonMain`. */
class RestrictedImport(config: Config) :
    Rule(config, "This import has a project replacement.") {

    @Configuration("fully qualified names that must not be imported")
    private val imports: List<String> by config(emptyList<String>())

    override fun visitImportDirective(importDirective: KtImportDirective) {
        val name = importDirective.importedFqName?.asString() ?: return
        if (name in imports) {
            report(Finding(Entity.from(importDirective), "Import of $name is restricted."))
        }
    }
}
