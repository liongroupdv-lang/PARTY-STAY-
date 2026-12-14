package com.example

import android.content.Context
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performScrollToIndex
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.test.performTextClearance
import androidx.compose.ui.test.performTextInput
import androidx.test.core.app.ApplicationProvider
import com.example.auth.AuthConfig
import com.example.data.model.AppConfig
import com.example.data.model.DiamondTransactionStatus
import com.example.data.model.OfflineSeller
import com.example.data.model.RechargePaymentMethod
import com.example.ui.navigation.Routes
import kotlinx.coroutines.flow.first
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.text.NumberFormat
import java.util.Locale

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

    @get:Rule
    val composeRule = createAndroidComposeRule<MainActivity>()

    @Test
    fun `read string from context`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val appName = context.getString(R.string.app_name)
        assertEquals("Party Stay", appName)
    }

    @Test
    fun `home page supports live pulse, country sorting, search, rankings, room creation, and minimize`() {
        composeRule.waitUntil(timeoutMillis = 8_000) {
            composeRule.onAllNodesWithText("Bangladesh Rooms (Your Country)").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.waitForIdle()

        // Home opens directly in Demo Mode with LIVE pulse badges on active cards
        composeRule.onNodeWithTag("home_demo_badge").assertIsDisplayed()
        composeRule.onNodeWithTag("home_search_button").assertIsDisplayed()
        composeRule.onNodeWithTag("home_create_room_button").assertIsDisplayed()
        composeRule.onNodeWithTag("home_ranking_button").assertIsDisplayed()
        composeRule.onNodeWithTag("country_filter_all").assertIsDisplayed()
        composeRule.onNodeWithTag("home_list").performScrollToIndex(4)
        composeRule.onNodeWithTag("room_top_frame_1", useUnmergedTree = true).assertIsDisplayed()
        composeRule.onNodeWithTag("room_live_badge_demo_room_royal", useUnmergedTree = true).assertIsDisplayed()
        composeRule.onNodeWithTag("home_list").performScrollToIndex(6)
        composeRule.onNodeWithTag("room_top_frame_5", useUnmergedTree = true).assertIsDisplayed()
        assertEquals(0, composeRule.onAllNodesWithTag("room_top_frame_6", useUnmergedTree = true).fetchSemanticsNodes().size)
        composeRule.onNodeWithTag("home_list").performScrollToIndex(0)

        // Country-based room sorting
        composeRule.onNodeWithTag("country_filter_India").performClick()
        composeRule.waitUntil(timeoutMillis = 5_000) {
            composeRule.onAllNodesWithText("India Rooms").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithText("India Rooms").assertIsDisplayed()
        composeRule.onNodeWithTag("country_filter_all").performClick()
        composeRule.waitForIdle()

        // Exact User ID Search flow (Match + Not Found)
        composeRule.onNodeWithTag("home_search_button").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("search_user_id_input").performScrollTo().performTextInput("821020850")
        composeRule.onNodeWithTag("search_submit_button").performScrollTo().performClick()
        composeRule.waitUntil(timeoutMillis = 5_000) {
            composeRule.onAllNodesWithTag("search_result_card").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithTag("search_result_card").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithTag("search_result_username", useUnmergedTree = true).assertIsDisplayed()
        composeRule.onNodeWithText("Pakhi", useUnmergedTree = true).assertIsDisplayed()
        composeRule.onNodeWithText("ID 821020850", useUnmergedTree = true).assertIsDisplayed()

        composeRule.onNodeWithTag("search_user_id_input").performScrollTo().performTextClearance()
        composeRule.onNodeWithTag("search_user_id_input").performTextInput("999999999")
        composeRule.onNodeWithTag("search_submit_button").performScrollTo().performClick()
        composeRule.waitUntil(timeoutMillis = 5_000) {
            composeRule.onAllNodesWithTag("search_not_found_text").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithText("User Not Found").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithTag("search_back_button").performScrollTo().performClick()
        composeRule.waitForIdle()

        // 5-Category Ranking Screen
        composeRule.onNodeWithTag("home_ranking_button").performClick()
        composeRule.waitForIdle()
        listOf("game", "room", "gifting", "gift_send", "agency").forEachIndexed { idx, tag ->
            composeRule.onNodeWithTag("ranking_tabs_row").performScrollToIndex(idx)
            composeRule.onNodeWithTag("ranking_tab_$tag").performClick()
            composeRule.waitUntil(timeoutMillis = 5_000) {
                composeRule.onAllNodesWithTag("ranking_row_${tag}_1").fetchSemanticsNodes().isNotEmpty()
            }
            composeRule.onNodeWithTag("ranking_row_${tag}_1").performScrollTo().assertIsDisplayed()
        }
        composeRule.onNodeWithTag("ranking_back_button").performScrollTo().performClick()
        composeRule.waitForIdle()

        // Create Room (+) flow automatically opens the created room & minimizing shows it on Home
        composeRule.onNodeWithTag("home_create_room_button").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("create_room_list").performScrollToIndex(2)
        composeRule.onNodeWithTag("create_room_name_input").performScrollTo().performTextClearance()
        composeRule.onNodeWithTag("create_room_name_input").performTextInput("Test Sky Party")
        composeRule.onNodeWithTag("create_room_list").performScrollToIndex(4)
        composeRule.onNodeWithTag("create_room_submit_button").performClick()

        // Auto-opened Voice Room shows created title & defaults to 40 Seats (0..39)
        composeRule.waitUntil(timeoutMillis = 5_000) {
            composeRule.onAllNodesWithTag("room_40_seats_section").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithText("Test Sky Party", useUnmergedTree = true).assertIsDisplayed()
        composeRule.onNodeWithText("PARTY STAY • 40 Seats", useUnmergedTree = true).assertIsDisplayed()
        composeRule.onNodeWithTag("mic_seat_0", useUnmergedTree = true).assertIsDisplayed()
        composeRule.onNodeWithTag("mic_seat_39", useUnmergedTree = true).performScrollTo().assertIsDisplayed()
        assertEquals(0, composeRule.onAllNodesWithTag("mic_seat_40", useUnmergedTree = true).fetchSemanticsNodes().size)

        // Minimize Room -> Floating mini-player + Home Card visible
        composeRule.onNodeWithTag("room_more_button").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("menu_minimize_room").performClick()
        composeRule.waitUntil(timeoutMillis = 5_000) {
            composeRule.onAllNodesWithTag("minimized_room_miniplayer").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithTag("minimized_room_miniplayer").assertIsDisplayed()
        composeRule.onNodeWithTag("home_list").performScrollToIndex(4)
        composeRule.waitUntil(timeoutMillis = 5_000) {
            composeRule.onAllNodesWithText("Test Sky Party").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onAllNodesWithText("Test Sky Party")[0].assertIsDisplayed()
        composeRule.onNodeWithTag("miniplayer_close_button").performClick()
        composeRule.waitForIdle()

        // Bottom Navigation across main modules (Party, Game/Hub, Me -> Settings)
        composeRule.onNodeWithTag("nav_tab_${Routes.HUB}").performClick()
        composeRule.onNodeWithText("Social Hub").assertIsDisplayed()

        composeRule.onNodeWithTag("nav_tab_${Routes.PROFILE}").performClick()
        composeRule.onNodeWithTag("profile_settings_button").performClick()
        composeRule.onNodeWithText("Settings & Demo Lab").assertIsDisplayed()
    }

    @Test
    fun `live room supports 40 seats, owner seat 0, admin crown badge lifecycle, share, and close`() {
        composeRule.waitUntil(timeoutMillis = 8_000) {
            composeRule.onAllNodesWithText("Bangladesh Rooms (Your Country)").fetchSemanticsNodes().isNotEmpty()
        }

        // 1. Open demo_room_royal: Seat 0 = Nehal (Owner), Seat 1 = Sadiya (Admin), Seat 2 = Fatema (Premium), Seat 3 = Pakhi (User)
        composeRule.onNodeWithTag("home_list").performScrollToIndex(4)
        composeRule.onNodeWithTag("room_card_demo_room_royal").performClick()
        composeRule.waitUntil(timeoutMillis = 5_000) {
            composeRule.onAllNodesWithTag("room_40_seats_section").fetchSemanticsNodes().isNotEmpty()
        }

        // Room Admin crown appears on Owner Seat 0 & Sadiya Seat 1, NOT Fatema Seat 2 or Pakhi Seat 3
        composeRule.onNodeWithTag("seat_admin_badge_0", useUnmergedTree = true).assertIsDisplayed()
        composeRule.onNodeWithTag("seat_admin_badge_1", useUnmergedTree = true).assertIsDisplayed()
        assertEquals(0, composeRule.onAllNodesWithTag("seat_admin_badge_2", useUnmergedTree = true).fetchSemanticsNodes().size)
        assertEquals(0, composeRule.onAllNodesWithTag("seat_admin_badge_3", useUnmergedTree = true).fetchSemanticsNodes().size)
        composeRule.onNodeWithTag("seat_premium_badge_2", useUnmergedTree = true).assertIsDisplayed()

        // 2. Host assigns Fatema (Seat 2) as Room Admin -> crown badge appears on Seat 2
        composeRule.onNodeWithTag("mic_seat_2").performClick()
        composeRule.waitUntil(timeoutMillis = 5_000) {
            composeRule.onAllNodesWithTag("user_sheet_toggle_admin_button").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithTag("user_sheet_toggle_admin_button").performScrollTo().performClick()
        composeRule.waitUntil(timeoutMillis = 5_000) {
            composeRule.onAllNodesWithTag("seat_admin_badge_2", useUnmergedTree = true).fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithTag("seat_admin_badge_2", useUnmergedTree = true).assertIsDisplayed()

        // 3. Host removes Sadiya (Seat 1) from Room Admin -> crown badge disappears from Seat 1
        composeRule.onNodeWithTag("mic_seat_1").performClick()
        composeRule.waitUntil(timeoutMillis = 5_000) {
            composeRule.onAllNodesWithTag("user_sheet_toggle_admin_button").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithTag("user_sheet_toggle_admin_button").performScrollTo().performClick()
        composeRule.waitUntil(timeoutMillis = 5_000) {
            composeRule.onAllNodesWithTag("seat_admin_badge_1", useUnmergedTree = true).fetchSemanticsNodes().isEmpty()
        }
        assertEquals(0, composeRule.onAllNodesWithTag("seat_admin_badge_1", useUnmergedTree = true).fetchSemanticsNodes().size)

        // 4. Test Header Share Button + Copy Link
        composeRule.onNodeWithTag("room_share_header_button").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("room_share_dialog").assertIsDisplayed()
        composeRule.onNodeWithTag("share_copy_link_button").performClick()
        composeRule.onNodeWithText("Link Copied!").assertIsDisplayed()
        composeRule.onNodeWithText("Done").performClick()
        composeRule.waitForIdle()

        // 5. Minimize & Restore room
        composeRule.onNodeWithTag("room_more_button").performClick()
        composeRule.onNodeWithTag("menu_minimize_room").performClick()
        composeRule.waitUntil(timeoutMillis = 5_000) {
            composeRule.onAllNodesWithTag("minimized_room_miniplayer").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithTag("minimized_room_miniplayer").performClick()
        composeRule.waitUntil(timeoutMillis = 5_000) {
            composeRule.onAllNodesWithTag("room_40_seats_section").fetchSemanticsNodes().isNotEmpty()
        }
        // Minimize again and leave cleanly via miniplayer X button
        composeRule.onNodeWithTag("room_more_button").performClick()
        composeRule.onNodeWithTag("menu_minimize_room").performClick()
        composeRule.waitUntil(timeoutMillis = 5_000) {
            composeRule.onAllNodesWithTag("miniplayer_close_button").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithTag("miniplayer_close_button").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("home_list").performScrollToIndex(0)

        // 6. Create a new 40-Seat Room and verify Host Seat Switching (Seat 5 -> Seat 10) while Seat 0 stays Owner
        composeRule.onNodeWithTag("home_create_room_button").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("create_room_list").performScrollToIndex(2)
        composeRule.onNodeWithTag("create_room_name_input").performScrollTo().performTextClearance()
        composeRule.onNodeWithTag("create_room_name_input").performTextInput("Mega 40 Room")
        composeRule.onNodeWithTag("create_room_list").performScrollToIndex(4)
        composeRule.onNodeWithTag("create_room_submit_button").performClick()

        composeRule.waitUntil(timeoutMillis = 5_000) {
            composeRule.onAllNodesWithTag("room_40_seats_section").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithText("PARTY STAY • 40 Seats", useUnmergedTree = true).assertIsDisplayed()

        // Tapping empty Seat 5 opens Join Seat Confirmation modal -> Confirm moves Owner from Seat 0 to Seat 5 cleanly
        composeRule.onNodeWithTag("mic_seat_5").performScrollTo().performClick()
        composeRule.waitUntil(timeoutMillis = 5_000) {
            composeRule.onAllNodesWithTag("confirm_join_seat_button").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithTag("confirm_join_seat_button").performClick()
        composeRule.waitUntil(timeoutMillis = 5_000) {
            composeRule.onAllNodesWithText("Tap to Join", useUnmergedTree = true).fetchSemanticsNodes().isNotEmpty()
        }

        // Tapping empty Seat 10 moves Nehal cleanly to Seat 10
        composeRule.onNodeWithTag("mic_seat_10").performScrollTo().performClick()
        composeRule.waitUntil(timeoutMillis = 5_000) {
            composeRule.onAllNodesWithTag("confirm_join_seat_button").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithTag("confirm_join_seat_button").performClick()
        composeRule.waitForIdle()
        assertTrue(composeRule.onAllNodesWithText("Nehal (Demo)", useUnmergedTree = true).fetchSemanticsNodes().isNotEmpty())

        // 7. Close Room via Three-Dot Menu returns cleanly to Home
        composeRule.onNodeWithTag("room_more_button").performClick()
        composeRule.onNodeWithTag("menu_close_room").performClick()
        composeRule.waitUntil(timeoutMillis = 5_000) {
            composeRule.onAllNodesWithTag("home_list").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithTag("home_list").assertIsDisplayed()
    }

    @Test
    fun `dynamic role cards sync from Mother Admin panel, enforce backend security, and glory tab matches badge and vehicle collections`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val repo = com.example.data.demo.DemoPartyRepository(context)

        // 1. Backend Security Verification: non-admin & self-assignment must fail
        kotlinx.coroutines.runBlocking {
            val nonAdminAttempt = repo.assignUserRoles(
                actorUid = com.example.auth.AuthConfig.DEMO_HOST_UID,
                targetUid = "demo_user_pakhi",
                requestedRoles = listOf("Super Admin")
            )
            assertEquals(true, nonAdminAttempt.isFailure)

            val selfAssignAttempt = repo.assignUserRoles(
                actorUid = com.example.auth.AuthConfig.DEMO_ADMIN_UID,
                targetUid = com.example.auth.AuthConfig.DEMO_ADMIN_UID,
                requestedRoles = listOf("Seller")
            )
            assertEquals(true, selfAssignAttempt.isFailure)
        }

        // 2. Navigate to Me (Profile) -> initially Nehal has ONLY Host role card (never all 9!)
        composeRule.waitUntil(timeoutMillis = 8_000) {
            composeRule.onAllNodesWithTag("nav_tab_${Routes.PROFILE}").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithTag("nav_tab_${Routes.PROFILE}").performClick()
        composeRule.waitUntil(timeoutMillis = 5_000) {
            composeRule.onAllNodesWithTag("profile_lazy_list").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithTag("profile_lazy_list").performScrollToIndex(2)
        composeRule.waitUntil(timeoutMillis = 5_000) {
            composeRule.onAllNodesWithTag("profile_role_card_Host", useUnmergedTree = true).fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithTag("profile_role_card_Host", useUnmergedTree = true).performScrollTo().assertIsDisplayed()
        assertEquals(0, composeRule.onAllNodesWithTag("profile_role_card_Agency", useUnmergedTree = true).fetchSemanticsNodes().size)
        assertEquals(0, composeRule.onAllNodesWithTag("profile_role_card_Seller", useUnmergedTree = true).fetchSemanticsNodes().size)
        assertEquals(0, composeRule.onAllNodesWithTag("profile_role_card_Super Admin", useUnmergedTree = true).fetchSemanticsNodes().size)

        // 3. Scroll to Switcher -> Verify Glory Tab shows Badge & Vehicle Collections + See All dialogs (NO Profile tab content)
        composeRule.onNodeWithTag("profile_lazy_list").performScrollToIndex(1)
        composeRule.onNodeWithTag("profile_tab_glory").performClick()
        composeRule.onNodeWithTag("profile_lazy_list").performScrollToIndex(2)
        composeRule.waitUntil(timeoutMillis = 5_000) {
            composeRule.onAllNodesWithTag("glory_badge_collection_card").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithTag("glory_badge_collection_card").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithTag("glory_vehicle_collection_card").performScrollTo().assertIsDisplayed()
        assertEquals(0, composeRule.onAllNodesWithTag("profile_tab_content").fetchSemanticsNodes().size)

        composeRule.onNodeWithTag("glory_badges_see_all").performScrollTo().performClick()
        composeRule.onNodeWithTag("glory_badges_dialog").assertIsDisplayed()
        composeRule.onNodeWithText("Close").performClick()

        composeRule.onNodeWithTag("glory_vehicles_see_all").performScrollTo().performClick()
        composeRule.onNodeWithTag("glory_vehicles_dialog").assertIsDisplayed()
        composeRule.onNodeWithText("Close").performClick()

        // 4. Switch to Mother Admin -> open Admin Panel -> assign Agency & Seller to Nehal, remove Host
        composeRule.onNodeWithTag("profile_lazy_list").performScrollToIndex(0)
        composeRule.onNodeWithTag("profile_settings_button").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("settings_persona_admin").performScrollTo().performClick()
        // Persona switch resets navigation to Home for the Mother Admin account
        composeRule.waitUntil(timeoutMillis = 5_000) {
            composeRule.onAllNodesWithTag("nav_tab_${Routes.PROFILE}").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithTag("nav_tab_${Routes.PROFILE}").performClick()
        composeRule.waitUntil(timeoutMillis = 5_000) {
            composeRule.onAllNodesWithTag("profile_settings_button").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithTag("profile_settings_button").performClick()
        composeRule.waitUntil(timeoutMillis = 5_000) {
            composeRule.onAllNodesWithTag("settings_open_admin_button").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithTag("settings_open_admin_button").performScrollTo().performClick()
        composeRule.waitUntil(timeoutMillis = 10_000) {
            composeRule.onAllNodesWithTag("admin_back_button").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.waitUntil(timeoutMillis = 10_000) {
            runCatching {
                composeRule.onNodeWithTag("admin_lazy_list")
                    .performScrollToNode(hasTestTag("admin_manage_user_${com.example.auth.AuthConfig.DEMO_HOST_UID}"))
                true
            }.getOrDefault(false)
        }
        composeRule.onNodeWithTag("admin_manage_user_${com.example.auth.AuthConfig.DEMO_HOST_UID}").performClick()
        composeRule.waitForIdle()

        // Toggle Host OFF, Seller ON, Agency ON
        composeRule.onNodeWithTag("admin_role_toggle_Host").performClick()
        composeRule.onNodeWithTag("admin_role_toggle_Seller").performClick()
        composeRule.onNodeWithTag("admin_role_toggle_Agency").performClick()
        composeRule.onNodeWithTag("admin_manage_apply_button").performClick()
        composeRule.waitForIdle()

        // 5. Return to Settings -> switch back to Nehal -> Profile now dynamically shows ONLY Seller & Agency!
        composeRule.onNodeWithTag("admin_back_button").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("settings_persona_host").performScrollTo().performClick()
        composeRule.waitUntil(timeoutMillis = 5_000) {
            composeRule.onAllNodesWithTag("nav_tab_${Routes.PROFILE}").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithTag("nav_tab_${Routes.PROFILE}").performClick()
        composeRule.waitUntil(timeoutMillis = 5_000) {
            composeRule.onAllNodesWithTag("profile_lazy_list").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithTag("profile_lazy_list").performScrollToIndex(2)
        composeRule.waitUntil(timeoutMillis = 5_000) {
            composeRule.onAllNodesWithTag("profile_role_card_Agency", useUnmergedTree = true).fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithTag("profile_role_card_Agency", useUnmergedTree = true).performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithTag("profile_role_card_Seller", useUnmergedTree = true).performScrollTo().assertIsDisplayed()
        assertEquals(0, composeRule.onAllNodesWithTag("profile_role_card_Host", useUnmergedTree = true).fetchSemanticsNodes().size)
        assertEquals(0, composeRule.onAllNodesWithTag("profile_role_card_Manager", useUnmergedTree = true).fetchSemanticsNodes().size)
        assertEquals(0, composeRule.onAllNodesWithTag("profile_role_card_CS", useUnmergedTree = true).fetchSemanticsNodes().size)
    }

    @Test
    fun `welcome reward popup shows only for newly registered users, claims days 1-7 sequentially, and enforces anti-abuse rules`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val repo = com.example.data.demo.DemoPartyRepository(context)

        composeRule.waitUntil(timeoutMillis = 8_000) {
            composeRule.onAllNodesWithText("Bangladesh Rooms (Your Country)").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.waitForIdle()

        // 1. Existing seeded user (DEMO_HOST_UID) must NOT see the Welcome Reward popup or pill
        assertEquals(0, composeRule.onAllNodesWithTag("welcome_reward_popup").fetchSemanticsNodes().size)
        assertEquals(0, composeRule.onAllNodesWithTag("home_welcome_reward_button").fetchSemanticsNodes().size)
        kotlinx.coroutines.runBlocking {
            val existingUserAttempt = repo.claimWelcomeRewardDay(com.example.auth.AuthConfig.DEMO_HOST_UID)
            assertEquals(true, existingUserAttempt.isFailure)
        }

        // 2. Register a brand-new user via Me -> Settings -> Register New Account
        composeRule.onNodeWithTag("nav_tab_${Routes.PROFILE}").performClick()
        composeRule.waitUntil(timeoutMillis = 5_000) {
            composeRule.onAllNodesWithTag("profile_settings_button").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithTag("profile_settings_button").performClick()
        composeRule.waitUntil(timeoutMillis = 5_000) {
            composeRule.onAllNodesWithTag("settings_register_new_user_button").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithTag("settings_register_new_user_button").performScrollTo().performClick()
        composeRule.waitUntil(timeoutMillis = 5_000) {
            composeRule.onAllNodesWithTag("register_nickname_input").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithTag("register_nickname_input").performTextInput("Star Newcomer")
        composeRule.onNodeWithTag("register_submit_button").performClick()

        // 3. First login of the new user automatically displays the Party Stay 7-Day Welcome Reward popup
        composeRule.waitUntil(timeoutMillis = 8_000) {
            composeRule.onAllNodesWithTag("welcome_reward_popup").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithTag("welcome_reward_popup").assertIsDisplayed()
        (1..7).forEach { day ->
            composeRule.onNodeWithTag("welcome_day_card_$day").performScrollTo().assertIsDisplayed()
        }

        // 4. Click "Sign In" to claim Day 1 Coins (+1,000)
        composeRule.onNodeWithTag("welcome_reward_claim_button").performScrollTo().performClick()
        composeRule.waitUntil(timeoutMillis = 5_000) {
            composeRule.onAllNodesWithTag("welcome_day_claimed_1", useUnmergedTree = true).fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithTag("welcome_day_card_1").performScrollTo()
        composeRule.onNodeWithTag("welcome_day_claimed_1", useUnmergedTree = true).assertIsDisplayed()
        composeRule.onNodeWithTag("welcome_claim_celebration").performScrollTo().assertIsDisplayed()

        // Close popup -> Home displays 7D GIFT shortcut pill for eligible active user
        composeRule.onNodeWithTag("welcome_reward_close_button").performScrollTo().performClick()
        composeRule.waitUntil(timeoutMillis = 5_000) {
            composeRule.onAllNodesWithTag("welcome_reward_popup").fetchSemanticsNodes().isEmpty()
        }
        composeRule.onNodeWithTag("home_welcome_reward_button").assertIsDisplayed()

        // 5. Verify backend security, balances, duplicate protection, sequential unlock Days 2-7, program end & anti-farm cap
        kotlinx.coroutines.runBlocking {
            val allProfiles = repo.observeAllProfiles().first()
            val newProfile = allProfiles.first { it.nickname == "Star Newcomer" }
            val newUid = newProfile.userId

            val accountAfterDay1 = repo.observeAccount(newUid).first()!!
            assertEquals(2000L, accountAfterDay1.coins) // 1000 starter + 1000 Day 1 reward

            // Duplicate Day 1 / premature Day 2 claim must fail on backend
            val prematureDay2 = repo.claimWelcomeRewardDay(newUid)
            assertEquals(true, prematureDay2.isFailure)

            // Unlock & claim Days 2..7 sequentially across days
            val progress0 = repo.observeWelcomeProgress(newUid).first()!!
            val regTime = progress0.registeredAtMillis
            val oneDayMs = com.example.data.model.WelcomeRewardProgress.ONE_DAY_MILLIS

            for (day in 2..7) {
                val claimResult = repo.claimWelcomeRewardDay(
                    uid = newUid,
                    nowMillis = regTime + (day - 1) * oneDayMs + 1_000L
                )
                assertEquals("Day $day should succeed", true, claimResult.isSuccess)
                assertEquals(day, claimResult.getOrThrow().dayNumber)
            }

            // Program ends permanently after Day 7 -> any further attempt fails
            val day8Attempt = repo.claimWelcomeRewardDay(
                uid = newUid,
                nowMillis = regTime + 7 * oneDayMs + 1_000L
            )
            assertEquals(true, day8Attempt.isFailure)

            val finalProgress = repo.observeWelcomeProgress(newUid).first()!!
            assertEquals(true, finalProgress.completed)
            assertEquals((1..7).toList(), finalProgress.claimedDays)

            val finalAccount = repo.observeAccount(newUid).first()!!
            // 1000 starter + 1000 (D1) + 250 (D3) + 5000 (D7) = 7250 Coins; 100 starter + 1000 (D7) = 1100 Diamonds
            assertEquals(7250L, finalAccount.coins)
            assertEquals(1100L, finalAccount.diamonds)

            val inv = repo.observeInventory(newUid).first()
            assertEquals(true, inv.any { it.itemId == "frame_neon_fox" && it.expiresAtMillis > regTime })
            assertEquals(true, inv.any { it.itemId == "gift_red_packet" })
            assertEquals(true, inv.any { it.itemId == "veh_phantom_gt" && it.expiresAtMillis > regTime })
            assertEquals(true, inv.any { it.itemId == "veh_cyber_moto" && it.expiresAtMillis > regTime })
            assertEquals(true, inv.any { it.itemId == "veh_royal_dragon" && it.expiresAtMillis > regTime })

            // Anti-farm device cap check: once MAX_WELCOME_TRACKS_PER_DEVICE tracks exist on one device, extra registrations are ineligible
            val testDeviceId = "anti_farm_device_01"
            val country = com.example.data.model.PartyStayCatalogDefaults.countries.first()
            repeat(com.example.data.demo.DemoPartyRepository.MAX_WELCOME_TRACKS_PER_DEVICE) { idx ->
                val p = repo.registerNewUserAccount("DeviceUser$idx", country, "male", deviceInstallId = testDeviceId).getOrThrow()
                val acc = repo.observeAccount(p.userId).first()!!
                assertEquals(true, acc.welcomeRewardEligible)
            }
            val farmedUser = repo.registerNewUserAccount("FarmAttempt", country, "male", deviceInstallId = testDeviceId).getOrThrow()
            val farmedAcc = repo.observeAccount(farmedUser.userId).first()!!
            assertEquals(false, farmedAcc.welcomeRewardEligible)
            assertEquals(true, repo.claimWelcomeRewardDay(farmedUser.userId, deviceInstallId = testDeviceId).isFailure)
        }
    }

    @Test
    fun `global iso country flag bar supports all countries with search and room entrance banner shows avatar and welcome level`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val repo = com.example.data.demo.DemoPartyRepository(context)

        // 1. Verify full ISO 3166-1 alpha-2 country dataset (240+ countries), BD/IN/PK priority, then alphabetical
        val allCountries = com.example.data.model.GlobalCountryCatalog.allCountries
        assertEquals(true, allCountries.size >= 240)
        assertEquals(listOf("BD", "IN", "PK"), allCountries.take(3).map { it.isoCode })
        val remainingNames = allCountries.drop(3).map { it.name.lowercase() }
        assertEquals(remainingNames.sorted(), remainingNames)
        assertEquals("🇯🇵", com.example.data.model.GlobalCountryCatalog.flagForCountry("Japan", "JP"))
        assertEquals("🇧🇷", com.example.data.model.GlobalCountryCatalog.flagForCountry("Brazil", "BR"))

        composeRule.waitUntil(timeoutMillis = 8_000) {
            composeRule.onAllNodesWithText("Bangladesh Rooms (Your Country)").fetchSemanticsNodes().isNotEmpty()
        }

        // 2. Verify ALL + BD, IN, PK circular flags bar + tooltip label on tap
        composeRule.onNodeWithTag("country_filter_all").assertIsDisplayed()
        composeRule.onNodeWithTag("country_flags_row").assertIsDisplayed()
        composeRule.onNodeWithTag("country_filter_Bangladesh").assertIsDisplayed()
        composeRule.onNodeWithTag("country_filter_India").performClick()
        composeRule.waitUntil(timeoutMillis = 5_000) {
            composeRule.onAllNodesWithTag("country_selected_tooltip").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithTag("country_selected_tooltip").assertIsDisplayed()
        composeRule.onNodeWithText("India (IN)", useUnmergedTree = true).assertIsDisplayed()
        composeRule.onNodeWithText("India Rooms").assertIsDisplayed()

        // 3. Global Country Search finds any country worldwide (e.g., Japan / JP) & updates Home filter + tooltip
        composeRule.onNodeWithTag("country_filter_more").performClick()
        composeRule.waitUntil(timeoutMillis = 5_000) {
            composeRule.onAllNodesWithTag("country_search_input").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithTag("country_search_input").performTextInput("JP")
        composeRule.waitUntil(timeoutMillis = 5_000) {
            composeRule.onAllNodesWithTag("country_search_item_Japan").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithTag("country_search_item_Japan").performClick()
        composeRule.waitUntil(timeoutMillis = 5_000) {
            composeRule.onAllNodesWithText("Japan Rooms").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithText("Japan (JP)", useUnmergedTree = true).assertIsDisplayed()

        // Reset via ALL restores all countries (and confirm no JOIN ROOM button was added)
        composeRule.onNodeWithTag("country_filter_all").performClick()
        composeRule.waitUntil(timeoutMillis = 5_000) {
            composeRule.onAllNodesWithText("Bangladesh Rooms (Your Country)").fetchSemanticsNodes().isNotEmpty()
        }
        assertEquals(0, composeRule.onAllNodesWithText("JOIN ROOM", ignoreCase = true).fetchSemanticsNodes().size)

        // 4. Enter a Live Voice Room -> Smooth Entrance Banner displays Avatar and Welcome Level
        composeRule.onNodeWithTag("home_list").performScrollToIndex(4)
        composeRule.onNodeWithTag("room_card_demo_room_royal").performClick()
        composeRule.waitUntil(timeoutMillis = 5_000) {
            composeRule.onAllNodesWithTag("room_entrance_banner").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithTag("room_entrance_banner").assertIsDisplayed()
        composeRule.onNodeWithTag("room_entrance_avatar", useUnmergedTree = true).assertIsDisplayed()
        composeRule.onNodeWithTag("room_entrance_level_badge", useUnmergedTree = true).assertIsDisplayed()

        // Dismiss first banner and simulate another user joining the room in real time
        composeRule.onNodeWithTag("room_entrance_banner").performClick()
        composeRule.waitUntil(timeoutMillis = 5_000) {
            composeRule.onAllNodesWithTag("room_entrance_banner").fetchSemanticsNodes().isEmpty()
        }
        kotlinx.coroutines.runBlocking {
            val allProfiles = repo.observeAllProfiles().first()
            val guestJoiner = allProfiles.first { it.userId != com.example.auth.AuthConfig.DEMO_HOST_UID }
            repo.joinRoom("demo_room_royal", guestJoiner).getOrThrow()
        }
        composeRule.waitUntil(timeoutMillis = 5_000) {
            composeRule.onAllNodesWithTag("room_entrance_banner").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithTag("room_entrance_banner").assertIsDisplayed()
        composeRule.onNodeWithTag("room_entrance_avatar", useUnmergedTree = true).assertIsDisplayed()
        composeRule.onNodeWithTag("room_entrance_level_badge", useUnmergedTree = true).assertIsDisplayed()
    }

    @Test
    fun `profile screen has Wallet shortcut beside CP, moves top diamond-coin balance to Wallet, and opens Wallet with MY DIAMONDS`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val repo = com.example.data.demo.DemoPartyRepository(context)
        val expectedAccount = kotlinx.coroutines.runBlocking {
            repo.observeAccount(AuthConfig.DEMO_HOST_UID).first()!!
        }

        composeRule.waitUntil(timeoutMillis = 8_000) {
            composeRule.onAllNodesWithTag("nav_tab_${Routes.PROFILE}").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithTag("nav_tab_${Routes.PROFILE}").performClick()
        composeRule.waitUntil(timeoutMillis = 5_000) {
            composeRule.onAllNodesWithTag("profile_lazy_list").fetchSemanticsNodes().isNotEmpty()
        }

        // Top Diamond & Coin balance pill must NOT be on Profile header
        val balanceSummaryText = "💎 ${expectedAccount.diamonds}  •  🪙 ${expectedAccount.coins}"
        assertEquals(0, composeRule.onAllNodesWithText(balanceSummaryText, useUnmergedTree = true).fetchSemanticsNodes().size)

        // Profile | Glory tabs stay intact (no Wallet in top tab bar)
        composeRule.onNodeWithTag("profile_lazy_list").performScrollToIndex(1)
        composeRule.onNodeWithTag("profile_tab_profile").assertIsDisplayed()
        composeRule.onNodeWithTag("profile_tab_glory").assertIsDisplayed()

        // Shortcut grid contains both CP and Wallet side-by-side
        composeRule.onNodeWithTag("profile_lazy_list").performScrollToIndex(2)
        composeRule.onNodeWithTag("profile_util_cp").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithTag("profile_util_wallet").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("Wallet", useUnmergedTree = true).assertIsDisplayed()

        // Clicking Wallet opens Wallet page showing MY DIAMONDS & Available Diamonds (zero Coins terminology)
        composeRule.onNodeWithTag("profile_util_wallet").performClick()
        composeRule.waitUntil(timeoutMillis = 5_000) {
            composeRule.onAllNodesWithTag("wallet_my_diamonds_balance").fetchSemanticsNodes().isNotEmpty()
        }
        val formattedDiamonds = NumberFormat.getNumberInstance(Locale.US).format(expectedAccount.diamonds)
        composeRule.onNodeWithText("MY DIAMONDS", useUnmergedTree = true).assertIsDisplayed()
        composeRule.onNodeWithTag("wallet_available_diamonds_badge", useUnmergedTree = true).assertIsDisplayed()
        composeRule.onNodeWithText(formattedDiamonds, useUnmergedTree = true).assertIsDisplayed()
        composeRule.onNodeWithTag("wallet_tab_online", useUnmergedTree = true).assertIsDisplayed()
        composeRule.onNodeWithTag("wallet_tab_offline", useUnmergedTree = true).assertIsDisplayed()
        assertEquals(0, composeRule.onAllNodesWithText("Coin", substring = true, ignoreCase = true, useUnmergedTree = true).fetchSemanticsNodes().size)

        // Back button returns directly to Profile
        composeRule.onNodeWithTag("wallet_back_button").performClick()
        composeRule.waitUntil(timeoutMillis = 5_000) {
            composeRule.onAllNodesWithTag("profile_util_wallet").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithTag("profile_util_wallet").assertIsDisplayed()
    }

    @Test
    fun `message screen shows horizontal neon followed avatars without Followed label, shows online dot, scrolls horizontally, and opens profile on tap`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val repo = com.example.data.demo.DemoPartyRepository(context)

        composeRule.waitUntil(timeoutMillis = 8_000) {
            composeRule.onAllNodesWithTag("nav_tab_${Routes.MESSAGES}").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithTag("nav_tab_${Routes.MESSAGES}").performClick()
        composeRule.waitUntil(timeoutMillis = 5_000) {
            composeRule.onAllNodesWithTag("messages_followed_strip").fetchSemanticsNodes().isNotEmpty()
        }

        // 1 & 2. Zero "Followed" or "Follow" heading/text anywhere in the Message screen
        assertEquals(0, composeRule.onAllNodesWithText("Followed", ignoreCase = true, useUnmergedTree = true).fetchSemanticsNodes().size)
        assertEquals(0, composeRule.onAllNodesWithText("Follow", ignoreCase = true, useUnmergedTree = true).fetchSemanticsNodes().size)

        // 3, 4 & 5. Followed user avatar and green online indicator are displayed in single horizontal row
        composeRule.onNodeWithTag("messages_followed_row").assertIsDisplayed()
        composeRule.onNodeWithTag("followed_user_avatar_demo_user_pakhi", useUnmergedTree = true).assertIsDisplayed()
        composeRule.onNodeWithTag("followed_user_online_demo_user_pakhi", useUnmergedTree = true).assertIsDisplayed()

        // Existing chat tabs and list remain intact
        composeRule.onNodeWithText("Messages & Friends").assertIsDisplayed()
        composeRule.onNodeWithText("Chats (", substring = true, useUnmergedTree = true).assertIsDisplayed()

        // 6 & 7. Horizontal scrolling reveals later followed users and tapping opens their profile
        composeRule.onNodeWithTag("messages_followed_row").performScrollToIndex(5)
        composeRule.waitUntil(timeoutMillis = 5_000) {
            composeRule.onAllNodesWithTag("followed_user_avatar_demo_user_arjun", useUnmergedTree = true).fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithTag("followed_user_avatar_demo_user_arjun", useUnmergedTree = true).performClick()
        composeRule.waitUntil(timeoutMillis = 5_000) {
            composeRule.onAllNodesWithTag("profile_back_button").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithText("Aarav NP", useUnmergedTree = true).assertIsDisplayed()
        composeRule.onNodeWithText("ID 877001945", useUnmergedTree = true).assertIsDisplayed()

        // Back to Messages & verify live follow/unfollow sync
        composeRule.onNodeWithTag("profile_back_button").performClick()
        composeRule.waitUntil(timeoutMillis = 5_000) {
            composeRule.onAllNodesWithTag("messages_followed_row").fetchSemanticsNodes().isNotEmpty()
        }
        kotlinx.coroutines.runBlocking {
            repo.toggleFollow(com.example.auth.AuthConfig.DEMO_HOST_UID, "demo_user_pakhi")
        }
        composeRule.waitUntil(timeoutMillis = 5_000) {
            composeRule.onAllNodesWithTag("followed_user_avatar_demo_user_pakhi", useUnmergedTree = true).fetchSemanticsNodes().isEmpty()
        }
        assertEquals(0, composeRule.onAllNodesWithTag("followed_user_avatar_demo_user_pakhi", useUnmergedTree = true).fetchSemanticsNodes().size)

        kotlinx.coroutines.runBlocking {
            repo.toggleFollow(com.example.auth.AuthConfig.DEMO_HOST_UID, "demo_user_pakhi")
            repo.observeProfile(com.example.auth.AuthConfig.DEMO_HOST_UID).first {
                "demo_user_pakhi" in (it?.followedUserIds ?: emptyList())
            }
        }
        composeRule.waitForIdle()
        composeRule.waitUntil(timeoutMillis = 5_000) {
            runCatching {
                composeRule.onNodeWithTag("messages_followed_row")
                    .performScrollToNode(androidx.compose.ui.test.hasTestTag("followed_user_avatar_demo_user_pakhi"))
                true
            }.getOrDefault(false)
        }
        composeRule.onNodeWithTag("followed_user_avatar_demo_user_pakhi", useUnmergedTree = true).assertIsDisplayed()
    }

    @Test
    fun `wallet online diamond recharge displays packages, payment methods, dynamic USD, and creates Pending order without unverified credit`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val repo = com.example.data.demo.DemoPartyRepository(context)
        val initialAccount = kotlinx.coroutines.runBlocking {
            repo.observeAccount(AuthConfig.DEMO_HOST_UID).first()!!
        }

        composeRule.waitUntil(timeoutMillis = 8_000) {
            composeRule.onAllNodesWithTag("nav_tab_${Routes.PROFILE}").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithTag("nav_tab_${Routes.PROFILE}").performClick()
        composeRule.waitUntil(timeoutMillis = 5_000) {
            composeRule.onAllNodesWithTag("profile_lazy_list").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithTag("profile_lazy_list").performScrollToIndex(2)
        composeRule.onNodeWithTag("profile_util_wallet").performScrollTo().performClick()

        composeRule.waitUntil(timeoutMillis = 5_000) {
            composeRule.onAllNodesWithTag("wallet_package_pkg_10k").fetchSemanticsNodes().isNotEmpty()
        }

        // Verify 6 packages & default $0.85 USD / BDT pricing
        composeRule.onNodeWithText("SELECT DIAMOND PACKAGE", useUnmergedTree = true).assertIsDisplayed()
        composeRule.onNodeWithText("10K", useUnmergedTree = true).assertIsDisplayed()
        composeRule.onNodeWithText("$0.85 USD", useUnmergedTree = true).assertIsDisplayed()
        composeRule.onNodeWithTag("wallet_lazy_list").performScrollToNode(hasTestTag("wallet_package_pkg_50k"))
        composeRule.onNodeWithTag("wallet_package_pkg_50k").assertIsDisplayed()
        composeRule.onNodeWithTag("wallet_lazy_list").performScrollToNode(hasTestTag("wallet_package_pkg_5m"))
        composeRule.onNodeWithTag("wallet_package_pkg_5m").assertIsDisplayed()

        // Switch Online Country Currency pill to India -> Card shows INR, bKash shows BDT, USDT shows USDT, Card returns to INR
        composeRule.onNodeWithTag("wallet_lazy_list").performScrollToNode(hasTestTag("wallet_online_currency_pill"))
        composeRule.onNodeWithTag("wallet_online_currency_pill").performClick()
        composeRule.waitUntil(timeoutMillis = 5_000) {
            composeRule.onAllNodesWithTag("online_currency_search_input").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithTag("online_currency_search_input").performTextInput("India")
        composeRule.waitUntil(timeoutMillis = 5_000) {
            composeRule.onAllNodesWithTag("online_currency_option_IN").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithTag("online_currency_option_IN").performClick()

        // Verify all 4 payment methods (Card, bKash, Nagad, USDT) & currency switching
        composeRule.onNodeWithTag("wallet_lazy_list").performScrollToNode(hasTestTag("wallet_payment_card"))
        composeRule.onNodeWithTag("wallet_payment_card").assertIsDisplayed()
        composeRule.onNodeWithTag("wallet_payment_bkash").assertIsDisplayed()
        composeRule.onNodeWithTag("wallet_payment_nagad").assertIsDisplayed()
        composeRule.onNodeWithTag("wallet_payment_usdt").assertIsDisplayed()

        composeRule.onNodeWithTag("wallet_lazy_list").performScrollToNode(hasTestTag("wallet_active_currency_label"))
        composeRule.onNodeWithText("Currency: INR (India)", useUnmergedTree = true).assertIsDisplayed()

        composeRule.onNodeWithTag("wallet_lazy_list").performScrollToNode(hasTestTag("wallet_payment_bkash"))
        composeRule.onNodeWithTag("wallet_payment_bkash").performClick()
        composeRule.onNodeWithTag("wallet_lazy_list").performScrollToNode(hasTestTag("wallet_active_currency_label"))
        composeRule.onNodeWithText("Currency: BDT (Bangladesh)", useUnmergedTree = true).assertIsDisplayed()

        composeRule.onNodeWithTag("wallet_lazy_list").performScrollToNode(hasTestTag("wallet_payment_usdt"))
        composeRule.onNodeWithTag("wallet_payment_usdt").performClick()
        composeRule.onNodeWithTag("wallet_lazy_list").performScrollToNode(hasTestTag("wallet_active_currency_label"))
        composeRule.onNodeWithText("Currency: USDT (USD)", useUnmergedTree = true).assertIsDisplayed()

        composeRule.onNodeWithTag("wallet_lazy_list").performScrollToNode(hasTestTag("wallet_payment_card"))
        composeRule.onNodeWithTag("wallet_payment_card").performClick()
        composeRule.onNodeWithTag("wallet_lazy_list").performScrollToNode(hasTestTag("wallet_active_currency_label"))
        composeRule.onNodeWithText("Currency: INR (India)", useUnmergedTree = true).assertIsDisplayed()

        // Select 50K package + Nagad payment method (switches back to BDT)
        composeRule.onNodeWithTag("wallet_lazy_list").performScrollToNode(hasTestTag("wallet_package_pkg_50k"))
        composeRule.onNodeWithTag("wallet_package_pkg_50k").performClick()
        composeRule.onNodeWithTag("wallet_lazy_list").performScrollToNode(hasTestTag("wallet_payment_nagad"))
        composeRule.onNodeWithTag("wallet_payment_nagad").performClick()
        composeRule.onNodeWithTag("wallet_lazy_list").performScrollToNode(hasTestTag("wallet_order_summary"))
        composeRule.onNodeWithText("52,500 Diamonds", useUnmergedTree = true).assertIsDisplayed()

        // Initiate Recharge -> Pending verification dialog (never auto-credits balance)
        composeRule.onNodeWithTag("wallet_lazy_list").performScrollToNode(hasTestTag("wallet_recharge_button"))
        composeRule.onNodeWithTag("wallet_recharge_button").performClick()
        composeRule.waitUntil(timeoutMillis = 5_000) {
            composeRule.onAllNodesWithTag("wallet_pending_ref_input").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithTag("wallet_pending_ref_input").performTextInput("NGD998811")
        composeRule.onNodeWithTag("wallet_submit_payment_ref_button").performClick()
        composeRule.waitForIdle()

        val afterInitiate = kotlinx.coroutines.runBlocking {
            repo.observeAccount(AuthConfig.DEMO_HOST_UID).first()!!
        }
        assertEquals(initialAccount.diamonds, afterInitiate.diamonds)

        val txs = kotlinx.coroutines.runBlocking {
            repo.observeDiamondTransactions(AuthConfig.DEMO_HOST_UID).first()
        }
        assertTrue(txs.any { it.packageId == "pkg_50k" && it.status == DiamondTransactionStatus.PENDING && !it.credited && it.referenceNote == "NGD998811" })
    }

    @Test
    fun `wallet offline sellers tab shows country filter, online counts, verified badge, and opens direct chat`() {
        composeRule.waitUntil(timeoutMillis = 8_000) {
            composeRule.onAllNodesWithTag("nav_tab_${Routes.PROFILE}").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithTag("nav_tab_${Routes.PROFILE}").performClick()
        composeRule.waitUntil(timeoutMillis = 5_000) {
            composeRule.onAllNodesWithTag("profile_lazy_list").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithTag("profile_lazy_list").performScrollToIndex(2)
        composeRule.onNodeWithTag("profile_util_wallet").performScrollTo().performClick()

        composeRule.waitUntil(timeoutMillis = 5_000) {
            composeRule.onAllNodesWithTag("wallet_tab_offline").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithTag("wallet_tab_offline").performClick()

        composeRule.waitUntil(timeoutMillis = 5_000) {
            composeRule.onAllNodesWithTag("offline_online_count_badge").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithText("OFFLINE SELLERS (BANGLADESH)", useUnmergedTree = true).assertIsDisplayed()
        composeRule.onNodeWithText("4 Online", useUnmergedTree = true).assertIsDisplayed()
        composeRule.onNodeWithText("Verified Offline Sellers", useUnmergedTree = true).assertIsDisplayed()
        composeRule.onNodeWithTag("wallet_lazy_list").performScrollToNode(hasTestTag("seller_card_seller_rahim"))
        composeRule.onNodeWithTag("seller_card_seller_rahim").assertIsDisplayed()
        composeRule.onNodeWithText("Rahim Khan (Official Agent)", useUnmergedTree = true).assertIsDisplayed()
        composeRule.onNodeWithText("ID: 10045872", useUnmergedTree = true).assertIsDisplayed()

        // Only WhatsApp + Chat buttons are displayed; "Buy Diamonds" button must NOT exist
        composeRule.onNodeWithTag("seller_whatsapp_seller_rahim").assertIsDisplayed()
        composeRule.onNodeWithTag("seller_chat_seller_rahim").assertIsDisplayed()
        assertEquals(0, composeRule.onAllNodesWithTag("seller_purchase_seller_rahim").fetchSemanticsNodes().size)
        assertEquals(0, composeRule.onAllNodesWithText("Buy Diamonds", ignoreCase = true, useUnmergedTree = true).fetchSemanticsNodes().size)

        // Filter to India -> updates header and seller list
        composeRule.onNodeWithTag("wallet_lazy_list").performScrollToNode(hasTestTag("offline_country_filter_button"))
        composeRule.onNodeWithTag("offline_country_filter_button").performClick()
        composeRule.waitUntil(timeoutMillis = 5_000) {
            composeRule.onAllNodesWithTag("offline_country_search_input").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithTag("offline_country_search_input").performTextInput("India")
        composeRule.waitUntil(timeoutMillis = 5_000) {
            composeRule.onAllNodesWithTag("offline_country_option_IN").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithTag("offline_country_option_IN").performClick()
        composeRule.waitUntil(timeoutMillis = 5_000) {
            composeRule.onAllNodesWithText("OFFLINE SELLERS (INDIA)", useUnmergedTree = true).fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithTag("wallet_lazy_list").performScrollToNode(hasTestTag("seller_card_seller_aarav_in"))
        composeRule.onNodeWithTag("seller_card_seller_aarav_in").assertIsDisplayed()
        composeRule.onNodeWithText("Aarav Sharma (Mumbai Desk)", useUnmergedTree = true).assertIsDisplayed()

        // Tap Chat button -> opens ChatScreen directly with seller bKash/Nagad guidance banner
        composeRule.onNodeWithTag("wallet_lazy_list").performScrollToNode(hasTestTag("seller_chat_seller_aarav_in"))
        composeRule.onNodeWithTag("seller_chat_seller_aarav_in").performClick()
        composeRule.waitUntil(timeoutMillis = 5_000) {
            composeRule.onAllNodesWithTag("private_chat_input").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onAllNodesWithText("Aarav Sharma (Mumbai Desk)", substring = true, useUnmergedTree = true)[0].assertIsDisplayed()
        composeRule.onNodeWithTag("seller_chat_payment_banner").assertIsDisplayed()
        composeRule.onNodeWithTag("seller_quick_prompt_bkash", useUnmergedTree = true).assertIsDisplayed()
        composeRule.onNodeWithTag("seller_quick_prompt_nagad", useUnmergedTree = true).assertIsDisplayed()
        composeRule.onNodeWithTag("seller_quick_prompt_bkash", useUnmergedTree = true).performClick()
        composeRule.waitUntil(timeoutMillis = 5_000) {
            composeRule.onAllNodesWithText("Hi! Please send your bKash number to purchase Diamonds.", useUnmergedTree = true).fetchSemanticsNodes().isNotEmpty()
        }
    }

    @Test
    fun `diamond recharge security enforces admin verification, idempotency, refund audit trail, and seller CRUD`() = kotlinx.coroutines.runBlocking {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val repo = com.example.data.demo.DemoPartyRepository(context)
        val guestUid = AuthConfig.DEMO_HOST_UID
        val adminUid = AuthConfig.DEMO_ADMIN_UID
        val beforeDiamonds = repo.observeAccount(guestUid).first()!!.diamonds

        // 1. Create pending online recharge (idempotency enforced)
        val idem = "test_idem_${System.nanoTime()}"
        val tx1 = repo.createOnlineDiamondRecharge(
            userId = guestUid,
            packageId = "pkg_50k",
            paymentMethod = RechargePaymentMethod.BKASH,
            idempotencyKey = idem,
            referenceNote = "BKS12345"
        ).getOrThrow()
        val txDup = repo.createOnlineDiamondRecharge(
            userId = guestUid,
            packageId = "pkg_50k",
            paymentMethod = RechargePaymentMethod.BKASH,
            idempotencyKey = idem,
            referenceNote = "BKS12345"
        ).getOrThrow()
        assertEquals(tx1.id, txDup.id)
        assertFalse(tx1.credited)
        assertEquals(DiamondTransactionStatus.PENDING, tx1.status)
        assertEquals(beforeDiamonds, repo.observeAccount(guestUid).first()!!.diamonds)

        // 2. Non-admin cannot approve or create sellers
        val nonAdminApprove = repo.verifyAndApproveDiamondTransaction(guestUid, tx1.id, "Hack attempt")
        assertTrue(nonAdminApprove.isFailure)
        assertEquals(beforeDiamonds, repo.observeAccount(guestUid).first()!!.diamonds)
        val nonAdminSeller = repo.adminSaveOfflineSeller(
            guestUid,
            OfflineSeller(fullName = "Fake Seller", sellerCode = "999111")
        )
        assertTrue(nonAdminSeller.isFailure)

        // 3. Authorized Admin verifies & credits exactly once (+50,000 + 2,500 = +52,500)
        repo.verifyAndApproveDiamondTransaction(adminUid, tx1.id, "Gateway confirmed").getOrThrow()
        val afterCredit = repo.observeAccount(guestUid).first()!!.diamonds
        assertEquals(beforeDiamonds + 52_500L, afterCredit)

        // Second approval on same TX is blocked
        assertTrue(repo.verifyAndApproveDiamondTransaction(adminUid, tx1.id, "Double").isFailure)
        assertEquals(afterCredit, repo.observeAccount(guestUid).first()!!.diamonds)

        // 4. Refund reverses balance and records audit log
        repo.adminRefundDiamondTransaction(adminUid, tx1.id, "Chargeback").getOrThrow()
        assertEquals(beforeDiamonds, repo.observeAccount(guestUid).first()!!.diamonds)
        val audits = repo.observeDiamondAuditLogs().first()
        assertTrue(audits.any { it.txId == tx1.id && it.deltaDiamonds == 52_500L })
        assertTrue(audits.any { it.action == "Refund" && it.deltaDiamonds == -52_500L })

        // 5. Dynamic BDT-to-USD exchange rate & Seller CRUD
        val customCfg = AppConfig(bdtPerUsdCents = 10_000L)
        assertEquals(100L, customCfg.bdtToUsdCents(100L))
        val createdSeller = repo.adminSaveOfflineSeller(
            adminUid,
            OfflineSeller(
                fullName = "Tariq UAE Official",
                sellerCode = "10998877",
                countryCode = "AE",
                countryName = "United Arab Emirates",
                countryFlag = "🇦🇪",
                whatsappNumber = "+971501234567",
                badges = listOf("Top VIP Seller"),
                verified = true,
                online = true,
                active = true,
                approvalStatus = "approved"
            )
        ).getOrThrow()
        assertEquals("971501234567", OfflineSeller.normalizeWhatsAppDigits(createdSeller.whatsappNumber))
        assertTrue(repo.observePublicOfflineSellers().first().any { it.id == createdSeller.id })
        repo.adminDeleteOfflineSeller(adminUid, createdSeller.id).getOrThrow()
        assertFalse(repo.observePublicOfflineSellers().first().any { it.id == createdSeller.id })
    }
}
