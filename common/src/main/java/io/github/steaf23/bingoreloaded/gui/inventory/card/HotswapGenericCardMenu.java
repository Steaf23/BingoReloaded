package io.github.steaf23.bingoreloaded.gui.inventory.card;

import io.github.steaf23.bingoreloaded.api.CardDisplayInfo;
import io.github.steaf23.bingoreloaded.api.CardMenu;
import io.github.steaf23.bingoreloaded.api.HotswapCardMenu;
import io.github.steaf23.bingoreloaded.cards.slot.TickingTaskSlot;
import io.github.steaf23.bingoreloaded.gameloop.GameManager;
import io.github.steaf23.bingoreloaded.lib.inventory.MenuBoard;
import io.github.steaf23.bingoreloaded.lib.item.ItemTemplate;
import net.kyori.adventure.text.Component;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.List;

public class HotswapGenericCardMenu extends GenericCardMenu implements HotswapCardMenu
{
    private List<TickingTaskSlot> taskHolders;

    public HotswapGenericCardMenu(GameManager manager, MenuBoard menuBoard, CardDisplayInfo displayInfo, @Nullable Component alternateTitle) {
        super(manager, menuBoard, displayInfo, alternateTitle);
    }

    public void updateTaskHolders(List<TickingTaskSlot> holders) {
        this.taskHolders = holders;
    }

    @Override
    public CardMenu copy(@Nullable Component alternateTitle) {
        return new HotswapGenericCardMenu(gameManager(), getMenuBoard(), displayInfo(), alternateTitle);
    }

    @Override
    public @NotNull ItemTemplate getItemFromTask(int taskIndex) {
        TickingTaskSlot holder = taskHolders.get(taskIndex);
        return holder.convertToItem(tasks.get(taskIndex), displayInfo());
    }
}
