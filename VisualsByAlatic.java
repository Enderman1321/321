package dev.alatic.visuals;

import dev.alatic.visuals.config.*;
import dev.alatic.visuals.gui.screens.*;
import dev.alatic.visuals.hud.HudManager;
import dev.alatic.visuals.modules.entity.EntityVisuals;
import dev.alatic.visuals.modules.world.BlockHighlights;
import dev.alatic.visuals.rendering.*;
import dev.alatic.visuals.rendering.particles.ParticleEngine;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.*;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.event.player.AttackEntityCallback;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.util.*;
import org.lwjgl.glfw.GLFW;

import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;

public final class VisualsByAlatic implements ClientModInitializer {
  private static final boolean DEVELOPMENT = FabricLoader.getInstance().isDevelopmentEnvironment();
  public static ConfigStore STORE;
  public static KeyBinding OPEN, HUD, FREELOOK;
  private static final dev.alatic.visuals.hud.WindowsMediaProvider MEDIA =
      new dev.alatic.visuals.hud.WindowsMediaProvider();
  private static final VisualConfig FALLBACK = new VisualConfig();

  public static VisualConfig config() {
    return STORE == null ? FALLBACK : STORE.current;
  }

  public static boolean ready() { return STORE != null; }

  public static VisualConfig.ModuleState visualModule(String id) {
    return dev.alatic.visuals.modules.ParticleVisibility.settings(config(), id,
        dev.alatic.visuals.modules.larp.LarpOverrides.settings(config(), id));
  }

  @Override

  public void onInitializeClient() { activateMod(); }

