
package com.tijani.architecture.lint

import com.android.tools.lint.client.api.IssueRegistry
import com.android.tools.lint.client.api.Vendor
import com.android.tools.lint.detector.api.CURRENT_API

class LintIssueRegistry : IssueRegistry() {

    override val issues = listOf(
        DesignSystemDetector.ISSUE,
        NetworkModelNamingDetector.ISSUE
    )

    override val api: Int = CURRENT_API

    override val minApi: Int = 12

    override val vendor: Vendor = Vendor(
        vendorName = "Tijani Architecture Template",
        feedbackUrl = "https://github.com/tijani3680/TijaniArchitectureTemplate/issues",
        contact = "https://github.com/tijani3680/TijaniArchitectureTemplate",
    )
}
