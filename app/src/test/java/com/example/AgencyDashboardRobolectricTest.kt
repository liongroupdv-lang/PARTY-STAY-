package com.example

import android.content.Context
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.test.core.app.ApplicationProvider
import com.example.auth.AuthConfig
import com.example.data.demo.DemoPartyRepository
import com.example.data.demo.DemoSampleData
import com.example.data.model.AppConfig
import com.example.ui.screens.agency.AgencyDashboardScreen
import com.example.ui.screens.agency.AgencyMenuKey
import com.example.ui.theme.PartyStayTheme
import com.example.ui.viewmodel.PartyViewModel
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class AgencyDashboardRobolectricTest {

    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun `agency dashboard renders exact 11 menu cards, dynamic ID, no Dashboard card, and 100 percent blank Salary Targets`() {
        val agencies = DemoSampleData.initialAgencies()
        val ownerProfile = DemoSampleData.initialDemoProfiles().first { it.userId == AuthConfig.DEMO_AGENCY_UID }
        val activeAgency = agencies.first { it.id == "demo_agency_koko" }
        val hosts = DemoSampleData.initialAgencyHosts()["demo_agency_koko"].orEmpty()

        composeRule.setContent {
            PartyStayTheme {
                AgencyDashboardScreen(
                    currentProfile = ownerProfile,
                    allAgencies = agencies,
                    activeAgencyHosts = hosts,
                    agencyInvitations = DemoSampleData.initialAgencyInvitations(),
                    myInvitations = emptyList(),
                    hostRequests = DemoSampleData.initialAgencyHostRequests(),
                    withdrawals = DemoSampleData.initialAgencyWithdrawals(),
                    earnings = DemoSampleData.initialAgencyEarnings(),
                    transfers = DemoSampleData.initialAgencyTransfers(),
                    removals = emptyList(),
                    notices = DemoSampleData.initialAgencyNotices().filter { it.agencyId == activeAgency.id },
                    commissionBreakdown = emptyList(),
                    candidateState = PartyViewModel.AgencyCandidateState.Idle,
                    appConfig = AppConfig(),
                    onClose = {},
                    onOpenRankings = {},
                    onSelectAgency = {},
                    onCreateAgency = {},
                    onUpdateAgencyProfile = { _, _, _, _, _ -> },
                    onLookupCandidate = {},
                    onSendInvitation = { _, _, _ -> },
                    onRespondInvitation = { _, _ -> },
                    onAddHostDirectly = { _, _ -> },
                    onSubmitJoinRequest = { _, _ -> },
                    onReviewHostRequest = { _, _ -> },
                    onSubmitOwnerWithdrawal = { _, _, _, _, _ -> },
                    onRequestHostTransfer = { _, _, _, _ -> },
                    onRemoveHost = { _, _, _ -> },
                    onSaveNotice = { _, _, _, _, _ -> },
                    onDeleteNotice = { _, _ -> }
                )
            }
        }
        composeRule.waitForIdle()

        // 1. Dynamic Agency ID rendered in hero card
        composeRule.onNodeWithTag("agency_header_code", useUnmergedTree = true).assertIsDisplayed()
        composeRule.onAllNodesWithText("ID: 544558867", useUnmergedTree = true)[0].assertIsDisplayed()

        // 2. Exact 11 menu cards exist and NO "Dashboard" card exists
        assertEquals(11, AgencyMenuKey.entries.size)
        AgencyMenuKey.entries.forEach { menu ->
            composeRule.onNodeWithTag("agency_menu_${menu.key}", useUnmergedTree = true).performScrollTo().assertIsDisplayed()
        }
        assertEquals(0, composeRule.onAllNodesWithText("Dashboard", ignoreCase = true, useUnmergedTree = true).fetchSemanticsNodes().size)

        // 3. Salary Targets page MUST be 100% BLANK (topbar + empty canvas only)
        composeRule.onNodeWithTag("agency_menu_salary_targets", useUnmergedTree = true).performScrollTo().performClick()
        composeRule.waitUntil(timeoutMillis = 5_000) {
            composeRule.onAllNodesWithTag("agency_salary_targets_blank_page").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithTag("agency_salary_targets_blank_page").assertIsDisplayed()
        composeRule.onNodeWithText("Salary Targets").assertIsDisplayed()
        assertEquals(0, composeRule.onAllNodesWithText("Monthly Target", substring = true, ignoreCase = true).fetchSemanticsNodes().size)
        assertEquals(0, composeRule.onAllNodesWithText("Bonus", substring = true, ignoreCase = true).fetchSemanticsNodes().size)
        assertEquals(0, composeRule.onAllNodesWithText("Coins", substring = true, ignoreCase = true).fetchSemanticsNodes().size)
        assertEquals(0, composeRule.onAllNodesWithText("USD", substring = true, ignoreCase = true).fetchSemanticsNodes().size)
    }

    @Test
    fun `notice board enforces strict agency isolation and owner CRUD`() = runBlocking {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val repo = DemoPartyRepository(context)
        repo.resetAllDemoData()
        val mgr = repo.agencyManager

        // Owner of Koko (Tanim) sees ONLY Koko notices, NEVER Dragon Pulse notices
        val kokoNotices = mgr.observeIsolatedNotices(AuthConfig.DEMO_AGENCY_UID, "demo_agency_koko").first()
        assertTrue(kokoNotices.isNotEmpty())
        assertTrue(kokoNotices.all { it.agencyId == "demo_agency_koko" })
        assertFalse(kokoNotices.any { it.title.contains("Dragon Pulse") })

        // Unauthorized viewer (Tanim) observing Dragon Pulse agency receives empty list
        val crossAgencyAttempt = mgr.observeIsolatedNotices(AuthConfig.DEMO_AGENCY_UID, "demo_agency_dragon").first()
        assertTrue(crossAgencyAttempt.isEmpty())

        // Non-owner host cannot publish notice
        val nonOwnerPublish = mgr.publishNotice(
            actorUid = AuthConfig.DEMO_HOST_UID,
            agencyId = "demo_agency_koko",
            title = "Unauthorized",
            content = "Should fail",
            pinned = false
        )
        assertTrue(nonOwnerPublish.isFailure)

        // Verified Owner can publish, edit, and delete notice in their own agency
        val created = mgr.publishNotice(
            actorUid = AuthConfig.DEMO_AGENCY_UID,
            agencyId = "demo_agency_koko",
            title = "Weekend PK Bonus",
            content = "Extra 10% commission for Saturday PK rooms.",
            pinned = true
        ).getOrThrow()
        assertEquals("demo_agency_koko", created.agencyId)

        val updated = mgr.updateNotice(
            actorUid = AuthConfig.DEMO_AGENCY_UID,
            agencyId = "demo_agency_koko",
            noticeId = created.id,
            title = "Weekend PK Bonus Updated",
            content = "Updated bonus notice",
            pinned = false
        ).getOrThrow()
        assertEquals("Weekend PK Bonus Updated", updated.title)

        mgr.deleteNotice(AuthConfig.DEMO_AGENCY_UID, "demo_agency_koko", created.id).getOrThrow()
        assertFalse(mgr.observeIsolatedNotices(AuthConfig.DEMO_AGENCY_UID, "demo_agency_koko").first().any { it.id == created.id })
    }

    @Test
    fun `commission tiers, USD withdrawal threshold validation, and host removal preserving earnings`() = runBlocking {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val repo = DemoPartyRepository(context)
        repo.resetAllDemoData()
        val mgr = repo.agencyManager

        // 1. Commission tier computation matches Admin tiers
        val hosts = mgr.observeAllHostsForAgency("demo_agency_koko").first()
        val breakdown = mgr.computeCommissionRecords(hosts, AppConfig())
        val nehalRecord = breakdown.first { it.hostUserId == AuthConfig.DEMO_HOST_UID }
        assertEquals(8, nehalRecord.applicableCommissionPct) // 28,675 coins qualifies for Gold Partner 8% tier

        // 2. Owner USD withdrawal below minimum threshold fails
        val belowMin = mgr.submitAgencyOwnerWithdrawal(
            actorUid = AuthConfig.DEMO_AGENCY_UID,
            agencyId = "demo_agency_koko",
            amountUsdCents = 200L, // $2.00 < default $10.00 min
            payoutMethod = "USDT",
            payoutDestination = "TXyZ12345678",
            note = "Too low"
        )
        assertTrue(belowMin.isFailure)

        // Valid USD withdrawal + Admin approval deducts available agency USD balance atomically
        val beforeBalance = repo.observeAgencies().first().first { it.id == "demo_agency_koko" }.availableBalanceUsdCents
        val validWd = mgr.submitAgencyOwnerWithdrawal(
            actorUid = AuthConfig.DEMO_AGENCY_UID,
            agencyId = "demo_agency_koko",
            amountUsdCents = 2500L,
            payoutMethod = "USDT",
            payoutDestination = "TXyZ12345678",
            note = "Monthly owner payout"
        ).getOrThrow()
        mgr.adminReviewAgencyOwnerWithdrawal(AuthConfig.DEMO_ADMIN_UID, validWd.id, approve = true).getOrThrow()
        val afterBalance = repo.observeAgencies().first().first { it.id == "demo_agency_koko" }.availableBalanceUsdCents
        assertEquals(beforeBalance - 2500L, afterBalance)

        // 3. Removing a host preserves their historical earnedCoins in immutable AgencyHostRemoval audit record
        val hostPakhi = hosts.first { it.userId == "demo_user_pakhi" }
        val removal = mgr.removeHostFromAgency(
            actorUid = AuthConfig.DEMO_AGENCY_UID,
            agencyId = "demo_agency_koko",
            hostUid = "demo_user_pakhi",
            reason = "Mutual schedule release"
        ).getOrThrow()
        assertEquals(hostPakhi.earnedCoins, removal.preservedEarningsCoins)
        val pakhiAfter = mgr.observeAllHostsForAgency("demo_agency_koko").first().first { it.userId == "demo_user_pakhi" }
        assertFalse(pakhiAfter.active)
        assertEquals("removed", pakhiAfter.status)
    }
}