  private static void activateMod() {
    STORE = new ConfigStore(FabricLoader.getInstance().getConfigDir().resolve("visualsbyalatic"));
    STORE.load();
    dev.alatic.visuals.modules.explosion.ExplosionFX.init();
    dev.alatic.visuals.modules.combat.TotemBurstParticle.init();
    dev.alatic.visuals.modules.explosion.AnchorParticle.init();
    dev.alatic.visuals.discord.DiscordPresence.INSTANCE.start();
    HudManager.MUSIC.add(MEDIA);
    dev.alatic.visuals.modules.motion.GhostEffects.init();
    dev.alatic.visuals.modules.motion.JumpCircles.init();
    dev.alatic.visuals.modules.motion.LandingFX.init();
    dev.alatic.visuals.rendering.shaders.PortalDistortion.init();
    dev.alatic.visuals.rendering.WaterRipples.init();
    dev.alatic.visuals.rendering.shaders.DynamicReflections.init();
    dev.alatic.visuals.rendering.shaders.RealityGlitch.init();
    dev.alatic.visuals.rendering.shaders.DepthOfField.init();
    dev.alatic.visuals.rendering.shaders.EyeAdaptation.init();
    dev.alatic.visuals.rendering.FallingLeaves.init();
    dev.alatic.visuals.rendering.Constellations.init();
    dev.alatic.visuals.rendering.DimensionSkies.init();
    dev.alatic.visuals.rendering.LavafallMist.init();
    dev.alatic.visuals.rendering.JungleMist.init();
    dev.alatic.visuals.rendering.SwampFog.init();
    dev.alatic.visuals.rendering.Ashfall.init();
    dev.alatic.visuals.rendering.Emberstorm.init();
    dev.alatic.visuals.rendering.EndAtmosphere.init();
    dev.alatic.visuals.rendering.PollenDrift.init();
    dev.alatic.visuals.rendering.OceanSpray.init();
    dev.alatic.visuals.rendering.MountainWinds.init();
    dev.alatic.visuals.rendering.WindFX.init();
    dev.alatic.visuals.rendering.DynamicMist.init();
    dev.alatic.visuals.rendering.MeteorShower.init();
    dev.alatic.visuals.rendering.RealisticRain.init();
    dev.alatic.visuals.modules.emote.client.SmokingClient.initialize();
    dev.alatic.visuals.rendering.shaders.HeatDistortion.init();
    dev.alatic.visuals.modules.motion.Shockwave.init();
    dev.alatic.visuals.modules.motion.Footsteps.init();
    dev.alatic.visuals.modules.glass.GlassMode.init();
    dev.alatic.visuals.modules.motion.PlayerTrails.init();
    dev.alatic.visuals.rendering.particles.PlayerSpriteRenderer.init();
    dev.alatic.visuals.rendering.particles.HitSpriteRenderer.init();
    dev.alatic.visuals.modules.motion.PlayerAfterimages.init();
    dev.alatic.visuals.rendering.EnhancedWeather.init();
    dev.alatic.visuals.rendering.WorldEffects.init();
    dev.alatic.visuals.modules.waypoints.SmartWaypoints.init();
    dev.alatic.visuals.modules.pets.Pets.init();
    dev.alatic.visuals.rendering.ShootingStars.init();
    dev.alatic.visuals.modules.entity.MaterialShaders.init();
    dev.alatic.visuals.modules.glint.EnchantGlint.init();
    dev.alatic.visuals.modules.armor.ArmorFXResources.init();
    dev.alatic.visuals.modules.fire.FirePlus.init();
    dev.alatic.visuals.imported.ImportedItems.init();
    dev.alatic.visuals.imported.PurchasedCombat.init();
    dev.alatic.visuals.imported.ImportedAtlasStyles.init();
    dev.alatic.visuals.modules.world.GlassierGlass.init();
    dev.alatic.visuals.modules.motion.CameraAnimations.init();
    dev.alatic.visuals.modules.entity.PlayerAnimations.init();
    dev.alatic.visuals.modules.cosmetics.SilkyCape.init();
    dev.alatic.visuals.gui.world.WorldStudio.init();
    dev.alatic.visuals.modules.larp.LarpEffects.init();
    var category = KeyBinding.Category.create(Identifier.of("visualsbyalatic", "visuals"));
    QuickLookKeys.init(category);
    dev.alatic.visuals.modules.motion.SwordInspect.binding=KeyBindingHelper.registerKeyBinding(
        new KeyBinding("key.visualsbyalatic.inspect",InputUtil.Type.KEYSYM,GLFW.GLFW_KEY_G,category));
    OPEN =
            KeyBindingHelper.registerKeyBinding(
                    new KeyBinding(
                            "key.visualsbyalatic.open",
                            InputUtil.Type.KEYSYM,
                            GLFW.GLFW_KEY_RIGHT_SHIFT,
                            category));
    HUD =
            KeyBindingHelper.registerKeyBinding(
                    new KeyBinding(
                            "key.visualsbyalatic.hud", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_UNKNOWN, category));
    FREELOOK =
            KeyBindingHelper.registerKeyBinding(
                    new KeyBinding(
                            "key.visualsbyalatic.freelook",
                            InputUtil.Type.KEYSYM,
                            GLFW.GLFW_KEY_LEFT_ALT,
                            category));
    registerEventHandlers();
    // Install the title before the activation reload can fade its underlying screen in.
    // AlaticTitleScreen draws its backdrop, but hides menu widgets while an overlay is active.
    var client = net.minecraft.client.MinecraftClient.getInstance();
    if (client.world == null && client.currentScreen != null
        && client.currentScreen.getClass() == net.minecraft.client.gui.screen.TitleScreen.class
        && config().on("menu") && config().module("menu").flag("title")) {
      client.setScreen(new dev.alatic.visuals.menu.AlaticTitleScreen());
    }
    org.slf4j.LoggerFactory.getLogger("visualsbyalatic")
            .info("MYVISUALS {} initialized for Fabric 1.21.11",
                    FabricLoader.getInstance().getModContainer("visualsbyalatic").orElseThrow()
                            .getMetadata().getVersion().getFriendlyString());
  }





