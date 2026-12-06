package com.example.csc490seniorproject.screens

import android.R.attr.thickness
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.csc490seniorproject.R
import com.example.csc490seniorproject.viewmodels.LandingScreenVM
import com.example.csc490seniorproject.viewmodels.ProfileScreenVM
import com.google.firebase.auth.FirebaseAuth
import com.example.csc490seniorproject.viewmodels.FriendStatus
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.mutableStateListOf
import com.example.csc490seniorproject.objects.Song
import com.google.firebase.firestore.FirebaseFirestore
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.heightIn
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.TextButton
import androidx.compose.runtime.mutableStateMapOf
import java.util.Locale
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import com.google.firebase.storage.FirebaseStorage
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Switch
import com.google.firebase.firestore.Filter
import com.google.firebase.firestore.SetOptions
import com.example.csc490seniorproject.moderation.Reporting.Companion.ReportUserButton
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.IconButton
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.rememberCoroutineScope
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.csc490seniorproject.data.SongRepository
import kotlinx.coroutines.launch

private enum class ProfileTab { SONGS, FRIENDS }
@Composable
fun ProfileScreen(viewModel: ProfileScreenVM, navController: NavController, username: String,profileID: String? = null) {
    var isModerator by remember {
        mutableStateOf(false)
    }
    val currentUserId = FirebaseAuth.getInstance().currentUser?.uid

    LaunchedEffect(currentUserId) {
        if (currentUserId != null) {
            viewModel.checkIfModerator(currentUserId) { result ->
                isModerator = result
                println("MODERATOR STATUS: $isModerator")
            }
        }

    }
    var isEditing by remember(username) {
        mutableStateOf(false)
    }
    var editableUsername by remember(username) {
        mutableStateOf(username)
    }
    var aboutMe by remember(username) {
        mutableStateOf("This is the about me section. Users are free to type a brief description for other users to get to know them.")
    }
    var profilePictureUri by remember(username) {
        mutableStateOf<Uri?>(null)
    }

    var showBlockDialog by remember(username) {
        mutableStateOf(false)
    }

    val availableMusicTags = listOf(
        "Rock",
        "Pop",
        "Jazz",
        "Hip-Hop",
        "Country"
    )

    var selectedMusicTags by remember(username) {
        mutableStateOf(setOf<String>())
    }

    val auth = remember { FirebaseAuth.getInstance() }
    val db = remember { FirebaseFirestore.getInstance() }
    val fredoka = remember {
        FontFamily(Font(R.font.fredoka_medium, FontWeight.Normal))
    }

    var currentUid by remember() {
        mutableStateOf( auth.currentUser?.uid)
    }
    var profileMenuExpanded by remember(currentUid, profileID) {
        mutableStateOf(false)
    }

    val ProfilePurple = Color(0xFF5D36EB)
    val ProfileCardPurple = Color(0xFFBFB1FA)

    DisposableEffect(auth, profileID) {
        val listener = FirebaseAuth.AuthStateListener {
            currentUid = it.currentUser?.uid
        }.also {
            auth.addAuthStateListener(it)
        }

        onDispose {
            listener?.let {
                auth.removeAuthStateListener(it)
            }
        }
    }
    val profileUid = profileID
        ?: viewModel.profileUid.takeIf { viewModel.accountUsername == username }

    LaunchedEffect(username, currentUid) {
        viewModel.loadProfile(username, currentUid)
    }

    LaunchedEffect(profileUid) {
        val uid = profileUid ?: return@LaunchedEffect

        viewModel.getProfileDetails(uid) {
            aboutMe = viewModel.aboutMe
            editableUsername = viewModel.profileUsername.ifBlank { username }

            profilePictureUri =
                viewModel.profilePictureUrl
                    .takeIf { it.isNotBlank() }
                    ?.let { Uri.parse(it) }
        }
    }

    LaunchedEffect(profileUid) {
        val uid = profileUid ?: return@LaunchedEffect

        db.collection("users")
            .document(uid)
            .get()
            .addOnSuccessListener { document ->
                val savedTags = document.get("musicTags") as? List<*>

                selectedMusicTags = savedTags
                    .orEmpty()
                    .filterIsInstance<String>()
                    .filter { it in availableMusicTags }
                    .toSet()
            }
    }


    val imagePicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            profilePictureUri = uri
            println("PROFILE: Selected image URI = $uri")

            val uid = currentUid

            if (uid != null) {
                if(isModerator){
                    profileUid?.let { uid ->
                        viewModel.uploadProfilePicture(
                            uid = uid,
                            imageUri = uri
                        )
                    }

                }else{
                    viewModel.uploadProfilePicture(
                        uid = uid,
                        imageUri = uri
                    )
                }

            } else {
                println("PROFILE: Cannot upload image; currentUid is null")
            }
        } else {
            println("PROFILE: No image selected")
        }
    }

    val friendsList = viewModel.friendsList

    var selectedTab by remember(username, currentUid) {
        mutableStateOf(ProfileTab.SONGS)
    }

    val songsList = remember(username, currentUid) {
        mutableStateListOf<Song>()
    }


    val descriptions = remember(username, currentUid) {
        mutableStateMapOf<String, String>()
    }

    var songsLoading by remember(username, currentUid) {
        mutableStateOf(true)
    }

    var songsError by remember(username, currentUid) {
        mutableStateOf<String?>(null)
    }

    DisposableEffect(profileUid, currentUid, username, viewModel.friendStatus) {
        var active = true
        songsList.clear()
        descriptions.clear()
        songsError = null

        val myUid = currentUid
        val targetUid = profileUid

        songsLoading = !targetUid.isNullOrBlank() && myUid != null

        val listener = if (!targetUid.isNullOrBlank() && myUid != null) {
            // Viewing your own profile: a plain ownerId == you filter matches
            // the songs rule's "ownerId == request.auth.uid" branch exactly,
            // so Firestore can prove it's safe and shows everything you own,
            // drafts included.
            //
            // Viewing a friend's profile: ownerId == them doesn't line up with
            // any branch of the rule on its own (you're not the owner), so
            // Firestore can't prove the request is safe and denies it outright
            // -- even though some of their songs would individually pass. This
            // query instead asks only for their songs that are published,
            // specifically shared with you, or -- once we've actually
            // confirmed you're friends -- friends-only, which mirrors the
            // rule's remaining branches exactly and is provably safe.
            val query = if (targetUid == myUid) {
                db.collection("songs").whereEqualTo("ownerId", targetUid)
            } else if (viewModel.friendStatus == FriendStatus.FRIENDS) {
                db.collection("songs").where(
                    Filter.and(
                        Filter.equalTo("ownerId", targetUid),
                        Filter.or(
                            Filter.equalTo("published", true),
                            Filter.arrayContains("sharedWith", myUid),
                            Filter.equalTo("friendsOnly", true)
                        )
                    )
                )
            } else {
                db.collection("songs").where(
                    Filter.and(
                        Filter.equalTo("ownerId", targetUid),
                        Filter.or(
                            Filter.equalTo("published", true),
                            Filter.arrayContains("sharedWith", myUid)
                        )
                    )
                )
            }

            query.addSnapshotListener { snapshot, exception ->
                if (active) {
                    songsLoading = false

                    if (exception != null) {
                        songsError = exception.localizedMessage
                            ?: "Unable to load songs."
                    } else {
                        try {
                            val documents = snapshot?.documents.orEmpty()

                            val songs = documents.mapNotNull { document ->
                                document.toObject(Song::class.java)
                                    ?.copy(id = document.id)
                            }

                            val savedDescriptions = documents.associate {
                                it.id to (
                                        it.getString("description")
                                            ?.takeIf { text ->
                                                text.isNotBlank()
                                            }
                                            ?: "No description provided."
                                        )
                            }

                            songsList.clear()
                            songsList.addAll(
                                songs.sortedBy {
                                    it.name.lowercase(Locale.ROOT)
                                }
                            )

                            descriptions.clear()
                            descriptions.putAll(savedDescriptions)
                            songsError = null
                        } catch (exception: Exception) {
                            songsError = exception.localizedMessage
                                ?: "Unable to read song details."
                        }
                    }
                }
            }
        } else {
            null
        }

        onDispose {
            active = false
            listener?.remove()
        }
    }

    if (showBlockDialog) {
        AlertDialog(
            onDismissRequest = { showBlockDialog = false },
            title = { Text("Block $editableUsername?") },
            text = {
                Text(
                    "They'll be removed as a friend and won't be able to see " +
                            "your profile, message you, or find you in search " +
                            "-- and you won't see theirs either. You can unblock " +
                            "them later from Settings."
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        val myUid = currentUid
                        val targetUid = profileUid

                        if (myUid != null && targetUid != null) {
                            viewModel.blockUser(myUid, targetUid, editableUsername)
                        }

                        showBlockDialog = false
                    }
                ) {
                    Text("Block", color = Color(0xFFB3261E))
                }
            },
            dismissButton = {
                TextButton(onClick = { showBlockDialog = false }) {
                    Text("Cancel", color = ProfilePurple)
                }
            }
        )
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            if (viewModel.profileBlocked) {
                Text(
                    text = "Profile unavailable",
                    fontFamily = fredoka,
                    fontSize = 24.sp
                )

                Spacer(Modifier.height(10.dp))

                Surface(
                    shape = RoundedCornerShape(8.dp),
                    shadowElevation = 4.dp,
                    border = BorderStroke(2.dp, ProfilePurple),
                    color = Color.White,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "This profile can't be shown.",
                        fontFamily = fredoka,
                        fontSize = 13.sp,
                        color = Color(0xFF444444),
                        modifier = Modifier.padding(8.dp)
                    )
                }

                return@item
            }

            Row(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Box(
                    modifier = Modifier.size(120.dp)
                ) {
                    Surface(
                        shape = CircleShape,
                        shadowElevation = 8.dp,
                        border = BorderStroke(2.dp, ProfilePurple),
                        modifier = Modifier
                            .fillMaxSize()
                            .clip(CircleShape)
                            .clickable(enabled = isEditing) {
                                imagePicker.launch(
                                    PickVisualMediaRequest(
                                        ActivityResultContracts.PickVisualMedia.ImageOnly
                                    )
                                )
                            }
                    ) {
                        if (profilePictureUri != null) {
                            coil.compose.AsyncImage(
                                model = profilePictureUri,
                                contentDescription = "Profile picture",
                                contentScale = ContentScale.Crop
                            )
                        } else {
                            Image(
                                painter = painterResource(R.drawable.default_pfp),
                                contentDescription = "Profile picture",
                                contentScale = ContentScale.Crop
                            )
                        }
                    }

                    if (isEditing) {
                        Surface(
                            shape = CircleShape,
                            color = ProfilePurple,
                            modifier = Modifier
                                .align(Alignment.BottomEnd)
                                .size(36.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Default.Edit,
                                    contentDescription = "Edit profile picture",
                                    tint = Color.White
                                )
                            }
                        }
                    }
                }

                Column(
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 120.dp)
                        .padding(vertical = 4.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    if (isEditing) {
                        OutlinedTextField(
                            value = editableUsername,
                            onValueChange = { editableUsername = it },
                            placeholder = { Text("Enter username") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                    } else {
                        Column(
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = editableUsername,
                                    fontFamily = fredoka,
                                    modifier = Modifier.weight(1f)
                                )

                                val targetUid = profileID
                                val myUid = currentUid

                                if (
                                    myUid != null &&
                                    !targetUid.isNullOrBlank() &&
                                    targetUid != myUid
                                ) {
                                    ReportUserButton(
                                        targetUid = targetUid,
                                        targetUsername = editableUsername,
                                        trigger = { openReport ->
                                            Box {
                                                IconButton(
                                                    onClick = {
                                                        profileMenuExpanded = true
                                                    }
                                                ) {
                                                    Icon(
                                                        imageVector = Icons.Default.MoreVert,
                                                        contentDescription = "Profile options"
                                                    )
                                                }

                                                DropdownMenu(
                                                    expanded = profileMenuExpanded,
                                                    onDismissRequest = {
                                                        profileMenuExpanded = false
                                                    }
                                                ) {
                                                    if (
                                                        viewModel.friendStatus ==
                                                        FriendStatus.FRIENDS
                                                    ) {
                                                        DropdownMenuItem(
                                                            text = { Text("Unfriend") },
                                                            onClick = {
                                                                profileMenuExpanded = false
                                                                viewModel.unfriend(myUid, targetUid)
                                                            }
                                                        )
                                                    }

                                                    DropdownMenuItem(
                                                        text = { Text("Report user") },
                                                        onClick = {
                                                            profileMenuExpanded = false
                                                            openReport()
                                                        }
                                                    )

                                                    DropdownMenuItem(
                                                        text = {
                                                            Text(
                                                                "Block user",
                                                                color = Color(0xFFB3261E)
                                                            )
                                                        },
                                                        onClick = {
                                                            profileMenuExpanded = false
                                                            showBlockDialog = true
                                                        }
                                                    )
                                                }
                                            }
                                        }
                                    )
                                }
                            }

                            Row(
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                selectedMusicTags.take(3).forEach { tag ->
                                    Surface(
                                        color = ProfileCardPurple,
                                        shape = RoundedCornerShape(16.dp)
                                    ) {
                                        Text(
                                            text = tag,
                                            fontFamily = fredoka,
                                            color = Color.White,
                                            fontSize = 11.sp,
                                            modifier = Modifier.padding(
                                                horizontal = 10.dp,
                                                vertical = 5.dp
                                            )
                                        )
                                    }
                                }
                            }

                            if (selectedMusicTags.size > 3) {
                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    selectedMusicTags.drop(3).forEach { tag ->
                                        Surface(
                                            color = ProfileCardPurple,
                                            shape = RoundedCornerShape(16.dp)
                                        ) {
                                            Text(
                                                text = tag,
                                                fontFamily = fredoka,
                                                color = Color.White,
                                                fontSize = 11.sp,
                                                modifier = Modifier.padding(
                                                    horizontal = 10.dp,
                                                    vertical = 5.dp
                                                )
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    if (isEditing) {
                        Text(
                            text = "Music Preferences",
                            fontFamily = fredoka,
                            fontSize = 14.sp
                        )

                        availableMusicTags.chunked(2).forEach { rowTags ->
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                rowTags.forEach { tag ->
                                    FilterChip(
                                        selected = tag in selectedMusicTags,
                                        onClick = {
                                            selectedMusicTags =
                                                if (tag in selectedMusicTags) {
                                                    selectedMusicTags - tag
                                                } else {
                                                    selectedMusicTags + tag
                                                }
                                        },
                                        label = {
                                            Text(tag, fontFamily = fredoka)
                                        },
                                        colors = FilterChipDefaults.filterChipColors(
                                            selectedContainerColor = ProfilePurple,
                                            selectedLabelColor = Color.White,
                                            containerColor = Color.White,
                                            labelColor = Color.DarkGray))
                                }
                            }
                        }

                        Spacer(Modifier.height(4.dp))

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = "Private account",
                                fontFamily = fredoka,
                                fontSize = 14.sp
                            )

                            Switch(
                                checked = viewModel.isPrivate,
                                onCheckedChange = { checked ->
                                    profileUid?.let { uid ->
                                        viewModel.setPrivacy(
                                            uid,
                                            viewModel.accountUsername,
                                            checked
                                        )
                                    }
                                }
                            )
                        }
                    }

                    if (
                        (
                        currentUid != null &&
                        profileUid != null &&
                        currentUid == profileUid
                                ) || isModerator
                    ) {
                        Button(
                            onClick = {
                                if (isEditing) {
                                    viewModel.profileUsername = editableUsername
                                    viewModel.aboutMe = aboutMe

                                    profileUid?.let { uid ->
                                        viewModel.updateProfileDetails(uid)

                                        db.collection("users")
                                            .document(uid)
                                            .set(
                                                mapOf(
                                                    "musicTags" to availableMusicTags.filter {
                                                        it in selectedMusicTags
                                                    }
                                                ),
                                                SetOptions.merge()
                                            )
                                            .addOnSuccessListener {
                                                println("Music tags saved successfully")
                                            }
                                            .addOnFailureListener {
                                                println("Failed to save music tags: ${it.message}")
                                            }
                                    }
                                }
                                isEditing = !isEditing
                            },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = ProfilePurple
                            )
                        ) {
                            Text(
                                if (isEditing) "Save Profile" else "✎ Edit Profile",
                                fontFamily = fredoka
                            )
                        }
                    } else if (
                        currentUid != null && profileUid != null
                    ) {

                        val myUid = currentUid
                        val targetUid = profileUid

                        if (myUid != null) {
                            when (viewModel.friendStatus) {
                                FriendStatus.NONE -> {
                                    Button(
                                        onClick = {
                                            viewModel.sendFriendRequest(
                                                myUid,
                                                targetUid
                                            )
                                        },
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = ProfilePurple
                                        )
                                    ) {
                                        Text("+ Add Friend", fontFamily = fredoka)
                                    }
                                }

                                FriendStatus.REQUEST_SENT -> {
                                    OutlinedButton(
                                        onClick = {},
                                        enabled = false
                                    ) {
                                        Text("Request Sent", fontFamily = fredoka)
                                    }
                                }

                                FriendStatus.REQUEST_RECEIVED -> {
                                    Column {
                                        Button(
                                            onClick = {
                                                viewModel.acceptFriendRequest(
                                                    myUid,
                                                    targetUid
                                                )
                                            },
                                            colors = ButtonDefaults.buttonColors(
                                                containerColor = ProfilePurple
                                            )
                                        ) {
                                            Text("Accept", fontFamily = fredoka)
                                        }

                                        TextButton(
                                            onClick = {
                                                viewModel.declineFriendRequest(
                                                    myUid,
                                                    targetUid
                                                )
                                            }
                                        ) {
                                            Text("Decline", fontFamily = fredoka)
                                        }
                                    }
                                }

                                FriendStatus.FRIENDS -> {
                                    OutlinedButton(
                                        onClick = {},
                                        enabled = false
                                    ) {
                                        Text("✓ Friends", fontFamily = fredoka)
                                    }
                                }
                            }
                        }
                    }
                }
            }

            Spacer(Modifier.height(8.dp))

            if (viewModel.profileLocked == null) {
                Text(
                    text = "Loading…",
                    fontFamily = fredoka,
                    fontSize = 14.sp,
                    color = Color.DarkGray
                )
            } else if (viewModel.profileLocked == false) {
                Text(
                    text = "About Me",
                    fontFamily = fredoka,
                    fontSize = 24.sp
                )

                Spacer(Modifier.height(10.dp))

                Surface(
                    shape = RoundedCornerShape(8.dp),
                    shadowElevation = 4.dp,
                    border = BorderStroke(2.dp, ProfilePurple),
                    color = Color.White,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    if (isEditing) {
                        OutlinedTextField(
                            value = aboutMe,
                            onValueChange = { aboutMe = it },
                            placeholder = { Text("Write about yourself...") },
                            modifier = Modifier.fillMaxWidth()
                        )
                    } else {
                        Text(
                            text = aboutMe,
                            fontFamily = fredoka,
                            fontSize = 13.sp,
                            color = Color(0xFF444444),
                            modifier = Modifier.padding(8.dp)
                        )
                    }
                }

                Spacer(Modifier.height(20.dp))

                Row(
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    ProfileTabCard(
                        label = "Songs",
                        imageRes = R.drawable.song_image,
                        selected = selectedTab == ProfileTab.SONGS,
                        font = fredoka,
                        modifier = Modifier.weight(1f),
                        onClick = { selectedTab = ProfileTab.SONGS }
                    )

                    ProfileTabCard(
                        label = "Friends",
                        imageRes = R.drawable.friends,
                        selected = selectedTab == ProfileTab.FRIENDS,
                        font = fredoka,
                        modifier = Modifier.weight(1f),
                        onClick = { selectedTab = ProfileTab.FRIENDS }
                    )
                }

                Spacer(Modifier.height(20.dp))

                Text(
                    text = when (selectedTab) {
                        ProfileTab.SONGS -> "Songs"
                        ProfileTab.FRIENDS -> "Friends"
                    },
                    fontFamily = fredoka,
                    fontSize = 20.sp
                )
            } else {
                Text(
                    text = "Private Account",
                    fontFamily = fredoka,
                    fontSize = 24.sp
                )

                Spacer(Modifier.height(10.dp))

                Surface(
                    shape = RoundedCornerShape(8.dp),
                    shadowElevation = 4.dp,
                    border = BorderStroke(2.dp, ProfilePurple),
                    color = Color.White,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "This account is private. Add $editableUsername as a friend to see their songs and friends.",
                        fontFamily = fredoka,
                        fontSize = 13.sp,
                        color = Color(0xFF444444),
                        modifier = Modifier.padding(8.dp)
                    )
                }
            }
        }

        if (viewModel.profileLocked == false) {
            when (selectedTab) {
                ProfileTab.SONGS -> {
                    item {
                        when {
                            currentUid == null -> {
                                Text("Please log in to see songs.", fontFamily = fredoka)
                            }

                            profileUid.isNullOrBlank() -> {
                                Text(
                                    "Waiting for the profile UID…",
                                    fontFamily = fredoka
                                )
                            }

                            songsLoading -> {
                                Text("Loading songs…", fontFamily = fredoka)
                            }

                            songsError != null -> {
                                Text(
                                    text = songsError.orEmpty(),
                                    color = MaterialTheme.colorScheme.error
                                )
                            }

                            songsList.isEmpty() -> {
                                Text(
                                    "No songs yet.",
                                    fontFamily = fredoka,
                                    color = Color.DarkGray
                                )
                            }
                        }
                    }

                    items(
                        items = songsList,
                        key = { it.id }
                    ) { song ->
                        ProfileSongCard(
                            song = song,
                            description = descriptions[song.id]
                                ?: "No description provided.",
                            font = fredoka,
                            onDetails = {
                                navController.navigate(
                                    "SongScreen/${Uri.encode(song.id)}"
                                )
                            },
                            navController = navController,
                            viewModel = viewModel
                        )
                    }
                }

                ProfileTab.FRIENDS -> {
                    item {
                        if (
                            currentUid != null &&
                            currentUid == profileUid &&
                            viewModel.incomingRequests.isNotEmpty()
                        ) {
                            Text(
                                "Friend Requests",
                                fontFamily = fredoka,
                                fontSize = 18.sp
                            )

                            Spacer(Modifier.height(8.dp))

                            viewModel.incomingRequests.forEach { requester ->
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 4.dp)
                                ) {
                                    Text(
                                        requester.username,
                                        fontFamily = fredoka,
                                        modifier = Modifier.weight(1f)
                                    )

                                    Button(
                                        onClick = {
                                            currentUid?.let { uid ->
                                                viewModel.acceptFriendRequest(
                                                    uid,
                                                    requester.uid
                                                )
                                            }
                                        },
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = ProfilePurple
                                        )
                                    ) {
                                        Text("Accept", fontFamily = fredoka)
                                    }

                                    TextButton(
                                        onClick = {
                                            currentUid?.let { uid ->
                                                viewModel.declineFriendRequest(
                                                    uid,
                                                    requester.uid
                                                )
                                            }
                                        }
                                    ) {
                                        Text("Decline", fontFamily = fredoka)
                                    }
                                }
                            }

                            HorizontalDivider(color = Color.White)
                        }

                        if (friendsList.isEmpty()) {
                            Text("No friends yet.", fontFamily = fredoka)
                        }
                    }

                    items(
                        items = friendsList,
                        key = { friend ->
                            friend.uid.ifBlank { friend.username }
                        }
                    ) { friend ->
                        var friendPfp by remember(friend.username) {
                            mutableStateOf("")
                        }

                        LaunchedEffect(friend.username) {
                            viewModel.getFriendPfp(friend.username) { url ->
                                friendPfp = url
                            }
                        }
                        Surface(
                            color = ProfileCardPurple,
                            shape = RoundedCornerShape(10.dp),
                            shadowElevation = 30.dp,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(Modifier.padding(16.dp)) {
                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    coil.compose.AsyncImage(
                                        model = friendPfp.ifBlank { R.drawable.default_pfp },
                                        contentDescription = "Friend profile picture",
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier
                                            .size(90.dp)
                                            .clip(RoundedCornerShape(8.dp))
                                    )

                                    Column(
                                        modifier = Modifier.weight(1f),
                                        verticalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Text(
                                            friend.username,
                                            fontFamily = fredoka,
                                            color = Color.White,
                                            fontSize = 16.sp,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )

                                        Surface(
                                            color = Color.White,
                                            shape = RoundedCornerShape(8.dp),
                                            modifier = Modifier.fillMaxWidth()
                                        ) {
                                            Text(
                                                "About Me",
                                                fontFamily = fredoka,
                                                fontSize = 13.sp,
                                                color = Color(0xFF444444),
                                                modifier = Modifier.padding(8.dp)
                                            )
                                        }
                                    }
                                }

                                Spacer(Modifier.height(12.dp))

                                Button(
                                    onClick = {
                                        navController.navigate("ProfileScreen/${friend.uid}/${friend.username}")
                                    },
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = ProfilePurple
                                    ),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text("Visit Profile", fontFamily = fredoka)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ProfileTabCard(
    label: String,
    imageRes: Int,
    selected: Boolean,
    font: FontFamily,
    modifier: Modifier = Modifier,
    ProfilePurple: Color = Color(0xFF5D36EB),
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(12.dp),
        shadowElevation = 4.dp,
        color = ProfilePurple,
        border = BorderStroke(2.dp, if (selected) Color.White else ProfilePurple),
        modifier = modifier
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.padding(
                vertical = 12.dp,
                horizontal = 8.dp
            )
        ) {
            Image(
                painter = painterResource(imageRes),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.size(56.dp).clip(RoundedCornerShape(8.dp)))

            Spacer(Modifier.height(6.dp))

            Text(
                text = label,
                fontFamily = font,
                fontSize = 13.sp,
                color = Color.White,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun ProfileSongCard(
    song: Song,
    description: String,
    font: FontFamily,
    ProfilePurple: Color = Color(0xFF5D36EB),
    ProfileCardPurple: Color = Color(0xFFBFB1FA),
    onDetails: () -> Unit,
    navController: NavController,
    viewModel: ProfileScreenVM
) {
    var songPfp by remember(song.id) {
        mutableStateOf("")
    }

    var liveRating by remember(song.id) {
        mutableStateOf(0.0)
    }

    var ratingCount by remember(song.id) {
        mutableIntStateOf(0)
    }

    LaunchedEffect(song.id) {
        viewModel.getSongPfp(song.id) { url ->
            songPfp = url
        }
    }

    DisposableEffect(song.id) {
        val listener = FirebaseFirestore.getInstance()
            .collection("songs")
            .document(song.id)
            .collection("ratings")
            .addSnapshotListener { snapshot, error ->
                if (error == null && snapshot != null) {
                    val ratings = snapshot.documents.mapNotNull { doc ->
                        (doc.get("rating") as? Number)
                            ?.toInt()
                            ?.takeIf { it in 1..5 }
                    }

                    ratingCount = ratings.size

                    liveRating = if (ratings.isNotEmpty()) {
                        ratings.average()
                    } else {
                        0.0
                    }
                }
            }

        onDispose {
            listener.remove()
        }
    }

    val scope = rememberCoroutineScope()

    Surface(
        color = ProfileCardPurple,
        shape = RoundedCornerShape(10.dp),
        shadowElevation = 30.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(Modifier.padding(16.dp)) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(2.dp, Color.Black),
                    shadowElevation = 8.dp
                ) {

                    coil.compose.AsyncImage(
                        model = songPfp.ifBlank { R.drawable.default_pfp },
                        contentDescription = "Song artwork",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .size(90.dp)
                            .clip(RoundedCornerShape(8.dp))
                    )
                }

                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = song.name,
                        fontFamily = font,
                        color = Color.White,
                        fontSize = 16.sp,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )

                    Text(
                        text = if (ratingCount == 0) {
                            "No ratings yet"
                        } else {
                            String.format(
                                Locale.US,
                                "★ %.1f / 5.0",
                                liveRating
                            )
                        },
                        fontFamily = font,
                        color = ProfilePurple,
                        fontSize = 14.sp
                    )

                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = Color.White,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = description,
                            fontFamily = font,
                            fontSize = 13.sp,
                            color = Color(0xFF444444),
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.padding(8.dp)
                        )
                    }
                }
            }

            Spacer(Modifier.height(12.dp))

            Row(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Button(
                    onClick = {
                        scope.launch {
                            try {
                                SongRepository.recordSongView(song.id)
                            } catch (e: Exception) {
                                android.util.Log.e(
                                    "SongViews",
                                    "Failed to record song view",
                                    e
                                )
                            }
                        }

                        navController.navigate("GameScreen/${song.id}")
                    },
                    enabled = true,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = ProfilePurple,
                        contentColor = Color.White
                    ),
                    modifier = Modifier.weight(1f)
                ) {
                    Text("▶ Play", fontFamily = font)
                }

                Button(
                    onClick = onDetails,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = ProfilePurple,
                        contentColor = Color.White
                    ),
                    modifier = Modifier.weight(1.6f)
                ) {
                    Text(
                        "More details ☰",
                        fontFamily = font,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}