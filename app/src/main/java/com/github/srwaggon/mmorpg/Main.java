package com.github.srwaggon.mmorpg;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.github.srwaggon.mmorpg.actor.ActorFactory;
import com.github.srwaggon.mmorpg.actor.ActorSpawn;
import com.github.srwaggon.mmorpg.actor.ActorTemplate;
import com.github.srwaggon.mmorpg.actor.PlayerProfile;
import com.github.srwaggon.mmorpg.actor.PlayerService;
import com.github.srwaggon.mmorpg.actor.PlayerSessionManager;
import com.github.srwaggon.mmorpg.combat.MeleeResolver;
import com.github.srwaggon.mmorpg.combat.ProjectileSystem;
import com.github.srwaggon.mmorpg.combat.TargetingPolicy;
import com.github.srwaggon.mmorpg.faction.Faction;
import com.github.srwaggon.mmorpg.faction.FactionRegistry;
import com.github.srwaggon.mmorpg.net.GameWebSocketHandler;
import com.github.srwaggon.mmorpg.net.PacketCodec;
import com.github.srwaggon.mmorpg.persistence.ClasspathSeedLoader;
import com.github.srwaggon.mmorpg.persistence.JsonRepository;
import com.github.srwaggon.mmorpg.persistence.Repository;
import com.github.srwaggon.mmorpg.simulation.GameLoop;
import com.github.srwaggon.mmorpg.simulation.Movement;
import com.github.srwaggon.mmorpg.simulation.PeriodicTask;
import com.github.srwaggon.mmorpg.social.ChatChannel;
import com.github.srwaggon.mmorpg.social.ChatService;
import com.github.srwaggon.mmorpg.world.GameState;
import com.github.srwaggon.mmorpg.world.MapData;
import com.github.srwaggon.mmorpg.world.MapEditorService;
import com.github.srwaggon.mmorpg.world.MapGenerator;
import com.github.srwaggon.mmorpg.world.MapTransitionSystem;
import com.github.srwaggon.mmorpg.world.TilePalette;
import com.github.srwaggon.mmorpg.world.TileTemplate;

import java.nio.file.Path;
import java.time.Clock;
import java.util.Map;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;
import java.util.function.Function;
import java.util.stream.Collectors;

import io.javalin.Javalin;
import io.javalin.http.staticfiles.Location;

public class Main {

