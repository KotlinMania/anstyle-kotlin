// port-lint: source macros.rs
package ai.solace.tui.anstyle

private const val ESCAPE_TEMPLATE: String = "concat(\"\\x1B[\", \$(\$inner), *, \"m\")"

internal fun escape(inner: String = ""): String =
    ESCAPE_TEMPLATE.replace("\$inner", inner)
