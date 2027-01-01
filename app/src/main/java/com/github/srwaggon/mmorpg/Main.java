package com.github.srwaggon.mmorpg;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.github.srwaggon.mmorpg.ability.AbilityCastService;
import com.github.srwaggon.mmorpg.ability.AbilityDefinition;
import com.github.srwaggon.mmorpg.ability.AbilityRegistry;
import com.github.srwaggon.mmorpg.ability.net.AbilityPacketHandlers;
import com.github.srwaggon.mmorpg.actor.ActorFactory;
import com.github.srwaggon.mmorpg.actor.ActorRecord;
import com.github.srwaggon.mmorpg.actor.ActorSerializer;
import com.github.srwaggon.mmorpg.actor.PlayerProfileRecord;
import com.github.srwaggon.mmorpg.actor.PlayerProfileSerializer;
import com.github.srwaggon.mmorpg.actor.PlayerService;
import com.github.srwaggon.mmorpg.actor.PlayerSessionManager;
import com.github.srwaggon.mmorpg.actor.RespawnSystem;
import com.github.srwaggon.mmorpg.asset.SpriteManifestService;
import com.github.srwaggon.mmorpg.chat.ChatChannel;
import com.github.srwaggon.mmorpg.chat.ChatService;
import com.github.srwaggon.mmorpg.chat.net.ChatPacketHandlers;
import com.github.srwaggon.mmorpg.command.ApplyEffectCommand;
import com.github.srwaggon.mmorpg.command.ApplyStatusCommand;
import com.github.srwaggon.mmorpg.command.CastAbilityCommand;
import com.github.srwaggon.mmorpg.command.ChatCommand;
import com.github.srwaggon.mmorpg.command.CommandChain;
import com.github.srwaggon.mmorpg.command.GiveItemCommand;
import com.github.srwaggon.mmorpg.command.HelpCommand;
import com.github.srwaggon.mmorpg.command.ListAbilitiesCommand;
import com.github.srwaggon.mmorpg.command.ListActorsCommand;
import com.github.srwaggon.mmorpg.command.ListItemsCommand;
import com.github.srwaggon.mmorpg.command.ListPropsCommand;
import com.github.srwaggon.mmorpg.command.ListStatusEffectsCommand;
import com.github.srwaggon.mmorpg.command.SpawnItemCommand;
import com.github.srwaggon.mmorpg.command.SpawnPropCommand;
import com.github.srwaggon.mmorpg.command.SummonCommand;
import com.github.srwaggon.mmorpg.command.TeleportCoordinateCommand;
import com.github.srwaggon.mmorpg.command.TeleportMapCommand;
import com.github.srwaggon.mmorpg.command.TeleportSpawnCommand;
import com.github.srwaggon.mmorpg.crafting.CraftingService;
import com.github.srwaggon.mmorpg.crafting.RecipeDefinition;
import com.github.srwaggon.mmorpg.crafting.RecipeDefinitionEditorService;
import com.github.srwaggon.mmorpg.crafting.RecipeRegistry;
import com.github.srwaggon.mmorpg.crafting.net.CraftItemInputPacket;
import com.github.srwaggon.mmorpg.crafting.net.CraftItemInputPacketHandler;
import com.github.srwaggon.mmorpg.effect.EffectApplier;
import com.github.srwaggon.mmorpg.effect.StatusEffectDefinition;
import com.github.srwaggon.mmorpg.effect.StatusEffectRegistry;
import com.github.srwaggon.mmorpg.effect.StatusEffectTickSystem;
import com.github.srwaggon.mmorpg.faction.Faction;
import com.github.srwaggon.mmorpg.faction.FactionRegistry;
import com.github.srwaggon.mmorpg.item.ItemDefinition;
import com.github.srwaggon.mmorpg.item.ItemRegistry;
import com.github.srwaggon.mmorpg.item.equipment.EquipmentSerializer;
import com.github.srwaggon.mmorpg.item.ground.GroundItemCleanupSystem;
import com.github.srwaggon.mmorpg.item.ground.GroundItemPickupService;
import com.github.srwaggon.mmorpg.item.inventory.InventoryActionService;
import com.github.srwaggon.mmorpg.item.inventory.InventorySerializer;
import com.github.srwaggon.mmorpg.item.inventory.net.InventoryPacketHandlers;
import com.github.srwaggon.mmorpg.item.loot.LootDropSpawner;
import com.github.srwaggon.mmorpg.net.DomainEventTranslator;
import com.github.srwaggon.mmorpg.net.GameWebSocketHandler;
import com.github.srwaggon.mmorpg.net.SnapshotBroadcastTask;
import com.github.srwaggon.mmorpg.net.WebSocketBroadcaster;
import com.github.srwaggon.mmorpg.net.packet.PacketCodec;
import com.github.srwaggon.mmorpg.net.packet.PacketDispatcher;
import com.github.srwaggon.mmorpg.net.session.JoinHandshakeService;
import com.github.srwaggon.mmorpg.net.session.PlayerSessionRegistry;
import com.github.srwaggon.mmorpg.persistence.ClasspathSeedLoader;
import com.github.srwaggon.mmorpg.persistence.JsonRepository;
import com.github.srwaggon.mmorpg.prop.PropDefinition;
import com.github.srwaggon.mmorpg.prop.PropDefinitionEditorService;
import com.github.srwaggon.mmorpg.prop.PropPlacementService;
import com.github.srwaggon.mmorpg.prop.PropRegistry;
import com.github.srwaggon.mmorpg.prop.PropRespawnSystem;
import com.github.srwaggon.mmorpg.prop.container.PropContainerInitializer;
import com.github.srwaggon.mmorpg.prop.container.PropContainerService;
import com.github.srwaggon.mmorpg.prop.container.net.TransferContainerItemInputPacket;
import com.github.srwaggon.mmorpg.prop.container.net.TransferContainerItemInputPacketHandler;
import com.github.srwaggon.mmorpg.prop.destruct.PropDestructibleHandler;
import com.github.srwaggon.mmorpg.prop.harvest.PropHarvestHandler;
import com.github.srwaggon.mmorpg.prop.harvest.PropToolEvaluator;
import com.github.srwaggon.mmorpg.prop.harvest.PropYieldDropper;
import com.github.srwaggon.mmorpg.prop.interaction.PropInteractionConstraintEvaluator;
import com.github.srwaggon.mmorpg.prop.interaction.PropInteractionService;
import com.github.srwaggon.mmorpg.prop.interaction.PropSessionService;
import com.github.srwaggon.mmorpg.prop.interaction.PropSessionSystem;
import com.github.srwaggon.mmorpg.prop.interaction.net.ClosePropSessionInputPacket;
import com.github.srwaggon.mmorpg.prop.interaction.net.ClosePropSessionInputPacketHandler;
import com.github.srwaggon.mmorpg.prop.interaction.net.InteractInputPacket;
import com.github.srwaggon.mmorpg.prop.interaction.net.InteractionInputPacketHandler;
import com.github.srwaggon.mmorpg.prop.lock.PropLockResolver;
import com.github.srwaggon.mmorpg.prop.net.DeletePropDefinitionInputPacket;
import com.github.srwaggon.mmorpg.prop.net.DeletePropDefinitionInputPacketHandler;
import com.github.srwaggon.mmorpg.prop.net.SetPropAutoRelockInputPacket;
import com.github.srwaggon.mmorpg.prop.net.SetPropAutoRelockInputPacketHandler;
import com.github.srwaggon.mmorpg.prop.persistence.ContainerRecord;
import com.github.srwaggon.mmorpg.prop.persistence.PropContainerPersistenceService;
import com.github.srwaggon.mmorpg.prop.trigger.PropTriggerSystem;
import com.github.srwaggon.mmorpg.simulation.combat.AttackCooldownResolver;
import com.github.srwaggon.mmorpg.simulation.combat.AttackDamageResolver;
import com.github.srwaggon.mmorpg.simulation.combat.AttackDamageTypeResolver;
import com.github.srwaggon.mmorpg.simulation.combat.AttackRangeResolver;
import com.github.srwaggon.mmorpg.simulation.combat.CombatDefeatResolver;
import com.github.srwaggon.mmorpg.simulation.combat.CombatHit;
import com.github.srwaggon.mmorpg.simulation.combat.DamageMitigationResolver;
import com.github.srwaggon.mmorpg.simulation.combat.MeleeResolver;
import com.github.srwaggon.mmorpg.simulation.combat.ProjectileSystem;
import com.github.srwaggon.mmorpg.simulation.combat.RangedAttackResolver;
import com.github.srwaggon.mmorpg.simulation.combat.TargetingPolicy;
import com.github.srwaggon.mmorpg.simulation.combat.net.CombatPacketHandlers;
import com.github.srwaggon.mmorpg.simulation.movement.Movement;
import com.github.srwaggon.mmorpg.simulation.movement.TeleportService;
import com.github.srwaggon.mmorpg.simulation.movement.net.MovementPacketHandlers;
import com.github.srwaggon.mmorpg.simulation.time.GameLoop;
import com.github.srwaggon.mmorpg.simulation.time.PeriodicTask;
import com.github.srwaggon.mmorpg.world.GameState;
import com.github.srwaggon.mmorpg.world.WorldAtlas;
import com.github.srwaggon.mmorpg.world.map.MapEditorService;
import com.github.srwaggon.mmorpg.world.map.MapGenerator;
import com.github.srwaggon.mmorpg.world.map.MapLoader;
import com.github.srwaggon.mmorpg.world.map.MapService;
import com.github.srwaggon.mmorpg.world.map.MapTransitionSystem;
import com.github.srwaggon.mmorpg.world.map.MapUnloader;
import com.github.srwaggon.mmorpg.world.map.TileMapRecord;
import com.github.srwaggon.mmorpg.world.map.net.MapEditorPacketHandlers;
import com.github.srwaggon.mmorpg.world.map.tile.TilePalette;
import com.github.srwaggon.mmorpg.world.map.tile.TileTemplate;
import com.github.srwaggon.mmorpg.world.map.tile.warp.WarpTileSystem;

