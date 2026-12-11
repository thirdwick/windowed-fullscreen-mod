package com.thirdwick.windowedfullscreen;

import com.sun.jna.Function;
import com.sun.jna.LastErrorException;
import com.sun.jna.Memory;
import com.sun.jna.NativeLibrary;
import com.sun.jna.Pointer;
import com.sun.jna.WString;
import org.lwjgl.LWJGLException;
import org.lwjgl.opengl.Display;
import org.lwjgl.opengl.DisplayMode;

final class BorderlessWindow {
    private static final int GWL_STYLE = -16;
    private static final int WS_OVERLAPPEDWINDOW = 0x00CF0000;
    private static final int WS_POPUP = 0x80000000;
    private static final int SWP_NOSIZE = 0x0001;
    private static final int SWP_NOMOVE = 0x0002;
    private static final int SWP_NOZORDER = 0x0004;
    private static final int SWP_NOACTIVATE = 0x0010;
    private static final int SWP_FRAMECHANGED = 0x0020;
    private static final int SWP_NOOWNERZORDER = 0x0200;

    private static final boolean WINDOWS = System.getProperty("os.name").toLowerCase().contains("win");

    private static Pointer windowHandle;
    private static int originalStyle;
    private static int originalX;
    private static int originalY;
    private static DisplayMode originalDisplayMode;
    private static boolean originalResizable;
    private static boolean originalFullscreen;

    private BorderlessWindow() {
    }

    static boolean isSupportedPlatform() {
        return WINDOWS;
    }

    static boolean setEnabled(boolean enabled) throws LWJGLException {
        if (!WINDOWS || !Display.isCreated()) {
            return false;
        }
        return enabled ? enable() : disable();
    }

    private static boolean enable() throws LWJGLException {
        if (windowHandle != null) {
            return true;
        }

        Pointer handle = findWindow();
        if (handle == null) {
            throw new IllegalStateException("Could not find the Minecraft window.");
        }

        Memory rectangle = new Memory(16);
        if (getFunction("GetWindowRect").invokeInt(new Object[] { handle, rectangle }) == 0) {
            throw new IllegalStateException("Could not read the Minecraft window bounds.");
        }

        int style = getFunction("GetWindowLongW").invokeInt(new Object[] { handle, GWL_STYLE });
        DisplayMode desktopMode = Display.getDesktopDisplayMode();
        int borderlessWidth = desktopMode.getWidth() + 1;
        int borderlessHeight = desktopMode.getHeight();
        DisplayMode borderlessMode = new DisplayMode(borderlessWidth, borderlessHeight);

        originalStyle = style;
        originalX = rectangle.getInt(0);
        originalY = rectangle.getInt(4);
        originalDisplayMode = Display.getDisplayMode();
        originalResizable = Display.isResizable();
        originalFullscreen = Display.isFullscreen();

        Display.setFullscreen(false);
        Display.setResizable(false);
        try {
            Display.setDisplayMode(borderlessMode);
            Display.setLocation(0, 0);
        } catch (LWJGLException exception) {
            restoreDisplayMode();
            throw exception;
        }

        Pointer updatedHandle = findWindow();
        if (updatedHandle == null) {
            restoreDisplayMode();
            throw new IllegalStateException("Could not find the Minecraft window after changing display mode.");
        }

        getFunction("SetWindowLongW")
                .invokeInt(new Object[] { updatedHandle, GWL_STYLE, (style & ~WS_OVERLAPPEDWINDOW) | WS_POPUP });

        try {
            if (!setWindowBounds(updatedHandle, 0, 0, borderlessWidth, borderlessHeight)) {
                throw new IllegalStateException("Could not apply the borderless Minecraft window style.");
            }
        } catch (IllegalStateException exception) {
            getFunction("SetWindowLongW").invokeInt(new Object[] { updatedHandle, GWL_STYLE, originalStyle });
            restoreDisplayMode();
            Display.setLocation(originalX, originalY);
            throw exception;
        }

        windowHandle = updatedHandle;
        return true;
    }

    private static boolean disable() throws LWJGLException {
        if (windowHandle == null) {
            return true;
        }

        restoreDisplayMode();
        Pointer restoredHandle = findWindow();
        if (restoredHandle == null) {
            throw new IllegalStateException("Could not find the Minecraft window after restoring display mode.");
        }
        getFunction("SetWindowLongW").invokeInt(new Object[] { restoredHandle, GWL_STYLE, originalStyle });
        if (!refreshWindowStyle(restoredHandle)) {
            throw new IllegalStateException("Could not restore the Minecraft window style.");
        }
        windowHandle = restoredHandle;
        if (!originalFullscreen) {
            Display.setLocation(originalX, originalY);
        }

        windowHandle = null;
        return true;
    }

    private static void restoreDisplayMode() throws LWJGLException {
        Display.setDisplayMode(originalDisplayMode);
        Display.setResizable(originalResizable);
        Display.setFullscreen(originalFullscreen);
    }

    private static Pointer findWindow() {
        NativeLibrary user32 = NativeLibrary.getInstance("user32");
        Function findWindow = user32.getFunction("FindWindowW", Function.ALT_CONVENTION);
        return findWindow.invokePointer(new Object[] { null, new WString(Display.getTitle()) });
    }

    private static Function getFunction(String name) {
        return NativeLibrary.getInstance("user32").getFunction(name, Function.ALT_CONVENTION);
    }

    private static boolean refreshWindowStyle(Pointer handle) {
        return invokeSetWindowPos(handle, Pointer.NULL, 0, 0, 0, 0,
                SWP_FRAMECHANGED | SWP_NOOWNERZORDER | SWP_NOSIZE | SWP_NOMOVE

                        | SWP_NOACTIVATE | SWP_NOZORDER);
    }

    private static boolean setWindowBounds(Pointer handle, int x, int y, int width, int height) {
        return invokeSetWindowPos(handle, Pointer.NULL, x, y, width, height,
                SWP_FRAMECHANGED | SWP_NOOWNERZORDER | SWP_NOACTIVATE | SWP_NOZORDER);
    }

    private static boolean invokeSetWindowPos(Pointer handle, Pointer insertAfter, int x, int y, int width, int height,
            int flags) {
        Function setWindowPos = NativeLibrary.getInstance("user32").getFunction("SetWindowPos",
                Function.ALT_CONVENTION | Function.THROW_LAST_ERROR);
        try {
            return setWindowPos.invokeInt(new Object[] { handle, insertAfter, x, y, width, height, flags }) != 0;
        } catch (LastErrorException exception) {
            throw new IllegalStateException("SetWindowPos failed with Windows error " + exception.getErrorCode() + ".",
                    exception);
        }
    }
}
