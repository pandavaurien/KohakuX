package com.rfandango.haku_x.input

import android.os.SystemClock
import android.view.KeyEvent
import com.rfandango.haku_x.data.Controllers

/**
 * A controller's savestate hotkeys: Select + L1 saves the quick save,
 * Select + R1 loads it. Select is the controller's Select key, or its Back
 * key on handhelds whose select sends Back (the RP5).
 *
 * Select itself still reaches the game (it is the Xbox Back button on most
 * mappings): only L1 and R1 pressed with it are kept from the game, and a
 * Back key used for a hotkey doesn't open the menu when it is let go.
 */
class StateHotkeys(
  private val enabled: () -> Boolean,
  private val onSave: () -> Unit,
  private val onLoad: () -> Unit,
) {
  /** device id -> the select key held on it */
  private val selectHeld = HashMap<Int, Int>()
  /** devices whose held select fired a hotkey: its release is swallowed when it is Back */
  private val used = HashSet<Int>()
  /** keys (device id << 16 | key code) whose press fired a hotkey: their release is the hotkey's too */
  private val swallowed = HashSet<Long>()
  private var lastFired = 0L

  /**
   * Nothing held any more: the window lost the focus (a dialog, such as the
   * save's, took the keys), so the releases of the keys held went to it.
   */
  fun reset() {
    selectHeld.clear()
    used.clear()
    swallowed.clear()
  }

  /** True when the event was the hotkeys' (the activity drops it). */
  fun onKey(e: KeyEvent): Boolean {
    val d = e.device ?: return false
    if (!Controllers.isGameController(d)) return false
    val id = d.id
    val code = e.keyCode
    val down = e.action == KeyEvent.ACTION_DOWN
    val up = e.action == KeyEvent.ACTION_UP
    if (code == KeyEvent.KEYCODE_BUTTON_SELECT || code == KeyEvent.KEYCODE_BACK) {
      if (down && e.repeatCount == 0) {
        selectHeld[id] = code
        used.remove(id)
      } else if (up) {
        selectHeld.remove(id)
        /* a Back key that fired a hotkey: no menu on its release */
        if (used.remove(id) && code == KeyEvent.KEYCODE_BACK) return true
      }
      return false
    }
    val tag = (id.toLong() shl 16) or code.toLong()
    if (up && swallowed.remove(tag)) return true
    if (code != KeyEvent.KEYCODE_BUTTON_L1 && code != KeyEvent.KEYCODE_BUTTON_R1) return false
    if (selectHeld[id] == null) {
      if (down) swallowed.remove(tag) /* a press of its own: its release is the game's */
      return false
    }
    if (down) {
      if (e.repeatCount == 0) {
        swallowed += tag
        used += id
        fire(if (code == KeyEvent.KEYCODE_BUTTON_L1) onSave else onLoad)
      }
      return true
    }
    return false
  }

  /** Only while a game runs with no menu or editor up, and once per second. */
  private fun fire(action: () -> Unit) {
    val now = SystemClock.uptimeMillis()
    if (now - lastFired < DEBOUNCE_MS || !enabled()) return
    lastFired = now
    action()
  }

  private companion object {
    const val DEBOUNCE_MS = 1000L
  }
}
