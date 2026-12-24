package my.kb;
import android.inputmethodservice.InputMethodService;import android.content.*;import android.graphics.*;import android.graphics.drawable.*;import android.view.*;import android.view.inputmethod.*;import android.widget.*;import android.os.*;import java.util.*;import java.net.*;import java.io.*;import org.json.*;

public class Kb extends InputMethodService{
 static final int[] COLORS={0xffc29df0,0xffee99c4,0xffee9e9e,0xffeec4a0,0xffa0f0b0,0xffa0f0ee,0xffa0c4ee,0xffcccccc};
 static final String[] LANGS={"en","es","de","th"},NAMES={"English","Español","Deutsch","ไทย"};
 static final String WORDS="привет приветствую приветик пока спасибо пожалуйста хорошо плохо как дела что это когда где почему сегодня завтра вчера можно нужно буду будет есть меня тебя очень сейчас потом ладно конечно давай почему потому только если тоже уже ещё работа дом друг люблю "
  +"hello hi thanks please good bad how are you what this when where why today tomorrow yesterday can need will have me very now later okay sure because only if also already work home friend love he's haven't";
 SharedPreferences p;LinearLayout root,top,body;TextView tv;
 float sx;boolean moved;long lastSpace;String undoFrom,undoTo;ScrollView setSv;int setPos;SharedPreferences.OnSharedPreferenceChangeListener watch;boolean menu;boolean ru=true,shift=true,secret;int sym=0,panel=0,to=0,bg,key,fg,acc;boolean rev;
 StringBuilder src=new StringBuilder();ArrayList<String> clips=new ArrayList<String>();Handler h=new Handler();

 public void onCreate(){super.onCreate();p=getSharedPreferences("s",0);
  watch=new SharedPreferences.OnSharedPreferenceChangeListener(){public void onSharedPreferenceChanged(SharedPreferences x,String k){if(("color".equals(k)||"theme".equals(k))&&panel!=4)draw();}};p.registerOnSharedPreferenceChangeListener(watch);
  final ClipboardManager c=(ClipboardManager)getSystemService("clipboard");
  c.addPrimaryClipChangedListener(new ClipboardManager.OnPrimaryClipChangedListener(){public void onPrimaryClipChanged(){
   if(incog)return;try{String s=c.getPrimaryClip().getItemAt(0).coerceToText(Kb.this).toString();clips.remove(s);clips.add(0,s);if(clips.size()>10)clips.remove(10);}catch(Exception e){}}});}
 public View onCreateInputView(){root=new LinearLayout(this){public void draw(Canvas c){Path q=new Path();float r=dp(28);q.addRoundRect(new RectF(0,0,getWidth(),getHeight()+r),r,r,Path.Direction.CW);c.save();c.clipPath(q);super.draw(c);c.restore();}};root.setOrientation(1);root.setClipChildren(false);root.setOutlineProvider(new ViewOutlineProvider(){public void getOutline(View v,Outline o){int r=dp(28);o.setRoundRect(0,0,v.getWidth(),v.getHeight()+r,r);}});root.setClipToOutline(true);draw();return root;}
 public void onWindowShown(){super.onWindowShown();clearBehind();}
 void clearBehind(){Window w=getWindow().getWindow();w.setBackgroundDrawable(new ColorDrawable(0));w.getDecorView().setBackground(null);
  for(ViewParent q=root==null?null:root.getParent();q instanceof View;q=q.getParent())((View)q).setBackground(null);}
 public boolean onEvaluateFullscreenMode(){return false;}
 public void onStartInputView(EditorInfo e,boolean r){int v=e.inputType&0xfff;secret=v==0x81||v==0x91||v==0xe1||v==0x12;panel=0;sym=(e.inputType&15)==2?1:0;src.setLength(0);auto();draw();}
 public void onUpdateSelection(int a,int b,int c,int d,int e,int f){super.onUpdateSelection(a,b,c,d,e,f);if(panel!=3)suggest();}

 int dp(int v){return (int)(v*getResources().getDisplayMetrics().density);}
 int mix(int a,int b,float t){return Color.rgb((int)(Color.red(a)*(1-t)+Color.red(b)*t),(int)(Color.green(a)*(1-t)+Color.green(b)*t),(int)(Color.blue(a)*(1-t)+Color.blue(b)*t));}
 Drawable shape(int c){int st=p.getInt("style",0);GradientDrawable g=new GradientDrawable();g.setCornerRadius(dp(st==0?12:st==1?8:18));
  g.setColor(st==0?c:(c&0xffffff)|(st==1?0xb0000000:0x55000000));if(st==2)g.setStroke(dp(1),0x88ffffff);return g;}