  static void main(String[] args) {
    Clock clock = Clock.systemUTC();
    Config config = Config.load();
    Path dataDirectory = Path.of(config.dataDir());
    GameState gameState = new GameState();


    Movement movement = new Movement();

    PacketCodec packetCodec = new PacketCodec();
    ObjectMapper objectMapper = new ObjectMapper().enable(SerializationFeature.INDENT_OUTPUT);
    ClasspathSeedLoader seedLoader = new ClasspathSeedLoader(objectMapper);

    Repository<ChatChannel, String> chatChannelRepository = new JsonRepository<>(objectMapper, dataDirectory, ChatChannel.class);
    seedLoader.seedIfEmpty(chatChannelRepository, ChatChannel.class, "/seed/chat");

    Repository<PlayerProfile, String> playerProfileRepository = new JsonRepository<>(objectMapper, dataDirectory, PlayerProfile.class);
    PlayerService playerService = new PlayerService(playerProfileRepository);

    Repository<Faction, String> factionRepository = new JsonRepository<>(objectMapper, dataDirectory, Faction.class);
    seedLoader.seedIfEmpty(factionRepository, Faction.class, "/seed/factions");
    FactionRegistry factionRegistry = new FactionRegistry(factionRepository);

    Repository<ActorTemplate, String> actorTemplateRepository = new JsonRepository<>(objectMapper, dataDirectory, ActorTemplate.class);
    seedLoader.seedIfEmpty(actorTemplateRepository, ActorTemplate.class, "/seed/actors");

    Repository<MapData, String> mapRepository = new JsonRepository<>(objectMapper, dataDirectory, MapData.class);
    seedLoader.seedIfEmpty(mapRepository, MapData.class, "/seed/maps");

    Repository<TileTemplate, String> tileTemplateRepository = new JsonRepository<>(objectMapper, dataDirectory, TileTemplate.class);
    seedLoader.seedIfEmpty(tileTemplateRepository, TileTemplate.class, "/seed/tiles");
    TilePalette tilePalette = new TilePalette(tileTemplateRepository.findAll());

    TargetingPolicy targetingPolicy = new TargetingPolicy(factionRegistry);
    MeleeResolver meleeResolver = new MeleeResolver(targetingPolicy);
    ProjectileSystem projectileSystem = new ProjectileSystem(targetingPolicy);

    MapEditorService mapEditorService = new MapEditorService(mapRepository, tilePalette);
    MapGenerator mapGenerator = new MapGenerator(mapRepository, tilePalette);


    ChatService chatService = new ChatService(chatChannelRepository.findAll());
    PlayerSessionManager playerSessionManager = new PlayerSessionManager(gameState, playerService, meleeResolver, mapEditorService, chatService);
    GameWebSocketHandler gameWebSocketHandler = new GameWebSocketHandler(gameState, playerSessionManager, packetCodec);
    MapTransitionSystem mapTransitionSystem = new MapTransitionSystem(mapGenerator, gameWebSocketHandler::sendMapData);

    var actorFactory = new ActorFactory(meleeResolver, targetingPolicy);

    addActorsToGameState(actorTemplateRepository, mapRepository, gameState, tilePalette, actorFactory);

    Runnable saveAllActorsRunnable = () -> playerService.saveAll(gameState);
    PeriodicTask autoSaveTask = new PeriodicTask(30_000L, clock.millis(), saveAllActorsRunnable);

    GameLoop gameLoop = new GameLoop(
        gameState,
        movement,
        projectileSystem,
        mapTransitionSystem,
        gameWebSocketHandler,
        gameWebSocketHandler::sendMapData,
        autoSaveTask,
        clock,
        config.tickRateMs()
    );

    startWebServer(config, gameWebSocketHandler);

    startScheduler(gameLoop, config.tickRateMs());

    Runtime.getRuntime().addShutdownHook(new Thread(saveAllActorsRunnable));
  }

  private static void addActorsToGameState(Repository<ActorTemplate, String> actorTemplateRepository, Repository<MapData, String> mapRepository, GameState gameState, TilePalette tilePalette, ActorFactory actorFactory) {
    Map<String, ActorTemplate> actorTemplatesById = actorTemplateRepository.findAll().stream().collect(Collectors.toMap(ActorTemplate::getId, Function.identity()));
    for (MapData mapData : mapRepository.findAll()) {
      gameState.addMap(mapData.toTileMap(tilePalette));

      for (ActorSpawn actorSpawn : mapData.getSpawns()) {
        ActorTemplate actorTemplate = actorTemplatesById.get(actorSpawn.templateId());
        if (actorTemplate == null) {
          throw new IllegalStateException("Unknown actor template '" + actorSpawn.templateId() + "' in map " + mapData.getId());
        }
        gameState.addActor(actorFactory.createFromTemplate(actorTemplate, actorSpawn, mapData.getId()));
      }
    }
  }

  private static void startScheduler(GameLoop gameLoop, int tickRateMs) {
    ScheduledExecutorService executorService = Executors.newSingleThreadScheduledExecutor();
    executorService.scheduleAtFixedRate(() -> {
      try {
        gameLoop.tick();
      } catch (Throwable throwable) {
        throwable.printStackTrace();
      }
      }, 0, tickRateMs, TimeUnit.MILLISECONDS);
  }

  private static void startWebServer(Config config, GameWebSocketHandler gameWebSocketHandler) {
    Javalin.create(javalinConfig -> {
      if (config.isDev()) {
        javalinConfig.staticFiles.add("app/src/main/resources/public", Location.EXTERNAL);
      } else {
        javalinConfig.staticFiles.add("/public", Location.CLASSPATH);
      }
      javalinConfig.routes.get("/health", ctx -> ctx.result("OK"));
      javalinConfig.routes.ws("/ws", gameWebSocketHandler::configure);
    }).start(config.port());

    System.out.printf("Server [%s] running at http://localhost:%s/%n", config.env(), config.port());
  }

}
