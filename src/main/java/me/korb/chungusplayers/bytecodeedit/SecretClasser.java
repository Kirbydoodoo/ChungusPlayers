/*
 * Copyright 2025 korb. All rights reserved.
 */

package me.korb.chungusplayers.bytecodeedit;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.google.inject.name.Named;
import java.util.Map;
import java.util.UUID;
import javassist.ClassPool;
import javassist.CtClass;
import javassist.CtField;
import javassist.LoaderClassPath;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.SneakyThrows;
import org.apache.commons.lang3.RandomStringUtils;

/**
 * Secret class used to hold some fake player data inside minecraft.
 */
@RequiredArgsConstructor(onConstructor_ = {@Inject}, access = AccessLevel.PACKAGE)
@Singleton
public class SecretClasser {

  private static final String MINECRAFT_SERVER_CLASS = "net.minecraft.server.MinecraftServer";

  @Named("pluginName")
  private final String pluginName;

  /**
   * The instance of a map in the secret class.
   */
  @Getter
  private Map<UUID, UUID> fakePlayerUuidsByKey;

  /**
   * The secret class's name.
   */
  @Getter
  private String secretClassName;

  /**
   * Name of the field of the map.
   */
  @Getter
  private String uuidsByKeyFieldName;

  /**
   * Creates the 'secret class' used to hold some fake player data inside minecraft.
   */
  @SuppressWarnings("unchecked")
  @SneakyThrows
  public void createSecretClass() {
    Class<?> neighborClass = Class.forName(MINECRAFT_SERVER_CLASS);
    String packageName = neighborClass.getPackageName();
    ClassLoader classLoader = neighborClass.getClassLoader();
    // Of course, this class is sneaky, so we need some level of protection,
    // let's protect ourselves by using a random string sequence in addition to it
    String randomAlphanumericString = RandomStringUtils.randomAlphanumeric(3);
    String secretClassSimpleName = "Secret" + pluginName + "DataClass" + randomAlphanumericString;
    ClassPool pool = new ClassPool();
    pool.appendClassPath(new LoaderClassPath(classLoader));
    CtClass newClass = pool.makeClass(packageName + "." + secretClassSimpleName);

    uuidsByKeyFieldName = "fakePlayerUuidsByKey" + randomAlphanumericString;
    // Since this field is going to be used from different async and sync contexts,
    // we need to make it concurrent
    newClass.addField(CtField.make("public static java.util.Map "
        + uuidsByKeyFieldName + " = new java.util.concurrent.ConcurrentHashMap();", newClass));
    Class<?> secretClass = newClass.toClass(neighborClass);
    secretClassName = secretClass.getName();
    fakePlayerUuidsByKey = (Map<UUID, UUID>) secretClass
        .getDeclaredField(uuidsByKeyFieldName).get(null);
  }

}
