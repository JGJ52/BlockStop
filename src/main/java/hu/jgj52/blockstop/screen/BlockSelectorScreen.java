package hu.jgj52.blockstop.screen;

import com.google.gson.Gson;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import hu.jgj52.blockstop.Blockstop;
import hu.jgj52.blockstop.client.BlockstopClient;
import net.minecraft.client.Minecraft;
//? >= 26.1.2 {
/*import net.minecraft.client.gui.GuiGraphicsExtractor;
*///? } else {
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
//? }
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
//? >= 1.21.8 {
/*import net.minecraft.client.gui.components.ItemDisplayWidget;
*///? }
import net.minecraft.client.gui.components.StringWidget;
import net.minecraft.client.gui.screens.Screen;

//? >= 1.21.10 {
/*import org.jetbrains.annotations.NotNull;
import net.minecraft.client.input.MouseButtonEvent;
*///? }
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import org.jetbrains.annotations.NotNull;

import java.io.FileOutputStream;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;

public class BlockSelectorScreen extends Screen {
    private static final Minecraft mc = Minecraft.getInstance();
    private static final Gson gson = new Gson();
    private final Screen parent;
    private final StringWidget title;
    private final EditBox search;
    private final Button selected;
    private record block(
            //? >= 1.21.8 {
            /*ItemDisplayWidget idw,
            *///? } else {
            Block block,
            AtomicInteger y,
            //? }
            StringWidget sw,
            Component name,
            AtomicBoolean selected,
            String id
    ) {
        private int y(BlockSelectorScreen screen) {
            return sw.getY() - screen.getFont().lineHeight / 2;
        }
    }
    private final List<block> blocks = new ArrayList<>();
    private int heightOffset = 0;
    private int scrollOffset = 0;
    private boolean first = true;
    private String keyword = "";
    private block hoveredBlock = null;
    private final int addition = 4;
    private enum whatToShow {
        ALL,
        SELECTED,
        UNSELECTED
    }
    private whatToShow selectedOnly = whatToShow.ALL;

    @Override
    public @NotNull Font getFont() {
        return mc.font;
    }

    public BlockSelectorScreen(Screen parent) {
        super(Component.empty());
        this.parent = parent;
        Component title = Component.translatable("blockstop.selector.title");
        int titleWidth = getFont().width(title);
        this.title = new StringWidget(
                0,
                0,
                titleWidth,
                getFont().lineHeight,
                title,
                getFont()
        );

        search = new EditBox(
                getFont(),
                0,
                0,
                0,
                20,
                Component.empty()
        );
        search.setHint(Component.translatable("blockstop.selector.search"));
        search.setResponder(s -> {
            keyword = s;
            init();
        });

        for (Block block : BuiltInRegistries.BLOCK) {
            if (List.of(
                    Blocks.AIR,
                    Blocks.CAVE_AIR,
                    Blocks.VOID_AIR,
                    Blocks.WATER,
                    Blocks.LAVA
            ).contains(block)) continue;
            Component name = Component.translatable(block.getDescriptionId());

            //? >= 1.21.8 {
            /*ItemDisplayWidget idw = new ItemDisplayWidget(
                    mc,
                    0,
                    0,
                    16,
                    16,
                    name,
                    block.asItem().getDefaultInstance(),
                    false,
                    true
            );
            idw.active = false;
            *///? }

            StringWidget sw = new StringWidget(
                    0,
                    0,
                    getFont().width(name),
                    getFont().lineHeight,
                    name,
                    getFont()
            );

            blocks.add(new block(
                    //? >= 1.21.8 {
                    /*idw,
                    *///? } else {
                    block,
                    new AtomicInteger(0),
                    //? }
                    sw,
                    name,
                    new AtomicBoolean(BlockstopClient.blocks.asList().stream().map(JsonElement::getAsString).toList().contains(block.getDescriptionId())),
                    block.getDescriptionId()
                )
            );
        }

        selected = Button.builder(
                Component.translatable("blockstop.selector.only." + selectedOnly.name().toLowerCase()),
                button -> {
                    whatToShow[] what = whatToShow.values();
                    selectedOnly = what[(selectedOnly.ordinal() + 1) % what.length];
                    button.setMessage(Component.translatable("blockstop.selector.only." + selectedOnly.name().toLowerCase()));
                    init();
                    scrollOffset = 0;
                }
        ).pos(10, 10)
        .size(150, 20).build();
    }

    private void addBox(
            //? >= 26.1.2 {
            /*GuiGraphicsExtractor graphics,
            *///? } else {
            GuiGraphics graphics,
            //? }
            int color,
            block block
    ) {
        int x1 = (width - 16) / 3 - addition;
        int y1 = block.y(this) - addition;
        int x2 = (width + 8) / 3 * 2 + addition;
        int y2 = block.y(this) + 16 + addition;

        if (y1 > height && y2 > height) return;

        graphics.fill(x1 + 1, y1, x2 - 1, y1 + 1, color);
        graphics.fill(x1 + 1, y2 - 1, x2 - 1, y2, color);
        graphics.fill(x1, y1, x1 + 1, y2, color);
        graphics.fill(x2 - 1, y1, x2, y2, color);
    }