 interface Act{void run();}
 HashMap<Integer,Typeface> fonts=new HashMap<Integer,Typeface>();
 Typeface face(int i){if(!fonts.containsKey(i)){String[] a={null,"nunito","comfortaa","unbounded",null,"caveat"};
   fonts.put(i,a[i]!=null?Typeface.createFromAsset(getAssets(),a[i]+".ttf"):i==4?Typeface.MONOSPACE:Typeface.DEFAULT_BOLD);}return fonts.get(i);}
 Drawable round(int c,int rad){GradientDrawable g=(GradientDrawable)shape(c);g.setCornerRadius(dp(rad));return g;}
 Drawable kb(int c,int rad){return new InsetDrawable(round(c,rad),dp(2),dp(3),dp(2),dp(3));}
 int keyH(){int[] hs={46,52,60};return hs[p.getInt("size",1)];}
 class Key extends TextView{Drawable ic;String hint;
  Key(){super(Kb.this);}
  protected void onDraw(Canvas c){int w=getWidth(),ht=getHeight();String s=getText().toString();c.save();c.translate(getScrollX(),getScrollY());
   if(s.length()==1&&getBackground()!=null){Paint q=new Paint(getPaint());q.setColor(getCurrentTextColor());q.setTextAlign(Paint.Align.CENTER);float max=w-dp(7),tw=q.measureText(s);if(tw>max)q.setTextScaleX(q.getTextScaleX()*max/tw);
    Rect b=new Rect();q.getTextBounds("Н",0,1,b);c.drawText(s,w/2f,ht/2f+b.height()/2f,q);}else{c.restore();super.onDraw(c);c.save();c.translate(getScrollX(),getScrollY());}
   if(hint!=null){Paint q=new Paint(getPaint());q.setColor((fg&0xffffff)|0x80000000);q.setTextSize(dp(11));q.setTextAlign(Paint.Align.RIGHT);c.drawText(hint,w-dp(7),dp(17),q);}
   if(ic!=null){ic.setBounds(0,0,w,ht);ic.draw(c);}c.restore();}}
 Key btn(LinearLayout row,String s,float w,int color,final Act a){
  final Key t=new Key();t.setText(s);t.setGravity(17);t.setIncludeFontPadding(false);t.setMaxLines(2);
  t.setTextColor(color==acc?0xff2a1650:fg);t.setTextSize(1,s.length()>2?13:s.length()==1?21:16);t.setTypeface(face(p.getInt("font",3)));t.setBackground(kb(color,10));
  LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(0,dp(keyH()+6),w);row.addView(t,lp);
  t.setOnClickListener(new View.OnClickListener(){public void onClick(View v){if(p.getBoolean("vib",true))v.performHapticFeedback(3);if(p.getBoolean("snd",false))((android.media.AudioManager)getSystemService("audio")).playSoundEffect(5);a.run();}});return t;}
 class Icon extends Drawable{final int kind,color;final boolean cookie;final int back;
  Icon(int k,int c,boolean ck,int b){kind=k;color=c;cookie=ck;back=b;}
  public void draw(Canvas c){Rect b=getBounds();float cx=b.exactCenterX(),cy=b.exactCenterY();Paint q=new Paint(1);
   if(cookie){Path w=new Path();float R=Math.min(b.width(),b.height())/2f;for(int i=0;i<=360;i+=4){double a=Math.toRadians(i),rr=R*(.93+.07*Math.cos(9*a));float x=cx+(float)(rr*Math.cos(a)),y=cy+(float)(rr*Math.sin(a));if(i==0)w.moveTo(x,y);else w.lineTo(x,y);}q.setColor(back);c.drawPath(w,q);}
   float u=dp(20)/24f;c.save();c.translate(cx-12*u,cy-12*u);c.scale(u,u);q.setColor(color);q.setStyle(Paint.Style.STROKE);q.setStrokeWidth(2);q.setStrokeCap(Paint.Cap.ROUND);q.setStrokeJoin(Paint.Join.ROUND);Path h=new Path();
   if(kind==0){c.drawRoundRect(new RectF(5,4,19,21),2,2,q);c.drawRect(9,2.5f,15,6,q);}
   if(kind==1){c.drawCircle(12,12,9,q);c.drawArc(new RectF(7.5f,8,16.5f,17),25,130,false,q);c.drawPoint(9,9.5f,q);c.drawPoint(15,9.5f,q);}
   if(kind==2){q.setStyle(Paint.Style.FILL);q.setTextSize(12);c.drawText("文",1,12,q);q.setTextSize(14);q.setFakeBoldText(true);c.drawText("A",12,22,q);}
   if(kind==3){c.drawCircle(12,12,3,q);c.drawCircle(12,12,7,q);q.setStrokeWidth(3);for(int i=0;i<8;i++){double a=i*Math.PI/4;c.drawLine(12+7*(float)Math.cos(a),12+7*(float)Math.sin(a),12+9.5f*(float)Math.cos(a),12+9.5f*(float)Math.sin(a),q);}}
   if(kind==4||kind==5){h.moveTo(12,3);h.lineTo(20,12);h.lineTo(15.5f,12);h.lineTo(15.5f,20);h.lineTo(8.5f,20);h.lineTo(8.5f,12);h.lineTo(4,12);h.close();if(kind==5)q.setStyle(Paint.Style.FILL_AND_STROKE);c.drawPath(h,q);}
   if(kind==6){h.moveTo(8,5);h.lineTo(22,5);h.lineTo(22,19);h.lineTo(8,19);h.lineTo(2,12);h.close();c.drawPath(h,q);c.drawLine(11,9,17,15,q);c.drawLine(17,9,11,15,q);}
   if(kind==7){c.drawCircle(12,12,9,q);c.drawOval(new RectF(8,3,16,21),q);c.drawLine(3,12,21,12,q);}
   if(kind==9){q.setStyle(Paint.Style.FILL);c.drawRoundRect(new RectF(4,4,11,11),2,2,q);c.drawCircle(16.5f,7.5f,3.6f,q);c.drawCircle(7.5f,16.5f,3.6f,q);c.drawRoundRect(new RectF(13,13,20,20),2,2,q);}
   if(kind==10){c.drawLine(8,8,20,8,q);c.drawLine(16,4,20,8,q);c.drawLine(16,12,20,8,q);c.drawLine(4,16,16,16,q);c.drawLine(8,12,4,16,q);c.drawLine(8,20,4,16,q);}
   if(kind==11){c.drawRoundRect(new RectF(3,5,21,19),2,2,q);q.setStyle(Paint.Style.FILL);c.drawRect(12,12,18,16,q);}
   if(kind==12){q.setStrokeWidth(2.4f);h.moveTo(5,21);h.lineTo(12,3);h.lineTo(19,21);c.drawPath(h,q);c.drawLine(8,15,16,15,q);}
   if(kind==13){c.drawRoundRect(new RectF(9,3,15,14),3,3,q);c.drawArc(new RectF(5,5,19,18),0,180,false,q);c.drawLine(12,18,12,22,q);}
   if(kind==8){h.moveTo(19,7);h.lineTo(19,13);h.lineTo(5,13);h.moveTo(9,9);h.lineTo(5,13);h.lineTo(9,17);c.drawPath(h,q);}
   c.restore();}
  public void setAlpha(int a){}public void setColorFilter(ColorFilter f){}public int getOpacity(){return PixelFormat.TRANSLUCENT;}}
 Key icon(LinearLayout r,int kind,float w,int color,Act a){Key t=btn(r,"",w,color,a);t.ic=(new Icon(kind,color==acc?0xff2a1650:fg,false,0));return t;}
 int special(){return mix(bg,acc,.3f);}
 LinearLayout row(LinearLayout parent){LinearLayout r=new LinearLayout(this);r.setClipChildren(false);r.setBaselineAligned(false);parent.addView(r,-1,-2);return r;}

