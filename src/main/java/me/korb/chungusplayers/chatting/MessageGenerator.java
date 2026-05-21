/*
 * Copyright 2025 korb. All rights reserved.
 */

package me.korb.chungusplayers.chatting;

import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

/**
 * Generates unique Minecraft-themed chat messages by combining fragments.
 */
public class MessageGenerator {

  // Biomes/locations players talk about
  private static final List<String> LOCATIONS = List.of(
      "the nether", "the end", "a village", "spawn", "a stronghold", "a mineshaft",
      "a desert temple", "a jungle temple", "an ocean monument", "a woodland mansion",
      "a bastion", "a nether fortress", "the deep dark", "a trial chamber",
      "a cherry grove", "a mushroom island", "a swamp", "the end city",
      "a pillager outpost", "an ancient city", "a ruined portal"
  );

  // Mobs players encounter
  private static final List<String> MOBS = List.of(
      "a creeper", "an enderman", "a skeleton", "a zombie", "a spider",
      "a witch", "a warden", "a wither", "the ender dragon", "a blaze",
      "a ghast", "a phantom", "a drowned", "a pillager", "a ravager",
      "a hoglin", "a piglin brute", "an iron golem", "a guardian",
      "a vindicator", "a breeze", "a bogged"
  );

  // Items/blocks players care about
  private static final List<String> ITEMS = List.of(
      "diamonds", "netherite", "an elytra", "a trident", "a mending book",
      "iron", "gold", "emeralds", "a totem", "shulker boxes",
      "ancient debris", "a god apple", "blaze rods", "ender pearls",
      "a silk touch pick", "fortune III", "a beacon", "a nether star",
      "a music disc", "a saddle", "a name tag", "copper"
  );

  // Activities
  private static final List<String> ACTIVITIES = List.of(
      "mining", "building", "farming", "enchanting", "brewing",
      "exploring", "fishing", "trading with villagers", "raiding",
      "speedrunning", "redstone stuff", "terraforming", "pvping",
      "afk fishing", "mob grinding", "strip mining", "caving"
  );

  // Death messages players would say
  private static final List<String> DEATHS = List.of(
      "fell in lava with all my stuff", "got blown up by a creeper",
      "walked into a cactus", "got shot off a cliff", "drowned in a cave",
      "got killed by a baby zombie", "fell into the void",
      "got sniped by a skeleton", "burned in the nether",
      "got pushed off by an enderman", "suffocated in gravel",
      "got ganked by a witch", "fell from scaffolding",
      "got one-shot by a warden", "walked into a berry bush"
  );

  // Achievements/progress
  private static final List<String> ACHIEVEMENTS = List.of(
      "got full diamond", "made a netherite sword", "beat the dragon",
      "found an elytra", "made a beacon", "got mending on everything",
      "finished my base", "made an auto farm", "hit level 30",
      "tamed a horse", "bred villagers", "made a mob farm",
      "got all the music discs", "found a pink sheep", "cured a zombie villager",
      "made a sorting system", "got frost walker", "found a brown mooshroom"
  );

  // Building related
  private static final List<String> BUILDS = List.of(
      "a castle", "a treehouse", "a farm", "a mob grinder", "a bridge",
      "a tower", "an underwater base", "a pixel art", "a villager hall",
      "a storage room", "a nether highway", "an iron farm", "a creeper farm",
      "a house", "a ship", "a statue", "a garden", "a lighthouse"
  );

  // Emotional reactions
  private static final List<String> EMOTIONS = List.of(
      "lets gooo", "nooo", "bruh", "pain", "W", "L", "clutch",
      "im shaking", "my heart", "that was close", "never again",
      "im done", "why", "how", "bro what", "im so lucky", "im so unlucky"
  );

  private static final List<String> CASUAL = List.of(
      "yo", "hey", "sup", "lol", "lmao", "gg", "nice", "rip",
      "brb", "back", "afk", "kk", "bet", "true", "fr", "same",
      "nah", "wait", "oh", "hmm", "mb", "ty", "np", "ok"
  );

