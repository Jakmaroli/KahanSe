package com.jakmaroli.kahanse.ui

/**
 * Example calls and complaints from the V3 design. The screens that use them show a SAMPLE tag
 * until call tagging, the linker and complaints (Tasks 9–17) supply real ones.
 */
enum class CaseVerdict { Traced, NeverGiven }

data class TimelineEvent(val time: String, val title: String, val detail: String, val kind: Kind) {
    enum class Kind { Disclosure, ThisCall, OtherCall }
}

data class SampleCase(
    val id: String,
    val whenLabel: String,
    val time: String,
    val category: String,
    val company: String,
    val verdict: CaseVerdict,
    val summary: String,
    val maskedNumber: String,
    val minutesAfter: Int?,
    val reporters: Int,
    val timeline: List<TimelineEvent>,
    val smsBody: String
)

object Samples {
    val gharwala = SampleCase(
        id = "gharwala",
        whenLabel = "11:02",
        time = "11:02",
        category = "Property",
        company = "Gharwala Homes",
        verdict = CaseVerdict.Traced,
        summary = "From Gharwala Homes, 48 min after you gave it",
        maskedNumber = "+91 98•• ••• 210",
        minutesAfter = 48,
        reporters = 12,
        timeline = listOf(
            TimelineEvent("10:14", "You signed up on a property website", "OTP from JM-GHRWLA-S, Gharwala Homes", TimelineEvent.Kind.Disclosure),
            TimelineEvent("11:02", "Property call · this one", "+91 98•• ••• 210, you tagged it Property", TimelineEvent.Kind.ThisCall),
            TimelineEvent("12:40", "Another property call", "+91 70•• ••• 884", TimelineEvent.Kind.OtherCall)
        ),
        smsBody = "Real estate promo call, 98XXXXX210, 10/12/26"
    )

    val paisaturant = SampleCase(
        id = "paisaturant",
        whenLabel = "Yesterday",
        time = "16:45",
        category = "Loan",
        company = "PaisaTurant Loans",
        verdict = CaseVerdict.NeverGiven,
        summary = "PaisaTurant Loans has no record of you",
        maskedNumber = "+91 88•• ••• 507",
        minutesAfter = null,
        reporters = 4,
        timeline = listOf(
            TimelineEvent("9 Nov", "First ad from PaisaTurant Loans", "AD-PSTRNT-P, no OTP, bill or receipt", TimelineEvent.Kind.Disclosure),
            TimelineEvent("16:45", "Loan call · this one", "+91 88•• ••• 507, you tagged it Loan or card", TimelineEvent.Kind.ThisCall)
        ),
        smsBody = "Loan promo call, 88XXXXX507, 16/12/26"
    )

    val cases = listOf(gharwala, paisaturant)

    fun case(id: String) = cases.firstOrNull { it.id == id } ?: gharwala

    data class Complaint(val caseId: String, val title: String, val sent: String, val day: Int, val of: Int)

    val complaints = listOf(Complaint("gharwala", "Property call · 98XXXXX210", "10 Dec", 3, 5))
}