 void draw(){if(root==null)return;
  int th=p.getInt("theme",2);boolean dark=th==2||th==0&&(getResources().getConfiguration().uiMode&48)==32;
  acc=COLORS[p.getInt("color",0)];bg=mix(dark?0xff141116:0xfff1ecf6,acc,.03f);key=mix(dark?0xff2a2630:0xffffffff,acc,.06f);fg=dark?-1:0xff1c1826;
  if(setSv!=null)setPos=setSv.getScrollY();setSv=null;if(panel!=4)setPos=0;root.removeAllViews();int one=p.getInt("one",0),gap=getResources().getDisplayMetrics().widthPixels/6;root.setPadding(one==2?gap:dp(2),dp(4),one==1?gap:dp(2),dp(8));
  Bitmap b=BitmapFactory.decodeFile(getFilesDir()+"/bg",opts());
  if(b!=null){BitmapDrawable d=new BitmapDrawable(getResources(),b){public int getIntrinsicHeight(){return -1;}public int getIntrinsicWidth(){return -1;}};root.setBackground(d);}else if(p.getInt("style",0)==2){GradientDrawable g=new GradientDrawable();g.setGradientType(1);g.setGradientRadius(getResources().getDisplayMetrics().widthPixels*.6f);g.setGradientCenter(.45f,.3f);g.setColors(new int[]{acc,mix(bg,acc,.4f),bg});root.setBackground(g);}else root.setBackgroundColor(bg);
  top=row(root);top.setBaselineAligned(false);
  if(panel==3){sug=null;translator();}else toolbar();
  body=new LinearLayout(this);body.setOrientation(1);body.setClipChildren(false);root.addView(body,-1,-2);body.setClipChildren(panel==0||panel==3);root.setClipChildren(panel==0||panel==3);
  if(panel==1)list(clips.toArray(new String[0]),1);else if(panel==2)emoji();else if(panel==4)settings();else if(panel==5)edit();else keys();
  suggest();}
 BitmapFactory.Options opts(){BitmapFactory.Options o=new BitmapFactory.Options();o.inSampleSize=2;return o;}

