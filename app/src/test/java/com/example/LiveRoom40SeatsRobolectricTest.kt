package com.example

import android.content.Context
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertTextContains
import androidx.compose.ui.test.hasAnyAncestor
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.test.performTextClearance
import androidx.compose.ui.test.performTextInput
import androidx.test.core.app.ApplicationProvider
import com.example.auth.AuthConfig
import com.example.core.AudioVoiceEngine
import com.example.core.UiState
import com.example.data.demo.DemoPartyRepository
import com.example.data.demo.DemoSampleData
import com.example.data.model.RoomAnnouncement
import com.example.data.model.RoomBan
import com.example.data.model.RoomKickLog
import com.example.data.model.UserAccount
import com.example.data.model.UserPublicProfile
import com.example.data.model.VoiceRoom
import com.example.ui.screens.VoiceRoomScreen
import com.example.ui.theme.PartyStayTheme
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
class LiveRoom40SeatsRobolectricTest {

    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun `TEST 1, 15, 16 - removes forbidden headings, enforces 40 circular scrollable seats, and badge ordering`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val profiles = DemoSampleData.initialDemoProfiles()
        val room = DemoSampleData.initialDemoRooms().first { it.id == "demo_room_royal" }
        val initialSeats = DemoSampleData.initialDemoSeats()["demo_room_royal"]!!
        val viewerGuest = profiles.first { it.userId == "demo_user_arjun" }
        val audioEngine = AudioVoiceEngine(context)

        composeRule.setContent {
            PartyStayTheme {
                VoiceRoomScreen(
                    room = room,
                    seats = initialSeats,
                    messages = DemoSampleData.initialDemoRoomMessages()["demo_room_royal"].orEmpty(),
                    participants = DemoSampleData.initialDemoParticipants()["demo_room_royal"].orEmpty(),
                    allProfiles = profiles,
                    currentProfile = viewerGuest,
                    account = UserAccount(id = viewerGuest.userId, userId = viewerGuest.userId, coins = 5000L, diamonds = 2500L),
                    catalog = DemoSampleData.initialCatalog(),
                    inventory = emptyList(),
                    latestGiftBurst = null,
                    announcements = DemoSampleData.initialDemoRoomAnnouncements().filter { it.roomId == room.id },
                    kickLogs = DemoSampleData.initialDemoRoomKickLogs().filter { it.roomId == room.id },
                    isSystemAdmin = false,
                    audioEngine = audioEngine,
                    onClearGiftBurst = {},
                    onMinimizeRoom = {},
                    onLeaveRoom = {},
                    onCloseRoom = {},
                    onTakeSeat = {},
                    onLeaveSeat = {},
                    onToggleMute = { _, _ -> },
                    onToggleLock = { _, _ -> },
                    onInviteToSeat = { _, _ -> },
                    onBlockUser = {},
                    onSetRoomAdmin = { _, _ -> },
                    onUpdateRoomFullInfo = { _, _, _, _, _, _, _, _ -> },
                    onSendMessage = {},
                    onPlayGamePoints = {},
                    onSendGift = { _, _, _, _, _ -> },
                    onFollowUser = {},
                    onChatUser = {},
                    onOpenUserProfile = {},
                    onReportUser = { _, _ -> }
                )
            }
        }
        composeRule.waitForIdle()

        // TEST 1: Forbidden static labels must NEVER appear; PARTY STAY branding and functional Room Announcement remain
        assertEquals(0, composeRule.onAllNodesWithText("Party Stay Seat List", substring = true, ignoreCase = true, useUnmergedTree = true).fetchSemanticsNodes().size)
        assertEquals(0, composeRule.onAllNodesWithText("Live Audio Announcement", substring = true, ignoreCase = true, useUnmergedTree = true).fetchSemanticsNodes().size)
        assertEquals(0, composeRule.onAllNodesWithText("Popular Live", substring = true, ignoreCase = true, useUnmergedTree = true).fetchSemanticsNodes().size)
        assertEquals(0, composeRule.onAllNodesWithText("Popular Library", substring = true, ignoreCase = true, useUnmergedTree = true).fetchSemanticsNodes().size)
        assertEquals("Welcome to Party Stay ❤️\nBe respectful and enjoy the voice chat!", VoiceRoom.DEFAULT_ANNOUNCEMENT)
        composeRule.onNodeWithText("PARTY STAY • 40 Seats", useUnmergedTree = true).assertIsDisplayed()

