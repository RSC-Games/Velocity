package com.rsc_games.velocity.renderer.window;

import com.rsc_games.velocity.util.Point;
import com.rsc_games.velocity.util.Vector2;

/**
 * VXRA's generic window system interface. GLFW / DirectX / AWT or any other frame type
 * may be contained within this class. Actual implementation must be done by each 
 * VXRA-compliant extension renderer.
 */
public interface Window {
    /**
     * Return this window's current resolution. May change based on previously issued
     * resize events.
     * 
     * @return Window resolution.
     */
    public Point getResolution();

    /**
     * Return the currently determined virtual resolution based off the real resolution and
     * screen aspect ratio. Only scales on the Y axis.
     * 
     * @return Optimal virtual resolution.
     */
    public Point getVirtualResolution();

    /**
     * Returns this window's current position on screen. May change if the player moves
     * the window.
     * 
     * @return Current window position on screen.
     */
    public Point getPosition();

    /**
     * Return the mouse pointer location on the frame, with the origin transformed to the
     * top left corner of the render surface.
     * 
     * @return The mouse pointer location on screen relative to the screen.
     */
    public Vector2 getPointerLocation();

    /**
     * Enter fullscreen in the current window.
     * @since Velocity v0.6.2.0
     */
    public void enterFullScreen();

    /**
     * Exit fullscreen in this window.
     * @since Velocity v0.6.2.0
     */
    public void exitFullScreen();

    /**
     * Set the window's visibility on screen. Initially is not visible.
     * 
     * @param state Show window (if {@code true}) or hide it (if {@code false}).
     */
    public void setVisible(boolean state);
}
