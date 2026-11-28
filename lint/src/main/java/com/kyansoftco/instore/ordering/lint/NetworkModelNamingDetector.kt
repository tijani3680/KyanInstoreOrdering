package com.kyansoftco.instore.ordering.lint

import com.android.tools.lint.client.api.UElementHandler
import com.android.tools.lint.detector.api.Category
import com.android.tools.lint.detector.api.Detector
import com.android.tools.lint.detector.api.Implementation
import com.android.tools.lint.detector.api.Issue
import com.android.tools.lint.detector.api.JavaContext
import com.android.tools.lint.detector.api.Scope
import com.android.tools.lint.detector.api.Severity
import org.jetbrains.uast.UClass
import org.jetbrains.uast.UElement

class NetworkModelNamingDetector : Detector(), Detector.UastScanner {

    // Instruct the lint engine to scan only class structures (UClass)
    override fun getApplicableUastTypes(): List<Class<out UElement>> = listOf(
        UClass::class.java
    )

    override fun createUastHandler(context: JavaContext): UElementHandler =
        object : UElementHandler() {
            override fun visitClass(node: UClass) {
                // 1. Explicitly cast the node to PsiElement to resolve Kotlin compiler overload ambiguity
                val psiElement = node.sourcePsi ?: node.javaPsi

                // 2. Extract the package name of the file currently being scanned
                val packageName = context.evaluator.getPackage(psiElement)?.qualifiedName ?: return

                // 3. Condition check: Is the file located inside the core network model package?
                if (packageName.contains("core.network.model")) {
                    val className = node.name ?: return

                    // 4. Condition check: Does the class name fail to start with the "Network" prefix?
                    if (!className.startsWith("Network")) {
                        // Report the error to Android Studio to highlight the class name
                        context.report(
                            issue = ISSUE,
                            scope = node as UElement, // Explicit cast to UElement to resolve compiler ambiguity
                            location = context.getNameLocation(node),
                            message = "The class '$className' is in the network module. Its name must start with 'Network' (e.g., NetworkUserResponse)."
                        )
                    }
                }
            }
        }

    companion object {
        @JvmField
        val ISSUE: Issue = Issue.create(
            id = "NetworkModelNaming",
            briefDescription = "Network model naming convention violation",
            explanation = "To maintain a clear separation between database models and network models, " +
                    "all classes inside the 'core.network.model' package must be prefixed with 'Network'. " +
                    "This ensures consistency across the project architecture.",
            category = Category.CORRECTNESS,
            priority = 8,
            severity = Severity.ERROR, // ERROR severity prevents the project from building until resolved
            implementation = Implementation(
                NetworkModelNamingDetector::class.java,
                Scope.JAVA_FILE_SCOPE
            )
        )
    }
}