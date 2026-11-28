package com.example.csc490seniorproject.screens

import android.annotation.SuppressLint
import androidx.activity.ComponentActivity
import androidx.compose.material.icons.filled.MoreVert
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Send
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import androidx.compose.material3.MaterialTheme
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextAlign
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import com.example.csc490seniorproject.R
import com.example.csc490seniorproject.data.CollaborationRepository
import com.example.csc490seniorproject.data.SongRepository
import com.example.csc490seniorproject.objects.Song
import com.example.csc490seniorproject.viewmodels.CollaborationViewModel
import com.google.firebase.storage.FirebaseStorage
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await

@SuppressLint("ContextCastToActivity")
@Composable
fun ChatBox(modifier: Modifier, navController: NavController) {
    val db = remember { FirebaseFirestore.getInstance() }
    val auth = remember { FirebaseAuth.getInstance() }
    val chatPurple = Color(0xFF6938EF)
    val scope = rememberCoroutineScope()
    val collabVm: CollaborationViewModel = viewModel(LocalContext.current as ComponentActivity)

    data class MessengerPerson(
        val uid: String,
        val username: String,
        val profilePictureUrl: String = ""
    )

    data class MessengerMessage(
        val id: String,
        val senderId: String,
        val recipientId: String,
        val text: String,
        val time: Long,
        val type: String = "TEXT",
        val beatmapId: String? = null,
        val songId: String? = null,
        val beatmapTitle: String? = null,
        val status: String? = null,
        val sessionId: String? = null,
        val songName: String? = null
    )

    var currentUid by remember {
        mutableStateOf(auth.currentUser?.uid)
    }

    DisposableEffect(auth) {
        val listener = FirebaseAuth.AuthStateListener {
            currentUid = it.currentUser?.uid
        }

        auth.addAuthStateListener(listener)

        onDispose {
            auth.removeAuthStateListener(listener)
        }
    }

    val uid = currentUid

    if (uid == null) {
        Text(
            text = "Please log in to view your chats.",
            modifier = modifier.padding(16.dp)
        )
        return
    }

    key(uid) {
        val messages = remember {
            mutableStateListOf<MessengerMessage>()
        }
        val people = remember {
            mutableStateMapOf<String, MessengerPerson>()
        }
        val friendIds = remember {
            mutableStateListOf<String>()
        }
        val deletedThrough = remember {
            mutableStateMapOf<String, Long>()
        }
        val blockedByMe = remember {
            mutableStateListOf<String>()
        }
        val blockedMeMap = remember {
            mutableStateMapOf<String, Boolean>()
        }

        var selectedUid by rememberSaveable {
            mutableStateOf<String?>(null)
        }
        var selectedName by rememberSaveable {
            mutableStateOf("")
        }
        var search by rememberSaveable {
            mutableStateOf("")
        }
        var draft by rememberSaveable(selectedUid) {
            mutableStateOf("")
        }
        var searchFocused by remember {
            mutableStateOf(false)
        }

        var loading by remember {
            mutableStateOf(true)
        }
        var deletionsLoaded by remember {
            mutableStateOf(false)
        }
        var sending by remember {
            mutableStateOf(false)
        }
        var error by remember {
            mutableStateOf("")
        }
        var settingsError by remember {
            mutableStateOf<String?>(null)
        }

        var conversationToDelete by remember {
            mutableStateOf<String?>(null)
        }
        var deleting by remember {
            mutableStateOf(false)
        }
        var deleteError by remember {
            mutableStateOf<String?>(null)
        }

        var showInviteTypeDialog by remember {
            mutableStateOf(false)
        }

        var showBeatmapPicker by remember {
            mutableStateOf(false)
        }

        var availableBeatmaps by remember {
            mutableStateOf<List<com.example.csc490seniorproject.objects.Beatmap>>(
                emptyList()
            )
        }

        var loadingBeatmaps by remember {
            mutableStateOf(false)
        }

        var sendingInvite by remember {
            mutableStateOf(false)
        }

        var showSongPicker by remember { mutableStateOf(false) }

        var availableSongs by remember { mutableStateOf<List<Song>>(emptyList()) }

        var loadingSongs by remember { mutableStateOf(false) }

        val handledInvitations = remember {
            mutableSetOf<String>()
        }

        val listState = rememberLazyListState()

        fun loadPersonProfile(
            peerId: String,
            isActive: () -> Boolean
        ) {
            db.collection("users")
                .document(peerId)
                .get()
                .addOnSuccessListener { document ->
                    if (!isActive()) return@addOnSuccessListener

                    val username = document.getString("username")
                        ?.takeIf { it.isNotBlank() }
                        ?: "Unknown user"

                    FirebaseStorage.getInstance(
                        "gs://senior-project-13e67.firebasestorage.app"
                    )
                        .reference
                        .child("profilePictures/$peerId.jpg")
                        .downloadUrl
                        .addOnSuccessListener { uri ->
                            if (isActive()) {
                                people[peerId] = MessengerPerson(
                                    uid = peerId,
                                    username = username,
                                    profilePictureUrl = uri.toString()
                                )
                            }
                        }
                        .addOnFailureListener {
                            if (isActive()) {
                                people[peerId] = MessengerPerson(
                                    uid = peerId,
                                    username = username
                                )
                            }
                        }
                }
                .addOnFailureListener {
                    if (isActive()) {
                        people[peerId] = MessengerPerson(
                            uid = peerId,
                            username = "Unknown user"
                        )
                    }
                }
        }

        fun navigateToMultiplayerGame(
            songId: String,
            roomId: String
        ) {
            selectedUid = null

            navController.navigate(
                "GameScreen/$songId?roomId=$roomId"
            ) {
                launchSingleTop = true
            }
        }

        fun loadInviteBeatmaps() {
            loadingBeatmaps = true

            db.collection("beatmaps")
                .whereEqualTo("ownerId", uid)
                .get()
                .addOnSuccessListener { snapshot ->
                    availableBeatmaps = snapshot.documents.mapNotNull {
                        it.toObject(
                            com.example.csc490seniorproject.objects.Beatmap::class.java
                        )
                    }.filter {
                        it.id.isNotBlank() && it.songId.isNotBlank()
                    }

                    loadingBeatmaps = false
                    showBeatmapPicker = true
                }
                .addOnFailureListener {
                    loadingBeatmaps = false
                    error = it.localizedMessage ?: "Couldn't load beatmaps."
                }
        }

        fun loadInviteSongs() {
            if (loadingSongs) return
            loadingSongs = true

            scope.launch {
                try {
                    availableSongs = SongRepository.mySongs(uid)
                    showSongPicker = true
                } catch (e: Exception) {
                    error = e.localizedMessage ?: "Couldn't load your songs."
                } finally {
                    loadingSongs = false
                }
            }
        }

        fun startCoopInvite(song: Song) {
            val recipient = selectedUid

            if (recipient == null || auth.currentUser?.uid != uid) {
                error = "Please reopen the conversation."
                return
            }
            if (sendingInvite) return

            sendingInvite = true
            error = ""

            scope.launch {
                var createdSessionId: String? = null
                try {
                    val sessionId = CollaborationRepository.createSession(song)
                    createdSessionId = sessionId

                    db.collection("chatMessages")
                        .add(
                            hashMapOf(
                                "senderId" to uid,
                                "recipientId" to recipient,
                                "participants" to listOf(uid, recipient),
                                "text" to "Collab!",
                                "type" to "COOP_INVITE",
                                "sessionId" to sessionId,
                                "songId" to song.id,
                                "songName" to song.name,
                                "status" to "PENDING",
                                "createdAt" to FieldValue.serverTimestamp()
                            )
                        )
                        .await()

                    collabVm.startObserving(sessionId)
                    showSongPicker = false
                    selectedUid = null

                    navController.navigate("EditorScreen/${song.id}") {
                        launchSingleTop = true
                    }
                } catch (e: Exception) {
                    // Don't leave an orphan session behind if the invite didn't go out.
                    createdSessionId?.let {
                        runCatching { CollaborationRepository.leaveSession(it) }
                    }
                    error = e.localizedMessage ?: "Couldn't send invitation."
                } finally {
                    sendingInvite = false
                }
            }
        }

        fun acceptCoopInvite(message: MessengerMessage) {
            val sessionId = message.sessionId
            val songId = message.songId

            if (
                auth.currentUser?.uid != uid ||
                message.recipientId != uid ||
                message.type != "COOP_INVITE" ||
                message.status != "PENDING"
            ) {
                error = "This invitation is no longer available."
                return
            }
            if (sessionId.isNullOrBlank() || songId.isNullOrBlank()) {
                error = "This invitation is missing session information."
                return
            }
            if (sendingInvite) return

            sendingInvite = true
            error = ""

            scope.launch {
                try {
                    CollaborationRepository.acceptInvite(message.id, sessionId)
                    collabVm.startObserving(sessionId)
                    selectedUid = null

                    navController.navigate("EditorScreen/$songId") {
                        launchSingleTop = true
                    }
                } catch (e: Exception) {
                    error = e.localizedMessage ?: "Couldn't accept invitation."
                } finally {
                    sendingInvite = false
                }
            }
        }

        if (showInviteTypeDialog) {
            AlertDialog(
                onDismissRequest = {
                    showInviteTypeDialog = false
                },
                title = {
                    Text("Choose Your Gamemode")
                },
                text = {
                    Column(
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text("What would you like to play?")

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            // DUEL image button
                            Image(
                                painter = painterResource(R.drawable.hippop_duel),
                                contentDescription = "DUEL",
                                contentScale = ContentScale.Fit,
                                modifier = Modifier
                                    .weight(1f)
                                    .aspectRatio(1f)
                                    .clickable {
                                        showInviteTypeDialog = false
                                        loadInviteBeatmaps()
                                    }
                            )

                            // COLLAB image button
                            Image(
                                painter = painterResource(R.drawable.hippop_collab),
                                contentDescription = "COLLAB",
                                contentScale = ContentScale.Fit,
                                modifier = Modifier
                                    .weight(1f)
                                    .aspectRatio(1f)
                                    .clickable {
                                        showInviteTypeDialog = false
                                        loadInviteSongs()
                                    }
                            )
                        }
                    }
                },
                confirmButton = {}
            )
        }

        if (showSongPicker) {
            AlertDialog(
                onDismissRequest = {
                    if (!sendingInvite) showSongPicker = false
                },
                title = {
                    Text("Choose a Song")
                },
                text = {
                    if (availableSongs.isEmpty()) {
                        Text("You don't have any songs yet.")
                    } else {
                        LazyColumn(
                            modifier = Modifier.heightIn(max = 400.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            items(availableSongs, key = { it.id }) { song ->
                                Surface(
                                    onClick = { startCoopInvite(song) },
                                    enabled = !sendingInvite,
                                    shape = RoundedCornerShape(12.dp),
                                    color = Color(0xFFF7F4FF),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(modifier = Modifier.padding(12.dp)) {
                                        Text(
                                            text = song.name,
                                            fontWeight = FontWeight.Bold
                                        )
                                        Text(
                                            text = "${song.bpm} BPM • ${song.tracks.size} tracks",
                                            color = Color.Gray,
                                            style = MaterialTheme.typography.bodySmall
                                        )
                                    }
                                }
                            }
                        }
                    }
                },
                confirmButton = {
                    TextButton(
                        enabled = !sendingInvite,
                        onClick = { showSongPicker = false }
                    ) {
                        Text("Cancel")
                    }
                }
            )
        }

        if (showBeatmapPicker) {
            AlertDialog(
                onDismissRequest = {
                    if (!sendingInvite) {
                        showBeatmapPicker = false
                    }
                },
                title = {
                    Text("Choose a Beatmap")
                },
                text = {
                    when {
                        loadingBeatmaps -> {
                            CircularProgressIndicator()
                        }

                        availableBeatmaps.isEmpty() -> {
                            Text("You don't have any beatmaps available.")
                        }

                        else -> {
                            LazyColumn(
                                modifier = Modifier.heightIn(max = 400.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                items(
                                    availableBeatmaps,
                                    key = { it.id }
                                ) { beatmap ->

                                    Surface(
                                        onClick = {
                                            if (!sendingInvite) {
                                                sendingInvite = true

                                                val recipient = selectedUid

                                                if (
                                                    recipient == null ||
                                                    auth.currentUser?.uid != uid
                                                ) {
                                                    sendingInvite = false
                                                    error = "Please reopen the conversation."
                                                } else {
                                                    db.collection("chatMessages")
                                                        .add(
                                                            hashMapOf(
                                                                "senderId" to uid,
                                                                "recipientId" to recipient,
                                                                "participants" to listOf(
                                                                    uid,
                                                                    recipient
                                                                ),
                                                                "text" to "Challenge!",
                                                                "type" to "VS_INVITE",
                                                                "beatmapId" to beatmap.id,
                                                                "songId" to beatmap.songId,
                                                                "beatmapTitle" to beatmap.title,
                                                                "status" to "PENDING",
                                                                "createdAt" to FieldValue.serverTimestamp()
                                                            )
                                                        )
                                                        .addOnSuccessListener {
                                                            sendingInvite = false
                                                            showBeatmapPicker = false
                                                        }
                                                        .addOnFailureListener {
                                                            sendingInvite = false
                                                            error = it.localizedMessage
                                                                ?: "Couldn't send invitation."
                                                        }
                                                }
                                            }
                                        },
                                        enabled = !sendingInvite,
                                        shape = RoundedCornerShape(12.dp),
                                        color = Color(0xFFF7F4FF),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Column(
                                            modifier = Modifier.padding(12.dp)
                                        ) {
                                            Text(
                                                text = beatmap.title,
                                                fontWeight = FontWeight.Bold
                                            )

                                            Text(
                                                text = "${beatmap.bpm} BPM • ${beatmap.columnCount} lanes",
                                                color = Color.Gray,
                                                style = MaterialTheme.typography.bodySmall
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                },
                confirmButton = {
                    TextButton(
                        enabled = !sendingInvite,
                        onClick = {
                            showBeatmapPicker = false
                        }
                    ) {
                        Text("Cancel")
                    }
                }
            )
        }


        fun acceptVsInvite(message: MessengerMessage) {
            if (auth.currentUser?.uid != uid) {
                error = "Please log in again."
                return
            }

            if (
                message.recipientId != uid ||
                message.type != "VS_INVITE" ||
                message.status != "PENDING"
            ) {
                error = "This invitation is no longer available."
                return
            }

            val beatmapId = message.beatmapId
            val songId = message.songId

            if (beatmapId.isNullOrBlank() || songId.isNullOrBlank()) {
                error = "This invitation has invalid beatmap information."
                return
            }

            sendingInvite = true
            error = ""

            val inviteRef = db.collection("chatMessages")
                .document(message.id)

            val roomRef = db.collection("multiplayerRooms")
                .document(message.id)

            db.runTransaction { transaction ->

                val invite = transaction.get(inviteRef)

                check(invite.exists()) {
                    "Invitation does not exist."
                }

                check(invite.getString("type") == "VS_INVITE") {
                    "Invalid invitation."
                }

                check(invite.getString("recipientId") == uid) {
                    "You aren't the recipient."
                }

                check(invite.getString("status") == "PENDING") {
                    "Invitation already handled."
                }

                check(invite.getString("beatmapId") == beatmapId &&
                        invite.getString("songId") == songId) {
                    "Invitation data changed."
                }

                val senderId = invite.getString("senderId")
                    ?: throw IllegalStateException("Missing sender.")

                transaction.set(
                    roomRef,
                    mapOf(
                        "hostId" to senderId,
                        "opponentId" to uid,
                        "playerIds" to listOf(senderId, uid),
                        "beatmapId" to beatmapId,
                        "songId" to songId,
                        "status" to "playing",
                        "createdAt" to FieldValue.serverTimestamp()
                    )
                )

                transaction.update(
                    inviteRef,
                    "status",
                    "ACCEPTED"
                )

                message.id

            }.addOnSuccessListener { roomId ->

                sendingInvite = false
                error = ""

            }.addOnFailureListener { exception ->

                sendingInvite = false
                error = exception.localizedMessage
                    ?: "Couldn't accept invitation."
            }
        }

        fun declineVsInvite(message: MessengerMessage) {
            if (auth.currentUser?.uid != uid ||
                message.recipientId != uid ||
                message.status != "PENDING"
            ) {
                error = "This invitation is no longer available."
                return
            }

            db.collection("chatMessages")
                .document(message.id)
                .update("status", "DECLINED")
                .addOnFailureListener {
                    error = it.localizedMessage ?: "Couldn't decline invitation."
                }
        }

        // Load sent and received messages.
        DisposableEffect(uid) {
            var active = true

            val registration = db.collection("chatMessages")
                .whereArrayContains("participants", uid)
                .addSnapshotListener { snapshot, exception ->
                    if (active) {
                        loading = false

                        if (exception != null) {
                            error = exception.localizedMessage ?: "Couldn't load conversations."
                        } else {
                            val updated = snapshot?.documents.orEmpty()
                                .map { document ->
                                    MessengerMessage(
                                        id = document.id,
                                        senderId = document
                                            .getString("senderId")
                                            .orEmpty(),
                                        recipientId = document
                                            .getString("recipientId")
                                            .orEmpty(),
                                        text = document
                                            .getString("text")
                                            .orEmpty(),
                                        time = document
                                            .getTimestamp("createdAt")
                                            ?.toDate()
                                            ?.time
                                            ?: Long.MAX_VALUE,
                                        type = document.getString("type") ?: "TEXT",
                                        beatmapId = document.getString("beatmapId"),
                                        songId = document.getString("songId"),
                                        beatmapTitle = document.getString("beatmapTitle"),
                                        status = document.getString("status"),
                                        sessionId = document.getString("sessionId"),
                                        songName = document.getString("songName")
                                    )
                                }
                                .sortedWith(
                                    compareBy<MessengerMessage> { it.time }
                                        .thenBy { it.id }
                                )

                            val previouslyKnownMessages = messages.associateBy { it.id }

                            messages.clear()
                            messages.addAll(updated)

                            val newlyAcceptedInvite = updated.firstOrNull { message ->
                                message.type == "VS_INVITE" &&
                                        message.status == "ACCEPTED" &&
                                        (message.senderId == uid || message.recipientId == uid) &&
                                        previouslyKnownMessages[message.id]?.status == "PENDING" &&
                                        message.id !in handledInvitations
                            }

                            newlyAcceptedInvite?.let { invite ->

                                val songId = invite.songId
                                val roomId = invite.id

                                if (!songId.isNullOrBlank()) {
                                    handledInvitations.add(roomId)

                                    navigateToMultiplayerGame(
                                        songId = songId,
                                        roomId = roomId
                                    )
                                }
                            }
                        }
                    }
                }

            onDispose {
                active = false
                registration.remove()
            }
        }

        // Load conversations deleted by this account.
        DisposableEffect(uid) {
            var active = true

            val registration = db.collection("users")
                .document(uid)
                .collection("chatDeletions")
                .addSnapshotListener { snapshot, exception ->
                    if (active) {
                        if (exception != null) {
                            settingsError = exception.localizedMessage ?: "Couldn't load conversation settings."
                        } else {
                            val updated = snapshot?.documents.orEmpty()
                                .associate { document ->
                                    val cutoff = document.getTimestamp(
                                        "deletedThrough",
                                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                                    )?.toDate()?.time ?: deletedThrough[document.id] ?: 0L

                                    document.id to cutoff
                                }

                            deletedThrough.clear()
                            deletedThrough.putAll(updated)
                            deletionsLoaded = true
                            settingsError = null
                        }
                    }
                }

            onDispose {
                active = false
                registration.remove()
            }
        }

        // Track which peers this account has blocked.
        DisposableEffect(uid) {
            var active = true

            val registration = db.collection("users")
                .document(uid)
                .collection("blockedUsers")
                .addSnapshotListener { snapshot, exception ->
                    if (active && exception == null) {
                        val ids = snapshot?.documents.orEmpty().map { it.id }
                        blockedByMe.clear()
                        blockedByMe.addAll(ids)
                    }
                }

            onDispose {
                active = false
                registration.remove()
            }
        }

        // Load this account's friends directly instead of relying on a caller to supply them.
        DisposableEffect(uid) {
            var active = true

            val registration = db.collection("users")
                .document(uid)
                .collection("friends")
                .addSnapshotListener { snapshot, exception ->
                    if (!active || exception != null) return@addSnapshotListener

                    val ids = snapshot?.documents.orEmpty().map { it.id }
                    friendIds.clear()
                    friendIds.addAll(ids)

                    ids.forEach { friendId ->
                        if (people[friendId] == null) {
                            db.collection("users").document(friendId).get()
                                .addOnSuccessListener { document ->
                                    if (active) {
                                        people[friendId] = MessengerPerson(
                                            uid = friendId,
                                            username = document.getString("username") ?: friendId
                                        )
                                    }
                                }
                        }
                    }
                }

            onDispose {
                active = false
                registration.remove()
            }
        }

        val blockCandidateIds = (
            messages.map {
                if (it.senderId == uid) it.recipientId else it.senderId
            } + friendIds
        ).filter { it.isNotBlank() && it != uid }.distinct()

        // Reverse-direction block check: does this peer have ME blocked?
        // Cached per peer id since it never needs re-checking once known,
        // and a block only ever goes from "not found" to "found" (blocking
        // again doesn't change it, and unblocking is handled by the
        // listener above for the other direction).
        DisposableEffect(uid, blockCandidateIds) {
            var active = true

            blockCandidateIds.filter { it !in blockedMeMap }.forEach { peerId ->
                db.collection("users")
                    .document(peerId)
                    .collection("blockedUsers")
                    .document(uid)
                    .get()
                    .addOnSuccessListener { doc ->
                        if (active) {
                            blockedMeMap[peerId] = doc.exists()
                        }
                    }
                    .addOnFailureListener {
                        if (active) {
                            blockedMeMap[peerId] = false
                        }
                    }
            }

            onDispose {
                active = false
            }
        }

        fun isBlocked(peerId: String): Boolean {
            return peerId in blockedByMe || blockedMeMap[peerId] == true
        }

        // Hide messages sent before this account deleted the chat, and any
        // conversation with a peer who has blocked this account or been
        // blocked by it.
        val visibleMessages: List<MessengerMessage> =
            if (!deletionsLoaded) {
                emptyList()
            } else {
                messages.filter { message ->
                    val peerId = if (message.senderId == uid) {
                        message.recipientId
                    } else {
                        message.senderId
                    }

                    if (isBlocked(peerId)) {
                        return@filter false
                    }

                    val cutoff = deletedThrough[peerId]
                    cutoff == null || message.time > cutoff
                }
            }

        val conversations = visibleMessages.groupBy {
            if (it.senderId == uid) {
                it.recipientId
            } else {
                it.senderId
            }
        }.filterKeys {
            it.isNotBlank() && it != uid
        }

        val peerIds = conversations.keys.sorted()

        DisposableEffect(uid, peerIds) {
            var active = true

            peerIds.filter { it !in people }.forEach { peerId ->
                loadPersonProfile(peerId) { active }
            }

            onDispose {
                active = false
            }
        }

        val conversation = selectedUid?.let {
            conversations[it]
        }.orEmpty()

        LaunchedEffect(selectedUid, conversation.lastOrNull()?.id) {
            if (conversation.isNotEmpty()) {
                listState.animateScrollToItem(conversation.lastIndex)
            }
        }

        fun openPerson(person: MessengerPerson) {
            selectedUid = person.uid
            selectedName = person.username
            error = ""
        }

        BackHandler(
            enabled = selectedUid != null &&
                    !sending &&
                    !deleting &&
                    conversationToDelete == null
        ) {
            selectedUid = null
            error = ""
        }

        // Confirmation for deleting an entire conversation.
        conversationToDelete?.let { peerId ->
            AlertDialog(
                onDismissRequest = {
                    if (!deleting) {
                        conversationToDelete = null
                        deleteError = null
                    }
                },
                title = {
                    Text("Delete conversation?")
                },
                text = {
                    Column(
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            "Remove your conversation with " +
                                    "${people[peerId]?.username ?: "this person"}?"
                        )

                        Text(
                            "Existing messages will disappear for you. " +
                                    "The other person keeps their copy. " +
                                    "New messages will appear normally."
                        )

                        deleteError?.let {
                            Text(
                                text = it,
                                color = Color(0xFFB3261E)
                            )
                        }
                    }
                },
                confirmButton = {
                    TextButton(
                        enabled = !deleting,
                        onClick = {
                            if (auth.currentUser?.uid != uid) {
                                deleteError = "Please log in again."
                            } else {
                                deleting = true
                                deleteError = null

                                db.collection("users")
                                    .document(uid)
                                    .collection("chatDeletions")
                                    .document(peerId)
                                    .set(mapOf("deletedThrough" to FieldValue.serverTimestamp()))
                                    .addOnSuccessListener {
                                        deleting = false
                                        conversationToDelete = null

                                        if (selectedUid == peerId) {
                                            selectedUid = null
                                        }

                                        search = ""
                                        searchFocused = false
                                    }
                                    .addOnFailureListener {
                                        deleting = false
                                        deleteError = it.localizedMessage ?: "Couldn't delete conversation."
                                    }
                            }
                        }
                    ) {
                        Text(
                            text = if (deleting) "Deleting…" else "Delete",
                            color = Color(0xFFB3261E)
                        )
                    }
                },
                dismissButton = {
                    TextButton(
                        enabled = !deleting,
                        onClick = {
                            conversationToDelete = null
                            deleteError = null
                        }
                    ) {
                        Text("Cancel", color = chatPurple)
                    }
                }
            )
        }

        Surface(
            modifier = modifier
                .fillMaxWidth()
                .fillMaxHeight(),
            shape = RoundedCornerShape(22.dp),
            color = MaterialTheme.colorScheme.surface,
            contentColor = MaterialTheme.colorScheme.onSurface
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(14.dp)
            ) {
                if (selectedUid == null || selectedUid?.let { isBlocked(it) } == true) {
                    OutlinedTextField(
                        value = search,
                        onValueChange = {
                            search = it
                            error = ""
                        },
                        placeholder = {
                            Text("Search username")
                        },
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Default.Search,
                                contentDescription = "Search"
                            )
                        },
                        singleLine = true,
                        shape = RoundedCornerShape(24.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .onFocusChanged {
                                searchFocused = it.isFocused
                            }
                    )

                    Spacer(Modifier.height(10.dp))

                    val conversationIds = conversations.keys
                        .filter { peerId ->
                            search.isBlank() ||
                                    people[peerId]?.username?.contains(
                                        search.trim(),
                                        ignoreCase = true
                                    ) == true
                        }
                        .sortedWith(
                            compareByDescending<String> {
                                conversations[it]?.lastOrNull()?.time ?: 0L
                            }.thenBy {
                                people[it]?.username.orEmpty()
                            }
                        )

                    val friendPickerIds = friendIds
                        .filter { it !in conversations.keys }
                        .filter { !isBlocked(it) }
                        .filter { peerId ->
                            search.isBlank() ||
                                    people[peerId]?.username?.contains(search.trim(), ignoreCase = true) == true
                        }
                        .sortedBy {
                            people[it]?.username.orEmpty()
                        }

                    val showPicker =
                        searchFocused || search.isNotBlank()

                    LazyColumn(

                        modifier = Modifier.fillMaxWidth().heightIn(max = 420.dp), verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(
                            conversationIds,
                            key = { "conv_$it" }
                        ) { peerId ->
                            val person = people[peerId]
                            val lastMessage =
                                conversations[peerId]?.lastOrNull()

                            Surface(
                                color = MaterialTheme.colorScheme.surface,
                                contentColor = MaterialTheme.colorScheme.onSurface,
                                shape = RoundedCornerShape(16.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    // Tap the profile/preview to open the chat.
                                    Surface(
                                        onClick = {
                                            person?.let { openPerson(it) }
                                        },
                                        enabled = person != null && !deleting,
                                        color = MaterialTheme.colorScheme.surface,
                                        contentColor = MaterialTheme.colorScheme.onSurface,
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(12.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                                        ) {
                                            ChatAvatar(
                                                username = person?.username ?: "?",
                                                profilePictureUrl = person?.profilePictureUrl.orEmpty()
                                            )

                                            Column(Modifier.weight(1f)) {
                                                Text(
                                                    text = person?.username ?: "Loading profile…",
                                                    fontWeight = FontWeight.SemiBold,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis
                                                )

                                                Spacer(Modifier.height(4.dp))

                                                Text(
                                                    text = if (
                                                        lastMessage == null
                                                    ) {
                                                        "Tap to start chatting"
                                                    } else {
                                                        val prefix = if (
                                                            lastMessage.senderId == uid
                                                        ) {
                                                            "You: "
                                                        } else {
                                                            ""
                                                        }

                                                        prefix + lastMessage.text
                                                    },
                                                    color = Color.Gray,
                                                    style = MaterialTheme.typography.bodySmall,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                            }
                                        }
                                    }

                                    // Delete button on the RIGHT of the inbox row.
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        modifier = Modifier.padding(end = 4.dp)
                                    ) {
                                        if (
                                            lastMessage != null &&
                                            lastMessage.time != Long.MAX_VALUE
                                        ) {
                                            Text(
                                                text = SimpleDateFormat("MMM d", Locale.US).format(Date(lastMessage.time)),
                                                style = MaterialTheme.typography.labelSmall,
                                                color = Color.Gray
                                            )
                                        }

                                        Box {
                                            var menuOpen by remember(peerId) {
                                                mutableStateOf(false)
                                            }

                                            IconButton(
                                                enabled = !deleting,
                                                onClick = { menuOpen = true }
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Default.MoreVert,
                                                    contentDescription = "Conversation options",
                                                    tint = chatPurple,
                                                    modifier = Modifier.size(20.dp)
                                                )
                                            }

                                            DropdownMenu(
                                                expanded = menuOpen,
                                                onDismissRequest = { menuOpen = false }
                                            ) {
                                                DropdownMenuItem(
                                                    text = {
                                                        Text(
                                                            text = "Delete conversation",
                                                            color = Color(0xFFB3261E)
                                                        )
                                                    },
                                                    onClick = {
                                                        menuOpen = false
                                                        deleteError = null
                                                        conversationToDelete = peerId
                                                    }
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        if (showPicker && friendPickerIds.isNotEmpty()) {
                            if (conversationIds.isNotEmpty()) {
                                item {
                                    Spacer(Modifier.height(4.dp))
                                }
                            }

                            item {
                                Text(
                                    text = "Friends",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = Color.Gray,
                                    modifier = Modifier.padding(bottom = 4.dp)
                                )
                            }

                            items(
                                friendPickerIds,
                                key = { "friend_$it" }
                            ) { peerId ->
                                val person = people[peerId]

                                Surface(
                                    onClick = {
                                        person?.let { openPerson(it) }
                                    },
                                    enabled = person != null && !deleting,
                                    color = MaterialTheme.colorScheme.surface,
                                    contentColor = MaterialTheme.colorScheme.onSurface,
                                    shape = RoundedCornerShape(16.dp),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Row(
                                        modifier = Modifier.padding(12.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                                    ) {
                                        ChatAvatar(
                                            username = person?.username ?: "?",
                                            profilePictureUrl = person?.profilePictureUrl.orEmpty()
                                        )

                                        Text(
                                            text = person?.username ?: "Loading profile…",
                                            fontWeight = FontWeight.SemiBold,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                            modifier = Modifier.weight(1f)
                                        )

                                        Text(
                                            text = "Tap to start chatting",
                                            color = Color.Gray,
                                            style = MaterialTheme.typography.bodySmall
                                        )
                                    }
                                }
                            }
                        }

                        if (
                            conversationIds.isEmpty() &&
                            !(showPicker && friendPickerIds.isNotEmpty())
                        ) {
                            item {
                                Text(
                                    text = when {
                                        settingsError != null ->
                                            "Unable to load conversations."

                                        loading || !deletionsLoaded ->
                                            "Loading conversations…"

                                        search.isNotBlank() ->
                                            "No matching chats."

                                        else ->
                                            "Your conversations appear here " + "after you send or receive a message."
                                    },
                                    color = Color.Gray,
                                    modifier = Modifier.padding(vertical = 24.dp)
                                )
                            }
                        }
                    }
                } else {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        val person = selectedUid?.let { people[it] }

                        IconButton(
                            enabled = !sending && !deleting,
                            onClick = {
                                selectedUid = null
                                error = ""
                            }
                        ) {
                            Icon(
                                imageVector = Icons.Default.ArrowBack,
                                contentDescription = "Back to conversations",
                                tint = chatPurple
                            )
                        }

                        ChatAvatar(
                            username = person?.username ?: "?",
                            profilePictureUrl = person?.profilePictureUrl.orEmpty()
                        )

                        Text(
                            text = selectedName,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.weight(1f),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )

                        IconButton(
                            enabled = !sending && !deleting && !sendingInvite,
                            onClick = {
                                showInviteTypeDialog = true
                            }
                        ) {
                            Text(
                                text = "🎮",
                                style = MaterialTheme.typography.titleLarge
                            )
                        }
                    }

                    Spacer(Modifier.height(12.dp))

                    LazyColumn(
                        state = listState,
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        contentPadding = PaddingValues(vertical = 8.dp)
                    ) {
                        if (conversation.isEmpty()) {
                            item {
                                Text(
                                    text = if (
                                        loading || !deletionsLoaded
                                    ) {
                                        "Loading…"
                                    } else {
                                        "Say hello to $selectedName!"
                                    },
                                    color = Color.Gray
                                )
                            }
                        }

                        items(
                            conversation,
                            key = { it.id }
                        ) { message ->

                            val mine = message.senderId == uid
                            val isCoopInvite = message.type == "COOP_INVITE"
                            val isVsInvite = message.type == "VS_INVITE" || isCoopInvite

                            Row(
                                modifier = Modifier.    fillMaxWidth(),
                                horizontalArrangement = if (mine) {
                                    Arrangement.End
                                } else {
                                    Arrangement.Start
                                }
                            ) {

                                if (isVsInvite) {
                                    GameInviteCard(
                                        isCollab = isCoopInvite,
                                        senderName = people[message.senderId]?.username
                                            ?: "Your friend",
                                        contentName = (
                                                if (isCoopInvite) {
                                                    message.songName
                                                } else {
                                                    message.beatmapTitle
                                                }
                                                ) ?: "Unknown",
                                        status = message.status,
                                        mine = mine,
                                        sending = sendingInvite,
                                        onAccept = {
                                            if (isCoopInvite) {
                                                acceptCoopInvite(message)
                                            } else {
                                                acceptVsInvite(message)
                                            }
                                        },
                                        onDecline = {
                                            if (isCoopInvite) {
                                                declineVsInvite(message)
                                            } else {
                                                declineVsInvite(message)
                                            }
                                        }
                                    )
                                } else {
                                    Surface(
                                        color = if (mine) chatPurple else Color.White,
                                        shape = RoundedCornerShape(18.dp),
                                        modifier = Modifier.widthIn(max = 260.dp)
                                    ) {
                                        Text(
                                            text = message.text,
                                            color = if (mine) Color.White else Color.DarkGray,
                                            modifier = Modifier.padding(
                                                horizontal = 14.dp,
                                                vertical = 10.dp
                                            )
                                        )
                                    }
                                }
                            }
                        }
                    }

                    Spacer(Modifier.height(12.dp))

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedTextField(
                            value = draft,
                            onValueChange = { draft = it },
                            placeholder = {
                                Text("Message…")
                            },
                            enabled = !sending,
                            maxLines = 3,
                            shape = RoundedCornerShape(24.dp),
                            modifier = Modifier.weight(1f)
                        )

                        FilledIconButton(
                            enabled = draft.isNotBlank() && !sending && deletionsLoaded && settingsError == null,
                            colors = IconButtonDefaults.filledIconButtonColors(containerColor = chatPurple),
                            onClick = {
                                val recipient = selectedUid
                                val text = draft.trim()

                                when {
                                    auth.currentUser?.uid != uid -> {
                                        error = "Please log in again."
                                    }

                                    text.length > 2000 -> {
                                        error = "Keep messages under 2,001 characters."
                                    }

                                    recipient != null && text.isNotEmpty() -> {
                                        sending = true
                                        error = ""

                                        db.collection("chatMessages").add(hashMapOf<String, Any>(
                                                    "senderId" to uid,
                                                    "recipientId" to recipient,
                                                    "participants" to listOf(uid, recipient),
                                                    "text" to text,
                                                    "type" to "TEXT",
                                                    "createdAt" to FieldValue.serverTimestamp()
                                                )
                                            )
                                            .addOnSuccessListener {
                                                draft = ""
                                                sending = false
                                            }
                                            .addOnFailureListener {
                                                sending = false
                                                error = it.localizedMessage ?: "Couldn't send message."
                                            }
                                    }
                                }
                            }
                        ) {
                            Icon(
                                imageVector = Icons.Default.Send,
                                contentDescription = if (sending) {
                                    "Sending"
                                } else {
                                    "Send message"
                                }
                            )
                        }
                    }
                }

                val displayedError = settingsError
                    ?: error.takeIf { it.isNotBlank() }

                displayedError?.let {
                    Text(
                        text = it,
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodySmall,
                        modifier = Modifier.padding(top = 8.dp)
                    )
                }
            }
        }
    }
}


@Composable
private fun GameInviteCard(
    isCollab: Boolean,
    senderName: String,
    contentName: String,
    status: String?,
    mine: Boolean,
    sending: Boolean,
    onAccept: () -> Unit,
    onDecline: () -> Unit
) {
    val purple = Color(0xFF6938EF)

    val shape = RoundedCornerShape(20.dp)
    val imageShape = RoundedCornerShape(14.dp)

    Column(
        modifier = Modifier
            .widthIn(max = 320.dp)
            .background(
                brush = Brush.horizontalGradient(
                    colors = listOf(
                        Color(0xFFB8A0F5),
                        Color(0xFFDCF2FF),
                        Color(0xFFFFD0A0),
                        Color(0xFFFF765D)
                    )
                ),
                shape = shape
            )
            .padding(3.dp)
            .background(
                Color.White,
                shape
            )
            .padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {

        Image(
            painter = painterResource(
                id = if (isCollab) {
                    R.drawable.hippop_collab
                } else {
                    R.drawable.hippop_duel
                }
            ),
            contentDescription = if (isCollab) {
                "Collaboration invitation artwork"
            } else {
                "Duel invitation artwork"
            },
            contentScale = ContentScale.Fit,
            modifier = Modifier.fillMaxSize()
        )

        // Invitation details
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            Text(
                text = if (isCollab) {
                    "$senderName wants to collaborate!"
                } else {
                    "$senderName challenges you!"
                },
                color = Color(0xFF252033),
                fontWeight = FontWeight.Bold,
                style = MaterialTheme.typography.titleSmall,
                textAlign = TextAlign.Center
            )

            Text(
                text = contentName,
                color = Color(0xFF777183),
                style = MaterialTheme.typography.bodySmall,
                textAlign = TextAlign.Center,
                maxLines = 2
            )
        }

        // Invitation status and actions
        when (status) {
            "PENDING" -> {
                if (!mine) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = onAccept,
                            enabled = !sending,
                            modifier = Modifier.weight(1f),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = purple
                            ),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text("Accept")
                        }

                        OutlinedButton(
                            onClick = onDecline,
                            enabled = !sending,
                            modifier = Modifier.weight(1f),
                            colors = ButtonDefaults.outlinedButtonColors(
                                contentColor = Color(0xFF6938EF)
                            ),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text("Decline")
                        }
                    }
                } else {
                    Text(
                        text = "Waiting for response...",
                        color = Color(0xFFFFD166),
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.align(Alignment.CenterHorizontally)
                    )
                }
            }

            "ACCEPTED" -> {
                Text(
                    text = if (isCollab) {
                        "✓ COLLAB ACCEPTED"
                    } else {
                        "✓ DUEL ACCEPTED"
                    },
                    color = Color(0xFF75E6A2),
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.align(Alignment.CenterHorizontally)
                )
            }

            "DECLINED" -> {
                Text(
                    text = "INVITATION DECLINED",
                    color = Color.LightGray,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.align(Alignment.CenterHorizontally)
                )
            }

            "CANCELLED" -> {
                Text(
                    text = "INVITATION CANCELLED",
                    color = Color.LightGray,
                    modifier = Modifier.align(Alignment.CenterHorizontally)
                )
            }

            else -> {
                Text(
                    text = "INVITATION STATUS UNAVAILABLE",
                    color = Color.LightGray,
                    modifier = Modifier.align(Alignment.CenterHorizontally)
                )
            }
        }
    }
}

@Composable
private fun ChatAvatar(username: String, profilePictureUrl: String = "") {
    Box(
        modifier = Modifier
            .size(48.dp)
            .clip(CircleShape)
            .background(Color(0xFFE8DFFF)),
        contentAlignment = Alignment.Center
    ) {
        if (profilePictureUrl.isNotBlank()) {
            AsyncImage(
                model = profilePictureUrl,
                contentDescription = "$username profile picture",
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxSize()
                    .clip(CircleShape),
                error = painterResource(R.drawable.default_pfp),
                fallback = painterResource(R.drawable.default_pfp)
            )
        } else {
            Image(
                painter = painterResource(R.drawable.default_pfp),
                contentDescription = "$username profile picture",
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxSize()
                    .clip(CircleShape)
            )
        }
    }
}
