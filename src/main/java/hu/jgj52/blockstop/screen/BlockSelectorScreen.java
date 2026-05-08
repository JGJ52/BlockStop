package hu.jgj52.blockstop.screen;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.components.ItemDisplayWidget;
import net.minecraft.client.gui.components.StringWidget;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import org.jspecify.annotations.NonNull;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class BlockSelectorScreen extends Screen {
    private static final Minecraft mc = Minecraft.getInstance();
    private final Screen parent;
    private final StringWidget title;
    private final EditBox search;
    private record block(ItemDisplayWidget idw, StringWidget sw, Component name) {}
    private final Map<Block, block> blocks = new LinkedHashMap<>();
    private int heightOffset = 0;
    private int scrollOffset = 0;
    private boolean first = true;
    private String keyword = "";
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
                    Blocks.VOID_AIR
            ).contains(block)) continue;
            Component name = Component.translatable(block.getDescriptionId());

            ItemDisplayWidget idw = new ItemDisplayWidget(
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

            StringWidget sw = new StringWidget(
                    0,
                    0,
                    getFont().width(name),
                    getFont().lineHeight,
                    name,
                    getFont()
            );

            blocks.put(block, new block(idw, sw, name));
        }
    }

    @Override
    protected void init() {
        if (first) {
            first = false;
            addRenderableWidget(title);

            addRenderableWidget(search);

            for (block block : blocks.values()) {
                addRenderableWidget(block.idw);

                addRenderableWidget(block.sw);
            }
        }
        title.setX((width - title.getWidth()) / 2);
        title.setY(height / 12 + scrollOffset);

        search.setX(width / 3);
        search.setY(height / 9 + scrollOffset);
        search.setWidth(width / 3 * 2 - width / 3);

        heightOffset = 0;
        for (block block : blocks.values()) {
            if (!keyword.isBlank() && !block.name.getString().toLowerCase().contains(keyword.toLowerCase())) {
                block.idw.visible = false;
                block.sw.visible = false;
                continue;
            } else {
                block.idw.visible = true;
                block.sw.visible = true;
            }

            block.idw.setX((width - 16) / 3);
            block.idw.setY(height / 6 + heightOffset + scrollOffset);

            block.sw.setX((width - 16) / 3 + 20);
            block.sw.setY(height / 6 + heightOffset + scrollOffset + getFont().lineHeight / 2);

            heightOffset += 28;
        }
    }

    @Override
    public void resize(int width, int height) {
        super.resize(width, height);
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
    public boolean mouseClicked(@NonNull MouseButtonEvent event, boolean doubleClick) {
        search.setFocused(search.isMouseOver(event.x(), event.y()));
        return super.mouseClicked(event, doubleClick);
    }
}
