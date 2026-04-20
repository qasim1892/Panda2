package com.au.formpanda.utils.enums

enum class AllowJobSubmissionStages(val stages: Int) {
    NEW(1), INSTALLATION_COMPLETION(4), FAILED_REC_REGISTRY(8), AUDIT_ISSUES(11)
}