  private static void registerEventHandlers() {
    ClientTickEvents.END_CLIENT_TICK.register(new ClientTick());
    HudElementRegistry.addFirst(Identifier.of("visualsbyalatic", "world_overlays"), new WorldOverlaysRenderer());
    HudElementRegistry.addLast(Identifier.of("visualsbyalatic", "hud"), new HudRenderer());
    AttackEntityCallback.EVENT.register(new AttackHandler());
    net.fabricmc.fabric.api.event.player.UseEntityCallback.EVENT.register(new UseHandler());
    ClientLifecycleEvents.CLIENT_STOPPING.register(new StoppingHandler());
  }

  private static final class ClientTick implements ClientTickEvents.EndTick {
    public void onEndTick(net.minecraft.client.MinecraftClient c) { onClientTick(c); }
  }

  private static final class WorldOverlaysRenderer implements net.fabricmc.fabric.api.client.rendering.v1.hud.HudElement {
    public void render(net.minecraft.client.gui.DrawContext g, net.minecraft.client.render.RenderTickCounter t) { renderWorldOverlays(g, t); }
  }

  private static final class HudRenderer implements net.fabricmc.fabric.api.client.rendering.v1.hud.HudElement {
    public void render(net.minecraft.client.gui.DrawContext g, net.minecraft.client.render.RenderTickCounter t) { renderHud(g, t); }
  }

  private static final class AttackHandler implements AttackEntityCallback {
    public ActionResult interact(net.minecraft.entity.player.PlayerEntity player, net.minecraft.world.World world,
        net.minecraft.util.Hand hand, net.minecraft.entity.Entity entity, net.minecraft.util.hit.EntityHitResult hit) {
      return onAttackEntity(player, world, hand, entity, hit);
    }
  }

  private static final class UseHandler implements net.fabricmc.fabric.api.event.player.UseEntityCallback {
    public ActionResult interact(net.minecraft.entity.player.PlayerEntity player, net.minecraft.world.World world,
        net.minecraft.util.Hand hand, net.minecraft.entity.Entity entity, net.minecraft.util.hit.EntityHitResult hit) {
      return onUseEntity(player, world, hand, entity, hit);
    }
  }

  private static final class StoppingHandler implements ClientLifecycleEvents.ClientStopping {
    public void onClientStopping(net.minecraft.client.MinecraftClient c) { VisualsByAlatic.onClientStopping(); }
  }





  private static void onClientTick(net.minecraft.client.MinecraftClient c) {
    // Injection can activate while an already-initialized vanilla title screen is open.
    // Replace it even under a reload overlay: the splash can reveal the underlying
    // screen during its fade, before the next tick after the overlay is removed.
    if (c.world == null
        && c.currentScreen != null
        && c.currentScreen.getClass() == net.minecraft.client.gui.screen.TitleScreen.class
        && config().on("menu") && config().module("menu").flag("title")) {
      c.setScreen(new dev.alatic.visuals.menu.AlaticTitleScreen());
    }
    dev.alatic.visuals.modules.armor.ArmorFXResources.tick(c);
    CinematicSky.tick();
    dev.alatic.visuals.modules.cosmetics.AngelWings.tick();
    if (c.world == null) dev.alatic.visuals.modules.motion.SwingAfterimages.clear();
    QuickLookKeys.tick(c);
    dev.alatic.visuals.modules.motion.SwordInspect.tick(c);
    while (OPEN.wasPressed()) {
        if (c.currentScreen instanceof StudioScreen studio) studio.close();
        else if (c.currentScreen == null) {
            if (c.world != null && config().worldGui) dev.alatic.visuals.gui.world.WorldStudio.toggle();
            else c.setScreen(new StudioScreen(null));
        }
    }
    while (HUD.wasPressed())
        if (c.currentScreen == null) c.setScreen(new HudEditorScreen(null));
    dev.alatic.visuals.modules.motion.Freelook.tick(c);
    dev.alatic.visuals.gui.world.WorldStudio.tick(c);
    dev.alatic.visuals.audio.CustomGuiSounds.tick();
    dev.alatic.visuals.modules.combat.FakePlayer.tick(c);
    dev.alatic.visuals.modules.motion.GhostEffects.tick(c);
    dev.alatic.visuals.modules.motion.JumpCircles.tick(c);
    dev.alatic.visuals.modules.motion.Shockwave.tick(c);
    dev.alatic.visuals.modules.motion.Footsteps.tick(c);
    dev.alatic.visuals.modules.glass.GlassMode.tick();
    dev.alatic.visuals.modules.pets.Pets.tick(c);
    dev.alatic.visuals.modules.motion.PlayerTrails.tick(c);
    dev.alatic.visuals.modules.motion.PlayerAfterimages.tick(c);
    dev.alatic.visuals.rendering.WeatherTransitions.tick(c);
    dev.alatic.visuals.rendering.EnhancedWeather.tick(c);
    dev.alatic.visuals.rendering.ShootingStars.tick(c);
    STORE.tick();
    dev.alatic.visuals.modules.explosion.AnchorEffects.tick(c);
    dev.alatic.visuals.modules.explosion.ExplosionFX.tick(c);
    Quality.tick();
    dev.alatic.visuals.rendering.WorldEffects.tick(c);
    EntityVisuals.tick(c);
    BlockHighlights.tick(c);
    ParticleEngine.tick(c);
    dev.alatic.visuals.rendering.particles.Fireflies.tick(c);
    dev.alatic.visuals.modules.combat.HitEffects.tick(c);
    dev.alatic.visuals.modules.combat.DamageFeedback.tick(c);
    MEDIA.tick();
    dev.alatic.visuals.modules.cosmetics.LocalAppearance.tick();
    dev.alatic.visuals.discord.DiscordPresence.INSTANCE.tick(c);
    HudManager.tick(c);
    dev.alatic.visuals.hud.lyrics.Lyrics.tick(c);
  }