 LinearLayout icons,sug;boolean incog;
 Key cell(LinearLayout row,float w,int h,Act a){Key t=btn(row,"",w,0,a);t.setBackground(null);LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(w==0?dp(h):0,dp(h),w);lp.gravity=16;t.setLayoutParams(lp);return t;}
 void toolbar(){top.setPadding(dp(2),dp(2),dp(2),dp(3));
  cell(top,0,42,new Act(){public void run(){if(sug.getVisibility()==0){menu=true;suggest();}else{panel=panel==4?0:4;draw();}}}).ic=new Icon(9,0xff2a1650,true,acc);
  FrameLayout pill=new FrameLayout(this);pill.setBackground(round(special(),20));LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(0,dp(38),1);lp.setMargins(dp(5),0,dp(5),0);lp.gravity=16;top.addView(pill,lp);
  icons=new LinearLayout(this);sug=new LinearLayout(this);sug.setBaselineAligned(false);sug.setVisibility(8);pill.addView(icons,-1,-1);pill.addView(sug,-1,-1);
  int[] kinds={2,0,1,10,11,12};
  for(int n=0;n<6;n++){final int k=kinds[n];final int id=k==2?3:k==0?1:k==1?2:k==10?5:0;
   Key t=cell(icons,1,38,new Act(){public void run(){
    if(k==11)p.edit().putInt("one",(p.getInt("one",0)+1)%3).apply();else if(k==12){panel=0;sym=0;}else panel=panel==id||id==3&&secret?0:id;
    src.setLength(0);draw();}});
   boolean on=id>0&&panel==id||k==12&&incog||k==11&&p.getInt("one",0)>0;t.ic=new Icon(k,on?acc:fg,false,0);}
  cell(top,0,42,new Act(){public void run(){voice();}}).ic=new Icon(13,0xff2a1650,true,acc);}
 void press(final TextView t,final int color){t.setOnTouchListener(new View.OnTouchListener(){public boolean onTouch(View v,android.view.MotionEvent e){
   boolean d=e.getAction()==0||e.getAction()==2;t.setBackground(kb(d?acc:color,d?30:10));t.setTextColor(d?0xff2a1650:fg);v.setTranslationY(d?-dp(16):0);v.setScaleX(d?1.15f:1);v.setElevation(d?9:0);return false;}});}
 void keys(){String[] r;
  if(sym==1)r=new String[]{"1234567890","@#$_&-+()/","*\"':;!?"};else if(sym==2)r=new String[]{"~`|•√π÷×¶∆","£€¥^°={}\\","%©®™✓[]<>"};
  else if(ru)r=new String[]{"йцукенгшщзх","фывапролджэ","ячсмитьбю"};else r=new String[]{"qwertyuiop","asdfghjkl","zxcvbnm"};
  if(sym==0&&p.getBoolean("nums",false)){LinearLayout nl=row(body);for(char c:"1234567890".toCharArray()){final String d=""+c;press(btn(nl,d,1,key,new Act(){public void run(){type(d);}}),key);}}
  for(int i=0;i<3;i++){LinearLayout l=row(body);if(i==1&&!ru&&sym==0)l.setPadding(dp(18),0,dp(18),0);
   if(i==2){Act a=new Act(){public void run(){if(sym==0)shift=!shift;else sym=3-sym;draw();}};
    if(sym==0)icon(l,shift?5:4,1.45f,shift?acc:special(),a).setBackground(kb(shift?acc:special(),30));else btn(l,sym==1?"=\\<":"?123",1.45f,special(),a);}
   for(char c:r[i].toCharArray()){final String s=sym==0&&shift?String.valueOf(Character.toUpperCase(c)):String.valueOf(c);
    final Key t=btn(l,s,1,key,new Act(){public void run(){type(s);}});press(t,key);
    final String alt=c=='е'?"ё":c=='ь'?"ъ":null;
    if(alt!=null){t.hint=alt;t.setOnLongClickListener(new View.OnLongClickListener(){public boolean onLongClick(View v){type(shift?alt.toUpperCase():alt);return true;}});}}
   if(i==2){final TextView d=icon(l,6,1.45f,special(),new Act(){public void run(){}});
    d.setOnTouchListener(new View.OnTouchListener(){Runnable x=new Runnable(){public void run(){del();h.postDelayed(this,60);}};
     public boolean onTouch(View v,android.view.MotionEvent e){if(e.getAction()==0){sx=e.getX();moved=false;del();h.postDelayed(x,400);}else if(e.getAction()!=2)h.removeCallbacks(x);else if(!moved&&sx-e.getX()>dp(40)){moved=true;h.removeCallbacks(x);delWord();}return true;}});}}
  LinearLayout l=row(body);
  TextView n=btn(l,sym==0?"?123":"АБВ",1.6f,special(),new Act(){public void run(){sym=sym==0?1:0;draw();}});
  n.setOnLongClickListener(new View.OnLongClickListener(){public boolean onLongClick(View v){panel=5;draw();return true;}});
  icon(l,7,1.1f,special(),new Act(){public void run(){ru=!ru;sym=0;draw();}});
  TextView cm=btn(l,",",1.1f,key,new Act(){public void run(){type(",");}});press(cm,key);
  cm.setOnTouchListener(null);cm.setOnLongClickListener(new View.OnLongClickListener(){public boolean onLongClick(View v){voice();return true;}});
  TextView sp=btn(l,ru?"Русский":"English",5,key,new Act(){public void run(){space();}});sp.setBackground(kb(key,30));sp.setTextColor((fg&0xffffff)|0x80000000);
  sp.setOnTouchListener(new View.OnTouchListener(){public boolean onTouch(View v,android.view.MotionEvent e){
   if(e.getAction()==0){sx=e.getX();moved=false;}
   else if(e.getAction()==2&&panel!=3){while(Math.abs(e.getX()-sx)>dp(14)){boolean right=e.getX()>sx;sendDownUpKeyEvents(right?22:21);sx+=right?dp(14):-dp(14);moved=true;}}
   else if(e.getAction()==1&&!moved)v.performClick();return true;}});
  press(btn(l,".",1.1f,key,new Act(){public void run(){type(".");}}),key);
  icon(l,8,1.6f,acc,new Act(){public void run(){enter();}}).setBackground(kb(acc,22));}

