package com.abbas.yallaautoreplay;

import android.accessibilityservice.AccessibilityService;
import android.accessibilityservice.AccessibilityService.ScreenshotResult;
import android.graphics.Bitmap;
import android.graphics.Color;
import android.graphics.Point;
import android.graphics.Path;
import android.os.Build;
import android.os.Handler;
import android.os.Looper;
import android.view.Display;
import android.view.accessibility.AccessibilityEvent;
import android.view.accessibility.AccessibilityNodeInfo;
import android.view.accessibility.GestureDescription;
import java.util.concurrent.Executor;

public class ReplayAccessibilityService extends AccessibilityService {
    private final Handler handler = new Handler(Looper.getMainLooper());
    private boolean waitingForDisappear = false;
    private boolean captureInProgress = false;
    private static final int INTERVAL_MS = 1100;

    private final Runnable scanLoop = new Runnable() {
        @Override public void run() {
            if (!getSharedPreferences("replay", MODE_PRIVATE).getBoolean("running", false)) {
                handler.postDelayed(this, INTERVAL_MS);
                return;
            }
            if (Build.VERSION.SDK_INT >= 30 && !captureInProgress) captureScreen();
            handler.postDelayed(this, INTERVAL_MS);
        }
    };

    @Override protected void onServiceConnected() {
        super.onServiceConnected();
        handler.removeCallbacks(scanLoop);
        handler.post(scanLoop);
    }

    @Override public void onAccessibilityEvent(AccessibilityEvent event) { }
    @Override public void onInterrupt() { }

    private void captureScreen() {
        captureInProgress = true;
        try {
            takeScreenshot(Display.DEFAULT_DISPLAY, getMainExecutor(), new TakeScreenshotCallback() {
                @Override public void onSuccess(ScreenshotResult result) {
                    Bitmap hardware = Bitmap.wrapHardwareBuffer(
                        result.getHardwareBuffer(), result.getColorSpace());
                    if (hardware != null) {
                        Bitmap screen = hardware.copy(Bitmap.Config.ARGB_8888, false);
                        hardware.recycle();
                        result.getHardwareBuffer().close();
                        if (screen != null) {
                            Point center = findYellowButton(screen);
                            screen.recycle();
                            if (center != null && !waitingForDisappear) {
                                waitingForDisappear = true;
                                tap(center.x, center.y);
                            } else if (center == null) {
                                waitingForDisappear = false;
                            }
                        }
                    }
                    captureInProgress = false;
                }
                @Override public void onFailure(int errorCode) {
                    captureInProgress = false;
                }
            });
        } catch (Exception e) { captureInProgress = false; }
    }

    // Detects a large yellow rounded button by its color, connected area and wide shape.
    private Point findYellowButton(Bitmap source) {
        int scale = 4;
        int w = Math.max(1, source.getWidth() / scale);
        int h = Math.max(1, source.getHeight() / scale);
        Bitmap small = Bitmap.createScaledBitmap(source, w, h, true);
        boolean[] mask = new boolean[w * h];
        int[] pixels = new int[w * h];
        small.getPixels(pixels, 0, w, 0, 0, w, h);
        small.recycle();

        for (int i = 0; i < pixels.length; i++) {
            int c = pixels[i];
            int r = Color.red(c), g = Color.green(c), b = Color.blue(c);
            mask[i] = r > 205 && g > 125 && b < 85 && r >= g;
        }

        boolean[] seen = new boolean[mask.length];
        int[] queue = new int[mask.length];
        int bestArea = 0;
        Point best = null;
        for (int start = 0; start < mask.length; start++) {
            if (!mask[start] || seen[start]) continue;
            int head = 0, tail = 0;
            queue[tail++] = start;
            seen[start] = true;
            int minX = w, minY = h, maxX = 0, maxY = 0, area = 0;
            while (head < tail) {
                int p = queue[head++], x = p % w, y = p / w;
                area++;
                minX = Math.min(minX, x); maxX = Math.max(maxX, x);
                minY = Math.min(minY, y); maxY = Math.max(maxY, y);
                int[] neighbors = {p - 1, p + 1, p - w, p + w};
                for (int n : neighbors) {
                    if (n < 0 || n >= mask.length || seen[n] || !mask[n]) continue;
                    int nx = n % w, ny = n / w;
                    if (Math.abs(nx - x) + Math.abs(ny - y) != 1) continue;
                    seen[n] = true;
                    queue[tail++] = n;
                }
            }
            int bw = maxX - minX + 1, bh = maxY - minY + 1;
            float ratio = bh == 0 ? 0 : (float) bw / bh;
            if (area > bestArea && bw > w * 0.28f && bh > h * 0.035f
                    && ratio > 2.0f && ratio < 5.2f && area > 70) {
                bestArea = area;
                best = new Point((minX + maxX) * scale / 2,
                                 (minY + maxY) * scale / 2);
            }
        }
        return best;
    }

    private void tap(float x, float y) {
        Path path = new Path();
        path.moveTo(x, y);
        GestureDescription gesture = new GestureDescription.Builder()
            .addStroke(new GestureDescription.StrokeDescription(path, 0, 90)).build();
        dispatchGesture(gesture, null, null);
    }
}