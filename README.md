# HipPop

HipPop is an Android music creation and rhythm-game app. Users can create songs and beatmaps, publish their work, play rhythm games, and connect with friends. HipPop is best experienced with proper knowledge on making music and songs, but can be enjoyed by people with no experience.

HipPop has 3 main features, one being creating songs. A user can choose to create a new song from scratch, or from a template. When creating from scratch the user is given the option to freely place notes across a grid. The user is able to create multiple instruments each with their own grid. All instruments in a song will be played simultaneously when the song is played. While users create a song they also have the option to use the real time playback to hear what they created without finalizing the project. This allows users to get a taste for what they’ve done before it's finished. The grid based sound design portion of the song creation is only the first part, after completing the audio, the user is able to create a beatmap to go along with it. By placing tap and hold notes in certain places the user is able to create a game to play along with the audio.

The beatmaps bring us to the next feature, playing rhythm games. Each song has its own personal custom designed beatmap to go along with a be played with the audio. When the user plays the rhythm game they will be challenged to tap the notes along with the beatmap. By playing the game users will receive a score which they can compare with other users and use as a metric to continue to improve their own skills.

Lastly HipPop also works as a social app containing features that allow users create friendships with one another. By friending another user, users can message each other, as well as create songs, and play the rhythm game alongside each other.


## Table of Contents

