package io.github.steaf23.bingoreloadedcompanion.client.hud;

import com.google.common.collect.ImmutableList;
import io.github.steaf23.bingoreloaded.protocol.data.BingoCard;
import io.github.steaf23.bingoreloaded.protocol.data.TaskSlot;
import io.github.steaf23.bingoreloaded.protocol.data.task.Task;
import io.github.steaf23.bingoreloadedcompanion.client.ExtraMath;
import io.github.steaf23.bingoreloadedcompanion.client.TextColorGradient;
import io.github.steaf23.bingoreloadedcompanion.client.util.ScreenHelper;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElement;
import net.minecraft.ChatFormatting;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.TextColor;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.joml.Matrix3x2fStack;

public class BingoCardHudElement implements HudElement {

	private static final Identifier GAMEMODE_LOGOS = Identifier.parse("bingoreloadedcompanion:textures/gui/gamemode_logos.png");
	private static final Identifier TASK_BACKGROUND = Identifier.parse("bingoreloadedcompanion:textures/gui/sprites/task_background.png");
	private static final Identifier TASK_BACKGROUND_ADVANCEMENT = Identifier.parse("bingoreloadedcompanion:textures/gui/sprites/task_background_advancement.png");
	private static final Identifier TASK_BACKGROUND_STATISTIC = Identifier.parse("bingoreloadedcompanion:textures/gui/sprites/task_background_statistic.png");
	private static final Identifier TASK_BACKGROUND_HOTSWAP = Identifier.parse("bingoreloadedcompanion:textures/gui/sprites/task_background_hotswap.png");
	private static final Identifier TASK_ADVANCEMENT_ICON = Identifier.parse("bingoreloadedcompanion:textures/gui/sprites/task_advancement_icon.png");
	private static final Identifier TASK_STATISTIC_ICON = Identifier.parse("bingoreloadedcompanion:textures/gui/sprites/task_statistic_icon.png");
	private static final Identifier TASK_COMPLETED_OVERLAY = Identifier.parse("bingoreloadedcompanion:textures/gui/sprites/task_completed_overlay.png");

	private static final Identifier PREVIEW_TASK_TEXTURE = Identifier.withDefaultNamespace("textures/item/paper.png");

	private static final Integer RECOVERY_COLOR = TextColor.parseColor("#5cb1ff").getOrThrow().getValue();
	private static final TextColorGradient HOTSWAP_EXPIRATION_GRADIENT = new TextColorGradient()
			.addColor(TextColor.parseColor("#ffffff").getOrThrow(), 0.00f)
			.addColor(TextColor.parseColor("#3cff00").getOrThrow(), 0.05f)
			.addColor(TextColor.parseColor("#ffd200").getOrThrow(), 0.25f)
			.addColor(TextColor.parseColor("#e85e21").getOrThrow(), 0.5f)
			.addColor(TextColor.parseColor("#750e0e").getOrThrow(), 0.8f)
			.addColor(TextColor.fromLegacyFormat(ChatFormatting.DARK_GRAY), 1.0f);


	private static final int ITEM_SIZE = 16;

	private final HudConfigManager hudConfig;
	private @Nullable BingoCard card;
	private @Nullable ImmutableList<io.github.steaf23.bingoreloaded.protocol.data.TaskSlot> taskSlots;
	private long lastHotswapUpdateTick = 0;
	private final boolean preview;

	boolean visible = true;
	boolean renderingInScreen = false;

	private static final Identifier TASKS_ELEMENT = Identifier.parse("bingoreloadedcompanion:hud/bingocard/tasks");
	private static final Identifier GAMEMODE_ELEMENT = Identifier.parse("bingoreloadedcompanion:hud/bingocard/gamemode");

	public BingoCardHudElement(HudConfigManager hudConfig, boolean preview) {
		this.hudConfig = hudConfig;
		this.preview = preview;
	}

	public void setCard(@Nullable BingoCard card) {
		this.card = card;
		if (card == null) {
			taskSlots = null;
		}
	}

	public void setVisible(boolean visible) {
		if (card == null) return;

		this.visible = visible;
	}

	public boolean isHidden() {
		return !visible;
	}

	public void setHotswapHolders(ImmutableList<io.github.steaf23.bingoreloaded.protocol.data.TaskSlot> holders) {
		this.taskSlots = holders;
		lastHotswapUpdateTick = HudTimer.getTicks();
	}

	public void renderFromScreen(GuiGraphicsExtractor drawContext, float tickDelta) {
		if (!renderingInScreen) {
			return;
		}
		renderElement(drawContext, tickDelta);
	}