import java.nio.file.Path;
import java.time.Clock;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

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

    JsonRepository<ChatChannel, String> chatChannelRepository = new JsonRepository<>(objectMapper, dataDirectory, ChatChannel.class, ChatChannel::id);
    seedLoader.seedIfEmpty(chatChannelRepository, ChatChannel.class, "/seed/chat");
    ChatService chatService = new ChatService(chatChannelRepository.findAll());

    JsonRepository<ItemDefinition, String> itemRepository = new JsonRepository<>(objectMapper, dataDirectory, ItemDefinition.class, ItemDefinition::id);
    seedLoader.seedIfEmpty(itemRepository, ItemDefinition.class, "/seed/items");
    ItemRegistry itemRegistry = new ItemRegistry(itemRepository.findAll());
    GroundItemPickupService groundItemPickupService = new GroundItemPickupService();
    EquipmentSerializer equipmentSerializer = new EquipmentSerializer();
    InventorySerializer inventorySerializer = new InventorySerializer(itemRegistry);

    SpriteManifestService spriteManifestService = new SpriteManifestService(objectMapper, config.isDev());
    spriteManifestService.getManifest(false);

    JsonRepository<Faction, String> factionRepository = new JsonRepository<>(objectMapper, dataDirectory, Faction.class, Faction::id);
    seedLoader.seedIfEmpty(factionRepository, Faction.class, "/seed/factions");
    FactionRegistry factionRegistry = new FactionRegistry(factionRepository);

    JsonRepository<PropDefinition, String> propRepository = new JsonRepository<>(objectMapper, dataDirectory, PropDefinition.class, PropDefinition::id);
    seedLoader.seedIfEmpty(propRepository, PropDefinition.class, "/seed/props");
    PropRegistry propRegistry = new PropRegistry(propRepository.findAll());
    JsonRepository<ContainerRecord, String> containerRepository = new JsonRepository<>(objectMapper, dataDirectory, ContainerRecord.class, ContainerRecord::propId);
    PropContainerPersistenceService propContainerPersistenceService = new PropContainerPersistenceService(containerRepository, inventorySerializer);
    PropContainerInitializer propContainerInitializer = new PropContainerInitializer(itemRegistry, propContainerPersistenceService);
    PropPlacementService propPlacementService = new PropPlacementService(propRegistry, propContainerInitializer);
    PropDefinitionEditorService propDefinitionEditorService = new PropDefinitionEditorService(propRepository, propRegistry, propContainerInitializer, propContainerPersistenceService);
    PropToolEvaluator toolEvaluator = new PropToolEvaluator(chatService);
    PropYieldDropper yieldDropper = new PropYieldDropper(itemRegistry);
    PropDestructibleHandler propDestructibleHandler = new PropDestructibleHandler(toolEvaluator, yieldDropper);
    PropInteractionConstraintEvaluator propInteractionConstraintEvaluator = new PropInteractionConstraintEvaluator();
    PropHarvestHandler harvestHandler = new PropHarvestHandler(toolEvaluator, yieldDropper);
    PropSessionService propSessionService = new PropSessionService(gameState);
    PropLockResolver propLockResolver = new PropLockResolver(chatService);
    PropInteractionService propInteractionService = new PropInteractionService(propInteractionConstraintEvaluator, chatService, harvestHandler, propDestructibleHandler, propSessionService, propLockResolver);
    PropContainerService propContainerService = new PropContainerService(propInteractionConstraintEvaluator, propSessionService, propContainerPersistenceService);

    InventoryActionService inventoryActionService = new InventoryActionService(propPlacementService, propLockResolver, propInteractionConstraintEvaluator, chatService);

    JsonRepository<RecipeDefinition, String> recipeRepository = new JsonRepository<>(objectMapper, dataDirectory, RecipeDefinition.class, RecipeDefinition::id);
    seedLoader.seedIfEmpty(recipeRepository, RecipeDefinition.class, "/seed/recipes");
    RecipeRegistry recipeRegistry = new RecipeRegistry(recipeRepository.findAll());
    RecipeDefinitionEditorService recipeDefinitionEditorService = new RecipeDefinitionEditorService(recipeRepository, recipeRegistry, itemRegistry, chatService);
    CraftingService craftingService = new CraftingService(recipeRegistry, itemRegistry, propInteractionConstraintEvaluator, chatService, clock);

    JsonRepository<StatusEffectDefinition, String> statusEffectRepository = new JsonRepository<>(objectMapper, dataDirectory, StatusEffectDefinition.class, StatusEffectDefinition::id);
    seedLoader.seedIfEmpty(statusEffectRepository, StatusEffectDefinition.class, "/seed/status_effects");
    StatusEffectRegistry statusEffectRegistry = new StatusEffectRegistry(statusEffectRepository.findAll());

    LootDropSpawner lootDropSpawner = new LootDropSpawner(itemRegistry);
    AttackCooldownResolver attackCooldownResolver = new AttackCooldownResolver();
    AttackRangeResolver attackRangeResolver = new AttackRangeResolver();
    AttackDamageTypeResolver attackDamageTypeResolver = new AttackDamageTypeResolver();
    AttackDamageResolver attackDamageResolver = new AttackDamageResolver();
    DamageMitigationResolver damageMitigationResolver = new DamageMitigationResolver();
    TargetingPolicy targetingPolicy = new TargetingPolicy(factionRegistry);
    CombatDefeatResolver combatDefeatResolver = new CombatDefeatResolver(lootDropSpawner);
    CombatHit combatHit = new CombatHit(attackCooldownResolver, damageMitigationResolver, combatDefeatResolver);
    MeleeResolver meleeResolver = new MeleeResolver(targetingPolicy, attackCooldownResolver, attackDamageTypeResolver, attackDamageResolver, attackRangeResolver, propDestructibleHandler, combatHit);
    RangedAttackResolver rangedAttackResolver = new RangedAttackResolver(attackCooldownResolver, attackDamageResolver, attackDamageTypeResolver, attackRangeResolver);
    EffectApplier effectApplier = new EffectApplier(combatHit, propPlacementService, statusEffectRegistry);
    ProjectileSystem projectileSystem = new ProjectileSystem(targetingPolicy, combatHit, effectApplier);

    JsonRepository<AbilityDefinition, String> abilityRepository = new JsonRepository<>(objectMapper, dataDirectory, AbilityDefinition.class, AbilityDefinition::id);
    seedLoader.seedIfEmpty(abilityRepository, AbilityDefinition.class, "/seed/abilities");
    AbilityRegistry abilityRegistry = new AbilityRegistry(abilityRepository.findAll());
    AbilityCastService abilityCastService = new AbilityCastService(abilityRegistry, effectApplier, targetingPolicy);

    JsonRepository<ActorRecord, String> actorRepository = new JsonRepository<>(objectMapper, dataDirectory, ActorRecord.class, ActorRecord::id);
    seedLoader.seedIfEmpty(actorRepository, ActorRecord.class, "/seed/actors");
    ActorSerializer actorSerializer = new ActorSerializer(itemRegistry);
    ActorFactory actorFactory = new ActorFactory(actorSerializer, targetingPolicy, attackRangeResolver, meleeResolver, rangedAttackResolver, attackCooldownResolver);

    JsonRepository<TileTemplate, String> tileTemplateRepository = new JsonRepository<>(objectMapper, dataDirectory, TileTemplate.class, TileTemplate::id);
    seedLoader.seedIfEmpty(tileTemplateRepository, TileTemplate.class, "/seed/tiles");
    TilePalette tilePalette = new TilePalette(tileTemplateRepository.findAll());

    JsonRepository<TileMapRecord, String> tileMapRepository = new JsonRepository<>(objectMapper, dataDirectory, TileMapRecord.class, TileMapRecord::id);
    seedLoader.seedIfEmpty(tileMapRepository, TileMapRecord.class, "/seed/maps");
    MapService mapService = new MapService(tileMapRepository);

    WorldAtlas worldAtlas = new WorldAtlas();
    worldAtlas.indexAll(tileMapRepository);

    MapEditorService mapEditorService = new MapEditorService(mapService, actorRepository, actorFactory, propRegistry, propContainerInitializer, propContainerPersistenceService);
    MapGenerator mapGenerator = new MapGenerator(mapService, tileMapRepository, worldAtlas);
    MapTransitionSystem mapTransitionSystem = new MapTransitionSystem(mapGenerator);
    TeleportService teleportService = new TeleportService(mapGenerator, clock);
    WarpTileSystem warpTileSystem = new WarpTileSystem(teleportService);
    RespawnSystem respawnSystem = new RespawnSystem(teleportService);

    List<ChatCommand> registeredCommands = new ArrayList<>();
    registeredCommands.addAll(List.of(
        new ApplyEffectCommand(effectApplier, chatService, clock),
        new ApplyStatusCommand(statusEffectRegistry, effectApplier, chatService, clock),
        new CastAbilityCommand(abilityRegistry, abilityCastService, chatService, clock),
        new GiveItemCommand(itemRegistry, chatService, clock),
        new HelpCommand(() -> registeredCommands, chatService),
        new ListAbilitiesCommand(abilityRegistry, chatService),
        new ListActorsCommand(actorRepository, chatService),
        new ListItemsCommand(itemRegistry, chatService),
        new ListPropsCommand(propRegistry, chatService),
        new ListStatusEffectsCommand(statusEffectRegistry, chatService),
        new SpawnItemCommand(itemRegistry, chatService, clock),
        new SpawnPropCommand(propRegistry, propPlacementService, chatService, clock),
        new SummonCommand(teleportService, chatService),
        new TeleportCoordinateCommand(teleportService, chatService),
        new TeleportMapCommand(teleportService, chatService),
        new TeleportSpawnCommand(teleportService, chatService)
    ));

    CommandChain commandChain = new CommandChain(chatService, registeredCommands);

    JsonRepository<PlayerProfileRecord, String> playerProfileRepository = new JsonRepository<>(objectMapper, dataDirectory, PlayerProfileRecord.class, PlayerProfileRecord::getId);
    PlayerProfileSerializer playerProfileSerializer = new PlayerProfileSerializer(equipmentSerializer, inventorySerializer);
    PlayerService playerService = new PlayerService(playerProfileRepository, playerProfileSerializer);

    PacketDispatcher.Builder packetDispatcherBuilder = PacketDispatcher.builder();
    ChatPacketHandlers.registerAll(packetDispatcherBuilder, commandChain, chatService);
    CombatPacketHandlers.registerAll(packetDispatcherBuilder, meleeResolver, rangedAttackResolver);
    InventoryPacketHandlers.registerAll(packetDispatcherBuilder, groundItemPickupService, inventoryActionService);
    MapEditorPacketHandlers.registerAll(packetDispatcherBuilder, mapEditorService, propDefinitionEditorService, recipeDefinitionEditorService);
    MovementPacketHandlers.registerAll(packetDispatcherBuilder);
    packetDispatcherBuilder.register(DeletePropDefinitionInputPacket.class, new DeletePropDefinitionInputPacketHandler(propDefinitionEditorService));
    packetDispatcherBuilder.register(InteractInputPacket.class, new InteractionInputPacketHandler(propInteractionService));
    packetDispatcherBuilder.register(ClosePropSessionInputPacket.class, new ClosePropSessionInputPacketHandler(propSessionService));
    packetDispatcherBuilder.register(TransferContainerItemInputPacket.class, new TransferContainerItemInputPacketHandler(propContainerService));
    packetDispatcherBuilder.register(CraftItemInputPacket.class, new CraftItemInputPacketHandler(craftingService));
    packetDispatcherBuilder.register(SetPropAutoRelockInputPacket.class, new SetPropAutoRelockInputPacketHandler(propSessionService));
    AbilityPacketHandlers.registerAll(packetDispatcherBuilder, abilityCastService);
    PacketDispatcher packetDispatcher = packetDispatcherBuilder.build();

    PlayerSessionManager playerSessionManager = new PlayerSessionManager(gameState, playerService, chatService, packetDispatcher, clock);
    PlayerSessionRegistry playerSessionRegistry = new PlayerSessionRegistry(packetCodec);
    JoinHandshakeService joinHandshakeService = new JoinHandshakeService(
        playerSessionRegistry,
        actorRepository,
        propRegistry,
        itemRegistry,
        recipeRegistry,
        abilityRegistry
      );
    GameWebSocketHandler gameWebSocketHandler = new GameWebSocketHandler(
        playerSessionManager,
        playerSessionRegistry,
        joinHandshakeService,
        packetCodec
    );
    WebSocketBroadcaster webSocketBroadcaster = new WebSocketBroadcaster(
        playerSessionRegistry,
        gameState,
        packetCodec
    );

    MapLoader mapLoader = new MapLoader(actorRepository, tileMapRepository, tilePalette, actorFactory, worldAtlas, propRegistry, propContainerInitializer);
    gameState.setMapFaultHandler(mapId -> mapLoader.loadMap(gameState, mapId));

    MapUnloader mapUnloader = new MapUnloader(List.of(propContainerPersistenceService::saveMapContainers), 60_000L);

    DomainEventTranslator domainEventTranslator = new DomainEventTranslator(itemRegistry);

    GameLoop gameLoop = new GameLoop(
        gameState,
        clock,
        config.tickRateMs()
    )
        .addTask((state, deltaSeconds, nowMs) -> respawnSystem.update(state, nowMs))
        .addTask((state, deltaSeconds, nowMs) -> state.actors().forEach(actor -> actor.updateController(state, nowMs)))
        .addTask((state, deltaSeconds, nowMs) -> movement.apply(state, deltaSeconds))
        .addTask(projectileSystem::update)
        .addTask((state, deltaSeconds, nowMs) -> mapTransitionSystem.processTransition(state))
        .addTask((state, deltaSeconds, nowMs) -> warpTileSystem.update(state))
        .addTask(new PeriodicTask(30_000L, clock.millis(), (state, delta, nowMs) -> playerService.saveAll(gameState)))
        .addTask(new PeriodicTask(10_000L, clock.millis(), (state, delta, nowMs) -> mapUnloader.unloadIdleMaps(state, nowMs)))
        .addTask(new GroundItemCleanupSystem())
        .addTask(new PropRespawnSystem(propContainerInitializer))
        .addTask(new PropTriggerSystem(chatService, effectApplier, targetingPolicy))
        .addTask(new StatusEffectTickSystem(effectApplier))
        .addTask(new PropSessionSystem(propInteractionConstraintEvaluator, propSessionService))
        .addTask(new SnapshotBroadcastTask(webSocketBroadcaster, domainEventTranslator));

    startWebServer(config, gameWebSocketHandler, spriteManifestService);

    startScheduler(gameLoop, config.tickRateMs());

    Runtime.getRuntime().addShutdownHook(new Thread(() -> {
      playerService.saveAll(gameState);
      propContainerPersistenceService.saveAll(gameState);
    }));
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

  private static void startWebServer(
      Config config,
      GameWebSocketHandler gameWebSocketHandler,
      SpriteManifestService spriteManifestService
  ) {
    Javalin.create(javalinConfig -> {
      javalinConfig.jetty.modifyWebSocketServletFactory(factory ->
          factory.setIdleTimeout(Duration.ofMinutes(2)));
      if (config.isDev()) {
        javalinConfig.staticFiles.add("app/src/main/resources/public", Location.EXTERNAL);
      } else {
        javalinConfig.staticFiles.add("/public", Location.CLASSPATH);
      }
      javalinConfig.routes.get("/health", ctx -> ctx.result("OK"));
      javalinConfig.routes.get("/api/sprites/manifest", ctx -> {
        boolean forceRefresh = "true".equalsIgnoreCase(ctx.queryParam("refresh"));
        ctx.json(spriteManifestService.getManifest(forceRefresh));
      });
      javalinConfig.routes.ws("/ws", gameWebSocketHandler::configure);
    }).start(config.port());

    System.out.printf("Server [%s] running at http://localhost:%s/%n", config.env(), config.port());
  }

}
