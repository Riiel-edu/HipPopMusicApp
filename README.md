# HipPop

## Table of Contents

- [Introduction](#introduction)
- [How to Use](#how-to-use)
- [Gallery](#gallery)
- [Contributors](#contributors)

## Introduction

HipPop is a rhythm-game-style music creation app for Android. Instead of just uploading and streaming tracks, users build their own songs and beatmaps from scratch, placing note hits on a beat grid, then play them back as a rhythm game and get scored on their performance.

HipPop also has a full social media layer built around that creation process:

- Add friends, chat, and get notified of activity
- Rate and comment on other users' songs, and climb per-song leaderboards
- Challenge a friend to a Duel — play the same beatmap and compare scores
- Collaborate with a friend on a song in real time, through an invite

Accounts are split into Kids and Adult groups, each only able to see content and users within their own group. The app is built with Kotlin and Jetpack Compose, backed by Firebase (Auth, Firestore, Storage) for accounts, song data, and real-time features.

## How to Use

1. **Set Up:** Clone the repository, configure Firebase, and run the app using Android Studio on an emulator or Android device.
2. **Register/Login:** Create an account or log in. Users are assigned to either the Kids or Adult group.
3. **Find Friends:** Search for users, send friend requests, and chat.
4. **Create Songs:** Use the MySongs tab to create songs and beatmaps from scratch or templates.
5. **Play:** Play songs with beatmaps, earn scores, and compete on leaderboards.
6. **Multiplayer:** Challenge friends in Duels or collaborate on songs.

### Setting Up

There are two ways to set up HipPop to use which depends on if you have an Android device vs. just using Android Studio Emulator. 

If you have an Android Device:

1. Enter the settings app on your device
2. Go to the About device section in settings
3. Go to Software information in the about device section
4. Find your Build number in this tab
5. Click your Build number 7 times to activate developer mode
6. Now go to the developer options tab in settings
7. Turn on USB debugging

For both:

1. Download Android Studio (Rabbit 2 minimum)
2. Clone the GitHub repo
3. Place the Firebase Perms in the app folder

Back to Android Device:

1. Plug your device into the your computer
2. Say yes to allowing USB debugging
3. Run the App and you are good to go

For the Emulator:

1. While in Android Studio go to the Device Manager tab
2. Click add a new device and create a new virutal device
3. Create a Medium Phone for the best experience
4. Run the App and you are good to go

### Logging in, Registering and Notable Accounts

On your first time using the app you will be greeted with the login screen, but on subsequent uses you will already be logged in to the last used account. To log out just click on the settings icon in the top right and scroll all the way down.

When you register a new account you will either be part of the kids, or adult pool. Kid accounts cannot see anything form adult accounts and vice versa.

Notable accounts: 
TEST123, email: test123@email.com, password: TEST123. Has the uploaded songs on this account. Avoid hitting this account when testing moderator features
TEST789, email: test789@email.com, password: TEST789. Moderator account.

### Searching and Friends

### Making, and Publishing Songs and Beatmaps

To create a new song:
1. Go to the MySongs tab on the bottom bar
2. Click the FAB in the bottom right
3. You will get a pop up to create the details of your song, or choose to start from a template

### Playing the Game

If a song has both a music portion and beatmap portion you can play it in the form of a game. Simply click play and you will be presented with the game screen. Try and click the notes when they overlap with white circles as best as you can. For the blue notes tap the bottom of the screen, and for the purple ones hold as long as they persist. After completion you will receive a score, and will be placed on the songs leaderboard. Have fun!

### Multiplayer

To set up a multiplayer session both players need to be friended to one another and have a active chat box between the two. Once both of these criteria are met by clicking the controller icon in the top right of the chat box, the user receive a pop up allowing them to choose between Collab and Duel. If the user chooses either they will be given the choice to choose a song on their MySongs list to use in the duel/collab. After selecting the other user will receive the option to accept, or reject, starting up the multiplayer session immediately after they say yes.

Additionally for collab sessions the user can go directly to editing their song and start up the multiplayer session there. However the caveat for this is the other user must be given the generated collaboration code to join.

## Gallery

## Contributors

Rivera, Nathaniel
