package com.rfandango.haku_x

import android.app.Activity
import android.os.Build
import android.util.Log
import android.view.Display

/**
 * The screen's refresh rate matched to the frames the game shows: its vblank
 * rate (50 or 59.94 Hz, a mod's 120), times frame generation's multiplier.
 * Each frame then stays on screen for the same number of refreshes: a 60 fps
 * game on a 90 Hz panel showed frames for one refresh, then two, unevenly;
 * frame generation's x2 wants a 120 Hz panel the phone may have left at 60.
 *
 * The mode is the window's preferredDisplayModeId: among the display's modes
 * at its current resolution, the one whose rate repeats each frame most
 * evenly (ARMSX2's RefreshRateVote, GPL-3.0+): exact multiples first, the
 * current mode on a tie, then the faster one. A rate below the frames' is
 * never chosen. With no mode better than the current one, the window asks
 * for none and the system keeps its own choice.
 */
class RefreshRateMatch(private val activity: Activity) {
  private var target = 0f
  private var requested = -1

  /** The rate the frames are shown at (0: not known yet: no request). */
  fun update(framesHz: Float) {
    if (framesHz == target) return
    target = framesHz
    val display = display() ?: return
    val current = display.mode
    val chosen = if (framesHz in MIN_HZ..MAX_HZ) choose(framesHz, current, display.supportedModes.toList()) else null
    val id = if (chosen == null || chosen.modeId == current.modeId && requested <= 0) 0 else chosen.modeId
    if (framesHz > 0f) {
      Log.i(
        TAG,
        "display: frames at %.2f Hz; modes %s, now %.2f Hz; chosen %s".format(
          framesHz,
          display.supportedModes.joinToString { "%.2f".format(it.refreshRate) },
          current.refreshRate,
          chosen?.let { "%.2f Hz".format(it.refreshRate) } ?: "none",
        ),
      )
    }
    if (id == requested || id == 0 && requested <= 0) {
      requested = id
      return
    }
    requested = id
    val lp = activity.window.attributes
    lp.preferredDisplayModeId = id
    activity.window.attributes = lp
    Log.i(
      TAG,
      if (id == 0) "display: the system's mode (%.2f Hz now) for %.2f Hz".format(current.refreshRate, framesHz)
      else "display: %.2f Hz for frames at %.2f Hz (was %.2f Hz)".format(chosen!!.refreshRate, framesHz, current.refreshRate),
    )
  }

  /** The window asks for no mode again (the setting off). */
  fun clear() {
    target = 0f
    if (requested > 0) {
      val lp = activity.window.attributes
      lp.preferredDisplayModeId = 0
      activity.window.attributes = lp
    }
    requested = -1
  }

  @Suppress("DEPRECATION")
  private fun display(): Display? =
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) activity.display else activity.windowManager.defaultDisplay

  companion object {
    private const val TAG = "hakuX-display"
    private const val MIN_HZ = 20f
    private const val MAX_HZ = 500f

    /**
     * A frame spanning q refreshes and a fraction f shows for q or q + 1:
     * the mode minimising its mean squared error, f (1 - f) / hz², with
     * exact multiples (f = 0) tied. Modes at another resolution are left
     * out: switching to one would change what the game is drawn into.
     */
    fun choose(framesHz: Float, current: Display.Mode, modes: List<Display.Mode>): Display.Mode? =
      modes.filter {
        it.physicalWidth == current.physicalWidth && it.physicalHeight == current.physicalHeight &&
          it.refreshRate.isFinite() && it.refreshRate >= framesHz - TOLERANCE_HZ
      }.minWithOrNull(
        compareBy<Display.Mode> { error(framesHz, it.refreshRate) }
          .thenBy { it.modeId != current.modeId }
          .thenByDescending { it.refreshRate }
      )

    /** 0 for a rate that is a whole multiple of the frames' (59.94 on 60 or 120 Hz counts as one). */
    private fun error(framesHz: Float, hz: Float): Double {
      val ratio = hz.toDouble() / framesHz
      var f = ratio - Math.floor(ratio)
      if (f < MULTIPLE_SLACK || f > 1 - MULTIPLE_SLACK) f = 0.0
      return f * (1 - f) / (hz.toDouble() * hz)
    }

    /** A 59.94 Hz NTSC mode on a 60 Hz panel is the same rate (0.1% apart: a frame repeated every 17 s). */
    private const val TOLERANCE_HZ = 0.5f
    private const val MULTIPLE_SLACK = 0.01
  }
}
