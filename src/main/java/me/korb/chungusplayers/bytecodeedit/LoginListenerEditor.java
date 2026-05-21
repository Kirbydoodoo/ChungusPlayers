/*
 * Copyright 2025 korb. All rights reserved.
 */

package me.korb.chungusplayers.bytecodeedit;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.google.inject.name.Named;
import java.lang.instrument.ClassDefinition;
import javassist.ClassPool;
import javassist.CtClass;
import javassist.CtMethod;
import javassist.LoaderClassPath;
import javassist.expr.ExprEditor;
import javassist.expr.MethodCall;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.SneakyThrows;
import net.bytebuddy.agent.ByteBuddyAgent;

/**
 * Responsible for editing login listener behavior in PaperMC. This class modifies the server's
 * packet handling to allow for authentication and uuid change of fake players using a unique
 * approach.
 */
@RequiredArgsConstructor(onConstructor_ = {@Inject}, access = AccessLevel.PACKAGE)
@Singleton
public class LoginListenerEditor {

  private static final String LOGIN_LISTENER_CLASS = "net.minecraft.server.network.ServerLoginPacketListenerImpl";
  private static final String HELLO_PACKET_CLASS = "net.minecraft.network.protocol.login.ServerboundHelloPacket";
  private static final String MINECRAFT_SERVER_CLASS = "net.minecraft.server.MinecraftServer";

  private final SecretClasser secretClasser;
  @Named("pluginName")
  private final String pluginName;

  /**
   * Starts the editing process of the server's login listener. It modifies the behavior of packet
   * handling for player authentication, integrating checks against fake players, and changing
   * uuids. The method dynamically alters the bytecode to implement the desired functionality.
   */
  @SneakyThrows
  public void startEditing() {
    Class<?> clazz = Class.forName(LOGIN_LISTENER_CLASS);

    ClassPool pool = new ClassPool();
    pool.appendClassPath(new LoaderClassPath(clazz.getClassLoader()));
    CtClass ctClass = pool.get(clazz.getName());
    ctClass.defrost(); // as this class is already loaded, javassist tries to protect it.
    CtMethod handleHello = ctClass.getDeclaredMethod("handleHello",
        new CtClass[]{pool.get(HELLO_PACKET_CLASS)});
    CtMethod checkAuthMethod = pool.get(MINECRAFT_SERVER_CLASS)
        .getDeclaredMethod("usesAuthentication");
    handleHello.instrument(new ExprEditor() {
      @SneakyThrows
      @Override
      public void edit(MethodCall methodCall) {
        if (methodCall.getMethod().equals(checkAuthMethod)) {
          /*
           * code executing checking authentication AND anti-fakeplayer check instead of just
           * checking authentication, we also use optional game profile id as a key. highly VDP
           */
          String code = String.format("""
                  {
                    try {
                      boolean isFakePlayer = false;
                      java.util.UUID key = packet.profileId();
                      if (key != null) {
                        Class secretClass = Class.forName("%2$s");
                        java.util.Map fakePlayerUuidsByKey = (java.util.Map) secretClass
                            .getDeclaredField("%3$s").get(null);
                        java.util.UUID newUuid = (java.util.UUID) fakePlayerUuidsByKey.get(key);
                        if (newUuid != null) {
                          isFakePlayer = true;
                          this.connection.spoofedUUID = newUuid;
                          fakePlayerUuidsByKey.remove(key);
                        }
                      }
                      $_ = $proceed($$) && !isFakePlayer;
                    } catch (Exception e) {
                      $_ = $proceed($$);
                      org.bukkit.Bukkit.getLogger().log(
                          java.util.logging.Level.SEVERE,
                          "[%1$s] Error while catching fakeplayer in loginlistener!",
                          e
                      );
                    }
                  }
                  """,
              pluginName,
              secretClasser.getSecretClassName(),
              secretClasser.getUuidsByKeyFieldName()
          );
          methodCall.replace(code);
        }
      }
    });

    ClassDefinition classDefinition = new ClassDefinition(clazz, ctClass.toBytecode());
    ByteBuddyAgent.getInstrumentation().redefineClasses(classDefinition);
  }
}