 void type(String s){menu=false;if(panel==3){src.append(s);translate();}else getCurrentInputConnection().commitText(s,1);
  if(shift&&sym==0){shift=false;draw();}else suggest();}
 void del(){menu=false;if(panel==3){if(src.length()>0)src.setLength(src.length()-1);translate();}
  else{InputConnection c=getCurrentInputConnection();if(undoTo!=null){CharSequence b=c.getTextBeforeCursor(undoTo.length(),0);if(b!=null&&undoTo.contentEquals(b)){c.deleteSurroundingText(undoTo.length(),0);c.commitText(undoFrom,1);undoTo=null;return;}undoTo=null;}CharSequence s=c.getSelectedText(0);if(s!=null&&s.length()>0)c.commitText("",1);else sendDownUpKeyEvents(67);}}
 void enter(){if(panel==3){getCurrentInputConnection().finishComposingText();src.setLength(0);panel=0;draw();return;}
  if(!sendDefaultEditorAction(true))sendDownUpKeyEvents(66);}
 void auto(){InputConnection c=getCurrentInputConnection();shift=c!=null&&!secret&&c.getCursorCapsMode(16384)!=0;}
 String word(){InputConnection c=getCurrentInputConnection();if(c==null||secret||incog)return"";CharSequence s=c.getTextBeforeCursor(30,0);if(s==null)return"";
  int i=s.length();while(i>0&&(Character.isLetter(s.charAt(i-1))||s.charAt(i-1)=='\''))i--;return s.subSequence(i,s.length()).toString();}
 Set<String> dict(){Set<String> d=new LinkedHashSet<String>(Arrays.asList(WORDS.split(" ")));d.addAll(p.getStringSet("learned",new HashSet<String>()));return d;}
 boolean near(String a,String b){if(Math.abs(a.length()-b.length())>1)return false;int i=0,n=Math.min(a.length(),b.length());while(i<n&&a.charAt(i)==b.charAt(i))i++;
  return a.substring(Math.min(i+1,a.length())).equals(b.substring(Math.min(i+1,b.length())))||a.substring(i).equals(b.substring(Math.min(i+1,b.length())))||a.substring(Math.min(i+1,a.length())).equals(b.substring(i));}
 String cased(String w,String like){return Character.isUpperCase(like.charAt(0))?Character.toUpperCase(w.charAt(0))+w.substring(1):w;}
 void space(){menu=false;if(panel==3){src.append(' ');translate();return;}
  InputConnection c=getCurrentInputConnection();String w=word(),l=w.toLowerCase();undoTo=null;
  long now=SystemClock.uptimeMillis();CharSequence two=c.getTextBeforeCursor(2,0);
  if(!secret&&now-lastSpace<600&&two!=null&&two.length()==2&&two.charAt(1)==' '&&Character.isLetterOrDigit(two.charAt(0))){c.deleteSurroundingText(1,0);c.commitText(". ",1);lastSpace=0;auto();draw();return;}
  lastSpace=now;
  if(w.length()>2){Set<String> d=dict();if(!d.contains(l)){
    if(p.getBoolean("fix",true))for(String x:d)if(x.length()>3&&near(l,x)){c.deleteSurroundingText(w.length(),0);c.commitText(cased(x,w),1);undoFrom=w+" ";undoTo=cased(x,w)+" ";break;}}}
  c.commitText(" ",1);auto();draw();}
 void suggest(){if(top==null||panel==3||sug==null)return;sug.removeAllViews();sug.setVisibility(8);icons.setVisibility(0);if(menu||panel!=0)return;
  InputConnection ic=getCurrentInputConnection();CharSequence before=ic==null||secret||incog?null:ic.getTextBeforeCursor(40,0);
  if(before!=null){java.util.regex.Matcher m=java.util.regex.Pattern.compile("(\\d+(?:\\.\\d+)?)([-+*/×÷])(\\d+(?:\\.\\d+)?)=$").matcher(before);
   if(m.find()){double a=Double.parseDouble(m.group(1)),b=Double.parseDouble(m.group(3));char o=m.group(2).charAt(0);
    double v=o=='+'?a+b:o=='-'?a-b:o=='*'||o=='×'?a*b:a/b;
    if(!Double.isInfinite(v)&&!Double.isNaN(v)){final String res=java.math.BigDecimal.valueOf(v).setScale(8,4).stripTrailingZeros().toPlainString();
     word1(res,new Act(){public void run(){getCurrentInputConnection().commitText(res,1);}});return;}}}
  final String w=word();if(w.length()==0||!p.getBoolean("sug",true))return;
  ArrayList<String> m=new ArrayList<String>();m.add(w);for(String x:dict())if(m.size()<3&&x.startsWith(w.toLowerCase())&&!x.equalsIgnoreCase(w))m.add(cased(x,w));
  for(final String x:m)word1(x,new Act(){public void run(){
   if(x.equals(w)&&w.length()>2){Set<String> n=new HashSet<String>(p.getStringSet("learned",new HashSet<String>()));n.add(w.toLowerCase());p.edit().putStringSet("learned",n).apply();}
   InputConnection c=getCurrentInputConnection();c.deleteSurroundingText(w.length(),0);c.commitText(x+" ",1);}});}
 void word1(String x,Act a){icons.setVisibility(8);sug.setVisibility(0);Key t=cell(sug,1,38,a);t.setText(x);t.setTextSize(1,14);t.setMaxLines(1);t.setEllipsize(android.text.TextUtils.TruncateAt.END);}
 ScrollView clipped(){return new ScrollView(Kb.this){protected void dispatchDraw(Canvas c){c.save();c.clipRect(0,getScrollY(),getWidth(),getScrollY()+getHeight());super.dispatchDraw(c);c.restore();}};}
 void delWord(){if(panel==3){src.setLength(Math.max(0,src.toString().trim().lastIndexOf(' ')+1));translate();return;}
  InputConnection c=getCurrentInputConnection();CharSequence b=c.getTextBeforeCursor(60,0);if(b==null)return;int i=b.length();
  while(i>0&&b.charAt(i-1)==' ')i--;while(i>0&&b.charAt(i-1)!=' ')i--;c.deleteSurroundingText(b.length()-i,0);}
 void voice(){InputMethodManager m=(InputMethodManager)getSystemService("input_method");
  for(InputMethodInfo i:m.getEnabledInputMethodList())for(InputMethodSubtype t:m.getEnabledInputMethodSubtypeList(i,true))if("voice".equals(t.getMode())){
   if(Build.VERSION.SDK_INT>=28)try{InputMethodService.class.getMethod("switchInputMethod",String.class).invoke(this,i.getId());}catch(Exception e){}
   else m.setInputMethod(getWindow().getWindow().getAttributes().token,i.getId());return;}
  Toast.makeText(this,"Включи голосовой ввод Google в настройках клавиатур",1).show();}
 void key(LinearLayout r,String s,final int code,final int menu){btn(r,s,1,key,new Act(){public void run(){
   if(code>0)sendDownUpKeyEvents(code);else getCurrentInputConnection().performContextMenuAction(menu);}});}
 void edit(){LinearLayout a=row(body);key(a,"←",21,0);key(a,"↑",19,0);key(a,"↓",20,0);key(a,"→",22,0);
  LinearLayout b=row(body);key(b,"Выделить всё",0,android.R.id.selectAll);key(b,"Копировать",0,android.R.id.copy);
  LinearLayout c=row(body);key(c,"Вырезать",0,android.R.id.cut);key(c,"Вставить",0,android.R.id.paste);
  btn(row(body),"АБВ",1,acc,new Act(){public void run(){panel=0;draw();}});}
 void list(String[] a,int cols){ScrollView sv=clipped();LinearLayout v=new LinearLayout(this);v.setOrientation(1);sv.addView(v);body.addView(sv,-1,dp(220));LinearLayout r=null;
  if(a.length==0){btn(row(v),"Буфер пуст — скопируй что-нибудь",1,key,new Act(){public void run(){}});}
  for(int i=0;i<a.length;i++){if(i%cols==0)r=row(v);final String s=a[i];TextView t=btn(r,s,1,key,new Act(){public void run(){getCurrentInputConnection().commitText(s,1);}});t.setMaxLines(2);}
  btn(row(body),"АБВ",1,acc,new Act(){public void run(){panel=0;draw();}});}
 void emoji(){list("😀 😂 🤣 😊 😍 🥰 😘 😎 🤔 😅 😭 😡 🥺 😴 🤯 🥳 😱 🙄 😏 🤝 👍 👎 👏 🙏 💪 👀 ❤️ 💔 🔥 ✨ 🎉 🎂 💯 ✅ ❌ 🚀 🌹 ☕ 🍕 🐱".split(" "),8);}

