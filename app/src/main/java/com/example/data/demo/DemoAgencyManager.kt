package com.example.data.demo

import androidx.room.withTransaction
import com.example.auth.AuthConfig
import com.example.data.local.PartyDao
import com.example.data.local.PartyLocalDatabase
import com.example.data.local.toEntity
import com.example.data.local.toModel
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
import com.example.data.model.PartyRole
import com.example.data.model.UserPublicProfile
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import java.util.UUID

/**
 * Room-backed transactional & RBAC-enforced service for all 11 Agency Dashboard pages.
 */
@OptIn(ExperimentalCoroutinesApi::class)
class DemoAgencyManager(
    private val db: PartyLocalDatabase,
    private val dao: PartyDao,
    private val ensureSeededBlock: suspend () -> Unit
) {

    private suspend fun isAdmin(uid: String): Boolean {
        val acc = dao.getAccount(uid)
        val prof = dao.getProfile(uid)
        return PartyRole.hasAdminAccess(
            userId = uid,
            email = acc?.email.orEmpty(),
            legacyRole = acc?.role.orEmpty(),
            assignedRoles = prof?.assignedRoles.orEmpty(),
            motherAdminUid = AuthConfig.DEMO_ADMIN_UID
        )
    }

    private suspend fun verifyOwnerOrAdmin(actorUid: String, agencyId: String): Result<Agency> {
        val agency = dao.getAgency(agencyId)?.toModel()
            ?: return Result.failure(IllegalArgumentException("Agency not found."))
        if (agency.ownerUid != actorUid && !isAdmin(actorUid)) {
            return Result.failure(SecurityException("Only the verified agency owner can perform this action."))
        }
        return Result.success(agency)
    }

    private suspend fun isAuthorizedViewerForAgency(viewerUid: String, agencyId: String): Boolean {
        if (viewerUid.isBlank() || agencyId.isBlank()) return false
        val agency = dao.getAgency(agencyId) ?: return false
        if (agency.ownerUid == viewerUid) return true
        val activeHost = dao.getAgencyHostRecord(agencyId, viewerUid)
        if (activeHost != null && activeHost.active) return true
        return isAdmin(viewerUid)
    }

    suspend fun seedAgencyCollectionsIfEmpty(baseTime: Long) {
        if (dao.getAgencyInvitationCount() == 0) {
            dao.upsertAgencyInvitations(DemoSampleData.initialAgencyInvitations(baseTime).map { it.toEntity() })
        }
        if (dao.getAgencyHostRequestCount() == 0) {
            dao.upsertAgencyHostRequests(DemoSampleData.initialAgencyHostRequests(baseTime).map { it.toEntity() })
        }
        if (dao.getAgencyWithdrawalCount() == 0) {
            dao.upsertAgencyWithdrawals(DemoSampleData.initialAgencyWithdrawals(baseTime).map { it.toEntity() })
        }
        if (dao.getAgencyEarningsCount() == 0) {
            dao.upsertAgencyEarnings(DemoSampleData.initialAgencyEarnings(baseTime).map { it.toEntity() })
        }
        if (dao.getAgencyHostTransferCount() == 0) {
            dao.upsertAgencyTransfers(DemoSampleData.initialAgencyTransfers(baseTime).map { it.toEntity() })
        }
        if (dao.getAgencyNoticeCount() == 0) {
            dao.upsertAgencyNotices(DemoSampleData.initialAgencyNotices(baseTime).map { it.toEntity() })
        }
    }

    fun observeAllHostsForAgency(agencyId: String): Flow<List<AgencyHost>> =
        dao.observeAllAgencyHostsForAgency(agencyId).map { list -> list.map { it.toModel() } }

    fun observeInvitations(agencyId: String): Flow<List<AgencyInvitation>> =
        dao.observeAgencyInvitations(agencyId).map { list -> list.map { it.toModel() } }

    fun observeMyInvitations(targetUid: String): Flow<List<AgencyInvitation>> =
        dao.observeInvitationsForTarget(targetUid).map { list -> list.map { it.toModel() } }

    fun observeHostRequests(agencyId: String): Flow<List<AgencyHostRequest>> =
        dao.observeAgencyHostRequests(agencyId).map { list -> list.map { it.toModel() } }

    fun observeWithdrawals(agencyId: String): Flow<List<AgencyWithdrawalRequest>> =
        dao.observeAgencyWithdrawals(agencyId).map { list -> list.map { it.toModel() } }

    fun observeAllWithdrawalsAdmin(): Flow<List<AgencyWithdrawalRequest>> =
        dao.observeAllAgencyWithdrawals().map { list -> list.map { it.toModel() } }

    fun observeEarnings(agencyId: String): Flow<List<AgencyEarningsRecord>> =
        dao.observeAgencyEarnings(agencyId).map { list -> list.map { it.toModel() } }

    fun observeTransfers(agencyId: String): Flow<List<AgencyHostTransfer>> =
        dao.observeAgencyTransfers(agencyId).map { list -> list.map { it.toModel() } }

    fun observeAllTransfersAdmin(): Flow<List<AgencyHostTransfer>> =
        dao.observeAllAgencyTransfers().map { list -> list.map { it.toModel() } }

    fun observeRemovals(agencyId: String): Flow<List<AgencyHostRemoval>> =
        dao.observeAgencyRemovals(agencyId).map { list -> list.map { it.toModel() } }

    /**
     * Strict Notice Board isolation:
     * Only the verified owner, an active host belonging to [agencyId], or Admin can observe notices for [agencyId].
     */
    fun observeIsolatedNotices(viewerUid: String, agencyId: String): Flow<List<AgencyNotice>> {
        if (viewerUid.isBlank() || agencyId.isBlank()) return flowOf(emptyList())
        return dao.observeAgencyNotices(agencyId).flatMapLatest { entities ->
            val allowed = isAuthorizedViewerForAgency(viewerUid, agencyId)
            if (!allowed) flowOf(emptyList())
            else flowOf(entities.filter { it.agencyId == agencyId }.map { it.toModel() })
        }
    }

    suspend fun findHostCandidateByPartyId(partyId: String): Pair<UserPublicProfile?, String?> {
        ensureSeededBlock()
        val clean = partyId.trim()
        if (clean.isBlank()) return null to "Enter a valid Host Party ID."
        return withContext(Dispatchers.IO) {
            val profile = dao.findProfileByExactPartyId(clean)?.toModel()
                ?: return@withContext null to "No user found with Party ID $clean."
            val config = dao.getAppConfig()?.toModel() ?: AppConfig()
            val minLvl = config.agencyHostEligibilityMinLevel.coerceAtLeast(1)
            val minWealth = config.agencyHostEligibilityMinWealthLevel.coerceAtLeast(1)
            val eligibleMsg = when {
                profile.charmLevel < minLvl ->
                    "Host requires Charm Level $minLvl+ (currently Lv.${profile.charmLevel})."
                profile.wealthLevel < minWealth ->
                    "Host requires Wealth Level $minWealth+ (currently Lv.${profile.wealthLevel})."
                dao.getActiveAgencyMembershipForUser(profile.userId) != null ->
                    "User already belongs to an active agency."
                else -> null
            }
            profile to eligibleMsg
        }
    }

    suspend fun updateAgencyProfile(
        actorUid: String,
        agencyId: String,
        newName: String,
        avatarKey: String,
        avatarUri: String,
        ownerContact: String
    ): Result<Agency> {
        ensureSeededBlock()
        val cleanName = newName.trim().take(40)
        if (cleanName.length < 2) {
            return Result.failure(IllegalArgumentException("Agency name must be at least 2 characters."))
        }
        return withContext(Dispatchers.IO) {
            val agency = verifyOwnerOrAdmin(actorUid, agencyId).getOrElse { return@withContext Result.failure(it) }
            val updated = agency.copy(
                name = cleanName,
                avatarKey = avatarKey.ifBlank { agency.avatarKey },
                avatarUri = avatarUri.trim(),
                ownerContact = ownerContact.trim().take(80)
            )
            db.withTransaction {
                dao.upsertAgency(updated.toEntity())
                dao.getProfile(agency.ownerUid)?.let { ownerProf ->
                    dao.upsertProfile(ownerProf.copy(agencyId = agency.id, agencyName = cleanName))
                }
            }
            Result.success(updated)
        }
    }

    suspend fun sendHostInvitation(
        actorUid: String,
        agencyId: String,
        targetPartyId: String,
        note: String
    ): Result<AgencyInvitation> {
        ensureSeededBlock()
        return withContext(Dispatchers.IO) {
            val agency = verifyOwnerOrAdmin(actorUid, agencyId).getOrElse { return@withContext Result.failure(it) }
            val target = dao.findProfileByExactPartyId(targetPartyId.trim())?.toModel()
                ?: return@withContext Result.failure(IllegalArgumentException("Host Party ID not found."))
            if (target.userId == agency.ownerUid) {
                return@withContext Result.failure(IllegalArgumentException("You already own this agency."))
            }
            val existingMembership = dao.getActiveAgencyMembershipForUser(target.userId)
            if (existingMembership != null) {
                return@withContext Result.failure(IllegalStateException("${target.nickname} is already active in an agency."))
            }
            val dupPending = dao.findPendingInvitation(agencyId, target.userId)
            if (dupPending != null) {
                return@withContext Result.failure(IllegalStateException("A pending invitation already exists for ${target.nickname}."))
            }
            val now = System.currentTimeMillis()
            val invite = AgencyInvitation(
                id = "inv_${UUID.randomUUID().toString().take(10)}",
                agencyId = agency.id,
                agencyName = agency.name,
                agencyCode = agency.agencyCode,
                invitedByUid = actorUid,
                targetUid = target.userId,
                targetPartyId = target.partyId,
                targetName = target.nickname,
                targetAvatarKey = target.avatarKey,
                note = note.trim().take(180),
                status = "pending",
                createdAtMillis = now,
                updatedAtMillis = now
            )
            dao.upsertAgencyInvitation(invite.toEntity())
            Result.success(invite)
        }
    }

    suspend fun respondToInvitation(
        actorUid: String,
        inviteId: String,
        accept: Boolean
    ): Result<Unit> {
        ensureSeededBlock()
        return withContext(Dispatchers.IO) {
            db.withTransaction {
                val invite = dao.getAgencyInvitation(inviteId)?.toModel()
                    ?: return@withTransaction Result.failure(IllegalArgumentException("Invitation not found."))
                if (invite.targetUid != actorUid && !isAdmin(actorUid)) {
                    return@withTransaction Result.failure(SecurityException("Only the invited user can respond."))
                }
                if (invite.status != "pending") {
                    return@withTransaction Result.failure(IllegalStateException("Invitation was already ${invite.status}."))
                }
                val now = System.currentTimeMillis()
                if (!accept) {
                    dao.upsertAgencyInvitation(invite.copy(status = "rejected", updatedAtMillis = now).toEntity())
                    return@withTransaction Result.success(Unit)
                }
                val activeElsewhere = dao.getActiveAgencyMembershipForUser(invite.targetUid)
                if (activeElsewhere != null && activeElsewhere.agencyId != invite.agencyId) {
                    return@withTransaction Result.failure(IllegalStateException("You are already an active host in another agency."))
                }
                val agency = dao.getAgency(invite.agencyId)?.toModel()
                    ?: return@withTransaction Result.failure(IllegalArgumentException("Agency no longer exists."))
                val targetProf = dao.getProfile(invite.targetUid)?.toModel()
                    ?: return@withTransaction Result.failure(IllegalArgumentException("Host profile missing."))
                assignHostInternal(agency, targetProf)
                dao.upsertAgencyInvitation(invite.copy(status = "accepted", updatedAtMillis = now).toEntity())
                Result.success(Unit)
            }
        }
    }

    suspend fun addHostDirectly(
        actorUid: String,
        agencyId: String,
        targetPartyId: String
    ): Result<AgencyHost> {
        ensureSeededBlock()
        return withContext(Dispatchers.IO) {
            db.withTransaction {
                val agency = verifyOwnerOrAdmin(actorUid, agencyId).getOrElse { return@withTransaction Result.failure(it) }
                val target = dao.findProfileByExactPartyId(targetPartyId.trim())?.toModel()
                    ?: return@withTransaction Result.failure(IllegalArgumentException("Host Party ID not found."))
                val config = dao.getAppConfig()?.toModel() ?: AppConfig()
                if (target.charmLevel < config.agencyHostEligibilityMinLevel) {
                    return@withTransaction Result.failure(
                        IllegalStateException("User needs Charm Level ${config.agencyHostEligibilityMinLevel}+ to become a host.")
                    )
                }
                val activeMembership = dao.getActiveAgencyMembershipForUser(target.userId)
                if (activeMembership != null) {
                    val msg = if (activeMembership.agencyId == agencyId) {
                        "${target.nickname} is already active in this agency."
                    } else {
                        "${target.nickname} already belongs to another active agency."
                    }
                    return@withTransaction Result.failure(IllegalStateException(msg))
                }
                val host = assignHostInternal(agency, target)
                Result.success(host)
            }
        }
    }

    suspend fun submitHostJoinRequest(
        applicantUid: String,
        agencyId: String,
        message: String
    ): Result<AgencyHostRequest> {
        ensureSeededBlock()
        return withContext(Dispatchers.IO) {
            val agency = dao.getAgency(agencyId)?.toModel()
                ?: return@withContext Result.failure(IllegalArgumentException("Agency not found."))
            val profile = dao.getProfile(applicantUid)?.toModel()
                ?: return@withContext Result.failure(IllegalArgumentException("Profile not found."))
            if (dao.getActiveAgencyMembershipForUser(applicantUid) != null) {
                return@withContext Result.failure(IllegalStateException("You are already an active host in an agency."))
            }
            if (dao.findPendingHostRequest(agencyId, applicantUid) != null) {
                return@withContext Result.failure(IllegalStateException("You already have a pending request with ${agency.name}."))
            }
            val now = System.currentTimeMillis()
            val req = AgencyHostRequest(
                id = "hreq_${UUID.randomUUID().toString().take(10)}",
                agencyId = agency.id,
                agencyName = agency.name,
                applicantUid = applicantUid,
                applicantName = profile.nickname,
                applicantPartyId = profile.partyId,
                applicantAvatarKey = profile.avatarKey,
                applicantLevel = profile.charmLevel.coerceAtLeast(1),
                message = message.trim().take(200),
                status = "pending",
                createdAtMillis = now,
                updatedAtMillis = now
            )
            dao.upsertAgencyHostRequest(req.toEntity())
            Result.success(req)
        }
    }

    suspend fun reviewHostRequest(
        actorUid: String,
        requestId: String,
        approve: Boolean
    ): Result<Unit> {
        ensureSeededBlock()
        return withContext(Dispatchers.IO) {
            db.withTransaction {
                val req = dao.getAgencyHostRequest(requestId)?.toModel()
                    ?: return@withTransaction Result.failure(IllegalArgumentException("Host request not found."))
                val agency = verifyOwnerOrAdmin(actorUid, req.agencyId).getOrElse { return@withTransaction Result.failure(it) }
                if (req.status != "pending") {
                    return@withTransaction Result.failure(IllegalStateException("Request already ${req.status}."))
                }
                val now = System.currentTimeMillis()
                if (!approve) {
                    dao.upsertAgencyHostRequest(req.copy(status = "rejected", reviewedByUid = actorUid, updatedAtMillis = now).toEntity())
                    return@withTransaction Result.success(Unit)
                }
                val existingMembership = dao.getActiveAgencyMembershipForUser(req.applicantUid)
                if (existingMembership != null && existingMembership.agencyId != req.agencyId) {
                    return@withTransaction Result.failure(IllegalStateException("Applicant joined another agency."))
                }
                val applicantProf = dao.getProfile(req.applicantUid)?.toModel()
                    ?: return@withTransaction Result.failure(IllegalArgumentException("Applicant profile not found."))
                assignHostInternal(agency, applicantProf)
                dao.upsertAgencyHostRequest(req.copy(status = "approved", reviewedByUid = actorUid, updatedAtMillis = now).toEntity())
                Result.success(Unit)
            }
        }
    }

    private suspend fun assignHostInternal(agency: Agency, target: UserPublicProfile): AgencyHost {
        val existingRecord = dao.getAgencyHostRecord(agency.id, target.userId)?.toModel()
        val host = if (existingRecord != null) {
            existingRecord.copy(
                displayName = target.nickname,
                partyId = target.partyId,
                avatarKey = target.avatarKey,
                avatarUri = target.avatarUri,
                hostLevel = maxOf(existingRecord.hostLevel, target.charmLevel.coerceAtLeast(1)),
                status = "active",
                active = true,
                removedAtMillis = 0L
            )
        } else {
            AgencyHost(
                id = target.userId,
                agencyId = agency.id,
                userId = target.userId,
                displayName = target.nickname,
                partyId = target.partyId,
                avatarKey = target.avatarKey,
                avatarUri = target.avatarUri,
                hostLevel = target.charmLevel.coerceAtLeast(1),
                earnedCoins = 0L,
                liveHours = 0,
                monthlyTargetCoins = 20_000L,
                online = target.onlineStatus == "online",
                status = "active",
                active = true
            )
        }
        dao.upsertAgencyHost(host.toEntity())
        val wasAlreadyActive = existingRecord?.active == true
        if (!wasAlreadyActive) {
            dao.upsertAgency(agency.copy(hostCount = agency.hostCount + 1).toEntity())
        }
        val updatedRoles = (target.assignedRoles + PartyRole.HOST).distinct()
        dao.upsertProfile(
            target.copy(
                agencyId = agency.id,
                agencyName = agency.name,
                assignedRoles = PartyRole.sanitize(updatedRoles)
            ).toEntity()
        )
        return host
    }

    fun computeCommissionRecords(
        hosts: List<AgencyHost>,
        appConfig: AppConfig
    ): List<AgencyCommissionRecord> {
        return hosts.map { host ->
            val target = host.monthlyTargetCoins.coerceAtLeast(1L)
            val completion = ((host.earnedCoins * 100L) / target).toInt().coerceIn(0, 999)
            val pct = appConfig.resolveCommissionPct(host.earnedCoins)
            val hostUsdCents = appConfig.resolveHostUsdCents(host.earnedCoins)
            val agencyUsdCents = (hostUsdCents * pct.toLong()) / 100L
            AgencyCommissionRecord(
                hostUserId = host.userId,
                hostPartyId = host.partyId,
                hostName = host.displayName,
                avatarKey = host.avatarKey,
                earnedCoins = host.earnedCoins,
                monthlyTargetCoins = host.monthlyTargetCoins,
                completionPct = completion,
                applicableCommissionPct = pct,
                hostSalaryUsdCents = hostUsdCents,
                agencyCommissionUsdCents = agencyUsdCents,
                status = if (host.active) host.status else "inactive"
            )
        }
    }

    suspend fun reviewHostWithdrawal(
        actorUid: String,
        withdrawalId: String,
        approve: Boolean
    ): Result<Unit> {
        ensureSeededBlock()
        return withContext(Dispatchers.IO) {
            db.withTransaction {
                val req = dao.getAgencyWithdrawal(withdrawalId)?.toModel()
                    ?: return@withTransaction Result.failure(IllegalArgumentException("Withdrawal request not found."))
                verifyOwnerOrAdmin(actorUid, req.agencyId).getOrElse { return@withTransaction Result.failure(it) }
                if (req.requestScope != "host_payout" && !isAdmin(actorUid)) {
                    return@withTransaction Result.failure(SecurityException("Only Admin can review agency owner withdrawals."))
                }
                if (req.status != "pending") {
                    return@withTransaction Result.failure(IllegalStateException("Withdrawal already ${req.status}."))
                }
                val nextStatus = if (approve) "approved" else "rejected"
                dao.upsertAgencyWithdrawal(
                    req.copy(
                        status = nextStatus,
                        reviewedByUid = actorUid,
                        updatedAtMillis = System.currentTimeMillis()
                    ).toEntity()
                )
                Result.success(Unit)
            }
        }
    }

    suspend fun submitAgencyOwnerWithdrawal(
        actorUid: String,
        agencyId: String,
        amountUsdCents: Long,
        payoutMethod: String,
        payoutDestination: String,
        note: String
    ): Result<AgencyWithdrawalRequest> {
        ensureSeededBlock()
        if (amountUsdCents <= 0L) {
            return Result.failure(IllegalArgumentException("Withdrawal amount must be positive."))
        }
        val cleanDest = payoutDestination.trim()
        if (cleanDest.length < 4) {
            return Result.failure(IllegalArgumentException("Enter a valid payout destination or account."))
        }
        return withContext(Dispatchers.IO) {
            db.withTransaction {
                val agency = verifyOwnerOrAdmin(actorUid, agencyId).getOrElse { return@withTransaction Result.failure(it) }
                val config = dao.getAppConfig()?.toModel() ?: AppConfig()
                val minCents = config.agencyMinWithdrawalUsdCents.coerceAtLeast(100L)
                if (amountUsdCents < minCents) {
                    return@withTransaction Result.failure(
                        IllegalArgumentException("Minimum withdrawal is $${String.format("%.2f", minCents / 100.0)}.")
                    )
                }
                if (amountUsdCents > agency.availableBalanceUsdCents) {
                    return@withTransaction Result.failure(
                        IllegalStateException("Requested amount exceeds available agency balance.")
                    )
                }
                val existingPending = dao.findPendingAgencyWithdrawal(agencyId, actorUid, "agency_owner_usd")
                if (existingPending != null) {
                    return@withTransaction Result.failure(
                        IllegalStateException("You already have a pending USD withdrawal request.")
                    )
                }
                val actorProf = dao.getProfile(actorUid)
                val now = System.currentTimeMillis()
                val req = AgencyWithdrawalRequest(
                    id = "awd_${UUID.randomUUID().toString().take(10)}",
                    agencyId = agency.id,
                    agencyName = agency.name,
                    requesterUid = actorUid,
                    requesterName = actorProf?.nickname ?: agency.ownerName,
                    requesterPartyId = actorProf?.partyId ?: agency.agencyCode,
                    requestScope = "agency_owner_usd",
                    amountUsdCents = amountUsdCents,
                    payoutMethod = payoutMethod.trim().ifBlank { "USDT" },
                    payoutDestination = cleanDest.take(120),
                    note = note.trim().take(200),
                    status = "pending",
                    createdAtMillis = now,
                    updatedAtMillis = now
                )
                dao.upsertAgencyWithdrawal(req.toEntity())
                Result.success(req)
            }
        }
    }

    suspend fun adminReviewAgencyOwnerWithdrawal(
        actorUid: String,
        withdrawalId: String,
        approve: Boolean
    ): Result<Unit> {
        ensureSeededBlock()
        return withContext(Dispatchers.IO) {
            if (!isAdmin(actorUid)) {
                return@withContext Result.failure(SecurityException("Only Admin can approve agency USD settlements."))
            }
            db.withTransaction {
                val req = dao.getAgencyWithdrawal(withdrawalId)?.toModel()
                    ?: return@withTransaction Result.failure(IllegalArgumentException("Withdrawal not found."))
                if (req.status != "pending") {
                    return@withTransaction Result.failure(IllegalStateException("Withdrawal already ${req.status}."))
                }
                if (approve && req.requestScope == "agency_owner_usd") {
                    val agency = dao.getAgency(req.agencyId)?.toModel()
                        ?: return@withTransaction Result.failure(IllegalArgumentException("Agency not found."))
                    if (agency.availableBalanceUsdCents < req.amountUsdCents) {
                        return@withTransaction Result.failure(IllegalStateException("Insufficient agency balance."))
                    }
                    dao.upsertAgency(
                        agency.copy(
                            availableBalanceUsdCents = agency.availableBalanceUsdCents - req.amountUsdCents
                        ).toEntity()
                    )
                }
                dao.upsertAgencyWithdrawal(
                    req.copy(
                        status = if (approve) "approved" else "rejected",
                        reviewedByUid = actorUid,
                        updatedAtMillis = System.currentTimeMillis()
                    ).toEntity()
                )
                Result.success(Unit)
            }
        }
    }

    suspend fun requestHostTransfer(
        actorUid: String,
        fromAgencyId: String,
        hostPartyId: String,
        destinationAgencyCodeOrId: String,
        reason: String
    ): Result<AgencyHostTransfer> {
        ensureSeededBlock()
        return withContext(Dispatchers.IO) {
            db.withTransaction {
                val fromAgency = verifyOwnerOrAdmin(actorUid, fromAgencyId).getOrElse { return@withTransaction Result.failure(it) }
                val cleanHostPartyId = hostPartyId.trim()
                val targetProf = dao.findProfileByExactPartyId(cleanHostPartyId)?.toModel()
                    ?: return@withTransaction Result.failure(IllegalArgumentException("Host Party ID $cleanHostPartyId not found."))
                val hostRecord = dao.getAgencyHostRecord(fromAgencyId, targetProf.userId)?.toModel()
                if (hostRecord == null || !hostRecord.active) {
                    return@withTransaction Result.failure(IllegalStateException("${targetProf.nickname} is not an active host in ${fromAgency.name}."))
                }
                if (targetProf.userId == fromAgency.ownerUid) {
                    return@withTransaction Result.failure(IllegalStateException("Agency owner cannot transfer themselves out."))
                }
                val cleanDest = destinationAgencyCodeOrId.trim()
                val destAgency = (dao.getAgencyByCode(cleanDest) ?: dao.getAgency(cleanDest))?.toModel()
                    ?: return@withTransaction Result.failure(IllegalArgumentException("Destination agency '$cleanDest' not found."))
                if (destAgency.id == fromAgency.id) {
                    return@withTransaction Result.failure(IllegalArgumentException("Destination agency must differ from the current agency."))
                }
                if (dao.findPendingTransferForHost(targetProf.userId) != null) {
                    return@withTransaction Result.failure(IllegalStateException("A pending transfer already exists for ${targetProf.nickname}."))
                }
                val now = System.currentTimeMillis()
                val transfer = AgencyHostTransfer(
                    id = "xfr_${UUID.randomUUID().toString().take(10)}",
                    hostUid = targetProf.userId,
                    hostName = targetProf.nickname,
                    hostPartyId = targetProf.partyId,
                    fromAgencyId = fromAgency.id,
                    fromAgencyName = fromAgency.name,
                    toAgencyId = destAgency.id,
                    toAgencyName = destAgency.name,
                    toAgencyCode = destAgency.agencyCode,
                    requestedByUid = actorUid,
                    reason = reason.trim().take(200),
                    status = "pending",
                    createdAtMillis = now,
                    updatedAtMillis = now
                )
                dao.upsertAgencyTransfer(transfer.toEntity())
                Result.success(transfer)
            }
        }
    }

    suspend fun reviewHostTransfer(
        actorUid: String,
        transferId: String,
        approve: Boolean
    ): Result<Unit> {
        ensureSeededBlock()
        return withContext(Dispatchers.IO) {
            if (!isAdmin(actorUid)) {
                return@withContext Result.failure(SecurityException("Only Admin can approve or reject host transfers."))
            }
            db.withTransaction {
                val transfer = dao.getAgencyTransfer(transferId)?.toModel()
                    ?: return@withTransaction Result.failure(IllegalArgumentException("Transfer request not found."))
                if (transfer.status != "pending") {
                    return@withTransaction Result.failure(IllegalStateException("Transfer already ${transfer.status}."))
                }
                val now = System.currentTimeMillis()
                if (!approve) {
                    dao.upsertAgencyTransfer(
                        transfer.copy(status = "rejected", reviewedByUid = actorUid, updatedAtMillis = now).toEntity()
                    )
                    return@withTransaction Result.success(Unit)
                }
                val fromAgency = dao.getAgency(transfer.fromAgencyId)?.toModel()
                    ?: return@withTransaction Result.failure(IllegalArgumentException("Source agency missing."))
                val toAgency = dao.getAgency(transfer.toAgencyId)?.toModel()
                    ?: return@withTransaction Result.failure(IllegalArgumentException("Destination agency missing."))
                val oldHost = dao.getAgencyHostRecord(fromAgency.id, transfer.hostUid)?.toModel()
                if (oldHost != null && oldHost.active) {
                    dao.upsertAgencyHost(
                        oldHost.copy(active = false, status = "transferred", removedAtMillis = now).toEntity()
                    )
                    dao.upsertAgency(fromAgency.copy(hostCount = (fromAgency.hostCount - 1).coerceAtLeast(0)).toEntity())
                }
                val targetProf = dao.getProfile(transfer.hostUid)?.toModel()
                if (targetProf != null) {
                    val migrated = assignHostInternal(toAgency, targetProf)
                    if (oldHost != null) {
                        dao.upsertAgencyHost(
                            migrated.copy(
                                hostLevel = oldHost.hostLevel,
                                earnedCoins = oldHost.earnedCoins,
                                liveHours = oldHost.liveHours,
                                monthlyTargetCoins = oldHost.monthlyTargetCoins
                            ).toEntity()
                        )
                    }
                }
                dao.upsertAgencyTransfer(
                    transfer.copy(status = "approved", reviewedByUid = actorUid, updatedAtMillis = now).toEntity()
                )
                Result.success(Unit)
            }
        }
    }

    suspend fun removeHostFromAgency(
        actorUid: String,
        agencyId: String,
        hostUid: String,
        reason: String
    ): Result<AgencyHostRemoval> {
        ensureSeededBlock()
        return withContext(Dispatchers.IO) {
            db.withTransaction {
                val agency = verifyOwnerOrAdmin(actorUid, agencyId).getOrElse { return@withTransaction Result.failure(it) }
                if (hostUid == agency.ownerUid) {
                    return@withTransaction Result.failure(IllegalStateException("Agency owner cannot be removed from their own agency."))
                }
                val host = dao.getAgencyHostRecord(agencyId, hostUid)?.toModel()
                    ?: return@withTransaction Result.failure(IllegalArgumentException("Host record not found."))
                if (!host.active) {
                    return@withTransaction Result.failure(IllegalStateException("${host.displayName} is already inactive/removed."))
                }
                val now = System.currentTimeMillis()
                dao.upsertAgencyHost(
                    host.copy(active = false, status = "removed", removedAtMillis = now).toEntity()
                )
                dao.upsertAgency(
                    agency.copy(hostCount = (agency.hostCount - 1).coerceAtLeast(0)).toEntity()
                )
                dao.getProfile(hostUid)?.let { prof ->
                    val cleanedRoles = prof.assignedRoles.filterNot { it == PartyRole.HOST }
                    dao.upsertProfile(
                        prof.copy(
                            agencyId = if (prof.agencyId == agencyId) "" else prof.agencyId,
                            agencyName = if (prof.agencyId == agencyId) "" else prof.agencyName,
                            assignedRoles = cleanedRoles
                        )
                    )
                }
                // Preserve historical financial & commission records while logging an immutable removal audit record.
                val removal = AgencyHostRemoval(
                    id = "rem_${UUID.randomUUID().toString().take(10)}",
                    agencyId = agency.id,
                    hostUid = host.userId,
                    hostName = host.displayName,
                    hostPartyId = host.partyId,
                    removedByUid = actorUid,
                    reason = reason.trim().ifBlank { "Roster update" }.take(200),
                    preservedEarningsCoins = host.earnedCoins,
                    createdAtMillis = now
                )
                dao.insertAgencyRemoval(removal.toEntity())
                Result.success(removal)
            }
        }
    }

    suspend fun publishNotice(
        actorUid: String,
        agencyId: String,
        title: String,
        content: String,
        pinned: Boolean
    ): Result<AgencyNotice> {
        ensureSeededBlock()
        val cleanTitle = title.trim().take(100)
        val cleanContent = content.trim().take(1000)
        if (cleanTitle.isBlank() || cleanContent.isBlank()) {
            return Result.failure(IllegalArgumentException("Notice title and message are required."))
        }
        return withContext(Dispatchers.IO) {
            val agency = verifyOwnerOrAdmin(actorUid, agencyId).getOrElse { return@withContext Result.failure(it) }
            val authorProf = dao.getProfile(actorUid)
            val now = System.currentTimeMillis()
            val notice = AgencyNotice(
                id = "not_${UUID.randomUUID().toString().take(10)}",
                agencyId = agency.id,
                authorUid = actorUid,
                authorName = authorProf?.nickname ?: agency.ownerName,
                title = cleanTitle,
                content = cleanContent,
                pinned = pinned,
                createdAtMillis = now,
                updatedAtMillis = now
            )
            dao.upsertAgencyNotice(notice.toEntity())
            Result.success(notice)
        }
    }

    suspend fun updateNotice(
        actorUid: String,
        agencyId: String,
        noticeId: String,
        title: String,
        content: String,
        pinned: Boolean
    ): Result<AgencyNotice> {
        ensureSeededBlock()
        val cleanTitle = title.trim().take(100)
        val cleanContent = content.trim().take(1000)
        if (cleanTitle.isBlank() || cleanContent.isBlank()) {
            return Result.failure(IllegalArgumentException("Notice title and message cannot be empty."))
        }
        return withContext(Dispatchers.IO) {
            verifyOwnerOrAdmin(actorUid, agencyId).getOrElse { return@withContext Result.failure(it) }
            val existing = dao.getAgencyNotice(agencyId, noticeId)?.toModel()
                ?: return@withContext Result.failure(IllegalArgumentException("Notice not found in your agency."))
            if (existing.agencyId != agencyId) {
                return@withContext Result.failure(SecurityException("Cross-agency notice modification blocked."))
            }
            val updated = existing.copy(
                title = cleanTitle,
                content = cleanContent,
                pinned = pinned,
                updatedAtMillis = System.currentTimeMillis()
            )
            dao.upsertAgencyNotice(updated.toEntity())
            Result.success(updated)
        }
    }

    suspend fun deleteNotice(
        actorUid: String,
        agencyId: String,
        noticeId: String
    ): Result<Unit> {
        ensureSeededBlock()
        return withContext(Dispatchers.IO) {
            verifyOwnerOrAdmin(actorUid, agencyId).getOrElse { return@withContext Result.failure(it) }
            val existing = dao.getAgencyNotice(agencyId, noticeId)
                ?: return@withContext Result.failure(IllegalArgumentException("Notice not found in your agency."))
            if (existing.agencyId != agencyId) {
                return@withContext Result.failure(SecurityException("Cross-agency notice deletion blocked."))
            }
            dao.deleteAgencyNotice(agencyId, noticeId)
            Result.success(Unit)
        }
    }
}
