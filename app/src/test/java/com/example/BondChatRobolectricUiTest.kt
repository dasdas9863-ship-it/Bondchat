package com.example

import android.content.Context
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onFirst
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.test.performTextReplacement
import androidx.compose.ui.test.hasScrollToIndexAction
import androidx.test.core.app.ApplicationProvider
import com.example.core.LocalAppSettings
import com.example.core.SampleSeedData
import com.example.core.stringsFor
import com.example.data.model.ChatMessage
import com.example.data.model.ChatRoom
import com.example.data.model.StatusStory
import com.example.data.model.UiState
import com.example.ui.components.BondAppOpeningSplash
import com.example.ui.screens.AuthScreen
import com.example.ui.screens.ChatDetailScreen
import com.example.ui.screens.ChatsTabScreen
import com.example.ui.screens.RentMarketplaceTabScreen
import com.example.ui.theme.BondChatTheme
import com.google.firebase.Timestamp
import java.util.Date
import com.google.firebase.FirebaseApp
import com.google.firebase.FirebaseOptions
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36], qualifiers = "w412dp-h915dp-xxhdpi")
class BondChatRobolectricUiTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @Before
    fun ensureTestFirebaseApp() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        if (FirebaseApp.getApps(context).isEmpty()) {
            FirebaseApp.initializeApp(
                context,
                FirebaseOptions.Builder()
                    .setApplicationId("1:000000000000:android:0000000000000000")
                    .setApiKey("test-api-key")
                    .setProjectId("bondchat-unit-test")
                    .build()
            )
        }
    }

    @Test
    fun appMetadataAndAssetsResolve() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        assertEquals("BondChat", context.getString(R.string.app_name))

        val requiredDrawables = listOf(
            R.drawable.img_fan_ananya_1798206038045,
            R.drawable.img_fan_meera_1798206038441,
            R.drawable.img_fan_rohan_1798206039569,
            R.drawable.img_fan_kabir_1798206040127,
            R.drawable.bondchat_launcher_black_1798206084187
        )
        requiredDrawables.forEach { resId ->
            val drawable = context.getDrawable(resId)
            assertNotNull("Expected drawable resource $resId to resolve", drawable)
        }

        val removedIconId = context.resources.getIdentifier(
            "bondchat_launcher_fg",
            "drawable",
            context.packageName
        )
        assertEquals("Legacy purple icon asset should stay removed", 0, removedIconId)
    }

    @Test
    fun localAppSettingsDefaultsMatchDesignContract() {
        val defaults = LocalAppSettings()
        assertFalse("Default theme must be light (black top + white sheet)", defaults.darkTheme)
        assertFalse("3-step tour must trigger before onboarding completes", defaults.hasCompletedOnboarding)
    }

    @Test
    fun authScreenOmitsRemovedOptionsAndSwitchesTabs() {
        composeTestRule.setContent {
            BondChatTheme {
                AuthScreen(onAuthSuccess = {})
            }
        }
        composeTestRule.waitForIdle()

        // Verify removed options are completely absent from UI
        assertTrue(
            composeTestRule.onAllNodesWithText("Continue with Phone Number", substring = true, ignoreCase = true)
                .fetchSemanticsNodes().isEmpty()
        )
        assertTrue(
            composeTestRule.onAllNodesWithText("Continue as Guest", substring = true, ignoreCase = true)
                .fetchSemanticsNodes().isEmpty()
        )
        assertTrue(
            composeTestRule.onAllNodesWithText("3-Step Tour", substring = true, ignoreCase = true)
                .fetchSemanticsNodes().isEmpty()
        )
        assertTrue(
            composeTestRule.onAllNodesWithText("Splash Styles", substring = true, ignoreCase = true)
                .fetchSemanticsNodes().isEmpty()
        )

        // Verify core Auth providers render & honest transport security label
        composeTestRule.onNodeWithText("Continue with Google").performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithText("Continue with Apple").performScrollTo().assertIsDisplayed()
        assertTrue(
            composeTestRule.onAllNodesWithText("End-to-end private", substring = true, ignoreCase = true)
                .fetchSemanticsNodes().isEmpty()
        )
        composeTestRule.onNodeWithText("Encrypted in transit", substring = true).performScrollTo().assertIsDisplayed()

        // Switch to Create Account tab and confirm copy & confirm-password field render
        composeTestRule.onNodeWithTag("auth_tab_create_account").performScrollTo().performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("auth_confirm_password_input").performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithText("Sign up with Google").performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithText("Sign up with Apple").performScrollTo().assertIsDisplayed()
    }

    @Test
    fun chatsTabScreenRendersHeaderTabsAndRowsAfterShimmer() {
        val sampleChat = ChatRoom(
            id = "chat_1",
            memberUids = listOf("me", "ananya"),
            participantNames = mapOf("me" to "Karan", "ananya" to "Ananya Sharma"),
            groupChat = false,
            lastMessage = "How are you today?",
            lastMessageType = "TEXT",
            lastSenderId = "ananya"
        )

        composeTestRule.mainClock.autoAdvance = false
        composeTestRule.setContent {
            BondChatTheme {
                ChatsTabScreen(
                    strings = stringsFor("en"),
                    currentUserId = "me",
                    currentUserName = "Karan",
                    chatsState = UiState.Success(listOf(sampleChat)),
                    blockedUserIds = emptyList(),
                    onOpenChat = {},
                    onAddFriendByCode = {},
                    onStartQuickChatWithSample = { _, _ -> },
                    onOpenVoiceAi = {},
                    onOpenConcierge = {},
                    onTogglePin = {},
                    onToggleArchive = {},
                    onToggleLock = {}
                )
            }
        }
        composeTestRule.mainClock.advanceTimeBy(700L)
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithText("Home").assertIsDisplayed()
        composeTestRule.onNodeWithText("My status").assertIsDisplayed()
        composeTestRule.onNodeWithText("All").assertIsDisplayed()
        composeTestRule.onNodeWithText("Private").assertIsDisplayed()
        composeTestRule.onNodeWithText("Groups").assertIsDisplayed()
        composeTestRule.onNodeWithText("Requests").assertIsDisplayed()
        composeTestRule.onNodeWithText("Ananya Sharma").assertIsDisplayed()
        composeTestRule.onNodeWithText("How are you today?").assertIsDisplayed()
    }

    @Test
    fun rentMarketplaceTabScreenRendersCategoriesAndBookNow() {
        composeTestRule.setContent {
            BondChatTheme {
                RentMarketplaceTabScreen(
                    strings = stringsFor("en"),
                    currentUserId = "me",
                    listingsState = UiState.Success(SampleSeedData.starterListings),
                    bookingsState = UiState.Success(emptyList()),
                    onBookCompanion = { _, _, _, _, _ -> },
                    onCreateListing = {},
                    onCompleteBooking = {},
                    onChatSeller = { _, _ -> },
                    onReportListing = { _, _ -> },
                    onOpenTerms = {}
                )
            }
        }
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithText("Rent Hub").assertIsDisplayed()
        composeTestRule.onNodeWithText("Categories").assertIsDisplayed()

        // Scroll the vertical listing grid (last scrollable index container; first is Categories LazyRow)
        val scrollableContainers = composeTestRule.onAllNodes(hasScrollToIndexAction())
        val count = scrollableContainers.fetchSemanticsNodes().size
        assertTrue("Expected Rent Hub listing grid to be present", count >= 1)
        if (composeTestRule.onAllNodesWithText("Book Now").fetchSemanticsNodes().isEmpty()) {
            scrollableContainers[count - 1].performScrollToNode(hasTestTag("book_companion_button"))
            composeTestRule.waitForIdle()
        }

        val bookNowNodes = composeTestRule.onAllNodesWithText("Book Now")
        assertTrue("Expected at least one Book Now button on Rent Hub", bookNowNodes.fetchSemanticsNodes().isNotEmpty())
        bookNowNodes.onFirst().performScrollTo().assertIsDisplayed()
    }

    @Test
    fun openingSplashFinishesAutomatically() {
        var finished = false
        composeTestRule.mainClock.autoAdvance = false
        composeTestRule.setContent {
            BondChatTheme {
                BondAppOpeningSplash(
                    autoFinishMs = 600L,
                    onFinish = { finished = true }
                )
            }
        }
        composeTestRule.mainClock.advanceTimeBy(1200L)
        composeTestRule.waitForIdle()
        assertTrue("Expected opening splash to invoke onFinish automatically", finished)
    }

    @Test
    fun homeMyStatusOpensComposerAndShowsActiveCount() {
        var openedMyStatus = false
        var openedLiveAudio = false
        val myActiveStory = StatusStory(
            id = "st_1",
            userId = "me",
            authorName = "Karan",
            content = "Coffee time!",
            expiresAt = Timestamp(Date(System.currentTimeMillis() + 3_600_000L))
        )

        composeTestRule.mainClock.autoAdvance = false
        composeTestRule.setContent {
            BondChatTheme(darkTheme = true) {
                ChatsTabScreen(
                    strings = stringsFor("en"),
                    currentUserId = "me",
                    currentUserName = "Karan",
                    chatsState = UiState.Success(emptyList()),
                    blockedUserIds = emptyList(),
                    statusesState = UiState.Success(listOf(myActiveStory)),
                    onOpenMyStatus = { openedMyStatus = true },
                    onOpenUserStatus = null,
                    onOpenLiveAudioRoom = { openedLiveAudio = true },
                    onOpenChat = {},
                    onAddFriendByCode = {},
                    onStartQuickChatWithSample = { _, _ -> },
                    onOpenVoiceAi = {},
                    onOpenConcierge = {},
                    onTogglePin = {},
                    onToggleArchive = {},
                    onToggleLock = {}
                )
            }
        }
        composeTestRule.mainClock.advanceTimeBy(700L)
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithText("My status (1)").assertIsDisplayed()
        composeTestRule.onNodeWithTag("home_my_status_button").performClick()
        assertTrue("Expected My status to open status composer", openedMyStatus)
        assertFalse("Expected My status NOT to launch Live Audio Room", openedLiveAudio)
    }

    @Test
    fun chatDetailShowsSubtleEditIconAndEditedLabelInDarkTheme() {
        var editedId: String? = null
        var editedText: String? = null
        val chat = ChatRoom(
            id = "chat_edit_test",
            memberUids = listOf("me", "peer"),
            participantNames = mapOf("me" to "Karan", "peer" to "Ananya")
        )
        val recentOwnMessage = ChatMessage(
            id = "msg_recent",
            senderId = "me",
            senderName = "Karan",
            text = "Meet at 6 pm",
            mediaType = "TEXT",
            edited = true,
            createdAt = Timestamp(Date(System.currentTimeMillis() - 30_000L))
        )

        composeTestRule.setContent {
            BondChatTheme(darkTheme = true) {
                ChatDetailScreen(
                    strings = stringsFor("en"),
                    chat = chat,
                    currentUserId = "me",
                    messagesState = UiState.Success(listOf(recentOwnMessage)),
                    wallpaperName = "Default",
                    savedPin = "",
                    onBack = {},
                    onSendMessage = { _, _, _, _, _, _ -> },
                    onReactMessage = { _, _ -> },
                    onToggleStar = {},
                    onDeleteForMe = {},
                    onDeleteForEveryone = {},
                    onTogglePin = {},
                    onToggleLock = {},
                    onToggleMute = {},
                    onSetDisappearing = {},
                    onBlockPeer = {},
                    onReportPeer = { _, _ -> },
                    onStartAudioCall = { _, _ -> },
                    onOpenConcierge = {},
                    onEditMessage = { id, text ->
                        editedId = id
                        editedText = text
                    }
                )
            }
        }
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithText("Edited", substring = true).assertIsDisplayed()
        composeTestRule.onNodeWithTag("edit_message_button_msg_recent").assertIsDisplayed().performClick()
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("editing_message_banner").assertIsDisplayed()
        composeTestRule.onNodeWithTag("chat_save_edit_button").assertIsDisplayed()
        composeTestRule.onNodeWithTag("chat_message_input").performTextReplacement("Meet at 7 pm")
        composeTestRule.onNodeWithTag("chat_save_edit_button").performClick()
        composeTestRule.waitForIdle()

        assertEquals("msg_recent", editedId)
        assertEquals("Meet at 7 pm", editedText)
    }
}
