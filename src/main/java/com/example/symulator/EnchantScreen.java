package com.example.symulator;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.SliderWidget;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.registry.tag.ItemTags;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;

import java.util.ArrayList;
import java.util.List;

public class EnchantScreen extends Screen {
    private static final int W = 176, H = 186, MIN = -16, MAX = 60;

    private ItemStack sword = ItemStack.EMPTY;
    private int chosen = 0;        // wartosc z suwaka
    private Integer applied = null; // wartosc po kliknieciu "Zaczaruj"
    private int left, top;

    public EnchantScreen() {
        super(Text.literal("Zaczarowanie [SYMULACJA]"));
    }

    @Override
    protected void init() {
        left = (width - W) / 2;
        top = Math.max(2, (height - H - 24) / 2);
        double start = (chosen - MIN) / (double) (MAX - MIN);
        addDrawableChild(new SliderWidget(left, top + H + 4, W, 20, label(), start) {
            @Override
            protected void updateMessage() {
                setMessage(label());
            }

            @Override
            protected void applyValue() {
                chosen = MIN + (int) Math.round(value * (MAX - MIN));
            }
        });
    }

    private Text label() {
        return Text.literal("Procent: " + chosen + "%");
    }

    @Override
    public void render(DrawContext ctx, int mx, int my, float delta) {
        super.render(ctx, mx, my, delta);
        ctx.fill(left, top, left + W, top + H, 0xFFC6C6C6);
        ctx.drawText(textRenderer, title, left + 8, top + 6, 0xFF404040, false);
        ctx.drawText(textRenderer, Text.literal("Ekwipunek"), left + 8, top + 92, 0xFF404040, false);

        List<Text> tooltip = null;
        for (int row = 0; row < 4; row++) {
            for (int col = 0; col < 9; col++) {
                int x = left + 8 + col * 18, y = top + 18 + row * 18;
                ItemStack stack = ItemStack.EMPTY;
                if (row == 1 && col == 2) stack = new ItemStack(Items.AMETHYST_SHARD);
                if (row == 1 && col == 4) stack = sword.isEmpty() ? new ItemStack(Items.PAPER) : sword;
                if (row == 1 && col == 6) stack = new ItemStack(Items.RED_DYE);
                if (row == 3 && col == 0) stack = new ItemStack(Items.OAK_SIGN);
                if (row == 3 && col == 4) stack = new ItemStack(Items.BARRIER);
                if (slot(ctx, stack, x, y, mx, my) && !stack.isEmpty()) tooltip = tooltipFor(row, col);
            }
        }
        for (int i = 0; i < 36; i++) {
            ItemStack stack = client.player.getInventory().getStack(i);
            if (slot(ctx, stack, invX(i), invY(i), mx, my) && !stack.isEmpty()) {
                tooltip = Screen.getTooltipFromItem(client, stack);
            }
        }
        if (tooltip != null) ctx.drawTooltip(textRenderer, tooltip, mx, my);
    }

    private int invX(int i) {
        return left + 8 + (i % 9) * 18;
    }

    private int invY(int i) {
        return i < 9 ? top + 162 : top + 104 + (i / 9 - 1) * 18;
    }

    private boolean over(double mx, double my, int x, int y) {
        return mx >= x - 1 && mx < x + 17 && my >= y - 1 && my < y + 17;
    }

    private boolean slot(DrawContext ctx, ItemStack stack, int x, int y, int mx, int my) {
        boolean hover = over(mx, my, x, y);
        ctx.fill(x - 1, y - 1, x + 17, y + 17, 0xFFFFFFFF);
        ctx.fill(x - 1, y - 1, x + 16, y + 16, 0xFF373737);
        ctx.fill(x, y, x + 16, y + 16, hover ? 0xFFC5C5C5 : 0xFF8B8B8B);
        if (!stack.isEmpty()) {
            ctx.drawItem(stack, x, y);
            ctx.drawStackOverlay(textRenderer, stack, x, y);
        }
        return hover;
    }

    private static Text line(String s, Formatting color) {
        return Text.literal(s).formatted(color);
    }

    private List<Text> tooltipFor(int row, int col) {
        List<Text> t = new ArrayList<>();
        if (row == 1 && col == 2) {
            t.add(line("Zaczaruj przedmiot", Formatting.DARK_AQUA));
            t.add(Text.empty());
            if (applied != null) {
                t.add(line("» Ostatnie wylosowane bonusy:", Formatting.GRAY));
                t.add(line(" • Dodatkowe obrażenia " + applied + "%", Formatting.RED));
                t.add(Text.empty());
            }
            t.add(line("To tylko symulacja - nic nie kosztuje.", Formatting.GRAY));
            t.add(line(sword.isEmpty() ? "» Najpierw wybierz miecz!" : "» Kliknij, aby zaczarować!", Formatting.GRAY));
        } else if (row == 1 && col == 4) {
            if (sword.isEmpty()) {
                t.add(line("WYBIERZ PRZEDMIOT!", Formatting.GOLD));
                t.add(line("» Kliknij miecz w ekwipunku, który", Formatting.GRAY));
                t.add(line("» chciałbyś zaczarować!", Formatting.GRAY));
            } else {
                t.addAll(Screen.getTooltipFromItem(client, sword));
                t.removeIf(x -> x.getString().contains("Dodatkowe obrażenia"));
                if (applied != null) t.add(1, line("Dodatkowe obrażenia " + applied + "%", Formatting.RED));
            }
        } else if (row == 1 && col == 6) {
            t.add(line("Zamknij!", Formatting.RED));
        } else if (row == 3 && col == 0) {
            t.add(line("Możliwe bonusy zbroi", Formatting.GREEN));
            for (String s : new String[]{"Odporność na miecze 1-5%", "Odporność na potwory 1-10%",
                    "Odporność na eventówki 1-6%", "Odporność na strzały 1-10%",
                    "Wytrzymałość zbroi 1-25%", "Szansa na odbicie ciosu 1-3%",
                    "Wydłużenie czasu mikstur 1-20%", "Odporność na dripstone 1-7%",
                    "Odporność od upadku 1-20%", "Odporność na wybuchy 1-8%"}) {
                t.add(line(" • " + s, Formatting.GRAY));
            }
        } else {
            t.add(line("Wyjmij miecz", Formatting.RED));
        }
        return t;
    }

    @Override
    public boolean mouseClicked(double mx, double my, int button) {
        if (button == 0) {
            if (over(mx, my, left + 44, top + 36) && !sword.isEmpty()) {
                applied = chosen;
                return true;
            }
            if (over(mx, my, left + 116, top + 36)) {
                close();
                return true;
            }
            if (over(mx, my, left + 80, top + 72)) {
                sword = ItemStack.EMPTY;
                applied = null;
                return true;
            }
            for (int i = 0; i < 36; i++) {
                ItemStack stack = client.player.getInventory().getStack(i);
                if (over(mx, my, invX(i), invY(i)) && stack.isIn(ItemTags.SWORDS)) {
                    sword = stack.copy(); // tylko kopia, prawdziwy miecz zostaje
                    applied = null;
                    return true;
                }
            }
        }
        return super.mouseClicked(mx, my, button);
    }

    @Override
    public boolean shouldPause() {
        return false;
    }
}
