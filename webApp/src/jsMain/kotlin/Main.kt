import kotlinx.browser.document

fun main() {
    val root = document.getElementById("app") ?: return
    root.textContent = "Aumo Web Kotlin/JS OK"
}
