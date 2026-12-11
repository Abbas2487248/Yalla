package com.abbas.yallaautoreplay;

import android.accessibilityservice.AccessibilityService;
import android.view.accessibility.AccessibilityEvent;
import android.view.accessibility.AccessibilityNodeInfo;
import android.os.SystemClock;
import java.util.Locale;

public class ReplayAccessibilityService extends AccessibilityService {
 private long lastTap=0;
 private boolean waitingForButtonToDisappear=false;
 private static final long COOLDOWN_MS=2500;
 @Override public void onAccessibilityEvent(AccessibilityEvent event) {
  if(event==null || getRootInActiveWindow()==null) return;
  AccessibilityNodeInfo root=getRootInActiveWindow();
  if(waitingForButtonToDisappear) {
   if(!containsReplay(root)) waitingForButtonToDisappear=false;
   return;
  }
  long now=SystemClock.elapsedRealtime();
  if(now-lastTap<COOLDOWN_MS) return;
  AccessibilityNodeInfo target=findReplay(root);
  if(target!=null && target.isEnabled()) {
   boolean clicked=target.performAction(AccessibilityNodeInfo.ACTION_CLICK);
   if(!clicked && target.getParent()!=null) clicked=target.getParent().performAction(AccessibilityNodeInfo.ACTION_CLICK);
   if(clicked) { lastTap=now; waitingForButtonToDisappear=true; }
  }
 }
 private boolean containsReplay(AccessibilityNodeInfo n) { return findReplay(n)!=null; }
 private AccessibilityNodeInfo findReplay(AccessibilityNodeInfo n) {
  if(n==null) return null;
  CharSequence t=n.getText(), d=n.getContentDescription();
  if(matches(t)||matches(d)) return n;
  for(int i=0;i<n.getChildCount();i++){ AccessibilityNodeInfo r=findReplay(n.getChild(i)); if(r!=null)return r; }
  return null;
 }
 private boolean matches(CharSequence s) {
  if(s==null)return false; String x=s.toString().toLowerCase(Locale.ROOT).replaceAll("\\s+"," ").trim();
  return x.equals("play again") || x.equals("play again!") || x.equals("العب مرة أخرى") || x.equals("العب مره اخرى") || x.equals("العب مجدداً") || x.equals("إعادة اللعب");
 }
 @Override public void onInterrupt() {}
}
