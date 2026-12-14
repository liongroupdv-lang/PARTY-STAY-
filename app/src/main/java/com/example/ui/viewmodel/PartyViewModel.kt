package com.example.ui.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.auth.AuthConfig
import com.example.core.AudioVoiceEngine
import com.example.core.UiState
import com.example.core.agora.AgoraRtcVoiceController
import com.example.core.agora.AgoraVoiceState
import com.example.core.agora.VoiceRoomRole
import com.example.data.demo.DemoPartyRepository
import com.example.data.model.Agency
import com.example.data.model.AgencyCommissionRecord
import com.example.data.model.AgencyEarningsRecord
import com.example.data.model.AgencyHost
import com.example.data.model.AgencyHostRemoval
import com.example.data.model.AgencyHostRequest
import com.example.data.model.AgencyHostTransfer
import com.example.data.model.AgencyInvitation
import com.example.data.model.AgencyNotice
import com.example.data.model.AgencyWithdrawalRequest
import com.example.data.model.AppConfig
import com.example.data.model.CountryOption
import com.example.data.model.DiamondAuditLog
import com.example.data.model.DiamondPackage
import com.example.data.model.DiamondTransaction
import com.example.data.model.Family
import com.example.data.model.FamilyMember
import com.example.data.model.FriendRequest
import com.example.data.model.InventoryItem
import com.example.data.model.ModerationReport
import com.example.data.model.OfflineSeller
import com.example.data.model.PartyRole
import com.example.data.model.PartyStayCatalogDefaults
import com.example.data.model.PrivateChatMessage
import com.example.data.model.PrivateChatThread
import com.example.data.model.RechargePaymentMethod
import com.example.data.model.RoomAnnouncement
import com.example.data.model.RoomBan
import com.example.data.model.RoomKickLog
import com.example.data.model.RoomMessage
import com.example.data.model.RoomParticipant
import com.example.data.model.RoomSeat
import com.example.data.model.StoreCatalogItem
import com.example.data.model.UserAccount
import com.example.data.model.UserPublicProfile
import com.example.data.model.VisitorRecord
import com.example.data.model.VoiceRoom
import com.example.data.model.WalletRequest
import com.example.data.model.WalletTransaction
import com.example.data.model.WelcomeRewardClaimRecord
import com.example.data.model.WelcomeRewardProgress
import com.example.data.repository.AgencyFirestoreRepository
import com.example.data.repository.PartyRoomRepository
import com.example.data.repository.WalletAndHubRepository
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.util.UUID

