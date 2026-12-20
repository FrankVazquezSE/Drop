package com.example.drop// STEP 31 (Iteration 31, Kai): the inner screen's camera line-up kept getting lost.
//   - Cover or inner is now told apart by the screen's SHAPE (long side / short side), not by
//     its width in dp. The Fold8's inner screen is only about 608 dp across, just over the old
//     600 dp line, so a bigger Screen zoom (or a moment mid-unfold) made it count as the cover
//     screen, and the two screens' line-ups wrote over each other. Shape doesn't change with
//     zoom or resolution: inner is nearly square (about 1.3), the cover is long (about 1.6).
//     Knob: INNER_SCREEN_MAX_SHAPE.
//   - Both screens' line-ups are kept in memory (DropSettings.lineUps). The drop and the camera
//     gesture spot read the one for the screen THEY are on, and no longer switch the app's
//     arrows over to another screen. Only the Drop app decides which screen the arrows save to.
//   - Logcat (DropTest): "SCREEN: the app is lining up the inner screen (2448 x 1848 px)".
//
// STEP 29 (Iteration 29, Kai): new way to use a notification card.
//   - A plain TAP on a notification card opens its app, the same as tapping it in the
//     notification shade (the notification's own tap action, so a chat opens on that chat,
//     an email on that email). The card goes away. If the app marks its notification as
//     "close when tapped", Drop clears it from the shade too.
//   - A SWIPE DOWN on a message card (one that can be replied to) grows it into the chat
//     card: the history and the reply field. Tap the reply field to type, as before.
//   - A swipe down on a card that isn't a message does nothing (unless it's still a small pill
//     with "Expand: On tap", then it opens into the card, as before).
//   - Swipe up and swipe left/right still close the card, exactly as in 28g.
//   - Unchanged: on the open chat card, the reply field, Mark as read, and a tap anywhere
//     else (opens the chat in its app). Music and system alerts (battery, flashlight...) work
//     as before. A small pill with "Expand: On tap" still opens into the card on a tap.
//   - If an app gives no tap action, Drop opens the app's start screen instead.
// Logcat (DropTest) says "TAP:" with what was opened. The helper is TapOpen (below).
//
// STEP 28d: swipe a notification card left or right to dismiss it, as well as up. The card
// follows your finger sideways and fades; let go past SIDE_SWIPE_DISTANCE (or flick it) and it
// slides away and closes, just like swiping up would (same rules: an alert with "swipe up to
// close" off stays, an open chat closes its reply box). Let go before that and it slides back.
// Not on music (the music pill keeps its own swipes). Knobs: SIDE_SWIPE_DISTANCE,
// SIDE_SWIPE_FLING, SIDE_SWIPE_OUT_MS.
// STEP 28e (Kai's test): only the card moves sideways now. The neck, the loop round the camera
// (or the pour from the top edge) stay put behind the camera; the card lets go of the neck as
// it slides off, then the neck drains back into the camera. (28d moved the whole drop.)
// STEP 28f (Kai): a sideways swipe that closes the card no longer slides it off the screen.
// The card glides back to the middle and goes up into the camera, the same as a swipe up.
// While your finger is on it, only the card follows your finger (28e).
// STEP 28g (Kai): simpler still. The card doesn't move at all while you swipe left or right;
// the swipe is just detected, and a long enough (or quick) one closes the card exactly the
// way a swipe up does. (slideX and liquidDrop's bodyShift stay at 0 now; left in, harmless.)
//
// STEP 28 (Iteration 28): a second drop style, "From the camera". Theme > Card > Drop style:
//   - Pour (default, as in step 26): the black flows down from the top edge of the screen,
//     round the camera, into a bead that grows into the card.
//   - From the camera: everything above the camera's middle line is gone. The drop starts
//     under the camera as a little bump, gathers into the bead and spreads into the same
//     liquid card (same finish, shiny edge and glow). Leaving runs it backwards, back up
//     into the camera. The top of the black hugs the camera with two small round corners,
//     and a plain black dot covers the camera itself, like the classic drop.
// Only upright notification cards change. Sideways (the card slides from the top edge),
// music and "Around the camera" alerts look the same in both styles.
// Knobs: CAMERA_RING, CAMERA_WAIST_BELOW, CAMERA_JOINT, CAMERA_ARRIVE_MS, CAMERA_COVER_EXTRA.
// Needs MainActivity v28b.
// STEP 28b (Kai's test): no more flat cut across the camera. The black is now one full round
// loop all the way round the (round) camera, CAMERA_RING dp of black on every side, so the
// shiny edge runs unbroken over the top. The loop follows the camera's real round shape, not
// the line-up box (it uses the smaller of the line-up's width and height as the camera's
// size). The card sits higher: its top is CAMERA_WAIST_BELOW (3 dp) under the camera instead
// of 8, and the neck flares into it with smaller curves (CAMERA_JOINT) so the loop stays clear.
// Arriving, the loop fills in from its top, drips into the bead and spreads into the card.
//
// STEP 27 (Iteration 27): a way out of the chat reply box. A tester on an S25 Ultra got stuck:
// with the keyboard up, the phone's bottom buttons were gone and the only way out was to send.
// Now any of these closes the reply box without sending (what you typed is kept for next time):
//   - a tap anywhere outside the reply box: the app underneath, or the card (keyboard taps don't count)
//   - Back, once (keyboard up or not)
//   - hiding the keyboard (the keyboard's own down arrow)
//   - swiping the chat card up (it puts the chat away, even while typing)
//   - nothing typed for REPLY_IDLE_SECONDS
// The reply box also no longer uses FLAG_LAYOUT_NO_LIMITS and asks Android to keep the
// navigation bar showing. Logcat (DropTest) says "CHAT:" with keyboard / nav bar state.
// How "tap outside" works: while you type, an invisible full-screen catcher window sits over
// the app but under the keyboard (an "Appear on top" window, which Android always puts under
// the keyboard). A tap on it closes the reply box. The keyboard and the bottom buttons stay on top.
// Knobs: REPLY_IDLE_SECONDS, REPLY_CLOSE_WITH_KEYBOARD.
// STEP 26: the liquid look. A notification card no longer covers the camera. Black flows
// down from the top edge of the screen, wraps round the camera (the "waist"), gathers into a
// bead just under it, and the bead grows into the card, all one shape the whole time. It
// grows and stops (no bounce). Leaving runs it backwards and drains up into the top edge.
// Sideways, the card flows out of the top edge with curved shoulders. Two finishes on
// Theme > Card > Finish: Black gloss (solid black, a shiny wet edge) and Smoked glass.
// The music pill and player are unchanged. "Around the camera" alerts keep the old shape.
// Knobs: LIQUID_*, GLOSS_*, GLASS_*. Needs MainActivity v27.
// STEP 26b: rounder motion (Kai's test). The black now bulges out of the top edge as a round
// bump instead of a flat tab, the bead is a real round drop on the waist (it looked like a
// shovel), and the bead turns into the card by its corners easing from round to the card's
// corners. The black camera cover isn't drawn on its own any more while the liquid arrives.
// STEP 26c: smoother arrival: the three parts (flow down, bead, card) now run as one motion
// that slows down only at the very end (before, it slowed and sped up again between parts,
// which looked like a stutter as it grew into the card). And every notification card shows
// the app's logo on the left with the words beside it, left-aligned: the title in bold on
// top, the message under it. A message card keeps the person's photo, with the app's logo
// as a small badge on it. Knobs: LIQUID_ARRIVE_MS, CARD_APP_ICON, CARD_APP_BADGE.
// STEP 26d: stacking. With the liquid look, more notifications no longer push the card down
// on a long neck. The card stays put, and the waist at the top gets wider with each one
// (LIQUID_STACK_WIDEN each side per notification, up to "Stack size").
// STEP 26p: sideways, the flashlight pill flows from the top edge like the ring mode pill
// (it looked cut off at the top).
// STEP 26o: landscape fixes. The card keeps its round corners as it slides away; the ring
// mode (and other pill alerts) sideways sit at the top like the flashlight instead of
// hanging far down; the music player (when open) and the flashlight-style pills get the
// shiny edge too (upright and the sideways player). drawLiquidFinish has a new edge amount.
// STEP 26m: a pill alert (like the flashlight) that turns off now sinks back into the camera
// as a pill, the same way music does, instead of leaving like a notification card.
// STEP 26l: new defaults from Kai: Card height 77, Landscape card height 60, Corner 20, Widest card 435.
// STEP 26k: the blue ring around the camera is removed (always off, its switch is gone).
// STEP 26j: the edge glow fades in smoothly near the camera instead of stopping sharply.
// STEP 26i: shiny edge back to 26g (all the way round). The soft shine from the middle now
// sits as a soft glow just inside the card's edge instead (EDGE_GLOW_* knobs).
// STEP 26h: the shiny edge goes only around the card, and the inside of the drop stays
// plain black (no soft shine on Black gloss). Smoked glass keeps its shine.
// STEP 26g: the shine is now even on both sides (top to bottom, centred), and the little
// glint on the left curve is gone, so neither side's curve stands out more than the other.
// STEP 26f: no notch where the waist meets the bead (it showed as a bump on the right, where
// the lilac edge light catches it): the little curve there now follows the bead's round edge.
// STEP 26e: Line up moves in 0.25 dp steps too (needs MainActivity v27b), and the waist has
// a little more black round the camera (LIQUID_WAIST_RIM 5, was 3.5) so tiny offsets don't show.
//
// STEP 25: card height that fits. The words and the icon on a notification card now sit in
// the middle of the space under the camera, whatever height you pick, instead of at fixed
// spots (at 60 dp the second line used to hang off the bottom). If two lines don't fit, the
// words shrink a little (down to TEXT_MIN_SCALE); if they still don't fit, the card shows one
// line: "App · title  message", the first part in blue. The icon (or photo) shrinks to fit too.
// Sideways, there's no camera over the card, so the words start near the top edge, and the
// card has its own height: "Landscape card height" on Theme > Card (default 56 dp, upright
// stays 76). Knobs: CARD_TEXT_CAMERA_GAP, CARD_TEXT_BOTTOM, SIDEWAYS_TEXT_TOP, TEXT_MIN_SCALE,
// CARD_LINE_GAP, SIDEWAYS_TEXT_BELOW_CLOCK (sideways, "Keep text below the clock" no longer
// adds height: the clock and battery sit at the sides there, not over the card). Needs MainActivity v26.
//
// STEP 24 PART 4: the music comes back. When a notification goes away and the music is still
// playing, the music pill comes back, even if something took it off the drop in the meantime
// (the music app pausing for a moment when the notification sound played, say). Swipe the
// music away yourself and it stays away until the next song, like before. And a new song
// arriving while a notification card shows now waits under the card (it used to jump on top
// and push the card away). Needs the step 24 Media.kt.
//
// STEP 24 PART 3: scrolling doesn't close the drop. While the drop is arriving, its touch
// area is the whole top strip for a moment, so scrolling an app right then (finger moving up)
// counted as "swipe up" and closed the notification straight away. Now a swipe only counts if
// it starts on the drop (or within DRAG_START_ROOM of it).
//
// STEP 24 PART 2: half-dp line-up. The camera position can now move in 0.5 dp steps (the
// numbers are saved as decimals now; your old whole-dp numbers carry over). Needs
// MainActivity from step24. Helpers: nudgeText() shows 3, 3.5, -0.5 and so on.
//
// STEP 24: touch fix (a tester's S25 Ultra froze while a drop showed). The drop's invisible
// touch window is only meant to cover the whole top strip for a moment while the drop moves,
// then shrink to just the drop. Three things could leave it big, eating every tap there:
// - Samsung phones tell us "the screen changed" very often (the refresh rate going up and
//   down). Each time, the drop forgot it had shrunk, even though nothing moved. Fixed: it only
//   forgets when the screen really changed.
// - Something on the drop that never holds still kept it from ever shrinking. Now a safety
//   net shrinks it to the drop anyway after TOUCH_SAFETY_MS (unless your finger is on it).
//   If the drop can't say where it is, it shrinks to a box around the camera instead.
// - A wrong size from the drop (off the screen, or nothing at all) is never used: the touch
//   window always stays on the screen and never bigger than the drop.
// Logcat (tag DropTest) now says "TOUCH:" each time the touch area changes, with its size.
//
// STEP 23: card banners. When a notification card opens, the animation you picked on
// Theme > Card (Ripple, Rain, Shimmer, Tide, Bubbles or your own GIF/WebP) plays once inside
// the card, under the words, then fades so it's the plain black card again. Not on music.
// The drawing is in CardBanner.kt (new file). Needs MainActivity v24.
//
// STEP 22: second pill styles. The small circle beside the music pill has a choice of 6
// ring styles (Thin ring, Glowing edge, Gauge, Ticks, Fill, Number) and 5 shapes (Float,
// Gooey bridge, Teardrop, Nest, Stretch), picked on Theme > Second pill. Rings now use the
// alert's own color (from its page), except Thin ring, which stays white like before.
// "Keep clear of the right side": if the small circle would reach into the status icons
// (signal, battery), the music pill slides left just enough while it shows (never so far
// that the camera peeks out). Needs MainActivity v23.
// STEP 22b: when the card is open (like the music player), the circle hangs under the card's
// bottom right instead of beside its top, so the shape stays joined to the card.
// STEP 22c: the level fills up smoothly. With the Fill ring, the water moves: two waves roll
// across, tiny bubbles rise, and it sloshes while the level changes. Knobs: FILL_WAVE_MS,
// FILL_WAVES, FILL_WAVE_HEIGHT, FILL_SLOSH_HEIGHT, FILL_RISE_MS, FILL_BUBBLES, FILL_BUBBLE_SPEED.
// STEP 22d: with nothing else showing, volume (and brightness) show as just the small circle,
// budding straight out of the camera's right side, with no card. It goes back into the camera
// when its time is up or you tap it. Phone sideways: the card as before. Knobs:
// SOLO_SIDE_ALERTS, SOLO_SIDE_GAP.
// Knobs: GOOEY_GAP, GOOEY_NECK, TEARDROP_GAP, NEST_OVERLAP, NEST_GAP, STRETCH_GAP, FILL_DARKNESS.
//
// STEP 21: the drop works with the phone turned sideways (landscape), on the cover screen
// and the unfolded screen. Sideways the camera sits on the left or right edge, so the drop
// falls from the middle of the top edge instead, the same way it does upright. It grows out
// of a small black dot there (there's no camera to hide it in), and the blue line-up ring
// doesn't show. Turning the phone while the drop shows moves it there straight away.
// The drop's strip never reaches past the bottom of the screen any more.
// Knobs: SIDEWAYS_TOP, SIDEWAYS_DOT, SIDEWAYS_SHIFT_X (below). Needs the step 21 Gestures.kt.
// STEP 21 PART 2: sideways, music stays on the real camera at the side of the screen. The
// pill stands up along the edge (your left choice above the camera, your right choice below),
// and the second pill buds off underneath. Tap it or pull it away from the edge to open a tall,
// narrow player; swipe it back toward the edge to fold it. Notifications still drop from the
// top centre, and the music pill stays on the camera while they show. No lyrics sideways.
// Knobs: SIDEWAYS_MUSIC_ON_CAMERA, SIDE_MUSIC_*, SIDE_PLAYER_* (below).
// STEP 21 PART 3: the music pill always reaches past the camera, and the player's content
// (like the start of the progress bar) starts clear of it. "Sideways music reach" (Theme >
// Media, live updates & more on Home, needs MainActivity v22 + AlertScreens) adds more to both.
// STEP 21 PART 4: the sideways player's play/pause is smaller and on its own; previous sits
// beside the cover and next beside the heart, in the empty column by the camera.
// STEP 21 PART 7: sideways, a card at the top centre hangs flat from the top edge (only its
// bottom corners are round) and slides straight up when it goes (SIDEWAYS_LIFT_MS).
// PART 8: it also slides down from the top edge when it comes (SIDEWAYS_DROP_MS).
// STEP 21 PART 5: when the music pauses (or goes away), the pill sinks back into the camera,
// upright too, instead of vanishing (sideways: instead of jumping to the top centre).
//
// STEP 20: using the phone no longer puts the drop away.
// - Before, any tap or scroll anywhere on the screen counted as "tap outside" and pulled the
//   whole drop up. Now "Close on: Tap outside" starts off for every alert (Alerts.kt), so a
//   notification stays until its time is up, you swipe it up, or you dismiss it.
// - Closing a notification (tap outside if you switched it on, or swipe up) only lets go of
//   that notification. Anything that stays until closed, like the music pill, stays. Before,
//   it pulled everything up, music too, and the pill only came back with the next song.
//
// STEP 19: the music pill can show "Bars" on a side: little sound bars that bounce while the
// song plays and settle when it's paused (the same as in the app). The pill only redraws for
// them about 30 times a second (BARS_FRAME_MS), so it stays light on the battery.
//
// STEP 18: folding, unfolding or turning the phone while the drop shows (like the music pill)
// moves it to the camera of the screen you're on now. Before, it was only measured when it
// first appeared, so it stayed where the cover screen's camera was (or went off screen) until
// the song paused. It measures again right away and twice more as the screen settles
// (REMEASURE_DELAYS_MS), and the touch area follows it.
//
// STEP 16: camera gestures work while the drop shows (with "While the drop is showing" on in
// the Gestures tab). The drop's touch window sits on top of the camera, so a touch that starts
// on the camera is handed to the gestures instead of the drop. Also: if Accessibility restarts
// while the drop shows, the gestures are told the drop is gone (before, they could stay hidden).
// Needs the step 16 Gestures.kt.
//
// STEP 9 PART 4: while you type, the typing box follows the reply field when the card grows
// (a new message coming in). While a chat is open, anything else that comes in (a new song,
// another notification) waits underneath instead of pushing the chat away. The "+N" count
// no longer counts the music player.
//
// STEP 9 PART 3: a chat you tapped open stays open until you close it (tap outside it,
// swipe it up, ✓✓, or tap it to open the app). Chats.kt now remembers the history.
//
// STEP 9 PART 2: a message first shows as a normal card. Tap it and it grows into the chat
// card: a small window of the chat history, with the reply field under it.
//
// STEP 9: chats. A message (Messages, Discord, ...) opens as a chat card: the sender's photo
// and name, the messages as bubbles (yours on the right), the time, a reply field and a
// "mark as read" button. Tapping the reply field opens a small typing box with the keyboard;
// sending goes through the app's own Reply button. Your reply shows with a little clock
// until the app confirms it. Tapping the rest of the card opens the chat in its app.
//
// STEP 8: the second pill. While the main pill is busy (music, say), short alerts like the
// volume show in a small circle beside it instead of taking the main pill's place. Alerts
// with a level (volume, battery) draw it as a ring around that circle. Two new switches
// (DropSettings.secondPill and progressRing) are on the Look tab.
// Also: when the drop is full, the oldest notification that ISN'T music lets go first, so
// music can never be pushed off by the stack.
//
// STEP 7, PART 7: no more one-frame jump when the next lyric line takes over (see glideFor).
//
// STEP 7, PART 6: lyrics glide without changing size: every line is the same size, and its
// brightness slides along with the glide instead of switching. The "lrclib.net" credit is gone.
//
// STEP 7, PART 5: the pill around the camera appears faster (no time spent "falling").
// Knobs AROUND_SWELL_MS and AROUND_FALL_MS.
//
// STEP 7, PART 4: a drop that holds still.
// - The drop now uses two windows: one that only draws and never moves while the drop shows,
//   and an invisible one on top that catches taps and drags. Only the invisible one shrinks
//   to the drop, so nothing you can see moves when it does. (Before, moving the window that
//   held the drawing made the drop jump sideways now and then.)
// - When Accessibility connects (or disconnects) while something shows, like the music pill,
//   the drop moves to the right windows straight away. Before, music stayed in the old
//   "Appear on top" window for the whole song: see-through, and under the status bar.
//
// STEP 7, PART 3: smoother player.
// - Pulling follows your finger: drag the pill down and the player stretches open under your
//   finger; keep dragging and the lyrics roll out. Let go past halfway and it settles open,
//   before halfway and it springs back. Dragging up does the same in reverse.
// - Lyrics sit in their own rounded panel. The line being sung is at the top in white, the
//   next lines fade out below it, and each new line glides up while the old one fades away.
// - Tap the open player (not a button) to open the music app, like the reference.
//
// STEP 7, PART 2: a drop you can tap on the camera row, and the full music player.
//
// WHAT CHANGED SINCE STEP 7, PART 1
// - Above the status bar: when Drop is switched on in Settings > Accessibility, the drop's
//   window sits ABOVE the clock and status icons (DropAccessibility.kt), so the pill around
//   the camera can be tapped. Without it, the drop works as before, under the status bar.
// - The music player: cover, song and artist, a heart (like), a progress bar you can tap to
//   jump, the times, and shuffle / previous / play-pause / next / repeat.
// - Pull the player down (or tap the little handle at its bottom) and it stretches to show the
//   lyrics, the line being sung in white. Push it up to put them away, and up again to fold
//   it into the pill.
// - Pull the music pill down to open the player, too.
// - An open card also shrinks its window to just the card once it's still, so the rest of the
//   top of the screen keeps working while a notification is showing.
//
// WHAT CHANGED IN STEP 7, PART 1
// - Media & music: the pill can show the song's cover art. Tap it and it opens into a player
//   with the song, a progress bar, and previous / play-pause / next. Tap the player anywhere
//   else (or outside it) to fold it back into the pill.
// - Something that stays up (Close after: Never, like music) stays when a notification drops
//   on top of it: when the notification's time is up, the music pill comes back.
// - While the drop rests as a small pill, the window shrinks to just the pill, so you can tap
//   the rest of the top of the screen as usual. It grows again while it moves or opens.
//
// WHAT CHANGED IN STEP 6, PART 3
// - The small pill is exactly as wide as what's on it (no empty gap, no cut-off names).
// - "Around the camera" (an alert's page > Small pill): instead of falling, the drop spreads
//   sideways into a pill that wraps the camera, with your left choice on one side and your
//   right choice on the other. Flashlight and Media start this way.
//
// (Part 2 notes:)
//
// HOW TO USE THIS FILE
// 1. Open your existing DropOverlay.kt.
// 2. Leave the first "package" line alone. Delete everything below it and paste everything
//    from this file. (If pasting acts up: Edit > Paste Special > Paste as Plain Text.)
//
// HOW IT WORKS (the short version)
// - The listener (NotificationLogger) creates one DropOverlay when Android connects it.
// - DropOverlay asks Android for a small see-through window across the top of the screen,
//   using the "Appear on top" permission, and draws the drop in it.
// - When nothing is showing, the window is hidden and lets every tap through.
//
// WHAT CHANGED SINCE STEP 5
// - Each drop knows which alert it is (Note.alertId) and follows that alert's page:
//   * Expand "Never" or "On tap": the drop falls and becomes a small black pill hanging under
//     the camera, with your left and right choices on it. "On tap": tap the pill to open the
//     card. "Right away": straight to the card, like before.
//   * The icon sits in the shape you picked, in your accent color.
//   * Close after: how long it stays (Never = until you close it).
//   * Close on: "Tap outside" closes it when you tap anywhere outside the drop (even in
//     another app; that tap still reaches the app). "Swipe up" closes it with a flick upwards.
// - Tapping the open card still lets go of the newest one, as before.
// Per-screen position, camera size and the Look knobs work exactly as in step 5.
//
// TUNING KNOBS that stay in code (sizes in dp). The rest are in DropSettings, further down.

import android.app.NotificationManager
import android.app.Notification                                   // STEP 29
import android.app.PendingIntent                                  // STEP 29
import android.content.Intent                                     // STEP 29
import android.service.notification.NotificationListenerService   // STEP 29
import android.content.Context
import android.content.SharedPreferences
import android.graphics.PixelFormat
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.RoundRect   // STEP 26b
import androidx.compose.ui.graphics.asImageBitmap   // STEP 26c
import androidx.core.graphics.drawable.toBitmap     // STEP 26c
import androidx.compose.ui.graphics.PathOperation
import androidx.compose.ui.graphics.Brush   // STEP 26
import androidx.compose.ui.graphics.lerp
import kotlin.math.cos
import kotlin.math.sqrt
import android.hardware.display.DisplayManager
import android.os.Build
import android.os.SystemClock
import android.provider.Settings
import android.util.Log
import android.view.Display
import android.view.Gravity
import android.view.MotionEvent
import android.view.Surface
import android.view.View
import android.widget.FrameLayout
import android.widget.EditText
import android.widget.ImageView
import android.widget.LinearLayout
import android.text.InputType
import android.text.Editable      // STEP 27
import android.text.TextWatcher   // STEP 27
import android.view.KeyEvent
import android.view.inputmethod.EditorInfo
import android.view.inputmethod.InputMethodManager
import android.graphics.drawable.GradientDrawable
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.AnnotatedString   // STEP 25
import androidx.compose.ui.text.buildAnnotatedString   // STEP 25
import androidx.compose.ui.text.withStyle   // STEP 25
import androidx.compose.material.icons.rounded.DoneAll
import androidx.compose.material.icons.rounded.Schedule
import android.view.WindowInsets
import android.view.WindowManager
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.FastOutLinearInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.ui.input.pointer.util.VelocityTracker   // STEP 28d
import androidx.compose.animation.core.LinearOutSlowInEasing
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.Repeat
import androidx.compose.material.icons.rounded.RepeatOne
import androidx.compose.material.icons.rounded.Shuffle
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material.icons.rounded.SkipPrevious
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.runtime.withFrameMillis
import android.os.Handler
import android.os.Looper
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.sin
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import kotlin.math.hypot
import kotlin.math.roundToInt
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.rememberVectorPainter
import androidx.compose.ui.text.TextMeasurer
import kotlinx.coroutines.awaitCancellation
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.snapshotFlow
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleRegistry
import androidx.lifecycle.setViewTreeLifecycleOwner
import androidx.savedstate.SavedStateRegistry
import androidx.savedstate.SavedStateRegistryController
import androidx.savedstate.SavedStateRegistryOwner
import androidx.savedstate.setViewTreeSavedStateRegistryOwner
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.channels.ReceiveChannel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first   // STEP 23
import kotlinx.coroutines.launch

// ---- TUNING KNOBS (dp) ----
private const val CARD_ABOVE_CAMERA = 20f    // how far the card's top edge sits above the camera's centre
private const val PILL_WIDTH_GROWTH = 4f     // how much wider the pill gets for each further notification
private const val PILL_LENGTH_GROWTH = 10f   // how much longer it gets for each further one
private const val PILL_JOINT = 10f           // roundness of the curve where the pill meets the card
private const val WINDOW_BELOW_CAMERA = 440f // height of the drop's strip below the camera (room for the player with lyrics)
// STEP 31: a screen whose long side is less than this many times its short side counts as
// "inner" (Fold8 inner 2448 x 1848 = 1.32, cover 1972 x 1248 = 1.58, normal phones 2 or more).
private const val INNER_SCREEN_MAX_SHAPE = 1.45f
private const val CAMERA_SIZE_DEFAULT = 16    // camera width and height before you change them (dp)
private const val CAMERA_SIZE_MIN = 4         // smallest the camera size buttons go (dp)
private const val CAMERA_SIZE_MAX = 60        // biggest the camera size buttons go (dp)
private const val RING_GAP = 5f               // space between the camera's edge and the blue ring (dp)
private const val PILL_SMALL_HEIGHT = 36f     // the small (collapsed) pill: height
private const val PILL_SMALL_GAP = 8f         // ... hanging: gap between the camera's edge and its top
private const val PILL_SMALL_PADDING = 8f     // ... space inside its ends
private const val PILL_SMALL_SPACE = 14f      // ... hanging: space between the left and right sides
private const val PILL_SMALL_CAMERA_SPACE = 12f // ... around the camera: space each side of the camera
private const val PILL_SMALL_TEXT_MAX = 170f  // ... longest a name on it may get before "..."
private const val PILL_SMALL_ICON = 24f       // ... size of an icon on it
private const val MEDIA_PLAYER_HEIGHT = 212f  // height of the open music player
private const val LYRICS_HEIGHT = 190f        // how much taller it gets when pulled down for lyrics
private const val MEDIA_OPEN_SECONDS = 10     // the open player folds back into the pill after this long (not with lyrics)
private const val SIDE_SWIPE_DISTANCE = 70f   // STEP 28d: how far sideways a swipe must go to close a card (dp)
private const val SIDE_SWIPE_FLING = 900f     // STEP 28d: ... or this fast (dp per second), even if shorter
private const val SIDE_SWIPE_OUT_MS = 180     // STEP 28f: how long the card takes to glide back to the middle as it goes up into the camera
private const val PULL_DOWN_DISTANCE = 36f    // how far down a pull must go to open the player / the lyrics
private const val PULL_OPEN_RANGE = 140f      // dragging the pill this far down opens the player fully (dp)
private const val LYRIC_GLIDE_MS = 450        // how long a new lyric line takes to glide into place
private const val LYRIC_LEAD_MS = 150         // show each line this much before it's sung (feels on time)
private const val WAVE_LENGTH = 18f           // the progress bar's wave: length of one wave (dp)
private const val WAVE_HEIGHT = 2.6f          // ... and how high it goes (dp). 0 = a straight bar
private const val FIT_MARGIN = 6f             // the shrunk window reaches this far around the pill
private const val SWIPE_UP_DISTANCE = 30f     // how far up a flick must go to count as "swipe up"
private const val AROUND_SWELL_MS = 110       // around the camera: how long the drop swells out of the camera
private const val AROUND_FALL_MS = 40         // ... and the pause before it spreads (it doesn't fall)
private const val SIDE_PILL_SIZE = 32f        // the second pill (small circle): how big across (dp)
private const val SIDE_PILL_GAP = 6f          // ... the space between it and the main pill (dp)
private const val SIDE_PILL_SECONDS = 3       // ... how long it stays if its alert has no "Close after"
private const val SIDE_RING_WIDTH = 2.5f      // ... how thick its progress ring is (dp)
// STEP 22: the second pill's shapes (Theme > Second pill). Sizes in dp.
private const val GOOEY_GAP = 10f             // Gooey bridge: space between the pill and the circle
private const val GOOEY_NECK = 3f             // ... how thick the neck is at its thinnest (half, so 3 = 6 dp)
private const val TEARDROP_GAP = 14f          // Teardrop: space for the tail between the pill and the circle
private const val NEST_OVERLAP = 5f           // Nest: how far the circle tucks into the pill's end
private const val NEST_GAP = 3f               // ... the see-through gap around it
private const val STRETCH_GAP = 4f            // Stretch: how far past the pill's old end the alert sits
private const val FILL_DARKNESS = 0.42f       // Fill ring: how bright the "liquid" is (0 = black, 1 = the alert's color)
// STEP 22c: the Fill ring's moving water.
private const val FILL_WAVE_MS = 1800L        // how long one wave takes to roll across (smaller = faster)
private const val FILL_WAVES = 1.2f           // how many waves fit across the circle
private const val FILL_WAVE_HEIGHT = 1.4f     // how tall the waves are when calm (dp)
private const val FILL_SLOSH_HEIGHT = 2.6f    // how much taller they get while the level changes (dp)
private const val FILL_RISE_MS = 900          // how long the water takes to fill up when the circle appears
private const val FILL_BUBBLES = 3            // how many tiny bubbles rise (0 = none)
private const val FILL_BUBBLE_SPEED = 0.6f    // how fast they rise
// STEP 22d: these alerts show only as the small circle beside the camera when nothing else is
// showing (no card at all). Add more ids to the list, like "brightness", to do the same for them.
private val SOLO_SIDE_ALERTS = setOf("volume", "brightness")
private const val SOLO_SIDE_GAP = 1f          // extra space between the camera's edge and the circle (dp)
private const val CHAT_OPEN_SECONDS = 0       // an opened chat closes after this long; 0 = stays until you close it
private const val CHAT_MESSAGES_HEIGHT = 240f // tallest the chat history window may get (dp); older ones are cut off above
private const val CHAT_BUBBLE_MAX = 0.75f     // a message bubble is at most this much of the card's width
private const val CHAT_CARD_PHOTO = 40f       // the photo on a message's normal card, before you tap it (dp)
private const val CHAT_ROW_HEIGHT = 40f       // the reply field and the mark-as-read button (dp)
// STEP 27: ways out of the reply box.
private const val REPLY_IDLE_SECONDS = 60          // the reply box closes after this long with no typing; 0 = never
private const val REPLY_CLOSE_WITH_KEYBOARD = true // hiding the keyboard also closes the reply box
// STEP 25: where the words go on a notification card.
private const val CARD_TEXT_CAMERA_GAP = 1f  // upright: space between the camera's bottom and the words (dp)
private const val SIDEWAYS_TEXT_TOP = 10f    // sideways: how far below the card's top edge the words may start (dp; ~2 dp of the card is off screen)
private const val CARD_TEXT_BOTTOM = 8f      // space kept free under the words, at the card's bottom (dp)
// STEP 26: the liquid look (sizes in dp, times in milliseconds).
private const val LIQUID_WAIST_RIM = 5f   // STEP 26e: was 3.5, a little more forgiving to line up
// (black showing each side of the camera at the waist (with the blue ring on, round the ring instead))
private const val LIQUID_WAIST_BELOW = 8f     // how far under the camera's bottom the card's top starts
private const val LIQUID_SHOULDER = 14f       // how round the curve is where the waist meets the top edge
private const val LIQUID_JOINT = 14f          // how round the curve is where the waist meets the card
private const val LIQUID_BEAD_EXTRA = 6f      // the bead under the camera is this much wider than the waist, each side
private const val LIQUID_TEXT_TOP = 8f        // space between the card's top and the words
private const val LIQUID_STACK_WIDEN = 6f    // STEP 26d: each notification waiting behind the top one widens the waist this much each side (dp)
private const val LIQUID_ARRIVE_MS = 750     // STEP 26c: flowing down, the bead and growing into the card, all in one go
// STEP 28: the "From the camera" drop style.
private const val CAMERA_RING = 5f           // STEP 28b: how much black shows round the camera, all the way round (dp)
private const val CAMERA_WAIST_BELOW = 3f    // STEP 28b: how far under the camera the card's top starts (dp; Pour uses 8)
private const val CAMERA_JOINT = 8f          // STEP 28b: how round the curve is where the loop's neck meets the card (dp; Pour uses 14)
private const val CAMERA_ARRIVE_MS = 620     // how long it takes to bud out of the camera and grow into the card (shorter trip than Pour)
private const val CAMERA_COVER_EXTRA = 1f    // the round black dot over the camera is this much bigger each side (dp), hides tiny line-up gaps
private const val CARD_APP_ICON = 36f         // STEP 26c: the app's logo on a notification card (dp)
private const val CARD_APP_BADGE = 0.42f      // ... on a message card, the logo badge on the photo, this much of the photo's size
private const val GLOSS_RIM_WIDTH = 1.4f      // how thick the shiny edge is
private const val GLOSS_RIM_TOP = 0.55f       // how bright the edge is at the top left (0..1)
private const val GLOSS_RIM_BOTTOM = 0.45f    // ... and the lilac at the bottom right
// STEP 26i: soft glow inside the card's edge. Width = how far in it reaches (dp),
// alpha = brightness of each of the layers (more layers = brighter at the very edge).
private const val EDGE_GLOW_WIDTH = 10f
private const val EDGE_GLOW_LAYERS = 5
private const val EDGE_GLOW_ALPHA = 0.022f
private const val EDGE_GLOW_FADE = 16f   // STEP 26j: dp below the card's top where the glow reaches full strength
private const val GLOSS_SHEEN = 0.06f         // the soft shine inside, top left (0 = none)
private const val GLASS_ALPHA = 0.80f         // Smoked glass: how dark it is (1 = no see-through)
private const val GLASS_SHEEN = 0.10f         // ... its soft shine inside
private const val GLASS_GLOW = 0.08f          // ... the faint glow just inside its edge
private val GLASS_TINT = Color(0xFF0A0E26)    // ... its colour, a deep blue-black
private val LIQUID_LILAC = Color(0xFFC3B1FF)
private const val CARD_LINE_GAP = 1f         // space between the two lines (dp)
private const val SIDEWAYS_TEXT_BELOW_CLOCK = false // sideways, "Keep text below the clock" is skipped (the clock and battery sit at the sides, not over the card). true = use it sideways too
private const val TEXT_MIN_SCALE = 0.8f      // the words shrink to at most this size (0.8 = 80%) before going to one line