        // TEST 16: Exact 40 seats (0..39), scrollable to Seat 39, no Seat 40
        for (seatNum in 0..39) {
            composeRule.onNodeWithTag("mic_seat_$seatNum", useUnmergedTree = true).performScrollTo().assertIsDisplayed()
        }
        assertEquals(0, composeRule.onAllNodesWithTag("mic_seat_40", useUnmergedTree = true).fetchSemanticsNodes().size)

        // TEST 15: Badge ordering & separation (Crown vs Premium)
        composeRule.onNodeWithTag("mic_seat_0", useUnmergedTree = true).performScrollTo()
        composeRule.onNodeWithTag("seat_admin_badge_0", useUnmergedTree = true).assertIsDisplayed()
        composeRule.onNodeWithTag("seat_admin_badge_1", useUnmergedTree = true).assertIsDisplayed()
        assertEquals(0, composeRule.onAllNodesWithTag("seat_premium_badge_1", useUnmergedTree = true).fetchSemanticsNodes().size)
        assertEquals(0, composeRule.onAllNodesWithTag("seat_admin_badge_2", useUnmergedTree = true).fetchSemanticsNodes().size)
        composeRule.onNodeWithTag("seat_premium_badge_2", useUnmergedTree = true).assertIsDisplayed()
        assertEquals(0, composeRule.onAllNodesWithTag("seat_admin_badge_3", useUnmergedTree = true).fetchSemanticsNodes().size)
        assertEquals(0, composeRule.onAllNodesWithTag("seat_premium_badge_3", useUnmergedTree = true).fetchSemanticsNodes().size)

        // Ordinary guest tapping occupied Seat 2 opens Profile Card without Kick/Admin privileges
        composeRule.onNodeWithTag("mic_seat_2", useUnmergedTree = true).performClick()
        composeRule.waitUntil(timeoutMillis = 5_000) {
            composeRule.onAllNodesWithTag("profile_card_premium_badge", useUnmergedTree = true).fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithTag("profile_card_premium_badge", useUnmergedTree = true).assertIsDisplayed()
        assertEquals(0, composeRule.onAllNodesWithTag("user_sheet_kick_button").fetchSemanticsNodes().size)
        assertEquals(0, composeRule.onAllNodesWithTag("user_sheet_toggle_admin_button").fetchSemanticsNodes().size)
        composeRule.onNodeWithTag("user_sheet_voice_role_badge", useUnmergedTree = true).assertIsDisplayed()
    }

    @Test
    fun `TEST 2, 3, 4, 5, 6, 7, 11, 12, 18 - 8-item menu and all dedicated modals work end-to-end`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val profiles = DemoSampleData.initialDemoProfiles()
        var roomState by mutableStateOf(DemoSampleData.initialDemoRooms().first { it.id == "demo_room_royal" })
        var seatsState by mutableStateOf(DemoSampleData.initialDemoSeats()["demo_room_royal"]!!)
        val ownerProfile = profiles.first { it.userId == AuthConfig.DEMO_HOST_UID }
        val audioEngine = AudioVoiceEngine(context)

        var announcementsState by mutableStateOf(
            listOf(
                RoomAnnouncement(
                    id = "ann_init",
                    roomId = roomState.id,
                    authorUid = ownerProfile.userId,
                    authorName = ownerProfile.nickname,
                    authorRole = "Owner",
                    message = VoiceRoom.DEFAULT_ANNOUNCEMENT
                )
            )
        )
        var kickLogsState by mutableStateOf(
            listOf(
                RoomKickLog(
                    id = "kick_1",
                    roomId = roomState.id,
                    actorUid = ownerProfile.userId,
                    actorName = ownerProfile.nickname,
                    actorPartyId = ownerProfile.partyId,
                    actorRole = "Owner",
                    targetUid = "demo_user_arjun",
                    targetName = "Aarav NP",
                    targetPartyId = "877001945",
                    reason = "Test moderation",
                    status = "ACTIVE"
                )
            )
        )
        var bansState by mutableStateOf(
            listOf(
                RoomBan(
                    id = "demo_user_arjun",
                    roomId = roomState.id,
                    userId = "demo_user_arjun",
                    targetName = "Aarav NP",
                    targetPartyId = "877001945",
                    kickedByUid = ownerProfile.userId,
                    kickedByName = ownerProfile.nickname,
                    kickedByPartyId = ownerProfile.partyId,
                    kickedByRole = "Owner",
                    reason = "Test moderation",
                    status = "ACTIVE"
                )
            )
        )
        var reportedPayload by mutableStateOf<Pair<String, String>?>(null)