- [Introduction](#introduction)
- [Technologies](#technologies)
- [Installation and Setup](#installation-and-setup)
- [Accounts and Login](#accounts-and-login)
- [Home Screen](#home-screen)
- [Searching and Friends](#searching-and-friends)
- [Profiles](#profiles)
- [Creating Songs](#creating-songs)
- [Creating Beatmaps](#creating-beatmaps)
- [Publishing and Managing Songs](#publishing-and-managing-songs)
- [Playing the Rhythm Game](#playing-the-rhythm-game)
- [Ratings, Comments, and Leaderboards](#ratings-comments-and-leaderboards)
- [Messaging](#messaging)
- [Multiplayer](#multiplayer)
- [Settings and Tutorials](#settings-and-tutorials)
- [Reporting Accounts](#reporting-accounts)
- [Moderator Dashboard](#moderator-dashboard)
- [Suspensions and Permanent Bans](#suspensions-and-permanent-bans)
- [Account Appeals](#account-appeals)
- [Troubleshooting](#troubleshooting)
- [Gallery](#gallery)
- [Contributors](#contributors)

## Introduction

HipPop combines music creation, rhythm gameplay, and social features in one application.

Instead of only uploading or streaming tracks, users build songs and beatmaps from scratch. They can publish their creations, play other users’ beatmaps, and compete for leaderboard positions.

Features include:

- Song creation and editing
- Beatmap creation
- Song templates
- Music playback
- Rhythm gameplay and scoring
- Song ratings and comments
- Per-song leaderboards
- User profiles and profile pictures
- User search and friend requests
- Direct messaging
- Friend activity
- Multiplayer Duels
- Real-time song collaboration
- In-app tutorials
- Account reporting
- Moderator review tools
- Temporary suspensions and permanent bans
- Account appeals

Accounts belong to either the Kids or Adult group. Content and user visibility are separated between these groups.

## Technologies

HipPop is built with:

- **Kotlin:** Application logic
- **Jetpack Compose:** Android user interface
- **Android Studio:** Development, building, and emulator support
- **Firebase Authentication:** Account registration and login
- **Cloud Firestore:** Profiles, songs, reports, messages, and real-time data
- **Firebase Storage:** Uploaded media
- **Git and GitHub:** Version control and team collaboration

## Installation and Setup

### Requirements

- Android Studio compatible with the project’s Gradle configuration
- The Android SDK version required by the project
- A compatible Android device or emulator
- Internet access for Firebase features
- Access to the project’s Firebase configuration

### Clone the Repository

```bash
git clone https://github.com/Riiel-edu/HipPopMusicApp.git
cd HipPopMusicApp
```

Open the project folder in Android Studio and allow Gradle to sync.

### Configure Firebase

1. Obtain the Firebase Android configuration from the project team, or register the app in your own Firebase project.
2. Place `google-services.json` inside the `app/` directory.
3. Ensure the Firebase project has Authentication, Firestore, and Storage configured.
4. Use the appropriate Firestore and Storage security rules.
5. Create any Firestore indexes required by the application’s queries.

The Android package name is:

```text
com.example.csc490seniorproject
```

The configuration file alone does not grant database access. Access also depends on authentication and Firebase security rules.

### Run on an Android Device

1. Open the device’s Settings.
2. Find **About device → Software information**, or the equivalent section.
3. Tap **Build number** seven times to enable Developer options.
4. Open Developer options and enable **USB debugging**.
5. Connect the device to your computer.
6. Accept the USB debugging prompt on the device.
7. Select the device in Android Studio and click **Run**.

Settings names may differ between devices.

### Run on an Emulator

1. Open **Device Manager** in Android Studio.
2. Select **Add a new device**.
3. Create a virtual phone. A Medium Phone is recommended for the intended layout.
4. Choose a system image compatible with the project.
5. Start the emulator.
6. Select it in Android Studio and click **Run**.

## Accounts and Login

### Register

1. Open HipPop.
2. Select the registration option on the login screen.
3. Complete the requested account information.
4. Choose an available username.
5. Submit the registration form.

Accounts are assigned to the Kids or Adult group using the registration information.

### Log In

1. Enter your registered email and password.
2. Select **Login**.
3. After successful authentication, the app opens the home screen.

HipPop remembers the signed-in account between sessions until the user logs out.

### Kids and Adult Groups

Kids and Adult accounts have separate user and content visibility. Users should test search, friendship, and content sharing with accounts in the same group.

### Development Accounts

For shared testing accounts, obtain current credentials from the project team.

- **TEST123:** Contains sample songs. Avoid using this account for destructive moderation tests.
- **TEST789:** Moderator testing account.

Use separate disposable accounts when testing suspensions, bans, and appeals.

## Home Screen

Regular users see the **For You** home screen.

The home screen includes:

- Shortcuts for creating or finding songs
- Today’s Top 5 songs
- Song ratings and descriptions
- Play and song-detail buttons
- Friends’ recent activity

Swipe through the Top 5 song cards to view additional songs.

Moderator accounts see the Moderator Dashboard.

## Searching and Friends

### Search for Users and Songs

1. Open **Search** from the bottom navigation bar.
2. Enter the name of a user or song.
3. Select a result to open its profile or song details.

Results depend on account group, visibility settings, and access permissions.

### Add Friends

1. Find a user through Search.
2. Open their profile.
3. Send a friend request.
4. The other user accepts the request to establish the friendship.

Friendship supports messaging, friend activity, Duels, collaboration, and access to friends-only content where permitted.

### Manage Friend Requests

Use the friend-request controls available in the app to accept or reject incoming requests.

### Blocked Users

Use the account’s available blocking controls to restrict interaction with another user. The Blocked Users screen lets users review and manage blocked accounts.

Blocking can affect profile access and other interactions.

## Profiles

Open **Profile** from the bottom navigation bar to view your account.

Profile features include:

- Account information
- Profile picture
- Created songs
- Friend-related information and controls

Use the available profile-editing controls to update your information or profile picture.

When viewing another user’s profile, available actions depend on friendship, account group, privacy, and blocking.

## Creating Songs

### Start a New Song

1. Open **MySongs** using the app’s creation navigation.
2. Tap the floating action button in the bottom-right corner.
3. Enter the song details.
4. Choose to start from scratch or use a template.
5. Open the song editor.

### Use a Template

Templates provide an existing starting point for a song.

1. Open the new-song dialog.
2. Choose a template.
3. Continue editing the new song.

### Edit Music

The music editor provides controls for working with instruments, tracks, and notes.

A typical workflow is:

1. Select or add a track.
2. Choose the instrument.
3. Place notes on the editor’s grid.
4. Adjust the arrangement using the available editing controls.
5. Preview the song with the playback controls.
6. Save your changes.

### Preview and Save

Use the editor’s playback controls to listen to your work before publishing.

Save changes using the editor’s save control before leaving the screen.

## Creating Beatmaps

A beatmap defines the playable note pattern for a rhythm game.

1. Open a song you own.
2. Open its beatmap editor.
3. Place note hits on the beat grid.
4. Align the notes with the music.
5. Add the supported tap and hold notes.
6. Preview and adjust the beatmap.
7. Save your changes.

A playable rhythm-game song needs both its music and beatmap portions.

## Publishing and Managing Songs

Use **MySongs** to access your songs and their management controls.

### Update Song Details

Use the available song controls to edit details such as the title and description.

### Set Visibility

Choose the visibility offered by the app, such as published or friends-only access.

Visibility determines who can find and open the song, subject to account-group restrictions.

### Publish

1. Finish editing the music and beatmap.
2. Save the song.
3. Use the publishing controls to make it available to other eligible users.
4. Check the song details after publishing.

### Delete

Use the song’s delete control when you want to remove it. Check that you selected the correct song before confirming.

Management actions depend on ownership and moderator permissions.

## Playing the Rhythm Game

1. Find a song with music and a beatmap.
2. Tap **Play**.
3. Follow the moving notes.
4. Time your inputs as the notes overlap the white circles.

Note types include:

- **Blue notes:** Tap the bottom of the screen at the correct time.
- **Purple notes:** Hold for the note’s duration.

After completing the beatmap, the app displays a score. Eligible scores appear on that song’s leaderboard.

## Ratings, Comments, and Leaderboards

### Rate a Song

Open a song’s details and use its rating controls to submit a rating.

Ratings help users evaluate songs and discover creations from the community.

### Comment

1. Open the song details.
2. Expand the comments section.
3. Enter a comment.
4. Submit it.

The comments section can be expanded or hidden.

### View Leaderboards

Open a song’s leaderboard to compare player scores.

Leaderboards are associated with individual songs, allowing users to compete on the same beatmap.

## Messaging

1. Establish a friendship with another user.
2. Open **Messages** from the bottom navigation bar.
3. Select the conversation.
4. Enter a message and tap Send.

Open the same conversation to view replies.

An active conversation is also used to send multiplayer invitations.

## Multiplayer

HipPop supports **Duels** and **Collaboration**.

### Before Starting

Both users should:

- Be friends
- Have an active chat conversation
- Have an internet connection
- Be available to accept the invitation

### Duel

A Duel lets two friends play the same beatmap and compare scores.

1. Open the friend’s chat.
2. Tap the controller icon.
3. Choose **Duel**.
4. Select a suitable song from MySongs.
5. Send the invitation.
6. The friend accepts or rejects it.
7. After acceptance, follow the game’s prompts to play and compare results.

### Collaboration

Collaboration lets friends work on a song together in real time.

To invite through chat:

1. Open the friend’s chat.
2. Tap the controller icon.
3. Choose **Collab**.
4. Select a song.
5. Send the invitation.
6. The friend accepts to join the session.

Collaboration can also be started from the song editor. When joining through a generated collaboration code, share that code with the friend who needs to join.

Save the song after making changes.

## Settings and Tutorials

### Settings

Tap the settings icon in the top-right corner.

The Settings screen includes Account and About sections. Expand a section to view its information and available controls.

### Tutorials

Open the tutorial option in Settings to view guidance for the app’s main features.

### Logout

1. Open Settings.
2. Scroll to the bottom.
3. Select **Logout**.

After logging out, sign in with the desired account.

## Reporting Accounts

To report an account:

1. Open the user’s profile.
2. Tap the three-dot menu.
3. Select **Report**.
4. Enter a reason and supporting evidence.
5. Select **Submit report**.

Report requirements:

- **Reason:** 10–100 characters
- **Evidence:** 10–2,000 characters

Reports are submitted for moderator review. They do not automatically suspend or ban an account.

The same reporter cannot submit duplicate reports against the same account within the current report case.

## Moderator Dashboard

Moderator access is assigned through the project’s Firebase administration. Regular users cannot enable moderator access themselves.

The dashboard contains four expandable sections.

### Pending Reports

Displays:

- Reported account name
- Number of reports in the case
- Reporter names
- Reasons and evidence

Moderators can:

- **Review:** Open the case and examine the evidence.
- **Dismiss:** Close the case without applying a suspension, with a recorded explanation.

Moderator accounts are excluded from the actionable account-moderation queue.

### Pending Appeals

Displays appeals submitted by restricted accounts.

Moderators can read the appeal and:

- Accept it to restore access
- Reject it to keep the restriction in place

A decision explanation is recorded with the appeal.

### Finished Reports

Displays completed report cases, including:

- Reported account
- Reviewing moderator
- Decision
- Decision reason
- Number of reports reviewed
- Review date

Finished reports preserve the history of completed moderation decisions.

### Suspended Users

Shows:

- Currently suspended account count
- Permanently banned account count
- Names of the affected accounts

Expand the section to load the information. Collapse and reopen it to refresh the results.

Accepted appeals and expired temporary suspensions are excluded from the current restriction counts.

## Suspensions and Permanent Bans

Moderators review evidence before applying a restriction.

Available decisions include:

- **Dismiss report:** Close the case without restricting the account.
- **Temporary suspension:** Restrict access for 15 days.
- **Permanent ban:** Restrict access indefinitely unless an appeal is accepted.

Under the repeated-violation workflow:

- Confirmed rounds 1–3 result in temporary suspensions.
- The fourth confirmed round results in a permanent ban.
- A moderator can also explicitly choose an immediate permanent ban.

Decision reasons must contain 10–1,000 characters.

Restricted users see an account restriction screen instead of the normal application.

Moderator accounts are protected from suspension and banning through this workflow. Moderators also cannot moderate their own accounts.

Completed cases are closed so the same case is not applied twice.

## Account Appeals

Suspended or permanently banned users can appeal from the account restriction screen.

### Submit an Appeal

1. Read the restriction information.
2. Open the appeal form.
3. Enter an explanation of 10–1,000 characters.
4. Submit the appeal.
5. Wait for a moderator’s decision.

### Appeal Outcomes

- **Pending:** Awaiting review.
- **Accepted:** Account access is restored.
- **Rejected:** The restriction remains in place.

Accepting an appeal does not delete the previous moderation history.

A new report can be reviewed after an accepted appeal. The moderator can choose an appropriate action for the new case.

## Troubleshooting

### The Project Does Not Build

- Allow Gradle synchronization to finish.
- Install the SDK and JDK versions required by the project.
- Check that `google-services.json` is in the `app/` directory.
- Review Android Studio’s Build output for the first error.

### Login or Registration Fails

- Check the email and password.
- Confirm that the username is available.
- Check the internet connection.
- Confirm that the app uses the correct Firebase project.

### Users or Songs Are Missing

- Confirm both accounts belong to the same Kids or Adult group.
- Check privacy and song visibility.
- Check friendship and blocking settings.
- Refresh or reopen the screen.

### Firebase Says “Permission Denied”

The requested operation was rejected by Firebase security rules.

Check:

- The signed-in account
- Whether the account is restricted
- Moderator authorization for moderator-only actions
- Ownership and visibility requirements
- Whether the correct security rules have been published

Do not disable security rules to bypass an error.

### Firebase Requests an Index

Open the index-creation link from the error, create the required index, and wait for it to finish building before retrying.

### A Multiplayer Invitation Does Not Work

- Confirm the users are friends.
- Open their chat conversation.
- Check both users’ internet connections.
- Confirm the selected song is suitable for the requested mode.
- For collaboration codes, verify the code was entered correctly.

### A Song Cannot Be Played as a Game

Confirm that it contains both music and a saved beatmap.

### A Suspension Appears Incorrect

Check the latest moderation decision and the appeal status. An accepted appeal restores access, and an expired temporary suspension should no longer restrict the account.

## Gallery

<img width="274" height="616" alt="Screenshot 2026-12-15 at 6 28 42 PM" src="https://github.com/user-attachments/assets/e8ab44e5-df4a-405f-8864-b54c9ac3d02f" />
<img width="274" height="616" alt="Screenshot 2026-12-15 at 6 28 07 PM" src="https://github.com/user-attachments/assets/c5df834c-9ccc-4b14-8e20-5dbc099332d4" />
<img width="274" height="616" alt="Screenshot 2026-12-15 at 6 27 37 PM" src="https://github.com/user-attachments/assets/2461983a-7dc0-4e78-9d3a-0e7a738149c6" />
<img width="274" height="616" alt="Screenshot 2026-12-15 at 6 27 32 PM" src="https://github.com/user-attachments/assets/fefa2da6-869d-47c1-936d-d71a40a77e20" />
<img width="274" height="616" alt="Screenshot 2026-12-15 at 6 27 15 PM" src="https://github.com/user-attachments/assets/714de71a-154b-4637-97a8-e199782ef9a4" />
<img width="274" height="616" alt="Screenshot 2026-12-15 at 6 26 49 PM" src="https://github.com/user-attachments/assets/775a0dd1-88be-4f0d-b832-4f3401c6cd63" />
<img width="274" height="616" alt="Screenshot 2026-12-15 at 6 27 45 PM" src="https://github.com/user-attachments/assets/745ca85b-f9d8-43ab-8268-c77b2ef22644" />
<img width="274" height="616" alt="Screenshot 2026-12-15 at 6 26 20 PM" src="https://github.com/user-attachments/assets/f81f6cb0-9feb-4a2d-97b2-fad1386afbc1" />
<img width="274" height="616" alt="Screenshot 2026-12-15 at 6 26 14 PM" src="https://github.com/user-attachments/assets/cf7ec553-9f63-40c0-bf13-a617e6f90d1c" />

## Contributors

- **Nathaniel Rivera**
- **Adithe Das**
- **Jonathon Salvador**
- **Daniel Hong**
- **Oscar DeJesus**
  
## Repository

https://github.com/Riiel-edu/HipPopMusicApp