private const val BARS_LOOP_MS = 1100L     // STEP 19: one bounce of the pill's sound bars
private const val BARS_FRAME_MS = 33L      // STEP 19: redraw the bars about 30 times a second
private const val BARS_OFFSET = 0.27f      // STEP 19: how out of step the bars are with each other
private val REMEASURE_DELAYS_MS = listOf(300L, 900L)   // STEP 18: measure again as the screen settles
// STEP 21: the phone turned sideways (or upside down). The drop comes from the top centre.
private const val SIDEWAYS_TOP = 18f       // how far down from the top edge the drop's dot sits (dp)
private const val SIDEWAYS_DOT = 12f       // how big the black dot the drop grows out of is (dp)
private const val SIDEWAYS_SHIFT_X = 0f    // move it left (minus) or right (plus) of the centre (dp)
private const val SIDEWAYS_LIFT_MS = 550   // STEP 21 PART 7: how long a sideways card takes to slide up and away
private const val SIDEWAYS_DROP_MS = 550   // STEP 21 PART 8: how long a sideways card takes to slide down into view
// STEP 21 PART 2: music on the camera at the side, when sideways.
private const val SIDEWAYS_MUSIC_ON_CAMERA = true // false = music drops from the top centre like the rest
private const val SIDE_MUSIC_PILL_WIDTH = 36f   // the standing music pill: how wide (dp)
private const val SIDE_MUSIC_PILL_HEIGHT = 110f // ... and how tall (dp)
private const val SIDE_MUSIC_SLOT_GAP = 34f     // ... how far the art and the bars sit from its middle (dp)
private const val SIDE_MUSIC_SLOT_SIZE = 22f    // ... how big the art and the bars are (dp)
private const val SIDE_PLAYER_WIDTH = 150f      // the open player: how wide (dp)
private const val SIDE_PLAYER_HEIGHT = 340f     // ... how tall (dp); it never gets taller than the screen
private const val SIDE_PLAYER_CORNER = 26f      // ... how round its corners are (dp)
private const val SIDE_PLAYER_EDGE_PAD = 26f    // ... space on the camera's side, so nothing sits on the camera (dp)
private const val SIDE_MUSIC_MARGIN = 8f        // closest the pill or player gets to the top or bottom of the screen (dp)
private const val SIDE_MUSIC_PAST_CAMERA = 8f   // STEP 21 PART 3: the pill always reaches at least this far past the camera (dp)
private const val SIDE_PLAY_SIZE = 38f          // STEP 21 PART 4: the play/pause circle in the sideways player (dp across)
private const val DRAG_START_ROOM = 12f        // STEP 24 PART 3: a swipe must start on the drop or this close to it (dp)
private const val TOUCH_SAFETY_MS = 2500L       // STEP 24: longest the touch window may stay big before the safety net shrinks it
private const val TOUCH_FALLBACK_WIDTH = 360f   // STEP 24: last resort, no drop size known: box around the camera, this wide (dp)
private const val TOUCH_FALLBACK_BELOW = 150f   // STEP 24: ... reaching this far below the camera (dp)
private const val SIDE_SKIP_SIZE = 26f          // STEP 21 PART 4: previous / next in the column by the camera (dp)
private const val SIDE_PLAYER_PAST_CAMERA = 14f // STEP 21 PART 3: the player's content starts at least this far past the camera (dp)
private const val LOG_TAG = "DropTest"

// ---------------------------------------------------------------------------------------
// Knobs: settings you can change on the app's Settings screen. Each one is saved on the phone
// under its "key". To change a starting value, change "default" (it's used until you move
// the slider, and again after "Reset to defaults").
// ---------------------------------------------------------------------------------------

// A number with a slider.
class IntKnob(
    val key: String,     // its name in the saved settings
    val label: String,   // shown on the Settings screen
    val unit: String,    // shown after the number
    val default: Int,
    val min: Int,
    val max: Int,
    val help: String     // the small text under the slider
) {
    val state = MutableStateFlow(default)
    val value: Int get() = state.value
}

// An on/off switch.
class SwitchKnob(
    val key: String,
    val label: String,
    val default: Boolean,
    val help: String
) {
    val state = MutableStateFlow(default)
    val value: Boolean get() = state.value
}

// An app that sent a notification Drop showed. popsUp = Samsung still shows its own banner
// for it too (Android rates it "high" importance; turning Pop-up off lowers that).
data class SeenApp(val pkg: String, val name: String, val popsUp: Boolean)

// ---------------------------------------------------------------------------------------
// Everything Drop remembers, shared by the app screens, the listener and the drop.
// ---------------------------------------------------------------------------------------
object DropSettings {
    const val COVER = "cover"
    const val INNER = "inner"

    private var prefs: SharedPreferences? = null

    // ---- Knobs on the Settings screen (the same for both screens) ----
    val enabled = SwitchKnob(
        "enabled", "Drop is on", true,
        "Off = Drop ignores new notifications. Sample still works."
    )
    val showSeconds = IntKnob(
        "show_seconds", "Stays open for", "s", 5, 2, 15,
        "How long the drop stays open after the newest notification."
    )
    val cardHeight = IntKnob(
        "card_height", "Card height", "dp", 77, 60, 120,   // STEP 26l: was 76
        "How tall the notification card is, with the phone upright. The words move to the " +
            "middle, and go to one line if it's very short."
    )
    // STEP 25: the card that slides down from the top centre with the phone sideways.
    val cardHeightSide = IntKnob(
        "card_height_side", "Landscape card height", "dp", 60, 40, 120,   // STEP 26l: was 56
        "How tall the card is with the phone sideways (there's no camera over it, so it can be " +
            "shorter). Turn the phone sideways to see the sample on the real drop."
    )
    val cardCorner = IntKnob(
        "card_corner", "Corner roundness", "dp", 20, 0, 40,   // STEP 26l: was 22
        "0 = square corners. Big numbers make it a capsule."
    )
    val cardMaxWidth = IntKnob(
        "card_max_width", "Widest card", "dp", 435, 240, 600,   // STEP 26l: was 380
        "Matters most on the big inner screen. On the cover screen the card stops at 85% of the screen anyway."
    )
    val maxExtra = IntKnob(
        "max_extra", "Stack size", "", 5, 0, 9,
        "How many more notifications the drop holds behind the newest one. 0 = one at a time."
    )
    val pillWidth = IntKnob(
        "pill_width", "Pill width", "dp", 30, 20, 60,
        "The pill on top of the card when notifications stack up. It never gets thinner than the camera ring."
    )
    val pillLength = IntKnob(
        "pill_length", "Pill length", "dp", 18, 8, 40,
        "How far the card is pushed down when a second notification arrives."
    )
    // STEP 21: sideways, how far the music pill and player reach past the camera.
    val sideReach = IntKnob(
        "side_reach", "Sideways music reach", "dp", 6, 0, 40,
        "With the phone sideways, how far the music pill and player reach past the camera. " +
            "Raise it if the pill doesn't fully cover the camera."
    )
    val skipSilent = SwitchKnob(
        "skip_silent", "Ignore silent notifications", true,
        "Silent ones (no sound, no banner) stay in the shade and don't drop."
    )
    val showRing = SwitchKnob(
        "show_ring", "Blue ring around the camera", true,
        "The blue ring should be visible around the camera."
    )
    val textBelowStatusBar = SwitchKnob(
        "text_below_status_bar", "Keep text below the clock", true,
        "Android draws the clock and battery on top of the drop. This pushes the text below them."
    )
    val secondPill = SwitchKnob(
        "second_pill", "Show second pill", true,
        "While the main pill is busy (like music), short alerts such as volume show in a small circle beside it. " +
            "With nothing else showing, volume and brightness show as just the small circle beside the camera."
    )
    val progressRing = SwitchKnob(
        "progress_ring", "Show progress as a ring", true,
        "Alerts with a level, like volume or battery, draw it as a ring around the small circle."
    )
    // STEP 22: the second pill's ring style and shape (no slider: picked from chips on the
    // Theme tab), and how far it stays from the right side of the screen.
    val ringStyle = IntKnob(
        "ring_style", "Ring style", "", RING_FILL, 0, RING_NAMES.size - 1,
        "How the level (like 68%) shows on the small circle."
    )
    val pillShape = IntKnob(
        "pill_shape", "Shape", "", SHAPE_GOOEY, 0, SHAPE_NAMES.size - 1,
        "How the small circle sits next to the main pill."
    )
    // STEP 23: the card banner (picked from chips on Theme > Card, see CardBanner.kt), and how
    // dark your own picture gets behind the words.
    val cardBanner = IntKnob(
        "card_banner", "Card animation", "", BANNER_RIPPLE, 0, BANNER_NAMES.size - 1,
        "Plays once when a card opens, then settles to the plain black card."
    )
    val bannerDarken = IntKnob(
        "banner_darken", "Darken behind text", "%", 45, 0, 90,
        "Your own banner gets darker behind the words so they stay easy to read."
    )
    // STEP 26: the card's finish (picked from chips on Theme > Card).
    val cardFinish = IntKnob(
        "card_finish", "Finish", "", FINISH_GLOSS, 0, FINISH_NAMES.size - 1,
        "How the drop's surface looks."
    )
    // STEP 28: the drop style (picked from chips on Theme > Card).
    val dropStyle = IntKnob(
        "drop_style", "Drop style", "", DROP_STYLE_POUR, 0, DROP_STYLE_NAMES.size - 1,
        "How a notification arrives: poured from the top edge, or budding out from under the camera."
    )
    val keepClear = IntKnob(
        "keep_clear", "Keep clear of the right side", "dp", 64, 0, 160,
        "The small circle never reaches closer than this to the right edge, so it stays off " +
            "your signal and battery icons. If it would, the music pill slides left a little."
    )

    // On Media & music's page (not on the Settings screen).
    val lyrics = SwitchKnob(
        "lyrics", "Lyrics", true,
        "Pull the player down to see the words. Drop sends the song's name, artist and album " +
            "to lrclib.net, a free lyrics site, to find them. Nothing else is sent."
    )

    // The order they appear on the Settings screen.
    val intKnobs = listOf(showSeconds, cardHeight, cardHeightSide, cardCorner, cardMaxWidth, maxExtra, pillWidth, pillLength, sideReach, ringStyle, pillShape, keepClear, cardBanner, bannerDarken, cardFinish, dropStyle)   // STEP 28: dropStyle
    val switchKnobs = listOf(skipSilent, showRing, textBelowStatusBar, secondPill, progressRing)

    // ---- Other things Drop remembers ----
    val setupDone = MutableStateFlow(false)
    val setupStep = MutableStateFlow(0)   // which setup page you're on, kept if Drop closes on a fold
    val seenApps = MutableStateFlow<List<SeenApp>>(emptyList())

    // Which screen the numbers below belong to right now.
    val screen = MutableStateFlow(COVER)

    // How far to move the drop from where Android says the camera is (dp), on the screen
    // above, counted with the phone held upright. + = right / down.
    // (STEP 24 PART 2: decimals now, so it can move half a dp at a time.)
    val offsetX = MutableStateFlow(0f)
    val offsetY = MutableStateFlow(0f)

    // How big the camera is on that screen (dp), with the phone held upright.
    val cameraWidth = MutableStateFlow(CAMERA_SIZE_DEFAULT)
    val cameraHeight = MutableStateFlow(CAMERA_SIZE_DEFAULT)

    // STEP 31: both screens' saved line-ups, so the drop can use the one for the screen it's
    // on without changing which screen the app's arrows are working on.
    val lineUps = MutableStateFlow(mapOf(COVER to LineUp(), INNER to LineUp()))
    fun lineUpFor(name: String): LineUp = lineUps.value[name] ?: LineUp()

    // STEP 31: the screen the drop itself is on right now (set by the drop when it measures).
    val dropScreen = MutableStateFlow(COVER)

    // STEP 31: cover or inner, from the SHAPE of the whole screen (pixels, any way round).
    // Shape stays the same whatever the Screen zoom, resolution or rotation.
    fun screenFor(widthPx: Float, heightPx: Float): String {
        val long = maxOf(widthPx, heightPx)
        val short = minOf(widthPx, heightPx)
        if (short <= 0f) return COVER
        return if (long / short < INNER_SCREEN_MAX_SHAPE) INNER else COVER
    }

    fun load(context: Context) {
        if (prefs != null) return
        val p = context.applicationContext.getSharedPreferences("drop_settings", Context.MODE_PRIVATE)
        prefs = p
        // One time only: step 3 had a single nudge for both screens. Start both screens from it.
        if (p.contains("offset_x") && !p.contains("cover_x")) {
            val x = p.getInt("offset_x", 0)
            val y = p.getInt("offset_y", 0)
            p.edit()
                .putInt("cover_x", x).putInt("cover_y", y)
                .putInt("inner_x", x).putInt("inner_y", y)
                .remove("offset_x").remove("offset_y")
                .apply()
        }
        readAll()   // STEP 31: both screens

        // The knobs, setup, and the apps seen so far.
        for (k in intKnobs) k.state.value = p.getInt(k.key, k.default).coerceIn(k.min, k.max)
        for (k in switchKnobs + enabled + lyrics) k.state.value = p.getBoolean(k.key, k.default)
        setupDone.value = p.getBoolean("setup_done", false)
        setupStep.value = p.getInt("setup_step", 0)
        seenApps.value = p.getStringSet("seen_apps", emptySet()).orEmpty()
            .mapNotNull { line ->
                val parts = line.split('\t')
                if (parts.size == 3) SeenApp(parts[0], parts[1], parts[2] == "1") else null
            }
            .sortedBy { it.name.lowercase() }
    }

    fun set(knob: IntKnob, value: Int) {
        val v = value.coerceIn(knob.min, knob.max)
        if (knob.state.value == v) return
        knob.state.value = v
        prefs?.edit()?.putInt(knob.key, v)?.apply()
    }

    fun set(knob: SwitchKnob, on: Boolean) {
        knob.state.value = on
        prefs?.edit()?.putBoolean(knob.key, on)?.apply()
    }

    // Puts every slider and switch on the Settings screen back to its default.
    // (Doesn't touch the camera position/size or "Drop is on".)
    fun resetKnobs() {
        for (k in intKnobs) set(k, k.default)
        for (k in switchKnobs) set(k, k.default)
    }

    fun setSetupDone(done: Boolean) {
        setupDone.value = done
        prefs?.edit()?.putBoolean("setup_done", done)?.apply()
    }

    fun setSetupStep(step: Int) {
        setupStep.value = step
        prefs?.edit()?.putInt("setup_step", step)?.apply()
    }

    // Called by the listener for each notification Drop shows, with how important Android
    // rates it. HIGH (or more) means Samsung will also show its own pop-up banner for it.
    fun noteApp(pkg: String, name: String, importance: Int) {
        if (importance < 0) return   // couldn't tell
        val popsUp = importance >= NotificationManager.IMPORTANCE_HIGH
        val old = seenApps.value
        val existing = old.find { it.pkg == pkg }
        if (existing != null && existing.popsUp == popsUp && existing.name == name) return
        val updated = (old.filter { it.pkg != pkg } + SeenApp(pkg, name, popsUp))
            .sortedBy { it.name.lowercase() }
        seenApps.value = updated
        prefs?.edit()
            ?.putStringSet(
                "seen_apps",
                updated.map { "${it.pkg}\t${it.name}\t${if (it.popsUp) "1" else "0"}" }.toSet()
            )
            ?.apply()
    }

    // Same, for an app already in the list (used when you change an app's settings).
    fun updateApp(pkg: String, importance: Int) {
        val existing = seenApps.value.find { it.pkg == pkg } ?: return
        noteApp(pkg, existing.name, importance)
    }

    // Switches the numbers over to the given screen's saved ones.
    // STEP 31: only the Drop app calls this now (for its arrows). The drop and the gesture spot
    // use lineUpFor() instead, so they can't move the arrows to another screen mid-line-up.
    fun useScreen(name: String) {
        if (screen.value == name) return
        screen.value = name
        showCurrent()
        Log.i(LOG_TAG, "SCREEN: the app is lining up the $name screen")
    }

    // STEP 24 PART 2: dx, dy can be halves (0.5). Kept to exact halves so they never drift.
    // STEP 26e: quarters now (0.25), kept to exact quarters.
    fun nudge(dx: Float, dy: Float) {
        offsetX.value = ((offsetX.value + dx) * 4f).roundToInt() / 4f
        offsetY.value = ((offsetY.value + dy) * 4f).roundToInt() / 4f
        save()
    }

    // Makes the camera wider/narrower (dw) or taller/shorter (dh), in dp.
    fun resize(dw: Int, dh: Int) {
        cameraWidth.value = (cameraWidth.value + dw).coerceIn(CAMERA_SIZE_MIN, CAMERA_SIZE_MAX)
        cameraHeight.value = (cameraHeight.value + dh).coerceIn(CAMERA_SIZE_MIN, CAMERA_SIZE_MAX)
        save()
    }

    // Resets only the screen you're on: position and camera size.
    fun reset() {
        offsetX.value = 0f
        offsetY.value = 0f
        cameraWidth.value = CAMERA_SIZE_DEFAULT
        cameraHeight.value = CAMERA_SIZE_DEFAULT
        save()
    }

    // STEP 31: reads both screens' saved line-ups.
    private fun readAll() {
        val p = prefs ?: return
        lineUps.value = listOf(COVER, INNER).associateWith { s ->
            // STEP 24 PART 2: saved as decimals under new names ("_xf", "_yf"). If they aren't
            // there yet, the old whole-dp numbers are used, so your line-up isn't lost.
            LineUp(
                x = if (p.contains("${s}_xf")) p.getFloat("${s}_xf", 0f) else p.getInt("${s}_x", 0).toFloat(),
                y = if (p.contains("${s}_yf")) p.getFloat("${s}_yf", 0f) else p.getInt("${s}_y", 0).toFloat(),
                w = p.getInt("${s}_w", CAMERA_SIZE_DEFAULT),
                h = p.getInt("${s}_h", CAMERA_SIZE_DEFAULT)
            )
        }
        showCurrent()
    }

    // STEP 31: puts the app's screen's numbers on the arrows.
    private fun showCurrent() {
        val l = lineUpFor(screen.value)
        offsetX.value = l.x
        offsetY.value = l.y
        cameraWidth.value = l.w
        cameraHeight.value = l.h
    }

    private fun save() {
        val s = screen.value
        // STEP 31: the drop sees the change straight away.
        lineUps.value = lineUps.value + (s to LineUp(offsetX.value, offsetY.value, cameraWidth.value, cameraHeight.value))
        prefs?.edit()
            ?.putFloat("${s}_xf", offsetX.value)   // STEP 24 PART 2
            ?.putFloat("${s}_yf", offsetY.value)
            ?.putInt("${s}_w", cameraWidth.value)
            ?.putInt("${s}_h", cameraHeight.value)
            ?.apply()
    }
}

// STEP 31: one screen's camera line-up: nudge (dp, phone upright) and camera size (dp).
data class LineUp(
    val x: Float = 0f,
    val y: Float = 0f,
    val w: Int = CAMERA_SIZE_DEFAULT,
    val h: Int = CAMERA_SIZE_DEFAULT
)

// ---------------------------------------------------------------------------------------
// Turning between "the screen as you see it now" and "the screen held upright".
// Android calls held upright rotation 0. ROTATION_90 means the phone was turned a quarter
// to the left (its top is now on the left), ROTATION_270 a quarter to the right.
// w and h are the screen's width and height as you see it now, in pixels.
// ---------------------------------------------------------------------------------------

// A point on the screen as you see it -> the same point with the phone upright.
fun toUpright(point: Offset, rotation: Int, w: Float, h: Float): Offset = when (rotation) {
    Surface.ROTATION_90 -> Offset(h - point.y, point.x)
    Surface.ROTATION_180 -> Offset(w - point.x, h - point.y)
    Surface.ROTATION_270 -> Offset(point.y, w - point.x)
    else -> point
}

// A point with the phone upright -> where it is on the screen as you see it.
fun fromUpright(point: Offset, rotation: Int, w: Float, h: Float): Offset = when (rotation) {
    Surface.ROTATION_90 -> Offset(point.y, h - point.x)
    Surface.ROTATION_180 -> Offset(w - point.x, h - point.y)
    Surface.ROTATION_270 -> Offset(w - point.y, point.x)
    else -> point
}

// An arrow tap as you see it (dx, dy) -> the same move with the phone upright.
// STEP 24 PART 2: the same for half-dp moves.
fun moveToUpright(dx: Float, dy: Float, rotation: Int): Pair<Float, Float> = when (rotation) {
    Surface.ROTATION_90 -> Pair(-dy, dx)
    Surface.ROTATION_180 -> Pair(-dx, -dy)
    Surface.ROTATION_270 -> Pair(dy, -dx)
    else -> Pair(dx, dy)
}

// STEP 24 PART 2: a line-up number as text: 3, 3.5, -0.5 (no ".0" on whole numbers).
fun nudgeText(v: Float): String =
    if (v == v.toInt().toFloat()) v.toInt().toString() else v.toString()

fun moveToUpright(dx: Int, dy: Int, rotation: Int): Pair<Int, Int> = when (rotation) {
    Surface.ROTATION_90 -> Pair(-dy, dx)
    Surface.ROTATION_180 -> Pair(-dx, -dy)
    Surface.ROTATION_270 -> Pair(dy, -dx)
    else -> Pair(dx, dy)
}

// ---------------------------------------------------------------------------------------
// The floating window that holds the drop.
// ---------------------------------------------------------------------------------------
// What the drawing asks for when you tap a chat's reply field: which chat, the hint, and
// where the field is (screen pixels).
class ReplyAsk(
    val key: String, val hint: String, val left: Float, val top: Float, val right: Float, val bottom: Float,
    val moveOnly: Boolean = false   // true = only move a box that's already open
)

// STEP 29: opens the app of the notification card you tapped, the way tapping it in the
// notification shade does. Tries, in order: the notification's own tap action (asked fresh
// from Android, so it's the latest one), the chat's saved tap action (Chats.kt), and last the
// app's start screen. Returns true if something was opened.
object TapOpen {
    // The notification listener (NotificationLogger). DropOverlay sets it when it starts.
    var listener: NotificationListenerService? = null

    fun open(context: Context, key: String): Boolean {
        val l = listener
        val sbn = try {
            l?.getActiveNotifications(arrayOf(key))?.firstOrNull()
        } catch (e: Exception) {
            null
        }
        val pi = sbn?.notification?.contentIntent
        if (sbn != null && pi != null) {
            try {
                send(context, pi)
                Log.i(LOG_TAG, "TAP: opened ${sbn.packageName} with the notification's own tap action")
                // Like the shade: a notification that closes when tapped is cleared.
                if ((sbn.notification.flags and Notification.FLAG_AUTO_CANCEL) != 0) {
                    try {
                        l?.cancelNotification(key)
                    } catch (e: Exception) {
                        // Not connected right now: it just stays in the shade.
                    }
                }
                return true
            } catch (e: Exception) {
                Log.i(LOG_TAG, "TAP: the notification's tap action didn't work: $e")
            }
        }
        if (Chats.open(context, key)) {
            Log.i(LOG_TAG, "TAP: opened the chat with its saved tap action")
            return true
        }
        // Last try: the app's start screen. (A notification's key looks like
        // "0|com.app.name|12|tag|10123", so the app's name is the second part.)
        val pkg = sbn?.packageName ?: key.split("|").getOrNull(1) ?: return false
        return try {
            val launch = context.packageManager.getLaunchIntentForPackage(pkg) ?: return false
            launch.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            context.startActivity(launch)
            Log.i(LOG_TAG, "TAP: no tap action, opened $pkg's start screen")
            true
        } catch (e: Exception) {
            Log.i(LOG_TAG, "TAP: couldn't open $pkg: $e")
            false
        }
    }

    private fun send(context: Context, pi: PendingIntent) {
        if (Build.VERSION.SDK_INT >= 34) {
            // Android 14+ asks the sender to say it's fine if this opens something.
            val options = android.app.ActivityOptions.makeBasic()
                .setPendingIntentBackgroundActivityStartMode(
                    android.app.ActivityOptions.MODE_BACKGROUND_ACTIVITY_START_ALLOWED
                )
            pi.send(context, 0, null, null, null, null, options.toBundle())
        } else {
            pi.send(context, 0, null)
        }
    }
}

