package dev.raven.control;

import android.app.*;
import android.content.*;
import android.content.res.*;
import android.graphics.*;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.os.Bundle;
import android.text.*;
import android.view.*;
import android.view.inputmethod.InputMethodManager;
import android.widget.*;
import java.util.*;
import java.util.concurrent.*;

public final class MainActivity extends Activity {
 private int BG,SURFACE,CARD,NEUTRAL,TEXT,MUTED,ACCENT,ACCENT_TEXT,INK;
 private boolean lightTheme,landscape,busy,rootReady,disposed,pendingLayout,settings,showSystem;
 private static final int EXPORT_RECOVERY=71;
 private final Map<String,android.os.Parcelable> listPositions=new HashMap<>();
 private String listPositionKey="";
 private boolean restoreListPosition;
 private String pendingRecovery;
 private int section=0;
 private void rememberListPosition(){if(list!=null&&!shown.isEmpty())listPositions.put(listPositionKey,list.onSaveInstanceState());}
 private String query="",rootError="";
 private final ExecutorService worker=Executors.newSingleThreadExecutor();
 private ControlEngine engine;
 private List<AppEntry> all=new ArrayList<>(),shown=new ArrayList<>();
 private LinearLayout root,page,content;
 private TextView title,subtitle,summary,rootTitle,rootMessage,last;
 private EditText search;
 private Button refresh,settingsBack;
 private String shellStyle="";
 private boolean advancedExpanded;
 private ListView list;
 private AppAdapter adapter;
 private final List<Button> navigation=new ArrayList<>();
 private static final int[] PRESETS={0xff64c895,0xff0070cc,0xffff8000,0xfff2c94c,0xffa875f5,0xff00bcd4};
 private static final String[] PRESET_NAMES={"Raven Backup","Raven Gamepad","Raven System Control","Raven Boot Animation","Raven Stick Control","Future Raven app"};
 @Override public void onCreate(Bundle state){loadAppearance();super.onCreate(state);engine=new ControlEngine(this);showSystem=getSharedPreferences("display",0).getBoolean("showSystem",false);if(state!=null){advancedExpanded=state.getBoolean("advancedExpanded",false);pendingRecovery=state.getString("pendingRecovery");Bundle positions=state.getBundle("listPositions");if(positions!=null)for(String key:positions.keySet())listPositions.put(key,positions.getParcelable(key));section=state.getInt("section",0);settings=state.getBoolean("settings",false);query=state.getString("query","");}build();}
 @Override protected void onResume(){super.onResume();reload();}
 @Override protected void onPostResume(){
  super.onPostResume();
  // A recreated activity can reuse its old window after onCreate.
  getWindow().setDecorFitsSystemWindows(false);
  getWindow().getDecorView().setSystemUiVisibility(View.SYSTEM_UI_FLAG_LAYOUT_STABLE|View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN|View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION|(lightTheme?View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR|View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR:0));
  root.requestApplyInsets();
 }
 @Override protected void onDestroy(){disposed=true;worker.shutdown();super.onDestroy();}
 @Override protected void onSaveInstanceState(Bundle state){rememberListPosition();super.onSaveInstanceState(state);Bundle positions=new Bundle();for(Map.Entry<String,android.os.Parcelable> entry:listPositions.entrySet())positions.putParcelable(entry.getKey(),entry.getValue());state.putBundle("listPositions",positions);state.putString("pendingRecovery",pendingRecovery);state.putInt("section",section);state.putBoolean("settings",settings);state.putBoolean("advancedExpanded",advancedExpanded);state.putString("query",query);}
 @Override public void onConfigurationChanged(Configuration config){super.onConfigurationChanged(config);if(busy)pendingLayout=true;else{loadAppearance();build();}}
 @Override public void onBackPressed(){if(settings&&!busy){settings=false;build();}else super.onBackPressed();}
 private void loadAppearance(){android.content.SharedPreferences p=getSharedPreferences("appearance",0);String mode=p.getString("mode","dark");lightTheme=mode.equals("light")||mode.equals("system")&&(getResources().getConfiguration().uiMode&Configuration.UI_MODE_NIGHT_MASK)!=Configuration.UI_MODE_NIGHT_YES;setTheme(getResources().getIdentifier(lightTheme?"RavenThemeLight":"RavenTheme","style",getPackageName()));BG=Color.parseColor(lightTheme?"#F5F5F8":"#131519");SURFACE=Color.parseColor(lightTheme?"#E9EAF0":"#1F2228");CARD=SURFACE;NEUTRAL=Color.parseColor(lightTheme?"#FFFFFF":"#272B32");TEXT=Color.parseColor(lightTheme?"#20232B":"#F1F2F6");MUTED=Color.parseColor(lightTheme?"#586171":"#A9B0BC");ACCENT=p.getInt("accent",AppearanceColors.DEFAULT_ACCENT)|0xff000000;ACCENT_TEXT=AppearanceColors.readable(ACCENT,CARD);INK=AppearanceColors.ink(ACCENT);}
 private int dp(float n){return Math.round(n*getResources().getDisplayMetrics().density);}
 private LinearLayout column(){LinearLayout l=new LinearLayout(this);l.setOrientation(1);return l;}
 private LinearLayout row(){LinearLayout l=new LinearLayout(this);l.setGravity(Gravity.CENTER_VERTICAL);return l;}
 private GradientDrawable shape(int color,int radius){GradientDrawable d=new GradientDrawable();d.setColor(color);d.setCornerRadius(dp(radius));return d;}
 private TextView text(String value,int size,int color){TextView t=new TextView(this);t.setText(value);t.setTextSize(size);t.setTextColor(color);return t;}
 private void add(LinearLayout parent,View child,int width,int height){parent.addView(child,new LinearLayout.LayoutParams(width<0?width:dp(width),height<0?height:dp(height)));}
 private void gap(LinearLayout parent,int h){add(parent,new View(this),1,h);}
 private Button button(String label,Runnable action){Button b=new Button(this);b.setText(label);b.setTextSize(14);b.setAllCaps(false);b.setTextColor(TEXT);b.setMinWidth(0);b.setMinimumWidth(0);b.setMinHeight(0);b.setMinimumHeight(0);b.setPadding(dp(16),dp(9),dp(16),dp(9));b.setBackground(shape(NEUTRAL,24));b.setStateListAnimator(null);b.setElevation(0);b.setOnClickListener(v->{if(!busy)action.run();});return b;}
 private ImageView appIcon(){ImageView image=new ImageView(this);image.setImageResource(getResources().getIdentifier("raven_foreground","drawable",getPackageName()));image.setContentDescription("Raven App Control icon");return image;}
 private LinearLayout card(){LinearLayout c=column();c.setPadding(dp(18),dp(14),dp(18),dp(14));c.setBackground(shape(CARD,18));c.setTag("settings-card");return c;}
 private AlertDialog.Builder dialog(){return new AlertDialog.Builder(this,getResources().getIdentifier(lightTheme?"RavenDialogLight":"RavenDialog","style",getPackageName())){@Override public AlertDialog create(){AlertDialog d=super.create();d.setOnShowListener(x->{GradientDrawable bg=shape(CARD,22);bg.setStroke(dp(1),ACCENT);d.getWindow().setBackgroundDrawable(bg);d.setCanceledOnTouchOutside(true);for(int id:new int[]{-1,-2,-3}){Button b=d.getButton(id);if(b!=null)b.setTextColor(ACCENT_TEXT);}tint(d.getWindow().getDecorView());});return d;}};}
 private void tint(View v){ColorStateList color=ColorStateList.valueOf(ACCENT_TEXT);if(v instanceof CompoundButton)((CompoundButton)v).setButtonTintList(color);if(v instanceof CheckedTextView)((CheckedTextView)v).setCheckMarkTintList(color);if(v instanceof SeekBar){((SeekBar)v).setProgressTintList(color);((SeekBar)v).setThumbTintList(color);}if(v instanceof EditText){((EditText)v).setHighlightColor((ACCENT&0xffffff)|0x55000000);}if(v instanceof ViewGroup){ViewGroup g=(ViewGroup)v;for(int i=0;i<g.getChildCount();i++)tint(g.getChildAt(i));}}
 private Button overflow(){Button b=new Button(this){final Paint p=new Paint(Paint.ANTI_ALIAS_FLAG);@Override protected void onDraw(Canvas c){super.onDraw(c);p.setColor(TEXT);float x=getWidth()/2f,y=getHeight()/2f;for(int n=-1;n<=1;n++)c.drawCircle(x,y+n*dp(5),dp(1.5f),p);}};b.setText("");b.setPadding(0,0,0,0);b.setMinWidth(0);b.setMinimumWidth(0);b.setBackground(shape(CARD,24));b.setBackgroundTintList(null);b.setContentDescription("More options");b.setOnClickListener(v->menu(b));return b;}
 private void build(){
  rememberListPosition();
  String style=getResources().getConfiguration().orientation+"|"+lightTheme+"|"+ACCENT;
  if(root!=null&&shellStyle.equals(style)){renderPage();return;}
  shellStyle=style;
  restoreListPosition=true;
  pendingLayout=false;navigation.clear();search=null;summary=null;adapter=null;list=null;landscape=getResources().getConfiguration().orientation==Configuration.ORIENTATION_LANDSCAPE;
  getWindow().setStatusBarColor(Color.TRANSPARENT);getWindow().setNavigationBarColor(Color.TRANSPARENT);getWindow().setNavigationBarContrastEnforced(false);getWindow().getDecorView().setSystemUiVisibility(View.SYSTEM_UI_FLAG_LAYOUT_STABLE|View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN|View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION|(lightTheme?View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR|View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR:0));getWindow().setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE);getWindow().setDecorFitsSystemWindows(false);
  root=new LinearLayout(this);root.setOrientation(LinearLayout.HORIZONTAL);root.setBackgroundColor(BG);setContentView(root);
  LinearLayout nav=column();nav.setTag("app-navigation");nav.setPadding(dp(12),dp(16),dp(12),dp(12));nav.setBackgroundColor(SURFACE);
  float fontScale=getResources().getConfiguration().fontScale;
  int titleWidth=Math.max(96,(int)Math.ceil((83.31f*fontScale+8f)/8f)*8);
  final int sidebarWidth=72+titleWidth;
  LinearLayout brand=row();brand.setMinimumHeight(dp(72*fontScale));
  add(brand,appIcon(),40,40);
  TextView brandName=text("Raven\nApp\nControl",18,TEXT);
  brandName.setTypeface(Typeface.create("sans-serif",Typeface.BOLD));
  brandName.setMaxLines(3);brandName.setGravity(Gravity.START|Gravity.CENTER_VERTICAL);
  brandName.setIncludeFontPadding(false);
  brandName.setLineHeight(Math.round(android.util.TypedValue.applyDimension(android.util.TypedValue.COMPLEX_UNIT_SP,24,getResources().getDisplayMetrics())));
  LinearLayout.LayoutParams titleParams=new LinearLayout.LayoutParams(dp(titleWidth),-2);titleParams.setMarginStart(dp(8));
  brand.addView(brandName,titleParams);
  add(nav,brand,-1,-2);gap(nav,24);
  add(root,nav,sidebarWidth,-1);
  page=column();page.setPadding(dp(22),dp(16),dp(22),dp(12));
  root.addView(page,new LinearLayout.LayoutParams(0,-1,1));
  LinearLayout header=row();
  LinearLayout names=column();title=text(settings?"Settings":section==0?"Enabled apps":"Disabled apps",25,TEXT);title.setTypeface(null,Typeface.BOLD);subtitle=text(settings?"Appearance and app safeguards":section==0?"Choose which apps can run":"Turn apps back on whenever you need them",12,MUTED);add(names,title,-1,-2);add(names,subtitle,-1,-2);header.addView(names,new LinearLayout.LayoutParams(0,-2,1));
  settingsBack=button("Back",()->{settings=false;build();});settingsBack.setVisibility(settings?View.VISIBLE:View.GONE);add(header,settingsBack,-2,40);refresh=button("Refresh",()->reload(true));refresh.setEnabled(!busy);refresh.setVisibility(settings?View.GONE:View.VISIBLE);add(header,refresh,-2,40);LinearLayout.LayoutParams mp=new LinearLayout.LayoutParams(dp(48),dp(44));mp.setMarginStart(dp(8));header.addView(overflow(),mp);add(page,header,-1,-2);gap(page,12);
  content=column();page.addView(content,new LinearLayout.LayoutParams(-1,0,1));if(settings)settingsContent();else appList();
  LinearLayout status=landscape?row():column();status.setPadding(0,dp(8),0,0);rootTitle=text("",12,MUTED);rootTitle.setTypeface(null,Typeface.BOLD);add(status,rootTitle,-2,-2);rootMessage=text("",12,MUTED);rootMessage.setMaxLines(1);rootMessage.setEllipsize(TextUtils.TruncateAt.END);if(landscape){rootMessage.setPadding(dp(10),0,0,0);status.addView(rootMessage,new LinearLayout.LayoutParams(0,-2,1));}else add(status,rootMessage,-1,-2);add(page,status,-1,-2);status.setOnClickListener(v->{if(!rootError.isEmpty())dialog().setTitle("AYN root service").setMessage(rootError).setPositiveButton("Close",null).show();});
  last=text("",11,MUTED);last.setMaxLines(1);last.setEllipsize(TextUtils.TruncateAt.END);last.setPadding(0,dp(3),0,0);add(page,last,-1,-2);
  String[] labels={"Enabled","Disabled"};for(int i=0;i<2;i++){final int index=i;Button b=button(labels[i],()->{rememberListPosition();settings=false;section=index;build();});b.setContentDescription("Show "+labels[i]);b.setSelected(!settings&&section==i);b.setBackground(shape(!settings&&section==i?ACCENT:NEUTRAL,24));b.setTextColor(!settings&&section==i?INK:TEXT);navigation.add(b);add(nav,b,-1,48);gap(nav,8);}
  nav.addView(new View(this),new LinearLayout.LayoutParams(1,0,1));
  root.setOnApplyWindowInsetsListener((v,insets)->{
   android.graphics.Insets bars=insets.getInsets(WindowInsets.Type.systemBars()|WindowInsets.Type.displayCutout());
   android.graphics.Insets keyboard=insets.getInsets(WindowInsets.Type.ime());
   int bottom=Math.max(bars.bottom,keyboard.bottom);
   nav.setPadding(dp(12)+bars.left,dp(16)+bars.top,dp(12),dp(12)+bottom);
   LinearLayout.LayoutParams navLayout=(LinearLayout.LayoutParams)nav.getLayoutParams();
   int width=dp(sidebarWidth)+bars.left;
   if(navLayout.width!=width){navLayout.width=width;nav.setLayoutParams(navLayout);}
   page.setPadding(dp(22),dp(16)+bars.top,dp(22)+bars.right,dp(12)+bottom);
   return insets;
  });
  root.requestApplyInsets();
  root.setFocusableInTouchMode(true);root.requestFocus();applyFilter();status();
 }
 private void renderPage(){
  pendingLayout=false;
  // Keep the root, sidebar and header attached while replacing only page content.
  search=null;summary=null;adapter=null;list=null;
  restoreListPosition=true;
  content.removeAllViews();
  title.setText(settings?"Settings":section==0?"Enabled apps":"Disabled apps");
  subtitle.setText(settings?"Appearance and app safeguards":section==0?"Choose which apps can run":"Turn apps back on whenever you need them");
  settingsBack.setVisibility(settings?View.VISIBLE:View.GONE);
  refresh.setVisibility(settings?View.GONE:View.VISIBLE);
  for(int i=0;i<navigation.size();i++){
   boolean selected=!settings&&section==i;
   Button button=navigation.get(i);
   button.setSelected(selected);
   button.setBackground(shape(selected?ACCENT:NEUTRAL,24));
   button.setTextColor(selected?INK:TEXT);
  }
  if(settings)settingsContent();else appList();
  applyFilter();status();
 }
 private void appList(){search=new EditText(this);search.setSingleLine(true);search.setTextSize(14);search.setTextColor(TEXT);search.setHintTextColor(MUTED);search.setHint("Search app name or package");search.setContentDescription("Search apps or package names");search.setPadding(dp(16),dp(8),dp(16),dp(8));search.setBackground(shape(SURFACE,24));search.setInputType(android.text.InputType.TYPE_CLASS_TEXT|android.text.InputType.TYPE_TEXT_FLAG_NO_SUGGESTIONS);search.setImeOptions(android.view.inputmethod.EditorInfo.IME_ACTION_SEARCH|android.view.inputmethod.EditorInfo.IME_FLAG_NO_EXTRACT_UI);search.setText(query);search.setOnEditorActionListener((v,a,e)->{if(a==android.view.inputmethod.EditorInfo.IME_ACTION_SEARCH){((InputMethodManager)getSystemService(INPUT_METHOD_SERVICE)).hideSoftInputFromWindow(v.getWindowToken(),0);v.clearFocus();return true;}return false;});addSearchRow();search.addTextChangedListener(new TextWatcher(){public void beforeTextChanged(CharSequence s,int st,int n,int after){}public void onTextChanged(CharSequence s,int st,int before,int count){query=s.toString();applyFilter();}public void afterTextChanged(Editable e){}});gap(content,10);summary=text("Loading apps…",12,MUTED);add(content,summary,-1,-2);gap(content,8);
  FrameLayout body=new FrameLayout(this);list=new ListView(this);list.setDivider(null);list.setDividerHeight(dp(8));list.setItemsCanFocus(true);list.setCacheColorHint(Color.TRANSPARENT);list.setSelector(android.R.color.transparent);list.setClipToPadding(false);list.setPadding(0,0,0,dp(4));adapter=new AppAdapter();list.setAdapter(adapter);android.os.Parcelable savedPosition=listPositions.get(listPositionKey);if(savedPosition!=null)list.onRestoreInstanceState(savedPosition);body.addView(list,new FrameLayout.LayoutParams(-1,-1));LinearLayout empty=card();add(empty,text("No matching apps",19,TEXT),-1,-2);gap(empty,8);add(empty,text("Try another search or choose a different section.",13,MUTED),-1,-2);body.addView(empty,new FrameLayout.LayoutParams(-1,-2));list.setEmptyView(empty);content.addView(body,new LinearLayout.LayoutParams(-1,0,1));}
 private void styleSwitch(Switch toggle){
  toggle.setTrackTintList(new ColorStateList(new int[][]{new int[]{android.R.attr.state_checked},new int[]{}},new int[]{ACCENT_TEXT,MUTED}));
  toggle.setThumbTintList(new ColorStateList(new int[][]{new int[]{android.R.attr.state_checked},new int[]{}},new int[]{ACCENT,NEUTRAL}));
  toggle.setSplitTrack(true);
 }
 private void addSearchRow(){
  LinearLayout filters=row();
  filters.setGravity(Gravity.CENTER_VERTICAL);
  filters.addView(search,new LinearLayout.LayoutParams(0,dp(44),1));
  Switch systemApps=new Switch(this);
  systemApps.setText("System apps");
  systemApps.setContentDescription("Show system apps");
  systemApps.setTextSize(12);
  systemApps.setTextColor(TEXT);
  systemApps.setSwitchPadding(dp(6));
  systemApps.setMinHeight(dp(48));
  systemApps.setShowText(false);
  systemApps.setChecked(showSystem);
  styleSwitch(systemApps);
  systemApps.setOnCheckedChangeListener((button,checked)->{
   showSystem=checked;
   getSharedPreferences("display",0).edit().putBoolean("showSystem",checked).apply();
   applyFilter();
  });
  LinearLayout.LayoutParams toggleLayout=new LinearLayout.LayoutParams(-2,-2);
  toggleLayout.setMarginStart(dp(10));
  filters.addView(systemApps,toggleLayout);
  add(content,filters,-1,-2);
 }
 private void applyFilter(){String nextKey=section+"|"+showSystem+"|"+query;boolean changed=!nextKey.equals(listPositionKey);if(changed){rememberListPosition();restoreListPosition=true;}listPositionKey=nextKey;String needle=query.trim().toLowerCase(Locale.ROOT);shown=new ArrayList<>();int disabled=0;for(AppEntry a:all){if(!showSystem&&a.system)continue;if(!a.enabled)disabled++;if((section==0?a.enabled:!a.enabled)&&(a.label.toLowerCase(Locale.ROOT).contains(needle)||a.packageName.toLowerCase(Locale.ROOT).contains(needle)))shown.add(a);}if(summary!=null)summary.setText(shown.size()+" shown · "+disabled+" disabled · "+(showSystem?"System apps shown":"System apps hidden")+(busy?" · Working…":""));if(adapter!=null){adapter.notifyDataSetChanged();if(restoreListPosition&&list!=null&&!shown.isEmpty()){restoreListPosition=false;android.os.Parcelable position=listPositions.get(listPositionKey);if(position!=null)list.onRestoreInstanceState(position);else list.setSelection(0);}}}
 private void status(){if(rootTitle==null)return;rootTitle.setText(busy?"Checking AYN root service…":rootReady?"AYN root connected":"App control unavailable");rootTitle.setTextColor(rootReady?MUTED:ACCENT_TEXT);rootMessage.setText(rootError);rootMessage.setVisibility(rootError.isEmpty()?View.GONE:View.VISIBLE);last.setText(engine.lastChange());last.setVisibility(last.length()==0?View.GONE:View.VISIBLE);}
 private void reload(){reload(false);}
 private void reload(boolean showResult){if(busy||disposed)return;busy=true;refresh.setEnabled(false);applyFilter();status();worker.execute(()->{String failure="";List<AppEntry> apps=null;try{AynRoot.requireRoot();}catch(Exception e){failure=message(e);}try{apps=engine.list();}catch(Exception e){failure="Could not read apps: "+message(e);}final String error=failure;final List<AppEntry> result=apps;runOnUiThread(()->{if(disposed)return;busy=false;rootReady=error.isEmpty();rootError=error;if(result!=null)all=result;refresh.setEnabled(true);applyFilter();status();if(pendingLayout){loadAppearance();build();}if(showResult)dialog().setTitle(error.isEmpty()?"Apps refreshed":"Could not refresh apps").setMessage(error.isEmpty()?"App list updated.":error).setPositiveButton("Close",null).show();});});}
 private static String message(Throwable e){while(e.getCause()!=null)e=e.getCause();return e.getMessage()==null?e.getClass().getSimpleName():e.getMessage();}
 private void request(AppEntry entry){if(busy||!rootReady)return;if(entry.enabled&&entry.protection!=null){dialog().setTitle("Protected app").setMessage(entry.protection).setPositiveButton("Close",null).show();return;}if(entry.enabled&&entry.system)dialog().setTitle("Disable "+entry.label+"?").setMessage("This is a system app. Related features may stop working. Its data is kept, and it can be restored from Disabled.").setNegativeButton("Cancel",null).setPositiveButton("Disable",(d,w)->change(entry,false)).show();else change(entry,!entry.enabled);}
 private void change(AppEntry entry,boolean enable){busy=true;refresh.setEnabled(false);applyFilter();rootMessage.setText((enable?"Enabling ":"Disabling ")+entry.label+"…");worker.execute(()->{String result;boolean ok;try{result=engine.setEnabled(entry.packageName,enable);ok=true;}catch(Exception e){result=message(e);ok=false;}List<AppEntry> updated=null;try{updated=engine.list();}catch(Exception ignored){}final List<AppEntry> apps=updated;final String report=result;final boolean passed=ok;runOnUiThread(()->{if(disposed)return;busy=false;if(apps!=null)all=apps;else{rootReady=false;rootError="Refresh to verify current app states.";}refresh.setEnabled(true);applyFilter();status();if(pendingLayout){loadAppearance();build();}if(passed)dialog().setTitle(enable?"Enabled":"Disabled").setMessage(entry.label).setPositiveButton("Close",null).show();else dialog().setTitle("Could not confirm the change").setMessage(report).setPositiveButton("Close",null).show();});});}
 private void details(AppEntry e){dialog().setTitle(e.label).setMessage(e.packageName+"\n\n"+(e.enabled?"Enabled":"Disabled")+(e.system?" · System app":" · Installed app")+(e.protection==null?"":"\n\nProtected: "+e.protection)).setNegativeButton("Close",null).setPositiveButton("App info",(d,w)->startActivity(new Intent(android.provider.Settings.ACTION_APPLICATION_DETAILS_SETTINGS,android.net.Uri.parse("package:"+e.packageName)))).show();}
 private void menu(View anchor){
  if(busy)return;
  LinearLayout rows=column();rows.setPadding(dp(8),dp(8),dp(8),dp(8));
  GradientDrawable frame=shape(SURFACE,22);frame.setStroke(dp(1),ACCENT);
  PopupWindow popup=new PopupWindow(rows,dp(220),WindowManager.LayoutParams.WRAP_CONTENT,true);
  popup.setBackgroundDrawable(frame);popup.setOutsideTouchable(true);popup.setElevation(dp(8));
  String[] labels={"Settings","About","Report an issue"};
  for(int i=0;i<labels.length;i++){
   final int action=i;
   TextView item=text(labels[i],14,TEXT);
   item.setGravity(Gravity.CENTER_VERTICAL);item.setPadding(dp(16),0,dp(16),0);
   item.setFocusable(true);
   item.setOnClickListener(v->{
    popup.dismiss();
    if(action==0){settings=true;build();}
    else if(action==1)about();
    else reportIssue();
   });
   add(rows,item,-1,48);
  }
  popup.showAsDropDown(anchor,0,dp(4),Gravity.END);
 }
 private void settingsContent(){
  ScrollView scroll=new ScrollView(this);LinearLayout items=column();
  scroll.addView(items);add(content,scroll,-1,-1);
  LinearLayout appearance=card();
  add(appearance,text("Theme",18,TEXT),-1,-2);gap(appearance,12);
  android.content.SharedPreferences preferences=getSharedPreferences("appearance",0);
  boolean followSystem=preferences.getString("mode","dark").equals("system");
  LinearLayout controls=row();
  Switch darkMode=new Switch(this);
  darkMode.setText("Dark mode");darkMode.setTextSize(14);darkMode.setTextColor(TEXT);
  darkMode.setChecked(!lightTheme);darkMode.setEnabled(!followSystem);
  darkMode.setAlpha(followSystem?.45f:1f);darkMode.setMinHeight(dp(44));
  darkMode.setContentDescription("Dark mode");styleSwitch(darkMode);
  controls.addView(darkMode,new LinearLayout.LayoutParams(0,dp(44),1));
  Button color=button("Accent color",this::chooseAccent);
  color.setContentDescription("Accent color");color.setBackground(shape(ACCENT,24));color.setTextColor(INK);
  LinearLayout.LayoutParams colorLayout=new LinearLayout.LayoutParams(0,dp(44),1);
  colorLayout.setMarginStart(dp(10));controls.addView(color,colorLayout);
  add(appearance,controls,-1,44);gap(appearance,8);
  CheckBox follow=new CheckBox(this);
  follow.setText("Follow system");follow.setTextSize(14);follow.setTextColor(TEXT);
  follow.setButtonTintList(ColorStateList.valueOf(ACCENT_TEXT));follow.setChecked(followSystem);
  add(appearance,follow,-1,44);
  darkMode.setOnCheckedChangeListener((button,checked)->{
   preferences.edit().putString("mode",checked?"dark":"light").apply();
   loadAppearance();build();
  });
  follow.setOnCheckedChangeListener((button,checked)->{
   preferences.edit().putString("mode",checked?"system":darkMode.isChecked()?"dark":"light").apply();
   loadAppearance();build();
  });
  add(items,appearance,-1,-2);gap(items,12);
  LinearLayout safety=card();
  add(safety,text("App safeguards",18,TEXT),-1,-2);gap(safety,8);
  add(safety,text("Always on",13,ACCENT_TEXT),-1,-2);gap(safety,8);
  add(safety,text("Essential Android components, launchers, enabled keyboards and active services are protected. Other system apps require confirmation.",13,MUTED),-1,-2);
  add(items,safety,-1,-2);gap(items,12);
  LinearLayout advanced=card();
  LinearLayout heading=row();
  TextView label=text("Advanced",18,TEXT);
  heading.addView(label,new LinearLayout.LayoutParams(0,dp(48),1));
  TextView chevron=text(advancedExpanded?"⌃":"⌄",22,TEXT);
  chevron.setGravity(Gravity.CENTER);
  add(heading,chevron,44,48);
  heading.setContentDescription("Advanced, "+(advancedExpanded?"expanded":"collapsed"));
  heading.setFocusable(true);
  add(advanced,heading,-1,48);
  LinearLayout actions=column();
  actions.setVisibility(advancedExpanded?View.VISIBLE:View.GONE);
  heading.setOnClickListener(v->{
   advancedExpanded=!advancedExpanded;
   actions.setVisibility(advancedExpanded?View.VISIBLE:View.GONE);
   chevron.setText(advancedExpanded?"⌃":"⌄");
   heading.setContentDescription("Advanced, "+(advancedExpanded?"expanded":"collapsed"));
  });
  gap(actions,8);
  LinearLayout advancedControls=row();
  LinearLayout recovery=column(),export=column();
  LinearLayout.LayoutParams left=new LinearLayout.LayoutParams(0,-2,1);left.setMarginEnd(dp(5));
  LinearLayout.LayoutParams right=new LinearLayout.LayoutParams(0,-2,1);right.setMarginStart(dp(5));
  advancedControls.addView(recovery,left);advancedControls.addView(export,right);
  Button recoveryButton=button("Recovery help",this::recoveryHelp);
  recoveryButton.setBackground(shape(NEUTRAL,24));
  add(recovery,recoveryButton,-1,44);gap(recovery,8);
  add(recovery,text("Restore apps and review safe removal.",12,MUTED),-1,-2);
  Button exportButton=button("Export recovery list",this::exportRecovery);
  exportButton.setBackground(shape(NEUTRAL,24));
  add(export,exportButton,-1,44);gap(export,8);
  add(export,text("Save disabled apps and computer re-enable commands.",12,MUTED),-1,-2);
  add(actions,advancedControls,-1,-2);
  add(advanced,actions,-1,-2);
  add(items,advanced,-1,-2);
 }
 private void recoveryHelp(){
  dialog().setTitle("Recovery and removal").setMessage("Re-enable controlled apps before uninstalling Raven. Uninstalling Raven does not restore Android's app settings.\n\nUse Disabled to restore an app. For system apps, turn on System apps beside Search. Android's App info page may also offer Enable. Keep Settings, a launcher and a keyboard available.\n\nProtection reduces risk but cannot prove every firmware dependency. No changes are applied automatically at startup.").setPositiveButton("Close",null).show();
 }
 private Button swatch(int color,String name,Runnable action){Button b=new Button(this){final Paint p=new Paint(Paint.ANTI_ALIAS_FLAG);@Override protected void onDraw(Canvas canvas){super.onDraw(canvas);float r=Math.min(dp(16),Math.min(getWidth(),getHeight())/2f-dp(4));p.setStyle(Paint.Style.FILL);p.setColor(color);canvas.drawCircle(getWidth()/2f,getHeight()/2f,r,p);p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(dp(1));p.setColor(MUTED);canvas.drawCircle(getWidth()/2f,getHeight()/2f,r,p);}};b.setText("");b.setPadding(0,0,0,0);b.setMinWidth(0);b.setMinimumWidth(0);b.setMinHeight(0);b.setMinimumHeight(0);b.setBackgroundColor(Color.TRANSPARENT);b.setStateListAnimator(null);b.setElevation(0);b.setContentDescription("Use "+name+" "+String.format(Locale.ROOT,"#%06X",color&0xffffff));b.setOnClickListener(v->action.run());return b;}
 private void chooseAccent(){
  LinearLayout layout=column();layout.setPadding(dp(24),dp(8),dp(24),dp(8));
  boolean numericFits=getResources().getConfiguration().screenWidthDp>=440;
  LinearLayout controls=numericFits?row():column();
  ColorWheelView wheel=new ColorWheelView(this,ACCENT,TEXT);
  add(controls,wheel,176,176);
  LinearLayout fields=column();fields.setPadding(numericFits?dp(20):0,0,0,0);
  controls.addView(fields,numericFits?new LinearLayout.LayoutParams(0,-2,1):new LinearLayout.LayoutParams(-1,-2));
  TextView preview=text("Accent preview",16,INK);preview.setGravity(Gravity.CENTER);
  preview.setBackground(shape(ACCENT,16));add(fields,preview,-1,40);
  EditText hex=new EditText(this);hex.setSingleLine(true);hex.setTextColor(TEXT);
  hex.setTextSize(14);hex.setHint("#RRGGBB");hex.setHintTextColor(MUTED);
  hex.setInputType(android.text.InputType.TYPE_CLASS_TEXT|android.text.InputType.TYPE_TEXT_FLAG_NO_SUGGESTIONS);
  hex.setContentDescription("Accent hex color");hex.setFilters(new InputFilter[]{new InputFilter.LengthFilter(7)});
  add(fields,hex,-1,44);
  SeekBar[] sliders=new SeekBar[3];EditText[] numbers=new EditText[3];
  String[] channels={"Red","Green","Blue"};final boolean[] updating={false};
  for(int i=0;i<3;i++){
   LinearLayout channel=row();add(channel,text(channels[i],12,TEXT),44,44);
   sliders[i]=new SeekBar(this);sliders[i].setMax(255);sliders[i].setContentDescription(channels[i]+" channel");
   channel.addView(sliders[i],new LinearLayout.LayoutParams(0,dp(44),1));
   if(numericFits){
    EditText number=new EditText(this);number.setTextSize(13);number.setTextColor(TEXT);
    number.setSingleLine(true);number.setSelectAllOnFocus(true);
    number.setInputType(android.text.InputType.TYPE_CLASS_NUMBER);
    number.setFilters(new InputFilter[]{new InputFilter.LengthFilter(3)});
    number.setContentDescription(channels[i]+" value");numbers[i]=number;
    add(channel,number,44,44);
   }
   add(fields,channel,-1,44);
  }
  add(layout,controls,-1,-2);gap(layout,8);
  add(layout,text("Other Raven apps",12,MUTED),-1,-2);
  LinearLayout dots=row();
  for(int i=0;i<PRESETS.length;i++){
   final int color=PRESETS[i];
   dots.addView(swatch(color,PRESET_NAMES[i],()->wheel.setColor(color)),new LinearLayout.LayoutParams(0,dp(42),1));
  }
  add(layout,dots,-1,42);gap(layout,8);
  wheel.changed=color->{
   updating[0]=true;
   hex.setText(String.format(Locale.ROOT,"#%06X",color&0xffffff));if(hex.hasFocus())hex.setSelection(hex.length());hex.setError(null);
   int[] values={Color.red(color),Color.green(color),Color.blue(color)};
   for(int i=0;i<3;i++){
    sliders[i].setProgress(values[i]);
    if(numbers[i]!=null){numbers[i].setText(String.valueOf(values[i]));if(numbers[i].hasFocus())numbers[i].setSelection(numbers[i].length());numbers[i].setError(null);}
   }
   preview.setBackground(shape(color,16));preview.setTextColor(AppearanceColors.ink(color));
   updating[0]=false;
  };
  hex.addTextChangedListener(new TextWatcher(){
   public void beforeTextChanged(CharSequence value,int start,int count,int after){}
   public void onTextChanged(CharSequence value,int start,int before,int count){
    if(!updating[0]&&value.toString().matches("#[A-Fa-f0-9]{6}"))wheel.setColor(Color.parseColor(value.toString()));
   }
   public void afterTextChanged(Editable value){}
  });
  for(int i=0;i<3;i++){
   sliders[i].setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener(){
    public void onProgressChanged(SeekBar bar,int value,boolean user){
     if(user&&!updating[0])wheel.setColor(Color.rgb(sliders[0].getProgress(),sliders[1].getProgress(),sliders[2].getProgress()));
    }
    public void onStartTrackingTouch(SeekBar bar){}
    public void onStopTrackingTouch(SeekBar bar){}
   });
   if(numbers[i]!=null){
    final EditText number=numbers[i];final int channel=i;
    number.addTextChangedListener(new TextWatcher(){
     public void beforeTextChanged(CharSequence value,int start,int count,int after){}
     public void onTextChanged(CharSequence value,int start,int before,int count){
      if(updating[0]||value.length()==0)return;
      int parsed=Integer.parseInt(value.toString());
      if(parsed>255){number.setError("Use 0–255");return;}
      int[] rgb={sliders[0].getProgress(),sliders[1].getProgress(),sliders[2].getProgress()};
      rgb[channel]=parsed;wheel.setColor(Color.rgb(rgb[0],rgb[1],rgb[2]));
     }
     public void afterTextChanged(Editable value){}
    });
   }
  }
  wheel.setColor(ACCENT);
  LinearLayout actions=row();
  Button cancel=button("Cancel",()->{}),defaults=button("Default",()->wheel.setColor(AppearanceColors.DEFAULT_ACCENT)),apply=button("Apply",()->{});
  for(Button action:new Button[]{cancel,defaults,apply}){action.setBackgroundColor(Color.TRANSPARENT);action.setTextColor(TEXT);}apply.setTextColor(ACCENT_TEXT);
  add(actions,cancel,-2,44);actions.addView(new View(this),new LinearLayout.LayoutParams(0,1,1));
  add(actions,defaults,-2,44);add(actions,apply,-2,44);add(layout,actions,-1,44);
  ScrollView scroll=new ScrollView(this);scroll.addView(layout);
  AlertDialog popup=dialog().setTitle("Accent color").setView(scroll).create();
  cancel.setOnClickListener(v->popup.dismiss());
  apply.setOnClickListener(v->{
   if(!hex.getText().toString().matches("#[A-Fa-f0-9]{6}")){hex.setError("Use #RRGGBB");return;}
   for(EditText number:numbers)if(number!=null&&(number.length()==0||Integer.parseInt(number.getText().toString())>255)){
    number.setError("Use 0–255");return;
   }
   getSharedPreferences("appearance",0).edit().putInt("accent",wheel.color()).apply();
   popup.dismiss();loadAppearance();build();
  });
  layout.setFocusableInTouchMode(true);layout.requestFocus();
  popup.show();
  popup.getWindow().setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_STATE_ALWAYS_HIDDEN|WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE);
  popup.getWindow().setLayout(Math.min(getResources().getDisplayMetrics().widthPixels-dp(40),dp(600)),WindowManager.LayoutParams.WRAP_CONTENT);
 }
 private String version(){try{return getPackageManager().getPackageInfo(getPackageName(),0).versionName;}catch(Exception ignored){return "Unknown";}}
 private void exportRecovery(){
  try{
   pendingRecovery=engine.recoveryList();
   Intent intent=new Intent(Intent.ACTION_CREATE_DOCUMENT).addCategory(Intent.CATEGORY_OPENABLE).setType("text/plain").putExtra(Intent.EXTRA_TITLE,"Raven-App-Control-recovery.txt");
   startActivityForResult(intent,EXPORT_RECOVERY);
  }catch(Exception error){pendingRecovery=null;dialog().setTitle("Could not export recovery list").setMessage(message(error)).setPositiveButton("Close",null).show();}
 }
 @Override protected void onActivityResult(int request,int result,Intent data){
  super.onActivityResult(request,result,data);
  if(request!=EXPORT_RECOVERY)return;
  String contents=pendingRecovery;pendingRecovery=null;
  if(result!=RESULT_OK||data==null||data.getData()==null||contents==null)return;
  try(java.io.OutputStream out=getContentResolver().openOutputStream(data.getData(),"wt")){
   if(out==null)throw new java.io.IOException("The selected document could not be opened.");
   out.write(contents.getBytes(java.nio.charset.StandardCharsets.UTF_8));
   dialog().setTitle("Recovery list saved").setMessage("The file contains re-enable commands for the apps that were disabled when you exported it.").setPositiveButton("Close",null).show();
  }catch(Exception error){dialog().setTitle("Could not save recovery list").setMessage(message(error)).setPositiveButton("Close",null).show();}
 }
 private void reportIssue(){
  String issueUrl="https://github.com/Rsotbiemrptson/Raven-App-Control/issues/new";
  String body="### Test environment\nRaven App Control version: "+version()
    +"\nDevice model: \nAndroid and firmware version: \n"
    +"\n### Steps to reproduce\n\n### Expected result\n\n### Actual result or error message\n";
  Uri issue=Uri.parse(issueUrl).buildUpon().appendQueryParameter("body",body).build();
  try{startActivity(new Intent(Intent.ACTION_VIEW,issue));}
  catch(ActivityNotFoundException unavailable){
   dialog().setTitle("Open GitHub Issues")
     .setMessage("Open this address in a browser to report an issue:\n\n"+issueUrl)
     .setPositiveButton("Close",null).show();
  }
 }
 private void about(){
  LinearLayout body=column();
  body.setTag("about-content");
  body.setPadding(dp(24),dp(8),dp(24),dp(4));
  ImageView icon=appIcon();
  LinearLayout.LayoutParams iconLayout=new LinearLayout.LayoutParams(dp(72),dp(72));
  iconLayout.gravity=Gravity.CENTER_HORIZONTAL;
  body.addView(icon,iconLayout);
  gap(body,8);
  TextView name=text("Raven App Control",22,TEXT);
  name.setTypeface(null,Typeface.BOLD);
  name.setGravity(Gravity.CENTER);
  add(body,name,-1,-2);
  TextView release=text("Version "+version(),13,ACCENT_TEXT);
  release.setGravity(Gravity.CENTER);
  add(body,release,-1,-2);
  gap(body,8);
  add(body,text("Your apps. Your control.",16,ACCENT_TEXT),-1,-2);
  gap(body,8);
  add(body,text("Disable apps with AYN factory root and restore them with their data intact.",14,TEXT),-1,-2);
  gap(body,8);
  add(body,text("Build date: "+BuildInfo.BUILD_DATE+"\nCreator: Rsotbiemrptson",13,MUTED),-1,-2);
  gap(body,8);
  add(body,text("Open source · GNU GPL v3 only",13,MUTED),-1,-2);
  TextView license=text("License",14,ACCENT_TEXT);
  license.setMinHeight(dp(44));
  license.setGravity(Gravity.CENTER_VERTICAL|Gravity.START);
  license.setPaintFlags(license.getPaintFlags()|Paint.UNDERLINE_TEXT_FLAG);
  license.setFocusable(true);
  license.setOnClickListener(v->license());
  add(body,license,-2,-2);
  AlertDialog popup=dialog().setTitle("About").setView(body).setPositiveButton("Close",null).show();
  int width=Math.min(getResources().getDisplayMetrics().widthPixels-dp(40),dp(480));
  popup.getWindow().setLayout(width,WindowManager.LayoutParams.WRAP_CONTENT);
 }
 private void license(){try(java.io.InputStream in=getResources().openRawResource(getResources().getIdentifier("gpl","raw",getPackageName()))){java.io.ByteArrayOutputStream out=new java.io.ByteArrayOutputStream();byte[] bytes=new byte[4096];int n;while((n=in.read(bytes))!=-1)out.write(bytes,0,n);AlertDialog popup=dialog().setTitle("GNU GPL v3 only").setMessage(new String(out.toByteArray(),java.nio.charset.StandardCharsets.UTF_8)).setPositiveButton("Close",null).show();popup.getWindow().setLayout(Math.min(getResources().getDisplayMetrics().widthPixels-dp(40),dp(480)),WindowManager.LayoutParams.WRAP_CONTENT);}catch(Exception e){dialog().setTitle("License").setMessage("License text could not be opened.").setPositiveButton("Close",null).show();}}
 private final class AppAdapter extends BaseAdapter{public int getCount(){return shown.size();}public Object getItem(int n){return shown.get(n);}public long getItemId(int n){return n;}public View getView(int position,View old,ViewGroup parent){AppEntry e=shown.get(position);LinearLayout card=column();card.setTag("app-card");card.setBackground(shape(CARD,18));card.setPadding(dp(landscape?16:18),dp(landscape?10:14),dp(landscape?16:18),dp(landscape?10:14));LinearLayout line=row();ImageView icon=new ImageView(MainActivity.this);icon.setImageDrawable(e.info.loadIcon(getPackageManager()));icon.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);icon.setOnClickListener(v->details(e));add(line,icon,40,40);LinearLayout labels=column();labels.setPadding(dp(14),0,dp(8),0);TextView name=text(e.label,16,TEXT);name.setTypeface(null,Typeface.BOLD);name.setMaxLines(1);name.setEllipsize(TextUtils.TruncateAt.END);add(labels,name,-1,-2);TextView pkg=text(e.packageName,11,MUTED);pkg.setMaxLines(1);pkg.setEllipsize(TextUtils.TruncateAt.END);add(labels,pkg,-1,-2);line.addView(labels,new LinearLayout.LayoutParams(0,-2,1));String state=e.enabled?"Enabled":"Disabled";if(e.protection!=null)state+=" · Protected";if(landscape){LinearLayout meta=column();add(meta,text(e.system?"System app":"User app",11,MUTED),-1,-2);TextView value=text(state,11,e.protection==null?ACCENT_TEXT:MUTED);value.setMaxLines(1);value.setEllipsize(TextUtils.TruncateAt.END);add(meta,value,-1,-2);add(line,meta,166,-2);}labels.setOnClickListener(v->details(e));labels.setFocusable(true);labels.setContentDescription(e.label+", "+state+". App details");Switch toggle=new Switch(MainActivity.this);toggle.setChecked(!e.enabled);toggle.setShowText(false);toggle.setMinWidth(dp(48));toggle.setMinimumHeight(dp(48));styleSwitch(toggle);toggle.setEnabled(!busy&&rootReady&&(!e.enabled||e.protection==null));toggle.setAlpha(toggle.isEnabled()?1f:.42f);toggle.setContentDescription("Disable "+e.label+" — "+(e.enabled?"off; app enabled":"on; app disabled")+(e.protection==null?"":". "+e.protection));toggle.setOnClickListener(v->{toggle.setChecked(!e.enabled);request(e);});add(line,toggle,48,48);add(card,line,-1,-2);if(!e.enabled){long disabledAt=engine.disabledAt(e.packageName);String date=disabledAt>0?"Disabled "+new java.text.SimpleDateFormat("MMM d, yyyy, HH:mm",Locale.getDefault()).format(new Date(disabledAt)):"Disabled · date unavailable";gap(card,4);add(card,text(date,11,MUTED),-1,-2);}if(!landscape){gap(card,8);add(card,text((e.system?"System app":"User app")+" · "+state,11,e.protection==null?ACCENT_TEXT:MUTED),-1,-2);}return card;}}
}