 void translator(){top.setOrientation(1);LinearLayout l=row(top);
  btn(l,rev?NAMES[to]:"RU",1,key,new Act(){public void run(){}});btn(l,"⇄",1,key,new Act(){public void run(){rev=!rev;src.setLength(0);getCurrentInputConnection().finishComposingText();draw();}});
  for(int i=0;i<4;i++){final int n=i;btn(l,NAMES[i],1.4f,to==i?acc:key,new Act(){public void run(){to=n;draw();translate();}});}
  btn(l,"✕",.7f,key,new Act(){public void run(){getCurrentInputConnection().finishComposingText();panel=0;draw();}});
  tv=new TextView(this);tv.setTextColor(fg);tv.setTextSize(16);tv.setPadding(dp(10),dp(8),dp(10),dp(8));tv.setBackground(shape(key));tv.setText(src.length()>0?src:"Пиши здесь…");top.addView(tv,-1,-2);}
 Runnable job=new Runnable(){public void run(){final String q=src.toString().trim(),pair=rev?LANGS[to]+"|ru":"ru|"+LANGS[to];if(q.length()==0)return;
  new Thread(){public void run(){try{
   InputStream in=new URL("https://api.mymemory.translated.net/get?q="+URLEncoder.encode(q,"UTF-8")+"&langpair="+URLEncoder.encode(pair,"UTF-8")).openStream();
   String j=new Scanner(in,"UTF-8").useDelimiter("\\A").next();final String out=new JSONObject(j).getJSONObject("responseData").getString("translatedText");
   h.post(new Runnable(){public void run(){if(panel==3&&q.equals(src.toString().trim()))getCurrentInputConnection().setComposingText(out,1);}});
  }catch(Exception e){h.post(new Runnable(){public void run(){Toast.makeText(Kb.this,"Нет связи с переводчиком",0).show();}});}}}.start();}};
 void translate(){tv.setText(src);h.removeCallbacks(job);if(src.length()==0)getCurrentInputConnection().setComposingText("",1);else h.postDelayed(job,700);}