class DropOverlay(private val service: Context) {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main)

    // News waits here until the drop's drawing code picks it up, so nothing is lost while
    // the window is being created.
    private val inbox = Channel<DropEvent>(Channel.UNLIMITED)

    private val owner = OverlayOwner()
    private val mainThread = Handler(Looper.getMainLooper())
    private var windowManager: WindowManager? = null   // the one that holds the drop's windows
    private var windowContext: Context? = null          // used to measure the screen
    private var measureManager: WindowManager? = null
    // The accessibility service the windows were added with (null = "Appear on top" windows).
    private var addedVia: DropAccessibility? = null
    // Accessibility was switched on or off while the drop was showing: swap windows once it's done.
    private var swapWhenIdle = false
    // true = accessibility windows (above the status bar). Android trusts those completely.
    // false = "Appear on top" windows: Android fades a window like that if it lets taps pass
    // through, so then the drawing window takes taps itself while the drop shows.
    private var trusted = false
    // The drops showing right now (newest first), so they can be moved to new windows.
    private var shownNotes: List<Note> = emptyList()
    // The kind of windows in use, and the context they were made with (for the reply box).
    private var windowCtx: Context? = null
    private var windowType = 0
    // The reply box (a third, small window with a real text field, so the keyboard works),
    // and which chat it's for.
    private var replyView: View? = null
    private var replyKey: String? = null
    // STEP 27: the text field inside the reply box, what you typed but didn't send (per chat),
    // whether the keyboard has shown yet, and the two timers that can close the box.
    private var replyField: EditText? = null
    private val replyDrafts = HashMap<String, String>()
    private var keyboardSeen = false
    private val replyIdle = Runnable {
        Log.i(LOG_TAG, "CHAT: nothing typed for $REPLY_IDLE_SECONDS s, closing the reply box")
        closeReply(null)
    }
    private val keyboardGone = Runnable {
        val v = replyView ?: return@Runnable
        val still = v.rootWindowInsets?.isVisible(WindowInsets.Type.ime()) ?: false
        if (!still) {
            Log.i(LOG_TAG, "CHAT: keyboard hidden, closing the reply box")
            closeReply(null)
        }
    }

    // TWO WINDOWS, so the drop never jumps:
    // - The drawing window: a see-through strip across the top that only draws. It never takes
    //   taps and never moves while the drop shows, so the drop can't jump around in it.
    // - The touch window: invisible, on top. It catches taps and drags on the drop and hands
    //   them to the drawing. While the drop is still, it shrinks to just around the drop, so
    //   taps everywhere else reach the app (or status bar) underneath. Moving an invisible
    //   window can't make anything jump.
    private var view: View? = null              // the drawing window's content
    private var composeView: View? = null       // the drawing itself
    private var params: WindowManager.LayoutParams? = null
    private var touchView: View? = null         // the touch window's (empty) content
    private var touchParams: WindowManager.LayoutParams? = null
    private var active = false
    // STEP 24: true while a finger is on the touch window (the safety net waits for it to lift).
    private var fingerDown = false
    // STEP 24: asks the drawing where the drop is right now (screen pixels), or null.
    private var boundsNow: (() -> FloatArray?)? = null
    // STEP 24: the safety net. If the touch window is still big after TOUCH_SAFETY_MS, shrink it.
    private val touchSafety = Runnable { safetyShrink() }

    // Where the drop hangs from (camera + this screen's nudge), in pixels from the top-left of
    // the screen as you see it, and where the status bar ends. Worked out each time the drop
    // opens, and again whenever you nudge.
    private val camera = mutableStateOf(Offset.Zero)
    private val statusBarBottom = mutableFloatStateOf(0f)
    // How wide the screen is (pixels). windowLeft stays 0: the drawing window never moves.
    private val screenWidth = mutableFloatStateOf(0f)
    private val windowLeft = mutableFloatStateOf(0f)
    private var fitted = false

    // STEP 21: true while the phone is turned (sideways or upside down): the drop comes from
    // the top centre and the line-up ring is hidden.
    private val turned = mutableStateOf(false)
    // STEP 21 PART 2: where the real camera is while turned (screen pixels, nudge included),
    // and which edge it's on: -1 = left edge, 1 = right edge, 0 = not on a side edge.
    private val sideCamera = mutableStateOf(Offset.Zero)
    private val sideEdge = mutableIntStateOf(0)

    // The camera's size (dp) as you see it now: width and height swap when the phone is sideways.
    private val cameraSize = mutableStateOf(Size(CAMERA_SIZE_DEFAULT.toFloat(), CAMERA_SIZE_DEFAULT.toFloat()))

    // What Android told us about the screen the last time the drop opened.
    private class Measured(
        val upright: Offset,   // the camera, with the phone upright (pixels)
        val rotation: Int,     // how the phone is turned
        val width: Float,      // screen size as you see it (pixels)
        val height: Float,
        val density: Float     // pixels per dp
    )
    private var measured: Measured? = null

    // STEP 18: the screen changed (folded, unfolded, turned): measure again if something shows.
    private val displayListener = object : DisplayManager.DisplayListener {
        override fun onDisplayAdded(displayId: Int) {}
        override fun onDisplayRemoved(displayId: Int) {}
        override fun onDisplayChanged(displayId: Int) {
            if (displayId != Display.DEFAULT_DISPLAY) return
            mainThread.removeCallbacks(remeasureNow)
            remeasureNow.run()
            for (wait in REMEASURE_DELAYS_MS) mainThread.postDelayed(remeasureNow, wait)
        }
    }
    private val remeasureNow = Runnable { remeasure() }

    private fun remeasure() {
        if (!active) return
        val p = params ?: return
        val tp = touchParams ?: return
        val before = measured
        // STEP 24: measure without forgetting that the touch window has shrunk. (Samsung says
        // "the screen changed" whenever the refresh rate changes; before, each one made the drop
        // forget, and the touch window could end up big.)
        measureScreen(p)
        val after = measured ?: return
        if (before != null && before.width == after.width && before.height == after.height &&
            before.rotation == after.rotation && before.upright == after.upright
        ) return
        fitted = false
        val m = after
        p.height = stripHeight(m)
        // The touch window goes back to the full strip; it shrinks to the drop again once
        // the drop has settled in its new place.
        tp.x = 0
        tp.width = WindowManager.LayoutParams.MATCH_PARENT
        tp.height = p.height
        update(view, p)
        update(touchView, tp)
        armSafety()
        Log.i(LOG_TAG, "OVERLAY: screen changed while the drop showed, moved it to the camera")
    }

    fun start() {
        TapOpen.listener = service as? NotificationListenerService   // STEP 29
        service.getSystemService(DisplayManager::class.java)?.registerDisplayListener(displayListener, mainThread)
        scope.launch {
            DropFeed.events.collect { event ->
                if (event is DropEvent.Posted && !ensureWindow()) {
                    Log.i(LOG_TAG, "OVERLAY: can't show the drop. 'Appear on top' is off for Drop.")
                    return@collect
                }
                if (view != null) inbox.trySend(event)
            }
        }
        // Accessibility switched on or off: move the drop to the right kind of window.
        scope.launch {
            DropAccessibility.current.collect { a ->
                if (view == null || a === addedVia) return@collect
                // Switched on or off: move to the right kind of windows straight away. (When it's
                // switched off, Android has already taken its windows away.) Anything showing,
                // like the music pill, comes back in the new windows. Before, a drop that never
                // ends, like music, stayed in the old windows.
                val saved = if (active) shownNotes else emptyList()
                removeWindow()
                if (saved.isNotEmpty()) {
                    mainThread.post {
                        if (ensureWindow()) {
                            for (note in saved.asReversed()) inbox.trySend(DropEvent.Posted(note))
                        }
                    }
                }
            }
        }
        // A nudge or size change while the drop is open shows straight away.
        // STEP 31: watches the saved line-ups (both screens), not the app's arrows.
        scope.launch {
            DropSettings.lineUps.collect { if (active) place(updateWindow = true) }
        }
    }

    fun stop() {
        if (TapOpen.listener === service) TapOpen.listener = null   // STEP 29
        service.getSystemService(DisplayManager::class.java)?.unregisterDisplayListener(displayListener)
        mainThread.removeCallbacks(remeasureNow)
        scope.cancel()
        removeWindow()
        owner.stop()
    }

    // Takes the drop's windows away (they're made again when the next drop arrives).
    private fun removeWindow() {
        hideReply()
        for (v in listOf(touchView, view)) {
            v ?: continue
            try {
                windowManager?.removeView(v)
            } catch (e: Exception) {
                // Already gone. Nothing to do.
            }
        }
        mainThread.removeCallbacks(touchSafety)   // STEP 24
        fingerDown = false
        boundsNow = null
        view = null
        composeView = null
        params = null
        touchView = null
        touchParams = null
        windowManager = null
        addedVia = null
        // STEP 16: the drop is gone, so the camera gestures can come back.
        if (active) Gestures.dropShowing.value = false
        Gestures.musicOnCamera = false   // STEP 21 PART 2
        active = false
        fitted = false
        swapWhenIdle = false
        trusted = false
    }

    // Window settings shared by both windows.
    private fun baseParams(type: Int, flags: Int, name: String) = WindowManager.LayoutParams(
        WindowManager.LayoutParams.MATCH_PARENT,
        1, // the real height is set each time the drop opens
        type,
        flags or
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or         // never steals the keyboard
            WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN or
            WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS or
            WindowManager.LayoutParams.FLAG_HARDWARE_ACCELERATED,
        PixelFormat.TRANSLUCENT
    ).apply {
        gravity = Gravity.TOP or Gravity.START
        x = 0
        y = 0
        // Let the window reach right up into the camera hole area.
        layoutInDisplayCutoutMode = WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_ALWAYS
        fitInsetsTypes = 0
        title = name
    }

    // Creates the windows the first time they're needed. Returns false if we're not allowed to.
    // With Drop on in Accessibility they're accessibility windows (above the status bar),
    // otherwise "Appear on top" windows (under it).
    private fun ensureWindow(): Boolean {
        if (view != null) return true
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.S) return false   // needs Android 12 or newer

        val display = service.getSystemService(DisplayManager::class.java)
            ?.getDisplay(Display.DEFAULT_DISPLAY) ?: return false
        // A window context just for measuring the screen and the camera hole.
        val measureCtx = windowContext ?: service.createWindowContext(
            display, WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY, null
        )
        windowContext = measureCtx
        measureManager = measureCtx.getSystemService(WindowManager::class.java)

        val accessibility = DropAccessibility.current.value
        val ctx: Context
        val wm: WindowManager
        val type: Int
        if (accessibility != null) {
            ctx = accessibility
            wm = accessibility.getSystemService(Context.WINDOW_SERVICE) as? WindowManager ?: return false
            type = WindowManager.LayoutParams.TYPE_ACCESSIBILITY_OVERLAY
        } else {
            if (!Settings.canDrawOverlays(service)) return false
            ctx = measureCtx
            wm = measureCtx.getSystemService(WindowManager::class.java) ?: return false
            type = WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY
        }

        // The drawing window: never touchable.
        val p = baseParams(type, WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE, "Drop")
        // The touch window: hidden and untouchable until the drop shows.
        val tp = baseParams(
            type,
            WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE or
                WindowManager.LayoutParams.FLAG_WATCH_OUTSIDE_TOUCH,   // tells us about taps outside the drop
            "Drop touch"
        )

        val compose = ComposeView(ctx).apply {
            setContent {
                DropOverlayContent(
                    inbox = inbox,
                    camera = camera.value,
                    cameraSize = cameraSize.value,
                    statusBarBottom = statusBarBottom.floatValue,
                    screenWidth = screenWidth.floatValue,
                    windowLeft = windowLeft.floatValue,
                    turned = turned.value,
                    sideCamera = sideCamera.value,
                    sideEdge = sideEdge.intValue,
                    liveTurned = { turned.value },
                    onActive = { on -> setActive(on) },
                    onFit = { bounds -> fit(bounds) },
                    onBoundsReader = { reader -> boundsNow = reader },
                    onNotes = { list -> shownNotes = list },
                    onReply = { ask -> showReply(ask) }
                )
            }
        }
        val frame = FrameLayout(ctx)
        frame.setViewTreeLifecycleOwner(owner)
        frame.setViewTreeSavedStateRegistryOwner(owner)
        frame.visibility = View.GONE
        frame.addView(
            compose,
            FrameLayout.LayoutParams(FrameLayout.LayoutParams.MATCH_PARENT, FrameLayout.LayoutParams.MATCH_PARENT)
        )

        // The touch window's content: catches every touch and hands it to the drawing, moved
        // by as much as the touch window is moved, so the drawing sees screen positions.
        // A tap anywhere outside it (Android sends ACTION_OUTSIDE) becomes "tap outside"; that
        // tap itself still reaches whatever you tapped.
        val catcher = object : View(ctx) {
            // STEP 16: true while a touch that started on the camera is going to the gestures.
            private var toGestures = false

            override fun dispatchTouchEvent(event: MotionEvent): Boolean {
                if (event.actionMasked == MotionEvent.ACTION_OUTSIDE) {
                    inbox.trySend(DropEvent.TapOutside)
                    return true
                }
                // STEP 24: remember whether a finger is on the drop.
                when (event.actionMasked) {
                    MotionEvent.ACTION_DOWN -> fingerDown = true
                    MotionEvent.ACTION_UP, MotionEvent.ACTION_CANCEL -> fingerDown = false
                }
                // STEP 16: a touch that starts on the camera belongs to the camera gestures.
                if (event.actionMasked == MotionEvent.ACTION_DOWN) {
                    toGestures = Gestures.takesTouchAt(event.rawX, event.rawY)
                    if (toGestures) Log.i(LOG_TAG, "GESTURE: camera touched while the drop shows, passing it on")
                }
                if (toGestures) {
                    Gestures.spotTouch?.invoke(event)
                    if (event.actionMasked == MotionEvent.ACTION_UP || event.actionMasked == MotionEvent.ACTION_CANCEL) {
                        toGestures = false
                    }
                    return true
                }
                val target = composeView ?: return true
                val tpNow = touchParams ?: return true
                val copy = MotionEvent.obtain(event)
                copy.offsetLocation(tpNow.x.toFloat(), tpNow.y.toFloat())
                target.dispatchTouchEvent(copy)
                copy.recycle()
                return true
            }
        }
        catcher.visibility = View.GONE

        owner.start()
        return try {
            wm.addView(frame, p)
            try {
                wm.addView(catcher, tp)
            } catch (e: Exception) {
                wm.removeView(frame)
                throw e
            }
            windowManager = wm
            view = frame
            composeView = compose
            params = p
            touchView = catcher
            touchParams = tp
            addedVia = accessibility
            trusted = accessibility != null
            windowCtx = ctx
            windowType = type
            Log.i(
                LOG_TAG,
                if (accessibility != null) "OVERLAY: drop windows added, above the status bar (Accessibility)"
                else "OVERLAY: drop windows added, under the status bar (turn Drop on in Accessibility to lift it)"
            )
            true
        } catch (e: Exception) {
            Log.i(LOG_TAG, "OVERLAY: Android refused the drop window: $e")
            false
        }
    }

    private fun update(v: View?, p: WindowManager.LayoutParams?) {
        if (v == null || p == null) return
        try {
            windowManager?.updateViewLayout(v, p)
        } catch (e: Exception) {
            Log.i(LOG_TAG, "OVERLAY: couldn't update the drop window: $e")
        }
    }

    // Called by the drawing code: true when the drop starts to fall, false once it's back
    // up in the camera.
    private fun setActive(on: Boolean) {
        if (on == active) return
        val v = view ?: return
        val p = params ?: return
        val t = touchView ?: return
        val tp = touchParams ?: return
        active = on
        Gestures.dropShowing.value = on   // STEP 13: the camera gesture spot steps aside while the drop shows
        fitted = false
        // The touch window starts (and ends) as the full strip across the top.
        tp.x = 0
        tp.width = WindowManager.LayoutParams.MATCH_PARENT
        if (on) {
            measureScreen(p)
            tp.height = p.height
            tp.flags = tp.flags and WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE.inv()
            // "Appear on top" windows: the drawing window takes taps too while the drop shows,
            // or Android makes it see-through. (Accessibility windows don't need this.)
            if (!trusted) p.flags = p.flags and WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE.inv()
            v.visibility = View.VISIBLE
            t.visibility = View.VISIBLE
            armSafety()   // STEP 24
        } else {
            mainThread.removeCallbacks(touchSafety)   // STEP 24
            fingerDown = false
            hideReply()
            Gestures.musicOnCamera = false   // STEP 21 PART 2
            tp.flags = tp.flags or WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE
            p.flags = p.flags or WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE
            v.visibility = View.GONE
            t.visibility = View.GONE
        }
        update(v, p)
        update(t, tp)
        // Accessibility was switched on while the drop showed: swap windows now that it's done.
    }

    // Asks Android which screen is in use right now and where its camera hole is.
    private fun measureScreen(p: WindowManager.LayoutParams) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.R) return
        val wm = measureManager ?: return
        val density = (windowContext ?: service).resources.displayMetrics.density
        val metrics = wm.currentWindowMetrics
        val insets = metrics.windowInsets
        val statusBottom = insets.getInsetsIgnoringVisibility(WindowInsets.Type.statusBars()).top.toFloat()
        // STEP 21: the camera hole on whichever edge it's on now (sideways it's on the left or
        // right edge, so only looking at the top edge missed it).
        val hole = insets.displayCutout?.boundingRects?.firstOrNull { !it.isEmpty }
        val w = metrics.bounds.width().toFloat()
        val h = metrics.bounds.height().toFloat()
        val rotation = try {
            windowContext?.display?.rotation
        } catch (e: Exception) {
            null
        } ?: Surface.ROTATION_0

        // Cover or inner? STEP 31: the screen's shape tells them apart. The drop only notes
        // which screen it's on; it no longer switches the app's arrows over.
        val screenName = DropSettings.screenFor(w, h)
        DropSettings.dropScreen.value = screenName
        val lineUp = DropSettings.lineUpFor(screenName)

        val sideways = rotation == Surface.ROTATION_90 || rotation == Surface.ROTATION_270
        val uprightWidth = if (sideways) h else w
        val reported = hole != null && !hole.isEmpty

        val upright = if (hole != null && !hole.isEmpty) {
            toUpright(Offset(hole.exactCenterX(), hole.exactCenterY()), rotation, w, h)
        } else {
            // No camera hole reported on this screen: start from the top centre (held upright).
            // The arrows in the Drop app move it onto the real camera, and that's saved.
            val y = if (rotation == Surface.ROTATION_0 && statusBottom > 0f) statusBottom / 2f else 14f * density
            Offset(uprightWidth / 2f, y)
        }
        statusBarBottom.floatValue = statusBottom
        screenWidth.floatValue = w
        measured = Measured(upright, rotation, w, h, density)
        place(updateWindow = false)

        Log.i(
            LOG_TAG,
            "OVERLAY: $screenName screen, ${(w / density).toInt()} x ${(h / density).toInt()} dp, " +
                "turned ${rotationDegrees(rotation)}°" +
                (if (rotation != Surface.ROTATION_0) " (drop comes from the top centre)" else "") + ", " +
                "camera at x=${(upright.x / density).toInt()} y=${(upright.y / density).toInt()} dp upright" +
                (if (!reported) " (no camera hole reported, using top centre)" else "") +
                ", nudge x=${lineUp.x} y=${lineUp.y} dp" +
                ", camera size ${lineUp.w} x ${lineUp.h} dp" +
                ", status bar ends at ${(statusBottom / density).toInt()} dp"
        )
    }

    // Adds this screen's nudge to the camera and turns it to match how the phone is held.
    private fun place(updateWindow: Boolean) {
        val m = measured ?: return
        // STEP 31: the line-up saved for the screen the drop is on.
        val lu = DropSettings.lineUpFor(DropSettings.dropScreen.value)
        val nudged = Offset(
            m.upright.x + lu.x * m.density,
            m.upright.y + lu.y * m.density
        )
        val cw = lu.w.toFloat()
        val ch = lu.h.toFloat()
        if (m.rotation == Surface.ROTATION_0) {
            turned.value = false
            camera.value = fromUpright(nudged, m.rotation, m.width, m.height)
            cameraSize.value = Size(cw, ch)
        } else {
            // STEP 21: turned. The camera is on a side edge (or the bottom), so the drop comes
            // from the top centre of the screen as you see it, out of a small black dot.
            turned.value = true
            camera.value = Offset(m.width / 2f + SIDEWAYS_SHIFT_X * m.density, SIDEWAYS_TOP * m.density)
            cameraSize.value = Size(SIDEWAYS_DOT, SIDEWAYS_DOT)
            // STEP 21 PART 2: the real camera, for the music pill.
            val real = fromUpright(nudged, m.rotation, m.width, m.height)
            sideCamera.value = real
            sideEdge.intValue = when (m.rotation) {
                Surface.ROTATION_90, Surface.ROTATION_270 -> if (real.x < m.width / 2f) -1 else 1
                else -> 0   // upside down: the camera is at the bottom, so music goes to the top centre
            }
        }

        // The drawing window reaches from the top of the screen to a little below the drop.
        // (The touch window too, unless it's shrunk to the drop: then fit() looks after it.)
        val p = params ?: return
        if (fitted && !trusted) return   // fit() looks after the drawing window's height then
        val newHeight = stripHeight(m)
        if (p.height == newHeight) return
        p.height = newHeight
        val tp = touchParams
        if (tp != null && !fitted) tp.height = newHeight
        if (updateWindow) {
            update(view, p)
            if (!fitted) update(touchView, tp)
        }
    }

    // STEP 21: how tall the drop's strip is: from the top of the screen to a little below the
    // drop, but never past the bottom of the screen (sideways the screen is short).
    // (STEP 21 PART 2: turned, the whole screen, since the music pill can sit anywhere on a side.)
    private fun stripHeight(m: Measured): Int =
        (if (turned.value) m.height else camera.value.y + WINDOW_BELOW_CAMERA * m.density)
            .coerceAtMost(m.height)
            .toInt()
            .coerceAtLeast(1)

    // While the drop is still, the (invisible) touch window shrinks to just around it (bounds =
    // left, top, right, bottom in screen pixels), so taps on the rest of the top of the screen
    // reach the app underneath. bounds = null puts the full strip back. The drawing window
    // doesn't change, so nothing you can see moves.
    private fun fit(bounds: FloatArray?) {
        val t = touchView ?: return
        val tp = touchParams ?: return
        val m = measured ?: return
        if (!active) return
        if (bounds == null) {
            if (!fitted) return
            fitted = false
            tp.x = 0
            tp.width = WindowManager.LayoutParams.MATCH_PARENT
            tp.height = stripHeight(m)
            armSafety()   // STEP 24: it may only stay this big for a moment
            Log.i(LOG_TAG, "TOUCH: drop is moving, touch area is the top strip (${(tp.height / m.density).toInt()} dp tall)")
        } else {
            // STEP 24: a size that makes no sense (off the screen, nothing, or not a number)
            // is never used. The box around the camera is used instead.
            val box = if (sensible(bounds, m)) bounds else cameraBox(m)
            val margin = FIT_MARGIN * m.density
            // Always on the screen, never past its edges.
            val left = (box[0] - margin).coerceIn(0f, m.width - 1f).toInt()
            val right = (box[2] + margin).coerceIn(left + 1f, m.width)
            val bottom = (box[3] + margin).coerceIn(1f, m.height)
            fitted = true
            mainThread.removeCallbacks(touchSafety)
            tp.x = left
            tp.width = (right - left).toInt().coerceAtLeast(1)
            tp.height = bottom.toInt().coerceAtLeast(1)
            Log.i(
                LOG_TAG,
                "TOUCH: drop is still, touch area shrunk to ${(tp.width / m.density).toInt()} x " +
                    "${(tp.height / m.density).toInt()} dp (screen ${(m.width / m.density).toInt()} x " +
                    "${(m.height / m.density).toInt()} dp)" + (if (box !== bounds) " (used the box around the camera)" else "")
            )
        }
        update(t, tp)
        // "Appear on top" windows: the drawing window takes taps too (see setActive), so it
        // gets shorter as well. Only its height changes, so the drop doesn't move.
        val p = params
        if (!trusted && p != null) {
            p.height = if (fitted) tp.height else stripHeight(m)
            update(view, p)
        }
    }

    // STEP 24: true when the drop's size is something we can use: real numbers, at least a
    // few dp across, and at least partly on the screen.
    private fun sensible(b: FloatArray, m: Measured): Boolean {
        if (b.size < 4 || b.any { it.isNaN() || it.isInfinite() }) return false
        val few = 4f * m.density
        return b[2] - b[0] >= few && b[3] - b[1] >= few &&
            b[2] > 0f && b[0] < m.width && b[3] > 0f && b[1] < m.height
    }

    // STEP 24: last resort when the drop can't say where it is: a box around the camera,
    // TOUCH_FALLBACK_WIDTH wide, reaching TOUCH_FALLBACK_BELOW below it.
    private fun cameraBox(m: Measured): FloatArray {
        val c = camera.value
        val half = minOf(m.width, TOUCH_FALLBACK_WIDTH * m.density) / 2f
        val cx = c.x.coerceIn(half, (m.width - half).coerceAtLeast(half))
        return floatArrayOf(cx - half, 0f, cx + half, c.y + TOUCH_FALLBACK_BELOW * m.density)
    }

    // STEP 24: start (or restart) the safety net's clock.
    private fun armSafety() {
        mainThread.removeCallbacks(touchSafety)
        mainThread.postDelayed(touchSafety, TOUCH_SAFETY_MS)
    }

    // STEP 24: the touch window has been big for TOUCH_SAFETY_MS. Unless a finger is on the
    // drop (dragging the player, say), shrink it to wherever the drop is now.
    private fun safetyShrink() {
        if (!active || fitted) return
        if (fingerDown) {
            mainThread.postDelayed(touchSafety, 1000L)   // look again once the finger lifts
            return
        }
        val m = measured
        val b = try {
            boundsNow?.invoke()
        } catch (e: Exception) {
            null
        }
        Log.i(LOG_TAG, "TOUCH: SAFETY NET, the drop didn't hold still in time, shrinking the touch area anyway")
        if (m == null) {
            // Never measured the screen: make the touch window tiny so it can't block anything.
            val t = touchView ?: return
            val tp = touchParams ?: return
            fitted = true
            tp.x = 0
            tp.width = 1
            tp.height = 1
            update(t, tp)
            val p = params
            if (!trusted && p != null) {
                p.height = 1
                update(view, p)
            }
            return
        }
        fit(b ?: cameraBox(m))
    }

    // ---- The reply box ----
    // A small window that sits exactly over the card's reply field while you type. Unlike the
    // drop's own windows it can take the keyboard. ask = null takes it away.
    private fun showReply(ask: ReplyAsk?) {
        // Already typing in this chat: just move the box to where the field is now.
        val current = replyView
        if (ask != null && ask.moveOnly && (current == null || replyKey != ask.key)) return
        if (ask != null && current != null && replyKey == ask.key) {
            val lp = current.layoutParams as? WindowManager.LayoutParams ?: return
            val w = (ask.right - ask.left).toInt().coerceAtLeast(1)
            val h = (ask.bottom - ask.top).toInt().coerceAtLeast(1)
            if (lp.x == ask.left.toInt() && lp.y == ask.top.toInt() && lp.width == w && lp.height == h) return
            lp.x = ask.left.toInt()
            lp.y = ask.top.toInt()
            lp.width = w
            lp.height = h
            try {
                windowManager?.updateViewLayout(current, lp)
            } catch (e: Exception) {
                // Gone already.
            }
            return
        }
        hideReply()
        if (ask == null) return
        val ctx = windowCtx ?: return
        val wm = windowManager ?: return
        val d = ctx.resources.displayMetrics.density
        val key = ask.key
        val width = (ask.right - ask.left).toInt().coerceAtLeast(1)
        val height = (ask.bottom - ask.top).toInt().coerceAtLeast(1)

        val field = EditText(ctx).apply {
            hint = ask.hint
            setHintTextColor(0xFF8A90A0.toInt())
            setTextColor(0xFFFFFFFF.toInt())
            textSize = 14f
            background = null
            isSingleLine = true
            imeOptions = EditorInfo.IME_ACTION_SEND
            inputType = InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_FLAG_CAP_SENTENCES or
                InputType.TYPE_TEXT_FLAG_AUTO_CORRECT
            setPadding((16 * d).toInt(), 0, (8 * d).toInt(), 0)
        }
        val sendButton = ImageView(ctx).apply {
            setImageResource(android.R.drawable.ic_menu_send)
            setColorFilter(0xFF10141C.toInt())
            background = GradientDrawable().apply {
                shape = GradientDrawable.OVAL
                setColor(0xFFB9CCFF.toInt())
            }
            val pad = (6 * d).toInt()
            setPadding(pad, pad, pad, pad)
        }
        // STEP 27: what you typed last time in this chat comes back.
        replyDrafts[key]?.let { draft ->
            field.setText(draft)
            field.setSelection(draft.length)
        }
        // STEP 27: each key you type starts the "nothing typed" timer again.
        field.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
            override fun afterTextChanged(s: Editable?) = armReplyIdle()
        })

        // The box itself. The back gesture closes it without sending.
        val box = object : LinearLayout(ctx) {
            // STEP 27: Back closes the box straight away, even with the keyboard up (before,
            // the first Back only put the keyboard away).
            override fun dispatchKeyEventPreIme(event: KeyEvent): Boolean {
                if (event.keyCode == KeyEvent.KEYCODE_BACK) {
                    if (event.action == KeyEvent.ACTION_UP) closeReply(null)
                    return true
                }
                return super.dispatchKeyEventPreIme(event)
            }
            override fun dispatchKeyEvent(event: KeyEvent): Boolean {
                if (event.keyCode == KeyEvent.KEYCODE_BACK) {
                    if (event.action == KeyEvent.ACTION_UP) closeReply(null)
                    return true
                }
                return super.dispatchKeyEvent(event)
            }
        }
        box.orientation = LinearLayout.HORIZONTAL
        box.gravity = Gravity.CENTER_VERTICAL
        box.background = GradientDrawable().apply {
            cornerRadius = height / 2f
            setColor(0xFF1C1D22.toInt())
        }
        val buttonSize = (height - 8 * d).toInt().coerceAtLeast(1)
        box.addView(field, LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.MATCH_PARENT, 1f))
        box.addView(
            sendButton,
            LinearLayout.LayoutParams(buttonSize, buttonSize).apply { marginEnd = (4 * d).toInt() }
        )

        fun sendNow() {
            val text = field.text.toString().trim()
            if (text.isEmpty()) return
            val ok = Chats.reply(service, key, text)
            closeReply(if (ok) text else null)
        }
        field.setOnEditorActionListener { _, actionId, _ ->
            if (actionId == EditorInfo.IME_ACTION_SEND) {
                sendNow()
                true
            } else false
        }
        sendButton.setOnClickListener { sendNow() }

        val p = WindowManager.LayoutParams(
            width,
            height,
            windowType,
            WindowManager.LayoutParams.FLAG_NOT_TOUCH_MODAL or      // taps elsewhere still work
                WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN or
                // STEP 27: no FLAG_LAYOUT_NO_LIMITS here any more (it can hide the navigation bar)
                WindowManager.LayoutParams.FLAG_HARDWARE_ACCELERATED,
            PixelFormat.TRANSLUCENT
        ).apply {
            gravity = Gravity.TOP or Gravity.START
            x = ask.left.toInt()
            y = ask.top.toInt()
            softInputMode = WindowManager.LayoutParams.SOFT_INPUT_STATE_ALWAYS_VISIBLE or
                WindowManager.LayoutParams.SOFT_INPUT_ADJUST_NOTHING
            layoutInDisplayCutoutMode = WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_ALWAYS
            fitInsetsTypes = 0
            title = "Drop reply"
        }
        showCatcher()   // STEP 27: first, so the reply box goes on top of it
        try {
            wm.addView(box, p)
        } catch (e: Exception) {
            hideCatcher()
            Log.i(LOG_TAG, "CHAT: Android refused the reply box: $e")
            inbox.trySend(DropEvent.ReplyClosed(key, null))
            return
        }
        replyView = box
        replyKey = key
        replyField = field
        keyboardSeen = false
        Log.i(LOG_TAG, "CHAT: reply box open")
        // STEP 27: watch the keyboard. Once it has shown, hiding it closes the box.
        box.setOnApplyWindowInsetsListener { v, insets ->
            val keyboard = insets.isVisible(WindowInsets.Type.ime())
            val navBar = insets.isVisible(WindowInsets.Type.navigationBars())
            Log.i(LOG_TAG, "CHAT: keyboard showing = $keyboard, nav bar showing = $navBar")
            if (keyboard) {
                keyboardSeen = true
                mainThread.removeCallbacks(keyboardGone)
                // The keyboard is up but the bottom buttons are gone: ask for them back.
                if (!navBar) v.windowInsetsController?.show(WindowInsets.Type.navigationBars())
            } else if (keyboardSeen && REPLY_CLOSE_WITH_KEYBOARD) {
                // Wait a moment: some keyboards hide for a blink when they switch layouts.
                mainThread.removeCallbacks(keyboardGone)
                mainThread.postDelayed(keyboardGone, 400)
            }
            insets
        }
        // STEP 27: ask Android to keep the bottom buttons (navigation bar) showing.
        box.post { box.windowInsetsController?.show(WindowInsets.Type.navigationBars()) }
        armReplyIdle()
        field.requestFocus()
        field.postDelayed({
            val imm = ctx.getSystemService(InputMethodManager::class.java)
            imm?.showSoftInput(field, InputMethodManager.SHOW_IMPLICIT)
        }, 120)
    }

    // STEP 27: the "tap outside" catcher. An invisible window over the whole screen (bottom
    // buttons and status bar left free), above the app and below the keyboard. Any tap on it
    // closes the reply box. It's an "Appear on top" window even when the drop uses Accessibility
    // windows, because those would sit above the keyboard and block it.
    private var catcherView: View? = null
    private var catcherManager: WindowManager? = null

    private fun showCatcher() {
        hideCatcher()
        if (!Settings.canDrawOverlays(service)) {
            Log.i(LOG_TAG, "CHAT: no 'Appear on top', so taps outside can't close the reply box")
            return
        }
        val wm = measureManager ?: return
        val ctx = windowContext ?: return
        val catcher = View(ctx)
        catcher.setOnTouchListener { _, event ->
            if (event.actionMasked == MotionEvent.ACTION_DOWN) {
                Log.i(LOG_TAG, "CHAT: tap outside the reply box, closing it")
                closeReply(null)
            }
            true
        }
        val lp = WindowManager.LayoutParams(
            WindowManager.LayoutParams.MATCH_PARENT,
            WindowManager.LayoutParams.MATCH_PARENT,
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE,   // the reply box keeps the keyboard
            PixelFormat.TRANSLUCENT
        ).apply { title = "Drop reply catcher" }
        try {
            wm.addView(catcher, lp)
            catcherView = catcher
            catcherManager = wm
        } catch (e: Exception) {
            Log.i(LOG_TAG, "CHAT: Android refused the tap-outside catcher: $e")
        }
    }

    private fun hideCatcher() {
        val v = catcherView ?: return
        try {
            catcherManager?.removeView(v)
        } catch (e: Exception) {
            // Already gone.
        }
        catcherView = null
        catcherManager = null
    }

    // STEP 27: starts (again) the timer that closes the reply box when nothing is typed.
    private fun armReplyIdle() {
        mainThread.removeCallbacks(replyIdle)
        if (REPLY_IDLE_SECONDS > 0 && replyView != null) {
            mainThread.postDelayed(replyIdle, REPLY_IDLE_SECONDS * 1000L)
        }
    }

    // Takes the reply box away (the drawing already knows).
    private fun hideReply() {
        mainThread.removeCallbacks(replyIdle)     // STEP 27
        mainThread.removeCallbacks(keyboardGone)  // STEP 27
        // STEP 27: keep what you typed, so it's there next time you open this chat's reply box.
        val k = replyKey
        val typed = replyField?.text?.toString().orEmpty()
        if (k != null) {
            if (typed.isBlank()) replyDrafts.remove(k) else replyDrafts[k] = typed
        }
        replyField = null
        keyboardSeen = false
        hideCatcher()   // STEP 27
        val v = replyView ?: return
        try {
            windowManager?.removeView(v)
        } catch (e: Exception) {
            // Already gone.
        }
        replyView = null
        replyKey = null
    }

    // The box closed by itself (sent, or the back gesture): tell the drawing.
    private fun closeReply(sent: String?) {
        val key = replyKey ?: return
        hideReply()
        if (sent != null) replyDrafts.remove(key)   // STEP 27: sent, so no draft to keep
        inbox.trySend(DropEvent.ReplyClosed(key, sent))
    }

    private fun rotationDegrees(rotation: Int): Int = when (rotation) {
        Surface.ROTATION_90 -> 90
        Surface.ROTATION_180 -> 180
        Surface.ROTATION_270 -> 270
        else -> 0
    }
}

