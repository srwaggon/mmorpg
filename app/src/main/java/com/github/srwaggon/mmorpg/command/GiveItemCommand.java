package com.github.srwaggon.mmorpg.command;

import com.github.srwaggon.mmorpg.actor.Actor;
import com.github.srwaggon.mmorpg.item.ItemDefinition;
import com.github.srwaggon.mmorpg.item.ItemRegistry;
import com.github.srwaggon.mmorpg.social.ChatService;
import com.github.srwaggon.mmorpg.world.GameState;

import java.time.Clock;
import java.util.List;
import java.util.Optional;

public class GiveItemCommand implements ChatCommand {

  private static final CommandMetadata METADATA = new CommandMetadata(
      "give",
      "Usage: /give [player] <itemId> [quantity]",
      "Give an item to yourself or another player."
  );

  private final ItemRegistry itemRegistry;
  private final ChatService chatService;
  private final Clock clock;

  public GiveItemCommand(ItemRegistry itemRegistry, ChatService chatService, Clock clock) {
    this.itemRegistry = itemRegistry;
    this.chatService = chatService;
    this.clock = clock;
  }

  @Override
  public CommandMetadata metadata() {
    return METADATA;
  }

  @Override
  public boolean tryExecute(CommandInvocation invocation) {
    if (!METADATA.matches(invocation.commandName())) {
      return false;
    }

    GameState gameState = invocation.gameState();
    Actor sender = invocation.sender();
    List<String> rawArguments = invocation.arguments();

    if (rawArguments.isEmpty()) {
      chatService.sendSystemToActor(gameState, sender, METADATA.usage());
      return true;
    }

    var resolved = TeleportCommandParser.resolveSubject(gameState, sender, rawArguments);
    Actor recipient = resolved.subject();
    List<String> args = resolved.remainingArgs();

    if (args.isEmpty() || args.size() > 2) {
      chatService.sendSystemToActor(gameState, sender, METADATA.usage());
      return true;
    }

    String itemId = args.get(0);
    Optional<ItemDefinition> itemOptional = itemRegistry.findById(itemId);
    if (itemOptional.isEmpty()) {
      chatService.sendSystemToActor(gameState, sender, "Unknown item '" + itemId + "'.");
      return true;
    }

    int quantity = 1;
    if (args.size() == 2) {
      quantity = ItemCommandSupport.parsePositiveQuantity(args.get(1));
      if (quantity < 1) {
        chatService.sendSystemToActor(gameState, sender, "Quantity must be a positive integer.");
        return true;
      }
    }

    ItemDefinition item = itemOptional.get();
    int leftoverQuantity = recipient.inventory.addItem(item, quantity);
    int addedToInventory = quantity - leftoverQuantity;
    if (addedToInventory > 0) {
      recipient.inventoryDirty = true;
    }

    if (leftoverQuantity > 0 && recipient.mapId != null) {
      ItemCommandSupport.spawnGroundStacksBeneath(
          gameState,
          recipient,
          item,
          leftoverQuantity,
          clock.millis()
      );
    }

    sendConfirmation(gameState, sender, recipient, item, quantity, leftoverQuantity);
    return true;
  }

  private void sendConfirmation(
      GameState gameState,
      Actor sender,
      Actor recipient,
      ItemDefinition item,
      int totalQuantity,
      int droppedQuantity
  ) {
    String overflowSuffix = droppedQuantity > 0
        ? " (" + droppedQuantity + " dropped at feet — inventory full)"
        : "";

    if (recipient.id.equals(sender.id)) {
      chatService.sendSystemToActor(
          gameState,
          sender,
          "Gave yourself " + totalQuantity + "x " + item.displayName() + overflowSuffix + "."
      );
    } else {
      chatService.sendSystemToActor(
          gameState,
          sender,
          "Gave " + totalQuantity + "x " + item.displayName() + " to " + recipient.name + overflowSuffix + "."
      );
      chatService.sendSystemToActor(
          gameState,
          recipient,
          "Received " + totalQuantity + "x " + item.displayName() + " from " + sender.name + overflowSuffix + "."
      );
    }
  }
}