        composeRule.setContent {
            PartyStayTheme {
                VoiceRoomScreen(
                    room = roomState,
                    seats = seatsState,
                    messages = emptyList(),
                    participants = DemoSampleData.initialDemoParticipants()["demo_room_royal"].orEmpty(),
                    allProfiles = profiles,
                    currentProfile = ownerProfile,
                    account = UserAccount(id = ownerProfile.userId, userId = ownerProfile.userId, coins = 5000L, diamonds = 2500L),
                    catalog = DemoSampleData.initialCatalog(),
                    inventory = emptyList(),
                    latestGiftBurst = null,
                    announcements = announcementsState,
                    kickLogs = kickLogsState,
                    bans = bansState,
                    isSystemAdmin = false,
                    audioEngine = audioEngine,
                    onClearGiftBurst = {},
                    onMinimizeRoom = {},
                    onLeaveRoom = {},
                    onCloseRoom = {},
                    onTakeSeat = {},
                    onLeaveSeat = { seatId ->
                        seatsState = seatsState.map {
                            if (it.id == seatId) it.copy(occupantUid = "", occupantName = "") else it
                        }
                    },
                    onToggleMute = { _, _ -> },
                    onToggleLock = { seatId, locked ->
                        seatsState = seatsState.map {
                            if (it.id == seatId) it.copy(locked = !locked) else it
                        }
                    },
                    onInviteToSeat = { _, _ -> },
                    onBlockUser = {},
                    onUnkickUser = { targetUid ->
                        bansState = bansState.map {
                            if (it.userId == targetUid) it.copy(status = "INACTIVE") else it
                        }
                        kickLogsState = kickLogsState.map {
                            if (it.targetUid == targetUid) it.copy(status = "INACTIVE", unbannedByName = ownerProfile.nickname) else it
                        }
                    },
                    onSetRoomAdmin = { uid, assign ->
                        roomState = roomState.copy(
                            adminIds = if (assign) (roomState.adminIds + uid).distinct() else roomState.adminIds.filterNot { it == uid }
                        )
                    },
                    onSetRoomSuperAdmin = { uid, assign ->
                        roomState = roomState.copy(
                            superAdminIds = if (assign) (roomState.superAdminIds + uid).distinct() else roomState.superAdminIds.filterNot { it == uid }
                        )
                    },
                    onSetRoomModerator = { uid, assign ->
                        roomState = roomState.copy(
                            moderatorIds = if (assign) (roomState.moderatorIds + uid).distinct() else roomState.moderatorIds.filterNot { it == uid }
                        )
                    },
                    onSaveRoomAnnouncement = { existingId, msg ->
                        announcementsState = if (existingId.isBlank()) {
                            listOf(
                                RoomAnnouncement(
                                    id = "ann_new",
                                    roomId = roomState.id,
                                    authorUid = ownerProfile.userId,
                                    authorName = ownerProfile.nickname,
                                    authorRole = "Owner",
                                    message = msg
                                )
                            ) + announcementsState
                        } else {
                            announcementsState.map { if (it.id == existingId) it.copy(message = msg) else it }
                        }
                    },
                    onDeleteRoomAnnouncement = { annId ->
                        announcementsState = announcementsState.filterNot { it.id == annId }
                    },
                    onClearRoomKickLogs = { kickLogsState = emptyList() },
                    onUpdateRoomFullInfo = { _, _, _, _, _, _, _, _ -> },
                    onUpdateRoomSettings = { t, _, _, _, bg, pass, adminEdit, discoverable ->
                        roomState = roomState.copy(
                            title = t,
                            backgroundTheme = bg,
                            roomPassword = pass,
                            passwordProtected = pass.isNotBlank(),
                            adminCanEditInfo = adminEdit,
                            discoverable = discoverable
                        )
                    },
                    onSendMessage = {},
                    onPlayGamePoints = {},
                    onSendGift = { _, _, _, _, _ -> },
                    onFollowUser = {},
                    onChatUser = {},
                    onOpenUserProfile = {},
                    onSubmitRoomReport = { r, d -> reportedPayload = r to d },
                    onReportUser = { _, _ -> }
                )
            }
        }
        composeRule.waitForIdle()