// Compose normally lives inside an Activity, which gives it a "lifecycle". A floating window
// has no Activity, so this little class plays that part and simply says "always running".
private class OverlayOwner : SavedStateRegistryOwner {
    private val lifecycleRegistry = LifecycleRegistry(this)
    private val savedStateController = SavedStateRegistryController.create(this)

    override val lifecycle: Lifecycle get() = lifecycleRegistry
    override val savedStateRegistry: SavedStateRegistry get() = savedStateController.savedStateRegistry

    private var started = false

    fun start() {
        if (started) return
        started = true
        savedStateController.performRestore(null)
        lifecycleRegistry.currentState = Lifecycle.State.RESUMED
    }

    fun stop() {
        if (started) lifecycleRegistry.currentState = Lifecycle.State.DESTROYED
    }
}

// ---------------------------------------------------------------------------------------
// The drawing: the drop from step 3, now with a small pill form for alerts.
// ---------------------------------------------------------------------------------------

// ---------------------------------------------------------------------------------------
// STEP 22: the second pill's ring styles and shapes. Used by the real drop and by the
// preview on the Theme tab, so they always look the same.
// ---------------------------------------------------------------------------------------

const val RING_THIN = 0
const val RING_EDGE = 1
const val RING_GAUGE = 2
const val RING_TICKS = 3
const val RING_FILL = 4
const val RING_NUMBER = 5
val RING_NAMES = listOf("Thin ring", "Glowing edge", "Gauge", "Ticks", "Fill", "Number")

const val SHAPE_FLOAT = 0
const val SHAPE_GOOEY = 1
const val SHAPE_TEARDROP = 2
const val SHAPE_NEST = 3
const val SHAPE_STRETCH = 4
val SHAPE_NAMES = listOf("Float", "Gooey bridge", "Teardrop", "Nest", "Stretch")

// "Volume 68%" -> 0.68. null when there's no percent in it.
fun levelOf(text: String): Float? =
    Regex("(\\d{1,3})\\s*%").find(text)?.groupValues?.get(1)?.toFloatOrNull()?.div(100f)?.coerceIn(0f, 1f)

// How far the circle's middle sits from the main pill's end, for each shape (pixels).
fun secondPillOffset(shape: Int, r: Float, u: Float): Float = when (shape) {
    SHAPE_GOOEY -> GOOEY_GAP * u + r
    SHAPE_TEARDROP -> TEARDROP_GAP * u + r
    SHAPE_NEST -> r - NEST_OVERLAP * u
    SHAPE_STRETCH -> STRETCH_GAP * u + r
    else -> SIDE_PILL_GAP * u + r
}

// The hole Nest cuts out of the main pill's end (null for the other shapes).
fun nestHole(shape: Int, center: Offset, radius: Float, u: Float): Path? {
    if (shape != SHAPE_NEST || radius <= 0f) return null
    val r = radius + NEST_GAP * u
    return Path().apply { addOval(Rect(center.x - r, center.y - r, center.x + r, center.y + r)) }
}

// Draws the small circle, its shape and what's on it.
// edge = the point on the main pill's end facing the circle; dir = which way the circle sits
// from there: Offset(1f, 0f) to the right, Offset(0f, 1f) below. pillHalf = half the main
// pill's thickness. amount = 0 tucked in .. 1 out (the bounce can go a little over).
fun DrawScope.drawSecondPill(
    shape: Int,
    ring: Int,
    edge: Offset,
    dir: Offset,
    pillHalf: Float,
    center: Offset,
    radius: Float,
    amount: Float,
    level: Float?,
    showLevel: Boolean,
    accent: Color,
    icon: Painter,
    alpha: Float,
    textMeasurer: TextMeasurer,
    u: Float,
    wavePhase: Float = 0f,   // STEP 22c: 0..1, moves the Fill ring's water (loops)
    slosh: Float = 0f        // STEP 22c: 0..1, makes the waves bigger while the level changes
) {
    if (radius <= 0f) return
    val across = Offset(-dir.y, dir.x)
    fun at(along: Float, side: Float) = edge + dir * along + across * side
    val d = (center - edge).let { it.x * dir.x + it.y * dir.y }   // edge to circle middle
    val a = amount.coerceIn(0f, 1f)

    // ---- The shape ----
    when (shape) {
        SHAPE_GOOEY -> {
            // A neck of "liquid" from inside the pill's end to the circle's middle, thinnest
            // halfway. While it buds out it's thick, then it thins as the circle settles.
            val a0 = -4f * u
            val capH = sqrt((pillHalf * pillHalf - (pillHalf - 4f * u) * (pillHalf - 4f * u)).coerceAtLeast(0f))
            val h0 = minOf(capH, radius) * 0.95f
            val h1 = radius * 0.7f
            val thin = mix(radius * 0.8f, GOOEY_NECK * u, a)
            val len = d - a0
            if (len > 2f * u) {
                val mid = (a0 + d) / 2f
                val neck = Path().apply {
                    val s0 = at(a0, -h0); moveTo(s0.x, s0.y)
                    val c1 = at(a0 + len * 0.35f, -thin); val m1 = at(mid, -thin)
                    quadraticBezierTo(c1.x, c1.y, m1.x, m1.y)
                    val c2 = at(d - len * 0.35f, -thin); val e1 = at(d, -h1)
                    quadraticBezierTo(c2.x, c2.y, e1.x, e1.y)
                    val e2 = at(d, h1); lineTo(e2.x, e2.y)
                    val c3 = at(d - len * 0.35f, thin); val m2 = at(mid, thin)
                    quadraticBezierTo(c3.x, c3.y, m2.x, m2.y)
                    val c4 = at(a0 + len * 0.35f, thin); val s1 = at(a0, h0)
                    quadraticBezierTo(c4.x, c4.y, s1.x, s1.y)
                    close()
                }
                drawPath(neck, Color.Black)
            }
            drawCircle(Color.Black, radius, center)
        }
        SHAPE_TEARDROP -> {
            // A tail pointing back at the pill, as if it just dripped off.
            val tip = 2f * u
            if (d - radius > tip + 3f * u) {
                val tail = Path().apply {
                    val t = at(tip, 0f); moveTo(t.x, t.y)
                    val c1 = at(tip + 9f * u, -1.5f * u); val c2 = at(d - radius * 0.85f, -radius); val e1 = at(d, -radius)
                    cubicTo(c1.x, c1.y, c2.x, c2.y, e1.x, e1.y)
                    val e2 = at(d, radius); lineTo(e2.x, e2.y)
                    val c3 = at(d - radius * 0.85f, radius); val c4 = at(tip + 9f * u, 1.5f * u)
                    cubicTo(c3.x, c3.y, c4.x, c4.y, t.x, t.y)
                    close()
                }
                drawPath(tail, Color.Black)
            }
            drawCircle(Color.Black, radius, center)
        }
        SHAPE_STRETCH -> {
            // No second shape: the pill gets longer, with a faint line where it used to end.
            val p0 = at(-pillHalf, -pillHalf)
            val p1 = at(d + pillHalf, pillHalf)
            val left = minOf(p0.x, p1.x); val top = minOf(p0.y, p1.y)
            drawRoundRect(
                Color.Black,
                topLeft = Offset(left, top),
                size = Size(maxOf(p0.x, p1.x) - left, maxOf(p0.y, p1.y) - top),
                cornerRadius = CornerRadius(pillHalf)
            )
            if (d > radius) {
                val l0 = at(STRETCH_GAP * u * 0.25f, -pillHalf * 0.45f)
                val l1 = at(STRETCH_GAP * u * 0.25f, pillHalf * 0.45f)
                drawLine(Color.White.copy(alpha = 0.18f * alpha), l0, l1, strokeWidth = 1.2f * u, cap = StrokeCap.Round)
            }
        }
        else -> drawCircle(Color.Black, radius, center)   // Float and Nest (Nest's hole is cut in the pill)
    }

    // ---- What's on it ----
    val iconSize = radius
    if (!showLevel || level == null) {
        drawSecondPillIcon(icon, center, iconSize, alpha)
        return
    }
    val r = radius
    when (ring) {
        RING_EDGE -> {
            val rr = r - 1.3f * u
            drawArc(
                accent.copy(alpha = alpha), -90f, 360f * level, false,
                topLeft = Offset(center.x - rr, center.y - rr), size = Size(2f * rr, 2f * rr),
                style = Stroke(width = 2.6f * u, cap = StrokeCap.Round)
            )
            drawSecondPillIcon(icon, center, iconSize, alpha)
        }
        RING_GAUGE -> {
            val rr = r - 4f * u
            val tl = Offset(center.x - rr, center.y - rr); val sz = Size(2f * rr, 2f * rr)
            drawArc(Color.White.copy(alpha = 0.15f * alpha), 135f, 270f, false, tl, sz, style = Stroke(3f * u, cap = StrokeCap.Round))
            drawArc(accent.copy(alpha = alpha), 135f, 270f * level, false, tl, sz, style = Stroke(3f * u, cap = StrokeCap.Round))
            drawSecondPillIcon(icon, Offset(center.x, center.y - 1.5f * u), iconSize * 0.8f, alpha)
            val number = textMeasurer.measure(
                (level * 100).roundToInt().toString(),
                TextStyle(color = Color.White, fontSize = (6.5f * r / 16f / (density * fontScale)).sp, fontWeight = FontWeight.ExtraBold)
            )
            drawText(
                number,
                topLeft = Offset(center.x - number.size.width / 2f, center.y + r - 4f * u - number.size.height / 2f),
                alpha = alpha
            )
        }
        RING_TICKS -> {
            val n = 12
            for (i in 0 until n) {
                val ang = (-PI / 2 + (i + 0.5) * 2 * PI / n).toFloat()
                val lit = (i + 1f) / n <= level + 0.04f
                val r0 = r - 6f * u; val r1 = r - 2.6f * u
                drawLine(
                    (if (lit) accent else Color.White.copy(alpha = 0.16f)).let { it.copy(alpha = it.alpha * alpha) },
                    Offset(center.x + r0 * cos(ang), center.y + r0 * sin(ang)),
                    Offset(center.x + r1 * cos(ang), center.y + r1 * sin(ang)),
                    strokeWidth = 2.2f * u, cap = StrokeCap.Round
                )
            }
            drawSecondPillIcon(icon, center, iconSize * 0.8f, alpha)
        }
        RING_FILL -> {
            // STEP 22c: water fills the circle from the bottom. Two waves roll across its top
            // (a darker one behind, moving the other way), a few tiny bubbles rise, and the
            // waves get bigger for a moment while the level changes.
            val circle = Path().apply { addOval(Rect(center.x - r, center.y - r, center.x + r, center.y + r)) }
            val top = center.y + r - 2f * r * level
            val amp = (FILL_WAVE_HEIGHT + FILL_SLOSH_HEIGHT * slosh.coerceIn(0f, 1f)) * u
            val twoPi = (2 * PI).toFloat()
            fun water(phase: Float, height: Float, closeIt: Boolean): Path = Path().apply {
                val x0 = center.x - r - 2f * u
                val w = 2f * r + 4f * u
                val steps = 18
                for (k in 0..steps) {
                    val x = x0 + w * k / steps
                    val y = top + height * sin(twoPi * (FILL_WAVES * k / steps + phase))
                    if (k == 0) moveTo(x, y) else lineTo(x, y)
                }
                if (closeIt) {
                    lineTo(x0 + w, center.y + r + 2f * u)
                    lineTo(x0, center.y + r + 2f * u)
                    close()
                }
            }
            clipPath(circle) {
                // The wave behind: darker, moving the other way.
                drawPath(water(-wavePhase + 0.35f, amp * 0.8f, true), lerp(Color.Black, accent, FILL_DARKNESS * 0.55f).copy(alpha = alpha))
                // The wave in front, and its bright edge.
                drawPath(water(wavePhase, amp, true), lerp(Color.Black, accent, FILL_DARKNESS).copy(alpha = alpha))
                drawPath(water(wavePhase, amp, false), accent.copy(alpha = alpha), style = Stroke(width = 1.6f * u))
                // Bubbles: each rises from the bottom to the top of the water, then starts again.
                val depth = center.y + r - top
                if (depth > 6f * u) {
                    for (b in 0 until FILL_BUBBLES) {
                        val t = ((wavePhase * FILL_BUBBLE_SPEED + b / FILL_BUBBLES.toFloat()) % 1f)
                        val bx = center.x + r * (0.55f * sin(b * 2.4f + 1f)) + 1.5f * u * sin(twoPi * (t * 2f + b * 0.3f))
                        val by = center.y + r - 2f * u - t * (depth - 3f * u)
                        drawCircle(Color.White.copy(alpha = 0.35f * alpha * (1f - t)), (0.9f + 0.6f * t) * u, Offset(bx, by))
                    }
                }
            }
            drawSecondPillIcon(icon, center, iconSize, alpha)
        }
        RING_NUMBER -> {
            val rr = r - 3.5f * u
            drawCircle(Color.White.copy(alpha = 0.12f * alpha), rr, center, style = Stroke(1f * u))
            val ang = (-PI / 2 + 2 * PI * level).toFloat()
            drawCircle(accent.copy(alpha = alpha), 2.6f * u, Offset(center.x + rr * cos(ang), center.y + rr * sin(ang)))
            val number = textMeasurer.measure(
                (level * 100).roundToInt().toString(),
                TextStyle(color = Color.White, fontSize = (12.5f * r / 16f / (density * fontScale)).sp, fontWeight = FontWeight.ExtraBold)
            )
            drawText(
                number,
                topLeft = Offset(center.x - number.size.width / 2f, center.y - number.size.height / 2f),
                alpha = alpha
            )
        }
        else -> {   // RING_THIN, the one from step 8
            val rr = r - 3.5f * u
            val tl = Offset(center.x - rr, center.y - rr); val sz = Size(2f * rr, 2f * rr)
            drawArc(Color.White.copy(alpha = 0.2f * alpha), 0f, 360f, false, tl, sz, style = Stroke(SIDE_RING_WIDTH * u))
            drawArc(Color.White.copy(alpha = alpha), -90f, 360f * level, false, tl, sz, style = Stroke(SIDE_RING_WIDTH * u, cap = StrokeCap.Round))
            drawSecondPillIcon(icon, center, iconSize, alpha)
        }
    }
}

private fun DrawScope.drawSecondPillIcon(icon: Painter, center: Offset, size: Float, alpha: Float) {
    translate(center.x - size / 2f, center.y - size / 2f) {
        with(icon) { draw(Size(size, size), alpha = alpha, colorFilter = ColorFilter.tint(Color.White)) }
    }
}

private fun mix(start: Float, stop: Float, t: Float): Float = start + (stop - start) * t

// Builds the pill and the card as one outline, drawn clockwise from the left of the pill.
// The "k" numbers (kc, kh, kf) are 0.5523 times a radius. They make a cubic curve follow
// a perfect quarter circle.
private fun dropBody(
    cx: Float,
    cardTop: Float,
    bottom: Float,
    cardW: Float,
    corner: Float,
    pillW: Float,
    pillLen: Float,
    joint: Float
): Path {
    val hb = cardW / 2f
    val top = cardTop - pillLen
    val hw = minOf(pillW / 2f, pillLen)
    val f = minOf(joint, maxOf(pillLen - hw, 0f))
    val kc = 0.5523f * corner
    val kh = 0.5523f * hw
    val kf = 0.5523f * f

    return Path().apply {
        moveTo(cx - hw, top + hw)
        cubicTo(cx - hw, top + hw - kh, cx - kh, top, cx, top)
        cubicTo(cx + kh, top, cx + hw, top + hw - kh, cx + hw, top + hw)
        lineTo(cx + hw, cardTop - f)
        cubicTo(cx + hw, cardTop - f + kf, cx + hw + f - kf, cardTop, cx + hw + f, cardTop)
        lineTo(cx + hb - corner, cardTop)
        cubicTo(cx + hb - corner + kc, cardTop, cx + hb, cardTop + corner - kc, cx + hb, cardTop + corner)
        lineTo(cx + hb, bottom - corner)
        cubicTo(cx + hb, bottom - corner + kc, cx + hb - corner + kc, bottom, cx + hb - corner, bottom)
        lineTo(cx - hb + corner, bottom)
        cubicTo(cx - hb + corner - kc, bottom, cx - hb, bottom - corner + kc, cx - hb, bottom - corner)
        lineTo(cx - hb, cardTop + corner)
        cubicTo(cx - hb, cardTop + corner - kc, cx - hb + corner - kc, cardTop, cx - hb + corner, cardTop)
        lineTo(cx - hw - f, cardTop)
        cubicTo(cx - hw - f + kf, cardTop, cx - hw, cardTop - f + kf, cx - hw, cardTop - f)
        close()
    }
}

// STEP 26: the liquid shape, drawn clockwise. It starts on the top edge of the screen, curves
// in (the shoulder) to the waist, runs down to the card, curves out (the joint) along the
// card's top, goes round the card, and back up the other side. If the card is no wider than
// the waist (the tongue while it flows down, or sideways where the whole card is the
// "waist"), the sides just run straight down. "k" = 0.5523 times a radius makes a cubic
// curve follow a quarter circle.
fun liquidBody(
    cx: Float,
    topEdge: Float,
    waistHalf: Float,
    shoulder: Float,
    joint: Float,
    cardTop: Float,
    bottom: Float,
    cardHalf: Float,
    corner: Float
): Path {
    val path = Path()
    if (bottom <= topEdge + 0.5f || waistHalf <= 0f) return path
    val hb = maxOf(cardHalf, waistHalf)
    val ledge = hb - waistHalf
    val k = 0.5523f
    val above = topEdge - 4f   // a little past the top edge, so no hairline shows there
    if (ledge < 0.5f || cardTop <= topEdge + 0.5f) {
        // Straight sides: shoulders, then down to round bottom corners.
        val c = minOf(corner, hb, (bottom - topEdge) / 2f).coerceAtLeast(0f)
        val s = minOf(shoulder, (bottom - topEdge - c).coerceAtLeast(0f))
        path.moveTo(cx - hb - s, above)
        path.lineTo(cx - hb - s, topEdge)
        path.cubicTo(cx - hb - s + k * s, topEdge, cx - hb, topEdge + s - k * s, cx - hb, topEdge + s)
        path.lineTo(cx - hb, bottom - c)
        path.cubicTo(cx - hb, bottom - c + k * c, cx - hb + c - k * c, bottom, cx - hb + c, bottom)
        path.lineTo(cx + hb - c, bottom)
        path.cubicTo(cx + hb - c + k * c, bottom, cx + hb, bottom - c + k * c, cx + hb, bottom - c)
        path.lineTo(cx + hb, topEdge + s)
        path.cubicTo(cx + hb, topEdge + s - k * s, cx + hb + s - k * s, topEdge, cx + hb + s, topEdge)
        path.lineTo(cx + hb + s, above)
        path.close()
        return path
    }
    val neck = (cardTop - topEdge).coerceAtLeast(0f)
    val j = minOf(joint, ledge / 2f, neck / 2f)
    val s = minOf(shoulder, neck - j).coerceAtLeast(0f)
    // Top corners fit beside the joint; bottom corners can be as round as the card is wide
    // (that's how the bead gets its round bottom).
    val ct = minOf(corner, ledge - j, (bottom - cardTop) / 2f).coerceAtLeast(0f)
    val c = minOf(corner, hb, bottom - cardTop - ct).coerceAtLeast(0f)
    val w = waistHalf
    path.moveTo(cx - w - s, above)
    path.lineTo(cx - w - s, topEdge)
    // left shoulder, waist, joint
    path.cubicTo(cx - w - s + k * s, topEdge, cx - w, topEdge + s - k * s, cx - w, topEdge + s)
    path.lineTo(cx - w, cardTop - j)
    path.cubicTo(cx - w, cardTop - j + k * j, cx - w - j + k * j, cardTop, cx - w - j, cardTop)
    // the card, round its left side, bottom and right side
    path.lineTo(cx - hb + ct, cardTop)
    path.cubicTo(cx - hb + ct - k * ct, cardTop, cx - hb, cardTop + ct - k * ct, cx - hb, cardTop + ct)
    path.lineTo(cx - hb, bottom - c)
    path.cubicTo(cx - hb, bottom - c + k * c, cx - hb + c - k * c, bottom, cx - hb + c, bottom)
    path.lineTo(cx + hb - c, bottom)
    path.cubicTo(cx + hb - c + k * c, bottom, cx + hb, bottom - c + k * c, cx + hb, bottom - c)
    path.lineTo(cx + hb, cardTop + ct)
    path.cubicTo(cx + hb, cardTop + ct - k * ct, cx + hb - ct + k * ct, cardTop, cx + hb - ct, cardTop)
    // right joint, waist, shoulder
    path.lineTo(cx + w + j, cardTop)
    path.cubicTo(cx + w + j - k * j, cardTop, cx + w, cardTop - j + k * j, cx + w, cardTop - j)
    path.lineTo(cx + w, topEdge + s)
    path.cubicTo(cx + w, topEdge + s - k * s, cx + w + s - k * s, topEdge, cx + w + s, topEdge)
    path.lineTo(cx + w + s, above)
    path.close()
    return path
}

// STEP 26b: the upright liquid shape, in three pieces joined together:
// 1. the tongue: black hanging from the top edge, as wide as the waist, curving out into the
//    top edge (the shoulders) and with a round tip. While it's very short it's a round bump
//    (narrower than the waist), so it never looks like a flat tab.
// 2. the body: the bead (a circle) or the card (a rounded box). It turns from one into the
//    other by its corners going from fully round to the card's corners.
// 3. two little curves where the waist meets the body's flat top (only once the top is flat
//    enough to have room for them).
fun liquidDrop(
    cx: Float,
    topEdge: Float,
    waistHalf: Float,
    shoulder: Float,
    joint: Float,
    tongueEnd: Float,
    hasBody: Boolean,
    bodyTop: Float,
    bottom: Float,
    bodyHalf: Float,
    corner: Float,
    bodyShift: Float = 0f   // STEP 28e: the card moved sideways this much (swiped), the waist stays at cx
): Path {
    val k = 0.5523f
    val above = topEdge - 4f
    // 1. The tongue.
    val tongue = Path()
    val len = tongueEnd - topEdge
    if (len > 0.5f && waistHalf > 0f) {
        val hw = minOf(waistHalf, len * 1.2f)
        val c = minOf(hw, len)
        val s = minOf(shoulder, len - c).coerceAtLeast(0f)
        tongue.moveTo(cx - hw - s, above)
        tongue.lineTo(cx - hw - s, topEdge)
        tongue.cubicTo(cx - hw - s + k * s, topEdge, cx - hw, topEdge + s - k * s, cx - hw, topEdge + s)
        tongue.lineTo(cx - hw, tongueEnd - c)
        tongue.cubicTo(cx - hw, tongueEnd - c + k * c, cx - hw + c - k * c, tongueEnd, cx - hw + c, tongueEnd)
        tongue.lineTo(cx + hw - c, tongueEnd)
        tongue.cubicTo(cx + hw - c + k * c, tongueEnd, cx + hw, tongueEnd - c + k * c, cx + hw, tongueEnd - c)
        tongue.lineTo(cx + hw, topEdge + s)
        tongue.cubicTo(cx + hw, topEdge + s - k * s, cx + hw + s - k * s, topEdge, cx + hw + s, topEdge)
        tongue.lineTo(cx + hw + s, above)
        tongue.close()
    }
    if (!hasBody || bottom - bodyTop < 0.5f || bodyHalf <= 0f) return tongue
    // 2. The body.
    val c = minOf(corner, bodyHalf, (bottom - bodyTop) / 2f).coerceAtLeast(0f)
    val body = Path().apply {
        addRoundRect(RoundRect(cx + bodyShift - bodyHalf, bodyTop, cx + bodyShift + bodyHalf, bottom, CornerRadius(c)))
    }
    var shape = Path.combine(PathOperation.Union, tongue, body)
    // 3. The curves where the waist meets the body. (STEP 26f: while the body's top is still
    // round, the bead or the card just starting to grow, the curve follows the round edge
    // instead, so there's no notch either side.)
    val s = minOf(shoulder, (tongueEnd - topEdge) / 2f)
    val w = waistHalf
    val f = minOf(joint, bodyTop - topEdge - s)
    // STEP 28e: while the card is swiped sideways, each side gets its curve only while the
    // card's flat top is still under it (so the neck stays joined, then lets go).
    val reachL = bodyHalf - bodyShift   // how far the card reaches left of the waist's middle
    val reachR = bodyHalf + bodyShift   // ... and right
    if (bodyShift != 0f) {
        if (f > 0.5f) {
            val fillets = Path()
            if (reachL - c >= w + f && reachR - c >= -w) {
                fillets.moveTo(cx - w, bodyTop - f)
                fillets.lineTo(cx - w, bodyTop + 1f)
                fillets.lineTo(cx - w - f, bodyTop + 1f)
                fillets.lineTo(cx - w - f, bodyTop)
                fillets.cubicTo(cx - w - f + k * f, bodyTop, cx - w, bodyTop - f + k * f, cx - w, bodyTop - f)
                fillets.close()
            }
            if (reachR - c >= w + f && reachL - c >= -w) {
                fillets.moveTo(cx + w, bodyTop - f)
                fillets.cubicTo(cx + w, bodyTop - f + k * f, cx + w + f - k * f, bodyTop, cx + w + f, bodyTop)
                fillets.lineTo(cx + w + f, bodyTop + 1f)
                fillets.lineTo(cx + w, bodyTop + 1f)
                fillets.close()
            }
            if (!fillets.isEmpty) shape = Path.combine(PathOperation.Union, shape, fillets)
        }
        return shape
    }
    if (f > 0.5f && bodyHalf > w + 0.5f) {
        val fillets = Path()
        if (bodyHalf - c >= w + f) {
            // The top is flat where the waist meets it: plain quarter curves.
            fillets.moveTo(cx - w, bodyTop - f)
            fillets.lineTo(cx - w, bodyTop + 1f)
            fillets.lineTo(cx - w - f, bodyTop + 1f)
            fillets.lineTo(cx - w - f, bodyTop)
            fillets.cubicTo(cx - w - f + k * f, bodyTop, cx - w, bodyTop - f + k * f, cx - w, bodyTop - f)
            fillets.close()
            fillets.moveTo(cx + w, bodyTop - f)
            fillets.cubicTo(cx + w, bodyTop - f + k * f, cx + w + f - k * f, bodyTop, cx + w + f, bodyTop)
            fillets.lineTo(cx + w + f, bodyTop + 1f)
            fillets.lineTo(cx + w, bodyTop + 1f)
            fillets.close()
        } else {
            // The waist meets a round corner (centre ax, ay, radius c). The curve is a small
            // circle (radius f) touching both the waist's side and the round corner.
            val ay = bodyTop + c
            val gap = w + f - (bodyHalf - c)                   // across, from its centre to the corner's
            val reach = (c + f) * (c + f) - gap * gap
            if (reach > 0f) {
                val dy = sqrt(reach)
                val fy = ay - dy                                // the small circle's centre height
                if (fy >= topEdge + s) {
                    val t = c / (c + f)                         // where it touches the corner, from the corner's centre
                    val angle = Math.toDegrees(kotlin.math.atan2(dy.toDouble(), gap.toDouble())).toFloat()
                    // left
                    val lfx = cx - w - f
                    val lax = cx - bodyHalf + c                 // left corner's centre
                    val lpx = lax - (lax - lfx) * t             // touch point on the corner
                    val lpy = ay - (ay - fy) * t
                    fillets.moveTo(cx - w, fy)
                    fillets.lineTo(cx - w, ay)
                    fillets.lineTo(lpx, lpy)
                    fillets.arcTo(Rect(lfx - f, fy - f, lfx + f, fy + f), angle, -angle, false)
                    fillets.close()
                    // right (mirror)
                    val rfx = cx + w + f
                    val rax = cx + bodyHalf - c
                    val rpx = rax + (rfx - rax) * t
                    val rpy = ay - (ay - fy) * t
                    fillets.moveTo(cx + w, fy)
                    fillets.lineTo(cx + w, ay)
                    fillets.lineTo(rpx, rpy)
                    fillets.arcTo(Rect(rfx - f, fy - f, rfx + f, fy + f), 180f - angle, angle, false)
                    fillets.close()
                }
            }
        }
        if (!fillets.isEmpty) shape = Path.combine(PathOperation.Union, shape, fillets)
    }
    return shape
}

