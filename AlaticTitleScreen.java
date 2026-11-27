package dev.alatic.visuals.menu;
import dev.alatic.visuals.gui.components.Glass;
import dev.alatic.visuals.gui.screens.StudioScreen;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.widget.PlayerSkinWidget;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.multiplayer.MultiplayerScreen;
import net.minecraft.client.gui.screen.option.OptionsScreen;
import net.minecraft.client.gui.screen.world.SelectWorldScreen;
import net.minecraft.client.realms.gui.screen.RealmsMainScreen;
import net.minecraft.entity.player.SkinTextures;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.function.Supplier;

public final class AlaticTitleScreen extends Screen {
  public static final Identifier HOME=Identifier.of("visualsbyalatic","textures/menu/alpine.png");
  private Supplier<SkinTextures> skin;
  private com.mojang.authlib.GameProfile loadedProfile;
  public SkinTextures profileSkin() {
    var current=client.getGameProfile();
    if(skin==null || !current.equals(loadedProfile)) {
      loadedProfile=current;skin=client.getSkinProvider().supplySkinTextures(current,true);
    }
    return skin.get();
  }
  private int skinX, skinY, skinWidth, skinHeight;
  private boolean profileOpen;
  private net.minecraft.client.gui.widget.ButtonWidget profileButton;
  public AlaticTitleScreen(){super(Text.literal("MyVisuals"));}
  @Override public void renderBackground(DrawContext g,int mx,int my,float dt){}
  @Override protected void init(){if(skin==null)skin=client.getSkinProvider().supplySkinTextures(client.getGameProfile(),true);layout();}
  @Override protected void refreshWidgetPositions(){layout();}
  private void button(int x,int y,int w,String name,Runnable action){addDrawableChild(new MenuThemeScreen.GlassButton(x,y,w,19,name,action));}
  private int centerY(){return Math.max(58,(int)(height*.35));}
  private void layout(){
    clearChildren();int cy=centerY(),y=height-29;
    addDrawableChild(new MenuThemeScreen.GlassButton(10,10,21,21,"Button settings",
        ()->client.setScreen(new ButtonEditorScreen(this))));
    button(width/2-82,cy+85,78,"Singleplayer",()->client.setScreen(new SelectWorldScreen(this)));
    button(width/2+4,cy+85,78,"Multiplayer",()->client.setScreen(new MultiplayerScreen(this)));
    String[] labels={"Theme","Studio","Mods","Realms","Options","Quit"};
    Runnable[] actions={()->client.setScreen(new MenuThemeScreen(this)),()->client.setScreen(new StudioScreen(this)),()->ModMenuBridge.open(this),()->client.setScreen(new RealmsMainScreen(this)),()->client.setScreen(new OptionsScreen(this,client.options)),client::scheduleStop};
    int gap=5,buttonW=Math.min(52,Math.max(28,(width-40-gap*5)/6));
    int rowWidth=buttonW*6+gap*5;
    int x=(width-rowWidth)/2;
    for(int i=0;i<6;i++)button(x+i*(buttonW+gap),y,buttonW,labels[i],actions[i]);
    skinWidth=Math.min(84,Math.max(54,width/6));
    skinHeight=Math.min(108,Math.max(64,height/3));
    skinX=width-skinWidth-16;skinY=height-skinHeight-54;
    var preview=new AccountSkinWidget(skinWidth,skinHeight,client.getLoadedEntityModels(),this::profileSkin);
    preview.setPosition(skinX,skinY);addDrawableChild(preview);
    var profile=new net.minecraft.client.gui.widget.ButtonWidget.Builder(Text.literal("Your profile"),b->profileOpen=!profileOpen).dimensions(skinX-9,skinY-13,skinWidth+18,13).build();
    profileButton=profile;addSelectableChild(profile);
  }  public static void landscape(DrawContext g,int width,int height){if(!BackgroundTexture.draw(g,width,height))MenuThemeScreen.drawTheme(g,MenuThemeScreen.selected(),0,0,width,height);}
  private void profile(DrawContext g,int mx,int my){
    int x=skinX-9,y=skinY-13,w=skinWidth+18;
    String username=client.getSession().getUsername();
    // Match an in-world nametag: default Minecraft glyphs, white ink, square translucent backing.
    int nameWidth=textRenderer.getWidth(username);
    float scale=Math.min(1f,(w-4f)/Math.max(1,nameWidth));
    g.getMatrices().pushMatrix();
    try {
      g.getMatrices().translate(skinX+skinWidth/2f,y+2);
      g.getMatrices().scale(scale,scale);
      int left=-nameWidth/2;
      g.fill(left-2,-1,left+nameWidth+2,textRenderer.fontHeight,0x40000000);
      g.drawText(textRenderer,username,left,0,0xFFFFFFFF,false);
    } finally { g.getMatrices().popMatrix(); }
    if(profileOpen){
      Glass.rounded(g,x,y-40,w,34,9,0x709EAAB9);
      Glass.rounded(g,x+1,y-39,w-2,32,8,0xDB26303D);
      MenuText.center(g,"Minecraft profile",x+w/2f,y-34,.65f,0xFFF4F7FB);
      MenuText.center(g,"Drag your skin to rotate",x+w/2f,y-20,.55f,0xFFB1BDCE);
    }
  }  @Override public void render(DrawContext g,int mx,int my,float dt){
    landscape(g,width,height);
    // The splash crossfade calls this screen underneath its loading labels.
    // Reveal menu content only after the overlay has finished, avoiding overlapping clocks/text.
    if(client.getOverlay()!=null)return;
    g.fill(0,0,width,height,0x250D1521);
    g.fillGradient(0,height/2,width,height,0x000D1521,0x800D1521);
    int cy=centerY();var now=LocalDateTime.now();
    int ink=MenuBackdropContrast.foreground(width,height,width/2f-110,cy-38,220,116);
    Glass.logo(g,width/2f,cy-25,13,ink);
    MenuText.adaptive(g,now.format(DateTimeFormatter.ofPattern("EEEE, d MMMM")),width/2f,cy,.8f,ink,false);
    MenuText.adaptive(g,now.format(DateTimeFormatter.ofPattern("HH:mm")),width/2f,cy+43,1,ink,true);
    String greeting=now.getHour()<12?"Good morning":now.getHour()<18?"Good afternoon":"Good evening";
    MenuText.adaptive(g,greeting+", "+client.getSession().getUsername(),width/2f,cy+67,.8f,ink,false);
    super.render(g,mx,my,dt);profile(g,mx,my);
  }
  @Override public boolean shouldCloseOnEsc(){return false;}
}