	@Override
	public void extractRenderState(GuiGraphicsExtractor drawContext, DeltaTracker renderTickCounter) {
		if (renderingInScreen) {
			return;
		}
		renderElement(drawContext, renderTickCounter.getGameTimeDeltaTicks());
	}

	public void setRenderingInScreen(boolean renderingInScreen) {
		this.renderingInScreen = renderingInScreen;
	}

	public void renderElement(GuiGraphicsExtractor drawContext, float tickDelta) {
		if (card == null || isHidden()) {
			return;
		}

		HudPlacement tasksPlacement = hudConfig.getHudPlacement(TASKS_ELEMENT);
		if (tasksPlacement.visible()) {
			renderTasks(drawContext, tickDelta);
		}

		HudPlacement bannerPlacement = hudConfig.getHudPlacement(GAMEMODE_ELEMENT);
		if (bannerPlacement.visible()) {
			renderBanner(drawContext, tickDelta);
		}
	}

	private void renderTasks(GuiGraphicsExtractor context, float tickDelta) {

		HudConfigManager.Rect tasksRect = hudConfig.getUsedRectOfElement(TASKS_ELEMENT);
		HudPlacement placement = hudConfig.getHudPlacement(TASKS_ELEMENT);

		float scaleFactorX = 1.0f / Minecraft.getInstance().getWindow().getGuiScale() * placement.scaleX();
		float scaleFactorY = 1.0f / Minecraft.getInstance().getWindow().getGuiScale() * placement.scaleY();

		Matrix3x2fStack matrices = context.pose();
		matrices.pushMatrix();
		matrices.translate(tasksRect.x(), tasksRect.y());
		matrices.scale(scaleFactorX, scaleFactorY);
		matrices.translate(-tasksRect.x(), -tasksRect.y());

		if (card.tasks().isEmpty()) {
			return;
		}

		int spacing = 8;
		int startOffsetX = tasksRect.x();
		int startOffsetY = tasksRect.y();

		if (card.deathmatch()) {
			int xStart = startOffsetX + spacing * 2 + 2 * ITEM_SIZE;
			renderTask(context, card.tasks().getFirst(), xStart, startOffsetY, null, tickDelta, placement.transparency());

			matrices.popMatrix();
			return;
		}

		int taskIdx = 0;
		for (int y = 0; y < card.size(); y++) {
			for (int x = 0; x < card.size(); x++) {
				int xStart = startOffsetX + spacing * x + x * ITEM_SIZE;
				int yStart = startOffsetY + spacing * y + y * ITEM_SIZE;

				if (card.size() == 3) {
					xStart += spacing + ITEM_SIZE;
					yStart += spacing + ITEM_SIZE;
				}

				Task task = card.tasks().get(taskIdx);
				TaskSlot holder = null;
				if (taskSlots != null && taskIdx < taskSlots.size()) {
					holder = taskSlots.get(taskIdx);
				}
				renderTask(context, task, xStart, yStart, holder, tickDelta, placement.transparency());
				taskIdx++;
			}
		}
		matrices.popMatrix();
	}

	private void renderBanner(GuiGraphicsExtractor context, float tickDelta) {

		HudConfigManager.Rect gamemodeRect = hudConfig.getUsedRectOfElement(GAMEMODE_ELEMENT);
		HudPlacement placement = hudConfig.getHudPlacement(GAMEMODE_ELEMENT);

		float scaleFactorX = 1.0f / Minecraft.getInstance().getWindow().getGuiScale() * placement.scaleX();
		float scaleFactorY = 1.0f / Minecraft.getInstance().getWindow().getGuiScale() * placement.scaleY();

		Matrix3x2fStack matrices = context.pose();
		matrices.pushMatrix();
		matrices.translate(gamemodeRect.x(), gamemodeRect.y());
		matrices.scale(scaleFactorX, scaleFactorY);
		matrices.translate(-gamemodeRect.x(), -gamemodeRect.y());

		int textureIndex = card.mode().getIndex();
		int gamemodeBannerSizeX = 128;
		int gamemodeBannerSizeY = 32;
		int gamemodeStartX = gamemodeRect.x();
		int gamemodeStartY = gamemodeRect.y();
		context.blit(RenderPipelines.GUI_TEXTURED, GAMEMODE_LOGOS, gamemodeStartX, gamemodeStartY,
				0, textureIndex * gamemodeBannerSizeY, gamemodeBannerSizeX, gamemodeBannerSizeY,
				gamemodeBannerSizeX, gamemodeBannerSizeY, 128, 160, ScreenHelper.addAlphaToColor(0xFFFFFF, (int)(255 * placement.transparency())));

		matrices.popMatrix();
	}