        // TEST 2: Verify all 8 menu options in 3-dot dropdown
        composeRule.onNodeWithTag("room_more_button").performClick()
        listOf(
            "menu_room_info" to "Room Information",
            "menu_room_announcement" to "Room Announcement",
            "menu_room_settings" to "Room Settings",
            "menu_seat_management" to "Seat Management",
            "menu_admin_management" to "Room Admin Management",
            "menu_kick_logs" to "Kick Logs",
            "menu_report_room" to "Report Room",
            "menu_kick_management" to "Room Kick Management"
        ).forEach { (tag, label) ->
            composeRule.onNodeWithTag(tag, useUnmergedTree = true).assertIsDisplayed()
            composeRule.onNode(hasText(label) and hasAnyAncestor(hasTestTag(tag)), useUnmergedTree = true).assertIsDisplayed()
        }

        // TEST 3: Room Information (read-only) + clickable Owner
        composeRule.onNodeWithTag("menu_room_info").performClick()
        composeRule.waitUntil(timeoutMillis = 5_000) {
            composeRule.onAllNodesWithTag("room_info_dialog").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithText("40 Seats (Seat 0 + Seats 1–39)", useUnmergedTree = true).performScrollTo().assertIsDisplayed()
        assertEquals(0, composeRule.onAllNodesWithTag("room_info_title_input").fetchSemanticsNodes().size)
        composeRule.onNodeWithTag("room_info_open_settings_button").performScrollTo().performClick()

        // TEST 5: Room Settings modal updates title, theme, visibility, password
        composeRule.waitUntil(timeoutMillis = 5_000) {
            composeRule.onAllNodesWithTag("room_settings_dialog").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithTag("room_settings_title_input").performScrollTo().performTextClearance()
        composeRule.onNodeWithTag("room_settings_title_input").performTextInput("Royal Gold Palace")
        composeRule.onNodeWithTag("room_settings_theme_neon_lounge").performScrollTo().performClick()
        composeRule.onNodeWithTag("room_settings_visibility_switch").performScrollTo().performClick()
        composeRule.onNodeWithTag("room_settings_password_input").performScrollTo().performTextInput("4321")
        composeRule.onNodeWithTag("room_settings_save_button").performClick()
        composeRule.waitForIdle()
        assertEquals("Royal Gold Palace", roomState.title)
        assertEquals("neon_lounge", roomState.backgroundTheme)
        assertFalse(roomState.discoverable)
        assertEquals("4321", roomState.roomPassword)

        // TEST 4: Announcements modal CRUD
        composeRule.onNodeWithTag("room_more_button").performClick()
        composeRule.onNodeWithTag("menu_room_announcement").performClick()
        composeRule.waitUntil(timeoutMillis = 5_000) {
            composeRule.onAllNodesWithTag("room_announcements_dialog").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithTag("room_announcement_draft_input").performTextInput("VIP Night Live!")
        composeRule.onNodeWithTag("room_announcement_save_button").performClick()
        composeRule.onNode(hasText("VIP Night Live!") and hasAnyAncestor(hasTestTag("room_announcements_list"))).assertIsDisplayed()
        composeRule.onNodeWithText("Close").performClick()
        composeRule.waitForIdle()

        // TEST 6: Seat Management modal (All / Occupied / Empty, Lock/Unlock, Remove)
        composeRule.onNodeWithTag("room_more_button").performClick()
        composeRule.onNodeWithTag("menu_seat_management").performClick()
        composeRule.waitUntil(timeoutMillis = 5_000) {
            composeRule.onAllNodesWithTag("seat_management_dialog").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithTag("seat_filter_occupied").performClick()
        composeRule.onNodeWithTag("seat_mgmt_lock_2").performClick()
        assertTrue(seatsState.first { it.seatNumber == 2 }.locked)
        composeRule.onNodeWithTag("seat_mgmt_remove_2").performClick()
        assertEquals("", seatsState.first { it.seatNumber == 2 }.occupantUid)
        composeRule.onNodeWithText("Close").performClick()
        composeRule.waitForIdle()

        // TEST 7: Room Admin Management modal (Owner section + assign/remove Admin & Super Admin)
        composeRule.onNodeWithTag("room_more_button").performClick()
        composeRule.onNodeWithTag("menu_admin_management").performClick()
        composeRule.waitUntil(timeoutMillis = 5_000) {
            composeRule.onAllNodesWithTag("admin_mgr_dialog").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithTag("admin_mgr_owner_row").assertIsDisplayed()
        composeRule.onNodeWithTag("admin_mgr_list").performScrollToNode(hasTestTag("mgr_admin_demo_user_pakhi"))
        composeRule.onNodeWithTag("mgr_admin_demo_user_pakhi").performScrollTo().performClick()
        assertTrue("demo_user_pakhi" in roomState.adminIds)
        composeRule.onNodeWithText("Done").performClick()
        composeRule.waitForIdle()

        // TEST 12: Report Room modal -> submit -> confirmation
        composeRule.onNodeWithTag("room_more_button").performClick()
        composeRule.onNodeWithTag("menu_report_room").performClick()
        composeRule.waitUntil(timeoutMillis = 5_000) {
            composeRule.onAllNodesWithTag("room_report_dialog").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithTag("room_report_reason_Spam").performClick()
        composeRule.onNodeWithTag("room_report_details_input").performTextInput("Spam links in chat")
        composeRule.onNodeWithTag("room_report_submit_button").performClick()
        composeRule.onNodeWithTag("room_report_confirmation").assertIsDisplayed()
        assertEquals("Spam" to "Spam links in chat", reportedPayload)
        composeRule.onNodeWithTag("room_report_done_button").performClick()
        composeRule.waitForIdle()

        // TEST 11: Room Kick Management modal (search + Unkick ACTIVE -> INACTIVE)
        composeRule.onNodeWithTag("room_more_button").performClick()
        composeRule.onNodeWithTag("menu_kick_management").performClick()
        composeRule.waitUntil(timeoutMillis = 5_000) {
            composeRule.onAllNodesWithTag("kick_management_dialog").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithTag("kick_mgmt_search_input").performTextInput("877001945")
        composeRule.onNodeWithTag("kick_mgmt_status_demo_user_arjun", useUnmergedTree = true).performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithTag("kick_mgmt_unkick_demo_user_arjun").performScrollTo().performClick()
        composeRule.onNodeWithText("INACTIVE", useUnmergedTree = true).performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("Close").performClick()
        composeRule.waitForIdle()

        // TEST 18: Kick Logs modal -> displays INACTIVE badge and supports Clear Logs
        composeRule.onNodeWithTag("room_more_button").performClick()
        composeRule.onNodeWithTag("menu_kick_logs").performClick()
        composeRule.waitUntil(timeoutMillis = 5_000) {
            composeRule.onAllNodesWithTag("room_kick_logs_dialog").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithTag("kick_log_status_kick_1", useUnmergedTree = true).assertIsDisplayed()
        composeRule.onNodeWithTag("clear_kick_logs_button").performClick()
        composeRule.onNodeWithText("No kick actions recorded for this room.").assertIsDisplayed()
    }

    @Test
    fun `TEST 13, 14 - owner profile chip and clickable user IDs including backend lookup work across room`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val profiles = DemoSampleData.initialDemoProfiles()
        val room = DemoSampleData.initialDemoRooms().first { it.id == "demo_room_royal" }
        val seats = DemoSampleData.initialDemoSeats()["demo_room_royal"]!!
        val viewerGuest = profiles.first { it.userId == "demo_user_arjun" }
        val audioEngine = AudioVoiceEngine(context)

        val remoteOnlyProfile = UserPublicProfile(
            userId = "remote_user_999",
            partyId = "999888777",
            nickname = "Remote Star",
            onlineStatus = "online",
            premiumActive = true,
            vipLevel = 7
        )
        var lookupState by mutableStateOf<UiState<UserPublicProfile?>?>(null)
        val kickLogsWithRemote = listOf(
            RoomKickLog(
                id = "kick_remote",
                roomId = room.id,
                actorUid = room.ownerId,
                actorName = room.ownerName,
                actorPartyId = "777000111",
                actorRole = "Owner",
                targetUid = remoteOnlyProfile.userId,
                targetName = remoteOnlyProfile.nickname,
                targetPartyId = remoteOnlyProfile.partyId,
                reason = "Lookup test"
            )
        )

        composeRule.setContent {
            PartyStayTheme {
                VoiceRoomScreen(
                    room = room,
                    seats = seats,
                    messages = emptyList(),
                    participants = DemoSampleData.initialDemoParticipants()["demo_room_royal"].orEmpty(),
                    allProfiles = profiles,
                    currentProfile = viewerGuest,
                    account = UserAccount(id = viewerGuest.userId, userId = viewerGuest.userId),
                    catalog = DemoSampleData.initialCatalog(),
                    inventory = emptyList(),
                    latestGiftBurst = null,
                    kickLogs = kickLogsWithRemote,
                    inspectedProfileLookupState = lookupState,
                    isSystemAdmin = false,
                    audioEngine = audioEngine,
                    onClearGiftBurst = {},
                    onMinimizeRoom = {},
                    onLeaveRoom = {},
                    onCloseRoom = {},
                    onTakeSeat = {},
                    onLeaveSeat = {},
                    onToggleMute = { _, _ -> },
                    onToggleLock = { _, _ -> },
                    onInviteToSeat = { _, _ -> },
                    onBlockUser = {},
                    onSetRoomAdmin = { _, _ -> },
                    onUpdateRoomFullInfo = { _, _, _, _, _, _, _, _ -> },
                    onSendMessage = {},
                    onPlayGamePoints = {},
                    onSendGift = { _, _, _, _, _ -> },
                    onFollowUser = {},
                    onChatUser = {},
                    onOpenUserProfile = {},
                    onLookupProfileById = { id, onResolved ->
                        if (id == remoteOnlyProfile.userId || id == remoteOnlyProfile.partyId) {
                            lookupState = UiState.Success(remoteOnlyProfile)
                            onResolved(remoteOnlyProfile)
                        } else {
                            lookupState = UiState.Error("Not found")
                        }
                    },
                    onClearProfileLookup = { lookupState = null },
                    onReportUser = { _, _ -> }
                )
            }
        }
        composeRule.waitForIdle()

        // TEST 13: Clicking header Owner chip opens Owner Profile Card
        composeRule.onNodeWithTag("room_header_owner_chip").performClick()
        composeRule.waitUntil(timeoutMillis = 5_000) {
            composeRule.onAllNodesWithTag("user_sheet_voice_role_badge").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNode(
            hasText("Room Owner") and hasAnyAncestor(hasTestTag("user_sheet_voice_role_badge")),
            useUnmergedTree = true
        ).assertIsDisplayed()
        composeRule.onNodeWithTag("user_sheet_close_button").performClick()
        composeRule.waitForIdle()

        // TEST 14: Clicking remote kicked User ID outside cached allProfiles resolves via lookupProfileById
        composeRule.onNodeWithTag("room_kick_logs_view_all_button", useUnmergedTree = true).performScrollTo().performClick()
        composeRule.waitUntil(timeoutMillis = 5_000) {
            composeRule.onAllNodesWithTag("kick_log_target_kick_remote").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithTag("kick_log_target_kick_remote").performClick()
        composeRule.waitUntil(timeoutMillis = 5_000) {
            runCatching {
                composeRule.onNodeWithTag("user_sheet_nickname", useUnmergedTree = true).assertIsDisplayed()
                true
            }.getOrDefault(false)
        }
        composeRule.onNodeWithTag("user_sheet_nickname", useUnmergedTree = true)
            .assertIsDisplayed()
            .assertTextContains("Remote Star", substring = true)
        composeRule.onNodeWithText("ID 999888777", useUnmergedTree = true).performScrollTo().assertIsDisplayed()
    }

    @Test
    fun `TEST 8, 9, 10, 17 - repository enforces Seat 0 vacate and non-owner occupancy, permanent room-level kick-unkick, and atomic 1-seat rule`() = runBlocking {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val repo = DemoPartyRepository(context)
        repo.resetAllDemoData()

        val roomId = "demo_room_royal"
        val otherRoomId = "demo_room_music"
        val owner = DemoSampleData.initialDemoProfiles().first { it.userId == AuthConfig.DEMO_HOST_UID }
        val guest = DemoSampleData.initialDemoProfiles().first { it.userId == "demo_user_arjun" }

        // Initial 40 seats (0..39) with Owner on Seat 0
        val seats = repo.observeSeats(roomId).first()
        assertEquals(40, seats.size)
        assertEquals((0..39).toList(), seats.map { it.seatNumber }.sorted())
        assertEquals(owner.userId, seats.first { it.seatNumber == 0 }.occupantUid)

        // Occupied Seat 0 cannot be stolen by non-owner; double occupancy on Seat 1 is rejected
        assertTrue(repo.takeSeat(roomId, "seat_0", guest).isFailure)
        assertTrue(repo.takeSeat(roomId, "seat_1", guest).isFailure)

        // TEST 8 & 17: Owner moves from Seat 0 to Seat 5 -> Seat 0 vacates cleanly & Owner occupies ONLY 1 seat
        repo.takeSeat(roomId, "seat_5", owner).getOrThrow()
        val afterMove = repo.observeSeats(roomId).first()
        assertEquals("", afterMove.first { it.seatNumber == 0 }.occupantUid)
        assertEquals(owner.userId, afterMove.first { it.seatNumber == 5 }.occupantUid)
        assertEquals(1, afterMove.count { it.occupantUid == owner.userId })

        // TEST 9: Non-owner can take vacated Seat 0 WITHOUT changing room.ownerId or Owner permissions
        repo.takeSeat(roomId, "seat_0", guest).getOrThrow()
        val afterGuestSeat0 = repo.observeSeats(roomId).first()
        assertEquals(guest.userId, afterGuestSeat0.first { it.seatNumber == 0 }.occupantUid)
        assertEquals(owner.userId, repo.observeRoom(roomId).first()!!.ownerId)
        assertFalse(guest.userId in repo.observeRoom(roomId).first()!!.adminIds)

        // Leave Seat 0 vacates it cleanly
        repo.clearSeat(roomId, "seat_0")
        assertEquals("", repo.observeSeats(roomId).first().first { it.seatNumber == 0 }.occupantUid)

        // TEST 10: Permanent room-level Kick/Ban blocks rejoin & seats ONLY in that room, never other rooms
        repo.takeSeat(roomId, "seat_4", guest).getOrThrow()
        val kickLog = repo.kickUserWithReason(roomId, owner.userId, guest.userId, "Respect room rules").getOrThrow()
        assertEquals("ACTIVE", kickLog.status)

        val bansAfterKick = repo.observeRoomBans(roomId).first()
        assertTrue(bansAfterKick.any { it.userId == guest.userId && it.status == "ACTIVE" })
        // Removed from seat & blocked from rejoining or taking/inviting seat in demo_room_royal
        assertEquals("", repo.observeSeats(roomId).first().first { it.seatNumber == 4 }.occupantUid)
        assertTrue(repo.joinRoom(roomId, guest).isFailure)
        assertTrue(repo.takeSeat(roomId, "seat_6", guest).isFailure)
        assertTrue(repo.inviteToSeat(roomId, "seat_6", guest).isFailure)
        // Room-level only: kicked user CAN still join OTHER rooms
        assertTrue(repo.joinRoom(otherRoomId, guest).isSuccess)

        // Unkick restores access & sets ban/log status to INACTIVE
        repo.unkickUser(roomId, owner.userId, guest.userId).getOrThrow()
        val bansAfterUnkick = repo.observeRoomBans(roomId).first()
        assertTrue(bansAfterUnkick.none { it.userId == guest.userId && it.status == "ACTIVE" })
        val logsAfterUnkick = repo.observeRoomKickLogs(roomId).first()
        assertEquals("INACTIVE", logsAfterUnkick.first { it.id == kickLog.id }.status)
        assertTrue(repo.joinRoom(roomId, guest).isSuccess)
        assertTrue(repo.takeSeat(roomId, "seat_6", guest).isSuccess)

        // Verify findProfileByUidOrPartyId resolves by partyId or uid
        val byPartyId = repo.findProfileByUidOrPartyId(guest.partyId)
        assertEquals(guest.userId, byPartyId?.userId)
    }
}
