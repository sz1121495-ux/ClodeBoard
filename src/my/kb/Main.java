package my.kb;
import android.app.*;import android.os.*;import android.content.*;import android.widget.*;import android.view.*;import android.view.inputmethod.*;import android.graphics.*;import android.graphics.drawable.*;import android.provider.Settings;import java.io.*;
public class Main extends Activity{
 SharedPreferences p;int bg,card,inner,fg,acc,on=0xff2a1650;Typeface font;String state="",typed="";ScrollView sv;EditText test;boolean picking;
 public void onCreate(Bundle b){super.onCreate(b);p=getSharedPreferences("s",0);
  if(getIntent().getBooleanExtra("pick",false)){picking=true;startActivityForResult(new Intent(Intent.ACTION_OPEN_DOCUMENT).addCategory(Intent.CATEGORY_OPENABLE).setType("image/*"),1);return;}
  font=Typeface.createFromAsset(getAssets(),"nunito.ttf");draw();}
 public void onWindowFocusChanged(boolean f){super.onWindowFocusChanged(f);if(f&&!picking&&!state.equals(state()))draw();}
 boolean enabled(){for(InputMethodInfo i:imm().getEnabledInputMethodList())if(i.getPackageName().equals(getPackageName()))return true;return false;}
 boolean chosen(){String s=Settings.Secure.getString(getContentResolver(),"default_input_method");return s!=null&&s.startsWith(getPackageName()+"/");}
 InputMethodManager imm(){return (InputMethodManager)getSystemService("input_method");}
 String state(){return p.getInt("color",0)+" "+p.getInt("theme",2)+" "+enabled()+chosen();}
 int dp(int v){return (int)(v*getResources().getDisplayMetrics().density);}
 int mix(int a,int b,float t){return Color.rgb((int)(Color.red(a)*(1-t)+Color.red(b)*t),(int)(Color.green(a)*(1-t)+Color.green(b)*t),(int)(Color.blue(a)*(1-t)+Color.blue(b)*t));}
 GradientDrawable round(int c,int r){GradientDrawable g=new GradientDrawable();g.setColor(c);g.setCornerRadius(dp(r));return g;}
 TextView text(String s,int size,int color){TextView t=new TextView(this);t.setText(s);t.setTextSize(size);t.setTextColor(color);t.setTypeface(font);return t;}
 LinearLayout box(LinearLayout parent,int color,int radius,int pad,int top,boolean vertical){LinearLayout l=new LinearLayout(this);l.setOrientation(vertical?1:0);l.setGravity(16);l.setBackground(round(color,radius));l.setPadding(dp(pad),dp(pad),dp(pad),dp(pad));
  LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(-1,-2);lp.topMargin=dp(top);parent.addView(l,lp);return l;}
 TextView pill(String s,boolean active){TextView t=text(s,15,active?on:fg);t.setGravity(17);t.setBackground(round(active?acc:bg,24));t.setPadding(dp(16),dp(12),dp(16),dp(12));return t;}
 void step(LinearLayout c,String n,String s,boolean done,boolean can,View.OnClickListener l){LinearLayout r=box(c,inner,20,12,4,false);
  TextView num=text(done?"✓":n,17,on);num.setGravity(17);num.setBackground(round(acc,20));r.addView(num,dp(40),dp(40));
  TextView t=text(s,16,fg);t.setPadding(dp(12),0,dp(8),0);r.addView(t,new LinearLayout.LayoutParams(0,-2,1));
  if(!done){TextView b=pill(n.equals("1")?"Включить":"Выбрать",can);b.setOnClickListener(l);r.addView(b);}}
 void draw(){state=state();int y=sv!=null?sv.getScrollY():0;if(test!=null)typed=test.getText().toString();
  int th=p.getInt("theme",2);boolean dark=th==2||th==0&&(getResources().getConfiguration().uiMode&48)==32;int color=p.getInt("color",0);acc=Kb.COLORS[color];
  bg=mix(dark?0xff000000:0xfff7f4fa,acc,.03f);card=mix(dark?0xff1f1e23:0xffffffff,acc,.08f);inner=mix(card,acc,.1f);fg=dark?0xffeeeaf4:0xff1c1826;
  getWindow().setStatusBarColor(bg);getWindow().setNavigationBarColor(bg);getWindow().getDecorView().setSystemUiVisibility(dark?0:8192|16);
  sv=new ScrollView(this);sv.setBackgroundColor(bg);LinearLayout v=new LinearLayout(this);v.setOrientation(1);v.setPadding(dp(16),dp(56),dp(16),dp(32));sv.addView(v);
  TextView title=text("clode Board",34,fg);title.setPadding(dp(4),0,0,dp(12));v.addView(title);
  boolean e=enabled(),c=chosen();
  LinearLayout s=box(v,card,28,16,8,true),head=new LinearLayout(this);head.setGravity(16);head.setPadding(0,0,0,dp(12));s.addView(head);
  View icon=new View(this){protected void onDraw(Canvas k){Paint q=new Paint(1);q.setColor(acc);float m=getWidth()/2f,u=m/50;Path w=new Path();for(int i=0;i<360;i+=2){double a=Math.toRadians(i),r=m*(.93+.07*Math.cos(10*a));float x=m+(float)(r*Math.cos(a)),z=m+(float)(r*Math.sin(a));if(i==0)w.moveTo(x,z);else w.lineTo(x,z);}k.drawPath(w,q);
    q.setColor(on);for(int j=0;j<2;j++)for(int i=0;i<4;i++){float x=m+(-28+i*15)*u,z=m+(-17+j*13)*u;k.drawRoundRect(new RectF(x,z,x+10*u,z+9*u),3*u,3*u,q);}k.drawRoundRect(new RectF(m-18*u,m+13*u,m+18*u,m+21*u),4*u,4*u,q);}};
  head.addView(icon,dp(72),dp(72));TextView h=text(e&&c?"Всё готово":"Почти готово",24,fg);h.setPadding(dp(14),0,0,0);head.addView(h);
  step(s,"1","Включить в системе",e,true,new View.OnClickListener(){public void onClick(View x){startActivity(new Intent("android.settings.INPUT_METHOD_SETTINGS"));}});
  step(s,"2","Выбрать по умолчанию",c,e,new View.OnClickListener(){public void onClick(View x){imm().showInputMethodPicker();}});
  LinearLayout cc=box(v,card,28,16,12,true);cc.addView(text("Цвет клавиатуры",18,fg));LinearLayout row=box(cc,0,0,0,10,false);
  for(int i=0;i<Kb.COLORS.length;i++){final int n=i;FrameLayout cell=new FrameLayout(this);row.addView(cell,new LinearLayout.LayoutParams(0,dp(44),1));
   View dot=new View(this);GradientDrawable g=round(Kb.COLORS[i],30);if(i==color)g.setStroke(dp(3),fg);dot.setBackground(g);cell.addView(dot,new FrameLayout.LayoutParams(dp(32),dp(32),17));
   cell.setOnClickListener(new View.OnClickListener(){public void onClick(View x){p.edit().putInt("color",n).apply();draw();}});}
  LinearLayout tc=box(v,card,28,16,12,true);tc.addView(text("Тема",18,fg));LinearLayout tr=box(tc,0,0,0,10,false);String[] names={"Авто","Светлая","Тёмная"};
  for(int i=0;i<3;i++){final int n=i;TextView b=pill(names[i],th==i);LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(0,-2,1);lp.setMargins(dp(2),0,dp(2),0);tr.addView(b,lp);
   b.setOnClickListener(new View.OnClickListener(){public void onClick(View x){p.edit().putInt("theme",n).apply();draw();}});}
  test=new EditText(this);test.setHint("Проверь здесь");test.setText(typed);test.setTextColor(fg);test.setHintTextColor((fg&0xffffff)|0x80000000);test.setTypeface(font);box(v,card,28,8,12,true).addView(test,-1,-2);test.setBackground(null);test.setPadding(dp(12),dp(12),dp(12),dp(12));
  setContentView(sv);final int pos=y;sv.post(new Runnable(){public void run(){sv.scrollTo(0,pos);}});}
 protected void onActivityResult(int q,int r,Intent d){
  if(d!=null&&d.getData()!=null)try{InputStream in=getContentResolver().openInputStream(d.getData());OutputStream o=openFileOutput("bg",0);byte[] u=new byte[8192];int n;while((n=in.read(u))>0)o.write(u,0,n);o.close();in.close();}catch(Exception x){Toast.makeText(this,"Не удалось открыть фото",1).show();}
  finish();}
}
