package com.example.symulator;

import net.fabricmc.fabric.api.client.item.v1.ItemTooltipCallback;
import net.minecraft.item.Items;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;

import java.util.List;

public final class Opis {
    public static void register() {
        ItemTooltipCallback.EVENT.register((stack, context, type, lines) -> {
            if (!stack.isOf(Items.POINTED_DRIPSTONE)) return;
            lines.addAll(Math.min(1, lines.size()), List.of(
                    linia("Jest to przedmiot zdobyty z", Formatting.GRAY),
                    linia("wydarzenia wakacyjnego 2024!", Formatting.WHITE),
                    Text.empty(),
                    linia("Wystrzeliwuje magiczny pocisk,", Formatting.GRAY),
                    linia("który niszczy zbroję oraz zadaje", Formatting.GRAY),
                    linia("obrażenia w miejscu wybuchu.", Formatting.GRAY)));
        });
    }

    private static Text linia(String tekst, Formatting kolor) {
        return Text.literal(" » ").formatted(Formatting.DARK_GRAY)
                .append(Text.literal(tekst).formatted(kolor));
    }
}
