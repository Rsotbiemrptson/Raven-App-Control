package dev.raven.control;
import android.app.*;import android.content.*;import android.content.pm.*;import android.graphics.*;import android.graphics.drawable.*;import android.os.*;import android.view.*;import android.view.accessibility.AccessibilityNodeInfo;import android.widget.*;import java.util.*;
/** Changes only two disposable fixtures; restores app appearance and filter preferences. */
public final class SmokeTest extends Instrumentation {
 private static final String A="dev.raven.control.fixture",B="dev.raven.control.fixture.two";
 private final StringBuilder report=new StringBuilder();private int count;private Activity activity;
 private boolean visualOnly;private ControlEngine engine;private Map<String,?> oldAppearance;private boolean oldShow;private String oldLast;
 private void check(boolean condition,String label){if(!condition)throw new AssertionError(label);count++;report.append("PASS ").append(label).append('\n');}
 @Override public void onCreate(Bundle args){super.onCreate(args);visualOnly=args!=null&&"true".equals(args.getString("visualOnly"));start();}
 @Override public void onStart(){
  Context c=getTargetContext();engine=new ControlEngine(c);oldAppearance=new HashMap<>(c.getSharedPreferences("appearance",0).getAll());oldShow=c.getSharedPreferences("display",0).getBoolean("showSystem",false);oldLast=c.getSharedPreferences("app-control",0).getString("last",null);if(visualOnly){visualChecks();return;}
  Throwable failure=null;
  try{
   check(!((KeyguardManager)c.getSystemService(Context.KEYGUARD_SERVICE)).isKeyguardLocked(),"Device unlocked");
   getUiAutomation();
   activity=startActivitySync(new Intent(c,MainActivity.class).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK));
   waitText("AYN root connected");
   int orientation=activity.getResources().getConfiguration().orientation;
   String prefix=orientation==1?"portrait":"landscape";
   for(boolean light:new boolean[]{false,true}){
    c.getSharedPreferences("appearance",0).edit().putString("mode",light?"light":"dark").commit();
    ActivityMonitor monitor=addMonitor(MainActivity.class.getName(),null,false);
    onUi(activity::recreate);
    activity=monitor.waitForActivityWithTimeout(8000);
    removeMonitor(monitor);
    check(activity!=null,"Activity recreated for theme");
    waitText("AYN root connected");
    waitForIdleSync();SystemClock.sleep(1200);
    final View shell=activity.getWindow().getDecorView().findViewWithTag("app-navigation");
    check(shell!=null,"Sidebar present "+prefix);
    capture(prefix+"-bounds.png");
    onUi(()->{
     int[] location=new int[2];shell.getLocationOnScreen(location);
     report.append("Sidebar bounds top=").append(location[1]).append(" height=").append(shell.getHeight()).append("\\n");check(location[1]==0&&shell.getHeight()==getResourcesHeight(),"Sidebar reaches top/bottom "+prefix);
    });
    navigate("Disabled");navigate("Enabled");
    check(shell==activity.getWindow().getDecorView().findViewWithTag("app-navigation"),"Sidebar remains attached across tabs");
    capture(prefix+(light?"-light-apps.png":"-dark-apps.png"));
    overflow();
    check(node("Settings")!=null&&node("About")!=null&&node("Report an issue")!=null,"Overflow menu rows");
    capture(prefix+(light?"-light-menu.png":"-dark-menu.png"));
    click("Settings");
    check(node("Theme")!=null,"Theme section");
    onUi(()->{
     Switch mode=(Switch)text(activity.getWindow().getDecorView(),"Dark mode");
     CheckBox follow=(CheckBox)text(activity.getWindow().getDecorView(),"Follow system");
     check(mode!=null&&follow!=null,"Dark mode switch and Follow system checkbox");
     check(mode.isEnabled()&&mode.isChecked()!=light,"Manual theme state matches palette");
     follow.performClick();
    });
    waitForIdleSync();SystemClock.sleep(250);
    onUi(()->{
     Switch mode=(Switch)text(activity.getWindow().getDecorView(),"Dark mode");
     CheckBox follow=(CheckBox)text(activity.getWindow().getDecorView(),"Follow system");
     check(follow.isChecked()&&!mode.isEnabled(),"Follow system disables manual mode");
     follow.performClick();
    });
    waitForIdleSync();SystemClock.sleep(200);
    onUi(()->{
     Switch mode=(Switch)text(activity.getWindow().getDecorView(),"Dark mode");
     check(mode.isEnabled(),"Unchecking Follow system restores manual mode");
     if(mode.isChecked()==light)mode.performClick();
    });
    waitForIdleSync();SystemClock.sleep(200);
    onUi(()->{View nav=activity.getWindow().getDecorView().findViewWithTag("app-navigation");int[] at=new int[2];nav.getLocationOnScreen(at);check(at[1]==0&&nav.getHeight()==getResourcesHeight(),"Sidebar remains full height after live theme changes");});capture(prefix+(light?"-light-settings.png":"-dark-settings.png"));
    checkToggleStates(prefix,light);
    click("Accent color");
    verifyPickerActions();
    check(node("Red value")!=null&&node("Green value")!=null&&node("Blue value")!=null,"Numeric RGB inputs fit");
    check(node("Cancel").isVisibleToUser()&&node("Default").isVisibleToUser()&&node("Apply").isVisibleToUser(),"Picker actions visible");
    capture(prefix+(light?"-light-picker.png":"-dark-picker.png"));
    String[] presets={"Use Raven Backup #64C895","Use Raven Gamepad #0070CC","Use Raven System Control #FF8000","Use Raven Boot Animation #F2C94C","Use Raven Stick Control #A875F5","Use Future Raven app #00BCD4"};
    for(String preset:presets){click(preset);check(node("Accent hex color").getText().toString().equalsIgnoreCase(preset.substring(preset.length()-7)),"Preset synchronizes "+preset);}
    onUi(()->((EditText)desc(getDialogDecor(),"Red value")).setText("123"));
    waitForIdleSync();SystemClock.sleep(200);
    check(node("Accent hex color").getText().toString().substring(1,3).equalsIgnoreCase("7B"),"RGB numeric edit updates hex");
    onUi(()->((EditText)desc(getDialogDecor(),"Accent hex color")).setText("#0070CC"));
    waitForIdleSync();SystemClock.sleep(200);
    check(node("Blue value").getText().toString().equals("204"),"Hex updates numeric RGB");
    int original=c.getSharedPreferences("appearance",0).getInt("accent",AppearanceColors.DEFAULT_ACCENT);
    click("Default");click("Cancel");
    check(c.getSharedPreferences("appearance",0).getInt("accent",AppearanceColors.DEFAULT_ACCENT)==original,"Default followed by Cancel preserves saved accent");
    click("Accent color");
    onUi(()->((EditText)desc(getDialogDecor(),"Accent hex color")).setText("#0070CC"));
    waitForIdleSync();click("Apply");
    check(c.getSharedPreferences("appearance",0).getInt("accent",0)==0xff0070cc,"Apply saves selected accent");
    click("Accent color");click("Default");click("Apply");
    check(c.getSharedPreferences("appearance",0).getInt("accent",0)==AppearanceColors.DEFAULT_ACCENT,"Default Apply restores app accent");
    overflow();click("About");verifyAbout();
    check(!anyScrollable(getUiAutomation().getRootInActiveWindow()),"About fixed and non-scrollable");
    capture(prefix+(light?"-light-about.png":"-dark-about.png"));
    click("License");
    check(findContains(getUiAutomation().getRootInActiveWindow(),"GNU GENERAL PUBLIC LICENSE")!=null,"Bundled License opens");
    capture(prefix+(light?"-light-license.png":"-dark-license.png"));
    click("Close");click("Close");
    overflow();click("About");
    long outsideTime=SystemClock.uptimeMillis();
    MotionEvent outsideDown=MotionEvent.obtain(outsideTime,outsideTime,0,2,getResourcesHeight()/2f,0);
    MotionEvent outsideUp=MotionEvent.obtain(outsideTime,outsideTime+60,1,2,getResourcesHeight()/2f,0);
    outsideDown.setSource(InputDevice.SOURCE_TOUCHSCREEN);outsideUp.setSource(InputDevice.SOURCE_TOUCHSCREEN);
    getUiAutomation().injectInputEvent(outsideDown,true);getUiAutomation().injectInputEvent(outsideUp,true);
    outsideDown.recycle();outsideUp.recycle();SystemClock.sleep(400);waitForIdleSync();
    check(find(getUiAutomation().getRootInActiveWindow(),"Version 1.3.2")==null,"About dismisses on outside tap");
    click("Back");
   }
  }catch(Throwable error){failure=error;}
  restorePreferences();
  Bundle done=new Bundle();done.putString("stream",report+(failure==null?"\nVISUAL CHECKS PASSED\n":"\nFAIL: "+android.util.Log.getStackTraceString(failure)));
  finish(failure==null?Activity.RESULT_OK:Activity.RESULT_CANCELED,done);
 }
 private void checkToggleStates(String prefix,boolean light){
  onUi(()->{
   Switch mode=(Switch)text(activity.getWindow().getDecorView(),"Dark mode");
   android.content.res.ColorStateList track=mode.getTrackTintList(),thumb=mode.getThumbTintList();
   int page=Color.parseColor(light?"#F5F5F8":"#131519");
   check(track.isStateful()&&track.getColorForState(new int[]{},0)!=page,"Track uses visible themed states");
   check(thumb.getColorForState(new int[]{},0)==Color.parseColor(light?"#FFFFFF":"#272B32"),"Off thumb uses neutral fill");
   boolean checked=mode.isChecked();
   for(boolean enabled:new boolean[]{true,false})for(boolean state:new boolean[]{false,true}){
    mode.setEnabled(enabled);mode.setChecked(state);
    Bitmap b=Bitmap.createBitmap(mode.getWidth(),mode.getHeight(),Bitmap.Config.ARGB_8888);mode.draw(new Canvas(b));
    try(java.io.FileOutputStream out=new java.io.FileOutputStream(new java.io.File(getTargetContext().getExternalFilesDir(null),prefix+(light?"-light":"-dark")+"-toggle-"+enabled+"-"+state+".png"))){b.compress(Bitmap.CompressFormat.PNG,100,out);}catch(Exception e){throw new AssertionError(e);}b.recycle();
   }
   mode.setEnabled(true);mode.setChecked(checked);
  });
 }
 private void verifyPickerActions(){
  onUi(()->{
   View decor=getDialogDecor();Button cancel=(Button)text(decor,"Cancel"),defaults=(Button)text(decor,"Default"),apply=(Button)text(decor,"Apply");
   for(Button b:new Button[]{cancel,defaults,apply})check(b.getBackground() instanceof ColorDrawable&&((ColorDrawable)b.getBackground()).getColor()==Color.TRANSPARENT,"Text-only picker action "+b.getText());
   check(cancel.getCurrentTextColor()==defaults.getCurrentTextColor()&&apply.getCurrentTextColor()!=cancel.getCurrentTextColor(),"Picker action text colors");
   int[] a=new int[2],b=new int[2],c=new int[2];cancel.getLocationOnScreen(a);defaults.getLocationOnScreen(b);apply.getLocationOnScreen(c);
   check(a[0]<b[0]&&b[0]<c[0]&&a[1]==b[1]&&b[1]==c[1],"Picker action order and alignment");
  });
 }
 private View getDialogDecor(){
  // Query the dialog window belonging to this app, preserving normal UI controls.
  try{
   Class<?> global=Class.forName("android.view.WindowManagerGlobal");
   Object instance=global.getMethod("getInstance").invoke(null);
   java.lang.reflect.Field roots=global.getDeclaredField("mViews");roots.setAccessible(true);
   java.util.List<?> views=(java.util.List<?>)roots.get(instance);
   return (View)views.get(views.size()-1);
  }catch(Exception e){throw new AssertionError(e);}
 }
 private int getResourcesHeight(){Bitmap b=getUiAutomation().takeScreenshot();int height=b.getHeight();b.recycle();return height;}
  private void visualChecks(){try{getTargetContext().getSharedPreferences("appearance",0).edit().putString("mode","dark").apply();getUiAutomation();activity=startActivitySync(new Intent(getTargetContext(),MainActivity.class).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK));waitText("AYN root connected");SystemClock.sleep(800);capture("enabled-dark.png");overflow();click("Settings");SystemClock.sleep(800);capture("settings-dark.png");click("Accent color");SystemClock.sleep(800);capture("accent-picker.png");click("Cancel");overflow();click("About");SystemClock.sleep(800);verifyAbout();capture("about-dark.png");click("Close");click("Light or dark mode");click("Light");SystemClock.sleep(800);capture("settings-light.png");overflow();click("About");SystemClock.sleep(800);verifyAbout();capture("about-light.png");click("Close");restorePreferences();Bundle done=new Bundle();done.putString("stream",report+"Visual checks passed. No app states changed.\n");finish(Activity.RESULT_OK,done);}catch(Throwable e){restorePreferences();Bundle done=new Bundle();done.putString("stream",android.util.Log.getStackTraceString(e));finish(Activity.RESULT_CANCELED,done);}}
 private void restorePreferences(){Context c=getTargetContext();android.content.SharedPreferences.Editor p=c.getSharedPreferences("appearance",0).edit().clear();for(Map.Entry<String,?> e:oldAppearance.entrySet()){if(e.getValue() instanceof Integer)p.putInt(e.getKey(),(Integer)e.getValue());else if(e.getValue() instanceof String)p.putString(e.getKey(),(String)e.getValue());else if(e.getValue() instanceof Boolean)p.putBoolean(e.getKey(),(Boolean)e.getValue());}p.commit();c.getSharedPreferences("display",0).edit().putBoolean("showSystem",oldShow).commit();android.content.SharedPreferences.Editor last=c.getSharedPreferences("app-control",0).edit();if(oldLast==null)last.remove("last");else last.putString("last",oldLast);last.commit();}
 private void verifyConfirmation(String title){check(node(title)!=null,"Confirmation title: "+title);AccessibilityNodeInfo root=getUiAutomation().getRootInActiveWindow();check(!hasClass(root,"android.widget.ImageView"),"Confirmation has no app icon");check(!nodeText(root).contains("until you enable"),"Confirmation has no redundant disable explanation");}
 private void verifyAbout(){capture("about-inspection.png");check(node("Raven App Control")!=null&&node("Version 1.3.2")!=null,"About shows app and current version");AccessibilityNodeInfo root=getUiAutomation().getRootInActiveWindow();if(anyScrollable(root))report.append("About accessibility: ").append(nodeSummary(root)).append("\\n");check(!anyScrollable(root),"About does not scroll");check(!nodeText(root).toLowerCase(Locale.ROOT).contains("raven family")&&!nodeText(root).contains("Raven Backup"),"About pertains only to App Control");AccessibilityNodeInfo license=node("License");check(license!=null&&license.isVisibleToUser(),"About License link visible without scrolling");check(node("Close")!=null&&node("Close").isVisibleToUser(),"About Close button visible");}
 private void compareSolidIcon(){try{android.graphics.drawable.AdaptiveIconDrawable icon=(android.graphics.drawable.AdaptiveIconDrawable)getTargetContext().getPackageManager().getApplicationIcon("dev.raven.control");android.graphics.drawable.AdaptiveIconDrawable backup=(android.graphics.drawable.AdaptiveIconDrawable)getTargetContext().getPackageManager().getApplicationIcon("dev.raven.backup");check(((ColorDrawable)icon.getBackground()).getColor()==((ColorDrawable)backup.getBackground()).getColor(),"Icon solid background matches Backup");Bitmap b=Bitmap.createBitmap(256,256,Bitmap.Config.ARGB_8888);icon.setBounds(0,0,256,256);icon.draw(new Canvas(b));boolean solid=true;for(int y=64;y<192;y++)for(int x=64;x<192;x++)if(Color.alpha(b.getPixel(x,y))!=255)solid=false;check(solid,"Rendered icon core is fully opaque");b.recycle();}catch(Exception e){throw new AssertionError(e);}}
 private void checkOverflowCenter(){View v=desc(activity.getWindow().getDecorView(),"More options");Bitmap b=Bitmap.createBitmap(v.getWidth(),v.getHeight(),Bitmap.Config.ARGB_8888);v.draw(new Canvas(b));int l=b.getWidth(),r=0,t=b.getHeight(),bottom=0;for(int y=0;y<b.getHeight();y++)for(int x=0;x<b.getWidth();x++){int c=b.getPixel(x,y);if(Color.red(c)>220&&Color.green(c)>220&&Color.blue(c)>220){l=Math.min(l,x);r=Math.max(r,x);t=Math.min(t,y);bottom=Math.max(bottom,y);}}check(Math.abs((l+r+1)/2f-b.getWidth()/2f)<=1&&Math.abs((t+bottom+1)/2f-b.getHeight()/2f)<=1,"Three dots centered horizontally and vertically");b.recycle();}
 private LinearLayout nav(){return activity.getWindow().getDecorView().findViewWithTag("app-navigation");}
 private Button navButton(String label){for(int i=0;i<nav().getChildCount();i++){View v=nav().getChildAt(i);if(v instanceof Button&&((Button)v).getText().toString().equals(label))return (Button)v;}return null;}
 private void navigate(String label){onUi(()->navButton(label).performClick());waitForIdleSync();SystemClock.sleep(100);}
 private void setQuery(String value){onUi(()->search(activity.getWindow().getDecorView()).setText(value));waitForIdleSync();SystemClock.sleep(180);}
 private Switch appSwitch(String pkg){TextView p=text(activity.getWindow().getDecorView(),pkg);return p==null?null:toggle((View)p.getParent().getParent());}
 private void waitState(String pkg,boolean enabled)throws Exception{for(int i=0;i<80;i++){if(engine.isEnabled(pkg)==enabled){SystemClock.sleep(200);waitForIdleSync();return;}SystemClock.sleep(100);}throw new AssertionError("State did not change: "+pkg);}
 private void waitText(String label){for(int i=0;i<100;i++){final boolean[] found={false};onUi(()->found[0]=text(activity.getWindow().getDecorView(),label)!=null);if(found[0])return;SystemClock.sleep(100);}throw new AssertionError("Missing activity text: "+label);}
 private void overflow(){onUi(()->desc(activity.getWindow().getDecorView(),"More options").performClick());waitForIdleSync();SystemClock.sleep(150);}
 private AccessibilityNodeInfo node(String label){for(int i=0;i<25;i++){AccessibilityNodeInfo found=find(getUiAutomation().getRootInActiveWindow(),label);if(found!=null)return found;SystemClock.sleep(80);}return null;}
 private AccessibilityNodeInfo find(AccessibilityNodeInfo n,String label){if(n==null)return null;if(n.getText()!=null&&n.getText().toString().equalsIgnoreCase(label)||n.getContentDescription()!=null&&n.getContentDescription().toString().equalsIgnoreCase(label))return n;for(int i=0;i<n.getChildCount();i++){AccessibilityNodeInfo f=find(n.getChild(i),label);if(f!=null)return f;}return null;}
 private AccessibilityNodeInfo findContains(AccessibilityNodeInfo n,String label){if(n==null)return null;if(n.getText()!=null&&n.getText().toString().contains(label)||n.getContentDescription()!=null&&n.getContentDescription().toString().contains(label))return n;for(int i=0;i<n.getChildCount();i++){AccessibilityNodeInfo f=findContains(n.getChild(i),label);if(f!=null)return f;}return null;}
 private String nodeSummary(AccessibilityNodeInfo n){if(n==null)return "";String s=n.getClassName()+" scroll="+n.isScrollable()+" visible="+n.isVisibleToUser()+" text="+n.getText()+"; ";for(int i=0;i<n.getChildCount();i++)s+=nodeSummary(n.getChild(i));return s;} private boolean hasClass(AccessibilityNodeInfo n,String name){if(n==null)return false;if(name.contentEquals(n.getClassName()==null?"":n.getClassName()))return true;for(int i=0;i<n.getChildCount();i++)if(hasClass(n.getChild(i),name))return true;return false;}
 private boolean anyScrollable(AccessibilityNodeInfo n){if(n==null)return false;if(n.isScrollable())return true;for(int i=0;i<n.getChildCount();i++)if(anyScrollable(n.getChild(i)))return true;return false;}
 private String nodeText(AccessibilityNodeInfo n){if(n==null)return "";StringBuilder s=new StringBuilder();if(n.getText()!=null)s.append(n.getText()).append('\n');for(int i=0;i<n.getChildCount();i++)s.append(nodeText(n.getChild(i)));return s.toString();}
 private void click(String label){AccessibilityNodeInfo n=node(label);if(n==null)throw new AssertionError("Missing dialog action: "+label);Rect r=new Rect();n.getBoundsInScreen(r);long t=SystemClock.uptimeMillis();MotionEvent down=MotionEvent.obtain(t,t,0,r.centerX(),r.centerY(),0),up=MotionEvent.obtain(t,t+60,1,r.centerX(),r.centerY(),0);down.setSource(InputDevice.SOURCE_TOUCHSCREEN);up.setSource(InputDevice.SOURCE_TOUCHSCREEN);try{if(!getUiAutomation().injectInputEvent(down,true)||!getUiAutomation().injectInputEvent(up,true))throw new AssertionError("Could not click "+label);}finally{down.recycle();up.recycle();}SystemClock.sleep(220);waitForIdleSync();}
 private void capture(String name){SystemClock.sleep(400);Bitmap image=getUiAutomation().takeScreenshot();try(java.io.FileOutputStream out=new java.io.FileOutputStream(new java.io.File(getTargetContext().getExternalFilesDir(null),name))){image.compress(Bitmap.CompressFormat.PNG,100,out);}catch(Exception e){throw new AssertionError(e);}finally{image.recycle();}}
 private void onUi(Runnable action){java.util.concurrent.atomic.AtomicReference<Throwable> error=new java.util.concurrent.atomic.AtomicReference<>();runOnMainSync(()->{try{action.run();}catch(Throwable e){error.set(e);}});if(error.get()!=null)throw new AssertionError(error.get());}
 private TextView text(View v,String label){if(v instanceof TextView&&!(v instanceof EditText)&&((TextView)v).getText().toString().equals(label))return (TextView)v;if(v instanceof ViewGroup){ViewGroup g=(ViewGroup)v;for(int i=0;i<g.getChildCount();i++){TextView f=text(g.getChildAt(i),label);if(f!=null)return f;}}return null;}
 private EditText search(View v){if(v instanceof EditText)return (EditText)v;if(v instanceof ViewGroup){ViewGroup g=(ViewGroup)v;for(int i=0;i<g.getChildCount();i++){EditText f=search(g.getChildAt(i));if(f!=null)return f;}}return null;}
 private Switch toggle(View v){if(v instanceof Switch)return (Switch)v;if(v instanceof ViewGroup){ViewGroup g=(ViewGroup)v;for(int i=0;i<g.getChildCount();i++){Switch f=toggle(g.getChildAt(i));if(f!=null)return f;}}return null;}
 private View desc(View v,String label){if(label.contentEquals(v.getContentDescription()==null?"":v.getContentDescription()))return v;if(v instanceof ViewGroup){ViewGroup g=(ViewGroup)v;for(int i=0;i<g.getChildCount();i++){View f=desc(g.getChildAt(i),label);if(f!=null)return f;}}return null;}
 private String allText(View v){StringBuilder s=new StringBuilder();if(v instanceof TextView)s.append(((TextView)v).getText());if(v instanceof ViewGroup){ViewGroup g=(ViewGroup)v;for(int i=0;i<g.getChildCount();i++)s.append(allText(g.getChildAt(i)));}return s.toString();}
}