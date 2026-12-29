package xyz.eclipseisoffline.namedumper.fabric;

import com.mojang.serialization.JsonOps;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.fabricmc.fabric.api.client.command.v2.ClientCommands;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.chat.ClickEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ComponentSerialization;
import net.minecraft.network.chat.TextColor;
import net.minecraft.world.entity.EquipmentSlot;

public class NameDumperClient implements ClientModInitializer {

    @Override
    public void onInitializeClient() {
        ClientCommandRegistrationCallback.EVENT.register((dispatcher, _) -> {
            dispatcher.register(ClientCommands.literal("dumpname")
                    .executes(context -> {
                        LocalPlayer player = context.getSource().getPlayer();
                        Component itemName = player.getItemBySlot(EquipmentSlot.MAINHAND).getHoverName();

                        String json = ComponentSerialization.CODEC.encodeStart(JsonOps.INSTANCE, itemName).getOrThrow().toString();

                        Component feedback = Component.empty()
                                .append(Component.literal("Click ")
                                        .append(Component.literal("this text")
                                                .withStyle(style -> style
                                                        .withClickEvent(new ClickEvent.CopyToClipboard(json))
                                                        .withColor(TextColor.RED)))
                                        .append(" to copy the JSON item name to your clipboard.\n"))
                                .append(Component.literal("Then, go to your item definition, and paste it after the ")
                                        .append(Component.literal("\"when\": ")
                                                .withColor(TextColor.AQUA))
                                        .append(" key."));

                        context.getSource().sendFeedback(feedback);
                        return 0;
                    })
            );
        });
    }
}