 void title(LinearLayout v,String s){TextView t=new TextView(this);t.setText(s);t.setTextColor((fg&0xffffff)|0xaa000000);t.setTypeface(face(p.getInt("font",3)));t.setTextSize(1,12);t.setPadding(dp(4),dp(8),0,dp(2));v.addView(t);}
 void choice(LinearLayout v,String name,final String k,int def,String[] names){title(v,name);LinearLayout r=null;
  for(int i=0;i<names.length;i++){final int n=i;if(i%3==0||k.equals("color")&&i==0)if(r==null||!k.equals("color"))r=row(v);
   boolean on=p.getInt(k,def)==i;TextView t=btn(r,names[i],1,on?acc:key,new Act(){public void run(){p.edit().putInt(k,n).apply();draw();}});t.setBackground(kb(on?acc:key,18));
   if(k.equals("color")){GradientDrawable g=new GradientDrawable();g.setShape(1);g.setColor(COLORS[i]);g.setStroke(dp(on?3:0),fg);LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(0,dp(34),1);lp.setMargins(dp(4),dp(3),dp(4),dp(3));t.setLayoutParams(lp);t.setBackground(g);}
   if(k.equals("font"))t.setTypeface(face(i));}}
 void toggle(LinearLayout v,String title,final String k){final boolean on=p.getBoolean(k,!k.equals("nums"));btn(row(v),title+(on?": вкл":": выкл"),1,on?acc:key,new Act(){public void run(){p.edit().putBoolean(k,!on).apply();draw();}});}
 void settings(){ScrollView sv=clipped();LinearLayout v=new LinearLayout(this);v.setOrientation(1);sv.addView(v);setSv=sv;sv.addOnLayoutChangeListener(new View.OnLayoutChangeListener(){public void onLayoutChange(View x,int a,int b,int c,int d,int e,int f,int g,int h2){x.removeOnLayoutChangeListener(this);x.scrollTo(0,setPos);}});
  body.addView(sv,-1,dp(4*(keyH()+6)));
  choice(v,"Стиль","style",0,new String[]{"Expressive","Матовый","Liquid Glass"});
  LinearLayout r=row(v);btn(r,"Выбрать фото",1,key,new Act(){public void run(){startActivity(new Intent(Kb.this,Main.class).putExtra("pick",true).addFlags(0x10008000));}});
  btn(r,"Убрать фото",1,key,new Act(){public void run(){deleteFile("bg");draw();}});
  choice(v,"Цвет","color",0,new String[]{"","","","","","","",""});
  choice(v,"Тема","theme",2,new String[]{"Авто","Светлая","Тёмная"});
  choice(v,"Размер клавиш","size",1,new String[]{"Маленькие","Обычные","Большие"});
  toggle(v,"Ряд цифр","nums");toggle(v,"Вибрация","vib");
  btn(row(v),"Звук: "+(p.getBoolean("snd",false)?"вкл":"выкл"),1,key,new Act(){public void run(){p.edit().putBoolean("snd",!p.getBoolean("snd",false)).apply();draw();}});
  choice(v,"Режим одной руки","one",0,new String[]{"Выкл","Слева","Справа"});
  toggle(v,"Подсказки слов","sug");toggle(v,"Автозамена","fix");
  choice(v,"Шрифт","font",3,new String[]{"Системный","Nunito","Comfortaa","Unbounded","Mono","Caveat"});}
}