// STEP 26: paints a liquid shape in the finish you picked. left/top/w/h = the card's box (for
// where the shine goes). glint = a tiny bright spot (where the waist meets the card), or null.
fun DrawScope.drawLiquidFinish(
    path: Path,
    finish: Int,
    left: Float,
    top: Float,
    w: Float,
    h: Float,
    u: Float,
    glint: Offset? = null,
    edge: Float = 1f   // STEP 26o: how much of the shiny edge and glow shows (0 = plain black)
) {
    if (edge <= 0.001f) {   // STEP 26o: e.g. the small music pill: plain black, as before
        drawPath(path, Color.Black)
        return
    }
    val glass = finish == FINISH_GLASS
    drawPath(path, if (glass) GLASS_TINT.copy(alpha = GLASS_ALPHA) else Color.Black)
    clipPath(path) {
        // STEP 26h: the inside stays plain black. Only Smoked glass keeps its soft shine.
        if (glass && GLASS_SHEEN > 0f && w > 1f) {
            drawRect(
                Brush.radialGradient(
                    listOf(Color.White.copy(alpha = GLASS_SHEEN), Color.Transparent),
                    center = Offset(left + w / 2f, top + h * 0.22f),
                    radius = maxOf(w * 0.5f, 1f)
                )
            )
        }
        // STEP 26i: a soft glow just inside the card's edge (this replaces the shine that sat
        // in the middle in 26g). Several wide, very faint lines stacked: brightest right at the
        // edge, fading inwards. Only from the card's top down, so the neck stays black.
        if (w > 1f && h > 1f) {
            // STEP 26j: no hard cut at the card's top any more. The glow fades in gently:
            // nothing up at the neck, rising through the joint, full strength a little below
            // the card's top (EDGE_GLOW_FADE).
            val glowFade = Brush.verticalGradient(
                listOf(Color.Transparent, Color.White.copy(alpha = EDGE_GLOW_ALPHA * edge)),
                startY = top - LIQUID_JOINT * u,
                endY = top + EDGE_GLOW_FADE * u
            )
            for (i in 1..EDGE_GLOW_LAYERS) {
                drawPath(
                    path,
                    glowFade,
                    style = Stroke(width = 2f * EDGE_GLOW_WIDTH * u * i / EDGE_GLOW_LAYERS)
                )
            }
        }
        // The wet edge: a line twice as thick, so only its inside half shows. White at the
        // top, fading, then lilac at the bottom, the same on both sides. (STEP 26i: back to
        // exactly how it was in 26g, all the way round.)
        val rimTop = if (glass) minOf(1f, GLOSS_RIM_TOP + 0.2f) else GLOSS_RIM_TOP
        drawPath(
            path,
            Brush.linearGradient(
                listOf(
                    Color.White.copy(alpha = rimTop * edge),
                    Color.White.copy(alpha = 0.16f * edge),
                    LIQUID_LILAC.copy(alpha = GLOSS_RIM_BOTTOM * edge)
                ),
                start = Offset(left + w / 2f, top - 40f * u),
                end = Offset(left + w / 2f, top + maxOf(h, 1f))
            ),
            style = Stroke(width = 2f * GLOSS_RIM_WIDTH * u)
        )
        if (glass) drawPath(path, Color.White.copy(alpha = GLASS_GLOW * edge), style = Stroke(width = 10f * u))
        if (glint != null) {
            drawCircle(
                Brush.radialGradient(
                    listOf(Color.White.copy(alpha = 0.6f), Color.Transparent),
                    center = glint, radius = 6f * u
                ),
                radius = 6f * u, center = glint
            )
        }
    }
}

// STEP 28: the drop styles (Theme > Card > Drop style).
const val DROP_STYLE_POUR = 0
const val DROP_STYLE_CAMERA = 1
val DROP_STYLE_NAMES = listOf("Pour", "From the camera")
val DROP_STYLE_HELP = listOf(
    "Flows down from the top edge of the screen, around the camera, and grows into the card.",
    "Buds out from under the camera and spreads into the card. Nothing above the camera."
)

// STEP 28: cuts a drop shape off at a line (cutY): everything above it is removed. The top of
// what's left gets round corners (round). STEP 28b: with round = waistHalf, the top is a full
// half circle, the top of the loop round the camera.
// cx = the camera's middle, waistHalf = half the waist's width, far = something bigger than
// the screen (how far the cut reaches to the sides and down).
fun cameraCut(shape: Path, cx: Float, cutY: Float, waistHalf: Float, round: Float, far: Float): Path {
    val r = round.coerceIn(0f, waistHalf.coerceAtLeast(0f))
    val keep = Path().apply {
        addRoundRect(
            RoundRect(
                left = cx - waistHalf, top = cutY, right = cx + waistHalf, bottom = cutY + 2f * r + 1f,
                topLeftCornerRadius = CornerRadius(r), topRightCornerRadius = CornerRadius(r),
                bottomRightCornerRadius = CornerRadius.Zero, bottomLeftCornerRadius = CornerRadius.Zero
            )
        )
        addRect(Rect(cx - far, cutY + r, cx + far, cutY + far))
    }
    return Path.combine(PathOperation.Intersect, shape, keep)
}

// STEP 26: the finishes (Theme > Card > Finish).
const val FINISH_GLOSS = 0
const val FINISH_GLASS = 1
val FINISH_NAMES = listOf("Black gloss", "Smoked glass")
val FINISH_HELP = listOf(
    "Solid black with a shiny, wet-looking edge.",
    "Dark tinted glass with a bright edge. Mostly solid, so the words stay easy to read."
)

// Which alert a drop belongs to (ordinary notifications if it doesn't say), and how you've set it up.
private fun defOf(note: Note): AlertDef? = Alerts.def(note.alertId) ?: Alerts.def(NOTIFICATIONS)
private fun styleOf(note: Note): AlertStyle? = defOf(note)?.let { Alerts.style(it) }

// The icon for a side of the pill, if that side is an icon ("icon0", "icon1", ...).
private fun iconOf(def: AlertDef?, choice: String): ImageVector? {
    if (def == null || !choice.startsWith("icon")) return null
    val index = choice.removePrefix("icon").toIntOrNull() ?: return null
    return def.icons.getOrNull(index)
}

// How wide one side of the small pill is, in pixels: an icon's box, its text, or 0 for nothing.
private fun slotWidth(
    choice: String,
    note: Note,
    def: AlertDef?,
    box: Float,
    maxTextW: Float,
    textMeasurer: TextMeasurer,
    fontSize: TextUnit
): Float {
    if (choice.startsWith("icon") || choice == "art" || choice == "bars") return box
    val text = slotText(note, def, choice) ?: return 0f
    return textMeasurer.measure(
        text = text,
        style = TextStyle(fontSize = fontSize, fontWeight = FontWeight.SemiBold),
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
        constraints = Constraints(maxWidth = maxTextW.toInt().coerceAtLeast(0))
    ).size.width.toFloat()
}

// The text for a "value" or "word" side.
private fun slotText(note: Note, def: AlertDef?, choice: String): String? = when (choice) {
    "value" -> when {
        note.value.isNotBlank() -> note.value
        note.alertId == NOTIFICATIONS -> note.app
        else -> def?.value
    }
    "word" -> if (note.alertId == NOTIFICATIONS) note.title.ifBlank { note.app } else def?.word
    else -> null
}

// An icon sitting in its shape, in the accent color. left/top/box are in pixels.
private fun DrawScope.drawShapedIcon(
    painter: Painter,
    shape: DropShape,
    accent: Color,
    left: Float,
    top: Float,
    box: Float,
    alpha: Float
) {
    translate(left, top) {
        drawPath(shapePath(shape, Size(box, box)), color = accent.copy(alpha = 0.22f * alpha))
        val iconSize = box * 0.58f
        val inset = (box - iconSize) / 2f
        translate(inset, inset) {
            with(painter) {
                draw(Size(iconSize, iconSize), alpha = alpha, colorFilter = ColorFilter.tint(accent))
            }
        }
    }
}

// Cover art cut into the chosen shape. left/top/box are in pixels.
private fun DrawScope.drawShapedArt(art: ImageBitmap, shape: DropShape, left: Float, top: Float, box: Float, alpha: Float) {
    translate(left, top) {
        clipPath(shapePath(shape, Size(box, box))) {
            drawImage(
                image = art,
                srcOffset = IntOffset.Zero,
                srcSize = IntSize(art.width, art.height),
                dstOffset = IntOffset.Zero,
                dstSize = IntSize(box.roundToInt(), box.roundToInt()),
                alpha = alpha
            )
        }
    }
}

// STEP 26c: an app's logo, as Android draws it (its own shape), at left/top, box across.
private fun DrawScope.drawAppLogo(logo: ImageBitmap, left: Float, top: Float, box: Float, alpha: Float) {
    drawImage(
        image = logo,
        srcOffset = IntOffset.Zero,
        srcSize = IntSize(logo.width, logo.height),
        dstOffset = IntOffset(left.roundToInt(), top.roundToInt()),
        dstSize = IntSize(box.roundToInt(), box.roundToInt()),
        alpha = alpha
    )
}

// ---- STEP 25: the words on a notification card, fitted into the space it has ----
// Two lines (a small top line and the main line), in the middle between top and bottom. If
// they don't fit, they shrink a little at a time down to TEXT_MIN_SCALE. If they still don't
// fit, it's one line: the top line's words (in their color), then the main line's.
// The styles carry their colors (with the fade already in them), so draw the results with
// drawText(layout, topLeft = ...) and no color.
private class CardLines(
    val first: TextLayoutResult?,   // the small top line (null when it's all on one line)
    val second: TextLayoutResult,   // the main line (or the one line with both)
    val firstTop: Float,
    val secondTop: Float,
    val scale: Float                // 1 = full size, 0.8 = 80%
) {
    val top: Float get() = if (first != null) firstTop else secondTop
    val mid: Float get() = (top + secondTop + second.size.height) / 2f
}

private fun TextStyle.scaledBy(scale: Float): TextStyle =
    if (scale == 1f) this else copy(fontSize = fontSize * scale)

private fun fitCardLines(
    textMeasurer: TextMeasurer,
    first: String, firstStyle: TextStyle, firstW: Int,
    second: String, secondStyle: TextStyle, secondW: Int,
    top: Float, bottom: Float, u: Float
): CardLines {
    val room = bottom - top
    val gap = CARD_LINE_GAP * u
    val scales = listOf(1f, (1f + TEXT_MIN_SCALE) / 2f, TEXT_MIN_SCALE)
    fun measure(text: AnnotatedString, style: TextStyle, w: Int) = textMeasurer.measure(
        text = text,
        style = style,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
        constraints = Constraints(maxWidth = w)
    )

    // Two lines, if there are two and they fit.
    if (first.isNotBlank() && second.isNotBlank()) {
        for (scale in scales) {
            val a = measure(AnnotatedString(first), firstStyle.scaledBy(scale), firstW)
            val b = measure(AnnotatedString(second), secondStyle.scaledBy(scale), secondW)
            val h = a.size.height + gap + b.size.height
            if (h <= room) {
                val y = top + (room - h) / 2f
                return CardLines(a, b, y, y + a.size.height + gap, scale)
            }
        }
    }

    // One line with both (or just the one there is), as big as fits.
    var best: TextLayoutResult? = null
    var bestScale = TEXT_MIN_SCALE
    for (scale in scales) {
        val text = buildAnnotatedString {
            if (first.isNotBlank()) {
                withStyle(firstStyle.scaledBy(scale).toSpanStyle()) { append(first) }
                if (second.isNotBlank()) append("  ")
            }
            if (second.isNotBlank()) {
                withStyle(secondStyle.scaledBy(scale).toSpanStyle()) { append(second) }
            }
        }
        val one = measure(text, secondStyle.scaledBy(scale), minOf(firstW, secondW))
        best = one
        bestScale = scale
        if (one.size.height <= room) break
    }
    val one = best!!
    // Still too tall (a very short card): it sits in the middle and spills out evenly.
    val y = top + (room - one.size.height) / 2f
    return CardLines(null, one, y, y, bestScale)
}

// One side of the small pill (or the right side of the card). edgeX is the side's outer edge:
// things grow rightwards from it on the left side (fromRight = false), leftwards on the right.
private fun DrawScope.drawSlot(
    choice: String,
    note: Note,
    def: AlertDef?,
    st: AlertStyle,
    painter: Painter,
    edgeX: Float,
    fromRight: Boolean,
    centerY: Float,
    box: Float,
    maxTextW: Float,
    alpha: Float,
    textMeasurer: TextMeasurer,
    fontSize: TextUnit,
    art: ImageBitmap? = null,  // the song's cover, for the "art" choice
    barsPhase: Float = 0f,     // STEP 19: where the bouncing bars are (0..1, goes round and round)
    barsAmount: Float = 0f     // STEP 19: 1 = bouncing (playing), 0 = still (paused)
) {
    val accent = Color(st.accent)
    if (choice == "bars") {
        val left = if (fromRight) edgeX - box else edgeX
        drawSoundBars(left, centerY, box, accent, alpha, barsPhase, barsAmount)
        return
    }
    if (choice == "art" && art != null) {
        val left = if (fromRight) edgeX - box else edgeX
        drawShapedArt(art, shapeOf(st.shape), left, centerY - box / 2f, box, alpha)
        return
    }
    if (choice.startsWith("icon") || choice == "art") {   // "art" with no cover: the icon instead
        val left = if (fromRight) edgeX - box else edgeX
        drawShapedIcon(painter, shapeOf(st.shape), accent, left, centerY - box / 2f, box, alpha)
        return
    }
    val text = slotText(note, def, choice) ?: return
    val layout = textMeasurer.measure(
        text = text,
        style = TextStyle(fontSize = fontSize, fontWeight = FontWeight.SemiBold),
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
        constraints = Constraints(maxWidth = maxTextW.toInt().coerceAtLeast(0))
    )
    val x = if (fromRight) edgeX - layout.size.width else edgeX
    drawText(
        textLayoutResult = layout,
        color = (if (choice == "value") accent else Color.White).copy(alpha = alpha),
        topLeft = Offset(x, centerY - layout.size.height / 2f)
    )
}

// STEP 19: four little bars filling a box (left = its left edge, centerY = its middle).
private fun DrawScope.drawSoundBars(
    left: Float,
    centerY: Float,
    box: Float,
    accent: Color,
    alpha: Float,
    phase: Float,
    amount: Float
) {
    val count = 4
    val barW = box * 0.14f
    val gap = (box * 0.72f - count * barW) / (count - 1)
    val startX = left + box * 0.14f
    val still = floatArrayOf(0.35f, 0.6f, 0.45f, 0.3f)
    for (i in 0 until count) {
        val bounce = abs(sin((phase + i * BARS_OFFSET) * 2f * PI.toFloat()))
        val h = box * (still[i] * (1f - amount) + (0.2f + 0.55f * bounce) * amount)
        val x = startX + i * (barW + gap)
        drawRoundRect(
            color = accent.copy(alpha = alpha * (0.55f + 0.45f * amount)),
            topLeft = Offset(x, centerY - h / 2f),
            size = Size(barW, h),
            cornerRadius = CornerRadius(barW / 2f, barW / 2f)
        )
    }
}

// A spot on the music player you can tap (in the window's own pixels, like a tap).
// ---- The chat card's layout ----
// One message bubble. y = its top, measured from the top of the messages part.
private class ChatBubble(
    val layout: TextLayoutResult,
    val label: TextLayoutResult?,   // the sender's name above it (group chats)
    val fromMe: Boolean,
    val sending: Boolean,
    val w: Float,
    val h: Float,
    var y: Float = 0f
)

// Where everything on the chat card goes (pixels, from the card's top, before the text shift).
private class ChatLayout(
    val title: TextLayoutResult,
    val bubbles: List<ChatBubble>,
    val time: TextLayoutResult?,
    val messagesTop: Float,
    val messagesHeight: Float,
    val timeY: Float,
    val rowY: Float,
    val height: Float
)

// Fits the newest messages that fit into CHAT_MESSAGES_HEIGHT (older ones are left off).
private fun layoutChat(chat: Chat, pending: List<String>, cardW: Float, tm: TextMeasurer, u: Float): ChatLayout {
    val title = tm.measure(
        chat.title,
        style = TextStyle(fontSize = 14.sp, fontWeight = FontWeight.Bold),
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
        constraints = Constraints(maxWidth = (cardW - 72f * u).toInt().coerceAtLeast(1))
    )
    // Every message, then your replies that are still sending.
    val items = chat.lines.map { Triple(it, false, it.sender) } +
        pending.map { Triple(ChatLine(it, 0L, "", true), true, "") }
    val textMax = (cardW * CHAT_BUBBLE_MAX - 22f * u).toInt().coerceAtLeast(1)
    val built = ArrayList<ChatBubble>()
    val gap = 5f * u
    var used = 0f
    for (i in items.indices.reversed()) {
        val (line, sending, sender) = items[i]
        val layout = tm.measure(
            line.text,
            style = TextStyle(fontSize = 13.sp),
            maxLines = 6,
            overflow = TextOverflow.Ellipsis,
            constraints = Constraints(maxWidth = textMax)
        )
        // In a group, the sender's name goes above the first of their messages in a row.
        val showName = chat.group && !line.fromMe && sender.isNotBlank() &&
            (i == 0 || items[i - 1].third != sender)
        val label = if (showName) tm.measure(
            sender, style = TextStyle(fontSize = 11.sp), maxLines = 1, overflow = TextOverflow.Ellipsis,
            constraints = Constraints(maxWidth = textMax)
        ) else null
        val h = layout.size.height + 14f * u + (label?.let { it.size.height + 2f * u } ?: 0f)
        val extra = if (built.isEmpty()) h else h + gap
        if (built.isNotEmpty() && used + extra > CHAT_MESSAGES_HEIGHT * u) break
        used += extra
        built.add(ChatBubble(layout, label, line.fromMe, sending, layout.size.width + 22f * u, h))
    }
    built.reverse()
    var y = 0f
    for (b in built) {
        b.y = y
        y += b.h + gap
    }
    // The time of the newest message.
    val lastTime = chat.lines.lastOrNull()?.time ?: 0L
    val time = if (lastTime > 0L) tm.measure(
        java.text.DateFormat.getTimeInstance(java.text.DateFormat.SHORT).format(java.util.Date(lastTime)),
        style = TextStyle(fontSize = 11.sp)
    ) else null

    val messagesTop = 14f * u + 30f * u + 12f * u
    var bottom = messagesTop + used
    val timeY = bottom + 4f * u
    if (time != null) bottom = timeY + time.size.height
    val rowY = bottom + 10f * u
    val height = rowY + CHAT_ROW_HEIGHT * u + 14f * u
    return ChatLayout(title, built, time, messagesTop, used, timeY, rowY, height)
}

private class HitZone(val id: String, val left: Float, val top: Float, val right: Float, val bottom: Float) {
    fun has(p: Offset) = p.x in left..right && p.y in top..bottom
}

// An icon centred on a point. size is in pixels.
private fun DrawScope.drawIconAt(painter: Painter, centerX: Float, centerY: Float, size: Float, tint: Color, alpha: Float) {
    translate(centerX - size / 2f, centerY - size / 2f) {
        with(painter) {
            draw(Size(size, size), alpha = alpha, colorFilter = ColorFilter.tint(tint))
        }
    }
}

// 83000 ms -> "1:23"
private fun timeText(ms: Long): String {
    val total = (ms.coerceAtLeast(0) / 1000).toInt()
    return "${total / 60}:${(total % 60).toString().padStart(2, '0')}"
}

