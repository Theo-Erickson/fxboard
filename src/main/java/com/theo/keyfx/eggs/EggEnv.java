package com.theo.keyfx.eggs;

/**
 * What the engine needs from keyfx. KeyFx implements it; tests use a fake. playFx and tellStarted
 * are called outside the engine's lock, but must not block.
 */
public interface EggEnv {
    /** The Easter eggs setting. */
    boolean eggsOn();

    /** The "show an egg on the enter key" setting. */
    boolean tellOn();

    /** keyfx's privacy rules say the current field is private. */
    boolean privateField();

    /** Milliseconds on a monotonic clock, for example SystemClock.uptimeMillis(). */
    long now();

    /** Play an egg effect by id. Unknown ids do nothing. */
    void playFx(String id);

    /** The tell just started; the host should redraw the enter key now and when it ends. */
    void tellStarted();
}