  public static String generate() {
    var rng = ThreadLocalRandom.current();
    int type = rng.nextInt(10);

    return switch (type) {
      case 0 -> deathMessage();
      case 1 -> locationMessage();
      case 2 -> mobMessage();
      case 3 -> itemMessage();
      case 4 -> achievementMessage();
      case 5 -> buildMessage();
      case 6 -> activityMessage();
      case 7 -> questionMessage();
      case 8 -> pick(EMOTIONS);
      case 9 -> pick(CASUAL);
      default -> pick(CASUAL);
    };
  }

  private static String deathMessage() {
    var rng = ThreadLocalRandom.current();
    String[] templates = {
        "i just %s", "bro i %s", "rip i %s", "lmao i %s",
        "not again i %s", "dude i literally %s"
    };
    return String.format(templates[rng.nextInt(templates.length)], pick(DEATHS));
  }

  private static String locationMessage() {
    var rng = ThreadLocalRandom.current();
    String[] templates = {
        "anyone been to %s", "just found %s", "im at %s rn",
        "heading to %s", "whos at %s", "%s is so cool",
        "i got lost near %s", "theres a %s near my base"
    };
    return String.format(templates[rng.nextInt(templates.length)], pick(LOCATIONS));
  }

  private static String mobMessage() {
    var rng = ThreadLocalRandom.current();
    String[] templates = {
        "%s just killed me", "theres %s outside my house",
        "i just killed %s", "bro %s scared me so bad",
        "how do i fight %s", "%s is chasing me help",
        "i hate %s so much", "just got jumped by %s"
    };
    return String.format(templates[rng.nextInt(templates.length)], pick(MOBS));
  }

  private static String itemMessage() {
    var rng = ThreadLocalRandom.current();
    String[] templates = {
        "anyone got %s", "i need %s so bad", "just found %s lets go",
        "trading %s for anything", "where do i find %s",
        "finally got %s", "i lost my %s", "does anyone have extra %s"
    };
    return String.format(templates[rng.nextInt(templates.length)], pick(ITEMS));
  }

  private static String achievementMessage() {
    var rng = ThreadLocalRandom.current();
    String[] templates = {
        "just %s", "finally %s", "i %s!!", "lets go i %s",
        "after so long i %s", "bro i actually %s"
    };
    return String.format(templates[rng.nextInt(templates.length)], pick(ACHIEVEMENTS));
  }

  private static String buildMessage() {
    var rng = ThreadLocalRandom.current();
    String[] templates = {
        "im building %s", "anyone wanna help me build %s",
        "just finished %s", "should i build %s or nah",
        "my %s looks so good", "working on %s rn",
        "who wants to see my %s"
    };
    return String.format(templates[rng.nextInt(templates.length)], pick(BUILDS));
  }

  private static String activityMessage() {
    var rng = ThreadLocalRandom.current();
    String[] templates = {
        "anyone wanna go %s", "im %s rn", "whos down for %s",
        "%s is so relaxing", "i love %s", "been %s for hours",
        "is %s worth it"
    };
    return String.format(templates[rng.nextInt(templates.length)], pick(ACTIVITIES));
  }

  private static String questionMessage() {
    var rng = ThreadLocalRandom.current();
    String[] questions = {
        "whats the best way to get xp",
        "how do you guys organize your chests",
        "what should i build next",
        "is fortune or silk touch better",
        "whats your favorite biome",
        "how do i find a nether fortress",
        "does anyone know how to make a farm",
        "what enchants should i put on my armor",
        "how far is the world border",
        "is there a shopping district",
        "anyone wanna start a project together",
        "what y level for diamonds",
        "how do i get villagers to breed",
        "whats the best food source",
        "should i go to the end yet",
        "how do you make a smithing template",
        "anyone know where a trial chamber is"
    };
    return questions[rng.nextInt(questions.length)];
  }

  private static String pick(List<String> list) {
    return list.get(ThreadLocalRandom.current().nextInt(list.size()));
  }
}