    @Override
    protected void init() {
        if (first) {
            first = false;
            addRenderableWidget(title);

            addRenderableWidget(search);

            for (block block : blocks) {
                //? >= 1.21.8 {
                /*addRenderableWidget(block.idw);
                *///? }

                addRenderableWidget(block.sw);
            }

            addRenderableOnly((graphics, mouseX, mouseY, partialTick) -> {
                if (hoveredBlock != null) addBox(graphics, 0x80FFFFFF, hoveredBlock);

                for (block block : blocks) {
                    //? <= 1.21.5 {
                    if (
                            !(!keyword.isBlank() && !block.name.getString().toLowerCase().contains(keyword.toLowerCase()))
                                    &&
                            !(selectedOnly == whatToShow.SELECTED && !block.selected.get())
                                    &&
                            !(selectedOnly == whatToShow.UNSELECTED && block.selected.get())
                    ) {
                        graphics.renderItem(
                                block.block.asItem().getDefaultInstance(),
                                (width - 16) / 3,
                                block.y.get()
                        );
                    }
                    //? }
                    if (
                            !block.selected.get()
                                    ||
                            selectedOnly == whatToShow.UNSELECTED
                                    ||
                            (!keyword.isBlank() && !block.name.getString().toLowerCase().contains(keyword.toLowerCase()))
                    ) continue;

                    addBox(graphics, 0xFFFFFFFF, block);
                }
            });

            addRenderableWidget(selected);
        }
        title.setX((width - title.getWidth()) / 2);
        title.setY(height / 12 + scrollOffset);

        search.setX(width / 3);
        search.setY(height / 9 + scrollOffset);
        search.setWidth(width / 3 * 2 - width / 3);

        heightOffset = 0;
        for (block block : blocks) {
            if (
                    (!keyword.isBlank() && !block.name.getString().toLowerCase().contains(keyword.toLowerCase()))
                            || // best formatting here
                    (selectedOnly == whatToShow.SELECTED && !block.selected.get())
                            ||
                    (selectedOnly == whatToShow.UNSELECTED && block.selected.get())
            ) {
                //? >= 1.21.8 {
                /*block.idw.visible = false;
                *///? }
                block.sw.visible = false;
                continue;
            } else {
                //? >= 1.21.8 {
                /*block.idw.visible = true;
                 *///? }
                block.sw.visible = true;
            }

            //? >= 1.21.8 {
            /*block.idw.setX((width - 16) / 3);
            block.idw.setY(search.getY() + 12 + heightOffset + scrollOffset);
            *///? }
            block.y.set(search.getY() + 40 + heightOffset + scrollOffset);

            block.sw.setX((width - 16) / 3 + 20);
            block.sw.setY(search.getY() + 40 + heightOffset + scrollOffset + getFont().lineHeight / 2);

            heightOffset += 28;
        }
    }

    @Override
    //? >= 1.21.11 {
    /*public void resize(int width, int height) {
        super.resize(width, height);
    *///? } else {
    public void resize(Minecraft minecraft, int width, int height) {
        super.resize(minecraft, width, height);
    //? }
        first = true;
        init();
    }

    @Override
    public boolean mouseScrolled(double x, double y, double scrollX, double scrollY) {
        int maxScroll = Math.max(0, heightOffset - (height - (height / 6)));

        int will = scrollOffset + (int) (scrollY * 100);

        if (will > 0) {
            will = 0;
        }

        if (-will > maxScroll) {
            will = -maxScroll;
        }

        scrollOffset = will;

        init();

        return true;
    }

    @Override
    public void onClose() {
        mc.setScreen(parent);
    }

    @Override
    //? >= 1.21.10 {
    /*public boolean mouseClicked(@NotNull MouseButtonEvent event, boolean doubleClick) {
        double x = event.x();
        double y = event.y();
    *///? } else {
    public boolean mouseClicked(double x, double y, int doubleClick) {
    //? }
        search.setFocused(search.isMouseOver(x, y));
        selected.setFocused(selected.isMouseOver(x, y));

        for (block block : blocks) {
            if (!block.sw.visible) continue;

            if (
                    x >= (double) (width - 16) / 3 - addition &&
                            x <= (double) (width + 8) / 3 * 2 + addition &&
                            y >= block.y(this) - addition &&
                            y <= block.y(this) + 16 + addition
            ) {
                block.selected.set(!block.selected.get());
                if (selectedOnly != whatToShow.ALL) {
                    init();
                    mouseMoved(x, y);
                }
                JsonArray array = new JsonArray();
                for (block b : blocks) {
                    if (!b.selected.get()) continue;
                    array.add(b.id);
                }
                BlockstopClient.blocks = array;
                CompletableFuture.runAsync(() -> {
                    try (FileOutputStream fos = new FileOutputStream(Blockstop.config)) {
                        fos.write(gson.toJson(array).getBytes());
                    } catch (IOException e) {
                        throw new RuntimeException(e);
                    }
                });
                break;
            }
        }
        //? >= 1.21.10 {
        /*return super.mouseClicked(event, doubleClick);
        *///? } else {
        return super.mouseClicked(x, y, doubleClick);
        //? }
    }

    @Override
    public void mouseMoved(double mouseX, double mouseY) {
        hoveredBlock = null;

        for (block block : blocks) {
            if (!block.sw.visible) continue;

            if (
                    mouseX >= (double) (width - 16) / 3 - addition &&
                            mouseX <= (double) (width + 8) / 3 * 2 + addition &&
                            mouseY >= block.y(this) - addition &&
                            mouseY <= block.y(this) + 16 + addition
            ) {
                hoveredBlock = block;
                break;
            }
        }

        super.mouseMoved(mouseX, mouseY);
    }
}