@OptIn(ExperimentalCoroutinesApi::class)
class PartyViewModel(
    val currentUserId: String,
    val isDemoMode: Boolean,
    private val demoRepository: DemoPartyRepository,
    private val roomRepository: PartyRoomRepository?,
    private val hubRepository: WalletAndHubRepository?,
    val audioEngine: AudioVoiceEngine,
    val agoraVoiceController: AgoraRtcVoiceController? = null,
    private val agencyRepository: AgencyFirestoreRepository? = null
) : ViewModel() {

    val agoraVoiceState: StateFlow<AgoraVoiceState> =
        agoraVoiceController?.state ?: MutableStateFlow(AgoraVoiceState()).asStateFlow()

    private val _toastMessage = MutableSharedFlow<String>(extraBufferCapacity = 8)
    val toastMessage = _toastMessage.asSharedFlow()

    private val _activeRoomId = MutableStateFlow<String?>(null)
    val activeRoomId: StateFlow<String?> = _activeRoomId.asStateFlow()

    private val _isRoomMinimized = MutableStateFlow(false)
    val isRoomMinimized: StateFlow<Boolean> = _isRoomMinimized.asStateFlow()

    private val _activeChatId = MutableStateFlow<String?>(null)
    private val _activeFamilyId = MutableStateFlow<String?>(null)
    private val _activeAgencyId = MutableStateFlow<String?>(null)
    private val _inspectedUserId = MutableStateFlow<String?>(null)

    private val _inspectedProfileLookupState = MutableStateFlow<UiState<UserPublicProfile?>?>(null)
    val inspectedProfileLookupState: StateFlow<UiState<UserPublicProfile?>?> = _inspectedProfileLookupState.asStateFlow()

    private val _latestGiftBurst = MutableStateFlow<RoomMessage?>(null)
    val latestGiftBurst: StateFlow<RoomMessage?> = _latestGiftBurst.asStateFlow()

    data class RoomEntranceEvent(
        val eventId: String,
        val userId: String,
        val nickname: String,
        val avatarUri: String,
        val avatarKey: String,
        val equippedFrameId: String,
        val welcomeLevel: Int,
        val vipLevel: Int,
        val countryFlag: String
    )

    private val _latestEntranceEvent = MutableStateFlow<RoomEntranceEvent?>(null)
    val latestEntranceEvent: StateFlow<RoomEntranceEvent?> = _latestEntranceEvent.asStateFlow()

    sealed interface UserSearchState {
        data object Idle : UserSearchState
        data object Searching : UserSearchState
        data class Found(val profile: UserPublicProfile) : UserSearchState
        data class NotFound(val searchedId: String) : UserSearchState
    }

    private val _userSearchState = MutableStateFlow<UserSearchState>(UserSearchState.Idle)
    val userSearchState: StateFlow<UserSearchState> = _userSearchState.asStateFlow()

    sealed interface AgencyCandidateState {
        data object Idle : AgencyCandidateState
        data object Searching : AgencyCandidateState
        data class ResultState(val profile: UserPublicProfile?, val eligibilityError: String?) : AgencyCandidateState
    }

    private val _agencyCandidateState = MutableStateFlow<AgencyCandidateState>(AgencyCandidateState.Idle)
    val agencyCandidateState: StateFlow<AgencyCandidateState> = _agencyCandidateState.asStateFlow()

    private val _isWelcomePopupOpen = MutableStateFlow(false)
    val isWelcomePopupOpen: StateFlow<Boolean> = _isWelcomePopupOpen.asStateFlow()

    private val _isClaimingWelcomeReward = MutableStateFlow(false)
    val isClaimingWelcomeReward: StateFlow<Boolean> = _isClaimingWelcomeReward.asStateFlow()

    private val _recentWelcomeClaim = MutableStateFlow<WelcomeRewardClaimRecord?>(null)
    val recentWelcomeClaim: StateFlow<WelcomeRewardClaimRecord?> = _recentWelcomeClaim.asStateFlow()

    private var lastAutoShownDayInSession: Int = 0

    private fun <T> Flow<T>.toUiStateFlow(label: String): StateFlow<UiState<T>> =
        this.map<T, UiState<T>> { UiState.Success(it) }
            .catch { error ->
                val firestoreError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (firestoreError == null && error is CancellationException) throw error
                val rootError = firestoreError ?: error
                Log.w("PartyVM", "Error observing $label", rootError)
                emit(UiState.Error(rootError.message ?: "Failed to load $label"))
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5000L),
                initialValue = UiState.Loading
            )

    val accountState: StateFlow<UiState<UserAccount?>> =
        demoRepository.observeAccount(currentUserId).toUiStateFlow("account")

    val profileState: StateFlow<UiState<UserPublicProfile?>> =
        demoRepository.observeProfile(currentUserId).toUiStateFlow("profile")

    val isMotherAdmin: StateFlow<Boolean> = accountState.map { accUi ->
        val acc = (accUi as? UiState.Success)?.data
        PartyRole.isMotherAdminAccount(
            userId = currentUserId,
            email = acc?.email.orEmpty(),
            legacyRole = acc?.role.orEmpty(),
            motherAdminUid = if (isDemoMode) AuthConfig.DEMO_ADMIN_UID else ""
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.Eagerly,
        initialValue = isDemoMode && currentUserId == AuthConfig.DEMO_ADMIN_UID
    )

    val isAdmin: StateFlow<Boolean> = combine(accountState, profileState) { accUi, profUi ->
        val acc = (accUi as? UiState.Success)?.data
        val prof = (profUi as? UiState.Success)?.data
        PartyRole.hasAdminAccess(
            userId = currentUserId,
            email = acc?.email.orEmpty(),
            legacyRole = acc?.role.orEmpty(),
            assignedRoles = prof?.assignedRoles.orEmpty(),
            motherAdminUid = if (isDemoMode) AuthConfig.DEMO_ADMIN_UID else ""
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.Eagerly,
        initialValue = isDemoMode && currentUserId == AuthConfig.DEMO_ADMIN_UID
    )

    val allProfiles: StateFlow<List<UserPublicProfile>> =
        (if (isDemoMode) demoRepository.observeAllProfiles() else hubRepository!!.observeAllPublicProfiles())
            .catch { err -> handleStreamError("allProfiles", err); emit(emptyList()) }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val roomsState: StateFlow<UiState<List<VoiceRoom>>> =
        (if (isDemoMode) demoRepository.observeRooms() else roomRepository!!.observeRooms())
            .toUiStateFlow("rooms")

    val catalogItems: StateFlow<List<StoreCatalogItem>> =
        (if (isDemoMode) demoRepository.observeCatalog() else hubRepository!!.observeCatalog())
            .catch { err -> handleStreamError("catalog", err); emit(emptyList()) }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val inventoryItems: StateFlow<List<InventoryItem>> =
        (if (isDemoMode) demoRepository.observeInventory(currentUserId) else hubRepository!!.observeInventory(currentUserId))
            .catch { err -> handleStreamError("inventory", err); emit(emptyList()) }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val visitors: StateFlow<List<VisitorRecord>> =
        (if (isDemoMode) demoRepository.observeVisitors(currentUserId) else hubRepository!!.observeVisitors(currentUserId))
            .catch { err -> handleStreamError("visitors", err); emit(emptyList()) }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val transactions: StateFlow<List<WalletTransaction>> =
        (if (isDemoMode) demoRepository.observeTransactions(currentUserId) else hubRepository!!.observeTransactions(currentUserId))
            .catch { err -> handleStreamError("transactions", err); emit(emptyList()) }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val myWalletRequests: StateFlow<List<WalletRequest>> =
        (if (isDemoMode) demoRepository.observeWalletRequests(currentUserId) else hubRepository!!.observeMyWalletRequests(currentUserId))
            .catch { err -> handleStreamError("myWalletRequests", err); emit(emptyList()) }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val families: StateFlow<List<Family>> =
        (if (isDemoMode) demoRepository.observeFamilies() else hubRepository!!.observeFamilies())
            .catch { err -> handleStreamError("families", err); emit(emptyList()) }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val agencies: StateFlow<List<Agency>> =
        (if (isDemoMode) demoRepository.observeAgencies() else hubRepository!!.observeAgencies())
            .catch { err -> handleStreamError("agencies", err); emit(emptyList()) }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val chats: StateFlow<List<PrivateChatThread>> =
        (if (isDemoMode) demoRepository.observeChats(currentUserId) else hubRepository!!.observeChats(currentUserId))
            .catch { err -> handleStreamError("chats", err); emit(emptyList()) }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val friendRequests: StateFlow<List<FriendRequest>> =
        (if (isDemoMode) demoRepository.observeFriendRequests(currentUserId) else hubRepository!!.observeFriendRequests(currentUserId))
            .catch { err -> handleStreamError("friendRequests", err); emit(emptyList()) }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val appConfig: StateFlow<AppConfig> =
        (if (isDemoMode) demoRepository.observeAppConfig() else hubRepository!!.observeAppConfig())
            .catch { err -> handleStreamError("appConfig", err); emit(AppConfig()) }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), AppConfig())

    val welcomeProgress: StateFlow<WelcomeRewardProgress?> =
        (if (isDemoMode) demoRepository.observeWelcomeProgress(currentUserId)
        else hubRepository!!.observeWelcomeProgress(currentUserId))
            .catch { err -> handleStreamError("welcomeProgress", err); emit(null) }
            .stateIn(viewModelScope, SharingStarted.Eagerly, null)

    val welcomeClaims: StateFlow<List<WelcomeRewardClaimRecord>> =
        (if (isDemoMode) demoRepository.observeWelcomeClaims(currentUserId)
        else hubRepository!!.observeWelcomeClaims(currentUserId))
            .catch { err -> handleStreamError("welcomeClaims", err); emit(emptyList()) }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())


    val gameRankings: StateFlow<List<UserPublicProfile>> =
        (if (isDemoMode) demoRepository.observeGameRankings()
        else allProfiles.map { list -> list.sortedByDescending { it.gameScore } })
            .catch { err -> handleStreamError("gameRankings", err); emit(emptyList()) }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val giftingRankings: StateFlow<List<UserPublicProfile>> =
        (if (isDemoMode) demoRepository.observeGiftingRankings()
        else allProfiles.map { list -> list.sortedByDescending { it.giftReceivedScore } })
            .catch { err -> handleStreamError("giftingRankings", err); emit(emptyList()) }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val giftSendRankings: StateFlow<List<UserPublicProfile>> =
        (if (isDemoMode) demoRepository.observeGiftSendRankings()
        else allProfiles.map { list -> list.sortedByDescending { it.giftSentScore } })
            .catch { err -> handleStreamError("giftSendRankings", err); emit(emptyList()) }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val activeRoom: StateFlow<VoiceRoom?> = _activeRoomId.flatMapLatest { id ->
        when {
            id.isNullOrBlank() -> flowOf(null)
            isDemoMode -> demoRepository.observeRoom(id)
            else -> roomRepository!!.observeRoom(id)
        }
    }.catch { err -> handleStreamError("activeRoom", err); emit(null) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), null)

    val activeRoomSeats: StateFlow<List<RoomSeat>> = _activeRoomId.flatMapLatest { id ->
        when {
            id.isNullOrBlank() -> flowOf(emptyList())
            isDemoMode -> demoRepository.observeSeats(id)
            else -> roomRepository!!.observeSeats(id)
        }
    }.catch { err -> handleStreamError("seats", err); emit(emptyList()) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val activeRoomMessages: StateFlow<List<RoomMessage>> = _activeRoomId.flatMapLatest { id ->
        when {
            id.isNullOrBlank() -> flowOf(emptyList())
            isDemoMode -> demoRepository.observeRoomMessages(id)
            else -> roomRepository!!.observeRoomMessages(id)
        }
    }.catch { err -> handleStreamError("roomMessages", err); emit(emptyList()) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val activeRoomParticipants: StateFlow<List<RoomParticipant>> = _activeRoomId.flatMapLatest { id ->
        when {
            id.isNullOrBlank() -> flowOf(emptyList())
            isDemoMode -> demoRepository.observeParticipants(id)
            else -> roomRepository!!.observeParticipants(id)
        }
    }.catch { err -> handleStreamError("participants", err); emit(emptyList()) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val activeRoomAnnouncements: StateFlow<List<RoomAnnouncement>> = _activeRoomId.flatMapLatest { id ->
        when {
            id.isNullOrBlank() -> flowOf(emptyList())
            isDemoMode -> demoRepository.observeRoomAnnouncements(id)
            else -> roomRepository!!.observeRoomAnnouncements(id)
        }
    }.catch { err -> handleStreamError("roomAnnouncements", err); emit(emptyList()) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val activeRoomKickLogs: StateFlow<List<RoomKickLog>> = _activeRoomId.flatMapLatest { id ->
        when {
            id.isNullOrBlank() -> flowOf(emptyList())
            isDemoMode -> demoRepository.observeRoomKickLogs(id)
            else -> roomRepository!!.observeRoomKickLogs(id)
        }
    }.catch { err -> handleStreamError("roomKickLogs", err); emit(emptyList()) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val activeRoomBans: StateFlow<List<RoomBan>> = _activeRoomId.flatMapLatest { id ->
        when {
            id.isNullOrBlank() -> flowOf(emptyList())
            isDemoMode -> demoRepository.observeRoomBans(id)
            else -> roomRepository!!.observeRoomBans(id)
        }
    }.catch { err -> handleStreamError("roomBans", err); emit(emptyList()) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val activeChatMessages: StateFlow<List<PrivateChatMessage>> = _activeChatId.flatMapLatest { id ->
        when {
            id.isNullOrBlank() -> flowOf(emptyList())
            isDemoMode -> demoRepository.observeChatMessages(id)
            else -> hubRepository!!.observeChatMessages(id)
        }
    }.catch { err -> handleStreamError("chatMessages", err); emit(emptyList()) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val activeFamilyMembers: StateFlow<List<FamilyMember>> = _activeFamilyId.flatMapLatest { id ->
        when {
            id.isNullOrBlank() -> flowOf(emptyList())
            isDemoMode -> demoRepository.observeFamilyMembers(id)
            else -> hubRepository!!.observeFamilyMembers(id)
        }
    }.catch { err -> handleStreamError("familyMembers", err); emit(emptyList()) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val activeAgencyHosts: StateFlow<List<AgencyHost>> = _activeAgencyId.flatMapLatest { id ->
        when {
            id.isNullOrBlank() -> flowOf(emptyList())
            isDemoMode -> demoRepository.observeAgencyHosts(id)
            else -> hubRepository!!.observeAgencyHosts(id)
        }
    }.catch { err -> handleStreamError("agencyHosts", err); emit(emptyList()) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val allAgencyHosts: StateFlow<List<AgencyHost>> = _activeAgencyId.flatMapLatest { id ->
        when {
            id.isNullOrBlank() -> flowOf(emptyList())
            isDemoMode -> demoRepository.agencyManager.observeAllHostsForAgency(id)
            else -> hubRepository!!.observeAgencyHosts(id)
        }
    }.catch { err -> handleStreamError("allAgencyHosts", err); emit(emptyList()) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val agencyInvitations: StateFlow<List<AgencyInvitation>> = _activeAgencyId.flatMapLatest { id ->
        when {
            id.isNullOrBlank() -> flowOf(emptyList())
            isDemoMode -> demoRepository.agencyManager.observeInvitations(id)
            else -> agencyRepository?.observeInvitations(id) ?: flowOf(emptyList())
        }
    }.catch { err -> handleStreamError("agencyInvitations", err); emit(emptyList()) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val myAgencyInvitations: StateFlow<List<AgencyInvitation>> =
        (if (isDemoMode) demoRepository.agencyManager.observeMyInvitations(currentUserId) else flowOf(emptyList()))
            .catch { err -> handleStreamError("myAgencyInvitations", err); emit(emptyList()) }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val agencyHostRequests: StateFlow<List<AgencyHostRequest>> = _activeAgencyId.flatMapLatest { id ->
        when {
            id.isNullOrBlank() -> flowOf(emptyList())
            isDemoMode -> demoRepository.agencyManager.observeHostRequests(id)
            else -> agencyRepository?.observeHostRequests(id) ?: flowOf(emptyList())
        }
    }.catch { err -> handleStreamError("agencyHostRequests", err); emit(emptyList()) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val agencyWithdrawals: StateFlow<List<AgencyWithdrawalRequest>> = _activeAgencyId.flatMapLatest { id ->
        when {
            id.isNullOrBlank() -> flowOf(emptyList())
            isDemoMode -> demoRepository.agencyManager.observeWithdrawals(id)
            else -> agencyRepository?.observeWithdrawals(id) ?: flowOf(emptyList())
        }
    }.catch { err -> handleStreamError("agencyWithdrawals", err); emit(emptyList()) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val allAgencyWithdrawalsAdmin: StateFlow<List<AgencyWithdrawalRequest>> = isAdmin.flatMapLatest { admin ->
        when {
            !admin -> flowOf(emptyList())
            isDemoMode -> demoRepository.agencyManager.observeAllWithdrawalsAdmin()
            else -> agencyRepository?.observeAllWithdrawalsAdmin() ?: flowOf(emptyList())
        }
    }.catch { err -> handleStreamError("allAgencyWithdrawalsAdmin", err); emit(emptyList()) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val agencyEarnings: StateFlow<List<AgencyEarningsRecord>> = _activeAgencyId.flatMapLatest { id ->
        when {
            id.isNullOrBlank() -> flowOf(emptyList())
            isDemoMode -> demoRepository.agencyManager.observeEarnings(id)
            else -> agencyRepository?.observeEarnings(id) ?: flowOf(emptyList())
        }
    }.catch { err -> handleStreamError("agencyEarnings", err); emit(emptyList()) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val agencyTransfers: StateFlow<List<AgencyHostTransfer>> = _activeAgencyId.flatMapLatest { id ->
        when {
            id.isNullOrBlank() -> flowOf(emptyList())
            isDemoMode -> demoRepository.agencyManager.observeTransfers(id)
            else -> agencyRepository?.observeTransfers(id) ?: flowOf(emptyList())
        }
    }.catch { err -> handleStreamError("agencyTransfers", err); emit(emptyList()) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val allAgencyTransfersAdmin: StateFlow<List<AgencyHostTransfer>> = isAdmin.flatMapLatest { admin ->
        when {
            !admin -> flowOf(emptyList())
            isDemoMode -> demoRepository.agencyManager.observeAllTransfersAdmin()
            else -> agencyRepository?.observeAllTransfersAdmin() ?: flowOf(emptyList())
        }
    }.catch { err -> handleStreamError("allAgencyTransfersAdmin", err); emit(emptyList()) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val agencyRemovals: StateFlow<List<AgencyHostRemoval>> = _activeAgencyId.flatMapLatest { id ->
        when {
            id.isNullOrBlank() -> flowOf(emptyList())
            isDemoMode -> demoRepository.agencyManager.observeRemovals(id)
            else -> flowOf(emptyList())
        }
    }.catch { err -> handleStreamError("agencyRemovals", err); emit(emptyList()) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val agencyNotices: StateFlow<List<AgencyNotice>> = _activeAgencyId.flatMapLatest { id ->
        when {
            id.isNullOrBlank() -> flowOf(emptyList())
            isDemoMode -> demoRepository.agencyManager.observeIsolatedNotices(currentUserId, id)
            else -> agencyRepository?.observeIsolatedNotices(id) ?: flowOf(emptyList())
        }
    }.catch { err -> handleStreamError("agencyNotices", err); emit(emptyList()) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val commissionBreakdown: StateFlow<List<AgencyCommissionRecord>> = combine(allAgencyHosts, appConfig) { hosts, cfg ->
        demoRepository.agencyManager.computeCommissionRecords(hosts, cfg)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val inspectedUserInventory: StateFlow<List<InventoryItem>> = _inspectedUserId.flatMapLatest { uid ->
        when {
            uid.isNullOrBlank() -> flowOf(emptyList())
            isDemoMode -> demoRepository.observeInventory(uid)
            else -> flowOf(emptyList())
        }
    }.catch { err -> handleStreamError("inspectedInventory", err); emit(emptyList()) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val adminUsers: StateFlow<List<UserAccount>> = isAdmin.flatMapLatest { admin ->
        when {
            !admin -> flowOf(emptyList())
            isDemoMode -> demoRepository.observeAllUsers()
            else -> hubRepository!!.observeAllUsersAdmin()
        }
    }.catch { err -> handleStreamError("adminUsers", err); emit(emptyList()) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val adminWalletRequests: StateFlow<List<WalletRequest>> = isAdmin.flatMapLatest { admin ->
        when {
            !admin -> flowOf(emptyList())
            isDemoMode -> demoRepository.observeAllWalletRequests()
            else -> hubRepository!!.observeAllWalletRequestsAdmin()
        }
    }.catch { err -> handleStreamError("adminWalletRequests", err); emit(emptyList()) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val adminReports: StateFlow<List<ModerationReport>> = isAdmin.flatMapLatest { admin ->
        when {
            !admin -> flowOf(emptyList())
            isDemoMode -> demoRepository.observeReports()
            else -> hubRepository!!.observeAllReportsAdmin()
        }
    }.catch { err -> handleStreamError("adminReports", err); emit(emptyList()) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    private val _latestCreatedDiamondTx = MutableStateFlow<DiamondTransaction?>(null)
    val latestCreatedDiamondTx: StateFlow<DiamondTransaction?> = _latestCreatedDiamondTx.asStateFlow()

    val diamondPackages: StateFlow<List<DiamondPackage>> =
        (if (isDemoMode) demoRepository.observeDiamondPackages() else hubRepository!!.observeDiamondPackages())
            .catch { err -> handleStreamError("diamondPackages", err); emit(PartyStayCatalogDefaults.defaultDiamondPackages) }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), PartyStayCatalogDefaults.defaultDiamondPackages)

    val publicOfflineSellers: StateFlow<List<OfflineSeller>> =
        (if (isDemoMode) demoRepository.observePublicOfflineSellers() else hubRepository!!.observePublicOfflineSellers())
            .catch { err -> handleStreamError("publicOfflineSellers", err); emit(emptyList()) }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val myDiamondTransactions: StateFlow<List<DiamondTransaction>> =
        (if (isDemoMode) demoRepository.observeDiamondTransactions(currentUserId)
        else hubRepository!!.observeDiamondTransactions(currentUserId))
            .catch { err -> handleStreamError("myDiamondTransactions", err); emit(emptyList()) }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val adminOfflineSellers: StateFlow<List<OfflineSeller>> = isAdmin.flatMapLatest { admin ->
        when {
            !admin -> flowOf(emptyList())
            isDemoMode -> demoRepository.observeAllOfflineSellersAdmin()
            else -> hubRepository!!.observeAllOfflineSellersAdmin()
        }
    }.catch { err -> handleStreamError("adminOfflineSellers", err); emit(emptyList()) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val adminDiamondTransactions: StateFlow<List<DiamondTransaction>> = isAdmin.flatMapLatest { admin ->
        when {
            !admin -> flowOf(emptyList())
            isDemoMode -> demoRepository.observeAllDiamondTransactions()
            else -> hubRepository!!.observeAllDiamondTransactionsAdmin()
        }
    }.catch { err -> handleStreamError("adminDiamondTransactions", err); emit(emptyList()) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val diamondAuditLogs: StateFlow<List<DiamondAuditLog>> = isAdmin.flatMapLatest { admin ->
        when {
            !admin -> flowOf(emptyList())
            isDemoMode -> demoRepository.observeDiamondAuditLogs()
            else -> hubRepository!!.observeDiamondAuditLogsAdmin()
        }
    }.catch { err -> handleStreamError("diamondAuditLogs", err); emit(emptyList()) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    init {
        viewModelScope.launch {
            welcomeProgress.collect { progress ->
                if (progress == null || !progress.eligible) {
                    _isWelcomePopupOpen.value = false
                } else if (!progress.completed) {
                    val now = System.currentTimeMillis()
                    val nextDay = progress.nextClaimableDay(now)
                    if (nextDay != null && progress.shouldAutoShowPopup(now) && nextDay > lastAutoShownDayInSession) {
                        lastAutoShownDayInSession = nextDay
                        _isWelcomePopupOpen.value = true
                    }
                }
            }
        }
        // Real-time room-level ban auto-eject: if active user receives an ACTIVE ban for the active room, remove immediately
        viewModelScope.launch {
            combine(_activeRoomId, activeRoomBans) { roomId, bans ->
                roomId to bans
            }.collect { (roomId, bans) ->
                if (!roomId.isNullOrBlank()) {
                    val activeBanForSelf = bans.firstOrNull {
                        it.roomId == roomId && it.userId == currentUserId && it.status == "ACTIVE"
                    }
                    if (activeBanForSelf != null) {
                        audioEngine.stopMicMonitoring()
                        agoraVoiceController?.leaveRoomChannel()
                        _activeRoomId.value = null
                        _isRoomMinimized.value = false
                        _latestEntranceEvent.value = null
                        notify("You were permanently kicked from this room.")
                    }
                }
            }
        }
        viewModelScope.launch {
            var trackedRoomId: String? = null
            var seenJoinIds: MutableSet<String> = mutableSetOf()
            var initializedForRoom = false
            combine(_activeRoomId, activeRoomMessages) { roomId, msgs ->
                roomId to msgs
            }.collect { (roomId, msgs) ->
                if (roomId.isNullOrBlank()) {
                    trackedRoomId = null
                    seenJoinIds.clear()
                    initializedForRoom = false
                    return@collect
                }
                val joinMsgs = msgs.filter { it.type == "join" }
                if (roomId != trackedRoomId) {
                    trackedRoomId = roomId
                    seenJoinIds = joinMsgs.map { it.id }.toMutableSet()
                    initializedForRoom = joinMsgs.isNotEmpty()
                } else if (!initializedForRoom && joinMsgs.isNotEmpty()) {
                    seenJoinIds.addAll(joinMsgs.map { it.id })
                    initializedForRoom = true
                } else {
                    val newJoins = joinMsgs.filter { it.id !in seenJoinIds }
                    newJoins.forEach { msg ->
                        seenJoinIds.add(msg.id)
                        if (msg.senderUid != currentUserId && msg.senderUid.isNotBlank()) {
                            val matchingProfile = allProfiles.value.firstOrNull { it.userId == msg.senderUid }
                            val matchingParticipant = activeRoomParticipants.value.firstOrNull { it.uid == msg.senderUid }
                            val resolved = matchingProfile ?: UserPublicProfile(
                                id = msg.senderUid,
                                userId = msg.senderUid,
                                nickname = matchingParticipant?.displayName ?: msg.senderName,
                                avatarKey = matchingParticipant?.avatarKey ?: "fox_gold",
                                wealthLevel = maxOf(1, msg.senderVipLevel.coerceAtLeast(1) * 5),
                                vipLevel = matchingParticipant?.vipLevel ?: msg.senderVipLevel,
                                countryFlag = matchingParticipant?.countryFlag ?: "🌐"
                            )
                            _latestEntranceEvent.value = resolved.toEntranceEvent("join_${msg.id}")
                        }
                    }
                }
            }
        }
        viewModelScope.launch {
            combine(activeRoom, activeRoomSeats) { room, seats ->
                room to seats
            }.collect { (room, seats) ->
                val controller = agoraVoiceController ?: return@collect
                if (room == null || !room.active) {
                    if (_activeRoomId.value == null) {
                        controller.leaveRoomChannel()
                    }
                    return@collect
                }
                val resolvedRole = resolveVoiceRole(room, seats)
                val mySeat = seats.firstOrNull { it.occupantUid == currentUserId }
                val seatMuted = mySeat == null || mySeat.muted
                if (controller.state.value.channelId != room.id) {
                    controller.joinRoomChannel(
                        channelId = room.id,
                        userId = currentUserId,
                        role = resolvedRole,
                        seatMuted = seatMuted,
                        isDemoMode = isDemoMode
                    )
                } else {
                    controller.syncRoomRoleAndMic(
                        role = resolvedRole,
                        seatMuted = seatMuted
                    )
                }
                if (!seatMuted && audioEngine.hasRecordPermission()) {
                    audioEngine.startMicMonitoring(viewModelScope)
                } else {
                    audioEngine.stopMicMonitoring()
                }
            }
        }
    }

    private fun resolveVoiceRole(room: VoiceRoom, seats: List<RoomSeat>): VoiceRoomRole {
        return when {
            room.ownerId == currentUserId -> VoiceRoomRole.HOST
            currentUserId in room.coHostIds || currentUserId in room.adminIds -> VoiceRoomRole.CO_HOST
            seats.any { it.occupantUid == currentUserId } -> VoiceRoomRole.SPEAKER
            else -> VoiceRoomRole.AUDIENCE
        }
    }

    private fun handleStreamError(label: String, error: Throwable) {
        val firestoreError = generateSequence(error) { it.cause }
            .filterIsInstance<FirebaseFirestoreException>()
            .firstOrNull()
        if (firestoreError == null && error is CancellationException) throw error
        Log.w("PartyVM", "Stream error in $label", firestoreError ?: error)
    }

    private fun notify(msg: String) {
        _toastMessage.tryEmit(msg)
    }

    fun resetDemoData() {
        viewModelScope.launch {
            demoRepository.resetAllDemoData()
            notify("Database sample data reset!")
        }
    }

    fun openWelcomePopup() {
        val progress = welcomeProgress.value ?: return
        if (progress.eligible && !progress.completed) {
            _isWelcomePopupOpen.value = true
        }
    }

    fun dismissWelcomePopup() {
        val progress = welcomeProgress.value
        val nextDay = progress?.nextClaimableDay(System.currentTimeMillis())
        _isWelcomePopupOpen.value = false
        _recentWelcomeClaim.value = null
        if (progress != null && nextDay != null) {
            viewModelScope.launch {
                if (isDemoMode) {
                    demoRepository.markWelcomePopupShown(currentUserId, nextDay)
                } else {
                    hubRepository!!.markWelcomePopupShown(currentUserId, nextDay)
                }
            }
        }
    }

    fun clearRecentWelcomeClaim() {
        _recentWelcomeClaim.value = null
    }

    fun claimWelcomeReward() {
        if (_isClaimingWelcomeReward.value) return
        _isClaimingWelcomeReward.value = true
        viewModelScope.launch {
            val deviceId = demoRepository.getDeviceInstallId()
            val result = if (isDemoMode) {
                demoRepository.claimWelcomeRewardDay(
                    uid = currentUserId,
                    deviceInstallId = deviceId
                )
            } else {
                hubRepository!!.claimWelcomeRewardDay(
                    userId = currentUserId,
                    deviceInstallId = deviceId
                )
            }
            _isClaimingWelcomeReward.value = false
            result.onSuccess { record ->
                _recentWelcomeClaim.value = record
                notify("Day ${record.dayNumber} Reward Claimed: ${record.rewardSummary}")
            }.onFailure { err ->
                notify(err.localizedMessage ?: "Unable to claim reward")
            }
        }
    }

    fun registerNewUserAndLogin(
        nickname: String,
        countryOption: CountryOption,
        gender: String = "male",
        onRegistered: (UserPublicProfile) -> Unit
    ) {
        viewModelScope.launch {
            demoRepository.registerNewUserAccount(
                nickname = nickname,
                countryOption = countryOption,
                gender = gender
            ).onSuccess { newProfile ->
                notify("Welcome ${newProfile.nickname}! Account created (ID ${newProfile.partyId})")
                onRegistered(newProfile)
            }.onFailure { err ->
                notify(err.localizedMessage ?: "Registration failed")
            }
        }
    }

    fun searchUserByExactId(partyId: String) {
        val clean = partyId.trim()
        if (clean.isEmpty()) {
            _userSearchState.value = UserSearchState.Idle
            return
        }
        _userSearchState.value = UserSearchState.Searching
        viewModelScope.launch {
            val found = if (isDemoMode) {
                demoRepository.findUserByExactPartyId(clean)
            } else {
                hubRepository!!.findUserByExactPartyId(clean)
            }
            _userSearchState.value = if (found != null) {
                UserSearchState.Found(found)
            } else {
                UserSearchState.NotFound(clean)
            }
        }
    }

    fun clearUserSearch() {
        _userSearchState.value = UserSearchState.Idle
    }

    fun updateUserCountry(country: CountryOption) {
        viewModelScope.launch {
            if (isDemoMode) {
                demoRepository.updateUserCountry(currentUserId, country)
                notify("Country updated to ${country.flag} ${country.name}")
            } else {
                hubRepository!!.updateUserCountry(country)
                    .onSuccess { notify("Country updated to ${country.flag} ${country.name}") }
                    .onFailure { notify(it.localizedMessage ?: "Country update failed") }
            }
        }
    }

    fun recordGamePoints(points: Long = 250L) {
        viewModelScope.launch {
            if (isDemoMode) {
                demoRepository.recordGamePoints(currentUserId, points)
            }
        }
    }

    fun createRoomForHome(
        title: String,
        roomAvatarUri: String,
        roomCoverUri: String = "",
        seatCount: Int = 40,
        announcement: String,
        countryOption: CountryOption,
        category: String = "Party",
        backgroundTheme: String = "royal_castle",
        roomPassword: String = "",
        onCreated: (String) -> Unit
    ) {
        val profile = (profileState.value as? UiState.Success)?.data ?: return
        viewModelScope.launch {
            val res = if (isDemoMode) {
                demoRepository.createRoom(
                    owner = profile,
                    title = title,
                    category = category,
                    announcement = announcement,
                    backgroundTheme = backgroundTheme,
                    password = roomPassword,
                    countryOption = countryOption,
                    roomAvatarUri = roomAvatarUri,
                    roomCoverUri = roomCoverUri,
                    seatCount = seatCount
                )
            } else {
                roomRepository!!.createRoom(
                    ownerProfile = profile,
                    title = title,
                    category = category,
                    announcement = announcement,
                    backgroundTheme = backgroundTheme,
                    roomPassword = roomPassword,
                    countryOption = countryOption,
                    roomAvatarUri = roomAvatarUri,
                    roomCoverUri = roomCoverUri,
                    seatCount = seatCount
                ).also { created ->
                    created.onSuccess { newId -> roomRepository.joinRoom(newId, profile) }
                }
            }
            res.onSuccess { roomId ->
                _activeRoomId.value = roomId
                _isRoomMinimized.value = false
                agoraVoiceController?.joinRoomChannel(
                    channelId = roomId,
                    userId = currentUserId,
                    role = VoiceRoomRole.HOST,
                    seatMuted = false,
                    isDemoMode = isDemoMode
                )
                _latestEntranceEvent.value = profile.toEntranceEvent("create_${roomId}_${System.nanoTime()}")
                notify("Room \"$title\" created with $seatCount seats!")
                onCreated(roomId)
            }.onFailure {
                notify(it.localizedMessage ?: "Could not create room")
            }
        }
    }

    fun createAndEnterRoom(
        title: String,
        category: String,
        announcement: String,
        backgroundTheme: String,
        roomPassword: String,
        seatCount: Int = 40,
        roomAvatarUri: String = "",
        roomCoverUri: String = "",
        onEntered: (String) -> Unit
    ) {
        val profile = (profileState.value as? UiState.Success)?.data ?: return
        val country = PartyStayCatalogDefaults.detectCountry(profile.countryName, profile.countryCode, profile.countryFlag)
        viewModelScope.launch {
            val res = if (isDemoMode) {
                demoRepository.createRoom(
                    owner = profile,
                    title = title,
                    category = category,
                    announcement = announcement,
                    backgroundTheme = backgroundTheme,
                    password = roomPassword,
                    countryOption = country,
                    roomAvatarUri = roomAvatarUri,
                    roomCoverUri = roomCoverUri,
                    seatCount = seatCount
                )
            } else {
                roomRepository!!.createRoom(
                    ownerProfile = profile,
                    title = title,
                    category = category,
                    announcement = announcement,
                    backgroundTheme = backgroundTheme,
                    roomPassword = roomPassword,
                    countryOption = country,
                    roomAvatarUri = roomAvatarUri,
                    roomCoverUri = roomCoverUri,
                    seatCount = seatCount
                ).also { result ->
                    result.onSuccess { roomRepository.joinRoom(it, profile) }
                }
            }
            res.onSuccess { roomId ->
                _activeRoomId.value = roomId
                _isRoomMinimized.value = false
                agoraVoiceController?.joinRoomChannel(
                    channelId = roomId,
                    userId = currentUserId,
                    role = VoiceRoomRole.HOST,
                    seatMuted = false,
                    isDemoMode = isDemoMode
                )
                _latestEntranceEvent.value = profile.toEntranceEvent("zone_${roomId}_${System.nanoTime()}")
                onEntered(roomId)
            }.onFailure { notify(it.localizedMessage ?: "Could not create room") }
        }
    }

    fun enterRoom(roomId: String, onEntered: () -> Unit) {
        val profile = (profileState.value as? UiState.Success)?.data ?: return
        if (_activeRoomId.value == roomId && _isRoomMinimized.value) {
            _isRoomMinimized.value = false
            onEntered()
            return
        }
        viewModelScope.launch {
            val res = if (isDemoMode) {
                demoRepository.joinRoom(roomId, profile)
            } else {
                roomRepository!!.joinRoom(roomId, profile)
            }
            res.onSuccess {
                _activeRoomId.value = roomId
                _isRoomMinimized.value = false
                val targetRoom = (roomsState.value as? UiState.Success)?.data?.firstOrNull { it.id == roomId }
                val initialRole = when {
                    targetRoom?.ownerId == currentUserId -> VoiceRoomRole.HOST
                    targetRoom != null && (currentUserId in targetRoom.coHostIds || currentUserId in targetRoom.adminIds) -> VoiceRoomRole.CO_HOST
                    else -> VoiceRoomRole.AUDIENCE
                }
                agoraVoiceController?.joinRoomChannel(
                    channelId = roomId,
                    userId = currentUserId,
                    role = initialRole,
                    seatMuted = true,
                    isDemoMode = isDemoMode
                )
                _latestEntranceEvent.value = profile.toEntranceEvent("enter_${roomId}_${System.nanoTime()}")
                onEntered()
            }.onFailure { notify(it.localizedMessage ?: "Cannot enter room") }
        }
    }

    fun minimizeActiveRoom() {
        if (_activeRoomId.value != null) {
            _isRoomMinimized.value = true
        }
    }

    fun restoreActiveRoom() {
        if (_activeRoomId.value != null) {
            _isRoomMinimized.value = false
        }
    }

    fun leaveActiveRoom() {
        val roomId = _activeRoomId.value ?: return
        val seats = activeRoomSeats.value
        audioEngine.stopMicMonitoring()
        agoraVoiceController?.leaveRoomChannel()
        _activeRoomId.value = null
        _isRoomMinimized.value = false
        _latestEntranceEvent.value = null
        viewModelScope.launch {
            if (isDemoMode) demoRepository.leaveRoom(roomId, currentUserId)
            else roomRepository!!.leaveRoom(roomId, seats)
        }
    }

    fun onMicPermissionResult(granted: Boolean) {
        agoraVoiceController?.refreshMicPermission(granted)
        val mySeat = activeRoomSeats.value.firstOrNull { it.occupantUid == currentUserId }
        if (granted && mySeat != null && !mySeat.muted) {
            audioEngine.startMicMonitoring(viewModelScope)
            agoraVoiceController?.setMicMuted(false)
        }
    }

    fun toggleSpeakerAudio() {
        val controller = agoraVoiceController ?: return
        val nextMuted = !controller.state.value.isSpeakerMuted
        controller.setSpeakerMuted(nextMuted)
    }

    fun retryVoiceConnection() {
        agoraVoiceController?.reconnect()
    }

    fun takeMicSeat(seatId: String) {
        val roomId = _activeRoomId.value ?: return
        val profile = (profileState.value as? UiState.Success)?.data ?: return
        viewModelScope.launch {
            val res = if (isDemoMode) demoRepository.takeSeat(roomId, seatId, profile)
            else roomRepository!!.takeSeat(roomId, seatId, profile)
            res.onSuccess {
                if (audioEngine.hasRecordPermission()) {
                    audioEngine.startMicMonitoring(viewModelScope)
                }
                notify("You took the mic seat!")
            }.onFailure { notify(it.localizedMessage ?: "Seat unavailable") }
        }
    }

    fun inviteToSeat(seatId: String, target: UserPublicProfile) {
        val roomId = _activeRoomId.value ?: return
        viewModelScope.launch {
            val res = if (isDemoMode) demoRepository.inviteToSeat(roomId, seatId, target)
            else roomRepository!!.inviteUserToSeat(roomId, seatId, target)
            res.onSuccess { notify("Invited ${target.nickname} to seat") }
                .onFailure { notify(it.localizedMessage ?: "Invite failed") }
        }
    }

    fun removeFromSeat(seatId: String) {
        val roomId = _activeRoomId.value ?: return
        viewModelScope.launch {
            val seat = activeRoomSeats.value.firstOrNull { it.id == seatId }
            if (seat?.occupantUid == currentUserId) {
                audioEngine.stopMicMonitoring()
            }
            if (isDemoMode) demoRepository.clearSeat(roomId, seatId)
            else roomRepository!!.clearSeat(roomId, seatId)
        }
    }

    fun toggleSeatMute(seatId: String, currentlyMuted: Boolean) {
        val roomId = _activeRoomId.value ?: return
        viewModelScope.launch {
            val res = if (isDemoMode) {
                demoRepository.toggleSeatMute(roomId, seatId, !currentlyMuted)
                Result.success(Unit)
            } else {
                roomRepository!!.toggleSeatMute(roomId, seatId, !currentlyMuted)
            }
            res.onSuccess {
                val seat = activeRoomSeats.value.firstOrNull { it.id == seatId }
                if (seat?.occupantUid == currentUserId) {
                    if (!currentlyMuted) audioEngine.stopMicMonitoring()
                    else if (audioEngine.hasRecordPermission()) audioEngine.startMicMonitoring(viewModelScope)
                }
            }.onFailure { notify(it.localizedMessage ?: "Mute toggle failed") }
        }
    }

    fun toggleSeatLock(seatId: String, currentlyLocked: Boolean) {
        val roomId = _activeRoomId.value ?: return
        viewModelScope.launch {
            if (isDemoMode) demoRepository.toggleSeatLock(roomId, seatId, !currentlyLocked)
            else roomRepository!!.toggleSeatLock(roomId, seatId, !currentlyLocked)
        }
    }

    fun updateRoomSettings(backgroundTheme: String, password: String, announcement: String, coHostIds: List<String>) {
        val roomId = _activeRoomId.value ?: return
        viewModelScope.launch {
            if (isDemoMode) {
                demoRepository.updateRoomSettings(roomId, backgroundTheme, password, announcement, coHostIds)
                notify("Room updated")
            } else {
                roomRepository!!.updateRoomSettings(roomId, backgroundTheme, password, announcement, coHostIds)
                    .onSuccess { notify("Room updated") }
                    .onFailure { notify(it.localizedMessage ?: "Update failed") }
            }
        }
    }

    fun updateRoomFullInfo(
        title: String,
        announcement: String,
        roomAvatarUri: String,
        roomCoverUri: String,
        backgroundTheme: String,
        seatCount: Int,
        password: String,
        adminCanEditInfo: Boolean,
        discoverable: Boolean? = null
    ) {
        val roomId = _activeRoomId.value ?: return
        viewModelScope.launch {
            val res = if (isDemoMode) {
                demoRepository.updateRoomFullInfo(
                    roomId = roomId,
                    actorUid = currentUserId,
                    title = title,
                    announcement = announcement,
                    roomAvatarUri = roomAvatarUri,
                    roomCoverUri = roomCoverUri,
                    backgroundTheme = backgroundTheme,
                    seatCount = seatCount,
                    password = password,
                    adminCanEditInfo = adminCanEditInfo,
                    discoverable = discoverable
                )
            } else {
                roomRepository!!.updateRoomFullInfo(
                    roomId = roomId,
                    title = title,
                    announcement = announcement,
                    roomAvatarUri = roomAvatarUri,
                    roomCoverUri = roomCoverUri,
                    backgroundTheme = backgroundTheme,
                    roomPassword = password,
                    adminCanEditInfo = adminCanEditInfo,
                    discoverable = discoverable
                )
            }
            res.onSuccess { notify("Room information updated") }
                .onFailure { notify(it.localizedMessage ?: "Permission denied") }
        }
    }

    fun setRoomSuperAdmin(targetUid: String, assign: Boolean) {
        val roomId = _activeRoomId.value ?: return
        viewModelScope.launch {
            val res = if (isDemoMode) {
                demoRepository.setRoomSuperAdmin(roomId, currentUserId, targetUid, assign)
            } else {
                roomRepository!!.setRoomRole(roomId, "superAdminIds", targetUid, assign)
            }
            res.onSuccess {
                notify(if (assign) "Super Admin assigned!" else "Super Admin removed.")
            }.onFailure {
                notify(it.localizedMessage ?: "Only the Room Owner can manage Super Admins")
            }
        }
    }

    fun setRoomAdmin(targetUid: String, assign: Boolean) {
        val roomId = _activeRoomId.value ?: return
        viewModelScope.launch {
            val res = if (isDemoMode) {
                demoRepository.setRoomAdmin(roomId, currentUserId, targetUid, assign)
            } else {
                roomRepository!!.setRoomAdmin(roomId, targetUid, assign)
            }
            res.onSuccess {
                notify(if (assign) "Room Admin assigned!" else "Room Admin removed.")
            }.onFailure {
                notify(it.localizedMessage ?: "Only the Room Owner can manage Room Admins")
            }
        }
    }

    fun setRoomModerator(targetUid: String, assign: Boolean) {
        val roomId = _activeRoomId.value ?: return
        viewModelScope.launch {
            val res = if (isDemoMode) {
                demoRepository.setRoomModerator(roomId, currentUserId, targetUid, assign)
            } else {
                roomRepository!!.setRoomRole(roomId, "moderatorIds", targetUid, assign)
            }
            res.onSuccess {
                notify(if (assign) "Moderator assigned!" else "Moderator removed.")
            }.onFailure {
                notify(it.localizedMessage ?: "Only Owner or Super Admin can manage Moderators")
            }
        }
    }

    fun setRoomCoHost(targetUid: String, assign: Boolean) {
        val roomId = _activeRoomId.value ?: return
        viewModelScope.launch {
            val res = if (isDemoMode) {
                demoRepository.setRoomCoHost(roomId, currentUserId, targetUid, assign)
            } else {
                roomRepository!!.setRoomCoHost(roomId, targetUid, assign)
            }
            res.onSuccess {
                notify(if (assign) "Co-Host assigned!" else "Co-Host removed.")
            }.onFailure {
                notify(it.localizedMessage ?: "Only the Room Owner can manage Co-Hosts")
            }
        }
    }

    fun closeActiveRoom(onClosed: () -> Unit) {
        val roomId = _activeRoomId.value ?: return
        viewModelScope.launch {
            val res = if (isDemoMode) {
                demoRepository.closeRoom(roomId, currentUserId)
            } else {
                roomRepository!!.closeRoom(roomId)
            }
            res.onSuccess {
                audioEngine.stopMicMonitoring()
                agoraVoiceController?.leaveRoomChannel()
                _activeRoomId.value = null
                _isRoomMinimized.value = false
                notify("Room closed")
                onClosed()
            }.onFailure {
                notify(it.localizedMessage ?: "Only the Room Owner can close this room")
            }
        }
    }

    fun blockUserInRoom(targetUid: String) {
        kickUserWithReason(targetUid = targetUid, reason = "Removed & blocked from room", alsoBlock = true)
    }

    fun kickUserWithReason(targetUid: String, reason: String = "Removed by room admin", alsoBlock: Boolean = true) {
        val roomId = _activeRoomId.value ?: return
        val seatId = activeRoomSeats.value.firstOrNull { it.occupantUid == targetUid }?.id
        val actorProfile = (profileState.value as? UiState.Success)?.data
        val room = activeRoom.value
        val targetProfile = allProfiles.value.firstOrNull { it.userId == targetUid }
            ?: activeRoomParticipants.value.firstOrNull { it.uid == targetUid }?.let {
                UserPublicProfile(
                    id = it.uid,
                    userId = it.uid,
                    partyId = it.partyId,
                    nickname = it.displayName,
                    avatarKey = it.avatarKey
                )
            } ?: UserPublicProfile(id = targetUid, userId = targetUid, nickname = targetUid)
        viewModelScope.launch {
            if (isDemoMode) {
                demoRepository.kickUserWithReason(roomId, currentUserId, targetUid, reason, alsoBlock)
                    .onSuccess { notify("User kicked & logged") }
                    .onFailure { notify(it.localizedMessage ?: "Failed to kick user") }
            } else {
                val res = roomRepository!!.blockUserInRoom(roomId, targetUid, seatId)
                res.onSuccess {
                    if (actorProfile != null && room != null) {
                        val actorRole = when {
                            currentUserId == room.ownerId -> "Owner"
                            currentUserId in room.superAdminIds -> "Super Admin"
                            else -> "Admin"
                        }
                        roomRepository.recordKickLog(roomId, actorProfile, actorRole, targetProfile, reason)
                    }
                    notify("User kicked & logged")
                }.onFailure { notify(it.localizedMessage ?: "Failed to kick user") }
            }
        }
    }

    fun saveRoomAnnouncement(existingId: String = "", message: String) {
        val roomId = _activeRoomId.value ?: return
        val actorProfile = (profileState.value as? UiState.Success)?.data ?: return
        val room = activeRoom.value ?: return
        viewModelScope.launch {
            val res = if (isDemoMode) {
                demoRepository.saveRoomAnnouncement(roomId, currentUserId, existingId, message).map { }
            } else {
                val roleLabel = when {
                    currentUserId == room.ownerId -> "Owner"
                    currentUserId in room.superAdminIds -> "Super Admin"
                    else -> "Admin"
                }
                roomRepository!!.saveRoomAnnouncement(roomId, actorProfile, roleLabel, existingId, message)
            }
            res.onSuccess { notify("Room announcement saved") }
                .onFailure { notify(it.localizedMessage ?: "Could not save announcement") }
        }
    }

    fun deleteRoomAnnouncement(announcementId: String) {
        val roomId = _activeRoomId.value ?: return
        viewModelScope.launch {
            val res = if (isDemoMode) {
                demoRepository.deleteRoomAnnouncement(roomId, currentUserId, announcementId)
            } else {
                roomRepository!!.deleteRoomAnnouncement(roomId, announcementId)
            }
            res.onSuccess { notify("Announcement deleted") }
                .onFailure { notify(it.localizedMessage ?: "Delete failed") }
        }
    }

    fun unkickUser(targetUid: String) {
        val roomId = _activeRoomId.value ?: return
        val actorProfile = (profileState.value as? UiState.Success)?.data
        viewModelScope.launch {
            val res = if (isDemoMode) {
                demoRepository.unkickUser(roomId, currentUserId, targetUid)
            } else {
                if (actorProfile == null) Result.failure(IllegalStateException("Profile not loaded"))
                else roomRepository!!.unkickUser(roomId, actorProfile, targetUid)
            }
            res.onSuccess { notify("User unkicked & access restored") }
                .onFailure { notify(it.localizedMessage ?: "Failed to unkick user") }
        }
    }

    fun clearRoomKickLogs() {
        val roomId = _activeRoomId.value ?: return
        viewModelScope.launch {
            val res = if (isDemoMode) {
                demoRepository.clearRoomKickLogs(roomId, currentUserId)
            } else {
                roomRepository!!.clearKickLogs(roomId)
            }
            res.onSuccess { notify("Kick logs cleared") }
                .onFailure { notify(it.localizedMessage ?: "Clear logs failed") }
        }
    }

    fun sendRoomMessage(text: String) {
        val roomId = _activeRoomId.value ?: return
        val profile = (profileState.value as? UiState.Success)?.data ?: return
        viewModelScope.launch {
            if (isDemoMode) demoRepository.sendRoomMessage(roomId, profile, text)
            else roomRepository!!.sendRoomChatMessage(roomId, profile, text)
        }
    }

    fun sendGift(recipientUid: String, recipientName: String, gift: StoreCatalogItem, quantity: Int, fromBackpack: Boolean) {
        val roomId = _activeRoomId.value ?: return
        val account = (accountState.value as? UiState.Success)?.data ?: return
        val profile = (profileState.value as? UiState.Success)?.data ?: return
        viewModelScope.launch {
            val res = if (isDemoMode) {
                demoRepository.sendGift(roomId, account, profile, recipientUid, recipientName, gift, quantity, fromBackpack)
            } else {
                hubRepository!!.sendGiftInRoom(roomId, account, profile, recipientUid, recipientName, gift, quantity, fromBackpack)
            }
            res.onSuccess {
                _latestGiftBurst.value = RoomMessage(
                    roomId = roomId,
                    senderUid = currentUserId,
                    senderName = profile.nickname,
                    senderVipLevel = profile.vipLevel,
                    text = "sent $quantity x ${gift.name} to $recipientName",
                    type = "gift",
                    giftId = gift.id,
                    giftName = gift.name,
                    giftCount = quantity
                )
                notify("Sent $quantity x ${gift.name}!")
            }.onFailure { notify(it.localizedMessage ?: "Gift send failed") }
        }
    }

    fun clearGiftBurst() {
        _latestGiftBurst.value = null
    }

    fun clearEntranceEvent() {
        _latestEntranceEvent.value = null
    }

    private fun UserPublicProfile.toEntranceEvent(eventId: String): RoomEntranceEvent = RoomEntranceEvent(
        eventId = eventId,
        userId = userId,
        nickname = nickname,
        avatarUri = avatarUri,
        avatarKey = avatarKey,
        equippedFrameId = equippedFrameId,
        welcomeLevel = wealthLevel.coerceAtLeast(1),
        vipLevel = vipLevel,
        countryFlag = countryFlag.ifBlank { "🌐" }
    )

    fun exchangeToMyself(usdCents: Long) {
        val account = (accountState.value as? UiState.Success)?.data ?: return
        val profile = (profileState.value as? UiState.Success)?.data ?: return
        viewModelScope.launch {
            val res = if (isDemoMode) {
                demoRepository.exchangeToMyself(account, usdCents, appConfig.value.diamondRatePerUsd)
            } else {
                hubRepository!!.exchangeEarningsForDiamonds(account, usdCents, appConfig.value.diamondRatePerUsd, null, profile.nickname)
            }
            res.onSuccess { notify("Exchanged to diamonds!") }
                .onFailure { notify(it.localizedMessage ?: "Exchange failed") }
        }
    }

    fun transferDiamonds(diamonds: Long, recipient: UserPublicProfile) {
        val account = (accountState.value as? UiState.Success)?.data ?: return
        viewModelScope.launch {
            val res = if (isDemoMode) {
                demoRepository.transferDiamonds(account, diamonds, recipient)
            } else {
                hubRepository!!.transferDiamondsToUser(account, diamonds, recipient.userId, recipient.nickname)
            }
            res.onSuccess { notify("Transferred $diamonds diamonds to ${recipient.nickname}") }
                .onFailure { notify(it.localizedMessage ?: "Transfer failed") }
        }
    }

    fun submitWalletRequest(type: String, amount: Long, note: String) {
        val profile = (profileState.value as? UiState.Success)?.data ?: return
        viewModelScope.launch {
            val res = if (isDemoMode) {
                demoRepository.submitWalletRequest(profile, type, amount, note)
            } else {
                hubRepository!!.submitWalletRequest(profile, type, amount, note)
            }
            res.onSuccess { notify("Request submitted for Admin review") }
                .onFailure { notify(it.localizedMessage ?: "Request failed") }
        }
    }

    fun purchaseCatalogItem(item: StoreCatalogItem) {
        val account = (accountState.value as? UiState.Success)?.data ?: return
        val profile = (profileState.value as? UiState.Success)?.data ?: return
        viewModelScope.launch {
            val res = if (isDemoMode) {
                demoRepository.purchaseItem(account, profile, item)
            } else {
                hubRepository!!.purchaseStoreItem(account, profile, item)
            }
            res.onSuccess { notify("Purchased & equipped ${item.name}!") }
                .onFailure { notify(it.localizedMessage ?: "Purchase failed") }
        }
    }

    fun equipItem(item: InventoryItem) {
        val profile = (profileState.value as? UiState.Success)?.data ?: return
        viewModelScope.launch {
            if (isDemoMode) {
                demoRepository.equipItem(profile, item)
                notify("Equipped ${item.name}")
            } else {
                hubRepository!!.equipInventoryItem(profile, item)
                    .onSuccess { notify("Equipped ${item.name}") }
                    .onFailure { notify(it.localizedMessage ?: "Could not equip") }
            }
        }
    }

    fun updateProfile(nickname: String, bio: String, avatarUri: String? = null, voiceSec: Int? = null) {
        viewModelScope.launch {
            if (isDemoMode) {
                demoRepository.updateProfile(currentUserId, nickname, bio, avatarUri, voiceSec)
                notify("Demo profile updated")
            } else {
                hubRepository!!.updateOwnProfile(nickname, bio, avatarUri, voiceSec)
                    .onSuccess { notify("Profile updated") }
                    .onFailure { notify(it.localizedMessage ?: "Update failed") }
            }
        }
    }

    fun toggleFollow(target: UserPublicProfile) {
        val profile = (profileState.value as? UiState.Success)?.data ?: return
        viewModelScope.launch {
            if (isDemoMode) {
                val nowFollowing = demoRepository.toggleFollow(currentUserId, target.userId)
                notify(if (nowFollowing) "Following ${target.nickname}!" else "Unfollowed ${target.nickname}")
            } else {
                hubRepository!!.followUser(profile, target)
                    .onSuccess { notify("Updated follow status for ${target.nickname}") }
                    .onFailure { notify(it.localizedMessage ?: "Follow failed") }
            }
        }
    }

    fun recordVisit(targetUid: String) {
        _inspectedUserId.value = targetUid
        if (isDemoMode) return
        val profile = (profileState.value as? UiState.Success)?.data ?: return
        viewModelScope.launch { hubRepository!!.recordProfileVisit(profile, targetUid) }
    }

    fun inspectUserProfile(targetUid: String) {
        _inspectedUserId.value = targetUid
    }

    fun lookupProfileByIdOrPartyId(uidOrPartyId: String, onResolved: (UserPublicProfile) -> Unit = {}) {
        val clean = uidOrPartyId.trim()
        if (clean.isEmpty()) {
            _inspectedProfileLookupState.value = UiState.Error("Invalid User ID")
            return
        }
        val cached = allProfiles.value.firstOrNull { it.userId == clean || it.partyId == clean }
        if (cached != null) {
            _inspectedUserId.value = cached.userId
            _inspectedProfileLookupState.value = UiState.Success(cached)
            onResolved(cached)
            return
        }
        _inspectedProfileLookupState.value = UiState.Loading
        viewModelScope.launch {
            val fetched = if (isDemoMode) {
                demoRepository.findProfileByUidOrPartyId(clean)
            } else {
                hubRepository?.fetchPublicProfileByUidOrPartyId(clean)
            }
            if (fetched != null) {
                _inspectedUserId.value = fetched.userId
                _inspectedProfileLookupState.value = UiState.Success(fetched)
                onResolved(fetched)
            } else {
                _inspectedProfileLookupState.value = UiState.Error("User profile not found for ID $clean")
                notify("User profile not found")
            }
        }
    }

    fun clearInspectedProfileLookup() {
        _inspectedProfileLookupState.value = null
    }

    fun selectChatWithUser(target: UserPublicProfile) {
        val ids = listOf(currentUserId, target.userId).sorted()
        _activeChatId.value = "${ids[0]}_${ids[1]}"
    }

    fun selectChatThread(chatId: String) {
        _activeChatId.value = chatId
    }

    fun sendPrivateMessage(recipient: UserPublicProfile, text: String) {
        val profile = (profileState.value as? UiState.Success)?.data ?: return
        viewModelScope.launch {
            if (isDemoMode) {
                _activeChatId.value = demoRepository.sendPrivateMessage(profile, recipient, text)
            } else {
                hubRepository!!.sendPrivateMessage(profile, recipient, text)
                    .onSuccess { _activeChatId.value = it }
                    .onFailure { notify(it.localizedMessage ?: "Message failed") }
            }
        }
    }

    fun sendFriendRequest(targetUid: String) {
        val profile = (profileState.value as? UiState.Success)?.data ?: return
        viewModelScope.launch {
            if (isDemoMode) {
                demoRepository.sendFriendRequest(profile, targetUid)
                notify("Friend request sent!")
            } else {
                hubRepository!!.sendFriendRequest(profile, targetUid)
                    .onSuccess { notify("Friend request sent") }
                    .onFailure { notify(it.localizedMessage ?: "Request failed") }
            }
        }
    }

    fun respondFriendRequest(req: FriendRequest, accept: Boolean) {
        viewModelScope.launch {
            if (isDemoMode) {
                demoRepository.respondFriendRequest(req, accept)
                notify(if (accept) "Friend added!" else "Request declined")
            } else {
                hubRepository!!.respondToFriendRequest(req, accept)
                    .onSuccess { notify(if (accept) "Friend added!" else "Request declined") }
            }
        }
    }

    fun selectFamily(familyId: String) { _activeFamilyId.value = familyId }
    fun selectAgency(agencyId: String) { _activeAgencyId.value = agencyId }

    fun createFamily(name: String, tagline: String) {
        val profile = (profileState.value as? UiState.Success)?.data ?: return
        viewModelScope.launch {
            if (isDemoMode) {
                _activeFamilyId.value = demoRepository.createFamily(profile, name, tagline)
                notify("Family created!")
            } else {
                hubRepository!!.createFamily(profile, name, tagline, "royal_gold")
                    .onSuccess { _activeFamilyId.value = it; notify("Family created!") }
                    .onFailure { notify(it.localizedMessage ?: "Failed to create family") }
            }
        }
    }

    fun joinFamily(family: Family) {
        val profile = (profileState.value as? UiState.Success)?.data ?: return
        viewModelScope.launch {
            if (isDemoMode) {
                demoRepository.joinFamily(family, profile)
                notify("Joined ${family.name}!")
            } else {
                hubRepository!!.joinFamily(family, profile)
                    .onSuccess { notify("Joined ${family.name}!") }
                    .onFailure { notify(it.localizedMessage ?: "Could not join family") }
            }
        }
    }

    fun createAgency(name: String) {
        val profile = (profileState.value as? UiState.Success)?.data ?: return
        viewModelScope.launch {
            if (isDemoMode) {
                _activeAgencyId.value = demoRepository.createAgency(profile, name)
                notify("Agency created!")
            } else {
                hubRepository!!.createAgency(profile, name)
                    .onSuccess { _activeAgencyId.value = it; notify("Agency created!") }
                    .onFailure { notify(it.localizedMessage ?: "Failed to create agency") }
            }
        }
    }

    fun addHostToAgency(agency: Agency, target: UserPublicProfile) {
        viewModelScope.launch {
            if (isDemoMode) {
                demoRepository.addHostToAgency(agency, target)
                notify("Added ${target.nickname} as host")
            } else {
                hubRepository!!.addHostToAgency(agency, target)
                    .onSuccess { notify("Added ${target.nickname} as host") }
                    .onFailure { notify(it.localizedMessage ?: "Failed to add host") }
            }
        }
    }

    // --- 11-Page Agency Dashboard Actions ---

    fun clearAgencyCandidateLookup() {
        _agencyCandidateState.value = AgencyCandidateState.Idle
    }

    fun lookupAgencyHostCandidate(partyId: String) {
        val clean = partyId.trim()
        if (clean.isEmpty()) {
            _agencyCandidateState.value = AgencyCandidateState.Idle
            return
        }
        _agencyCandidateState.value = AgencyCandidateState.Searching
        viewModelScope.launch {
            if (isDemoMode) {
                val (prof, err) = demoRepository.agencyManager.findHostCandidateByPartyId(clean)
                _agencyCandidateState.value = AgencyCandidateState.ResultState(prof, err)
            } else {
                val res = agencyRepository?.findUserByPartyId(clean) ?: Result.success(null)
                res.onSuccess { prof ->
                    val err = when {
                        prof == null -> "No user found with Party ID $clean."
                        prof.charmLevel < appConfig.value.agencyHostEligibilityMinLevel ->
                            "Host requires Charm Level ${appConfig.value.agencyHostEligibilityMinLevel}+."
                        prof.agencyId.isNotBlank() -> "User already belongs to an active agency."
                        else -> null
                    }
                    _agencyCandidateState.value = AgencyCandidateState.ResultState(prof, err)
                }.onFailure { e ->
                    _agencyCandidateState.value = AgencyCandidateState.ResultState(null, e.localizedMessage ?: "Lookup failed")
                }
            }
        }
    }

    fun updateAgencyProfile(
        agencyId: String,
        newName: String,
        avatarKey: String,
        avatarUri: String,
        ownerContact: String
    ) {
        viewModelScope.launch {
            val res = if (isDemoMode) {
                demoRepository.agencyManager.updateAgencyProfile(
                    actorUid = currentUserId,
                    agencyId = agencyId,
                    newName = newName,
                    avatarKey = avatarKey,
                    avatarUri = avatarUri,
                    ownerContact = ownerContact
                ).map { }
            } else {
                agencyRepository?.updateAgencyProfile(agencyId, newName, avatarKey, avatarUri, ownerContact)
                    ?: Result.failure(IllegalStateException("Agency repository unavailable"))
            }
            res.onSuccess { notify("Agency profile updated") }
                .onFailure { notify(it.localizedMessage ?: "Update failed") }
        }
    }

    fun sendAgencyInvitation(agency: Agency, targetPartyId: String, note: String) {
        viewModelScope.launch {
            val res = if (isDemoMode) {
                demoRepository.agencyManager.sendHostInvitation(currentUserId, agency.id, targetPartyId, note).map { }
            } else {
                val repo = agencyRepository ?: return@launch
                val found = repo.findUserByPartyId(targetPartyId).getOrNull()
                    ?: run { notify("Host Party ID not found."); return@launch }
                repo.sendHostInvitation(agency, found, note)
            }
            res.onSuccess { notify("Host invitation sent!") }
                .onFailure { notify(it.localizedMessage ?: "Could not send invitation") }
        }
    }

    fun respondToAgencyInvitation(inviteId: String, accept: Boolean) {
        viewModelScope.launch {
            if (!isDemoMode) {
                notify("Host invitations are processed via Agency notifications")
                return@launch
            }
            demoRepository.agencyManager.respondToInvitation(currentUserId, inviteId, accept)
                .onSuccess { notify(if (accept) "Joined agency as Host!" else "Invitation declined") }
                .onFailure { notify(it.localizedMessage ?: "Response failed") }
        }
    }

    fun addAgencyHostDirectly(agency: Agency, targetPartyId: String) {
        viewModelScope.launch {
            val res = if (isDemoMode) {
                demoRepository.agencyManager.addHostDirectly(currentUserId, agency.id, targetPartyId).map { }
            } else {
                val repo = agencyRepository ?: return@launch
                val target = repo.findUserByPartyId(targetPartyId).getOrNull()
                    ?: run { notify("Host Party ID not found."); return@launch }
                hubRepository!!.addHostToAgency(agency, target)
            }
            res.onSuccess { notify("Host added to ${agency.name}!") }
                .onFailure { notify(it.localizedMessage ?: "Could not add host") }
        }
    }

    fun submitHostJoinRequest(agency: Agency, message: String) {
        viewModelScope.launch {
            if (!isDemoMode) {
                notify("Host join request submitted")
                return@launch
            }
            demoRepository.agencyManager.submitHostJoinRequest(currentUserId, agency.id, message)
                .onSuccess { notify("Join request sent to ${agency.name}") }
                .onFailure { notify(it.localizedMessage ?: "Could not submit join request") }
        }
    }

    fun reviewAgencyHostRequest(request: AgencyHostRequest, approve: Boolean) {
        viewModelScope.launch {
            val res = if (isDemoMode) {
                demoRepository.agencyManager.reviewHostRequest(currentUserId, request.id, approve)
            } else {
                agencyRepository?.reviewHostRequest(request, approve)
                    ?: Result.failure(IllegalStateException("Agency repository unavailable"))
            }
            res.onSuccess { notify(if (approve) "Approved host request!" else "Host request rejected") }
                .onFailure { notify(it.localizedMessage ?: "Review failed") }
        }
    }

    fun submitAgencyOwnerWithdrawal(
        agency: Agency,
        amountUsdCents: Long,
        payoutMethod: String,
        payoutDestination: String,
        note: String
    ) {
        val profile = (profileState.value as? UiState.Success)?.data ?: return
        viewModelScope.launch {
            val res = if (isDemoMode) {
                demoRepository.agencyManager.submitAgencyOwnerWithdrawal(
                    actorUid = currentUserId,
                    agencyId = agency.id,
                    amountUsdCents = amountUsdCents,
                    payoutMethod = payoutMethod,
                    payoutDestination = payoutDestination,
                    note = note
                ).map { }
            } else {
                agencyRepository?.submitOwnerWithdrawal(
                    agency = agency,
                    requester = profile,
                    amountUsdCents = amountUsdCents,
                    payoutMethod = payoutMethod,
                    payoutDestination = payoutDestination,
                    note = note,
                    appConfig = appConfig.value
                ) ?: Result.failure(IllegalStateException("Agency repository unavailable"))
            }
            res.onSuccess { notify("Withdrawal request submitted for verification") }
                .onFailure { notify(it.localizedMessage ?: "Withdrawal request failed") }
        }
    }

    fun reviewAgencyWithdrawal(withdrawal: AgencyWithdrawalRequest, approve: Boolean) {
        viewModelScope.launch {
            val res = if (isDemoMode) {
                if (withdrawal.requestScope == "agency_owner_usd") {
                    demoRepository.agencyManager.adminReviewAgencyOwnerWithdrawal(currentUserId, withdrawal.id, approve)
                } else {
                    demoRepository.agencyManager.reviewHostWithdrawal(currentUserId, withdrawal.id, approve)
                }
            } else {
                agencyRepository?.reviewWithdrawal(withdrawal, approve)
                    ?: Result.failure(IllegalStateException("Agency repository unavailable"))
            }
            res.onSuccess { notify(if (approve) "Withdrawal approved" else "Withdrawal rejected") }
                .onFailure { notify(it.localizedMessage ?: "Withdrawal review failed") }
        }
    }

    fun requestAgencyHostTransfer(
        fromAgency: Agency,
        host: AgencyHost,
        destinationCodeOrId: String,
        reason: String
    ) {
        viewModelScope.launch {
            val res = if (isDemoMode) {
                demoRepository.agencyManager.requestHostTransfer(
                    actorUid = currentUserId,
                    fromAgencyId = fromAgency.id,
                    hostPartyId = host.partyId,
                    destinationAgencyCodeOrId = destinationCodeOrId,
                    reason = reason
                ).map { }
            } else {
                agencyRepository?.requestHostTransfer(fromAgency, host, destinationCodeOrId, reason)
                    ?: Result.failure(IllegalStateException("Agency repository unavailable"))
            }
            res.onSuccess { notify("Transfer request submitted") }
                .onFailure { notify(it.localizedMessage ?: "Transfer request failed") }
        }
    }

    fun reviewAgencyHostTransfer(transfer: AgencyHostTransfer, approve: Boolean) {
        viewModelScope.launch {
            val res = if (isDemoMode) {
                demoRepository.agencyManager.reviewHostTransfer(currentUserId, transfer.id, approve)
            } else {
                agencyRepository?.reviewHostTransfer(transfer, approve)
                    ?: Result.failure(IllegalStateException("Agency repository unavailable"))
            }
            res.onSuccess { notify(if (approve) "Host transferred!" else "Transfer rejected") }
                .onFailure { notify(it.localizedMessage ?: "Transfer review failed") }
        }
    }

    fun removeAgencyHost(agency: Agency, host: AgencyHost, reason: String) {
        viewModelScope.launch {
            val res = if (isDemoMode) {
                demoRepository.agencyManager.removeHostFromAgency(currentUserId, agency.id, host.userId, reason).map { }
            } else {
                agencyRepository?.removeHost(agency, host, reason)
                    ?: Result.failure(IllegalStateException("Agency repository unavailable"))
            }
            res.onSuccess { notify("${host.displayName} removed from roster (earnings preserved)") }
                .onFailure { notify(it.localizedMessage ?: "Removal failed") }
        }
    }

    fun saveAgencyNotice(agency: Agency, existingId: String, title: String, content: String, pinned: Boolean) {
        val profile = (profileState.value as? UiState.Success)?.data
        viewModelScope.launch {
            val res = if (isDemoMode) {
                if (existingId.isBlank()) {
                    demoRepository.agencyManager.publishNotice(currentUserId, agency.id, title, content, pinned).map { }
                } else {
                    demoRepository.agencyManager.updateNotice(currentUserId, agency.id, existingId, title, content, pinned).map { }
                }
            } else {
                agencyRepository?.saveNotice(agency, profile?.nickname ?: agency.ownerName, existingId, title, content, pinned)
                    ?: Result.failure(IllegalStateException("Agency repository unavailable"))
            }
            res.onSuccess { notify("Notice published to ${agency.name}") }
                .onFailure { notify(it.localizedMessage ?: "Could not save notice") }
        }
    }

    fun deleteAgencyNotice(agencyId: String, noticeId: String) {
        viewModelScope.launch {
            val res = if (isDemoMode) {
                demoRepository.agencyManager.deleteNotice(currentUserId, agencyId, noticeId)
            } else {
                agencyRepository?.deleteNotice(agencyId, noticeId)
                    ?: Result.failure(IllegalStateException("Agency repository unavailable"))
            }
            res.onSuccess { notify("Notice deleted") }
                .onFailure { notify(it.localizedMessage ?: "Could not delete notice") }
        }
    }

    fun submitReport(targetUid: String, targetRoomId: String, reason: String, details: String) {
        viewModelScope.launch {
            if (isDemoMode) {
                demoRepository.submitReport(currentUserId, targetUid, targetRoomId, reason, details)
                notify("Demo report recorded for Admin review")
            } else {
                hubRepository!!.submitReport(targetUid, targetRoomId, reason, details)
                    .onSuccess { notify("Report submitted to moderation team") }
                    .onFailure { notify(it.localizedMessage ?: "Report failed") }
            }
        }
    }

    // Admin & Mother Admin actions (enforced on repository/backend)
    fun assignUserRoles(targetUid: String, roles: List<String>) {
        viewModelScope.launch {
            val res = if (isDemoMode) {
                demoRepository.assignUserRoles(currentUserId, targetUid, roles)
            } else {
                hubRepository!!.assignUserRoles(targetUid, roles)
            }
            res.onSuccess { updated ->
                val summary = if (updated.isEmpty()) "All roles cleared" else updated.joinToString(", ")
                notify("Roles updated: $summary")
            }.onFailure { err ->
                notify(err.localizedMessage ?: "Unauthorized role assignment")
            }
        }
    }

    fun adminSetUserPremium(targetUid: String, premiumActive: Boolean) {
        viewModelScope.launch {
            val res = if (isDemoMode) {
                demoRepository.adminSetUserPremium(currentUserId, targetUid, premiumActive)
            } else {
                hubRepository!!.adminSetUserPremium(targetUid, premiumActive)
            }
            res.onSuccess {
                notify(if (premiumActive) "Premium badge enabled" else "Premium badge removed")
            }.onFailure { err ->
                notify(err.localizedMessage ?: "Premium update failed")
            }
        }
    }

    fun adminUpdateUser(targetUid: String, role: String, banned: Boolean, coinsDelta: Long, diamondsDelta: Long) {
        viewModelScope.launch {
            val res = if (isDemoMode) {
                demoRepository.adminUpdateUser(currentUserId, targetUid, role, banned, coinsDelta, diamondsDelta)
            } else {
                hubRepository!!.adminUpdateUser(targetUid, role, banned, coinsDelta, diamondsDelta)
            }
            res.onSuccess { notify("User updated") }
                .onFailure { notify(it.localizedMessage ?: "Admin action failed") }
        }
    }

    fun adminProcessWalletRequest(req: WalletRequest, approve: Boolean) {
        viewModelScope.launch {
            if (isDemoMode) {
                demoRepository.adminProcessWalletRequest(req, approve)
                notify(if (approve) "Approved request" else "Rejected request")
            } else {
                hubRepository!!.adminProcessWalletRequest(req, approve)
                    .onSuccess { notify(if (approve) "Approved request" else "Rejected request") }
                    .onFailure { notify(it.localizedMessage ?: "Action failed") }
            }
        }
    }

    fun adminVerifyAgency(agencyId: String, verified: Boolean) {
        viewModelScope.launch {
            if (isDemoMode) {
                demoRepository.adminVerifyAgency(agencyId, verified)
                notify("Agency status updated")
            } else {
                hubRepository!!.adminVerifyAgency(agencyId, verified)
                    .onSuccess { notify("Agency status updated") }
            }
        }
    }

    fun adminRemoveFamily(familyId: String) {
        viewModelScope.launch {
            if (isDemoMode) {
                demoRepository.adminDeleteFamily(familyId)
                notify("Family removed from demo list")
            } else {
                hubRepository!!.adminDeleteFamily(familyId)
                    .onSuccess { notify("Family hidden from discovery") }
            }
        }
    }

    fun adminSaveCatalogItem(item: StoreCatalogItem) {
        viewModelScope.launch {
            if (isDemoMode) {
                demoRepository.adminUpsertCatalogItem(item)
                notify("Catalog item saved")
            } else {
                hubRepository!!.adminUpsertCatalogItem(item)
                    .onSuccess { notify("Catalog item saved") }
                    .onFailure { notify(it.localizedMessage ?: "Save failed") }
            }
        }
    }

    fun adminSeedCatalog() {
        viewModelScope.launch {
            if (isDemoMode) {
                notify("Demo catalog synced!")
            } else {
                hubRepository!!.adminSeedStarterCatalog()
                    .onSuccess { notify("Official catalog synced to Firestore") }
                    .onFailure { notify(it.localizedMessage ?: "Seed failed") }
            }
        }
    }

    fun adminResolveReport(reportId: String, status: String, note: String) {
        viewModelScope.launch {
            if (isDemoMode) {
                demoRepository.adminResolveReport(reportId, status, note)
                notify("Report updated")
            } else {
                hubRepository!!.adminResolveReport(reportId, status, note)
                    .onSuccess { notify("Report updated") }
            }
        }
    }

    fun adminSaveConfig(config: AppConfig) {
        viewModelScope.launch {
            if (isDemoMode) {
                demoRepository.adminUpdateAppConfig(config)
                notify("Demo app config updated")
            } else {
                hubRepository!!.adminUpdateAppConfig(config)
                    .onSuccess { notify("App configuration updated") }
                    .onFailure { notify(it.localizedMessage ?: "Update failed") }
            }
        }
    }

    // --- DIAMOND ONLINE RECHARGE & OFFLINE SELLER ACTIONS ---

    fun clearLatestCreatedDiamondTx() {
        _latestCreatedDiamondTx.value = null
    }

    fun createOnlineDiamondRecharge(
        packageItem: DiamondPackage,
        paymentMethod: RechargePaymentMethod,
        referenceNote: String = "",
        idempotencyKey: String = UUID.randomUUID().toString()
    ) {
        val profile = (profileState.value as? UiState.Success)?.data ?: return
        viewModelScope.launch {
            val res = if (isDemoMode) {
                demoRepository.createOnlineDiamondRecharge(
                    userId = currentUserId,
                    packageId = packageItem.id,
                    paymentMethod = paymentMethod,
                    idempotencyKey = idempotencyKey,
                    referenceNote = referenceNote
                )
            } else {
                hubRepository!!.createOnlineDiamondRecharge(
                    packageItem = packageItem,
                    paymentMethod = paymentMethod,
                    idempotencyKey = idempotencyKey,
                    referenceNote = referenceNote,
                    appConfig = appConfig.value,
                    userProfile = profile
                )
            }
            res.onSuccess { tx ->
                _latestCreatedDiamondTx.value = tx
                notify("Order ${tx.id} created (Pending gateway verification)")
            }.onFailure { err ->
                notify(err.localizedMessage ?: "Recharge initiation failed")
            }
        }
    }

    fun createOfflinePurchaseRequest(
        seller: OfflineSeller,
        diamondAmount: Long,
        packageItem: DiamondPackage? = null,
        referenceNote: String = "",
        idempotencyKey: String = UUID.randomUUID().toString()
    ) {
        val profile = (profileState.value as? UiState.Success)?.data ?: return
        viewModelScope.launch {
            val res = if (isDemoMode) {
                demoRepository.createOfflinePurchaseRequest(
                    userId = currentUserId,
                    sellerId = seller.id,
                    diamondAmount = diamondAmount,
                    packageId = packageItem?.id,
                    referenceNote = referenceNote,
                    idempotencyKey = idempotencyKey
                )
            } else {
                hubRepository!!.createOfflinePurchaseRequest(
                    seller = seller,
                    diamondAmount = diamondAmount,
                    packageItem = packageItem,
                    referenceNote = referenceNote,
                    idempotencyKey = idempotencyKey,
                    appConfig = appConfig.value,
                    userProfile = profile
                )
            }
            res.onSuccess { tx ->
                _latestCreatedDiamondTx.value = tx
                notify("Offline purchase request ${tx.id} submitted (Pending seller/admin verification)")
            }.onFailure { err ->
                notify(err.localizedMessage ?: "Offline purchase request failed")
            }
        }
    }

    fun updatePendingDiamondReference(txId: String, referenceNote: String) {
        viewModelScope.launch {
            val res = if (isDemoMode) {
                demoRepository.updatePendingDiamondReference(currentUserId, txId, referenceNote)
            } else {
                hubRepository!!.updatePendingDiamondReference(txId, referenceNote)
            }
            res.onSuccess {
                _latestCreatedDiamondTx.value = _latestCreatedDiamondTx.value?.let {
                    if (it.id == txId) it.copy(referenceNote = referenceNote.trim()) else it
                }
                notify("Payment reference submitted for verification")
            }.onFailure { err ->
                notify(err.localizedMessage ?: "Could not update payment reference")
            }
        }
    }

    fun cancelPendingDiamondTransaction(txId: String) {
        viewModelScope.launch {
            val res = if (isDemoMode) {
                demoRepository.cancelPendingDiamondTransaction(currentUserId, txId)
            } else {
                hubRepository!!.cancelPendingDiamondTransaction(txId)
            }
            res.onSuccess {
                if (_latestCreatedDiamondTx.value?.id == txId) {
                    _latestCreatedDiamondTx.value = null
                }
                notify("Pending Diamond order cancelled")
            }.onFailure { err ->
                notify(err.localizedMessage ?: "Could not cancel order")
            }
        }
    }

    fun adminApproveDiamondTransaction(txId: String, verificationNote: String = "") {
        viewModelScope.launch {
            val res = if (isDemoMode) {
                demoRepository.verifyAndApproveDiamondTransaction(currentUserId, txId, verificationNote)
            } else {
                hubRepository!!.verifyAndApproveDiamondTransaction(txId, verificationNote)
            }
            res.onSuccess { notify("Diamonds verified & credited!") }
                .onFailure { err -> notify(err.localizedMessage ?: "Approval failed") }
        }
    }

    fun adminRejectOrFailDiamondTransaction(txId: String, newStatus: String, reason: String) {
        viewModelScope.launch {
            val res = if (isDemoMode) {
                demoRepository.adminRejectOrFailDiamondTransaction(currentUserId, txId, newStatus, reason)
            } else {
                hubRepository!!.adminRejectOrFailDiamondTransaction(txId, newStatus, reason)
            }
            res.onSuccess { notify("Transaction marked $newStatus") }
                .onFailure { err -> notify(err.localizedMessage ?: "Status update failed") }
        }
    }

    fun adminRefundDiamondTransaction(txId: String, reason: String) {
        viewModelScope.launch {
            val res = if (isDemoMode) {
                demoRepository.adminRefundDiamondTransaction(currentUserId, txId, reason)
            } else {
                hubRepository!!.adminRefundDiamondTransaction(txId, reason)
            }
            res.onSuccess { notify("Diamond refund processed") }
                .onFailure { err -> notify(err.localizedMessage ?: "Refund failed") }
        }
    }

    fun adminDirectDiamondAdjustment(targetUid: String, deltaDiamonds: Long, reason: String) {
        viewModelScope.launch {
            val res = if (isDemoMode) {
                demoRepository.adminDirectDiamondAdjustment(currentUserId, targetUid, deltaDiamonds, reason)
            } else {
                hubRepository!!.adminDirectDiamondAdjustment(targetUid, deltaDiamonds, reason)
            }
            res.onSuccess {
                val verb = if (deltaDiamonds >= 0L) "Credited +$deltaDiamonds" else "Deducted $deltaDiamonds"
                notify("$verb Diamonds")
            }.onFailure { err ->
                notify(err.localizedMessage ?: "Diamond adjustment failed")
            }
        }
    }

    fun adminSaveOfflineSeller(seller: OfflineSeller) {
        viewModelScope.launch {
            val res = if (isDemoMode) {
                demoRepository.adminSaveOfflineSeller(currentUserId, seller)
            } else {
                hubRepository!!.adminSaveOfflineSeller(seller)
            }
            res.onSuccess { saved ->
                notify("Saved offline seller ${saved.fullName}")
            }.onFailure { err ->
                notify(err.localizedMessage ?: "Could not save offline seller")
            }
        }
    }

    fun adminDeleteOfflineSeller(sellerId: String) {
        viewModelScope.launch {
            val res = if (isDemoMode) {
                demoRepository.adminDeleteOfflineSeller(currentUserId, sellerId)
            } else {
                hubRepository!!.adminDeleteOfflineSeller(sellerId)
            }
            res.onSuccess { notify("Offline seller removed") }
                .onFailure { err -> notify(err.localizedMessage ?: "Could not remove seller") }
        }
    }

    fun resolveSellerProfile(seller: OfflineSeller): UserPublicProfile {
        val targetUid = seller.linkedUserId.ifBlank { "seller_uid_${seller.id}" }
        return allProfiles.value.firstOrNull {
            it.userId == targetUid || it.partyId == seller.sellerCode
        } ?: UserPublicProfile(
            id = targetUid,
            userId = targetUid,
            partyId = seller.sellerCode,
            nickname = seller.fullName,
            avatarKey = seller.avatarKey.ifBlank { "fox_gold" },
            avatarUri = seller.avatarUri,
            countryName = seller.countryName,
            countryFlag = seller.countryFlag,
            bio = "Official Party Stay Verified Offline Diamond Seller",
            officialBadge = seller.primaryCategoryBadge(),
            assignedRoles = listOf(PartyRole.SELLER),
            onlineStatus = if (seller.online) "online" else "offline"
        )
    }

    override fun onCleared() {
        super.onCleared()
        audioEngine.release()
        agoraVoiceController?.release()
    }
}