  private static void renderWorldOverlays(net.minecraft.client.gui.DrawContext g, net.minecraft.client.render.RenderTickCounter t) {
    OverlayRenderer.render(g, t.getTickProgress(false));
  }

  private static void renderHud(net.minecraft.client.gui.DrawContext g, net.minecraft.client.render.RenderTickCounter t) {
    dev.alatic.visuals.modules.combat.DamageFeedback.render(g, t.getTickProgress(false));
    dev.alatic.visuals.modules.combat.AttackIndicator.render(g, t.getTickProgress(false));
    dev.alatic.visuals.hud.lyrics.Lyrics.render(g, t.getTickProgress(false));
    if (!(net.minecraft.client.MinecraftClient.getInstance().currentScreen
            instanceof HudEditorScreen)) HudManager.render(g, false);
  }

  private static ActionResult onAttackEntity(net.minecraft.entity.player.PlayerEntity player, net.minecraft.world.World world,
      net.minecraft.util.Hand hand, net.minecraft.entity.Entity entity, net.minecraft.util.hit.EntityHitResult hit) {
    if (world.isClient()) {
        if (dev.alatic.visuals.modules.combat.FakePlayer.attack(entity)) return ActionResult.FAIL;
        ParticleEngine.attacked(entity);
        dev.alatic.visuals.modules.larp.LarpEffects.burst();
        dev.alatic.visuals.modules.combat.HitEffects.attacked(entity);
        dev.alatic.visuals.modules.armor.ArmorFXCombat.attacked(entity);
    }
    return ActionResult.PASS;
  }

  private static ActionResult onUseEntity(net.minecraft.entity.player.PlayerEntity player, net.minecraft.world.World world,
      net.minecraft.util.Hand hand, net.minecraft.entity.Entity entity, net.minecraft.util.hit.EntityHitResult hit) {
    return world.isClient() && entity == dev.alatic.visuals.modules.combat.FakePlayer.target()
            ? ActionResult.FAIL : ActionResult.PASS;
  }

  private static void onClientStopping() {
    dev.alatic.visuals.gui.world.WorldStudio.close();
    MEDIA.close();
    dev.alatic.visuals.hud.lyrics.Lyrics.close();
    dev.alatic.visuals.discord.DiscordPresence.INSTANCE.close();
    STORE.save();
  }
}