	protected void renderTask(GuiGraphicsExtractor drawContext, @NotNull Task task, int x, int y, @Nullable TaskSlot hotswapContext, float delta, double transparency) {

		boolean hotswapRecovering = hotswapContext != null && hotswapContext.recovering();
		boolean hotswapExpires = hotswapContext != null && hotswapContext.expires();

		int borderX = x;
		int borderY = y;
		int taskX = x + 2;
		int taskY = y + 2;

		// Task background
		Task.TaskCompletion completion = task.completion();
		if (hotswapRecovering) {
			float predictedTime = hotswapContext.currentTimeSeconds() - ((HudTimer.getTicks() - lastHotswapUpdateTick) / 20.0f) + delta;
			int color = ScreenHelper.addAlphaToColor(RECOVERY_COLOR, 255);
			renderHotswapBackground(drawContext, (int) hotswapContext.totalTimeSeconds(), predictedTime, borderX, borderY, color, false);
			return;
		} else if (hotswapExpires) {
			float predictedTime = hotswapContext.currentTimeSeconds() - ((HudTimer.getTicks() - lastHotswapUpdateTick) / 20.0f) + delta;
			int color = ScreenHelper.addAlphaToColor(HOTSWAP_EXPIRATION_GRADIENT.sample(1 - predictedTime / hotswapContext.totalTimeSeconds()).getValue(), 200);
			renderHotswapBackground(drawContext, (int) hotswapContext.totalTimeSeconds(), predictedTime, borderX, borderY, color, true);
		} else {
			Identifier backgroundTexture = switch (task.task().type()) {
				case ADVANCEMENT -> TASK_BACKGROUND_ADVANCEMENT;
				case STATISTIC -> TASK_BACKGROUND_STATISTIC;
				default -> TASK_BACKGROUND;
			};

			drawContext.blit(RenderPipelines.GUI_TEXTURED, backgroundTexture, borderX, borderY, 0, 0, 21, 21, 21, 21, ScreenHelper.addAlphaToColor(0xFFFFFF, (int)(255 * transparency)));
		}

		// Completion overlay
		if (completion.completed()) {
			drawContext.blit(RenderPipelines.GUI_TEXTURED, TASK_COMPLETED_OVERLAY, borderX, borderY, 0, 0, 21, 21, 21, 21, ScreenHelper.addAlphaToColor(completion.teamColor(), 255));
		}

		// Actual item representation of the task
		ItemStack stack = null;
		if (preview) {
			drawContext.blit(RenderPipelines.GUI_TEXTURED, PREVIEW_TASK_TEXTURE, taskX, taskY, 0, 0, 16, 16, 16, 16);
		} else {
			stack = new ItemStack(BuiltInRegistries.ITEM.getValue(Identifier.fromNamespaceAndPath(task.task().iconItem().namespace(), task.task().iconItem().value())), task.requiredAmount());
			drawContext.item(stack, taskX, taskY);
		}

		// Draw statistic/ advancement overlay sprite last
		switch (task.task().type()) {
			case ADVANCEMENT -> {
				drawContext.blit(RenderPipelines.GUI_TEXTURED, TASK_ADVANCEMENT_ICON, borderX, borderY, 0, 0, 21, 24, 21, 24);
			}
			case STATISTIC -> {
				drawContext.blit(RenderPipelines.GUI_TEXTURED, TASK_STATISTIC_ICON, borderX, borderY, 0, 0, 21, 24, 21, 24);
			}
		}

		if (!preview) {
			// Lastly draw the required amount of the task.
			Font textRenderer = Minecraft.getInstance().font;
			if (stack.count() > 1 && !task.isCompleted() && task.progress() > 0) {
				drawContext.text(textRenderer, task.progress() + "/" + stack.count(), taskX - 2, taskY + 9, 0xffffffff, true);
			} else {
				drawContext.itemDecorations(textRenderer, stack, taskX, taskY);
			}
		}
	}

	private void renderHotswapBackground(GuiGraphicsExtractor context, float startTime, float currentTime, int x, int y, int color, boolean reverse) {
		int frameWidth = 21;
		int frameHeight = 21;
		int totalFrames = 62;

		int currentFrame = (int)ExtraMath.map(currentTime, 0, startTime, 0, totalFrames);
		currentFrame = reverse ? totalFrames - currentFrame : currentFrame;
		context.blit(RenderPipelines.GUI_TEXTURED, TASK_BACKGROUND_HOTSWAP, x, y, currentFrame * frameWidth, frameHeight, frameWidth, frameHeight, frameWidth * totalFrames, frameHeight, color);
	}
}