@Composable
private fun DropOverlayContent(
    inbox: ReceiveChannel<DropEvent>,
    camera: Offset,
    cameraSize: Size,
    statusBarBottom: Float,
    screenWidth: Float,
    windowLeft: Float,
    turned: Boolean,
    sideCamera: Offset,
    sideEdge: Int,
    liveTurned: () -> Boolean,
    onActive: (Boolean) -> Unit,
    onFit: (FloatArray?) -> Unit,
    onBoundsReader: (() -> FloatArray?) -> Unit,   // STEP 24
    onNotes: (List<Note>) -> Unit,
    onReply: (ReplyAsk?) -> Unit
) {
    val progress = remember { Animatable(0f) }
    val openAmount = remember { Animatable(1f) }   // 0 = the small pill, 1 = the full card
    val slideX = remember { Animatable(0f) }   // STEP 28d: how far a card has been swiped sideways (px)
    val scope = rememberCoroutineScope()

    val notes = remember { mutableStateListOf<Note>() }
    var job by remember { mutableStateOf<Job?>(null) }
    val textMeasurer = rememberTextMeasurer()
    // Where the drop was last drawn (left, top, right, bottom, in pixels). Taps inside count
    // as "on the drop", taps anywhere else as "outside".
    val dropBounds = remember { FloatArray(4) }

    // The second pill: the small circle beside the main pill, and what's on it.
    var sideNote by remember { mutableStateOf<Note?>(null) }
    // STEP 24 PART 4: true after you put the music away yourself (until the next song).
    var musicClosedByYou by remember { mutableStateOf(false) }
    val sideAmount = remember { Animatable(0f) }   // 0 = tucked into the main pill, 1 = out beside it
    var sideJob by remember { mutableStateOf<Job?>(null) }
    val sideBounds = remember { FloatArray(4) }     // where the circle is, for taps (screen pixels)
    val progressRing by DropSettings.progressRing.state.collectAsState()
    // STEP 22: its ring style, its shape, and how far it keeps from the right side.
    val ringChoice by DropSettings.ringStyle.state.collectAsState()
    val shapeChoice by DropSettings.pillShape.state.collectAsState()
    val keepClear by DropSettings.keepClear.state.collectAsState()
    // STEP 22c: the level fills up smoothly (from empty when the circle appears), and a clock
    // moves the Fill ring's water while the circle shows.
    val sideLevel = sideNote?.value?.let { levelOf(it) }
    val levelAmount = remember { Animatable(0f) }
    var waterClock by remember { mutableLongStateOf(0L) }
    LaunchedEffect(sideLevel) {
        if (sideLevel == null) {
            levelAmount.snapTo(0f)
        } else {
            levelAmount.animateTo(sideLevel, tween(FILL_RISE_MS, easing = FastOutSlowInEasing))
        }
    }
    val waterMoving = sideNote != null && ringChoice == RING_FILL && progressRing && sideLevel != null
    LaunchedEffect(waterMoving) {
        while (waterMoving) {
            withFrameMillis { waterClock = SystemClock.elapsedRealtime() }
        }
    }

    // Chats (Chats.kt): the conversations, and replies still being sent.
    val chats by Chats.all.collectAsState()
    val pendingReplies by Chats.pending.collectAsState()
    // The chat whose reply box is open right now (null = not typing).
    var typingKey by remember { mutableStateOf<String?>(null) }
    // The chat you tapped open (null = it shows as a normal card), and how far it's grown
    // (0 = the normal card, 1 = the chat card).
    var openChatKey by remember { mutableStateOf<String?>(null) }
    val chatAmount = remember { Animatable(0f) }

    // The knobs from the Look and Settings tabs. Changing one redraws the drop straight away.
    val maxExtra by DropSettings.maxExtra.state.collectAsState()
    val cardHeight by DropSettings.cardHeight.state.collectAsState()
    val cardHeightSide by DropSettings.cardHeightSide.state.collectAsState()   // STEP 25
    val cardCorner by DropSettings.cardCorner.state.collectAsState()
    val cardMaxWidth by DropSettings.cardMaxWidth.state.collectAsState()
    val pillWidth by DropSettings.pillWidth.state.collectAsState()
    val pillLength by DropSettings.pillLength.state.collectAsState()
    val showRing = false   // STEP 26k: the blue ring is gone (it no longer matched the new drop)
    val textBelowStatusBar by DropSettings.textBelowStatusBar.state.collectAsState()
    // Each alert's page. A change there shows straight away too.
    val styles by Alerts.styles.collectAsState()
    // What's playing, for the music player.
    val track by NowPlaying.track.collectAsState()
    // The heart, shuffle and repeat, and the lyrics.
    val liked by NowPlaying.liked.collectAsState()
    val shuffleOn by NowPlaying.shuffle.collectAsState()
    val repeatMode by NowPlaying.repeat.collectAsState()
    val lyricsState by Lyrics.state.collectAsState()
    // 0 = the player, 1 = the player pulled down with the lyrics showing.
    val lyricsAmount = remember { Animatable(0f) }
    // Ticks every frame while the player is open and playing, to move the bar and the lyrics.
    var clock by remember { mutableLongStateOf(SystemClock.elapsedRealtime()) }
    // The player's buttons, the bar and the handle: where they are, for taps. Filled in when
    // the player is drawn.
    val hits = remember { ArrayList<HitZone>() }
    // For opening the music app.
    val appContext = LocalContext.current
    // STEP 26c: app logos for the cards, by app name (found through the apps Drop has seen).
    // Only found logos are kept, so an app Drop hasn't listed yet gets tried again next time.
    val appLogos = remember { HashMap<String, ImageBitmap>() }
    fun appLogo(appName: String): ImageBitmap? {
        appLogos[appName]?.let { return it }
        val pkg = DropSettings.seenApps.value.firstOrNull { it.name == appName }?.pkg ?: return null
        val logo = try {
            appContext.packageManager.getApplicationIcon(pkg).toBitmap(144, 144).asImageBitmap()
        } catch (e: Exception) {
            null
        } ?: return null
        appLogos[appName] = logo
        return logo
    }
    // Taps arrive in the window's own coordinates; this turns them into screen coordinates.
    val currentLeft by rememberUpdatedState(windowLeft)

    // The newest drop, its alert, and how you've set that alert up.
    val top = notes.firstOrNull()
    val topDef = top?.let { defOf(it) }
    val topStyle = topDef?.let { styles[it.id] ?: Alerts.defaults(it) }

    // ---- STEP 23: the card banner ----
    // It starts when a new card begins to spread out of the camera, plays once, then the
    // card is plain black again. (Not on music.) bannerStart = when it started (0 = not playing).
    val bannerChoice by DropSettings.cardBanner.state.collectAsState()
    val finishChoice by DropSettings.cardFinish.state.collectAsState()   // STEP 26
    val dropStyleChoice by DropSettings.dropStyle.state.collectAsState()   // STEP 28
    val bannerDarken by DropSettings.bannerDarken.state.collectAsState()
    val bannerVersion by CardBannerFile.version.collectAsState()
    val bannerPic = remember(bannerChoice, bannerVersion) {
        if (bannerChoice == BANNER_CUSTOM) CardBannerFile.load(appContext) else null
    }
    val bannerKey = top?.takeIf { it.alertId != MEDIA }?.key
    var bannerStart by remember { mutableLongStateOf(0L) }
    var bannerNow by remember { mutableLongStateOf(0L) }
    LaunchedEffect(bannerKey, bannerChoice, bannerVersion) {
        bannerStart = 0L
        if (bannerKey == null || bannerChoice == BANNER_OFF) return@LaunchedEffect
        snapshotFlow { progress.value }.first { it >= 2.3f }   // wait until the card starts to spread
        restartBanner(bannerPic)
        val start = SystemClock.elapsedRealtime()
        bannerNow = start
        bannerStart = start
        val end = start + bannerLength(bannerChoice)
        while (bannerNow < end) {
            withFrameMillis { bannerNow = SystemClock.elapsedRealtime() }
        }
        stopBanner(bannerPic)
        bannerStart = 0L
    }
    // The pictures for the icons. The left one is also the icon on the open card.
    val fallbackIcon = Icons.Rounded.Notifications
    val leftPainter = rememberVectorPainter(
        iconOf(topDef, topStyle?.left ?: "") ?: topDef?.icons?.firstOrNull() ?: fallbackIcon
    )
    val rightPainter = rememberVectorPainter(
        iconOf(topDef, topStyle?.right ?: "") ?: topDef?.icons?.firstOrNull() ?: fallbackIcon
    )
    // The second pill's icon.
    val sideDef = sideNote?.let { defOf(it) }
    val sideStyle = sideDef?.let { styles[it.id] ?: Alerts.defaults(it) }
    val sidePainter = rememberVectorPainter(
        iconOf(sideDef, sideStyle?.left ?: "") ?: iconOf(sideDef, sideStyle?.right ?: "")
            ?: sideDef?.icons?.firstOrNull() ?: fallbackIcon
    )
    // STEP 22: the ring uses the alert's own color (set on its page).
    val sideAccent = sideStyle?.let { Color(it.accent) } ?: Color(0xFFC3B1FF)
    // The player's buttons.
    val previousPainter = rememberVectorPainter(Icons.Rounded.SkipPrevious)
    val nextPainter = rememberVectorPainter(Icons.Rounded.SkipNext)
    val playPainter = rememberVectorPainter(Icons.Rounded.PlayArrow)
    val pausePainter = rememberVectorPainter(Icons.Rounded.Pause)
    val heartPainter = rememberVectorPainter(Icons.Rounded.Favorite)
    val heartOutlinePainter = rememberVectorPainter(Icons.Rounded.FavoriteBorder)
    val shufflePainter = rememberVectorPainter(Icons.Rounded.Shuffle)
    val repeatPainter = rememberVectorPainter(Icons.Rounded.Repeat)
    val repeatOnePainter = rememberVectorPainter(Icons.Rounded.RepeatOne)
    // The chat card's "mark as read" button, and the clock on a reply that's still sending.
    val readPainter = rememberVectorPainter(Icons.Rounded.DoneAll)
    val sendingPainter = rememberVectorPainter(Icons.Rounded.Schedule)

    // STEP 21 PART 2: sideways, music sits on the real camera at the side, apart from the rest.
    val sideMusicOn = SIDEWAYS_MUSIC_ON_CAMERA && turned && sideEdge != 0
    // STEP 21 PART 3: the reach slider, and the camera's size (to reach past it).
    val sideReach by DropSettings.sideReach.state.collectAsState()
    // STEP 31: the camera height saved for the screen the drop is on.
    val lineUpsNow by DropSettings.lineUps.collectAsState()
    val dropScreenNow by DropSettings.dropScreen.collectAsState()
    val camHeightDp = (lineUpsNow[dropScreenNow] ?: LineUp()).h
    val sideMusicNow by rememberUpdatedState(sideMusicOn)
    val sideEdgeNow by rememberUpdatedState(sideEdge)
    // STEP 21 PART 7: sideways, how far the top-centre card has slid up and away (0..1), and
    // how far down it reached when it started.
    // (Read straight from the window, so it's right even before the drawing catches up.)
    val readTurned by rememberUpdatedState(liveTurned)
    fun turnedNow(): Boolean = readTurned()
    val pxPerDp = LocalDensity.current.density
    val liftAmount = remember { Animatable(0f) }
    val liftFrom = remember { FloatArray(1) }
    // How many drops are stacked under the newest (the music on the camera doesn't count).
    fun stackCount(): Int =
        notes.count { !(sideMusicNow && it.alertId == MEDIA) }.coerceAtLeast(1) - 1

    val stackAmount by animateFloatAsState(
        targetValue = stackCount().coerceIn(0, maxExtra).toFloat(),
        animationSpec = spring(dampingRatio = 0.6f, stiffness = 120f),
        label = "stack"
    )

    // The drop is fully back in the camera: hide the window so taps go through again.
    fun finish() {
        if (typingKey != null) {
            typingKey = null
            onReply(null)
        }
        notes.clear()
        sideJob?.cancel()
        sideNote = null
        scope.launch { sideAmount.snapTo(0f) }
        scope.launch { lyricsAmount.snapTo(0f) }
        openChatKey = null
        scope.launch { chatAmount.snapTo(0f) }
        onActive(false)
    }

    // STEP 21 PART 7: sideways, a card at the top centre slides straight up off the screen
    // when it goes, instead of shrinking back into a drop. true = it's that kind of card.
    fun liftsAway(): Boolean {
        if (!turnedNow()) return false
        val first = notes.firstOrNull() ?: return true
        return !(sideMusicNow && first.alertId == MEDIA)   // music on the side camera sinks into it
    }

    // Slides the card at the top centre up and off the screen (sideways).
    suspend fun liftUp() {
        liftFrom[0] = dropBounds[3]   // how far down the card reaches now
        liftAmount.animateTo(1f, tween(SIDEWAYS_LIFT_MS, easing = FastOutSlowInEasing))
    }

    // Small pill or full card, to suit the newest drop's "Expand" choice.
    fun settleShape(animate: Boolean) {
        val note = notes.firstOrNull() ?: return
        val target = if (styleOf(note)?.expand == EXPAND_RIGHT_AWAY) 1f else 0f
        scope.launch { lyricsAmount.snapTo(0f) }
        scope.launch {
            if (animate) {
                openAmount.animateTo(target, spring(dampingRatio = 0.75f, stiffness = 260f))
            } else {
                openAmount.snapTo(target)
            }
        }
    }

    // STEP 24 PART 4: the music pill to bring back, or null. Only when music is playing right
    // now, it isn't on the drop already, Media & music is on, and you didn't swipe it away.
    fun musicToShow(): Note? {
        if (musicClosedByYou) return null
        if (notes.any { it.alertId == MEDIA }) return null
        if (!DropSettings.enabled.value || !Alerts.isOn(MEDIA)) return null
        val t = NowPlaying.track.value ?: return null
        if (!t.playing || t.title.isBlank()) return null
        val line = listOf(t.artist, t.app).filter { it.isNotBlank() }.joinToString(" · ")
        val music = Note(MEDIA_KEY, t.app, t.title, line, alertId = MEDIA, value = t.app)
        // Only music that stays until closed ("Close after: Never", how it starts).
        if (styleOf(music)?.seconds != 0) return null
        return music
    }

    // Pulls the whole drop back up into the camera (sideways: slides the card up and away).
    fun retract() {
        val music = musicToShow()   // STEP 24 PART 4
        job?.cancel()
        job = scope.launch {
            if (music != null) {
                // STEP 24 PART 4: the notification goes, but the music is still playing: the
                // card folds back into the music pill instead of the whole drop going up.
                Log.i(LOG_TAG, "MEDIA: the notification went and music is still playing, the music pill comes back")
                if (typingKey != null) {
                    typingKey = null
                    onReply(null)
                }
                openChatKey = null
                chatAmount.snapTo(0f)
                if (liftsAway()) {
                    liftUp()
                    notes.clear()
                    notes.add(music)
                    settleShape(animate = false)
                    liftAmount.snapTo(0f)
                } else {
                    notes.clear()
                    notes.add(music)
                    settleShape(animate = true)
                }
                if (progress.value < 3f) progress.animateTo(3f, tween(300))
                awaitCancellation()   // music stays until it stops or you put it away
            }
            if (liftsAway()) {
                liftUp()
                progress.snapTo(0f)
                finish()
                liftAmount.snapTo(0f)
            } else {
                progress.animateTo(0f, tween(600))
                finish()
            }
        }
    }

    // Waits for the newest drop's "Close after", then pulls the drop back up.
    // Never (0) waits until something else closes it.
    suspend fun waitThenClose() {
        var seconds = notes.firstOrNull()?.let { styleOf(it)?.seconds } ?: DropSettings.showSeconds.value
        // A chat you tapped open: stays until you close it (or CHAT_OPEN_SECONDS).
        val first = notes.firstOrNull()
        if (first != null && openChatKey == first.key) seconds = CHAT_OPEN_SECONDS
        if (seconds <= 0) awaitCancellation()
        delay(seconds * 1000L)
        // Anything that stays until closed (like music) stays; the rest lets go.
        val keep = notes.filter { styleOf(it)?.seconds == 0 }
        if (keep.isNotEmpty()) {
            if (sideMusicNow && keep.all { it.alertId == MEDIA } && notes.firstOrNull()?.alertId != MEDIA) {
                // STEP 21 PART 2: the card at the top centre goes back up; the music stays on the camera.
                // (PART 7: it slides straight up.)
                liftUp()
                notes.retainAll(keep.toSet())
                settleShape(animate = false)
                liftAmount.snapTo(0f)
            } else {
                notes.retainAll(keep.toSet())
                settleShape(animate = true)
            }
            awaitCancellation()
        }
        // STEP 24 PART 4: music still playing (but no longer on the drop): bring it back.
        if (musicToShow() != null) {
            retract()
            awaitCancellation()
        }
        if (liftsAway()) {   // STEP 21 PART 7
            liftUp()
            progress.snapTo(0f)
            finish()
            liftAmount.snapTo(0f)
        } else {
            progress.animateTo(0f, tween(600))
            finish()
        }
    }

    fun showNote(note: Note) {
        if (note.alertId == MEDIA) musicClosedByYou = false   // STEP 24 PART 4: a new song
        val wasOnTop = notes.firstOrNull()?.key == note.key
        val existing = notes.indexOfFirst { it.key == note.key }
        if (existing >= 0) {
            if (notes[existing] == note) return   // nothing actually changed
            notes.removeAt(existing)
        } else {
            // The drop is full: let go of the oldest one (it's still in the shade).
            // Anything that stays until closed (music) is never the one let go.
            while (notes.isNotEmpty() && notes.size >= DropSettings.maxExtra.value + 1) {
                val oldest = notes.indexOfLast { styleOf(it)?.seconds != 0 }
                if (oldest < 0) break
                if (oldest == 0 && openChatKey != null && notes[0].key == openChatKey) break   // never the open chat
                notes.removeAt(oldest)
            }
        }
        onActive(true)                            // show the window (and find the camera)
        // A chat is open (you're reading or typing): this waits underneath, and shows when
        // you close the chat.
        val openChat = notes.firstOrNull()?.takeIf { it.key == openChatKey }
        if (openChat != null && note.key != openChat.key) {
            notes.add(1, note)
            return
        }
        // STEP 21 PART 2: sideways, a new song (or the music updating) waits under the card at
        // the top centre: the music pill on the camera just changes.
        // STEP 24 PART 4: upright too. Before, upright, the new song jumped on top and the card
        // under it was let go as soon as the music settled.
        // (Not while the drop is already going back up: then the music drops as usual.)
        val goingAway = (progress.isRunning && progress.targetValue < 0.5f) ||
            (liftAmount.isRunning && liftAmount.targetValue > 0.5f)
        if (note.alertId == MEDIA && notes.isNotEmpty() && notes[0].alertId != MEDIA && !goingAway) {
            notes.add(1, note)
            return
        }
        // STEP 21 PART 2: sideways, with only music showing (on the camera), a new card drops
        // fresh from the top centre.
        val freshCentre = sideMusicNow && note.alertId != MEDIA &&
            notes.isNotEmpty() && notes.all { it.alertId == MEDIA }
        notes.add(0, note)
        // A new drop on top picks its own shape. (The same one updating, like the volume
        // going up and up, keeps the shape you tapped it into.)
        if (!wasOnTop) settleShape(animate = progress.value >= 2f && !freshCentre)

        // "Around the camera" doesn't fall, so it skips most of the falling time.
        val around = styleOf(note)?.around == true
        job?.cancel()
        job = scope.launch {
            if (freshCentre) progress.snapTo(0f)   // STEP 21 PART 2
            if (liftAmount.value > 0f) liftAmount.snapTo(0f)   // STEP 21 PART 7: something new came in while lifting
            // STEP 21 PART 8: sideways, a new card at the top centre slides down from the top
            // edge (the way it leaves), instead of falling as a drop.
            val slideIn = turnedNow() && !(sideMusicNow && note.alertId == MEDIA) && progress.value < 2.9f
            if (slideIn) {
                liftFrom[0] = (SIDEWAYS_TOP + DropSettings.cardHeightSide.value + 30f) * pxPerDp   // STEP 25: its own height
                liftAmount.snapTo(1f)
                progress.snapTo(3f)
                liftAmount.animateTo(0f, tween(SIDEWAYS_DROP_MS, easing = FastOutSlowInEasing))
            }
            // STEP 26: a notification flows down, gathers into a bead and grows into the card,
            // then stops (no bounce). Music and "Around the camera" keep their old timing.
            // STEP 26c: all three parts as one smooth motion (the time left is shared out if it
            // was already part way).
            val liquidNote = !around && note.alertId != MEDIA
            if (liquidNote && progress.value < 3f) {
                val left = ((3f - progress.value) / 3f).coerceIn(0f, 1f)
                // STEP 28: "From the camera" has a shorter trip, so it takes a little less time.
                val arriveMs = if (DropSettings.dropStyle.value == DROP_STYLE_CAMERA) CAMERA_ARRIVE_MS else LIQUID_ARRIVE_MS
                progress.animateTo(3f, tween((arriveMs * left).toInt().coerceAtLeast(120), easing = FastOutSlowInEasing))
            }
            if (progress.value < 1f) {
                progress.animateTo(1f, tween(if (around) AROUND_SWELL_MS else 170, easing = LinearEasing))
            }
            if (progress.value < 2f) {
                progress.animateTo(2f, tween(if (around) AROUND_FALL_MS else 300, easing = FastOutLinearInEasing))
            }
            if (progress.value < 3f) {
                progress.animateTo(
                    3f,
                    tween(460, easing = CubicBezierEasing(0.34f, 1.56f, 0.64f, 1f))
                )
            }
            waitThenClose()
        }
    }

    // Opens the small pill into the full card, and starts its timer again. For music,
    // lyrics = true also pulls the player down to show the lyrics.
    // The music player folds back into the pill by itself after MEDIA_OPEN_SECONDS, unless
    // the lyrics are showing (you're reading them).
    fun openTop(lyrics: Boolean) {
        val isMedia = notes.firstOrNull()?.alertId == MEDIA
        val withLyrics = lyrics && isMedia && !sideMusicNow   // STEP 21 PART 2: no lyrics sideways
        job?.cancel()
        job = scope.launch {
            launch { openAmount.animateTo(1f, spring(dampingRatio = 0.7f, stiffness = 260f)) }
            launch {
                lyricsAmount.animateTo(if (withLyrics) 1f else 0f, spring(dampingRatio = 0.8f, stiffness = 200f))
            }
            if (isMedia && !withLyrics) {
                delay(MEDIA_OPEN_SECONDS * 1000L)
                openAmount.animateTo(0f, spring(dampingRatio = 0.8f, stiffness = 260f))
            }
            waitThenClose()
        }
    }

    // Opens the card, keeping the lyrics as they are (after a button press, say).
    fun expandTop() = openTop(lyrics = lyricsAmount.targetValue > 0.5f)

    // Folds the open card back into the small pill (the music player, when you're done with it).
    fun foldBack() {
        job?.cancel()
        job = scope.launch {
            launch { lyricsAmount.animateTo(0f, spring(dampingRatio = 0.8f, stiffness = 260f)) }
            launch { openAmount.animateTo(0f, spring(dampingRatio = 0.8f, stiffness = 260f)) }
            waitThenClose()
        }
    }

    // After the newest one goes, the next one takes its place with its own shape and timer.
    fun nextOrRetract() {
        if (notes.isEmpty()) {
            retract()
            return
        }
        settleShape(animate = true)
        if (progress.value >= 2.99f) {
            job?.cancel()
            job = scope.launch { waitThenClose() }
        }
    }

    // STEP 21 PART 5: music that's the only thing showing sinks back into the camera (it stays
    // in the list until it's gone), upright and sideways. Before, it was taken away first, so
    // the pill vanished and an empty drop went up (sideways: from the top centre).
    fun sinkMusicIntoCamera(key: String): Boolean {
        val only = notes.singleOrNull() ?: return false
        // STEP 26m: not just music. Any pill alert (flashlight, Wi-Fi, battery...) on its own
        // also stays in the list while it sinks back, so it goes back up as a pill and doesn't
        // turn into an empty liquid drop on the way out. Only notification cards are taken out first.
        if (only.key != key || only.alertId == NOTIFICATIONS) return false
        if (typingKey != null) {
            typingKey = null
            onReply(null)
        }
        retract()
        return true
    }

    fun removeNote(key: String) {
        val index = notes.indexOfFirst { it.key == key }
        if (index < 0) return
        if (sinkMusicIntoCamera(key)) return   // STEP 21 PART 5
        if (typingKey == key) {
            typingKey = null
            onReply(null)
        }
        notes.removeAt(index)
        if (index == 0) nextOrRetract() else if (notes.isEmpty()) retract()
    }

    // Lets go of the newest one. The next one takes its place, or the drop goes back up.
    fun dismissTop() {
        if (notes.isEmpty()) return
        if (notes[0].alertId == MEDIA) musicClosedByYou = true   // STEP 24 PART 4
        if (sinkMusicIntoCamera(notes[0].key)) return   // STEP 21 PART 5
        if (typingKey != null) {
            typingKey = null
            onReply(null)
        }
        notes.removeAt(0)
        nextOrRetract()
    }

    // STEP 20: closes the newest drop, but anything that stays until closed (music) stays.
    // With nothing like that underneath, the whole drop goes back up, like before.
    fun letGoTop() {
        if (notes.isEmpty()) return
        val keep = notes.drop(1).filter { styleOf(it)?.seconds == 0 }
        if (keep.isEmpty()) {
            retract()
            return
        }
        if (typingKey != null) {
            typingKey = null
            onReply(null)
        }
        notes.retainAll(keep.toSet())
        nextOrRetract()
    }

    // "Close on": a tap outside or a swipe up puts the whole drop away, if the newest drop's
    // alert allows it.
    fun tapOutside() {
        // While typing, taps on the keyboard count as "outside" too: ignore them all.
        if (typingKey != null) return
        val note = notes.firstOrNull() ?: return
        val st = styleOf(note) ?: return
        if (note.alertId == MEDIA && openAmount.value > 0.5f) {
            foldBack()           // the open player: back to the pill
        } else if (openChatKey == note.key) {
            dismissTop()         // an open chat: put it away
        } else if (st.closeTapOutside) {
            if (note.alertId == MEDIA) musicClosedByYou = true   // STEP 24 PART 4
            letGoTop()
        }
    }


    // Swipe up: lyrics away, then the player folds into the pill, then (if allowed) it all goes.
    fun swipeUp() {
        val note = notes.firstOrNull() ?: return
        val st = styleOf(note) ?: return
        when {
            note.alertId == MEDIA && lyricsAmount.targetValue > 0.5f -> openTop(lyrics = false)
            note.alertId == MEDIA && openAmount.targetValue > 0.5f -> foldBack()
            openChatKey == note.key -> dismissTop()   // STEP 27: works while typing too (closes the reply box)
            st.closeSwipeUp -> {
                if (note.alertId == MEDIA) musicClosedByYou = true   // STEP 24 PART 4: you put it away
                letGoTop()
            }
        }
    }

    // STEP 28d: true when a sideways swipe should close the top card (not music; the same
    // rules as swiping up).
    fun sideSwipeCloses(): Boolean {
        val note = notes.firstOrNull() ?: return false
        if (note.alertId == MEDIA) return false
        if (openChatKey == note.key) return true
        return styleOf(note)?.closeSwipeUp == true
    }

    // STEP 28d: a sideways swipe let go. Far or fast enough: slide away and close (like
    // swipe up). Otherwise: slide back.
    fun sideSwipeEnd(dx: Float, speed: Float, farPx: Float, flingPx: Float, outPx: Float) {
        scope.launch {
            if (sideSwipeCloses() && (abs(dx) > farPx || (abs(speed) > flingPx && speed * dx > 0f))) {
                // STEP 28g (Kai): exactly like a swipe up. Nothing moves sideways.
                swipeUp()
            }
        }
    }

    // A tap on a message's normal card: it grows into the chat card (history + reply field),
    // and its timer starts again.
    fun openChat(key: String) {
        openChatKey = key
        job?.cancel()
        job = scope.launch {
            launch { openAmount.animateTo(1f, spring(dampingRatio = 0.7f, stiffness = 260f)) }
            launch { chatAmount.animateTo(1f, spring(dampingRatio = 0.8f, stiffness = 260f)) }
            waitThenClose()
        }
    }

    // Pull down: the pill opens; the open player stretches to show the lyrics.
    // STEP 29: on a message card, this is the way into the chat card (reply window) now.
    // On other notification cards it does nothing (a small "On tap" pill opens into the card).
    fun pullDown() {
        val note = notes.firstOrNull() ?: return
        if (progress.value < 2.9f) return
        val st = styleOf(note)
        if (note.alertId == MEDIA) {
            openTop(lyrics = openAmount.targetValue > 0.5f)
        } else if (note.alertId == NOTIFICATIONS && Chats.has(note.key) && openChatKey != note.key) {
            Log.i(LOG_TAG, "TAP: swipe down, opening the chat card")   // STEP 29
            openChat(note.key)
        } else if (openAmount.targetValue < 0.5f && st?.expand == EXPAND_ON_TAP) {
            expandTop()
        }
    }

    // ---- Chats ----
    // Opens the reply box over the chat's reply field. The card stays open while you type.
    fun startReply(key: String, hint: String, rect: FloatArray) {
        typingKey = key
        job?.cancel()
        onReply(ReplyAsk(key, hint, rect[0], rect[1], rect[2], rect[3]))
    }

    // The reply box closed: sent (the card shows your reply) or cancelled. The card's timer
    // starts again either way.
    fun replyClosed(key: String) {
        if (typingKey == key) typingKey = null
        if (notes.firstOrNull()?.key != key) return
        job?.cancel()
        job = scope.launch { waitThenClose() }
    }

    // While typing: if the card grows (a new message came in), move the box with the field.
    LaunchedEffect(typingKey) {
        val key = typingKey ?: return@LaunchedEffect
        val hint = Chats.all.value[key]?.let { "Reply on ${it.app}" } ?: ""
        while (true) {
            withFrameMillis { }
            val hit = hits.firstOrNull { it.id == "reply" } ?: continue
            onReply(ReplyAsk(key, hint, hit.left + currentLeft, hit.top, hit.right + currentLeft, hit.bottom, moveOnly = true))
        }
    }

    // Closes the reply box without sending (a tap on the card while typing).
    fun cancelReply() {
        val key = typingKey ?: return
        onReply(null)
        replyClosed(key)
    }

    // ---- The second pill ----
    // Tucks the small circle back into the main pill.
    fun hideSide() {
        sideJob?.cancel()
        sideJob = scope.launch {
            sideAmount.animateTo(0f, tween(220))
            sideNote = null
            if (notes.isEmpty()) finish()   // STEP 22d: it was on its own: hide the window again
        }
    }

    // Shows an alert in the small circle. The same alert again (the volume going up and up)
    // just updates it and starts its timer again.
    fun showSide(note: Note) {
        if (notes.isEmpty()) onActive(true)       // STEP 22d: on its own, beside the camera
        sideNote = note
        sideJob?.cancel()
        sideJob = scope.launch {
            sideAmount.animateTo(1f, spring(dampingRatio = 0.55f, stiffness = 320f))
            val seconds = styleOf(note)?.seconds ?: SIDE_PILL_SECONDS
            if (seconds <= 0) awaitCancellation()   // stays until its alert ends
            delay(seconds * 1000L)
            sideAmount.animateTo(0f, tween(220))
            sideNote = null
            if (notes.isEmpty()) finish()   // STEP 22d: it was on its own: hide the window again
        }
    }

    // Does this alert go to the small circle? Yes when the main pill is busy with something
    // that stays (like music) and this is a short alert (not a notification, not music).
    fun goesSide(note: Note): Boolean {
        if (!DropSettings.secondPill.value) return false
        if (sideNote?.key == note.key) return true
        if (note.alertId == NOTIFICATIONS || note.alertId == MEDIA) return false
        if (notes.any { it.key == note.key }) return false
        // STEP 22d: nothing showing (and the phone upright): volume and the like show only as
        // the small circle beside the camera, no card.
        if (notes.isEmpty() && progress.targetValue < 0.5f && note.alertId in SOLO_SIDE_ALERTS && !turnedNow()) return true
        val main = notes.firstOrNull() ?: return false
        return styleOf(main)?.seconds == 0 && progress.targetValue > 2.5f
    }

    // A tap inside the window: on the drop, or around it.
    // STEP 24 PART 3: true when a finger landed on the drop (or the small circle), with a
    // little room around it. Swipes that start anywhere else are someone using their phone
    // (scrolling an app while the drop arrives), not a swipe on the drop, so they're ignored.
    fun onDrop(at: Offset): Boolean {
        val x = at.x + currentLeft   // window -> screen coordinates
        val y = at.y
        val room = DRAG_START_ROOM * pxPerDp
        val onCard = notes.isNotEmpty() &&
            x in (dropBounds[0] - room)..(dropBounds[2] + room) && y in (dropBounds[1] - room)..(dropBounds[3] + room)
        val onCircle = sideNote != null &&
            x in (sideBounds[0] - room)..(sideBounds[2] + room) && y in (sideBounds[1] - room)..(sideBounds[3] + room)
        return onCard || onCircle
    }

    // STEP 29: a tap on a notification card: open its app and let go of the card.
    fun openAppFor(note: Note) {
        if (!TapOpen.open(appContext, note.key)) {
            Log.i(LOG_TAG, "TAP: nothing to open for ${note.app}, just closing the card")
        }
        dismissTop()
    }

    fun tapAt(tap: Offset) {
        val position = Offset(tap.x + currentLeft, tap.y)   // window -> screen coordinates
        // On the small circle: put it away.
        if (sideNote != null && position.x in sideBounds[0]..sideBounds[2] &&
            position.y in sideBounds[1]..sideBounds[3]
        ) {
            hideSide()
            return
        }
        val note = notes.firstOrNull() ?: return
        val inside = position.x in dropBounds[0]..dropBounds[2] && position.y in dropBounds[1]..dropBounds[3]
        if (!inside) {
            tapOutside()
            return
        }
        val st = styleOf(note)
        // The open chat card: the reply field, mark as read, or anywhere else to open the chat.
        val chat = if (note.alertId == NOTIFICATIONS) Chats.all.value[note.key] else null
        // A message still showing as a normal card (or the small pill).
        // STEP 29: a tap opens the app now. Swipe down for the chat card (see pullDown()).
        if (chat != null && openChatKey != note.key) {
            if (progress.value >= 2.9f) openAppFor(note)
            return
        }
        if (chat != null && openAmount.value > 0.5f) {
            val hit = hits.firstOrNull { it.has(tap) }
            if (typingKey != null) {
                when (hit?.id) {
                    "read" -> {
                        Chats.markRead(appContext, note.key)
                        dismissTop()
                    }
                    "reply" -> {}            // the reply box is right there
                    else -> cancelReply()    // a tap elsewhere on the card: stop typing
                }
                return
            }
            when (hit?.id) {
                "reply" -> startReply(
                    note.key, "Reply on ${chat.app}",
                    floatArrayOf(hit.left + currentLeft, hit.top, hit.right + currentLeft, hit.bottom)
                )
                "read" -> {
                    Chats.markRead(appContext, note.key)
                    dismissTop()
                }
                else -> {
                    Chats.open(appContext, note.key)
                    dismissTop()
                }
            }
            return
        }
        // The open music player: its buttons, the bar, the handle, or anywhere else to fold it back.
        if (note.alertId == MEDIA && openAmount.value > 0.5f) {
            // (The player's spots are kept in window coordinates, like the tap.)
            val hit = hits.firstOrNull { it.has(tap) }
            when (hit?.id) {
                "like" -> NowPlaying.toggleLike()
                "shuffle" -> NowPlaying.toggleShuffle()
                "prev" -> NowPlaying.previous()
                "play" -> NowPlaying.playPause()
                "next" -> NowPlaying.next()
                "repeat" -> NowPlaying.cycleRepeat()
                "seek" -> {
                    val t = NowPlaying.track.value
                    if (hit != null && t != null && t.duration > 0) {
                        val f = ((tap.x - hit.left) / (hit.right - hit.left)).coerceIn(0f, 1f)
                        NowPlaying.seekTo((t.duration * f).toLong())
                    }
                }
                "handle" -> {
                    openTop(lyrics = lyricsAmount.targetValue < 0.5f)   // lyrics on / off
                    return
                }
                "lyrics" -> return   // reading: leave it be
                else -> {
                    // Anywhere else on the player: open the music app, and fold back to the pill.
                    NowPlaying.openApp(appContext)
                    foldBack()
                    return
                }
            }
            expandTop()          // a button was pressed: keep the player open a bit longer
            return
        }
        val tapToOpen = st?.expand == EXPAND_ON_TAP || note.alertId == MEDIA   // music always opens
        if (openAmount.value < 0.5f && tapToOpen && progress.value >= 2.9f) {
            expandTop()          // small pill + "On tap": open the card
        } else if (note.alertId == NOTIFICATIONS) {
            openAppFor(note)     // STEP 29: a notification card: open its app
        } else {
            dismissTop()         // otherwise, as before: let go of the newest one
        }
    }

    LaunchedEffect(Unit) {
        for (event in inbox) {
            when (event) {
                is DropEvent.Posted ->
                    if (goesSide(event.note)) showSide(event.note) else showNote(event.note)
                is DropEvent.Removed ->
                    if (sideNote?.key == event.key) hideSide() else removeNote(event.key)
                is DropEvent.ReplyClosed -> replyClosed(event.key)
                DropEvent.DismissTop -> dismissTop()
                DropEvent.TapOutside -> tapOutside()
            }
        }
    }

    // Move the progress bar, the wave and the lyrics every frame while the player is open and playing.
    val playing = track?.playing == true && top?.alertId == MEDIA
    val playerOpen = top?.alertId == MEDIA && openAmount.targetValue > 0.5f
    // STEP 19: the bouncing bars on the small pill need the clock too (but fewer frames).
    val barsOnPill = top?.alertId == MEDIA && topStyle != null &&
        (topStyle.left == "bars" || topStyle.right == "bars")
    LaunchedEffect(playing, playerOpen, barsOnPill) {
        clock = SystemClock.elapsedRealtime()
        if (!playing || (!playerOpen && !barsOnPill)) return@LaunchedEffect
        while (true) {
            if (playerOpen) {
                withFrameMillis { clock = SystemClock.elapsedRealtime() }
            } else {
                delay(BARS_FRAME_MS)
                clock = SystemClock.elapsedRealtime()
            }
        }
    }
    // The wave on the progress bar calms down to a straight line when paused.
    val waveAmount by animateFloatAsState(
        targetValue = if (track?.playing == true) 1f else 0f,
        animationSpec = tween(400),
        label = "wave"
    )

    // Tell the window which drops are showing (so they can move to new windows if needed).
    LaunchedEffect(Unit) {
        snapshotFlow { notes.toList() }.collect { onNotes(it) }
    }

    // Logcat: does the drop have the song's cover? (Written once each time it changes.)
    val hasCover = track?.art != null
    val coverSong = track?.title
    LaunchedEffect(hasCover, coverSong) {
        if (coverSong != null) {
            Log.i(LOG_TAG, "OVERLAY: the player ${if (hasCover) "has" else "has NO"} cover for \"$coverSong\"")
        }
    }

    // Lyrics: ask for them when the player is pulled down (and again when the song changes).
    val lyricsWanted = top?.alertId == MEDIA && lyricsAmount.targetValue > 0.5f
    val songId = track?.id
    LaunchedEffect(songId, lyricsWanted) {
        if (lyricsWanted) NowPlaying.track.value?.let { Lyrics.request(it) }
    }
    // Which line is being sung, and a slide upwards each time it moves on.
    val nowTrack = track
    val foundLyrics = lyricsState as? LyricsState.Found
    val rawIndex = if (lyricsWanted && foundLyrics != null && nowTrack != null) {
        Lyrics.currentLine(foundLyrics, nowTrack.positionNow(clock) + LYRIC_LEAD_MS, nowTrack.duration)
    } else -1
    // The music app's position wobbles a little now and then. Stepping back by just one line is
    // almost always that wobble, so it's ignored (a real jump back moves further).
    var lineIndex by remember(songId) { mutableStateOf(-1) }
    if (rawIndex != lineIndex && (rawIndex != lineIndex - 1 || rawIndex < 0)) lineIndex = rawIndex
    val lineShift = remember { Animatable(0f) }
    // Which line the glide belongs to. The glide starts one frame after the line changes, so
    // for that one frame the new line would be drawn already in place, then jump back down to
    // start gliding: that was the jump. Until its glide starts, a new line is drawn at the start.
    var glideFor by remember { mutableIntStateOf(-1) }
    LaunchedEffect(lineIndex) {
        lineShift.snapTo(1f)
        glideFor = lineIndex
        lineShift.animateTo(0f, tween(LYRIC_GLIDE_MS, easing = FastOutSlowInEasing))
    }

    // While your finger drags the music player open or shut.
    var dragging by remember { mutableStateOf(false) }
    val dragFrom = remember { FloatArray(2) }   // openAmount and lyricsAmount when the drag began

    fun dragStart() {
        val note = notes.firstOrNull() ?: return
        if (note.alertId != MEDIA || progress.value < 2.9f) return
        dragging = true
        job?.cancel()
        dragFrom[0] = openAmount.value
        dragFrom[1] = lyricsAmount.value
    }

    // total = how far the finger has moved since the drag began (pixels, + = down).
    fun dragTo(total: Float, openRange: Float, lyricsRange: Float) {
        if (!dragging) return
        scope.launch {
            if (dragFrom[0] < 0.5f) {
                // From the pill: the player stretches open under your finger.
                openAmount.snapTo((dragFrom[0] + total / openRange).coerceIn(0f, 1f))
            } else {
                // From the open player: down rolls the lyrics out, up rolls them back in and
                // then folds the player.
                val lyricsPx = dragFrom[1] * lyricsRange + total
                lyricsAmount.snapTo((lyricsPx / lyricsRange).coerceIn(0f, 1f))
                openAmount.snapTo((1f + lyricsPx.coerceAtMost(0f) / openRange).coerceIn(0f, 1f))
            }
        }
    }

    // Let go: settle wherever it's closest to.
    fun dragEnd(total: Float, swipeUpPx: Float) {
        if (!dragging) return
        dragging = false
        if (dragFrom[0] < 0.5f && total < -swipeUpPx) {
            swipeUp()                       // a flick up on the pill: as before
        } else if (openAmount.value < 0.5f) {
            foldBack()
        } else {
            openTop(lyrics = lyricsAmount.value > 0.4f)
        }
    }

    // Still (resting as a pill, or open and not moving): shrink the window to just the drop,
    // so the rest of the top of the screen works. Moving: the full strip.
    val settled by remember {
        derivedStateOf {
            val stackTarget = stackCount().coerceIn(0, DropSettings.maxExtra.value).toFloat()
            notes.isNotEmpty() && !dragging && progress.value >= 3f && !progress.isRunning &&
                !openAmount.isRunning && !lyricsAmount.isRunning && !chatAmount.isRunning &&
                abs(stackAmount - stackTarget) < 0.01f
        }
    }
    val hasSide = sideNote != null
    // STEP 22d: the circle on its own beside the camera: the touch area shrinks to just it.
    val soloSettled = sideNote != null && notes.isEmpty() && !sideAmount.isRunning
    // A chat that changes (a new message, your reply) changes the card's height: fit again.
    val topChat = top?.let { chats[it.key] }
    val topPending = top?.let { pendingReplies[it.key] }
    // STEP 28d: a new card on top always starts in the middle (after one was swiped away).
    LaunchedEffect(top?.key) {
        if (slideX.value != 0f) slideX.snapTo(0f)
    }
    // A different drop on top: the chat card goes back to being closed.
    LaunchedEffect(top?.key) {
        if (openChatKey != null && openChatKey != top?.key) {
            if (typingKey != null) {
                typingKey = null
                onReply(null)
            }
            openChatKey = null
            chatAmount.snapTo(0f)
        }
    }
    // (STEP 18: camera and screenWidth too, so the touch area follows the drop to the other screen.)
    LaunchedEffect(settled, soloSettled, top, topStyle, hasSide, topChat, topPending, openChatKey, camera, screenWidth, sideCamera, sideEdge) {
        if (soloSettled && !settled) {
            delay(80)                       // let it draw once, so sideBounds is up to date
            onFit(sideBounds.copyOf())
        } else if (settled) {
            delay(80)                       // let it draw once, so dropBounds is up to date
            val b = dropBounds.copyOf()
            if (hasSide) {                  // reach over the small circle too, so it can be tapped
                b[0] = minOf(b[0], sideBounds[0]); b[1] = minOf(b[1], sideBounds[1])
                b[2] = maxOf(b[2], sideBounds[2]); b[3] = maxOf(b[3], sideBounds[3])
            }
            onFit(b)
        } else {
            onFit(null)
        }
    }
    // STEP 24: lets the safety net ask where the drop is right now (the camera counts too).
    SideEffect {
        onBoundsReader {
            when {
                notes.isNotEmpty() -> dropBounds.copyOf().also { b ->
                    if (sideNote != null) {
                        b[0] = minOf(b[0], sideBounds[0]); b[1] = minOf(b[1], sideBounds[1])
                        b[2] = maxOf(b[2], sideBounds[2]); b[3] = maxOf(b[3], sideBounds[3])
                    }
                }
                sideNote != null -> sideBounds.copyOf()
                else -> null
            }
        }
    }

    Canvas(
        modifier = Modifier
            .fillMaxSize()
            .pointerInput(Unit) {
                detectTapGestures(onTap = { tapAt(it) })
            }
            .pointerInput(Unit) {
                var dragged = 0f
                // STEP 21 PART 2: the music on the camera at the side moves sideways, not up and down.
                var ignore = false
                detectVerticalDragGestures(
                    onDragStart = { start ->
                        dragged = 0f
                        // STEP 24 PART 3: a swipe that didn't start on the drop isn't for us.
                        ignore = !onDrop(start) || (sideMusicNow && notes.firstOrNull()?.alertId == MEDIA)
                        if (!ignore) dragStart()   // the music player follows your finger
                    },
                    onVerticalDrag = { _, dy ->
                        if (!ignore) {
                            dragged += dy
                            dragTo(dragged, PULL_OPEN_RANGE.dp.toPx(), LYRICS_HEIGHT.dp.toPx())
                        }
                    },
                    onDragEnd = {
                        if (ignore) {
                            // nothing: up and down does nothing to the music on the side
                        } else if (dragging) {
                            dragEnd(dragged, SWIPE_UP_DISTANCE.dp.toPx())
                        } else if (dragged < -SWIPE_UP_DISTANCE.dp.toPx()) {
                            swipeUp()
                        } else if (dragged > PULL_DOWN_DISTANCE.dp.toPx()) {
                            pullDown()
                        }
                    },
                    onDragCancel = { if (dragging) dragEnd(0f, Float.MAX_VALUE) }
                )
            }
            .pointerInput(Unit) {
                // STEP 21 PART 2: sideways, pull the music pill away from the edge to open the
                // player, push it back toward the edge to fold it (and once more to close it).
                var dragged = 0f
                var openAtStart = false
                // STEP 28d: a sideways swipe on a notification card (not music) closes it.
                var sideSwipe = false
                val tracker = VelocityTracker()
                fun outward() = dragged * -sideEdgeNow   // + = away from the camera's edge
                detectHorizontalDragGestures(
                    onDragStart = { start ->
                        dragged = 0f
                        openAtStart = openAmount.value > 0.5f
                        // STEP 24 PART 3: only swipes that start on the music pill or player.
                        if (onDrop(start) && sideMusicNow && notes.firstOrNull()?.alertId == MEDIA) dragStart()
                        // STEP 28d: on a full notification card: it follows your finger sideways.
                        sideSwipe = !dragging && onDrop(start) && progress.value >= 2.9f && sideSwipeCloses()
                        tracker.resetTracking()
                    },
                    onHorizontalDrag = { change, dx ->
                        dragged += dx
                        if (dragging) {
                            val total = if (openAtStart) minOf(outward(), 0f) else outward()
                            dragTo(total, PULL_OPEN_RANGE.dp.toPx(), LYRICS_HEIGHT.dp.toPx())
                        } else if (sideSwipe) {
                            tracker.addPosition(change.uptimeMillis, change.position)
                            // STEP 28g: the card doesn't move; the swipe is only measured.
                        }
                    },
                    onDragEnd = {
                        if (dragging) {
                            val total = if (openAtStart) minOf(outward(), 0f) else outward()
                            dragEnd(total, SWIPE_UP_DISTANCE.dp.toPx())
                        } else if (sideSwipe) {
                            sideSwipe = false
                            sideSwipeEnd(
                                dragged, tracker.calculateVelocity().x,
                                SIDE_SWIPE_DISTANCE.dp.toPx(), SIDE_SWIPE_FLING.dp.toPx(), size.width.toFloat()
                            )
                        }
                    },
                    onDragCancel = {
                        if (dragging) dragEnd(0f, Float.MAX_VALUE)
                        if (sideSwipe) {
                            sideSwipe = false
                            scope.launch { slideX.animateTo(0f, tween(220, easing = FastOutSlowInEasing)) }
                        }
                    }
                )
            }
    ) {
        val u = 1.dp.toPx()
        hits.clear()

        // ---- STEP 21 PART 2: sideways, the music sits on the real camera at the side ----
        val sideMusicNote = if (sideMusicOn) notes.firstOrNull { it.alertId == MEDIA } else null
        val musicOnTop = sideMusicNote != null && notes.firstOrNull()?.key == sideMusicNote.key
        Gestures.musicOnCamera = musicOnTop   // camera touches go to the pill, not the gestures
        val mDef = sideMusicNote?.let { defOf(it) }
        val mStyle = mDef?.let { styles[it.id] ?: Alerts.defaults(it) }
        if (sideMusicNote != null && mStyle != null) {
            val pS = progress.value
            // How far it has grown out of the camera. Under a card at the top centre, it's out already.
            val grow = if (musicOnTop) (pS - 2f).coerceAtLeast(0f) else 1f
            val growC = grow.coerceIn(0f, 1f)
            val swellS = if (musicOnTop) pS.coerceIn(0f, 1f) else 1f
            // 0 = the standing pill, 1 = the open player.
            val mOpen = if (musicOnTop) openAmount.value.coerceIn(0f, 1f) else 0f
            val fullW = if (screenWidth > 0f) screenWidth - windowLeft else size.width
            val fullH = size.height
            val camX = sideCamera.x - windowLeft
            val camY = sideCamera.y
            val bead = (4f + 5f * swellS) * u
            val margin = SIDE_MUSIC_MARGIN * u
            // STEP 21 PART 3: how far the camera's far side is from the screen's edge. The pill
            // always reaches past it, plus the "Sideways music reach" slider.
            val camHalf = camHeightDp * u / 2f   // upright height = how far it sticks in when sideways
            val onLeftEdge = sideEdge < 0
            val camFar = if (onLeftEdge) camX + camHalf else fullW - (camX - camHalf)
            val reach = sideReach * u
            val pillWant = maxOf(SIDE_MUSIC_PILL_WIDTH * u, camFar + SIDE_MUSIC_PAST_CAMERA * u) + reach
            val playerWant = SIDE_PLAYER_WIDTH * u + reach
            val wantW = mix(pillWant, playerWant, mOpen)
            val wantH = mix(
                SIDE_MUSIC_PILL_HEIGHT * u,
                minOf(SIDE_PLAYER_HEIGHT * u, fullH - 2f * margin),
                mOpen
            )
            // Centred on the camera, but never off the top or bottom of the screen.
            val wantTop = (camY - wantH / 2f).coerceIn(margin, maxOf(margin, fullH - margin - wantH))
            val cornerWant = mix(SIDE_MUSIC_PILL_WIDTH * u / 2f, SIDE_PLAYER_CORNER * u, mOpen)
            val onLeft = sideEdge < 0
            // The edge side reaches past the screen's edge, so it looks flat against it.
            val sLeft = if (onLeft) mix(camX - bead, -cornerWant, growC) else mix(camX - bead, fullW - wantW, grow)
            val sRight = if (onLeft) mix(camX + bead, wantW, grow) else mix(camX + bead, fullW + cornerWant, growC)
            val sTop = mix(camY - bead, wantTop, grow)
            val sBottom = mix(camY + bead, wantTop + wantH, grow)
            val sCorner = minOf((sRight - sLeft) / 2f, (sBottom - sTop) / 2f, mix(bead, cornerWant, growC))
                .coerceAtLeast(0f)
            if (sRight > sLeft && sBottom > sTop) {
                // STEP 26o: the sideways player gets the shiny edge too, fading in as it opens
                // (the standing pill stays plain black).
                val sidePath = Path().apply {
                    addRoundRect(RoundRect(sLeft, sTop, sRight, sBottom, CornerRadius(sCorner)))
                }
                drawLiquidFinish(
                    path = sidePath, finish = finishChoice,
                    left = sLeft, top = sTop, w = sRight - sLeft, h = sBottom - sTop, u = u,
                    edge = mOpen
                )
            }
            // The part that's on the screen.
            val visLeft = maxOf(sLeft, 0f)
            val visRight = minOf(sRight, fullW)
            val pillMidX = (visLeft + visRight) / 2f
            val pillMidY = (sTop + sBottom) / 2f
            if (musicOnTop) {
                dropBounds[0] = visLeft + windowLeft
                dropBounds[1] = sTop
                dropBounds[2] = visRight + windowLeft
                dropBounds[3] = sBottom
            }

            // The standing pill: your left choice above the camera, your right choice below.
            val pillAlpha = (1f - mOpen * 2.5f).coerceIn(0f, 1f) * growC
            if (pillAlpha > 0f) {
                val box = SIDE_MUSIC_SLOT_SIZE * u
                val gapY = SIDE_MUSIC_SLOT_GAP * u
                val barsPhase = (clock % BARS_LOOP_MS) / BARS_LOOP_MS.toFloat()
                // Words (like the song name) don't fit on the standing pill: those sides show the bars.
                fun fits(c: String) = c == "art" || c == "bars" || c.startsWith("icon")
                for ((wanted, y) in listOf(mStyle.left to pillMidY - gapY, mStyle.right to pillMidY + gapY)) {
                    val choice = if (fits(wanted)) wanted else "bars"
                    drawSlot(
                        choice, sideMusicNote, mDef, mStyle, leftPainter, pillMidX - box / 2f, false, y, box,
                        0f, pillAlpha, textMeasurer, 11.sp, art = track?.art,
                        barsPhase = barsPhase, barsAmount = waveAmount
                    )
                }
            }

            // The tall, narrow player.
            val ta = ((mOpen - 0.5f) * 2f).coerceIn(0f, 1f) * growC
            if (musicOnTop && ta > 0f) {
                val accent = Color(mStyle.accent)
                val faint = Color(0xFF9AA6B8)
                // Content starts clear of the camera (and of the reach you added).
                val inset = maxOf(SIDE_PLAYER_EDGE_PAD * u, camFar + SIDE_PLAYER_PAST_CAMERA * u) + reach
                val cl = if (onLeft) visLeft + inset else visLeft + 16f * u
                val cr = if (onLeft) visRight - 16f * u else visRight - inset
                val cw = (cr - cl).coerceAtLeast(1f)
                val midX = (cl + cr) / 2f
                val t = track
                var y = sTop + 18f * u

                // Cover.
                val artS = minOf(cw, 112f * u)
                drawSlot(
                    "art", sideMusicNote, mDef, mStyle, leftPainter, midX - artS / 2f, false, y + artS / 2f, artS,
                    0f, ta, textMeasurer, 13.sp, art = t?.art
                )
                val artMidY = y + artS / 2f
                y += artS + 10f * u

                // Song and artist.
                val titleLayout = textMeasurer.measure(
                    text = t?.title ?: sideMusicNote.title,
                    style = TextStyle(fontSize = 14.sp, fontWeight = FontWeight.SemiBold),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    constraints = Constraints(maxWidth = cw.toInt())
                )
                drawText(titleLayout, color = Color.White.copy(alpha = ta), topLeft = Offset(cl, y))
                y += titleLayout.size.height + 1f * u
                val lineLayout = textMeasurer.measure(
                    text = sideMusicNote.message,
                    style = TextStyle(fontSize = 12.sp),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    constraints = Constraints(maxWidth = cw.toInt())
                )
                drawText(lineLayout, color = faint.copy(alpha = ta), topLeft = Offset(cl, y))
                y += lineLayout.size.height + 14f * u

                // The progress bar (tap it to jump), with the times under it.
                val posMs = t?.positionNow(clock) ?: 0L
                val durMs = t?.duration ?: 0L
                val fraction = if (durMs > 0) (posMs.toFloat() / durMs).coerceIn(0f, 1f) else 0f
                val playedX = cl + cw * fraction
                drawLine(
                    color = Color.White.copy(alpha = 0.2f * ta),
                    start = Offset(cl, y), end = Offset(cr, y),
                    strokeWidth = 3f * u, cap = StrokeCap.Round
                )
                if (playedX > cl + 1f) {
                    drawLine(
                        color = accent.copy(alpha = ta),
                        start = Offset(cl, y), end = Offset(playedX, y),
                        strokeWidth = 3f * u, cap = StrokeCap.Round
                    )
                }
                drawCircle(accent.copy(alpha = ta), radius = 5f * u, center = Offset(playedX, y))
                if (durMs > 0) {
                    val small = TextStyle(fontSize = 10.sp)
                    val elapsed = textMeasurer.measure(timeText(posMs), small)
                    val remaining = textMeasurer.measure("-" + timeText(durMs - posMs), small)
                    drawText(elapsed, color = faint.copy(alpha = ta), topLeft = Offset(cl, y + 8f * u))
                    drawText(remaining, color = faint.copy(alpha = ta), topLeft = Offset(cr - remaining.size.width, y + 8f * u))
                    hits.add(HitZone("seek", cl, y - 14f * u, cr, y + 10f * u))
                }
                y += 34f * u

                // STEP 21 PART 4: play/pause on its own in the middle. Previous and next sit in
                // the column by the camera: previous beside the cover, next beside the heart.
                val gap = minOf(44f * u, cw / 3f)
                val reach = gap / 2f
                val by = y + 22f * u
                val playR = SIDE_PLAY_SIZE * u / 2f
                drawCircle(accent.copy(alpha = ta), radius = playR, center = Offset(midX, by))
                drawIconAt(if (t?.playing == true) pausePainter else playPainter, midX, by, playR * 1.2f, Color(0xFF0A0C10), ta)
                hits.add(HitZone("play", midX - playR - 6f * u, by - playR - 6f * u, midX + playR + 6f * u, by + playR + 6f * u))
                // The column by the camera: in line with the camera, but not off the screen's edge.
                val colX = if (onLeftEdge) maxOf(camX, visLeft + 18f * u) else minOf(camX, visRight - 18f * u)
                val colReach = 20f * u

                // The heart, shuffle and repeat.
                val by2 = by + 50f * u
                val dim = Color.White.copy(alpha = 0.55f)
                drawIconAt(
                    if (liked) heartPainter else heartOutlinePainter, midX - gap, by2, 22f * u,
                    if (liked) accent else Color.White, ta
                )
                drawIconAt(shufflePainter, midX, by2, 22f * u, if (shuffleOn) accent else dim, ta)
                drawIconAt(
                    if (repeatMode == REPEAT_ONE) repeatOnePainter else repeatPainter, midX + gap, by2, 22f * u,
                    if (repeatMode != REPEAT_OFF) accent else dim, ta
                )
                for ((id, bx) in listOf("like" to midX - gap, "shuffle" to midX, "repeat" to midX + gap)) {
                    hits.add(HitZone(id, bx - reach, by2 - 20f * u, bx + reach, by2 + 20f * u))
                }
                // Previous beside the cover, next beside the heart.
                drawIconAt(previousPainter, colX, artMidY, SIDE_SKIP_SIZE * u, Color.White, ta)
                drawIconAt(nextPainter, colX, by2, SIDE_SKIP_SIZE * u, Color.White, ta)
                hits.add(HitZone("prev", colX - colReach, artMidY - 24f * u, colX + colReach, artMidY + 24f * u))
                hits.add(HitZone("next", colX - colReach, by2 - 24f * u, colX + colReach, by2 + 24f * u))
            }

            // The second pill: buds off underneath the music pill.
            // (STEP 22: in the shape and ring style you picked. Nest has no hole cut here.)
            val sn2 = sideNote
            if (musicOnTop && sn2 != null) {
                val r = SIDE_PILL_SIZE * u / 2f
                val a = sideAmount.value
                val restY = minOf(sBottom + secondPillOffset(shapeChoice, r, u), fullH - r - 4f * u)
                val sy = mix(sBottom - r, restY, a)
                val rr = r * (0.5f + 0.5f * a.coerceIn(0f, 1.2f))
                val sideAlpha = a.coerceIn(0f, 1f) * growC
                sideBounds[0] = pillMidX - r + windowLeft
                sideBounds[1] = restY - r
                sideBounds[2] = pillMidX + r + windowLeft
                sideBounds[3] = restY + r
                if (sideAlpha > 0f) {
                    drawSecondPill(
                        shape = shapeChoice, ring = ringChoice,
                        edge = Offset(pillMidX, sBottom), dir = Offset(0f, 1f),
                        pillHalf = (visRight - visLeft) / 2f,
                        center = Offset(pillMidX, sy), radius = rr, amount = a,
                        level = sideLevel?.let { levelAmount.value }, showLevel = progressRing, accent = sideAccent,
                        icon = sidePainter, alpha = sideAlpha, textMeasurer = textMeasurer, u = u,
                    wavePhase = (waterClock % FILL_WAVE_MS) / FILL_WAVE_MS.toFloat(),
                    slosh = abs(levelAmount.velocity) * 3f
                    )
                }
            }
            // The music is the newest: nothing at the top centre.
            if (musicOnTop) return@Canvas
        }
        // camera.x and camera.y already include the nudge. They're screen pixels. (windowLeft
        // stays 0 now: when the window shrinks, the whole drawing slides instead, see fit().)
        // (STEP 22: the drop is drawn around cx, which can slide left of the camera while the
        // second pill shows, see "Keep clear" below. cameraX is the camera itself.)
        val cameraX = camera.x - windowLeft
        // STEP 21 PART 7: sideways, the card slides up and away when it goes.
        val liftPx = liftAmount.value * (liftFrom[0] + 8f * u)
        val cameraY = camera.y - liftPx

        val p = progress.value
        val swell = p.coerceIn(0f, 1f)
        val fall = (p - 1f).coerceIn(0f, 1f)
        val spread = (p - 2f).coerceAtLeast(0f)
        val spreadC = spread.coerceIn(0f, 1f)
        val st = stackAmount.coerceAtLeast(0f)
        val open = openAmount.value.coerceIn(0f, 1f)

        // "Around the camera": the drop doesn't fall, it spreads sideways where it is.
        val around = topStyle?.around == true
        val beadY = cameraY + (8f * swell + 18f * fall * fall) * u * (if (around) 0f else 1f)
        val beadR = (4f + 5f * swell + 2f * fall * fall) * u

        // The stacking pill on top of the card only shows on the full card.
        val pillLen = (
            if (st <= 1f) pillLength * st
            else pillLength + PILL_LENGTH_GROWTH * (st - 1f)
        ) * u * spreadC * open
        // The camera cover, and the ring around it (in pixels).
        val camW = cameraSize.width * u
        val camH = cameraSize.height * u
        val ringW = camW + 2f * RING_GAP * u
        val ringH = camH + 2f * RING_GAP * u

        // The pill is at least wide enough to wrap the ring.
        val pillBase = maxOf(pillWidth * u, ringW + 4f * u)
        val pillW = pillBase + PILL_WIDTH_GROWTH * maxOf(st - 1f, 0f) * u

        // STEP 26: the liquid look: every notification card (not music, not "Around the camera").
        // Upright it hangs under the camera from a waist; sideways it flows out of the top edge.
        // STEP 26p: sideways, the "Around the camera" pills (flashlight) flow out of the top edge
        // too, like the ring mode pill. Before, a flat black block was drawn over their top
        // half, which covered the shiny edge there and made them look cut off.
        val liquidAny = (!around || turned) && notes.firstOrNull()?.alertId != MEDIA
        val liquidUp = liquidAny && !turned
        val liquidSide = liquidAny && turned
        // STEP 28: "From the camera": the same liquid card, but nothing above the camera.
        // STEP 28b: the black is a full round loop round the camera (the camera is round, so
        // its size is the smaller of the line-up's width and height). cutY = the loop's top.
        val fromCamera = liquidUp && dropStyleChoice == DROP_STYLE_CAMERA
        val camRound = minOf(camW, camH) / 2f
        val loopR = camRound + CAMERA_RING * u
        val cutY = cameraY - loopR
        // The waist: just round the camera (or round the blue ring, when that's on).
        // (STEP 26d: and wider for each notification waiting behind the top one.)
        val waistHalf = (if (fromCamera) loopR   // STEP 28b: as wide as the loop
            else if (showRing) ringW / 2f + 2f * u else camW / 2f + LIQUID_WAIST_RIM * u) +
            LIQUID_STACK_WIDEN * u * st * spreadC * open
        val beadHalf = waistHalf + LIQUID_BEAD_EXTRA * u
        val topEdge = 0f   // the top of the screen

        // Where the card's top edge rests when open (before the pill pushes it down).
        // STEP 26: liquid, it starts just under the camera instead of above it.
        val restingTop = if (fromCamera) cameraY + camRound + CAMERA_WAIST_BELOW * u   // STEP 28b: higher
            else if (liquidUp) cameraY + camH / 2f + LIQUID_WAIST_BELOW * u
            else cameraY - CARD_ABOVE_CAMERA * u
        // STEP 25: the card's height (sideways has its own), and how far below the card's top
        // the words may start: under the camera upright, near the top edge sideways.
        val cardHeightNow = (if (turned) cardHeightSide else cardHeight).toFloat()
        val textReserve = if (turned) SIDEWAYS_TEXT_TOP * u
            else if (liquidUp) LIQUID_TEXT_TOP * u   // STEP 26: no camera inside the card now
            else CARD_ABOVE_CAMERA * u + camH / 2f + CARD_TEXT_CAMERA_GAP * u
        // The status bar (clock, battery) is drawn on top of the drop by Android. Push the text
        // down so it starts below those icons; the card grows taller to fit.
        val textShift = if (textBelowStatusBar && (!turned || SIDEWAYS_TEXT_BELOW_CLOCK)) {   // STEP 25: not sideways
            // (STEP 21 PART 9: measured from where the card rests, not where it is mid-slide.
            // Before, the text room grew as the card slid up, so the card stayed put and just
            // vanished.)
            (statusBarBottom + 4f * u - (restingTop + liftPx + textReserve)).coerceAtLeast(0f) * open   // STEP 25: was 29 dp
        } else 0f

        // Full card, or the small pill hanging under the camera: "open" slides between them.
        val screenW = if (screenWidth > 0f) screenWidth else size.width
        val fullW = minOf(screenW * 0.85f, cardMaxWidth * u)
        // The small pill is as wide as what's on it.
        val slotBox = PILL_SMALL_ICON * u
        val slotTextMax = PILL_SMALL_TEXT_MAX * u
        val topNote = notes.firstOrNull()
        val leftW = if (topNote != null && topStyle != null) {
            slotWidth(topStyle.left, topNote, topDef, slotBox, slotTextMax, textMeasurer, 13.sp)
        } else slotBox
        val rightW = if (topNote != null && topStyle != null) {
            slotWidth(topStyle.right, topNote, topDef, slotBox, slotTextMax, textMeasurer, 13.sp)
        } else slotBox
        val padding = PILL_SMALL_PADDING * u
        val smallH = maxOf(PILL_SMALL_HEIGHT * u, camH + 12f * u)
        val smallW = (if (around) {
            // Same width each side of the camera, so the camera sits in the middle.
            camW + 2f * (PILL_SMALL_CAMERA_SPACE * u + maxOf(leftW, rightW) + padding)
        } else {
            val space = if (leftW > 0f && rightW > 0f) PILL_SMALL_SPACE * u else 0f
            (padding + leftW + space + rightW + padding).coerceAtLeast(smallH * 2f)
        }).coerceAtMost(fullW)
        // STEP 26o: sideways, a liquid pill alert (like the ring mode) sits at the top edge the
        // same way the flashlight does. Before, it hung below an imaginary camera and the
        // black ran all the way up to it, so it came out far too tall.
        val smallTop = if (around || liquidSide) cameraY - smallH / 2f else cameraY + camH / 2f + PILL_SMALL_GAP * u
        val targetW = mix(smallW, fullW, open)
        // The music player has its own height, and grows when pulled down for lyrics.
        val lyr = lyricsAmount.value.coerceAtLeast(0f)
        // A chat: its height depends on its messages.
        // It shows as a normal card until you tap it; then it grows into the chat card.
        val chatFound = topNote?.takeIf { it.alertId == NOTIFICATIONS }?.let { chats[it.key] }
        val chatT = if (chatFound != null && openChatKey == topNote?.key) chatAmount.value.coerceIn(0f, 1f) else 0f
        val chatLayout = if (chatFound != null && chatT > 0f) {
            layoutChat(chatFound, pendingReplies[chatFound.key].orEmpty(), fullW, textMeasurer, u)
        } else null
        // Halfway through growing, the normal card's text gives way to the chat card.
        val chat = chatFound?.takeIf { chatT > 0.5f }
        val openH = if (topNote?.alertId == MEDIA) {
            (MEDIA_PLAYER_HEIGHT + LYRICS_HEIGHT * lyr) * u + textShift
        } else if (chatLayout != null) {
            mix(cardHeightNow * u, chatLayout.height, chatT) + textShift
        } else {
            cardHeightNow * u + textShift
        }
        val targetH = mix(smallH, openH, open)
        val targetTop = mix(smallTop, restingTop + (if (liquidUp) 0f else pillLen), open)   // STEP 26d: liquid doesn't move down
        val targetCorner = mix(smallH / 2f, cardCorner * u, open)

        // STEP 26: liquid, it never leaves the top edge: first a tongue of black flows down
        // round the camera (swell), then its end gathers into a bead (fall), then the bead
        // grows into the card (spread). Going away runs this backwards.
        // The bead starts as the tongue's round tip and swells into a round drop just under
        // the camera (its top at restingTop), where the card then grows from.
        // (STEP 26b: the bead is a true circle now, hanging on the waist.)
        val beadGrow = FastOutSlowInEasing.transform(fall)
        val beadNow = mix(waistHalf, beadHalf, beadGrow)
        val beadMid = mix(restingTop - waistHalf, restingTop + beadHalf, beadGrow)
        val cardW = when {
            !liquidUp -> mix(2f * beadR, targetW, spread)
            spread > 0f -> mix(2f * beadHalf, targetW, spread)
            fall > 0f -> 2f * beadNow
            else -> 2f * waistHalf
        }
        val cardH = when {
            !liquidUp -> mix(2f * beadR, targetH, spread)
            spread > 0f -> mix(2f * beadHalf, targetH, spread)
            fall > 0f -> 2f * beadNow
            else -> 0f
        }
        val cardTop = when {
            !liquidUp -> mix(beadY - beadR, targetTop, spread)
            spread > 0f -> mix(restingTop, targetTop, spread)
            fall > 0f -> beadMid - beadNow
            else -> mix(if (fromCamera) cutY else topEdge, restingTop, swell)   // the tongue's tip, flowing down (STEP 28b: from the loop's top)
        }
        val bottom = cardTop + cardH
        // While it's still a bead, keep it round; open, use the corner it's heading for.
        val corner = minOf(cardH / 2f, cardW / 2f,
            if (liquidUp) mix(beadHalf, targetCorner, spreadC) else mix(beadR, targetCorner, spreadC))

        // ---- STEP 22: where the second pill goes, worked out before anything is drawn ----
        // If the small circle would reach into the status icons on the right ("Keep clear of
        // the right side"), the whole pill slides left just enough, but never so far that the
        // camera peeks out of it. Only while the circle shows, and not on the open card.
        val sn = sideNote
        val sideR = SIDE_PILL_SIZE * u / 2f
        val sideA = sideAmount.value                    // can overshoot 1 a little (the bounce)
        val screenRight = screenW - windowLeft
        val sideOffset = secondPillOffset(shapeChoice, sideR, u)
        val clearRest = if (sn != null && !turned) {      // how far it slides once the circle is out
            val need = cameraX + cardW / 2f + sideOffset + sideR - (screenRight - keepClear * u)
            val most = (cardW / 2f - camW / 2f - 6f * u).coerceAtLeast(0f)
            need.coerceIn(0f, most) * (1f - open)
        } else 0f
        val clearShift = clearRest * sideA.coerceIn(0f, 1f)
        // STEP 28e: a card being swiped sideways: only the card (and its words) moves; the
        // waist, the loop and the camera stay where they are.
        val slideNow = slideX.value
        val cx = cameraX - clearShift + slideNow
        // STEP 22b: on the small pill the circle sits beside it, to the right. On the open card
        // (like the music player) it hangs under the card's bottom right instead, so its shape
        // stays joined to the card. While the card opens or folds, it glides between the two
        // as a plain circle.
        val pillRight = cx + cardW / 2f
        val besideY = smallTop + smallH / 2f
        val besideRest = minOf(pillRight + sideOffset, screenRight - sideR - 4f * u)  // never past the screen's edge
        val besideX = mix(pillRight - sideR, besideRest, sideA)   // slides out from inside the pill
        val underX = pillRight - maxOf(corner, sideR) - sideR
        val underRest = minOf(bottom + sideOffset, size.height - sideR - 2f * u)   // never past the drop's strip
        val underY = mix(bottom - sideR, underRest, sideA)
        val sx = mix(besideX, underX, open)
        val rowY = mix(besideY, underY, open)
        val restX = mix(besideRest, underX, open)
        val restY = mix(besideY, underRest, open)
        var sideUnder = open > 0.5f
        var sideShapeNow = if (open < 0.05f || open > 0.95f) shapeChoice else SHAPE_FLOAT
        // STEP 22d: on its own (nothing else showing), the circle buds straight out of the
        // camera's right side, at the camera's height. Nest has nothing to tuck into, so it
        // floats; Stretch becomes a little pill around the camera.
        val solo = sn != null && notes.isEmpty()
        val soloEdge = cameraX + camW / 2f + SOLO_SIDE_GAP * u
        val soloShape = if (shapeChoice == SHAPE_NEST) SHAPE_FLOAT else shapeChoice
        val soloRest = minOf(soloEdge + secondPillOffset(soloShape, sideR, u), screenRight - sideR - 4f * u)
        if (solo) {
            sideUnder = false
            sideShapeNow = soloShape
        }
        val sxNow = if (solo) mix(soloEdge - sideR, soloRest, sideA) else sx
        val rowYNow = if (solo) cameraY else rowY
        val rr = sideR * (0.5f + 0.5f * sideA.coerceIn(0f, 1.2f))
        val sideAlpha = sideA.coerceIn(0f, 1f) * spreadC

        // Remember where the drop is, for taps (the camera counts as part of it).
        // (STEP 22: covers where the pill is now and where it slides to, for taps)
        dropBounds[0] = minOf(cx, cameraX - clearRest) - cardW / 2f + windowLeft
        dropBounds[1] = minOf(cardTop - pillLen, cameraY - camH / 2f)
        dropBounds[2] = maxOf(cx, cameraX) + cardW / 2f + windowLeft
        dropBounds[3] = bottom

        val threadW = mix(9f, 3f, fall) * u

        // A black dot (or pill, if width and height differ) over the camera, where the drop
        // grows from.
        // (STEP 26b: not with the liquid look, where it showed on its own before the black
        // reached it. The liquid covers the camera itself.)
        if (!liquidUp) {
            drawRoundRect(
                color = Color.Black,
                topLeft = Offset(cameraX - camW / 2f, cameraY - camH / 2f),
                size = Size(camW, camH),
                cornerRadius = CornerRadius(minOf(camW, camH) / 2f)
            )
        }

        if (!liquidUp && !liquidSide) {   // STEP 26: liquid has no thread
            drawRect(
                color = Color.Black,
                topLeft = Offset(cx - threadW / 2f, cameraY),
                size = Size(threadW, (beadY - cameraY).coerceAtLeast(0f))
            )
        }

        val bodyFull = when {
            // STEP 26: shoulders at the top edge, the waist round the camera, then the card
            // (or, while it's arriving, the tongue / the bead). The stacking pill just makes
            // the waist longer.
            // (STEP 26b: built from a tongue, a body and two little curves; see liquidDrop.)
            // STEP 28: "From the camera" starts at the loop's top with no shoulders.
            liquidUp -> liquidDrop(
                cx = cameraX, topEdge = if (fromCamera) cutY else topEdge, waistHalf = waistHalf,
                bodyShift = slideNow,   // STEP 28e: the card slides, the waist doesn't
                shoulder = if (fromCamera) 0f else LIQUID_SHOULDER * u,
                joint = (if (fromCamera) CAMERA_JOINT else LIQUID_JOINT) * u,
                tongueEnd = if (fall > 0f || spread > 0f) cardTop + minOf(cardH / 2f, 2f * waistHalf)
                    else cardTop,
                hasBody = fall > 0f || spread > 0f,
                bodyTop = cardTop, bottom = bottom, bodyHalf = cardW / 2f, corner = corner
            )
            // STEP 26: sideways, the card itself flows out of the top edge.
            // STEP 26o: while it slides up and away, the whole card moves up past the top
            // edge (its top goes off screen) instead of getting shorter, so its round
            // corners stay round to the end. Before, it squashed into a flat rectangle.
            liquidSide -> liquidBody(
                cx = cx, topEdge = topEdge - liftPx, waistHalf = cardW / 2f,
                shoulder = LIQUID_SHOULDER * u * spreadC, joint = 0f,
                cardTop = topEdge - liftPx, bottom = bottom, cardHalf = cardW / 2f, corner = corner
            )
            else -> dropBody(
                cx = cx,
                cardTop = cardTop,
                bottom = bottom,
                cardW = cardW,
                corner = corner,
                pillW = pillW,
                pillLen = pillLen,
                joint = PILL_JOINT * u
            )
        }
        // STEP 28b: "From the camera": the top is a half circle round the camera, so with the
        // neck below it the black makes one full loop round the camera. (Stacked notifications
        // widen the waist; then the top is a rounded bar instead, with the same round ends.)
        val body = if (fromCamera) {
            cameraCut(bodyFull, cameraX, cutY, waistHalf, loopR, maxOf(size.width, size.height) * 2f + 1000f)
        } else bodyFull
        // STEP 22: Nest cuts a round bite out of the pill's end for the small circle.
        val nest = if (sn != null && sideAlpha > 0f && !solo) nestHole(sideShapeNow, Offset(sx, rowY), rr, u) else null
        val shape = if (nest != null) Path.combine(PathOperation.Difference, body, nest) else body
        if (liquidUp || liquidSide) {
            // STEP 26: the finish (Black gloss or Smoked glass).
            drawLiquidFinish(
                path = shape, finish = finishChoice,
                left = cx - cardW / 2f, top = cardTop, w = cardW, h = cardH, u = u,
                glint = null   // STEP 26g: the glint was on the left curve only, so the two sides looked different
            )
        } else {
            // STEP 26o: the music player and the "Around the camera" pills (flashlight and so
            // on) get the same shiny edge and glow. The small music pill stays plain black;
            // its edge fades in as it opens into the player.
            val edgeAmount = if (topNote?.alertId == MEDIA) open else 1f
            drawLiquidFinish(
                path = shape, finish = finishChoice,
                left = cx - cardW / 2f, top = cardTop, w = cardW, h = cardH, u = u,
                edge = edgeAmount
            )
        }
        // STEP 28: "From the camera": a plain round black dot over the camera, on top of the
        // shape, so nothing shows round the lens if the line-up is a hair off.
        // (STEP 28b: round, the camera's real shape.)
        if (fromCamera && p > 0f) {
            drawCircle(Color.Black, radius = camRound + CAMERA_COVER_EXTRA * u, center = Offset(cameraX, cameraY))
        }
        // STEP 21 PART 7: sideways, the card hangs flat from the top edge (only its bottom
        // corners are round), like a tab pulled down from the top of the screen.
        // (STEP 26: liquid draws its own top, with shoulders.)
        if (turned && spread > 0f && !liquidSide) {
            val flatTop = minOf(0f, cardTop - pillLen) - 1f
            val flatBottom = cardTop + corner
            if (flatBottom > flatTop) {
                drawRect(
                    color = Color.Black,
                    topLeft = Offset(cx - cardW / 2f, flatTop),
                    size = Size(cardW, flatBottom - flatTop)
                )
            }
        }

        // STEP 23: the card banner, inside the card's shape, under the words. Only on the full
        // card (it fades as the card folds into the small pill).
        if (bannerStart > 0L && spreadC > 0.35f && open > 0f) {
            val bannerAccent = topStyle?.let { Color(it.accent) } ?: Color(0xFFC3B1FF)
            clipPath(body) {
                drawCardBanner(
                    style = bannerChoice,
                    ms = bannerNow - bannerStart,
                    left = cx - cardW / 2f,
                    top = cardTop,
                    w = cardW,
                    h = cardH,
                    origin = if (turned) Offset(cx, cardTop) else Offset(cameraX, cameraY),
                    accent = bannerAccent,
                    u = u,
                    darken = bannerDarken / 100f,
                    custom = bannerPic,
                    alpha = open * ((spreadC - 0.35f) / 0.3f).coerceIn(0f, 1f)
                )
            }
        }

        if (showRing && !turned) {   // STEP 21: no ring sideways (there's no camera there)
            drawRoundRect(
                color = Color(0xFF8FD0FF).copy(alpha = 0.6f * spreadC),
                topLeft = Offset(cameraX - ringW / 2f, cameraY - ringH / 2f),
                size = Size(ringW, ringH),
                cornerRadius = CornerRadius(minOf(ringW, ringH) / 2f),
                style = Stroke(width = 1.5f * u)
            )
        }

        // ---- The second pill: a small circle that buds off the main pill's right side ----
        // (STEP 22: its place is worked out above; drawn in the shape and ring style you picked.)
        if (sn != null) {
            val bx = if (solo) soloRest else restX
            val by = if (solo) cameraY else restY
            sideBounds[0] = bx - sideR + windowLeft
            sideBounds[1] = by - sideR
            sideBounds[2] = bx + sideR + windowLeft
            sideBounds[3] = by + sideR
            val alphaNow = if (solo) sideA.coerceIn(0f, 1f) else sideAlpha
            if (alphaNow > 0f) {
                drawSecondPill(
                    shape = sideShapeNow, ring = ringChoice,
                    edge = when {
                        solo -> Offset(soloEdge, cameraY)
                        sideUnder -> Offset(sx, bottom)
                        else -> Offset(pillRight, rowY)
                    },
                    dir = if (sideUnder) Offset(0f, 1f) else Offset(1f, 0f),
                    pillHalf = when {
                        solo -> if (sideShapeNow == SHAPE_STRETCH) sideR + 2f * u else camH / 2f + 2f * u
                        sideUnder -> maxOf(corner, sideR) + 2f * u
                        else -> minOf(cardH, smallH) / 2f
                    },
                    center = Offset(sxNow, rowYNow), radius = rr, amount = sideA,
                    level = sideLevel?.let { levelAmount.value }, showLevel = progressRing, accent = sideAccent,
                    icon = sidePainter, alpha = alphaNow, textMeasurer = textMeasurer, u = u,
                    wavePhase = (waterClock % FILL_WAVE_MS) / FILL_WAVE_MS.toFloat(),
                    slosh = abs(levelAmount.velocity) * 3f
                )
            }
        }

        val note = notes.firstOrNull()
        val style = topStyle
        if (note == null || style == null) return@Canvas

        // ---- The small pill: your left and right choices ----
        val smallAlpha = ((cardW - 0.8f * smallW) / (0.2f * smallW)).coerceIn(0f, 1f) *
            (1f - open * 2.5f).coerceIn(0f, 1f) * spreadC
        val mediaArt = if (note.alertId == MEDIA) track?.art else null
        if (smallAlpha > 0f) {
            val midY = cardTop + cardH / 2f
            val box = slotBox
            val edge = cardW / 2f - padding
            val sideTextW = slotTextMax
            val barsPhase = (clock % BARS_LOOP_MS) / BARS_LOOP_MS.toFloat()
            drawSlot(
                style.left, note, topDef, style, leftPainter, cx - edge, false, midY, box,
                sideTextW, smallAlpha, textMeasurer, 13.sp, art = mediaArt,
                barsPhase = barsPhase, barsAmount = waveAmount
            )
            drawSlot(
                style.right, note, topDef, style, rightPainter, cx + edge, true, midY, box,
                sideTextW, smallAlpha, textMeasurer, 13.sp, art = mediaArt,
                barsPhase = barsPhase, barsAmount = waveAmount
            )
        }

        // ---- The full card ----
        val textAlpha = ((cardW - 150f * u) / (50f * u)).coerceIn(0f, 1f) *
            ((open - 0.5f) * 2f).coerceIn(0f, 1f)
        if (textAlpha <= 0f) return@Canvas

        // STEP 25: the space the words fit into on a normal card (under the camera upright),
        // and the space an icon may use (nearly the whole card height; it sits at the side).
        val textTop = cardTop + textShift + textReserve
        val textBottom = cardTop + textShift + (cardHeightNow - CARD_TEXT_BOTTOM) * u
        val iconTop = cardTop + textShift + 6f * u
        val iconBottom = cardTop + textShift + (cardHeightNow - 6f) * u
        fun iconFit(want: Float, mid: Float): Float =
            minOf(want, 2f * minOf(mid - iconTop, iconBottom - mid)).coerceAtLeast(16f * u)

        if (chat != null && chatLayout != null) {
            // ---- The chat card ----
            val cl = chatLayout
            val leftX = cx - cardW / 2f
            val rightX = cx + cardW / 2f
            val top0 = cardTop + textShift
            val faint = Color(0xFF8A90A0)
            val mine = Color(0xFFB9CCFF)

            // Photo and name.
            val avatarBox = 30f * u
            val avatarLeft = leftX + 16f * u
            val avatarTop = top0 + 14f * u
            val avatar = chat.avatar
            if (avatar != null) {
                drawShapedArt(avatar, DropShape.CIRCLE, avatarLeft, avatarTop, avatarBox, textAlpha)
            } else {
                drawCircle(
                    Color(0xFF3A3F4B).copy(alpha = textAlpha), radius = avatarBox / 2f,
                    center = Offset(avatarLeft + avatarBox / 2f, avatarTop + avatarBox / 2f)
                )
                val initial = textMeasurer.measure(
                    chat.title.take(1).uppercase(),
                    style = TextStyle(fontSize = 14.sp, fontWeight = FontWeight.Bold)
                )
                drawText(
                    initial, color = Color.White.copy(alpha = textAlpha),
                    topLeft = Offset(
                        avatarLeft + (avatarBox - initial.size.width) / 2f,
                        avatarTop + (avatarBox - initial.size.height) / 2f
                    )
                )
            }
            drawText(
                cl.title, color = Color.White.copy(alpha = textAlpha),
                topLeft = Offset(avatarLeft + avatarBox + 10f * u, avatarTop + (avatarBox - cl.title.size.height) / 2f)
            )

            // The messages: theirs on the left, yours on the right.
            val messagesTop = top0 + cl.messagesTop
            clipRect(left = leftX, top = messagesTop - 2f * u, right = rightX, bottom = messagesTop + cl.messagesHeight + 2f * u) {
                for (b in cl.bubbles) {
                    var y = messagesTop + b.y
                    val bx = if (b.fromMe) rightX - 16f * u - b.w else leftX + 16f * u
                    b.label?.let { label ->
                        drawText(label, color = faint.copy(alpha = textAlpha), topLeft = Offset(bx + 6f * u, y))
                        y += label.size.height + 2f * u
                    }
                    val bh = b.layout.size.height + 14f * u
                    drawRoundRect(
                        color = (if (b.fromMe) mine else Color(0xFF26272D)).copy(alpha = textAlpha),
                        topLeft = Offset(bx, y),
                        size = Size(b.w, bh),
                        cornerRadius = CornerRadius(14f * u)
                    )
                    drawText(
                        b.layout,
                        color = (if (b.fromMe) Color(0xFF10141C) else Color.White).copy(alpha = textAlpha),
                        topLeft = Offset(bx + 11f * u, y + 7f * u)
                    )
                    if (b.sending) {
                        // Still sending: a little clock beside it.
                        drawIconAt(sendingPainter, bx - 10f * u, y + bh / 2f, 13f * u, faint, textAlpha)
                    }
                }
            }
            cl.time?.let { time ->
                drawText(time, color = faint.copy(alpha = textAlpha), topLeft = Offset(leftX + 20f * u, top0 + cl.timeY))
            }

            // The reply field and the mark-as-read button.
            val rowH = CHAT_ROW_HEIGHT * u
            val rowTop = top0 + cl.rowY
            val readLeft = rightX - 14f * u - rowH
            val fieldLeft = leftX + 14f * u
            val fieldRight = if (chat.canMarkRead) readLeft - 8f * u else rightX - 14f * u
            drawRoundRect(
                color = Color(0xFF1C1D22).copy(alpha = textAlpha),
                topLeft = Offset(fieldLeft, rowTop),
                size = Size(fieldRight - fieldLeft, rowH),
                cornerRadius = CornerRadius(rowH / 2f)
            )
            if (typingKey != note.key) {
                val hint = textMeasurer.measure(
                    if (chat.canReply) "Reply on ${chat.app}" else "Open ${chat.app} to reply",
                    style = TextStyle(fontSize = 13.sp),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    constraints = Constraints(maxWidth = (fieldRight - fieldLeft - 32f * u).toInt().coerceAtLeast(1))
                )
                drawText(
                    hint, color = faint.copy(alpha = textAlpha),
                    topLeft = Offset(fieldLeft + 16f * u, rowTop + (rowH - hint.size.height) / 2f)
                )
            }
            if (chat.canReply) hits.add(HitZone("reply", fieldLeft, rowTop, fieldRight, rowTop + rowH))
            if (chat.canMarkRead) {
                drawCircle(
                    Color(0xFF1C1D22).copy(alpha = textAlpha), radius = rowH / 2f,
                    center = Offset(readLeft + rowH / 2f, rowTop + rowH / 2f)
                )
                drawIconAt(readPainter, readLeft + rowH / 2f, rowTop + rowH / 2f, 20f * u, mine, textAlpha)
                hits.add(HitZone("read", readLeft, rowTop, readLeft + rowH, rowTop + rowH))
            }
        } else if (note.alertId == NOTIFICATIONS && chatFound != null) {
            // A message, before you tap it: their photo on the left, then who it's from and
            // the message.
            // STEP 25: the words are fitted first, then the photo is centred beside them.
            val photoLeft = cx - cardW / 2f + 16f * u
            val textX0 = photoLeft + CHAT_CARD_PHOTO * u + 12f * u
            val countRoom = if (notes.drop(1).any { it.alertId != MEDIA }) 44f * u else 16f * u
            val textW0 = (cx + cardW / 2f - countRoom - textX0).toInt().coerceAtLeast(0)
            val hasBoth = note.title.isNotBlank() && note.message.isNotBlank()
            val topLine = if (hasBoth) note.app + " · " + note.title else note.app
            val mainLine = if (note.message.isNotBlank()) note.message else note.title
            val lines = fitCardLines(
                textMeasurer,
                topLine, TextStyle(fontSize = 12.sp, color = Color(0xFF8FB4E8).copy(alpha = textAlpha)), textW0,
                mainLine, TextStyle(fontSize = 15.sp, color = Color.White.copy(alpha = textAlpha)), textW0,
                textTop, textBottom, u
            )
            val photoBox = iconFit(CHAT_CARD_PHOTO * u, lines.mid)
            val photoTop = lines.mid - photoBox / 2f
            val photoX = photoLeft + (CHAT_CARD_PHOTO * u - photoBox) / 2f   // a smaller photo stays centred in its place
            val photo = chatFound.avatar
            if (photo != null) {
                drawShapedArt(photo, DropShape.CIRCLE, photoX, photoTop, photoBox, textAlpha)
            } else {
                drawCircle(
                    Color(0xFF3A3F4B).copy(alpha = textAlpha), radius = photoBox / 2f,
                    center = Offset(photoX + photoBox / 2f, photoTop + photoBox / 2f)
                )
                val initial = textMeasurer.measure(
                    chatFound.title.take(1).uppercase(),
                    style = TextStyle(fontSize = 15.sp * (photoBox / (CHAT_CARD_PHOTO * u)), fontWeight = FontWeight.Bold)
                )
                drawText(
                    initial, color = Color.White.copy(alpha = textAlpha),
                    topLeft = Offset(
                        photoX + (photoBox - initial.size.width) / 2f,
                        photoTop + (photoBox - initial.size.height) / 2f
                    )
                )
            }
            // STEP 26c: the app's logo as a small badge on the photo's bottom right.
            appLogo(note.app)?.let { logo ->
                val badge = photoBox * CARD_APP_BADGE
                val bx = photoX + photoBox - badge * 0.8f
                val by = photoTop + photoBox - badge * 0.8f
                drawCircle(Color.Black.copy(alpha = textAlpha), radius = badge / 2f + 1.5f * u, center = Offset(bx + badge / 2f, by + badge / 2f))
                drawAppLogo(logo, bx, by, badge, textAlpha)
            }
            // A smaller photo leaves the words where they were, so they don't jump around.
            val textX = textX0
            lines.first?.let { drawText(it, topLeft = Offset(textX, lines.firstTop)) }
            drawText(lines.second, topLeft = Offset(textX, lines.secondTop))
            val waiting = notes.drop(1).count { it.alertId != MEDIA }   // the music player isn't counted
            if (waiting > 0) {
                val countLayout = textMeasurer.measure(
                    text = "+$waiting",
                    style = TextStyle(fontSize = 12.sp * lines.scale)
                )
                drawText(
                    textLayoutResult = countLayout,
                    color = Color(0xFF8FB4E8).copy(alpha = textAlpha),
                    topLeft = Offset(
                        cx + cardW / 2f - 28f * u - countLayout.size.width,
                        lines.top
                    )
                )
            }
        } else if (note.alertId == NOTIFICATIONS) {
            // Notifications: STEP 26c: the app's logo on the left, the words beside it
            // (left-aligned): the title in bold, the message under it. (STEP 25: fitted to the
            // card's height, in the middle up and down.)
            val logoLeft = cx - cardW / 2f + 16f * u
            val textX = logoLeft + CARD_APP_ICON * u + 12f * u
            val countRoom = if (notes.drop(1).any { it.alertId != MEDIA }) 44f * u else 16f * u
            val textW = (cx + cardW / 2f - countRoom - textX).toInt().coerceAtLeast(0)

            val hasBoth = note.title.isNotBlank() && note.message.isNotBlank()
            val topLine = if (hasBoth) note.title else note.app
            val mainLine = if (note.message.isNotBlank()) note.message else note.title

            val lines = fitCardLines(
                textMeasurer,
                topLine, TextStyle(fontSize = 14.sp, fontWeight = FontWeight.SemiBold, color = Color.White.copy(alpha = textAlpha)), textW,
                mainLine, TextStyle(fontSize = 13.sp, color = Color(0xFFC4C9D4).copy(alpha = textAlpha)), textW,
                textTop, textBottom, u
            )
            val logoBox = iconFit(CARD_APP_ICON * u, lines.mid)
            val logoTop = lines.mid - logoBox / 2f
            val logoX = logoLeft + (CARD_APP_ICON * u - logoBox) / 2f   // a smaller logo stays centred in its place
            val logo = appLogo(note.app)
            if (logo != null) {
                drawAppLogo(logo, logoX, logoTop, logoBox, textAlpha)
            } else {
                // No logo (Android won't share it): the app's first letter in a circle.
                drawCircle(
                    Color(0xFF3A3F4B).copy(alpha = textAlpha), radius = logoBox / 2f,
                    center = Offset(logoX + logoBox / 2f, logoTop + logoBox / 2f)
                )
                val initial = textMeasurer.measure(
                    note.app.take(1).uppercase(),
                    style = TextStyle(fontSize = 15.sp * (logoBox / (CARD_APP_ICON * u)), fontWeight = FontWeight.Bold)
                )
                drawText(
                    initial, color = Color.White.copy(alpha = textAlpha),
                    topLeft = Offset(logoX + (logoBox - initial.size.width) / 2f, logoTop + (logoBox - initial.size.height) / 2f)
                )
            }
            lines.first?.let { drawText(it, topLeft = Offset(textX, lines.firstTop)) }
            drawText(lines.second, topLeft = Offset(textX, lines.secondTop))

            val waiting = notes.drop(1).count { it.alertId != MEDIA }   // the music player isn't counted
            if (waiting > 0) {
                val countLayout = textMeasurer.measure(
                    text = "+$waiting",
                    style = TextStyle(fontSize = 12.sp * lines.scale)
                )
                drawText(
                    textLayoutResult = countLayout,
                    color = Color(0xFF8FB4E8).copy(alpha = textAlpha),
                    topLeft = Offset(
                        cx + cardW / 2f - 28f * u - countLayout.size.width,
                        lines.top
                    )
                )
            }
        } else if (note.alertId == MEDIA) {
            // ---- The music player ----
            // Cover, song, artist and the heart; a bar you can tap to jump, with the times;
            // shuffle / previous / play-pause / next / repeat; the lyrics when pulled down;
            // and a little handle at the bottom.
            val accent = Color(style.accent)
            val faint = Color(0xFF9AA6B8)
            val contentTop = cardTop + textShift
            val box = 56f * u
            val leftX = cx - cardW / 2f + 18f * u
            val rightX = cx + cardW / 2f - 18f * u
            val artMid = contentTop + 58f * u
            val t = track
            drawSlot(
                "art", note, topDef, style, leftPainter, leftX, false, artMid, box,
                0f, textAlpha, textMeasurer, 13.sp, art = t?.art
            )

            // The heart, top right.
            val heartX = rightX - 13f * u
            drawIconAt(
                if (liked) heartPainter else heartOutlinePainter, heartX, artMid, 26f * u,
                if (liked) accent else Color.White, textAlpha
            )
            hits.add(HitZone("like", heartX - 24f * u, artMid - 24f * u, heartX + 24f * u, artMid + 24f * u))

            // Song and "artist · app".
            val textX = leftX + box + 14f * u
            val textW = (heartX - 24f * u - textX).toInt().coerceAtLeast(0)
            val titleLayout = textMeasurer.measure(
                text = t?.title ?: note.title,
                style = TextStyle(fontSize = 16.sp, fontWeight = FontWeight.SemiBold),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                constraints = Constraints(maxWidth = textW)
            )
            val lineLayout = textMeasurer.measure(
                text = note.message,
                style = TextStyle(fontSize = 13.sp),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                constraints = Constraints(maxWidth = textW)
            )
            drawText(titleLayout, color = Color.White.copy(alpha = textAlpha), topLeft = Offset(textX, artMid - 22f * u))
            drawText(lineLayout, color = faint.copy(alpha = textAlpha), topLeft = Offset(textX, artMid + 2f * u))

            // The progress bar: the part you've heard is a gentle wave while it plays.
            val barY = contentTop + 106f * u
            val barW = rightX - leftX
            val posMs = t?.positionNow(clock) ?: 0L
            val durMs = t?.duration ?: 0L
            val fraction = if (durMs > 0) (posMs.toFloat() / durMs).coerceIn(0f, 1f) else 0f
            val playedX = leftX + barW * fraction
            drawLine(
                color = Color.White.copy(alpha = 0.2f * textAlpha),
                start = Offset(playedX, barY),
                end = Offset(rightX, barY),
                strokeWidth = 3f * u,
                cap = StrokeCap.Round
            )
            if (playedX > leftX + 1f) {
                val amp = WAVE_HEIGHT * u * waveAmount
                val phase = (clock % 1600L) / 1600f * 2f * PI.toFloat()
                fun waveY(x: Float) = barY + amp * sin((x - leftX) / (WAVE_LENGTH * u) * 2f * PI.toFloat() - phase)
                val wave = Path()
                var x = leftX
                wave.moveTo(x, waveY(x))
                while (x < playedX) {
                    x = minOf(x + 2f * u, playedX)
                    wave.lineTo(x, waveY(x))
                }
                drawPath(wave, accent.copy(alpha = textAlpha), style = Stroke(width = 3f * u, cap = StrokeCap.Round))
            }
            drawCircle(accent.copy(alpha = textAlpha), radius = 6f * u, center = Offset(playedX, barY))
            if (durMs > 0) {
                val small = TextStyle(fontSize = 11.sp)
                val elapsed = textMeasurer.measure(timeText(posMs), small)
                val remaining = textMeasurer.measure("-" + timeText(durMs - posMs), small)
                drawText(elapsed, color = faint.copy(alpha = textAlpha), topLeft = Offset(leftX, barY + 10f * u))
                drawText(
                    remaining, color = faint.copy(alpha = textAlpha),
                    topLeft = Offset(rightX - remaining.size.width, barY + 10f * u)
                )
                hits.add(HitZone("seek", leftX, barY - 16f * u, rightX, barY + 12f * u))
            }

            // The buttons: shuffle, previous, play/pause (in a circle of the accent color), next, repeat.
            val buttonsY = contentTop + 160f * u
            val gap = minOf(62f * u, barW / 4.4f)
            val dim = Color.White.copy(alpha = 0.55f)
            val shuffleX = cx - 2f * gap
            val repeatX = cx + 2f * gap
            drawIconAt(shufflePainter, shuffleX, buttonsY, 24f * u, if (shuffleOn) accent else dim, textAlpha)
            if (shuffleOn) drawCircle(accent.copy(alpha = textAlpha), radius = 2f * u, center = Offset(shuffleX, buttonsY + 17f * u))
            drawIconAt(previousPainter, cx - gap, buttonsY, 30f * u, Color.White, textAlpha)
            drawCircle(accent.copy(alpha = textAlpha), radius = 26f * u, center = Offset(cx, buttonsY))
            drawIconAt(if (t?.playing == true) pausePainter else playPainter, cx, buttonsY, 30f * u, Color(0xFF0A0C10), textAlpha)
            drawIconAt(nextPainter, cx + gap, buttonsY, 30f * u, Color.White, textAlpha)
            drawIconAt(
                if (repeatMode == REPEAT_ONE) repeatOnePainter else repeatPainter, repeatX, buttonsY, 24f * u,
                if (repeatMode != REPEAT_OFF) accent else dim, textAlpha
            )
            if (repeatMode != REPEAT_OFF) drawCircle(accent.copy(alpha = textAlpha), radius = 2f * u, center = Offset(repeatX, buttonsY + 17f * u))
            val reach = minOf(gap / 2f, 30f * u)
            for ((id, bx) in listOf("shuffle" to shuffleX, "prev" to cx - gap, "play" to cx, "next" to cx + gap, "repeat" to repeatX)) {
                hits.add(HitZone(id, bx - reach, buttonsY - 28f * u, bx + reach, buttonsY + 28f * u))
            }

            // ---- The lyrics, when pulled down: in their own rounded panel ----
            // The line being sung sits at the top in white; the next ones fade out below it.
            // When the song moves on, everything glides up and the old line fades away.
            val panelTop = contentTop + (MEDIA_PLAYER_HEIGHT - 10f) * u
            val panelBottom = bottom - 24f * u
            val lyricAlpha = textAlpha * ((lyr - 0.25f) / 0.75f).coerceIn(0f, 1f)
            if (lyricAlpha > 0f && panelBottom > panelTop + 4f * u) {
                hits.add(HitZone("lyrics", cx - cardW / 2f, panelTop, cx + cardW / 2f, panelBottom))
                val panelLeft = leftX - 4f * u
                val panelRight = rightX + 4f * u
                // The panel slides in a little as it appears.
                val slide = (1f - ((lyr - 0.25f) / 0.75f).coerceIn(0f, 1f)) * 14f * u
                drawRoundRect(
                    color = accent.copy(alpha = 0.13f * lyricAlpha),
                    topLeft = Offset(panelLeft, panelTop + slide),
                    size = Size(panelRight - panelLeft, panelBottom - panelTop - slide),
                    cornerRadius = CornerRadius(18f * u)
                )
                val pad = 14f * u
                val innerLeft = panelLeft + pad
                val innerTop = panelTop + pad + slide
                val innerBottom = panelBottom - 6f * u
                val lyricsW = (panelRight - panelLeft - 2f * pad).toInt().coerceAtLeast(0)
                clipRect(left = panelLeft, top = panelTop + 4f * u, right = panelRight, bottom = innerBottom) {
                    when (val ls = lyricsState) {
                        is LyricsState.Found -> {
                            // Every line has the same size, so nothing changes shape when a line
                            // becomes the current one: only its brightness and place change.
                            val lineStyle = TextStyle(fontSize = 17.sp, fontWeight = FontWeight.Bold)
                            val lineGap = 7f * u
                            // 1 just after a new line, gliding to 0.
                            val shift = if (glideFor == lineIndex) lineShift.value else 1f
                            fun layoutOf(i: Int) = textMeasurer.measure(
                                text = ls.lines[i].text,
                                style = lineStyle,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis,
                                constraints = Constraints(maxWidth = lyricsW)
                            )
                            // Brightness by place: 0 = the line being sung, 1 = the next one, ...
                            // "place" slides smoothly with the glide, so brightness does too.
                            fun alphaAt(place: Float): Float = when {
                                place <= 0f -> 1f
                                place < 1f -> 1f - 0.5f * place
                                else -> (0.5f - 0.14f * (place - 1f)).coerceAtLeast(0.12f)
                            }
                            val first = lineIndex.coerceAtLeast(0)
                            var y = innerTop
                            // The line that just finished: fades out as it glides up and away.
                            if (lineIndex >= 1 && shift > 0.01f) {
                                val gone = layoutOf(lineIndex - 1)
                                y += shift * (gone.size.height + lineGap)
                                drawText(
                                    gone, color = Color.White.copy(alpha = shift * lyricAlpha),
                                    topLeft = Offset(innerLeft, y - lineGap - gone.size.height)
                                )
                            }
                            var i = first
                            var place = if (lineIndex < 0) 1 else 0   // nothing sung yet: all "next"
                            while (i < ls.lines.size && y < innerBottom) {
                                val layout = layoutOf(i)
                                // White for the line being sung (brightening as it glides up),
                                // fainter and fainter for the lines after it.
                                val alpha = alphaAt(place + shift)
                                drawText(
                                    layout, color = Color.White.copy(alpha = alpha * lyricAlpha),
                                    topLeft = Offset(innerLeft, y)
                                )
                                y += layout.size.height + lineGap
                                i++
                                place++
                            }
                        }
                        else -> {
                            val message = when (ls) {
                                LyricsState.Loading -> "Finding the lyrics…"
                                LyricsState.Missing -> "No lyrics found for this song."
                                LyricsState.Failed -> "Couldn't reach the lyrics site. Is the internet on?"
                                LyricsState.Off -> "Lyrics are off. Turn them on in Drop > Home > Media & music."
                                else -> ""
                            }
                            val layout = textMeasurer.measure(
                                text = message,
                                style = TextStyle(fontSize = 14.sp),
                                maxLines = 3,
                                constraints = Constraints(maxWidth = lyricsW)
                            )
                            drawText(
                                layout, color = faint.copy(alpha = lyricAlpha),
                                topLeft = Offset(innerLeft, innerTop)
                            )
                        }
                    }
                }
            }

            // The handle: pull down (or tap it) for the lyrics.
            drawRoundRect(
                color = Color.White.copy(alpha = 0.3f * textAlpha),
                topLeft = Offset(cx - 16f * u, bottom - 12f * u),
                size = Size(32f * u, 4f * u),
                cornerRadius = CornerRadius(2f * u)
            )
            hits.add(HitZone("handle", cx - 60f * u, bottom - 26f * u, cx + 60f * u, bottom))
        } else {
            // An alert: its icon on the left, the name and a line of text, and the value
            // (or word) on the right if you chose one for the right side.
            // (STEP 25: the words are fitted to the card's height first, then the icon and the
            // value on the right are centred beside them.)
            val accent = Color(style.accent)
            val leftX = cx - cardW / 2f + 18f * u
            val textX = leftX + 36f * u + 12f * u
            val hasRight = style.right == "value" || style.right == "word"
            val rightEdge = cx + cardW / 2f - 18f * u - (if (hasRight) 90f * u else 0f)
            val textW = (rightEdge - textX).toInt().coerceAtLeast(0)
            val lines = fitCardLines(
                textMeasurer,
                note.title, TextStyle(fontSize = 14.sp, fontWeight = FontWeight.SemiBold, color = Color.White.copy(alpha = textAlpha)), textW,
                note.message, TextStyle(fontSize = 13.sp, color = Color(0xFF9AA6B8).copy(alpha = textAlpha)), textW,
                textTop, textBottom, u
            )
            val midY = lines.mid
            val box = iconFit(36f * u, midY)
            drawShapedIcon(leftPainter, shapeOf(style.shape), accent, leftX + (36f * u - box) / 2f, midY - box / 2f, box, textAlpha)
            if (hasRight) {
                drawSlot(
                    style.right, note, topDef, style, rightPainter, cx + cardW / 2f - 18f * u, true, midY, box,
                    80f * u, textAlpha, textMeasurer, 15.sp * lines.scale
                )
            }
            lines.first?.let { drawText(it, topLeft = Offset(textX, lines.firstTop)) }
            drawText(lines.second, topLeft = Offset(textX, lines.secondTop))
        }
    }
}
