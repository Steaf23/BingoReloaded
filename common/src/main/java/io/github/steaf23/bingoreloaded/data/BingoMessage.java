package io.github.steaf23.bingoreloaded.data;

import io.github.steaf23.bingoreloaded.lib.api.BingoReloadedRuntime;
import io.github.steaf23.bingoreloaded.lib.api.player.PlayerHandle;
import io.github.steaf23.bingoreloaded.lib.data.core.DataAccessor;
import io.github.steaf23.bingoreloaded.lib.util.ConsoleMessenger;
import io.github.steaf23.bingoreloaded.protocol.message.MessageParser;
import io.github.steaf23.bingoreloaded.protocol.message.TinyCaps;
import net.kyori.adventure.audience.Audience;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.event.ClickEvent;
import net.kyori.adventure.text.event.HoverEvent;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.Style;
import net.kyori.adventure.text.format.TextColor;
import net.kyori.adventure.text.format.TextDecoration;
import net.kyori.adventure.text.minimessage.tag.Tag;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import net.kyori.adventure.text.minimessage.tag.resolver.TagResolver;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public enum BingoMessage
{
    SETTINGS_SCOREBOARD_TITLE("branding.scoreboard_title"),
    MESSAGE_PREFIX("branding.message_prefix"),
    MENU_PREFIX("branding.menu_prefix"),
    LANGUAGE_NAME("name"),
    CHANGED_LANGUAGE("changed"),
    COMMAND_USAGE("command.use"),
    NO_DEATHMATCH("command.bingo.no_deathmatch"),
    DURATION("game.timer.duration"),
    TIME_LEFT("game.timer.time_left"),
    SETTINGS_UPDATED("game.lobby.settings_updated"),
    WAIT_STATUS("game.lobby.wait_status"),
    PLAYER_STATUS("game.lobby.player_status"),
    STARTING_STATUS("game.lobby.starting_status"),
    VOTE_GAMEMODE("game.lobby.vote_gamemode"),
    VOTE_KIT("game.lobby.vote_kit"),
    VOTE_CARD("game.lobby.vote_card"),
    VOTE_CARDSIZE("game.lobby.vote_cardsize"),
    VOTE_COUNT("game.lobby.vote_count"),
    VOTE_WON("game.lobby.vote_won"),
    NO_GRIEFING("game.lobby.no_griefing"),
    NO_PLAYERS("game.start.no_players"),
    ALREADY_STARTED("game.start.already_started"),
    GIVE_CARDS("game.start.give_cards"),
    NO_CARD("game.start.no_card"),
    SETTINGS_HOVER("game.start.chosen_settings"),
    DEATHMATCH_START("game.deathmatch.start"),
    DEATHMATCH_SEARCH("game.deathmatch.search"),
    DEATHMATCH_ITEM("game.deathmatch.item"),
    BINGO("game.end.bingo"),
    LEAVE("game.player.leave"),
    NOT_STARTED("game.player.no_start"),
    NO_PLAYER_CARD("game.player.no_card"),
    RESPAWN("game.player.respawn"),
    RESPAWN_EXPIRED("game.player.respawn_expired"),
    NO_JOIN("game.team.no_join"),
    NO_TEAMS("game.team.no_teams"),
    SPECTATOR_JOIN("game.team.spectator_join"),
    SPECTATOR_JOIN_NO_VIEW("game.team.spectator_join_no_view"),
    JOIN("game.team.join"),
    JOIN_AUTO("game.team.join_auto"),
    DROPPED("game.team.dropped"),
    POST_GAME_START("game.postgame.start"),
    NO_CHAT("game.team.no_chat"),
    CHAT_OFF("game.team.chat_off"),
    CHAT_ON("game.team.chat_on"),
    FULL_TEAM_DESC("game.team.full_team_desc"),
    JOIN_TEAM_DESC("game.team.join_team_desc"),
    TEAM_SIZE_CHANGED("game.team.size_changed"),
    VOIDED("game.item.voided"),
    HOTSWAP_EXPIRE("game.item.expire"),
    HOTSWAP_RECOVER("game.item.recover"),
    HOTSWAP_SINGLE_EXPIRED("game.item.single_expired"),
    HOTSWAP_SINGLE_ADDED("game.item.single_added"),
    HOTSWAP_MULTIPLE_EXPIRED("game.item.multiple_expired"),
    HOTSWAP_MULTIPLE_ADDED("game.item.multiple_added"),
    LORE_ITEM("game.item.lore"),
    LORE_ADVANCEMENT("game.item.lore_advancement"),
    LORE_STATISTIC("game.item.lore_statistic"),
    COMPLETED("game.item.completed"),
    COMPLETED_LORE("game.item.complete_lore"),
    MENU_SAVE("menu.save"),
    MENU_EXIT("menu.exit"),
    MENU_SAVE_EXIT("menu.save_exit"),
    MENU_ACCEPT("menu.accept"),
    MENU_NEXT("menu.next"),
    MENU_PREV("menu.prev"),
    MENU_FILTER("menu.filter"),
    MENU_CLEAR_FILTER("menu.clear"),
    GAME_SCOREBOARD_TITLE("menu.completed"),
    CARD_TITLE("menu.card.title"),
    INFO_REGULAR_NAME("menu.card.info_regular.name"),
    INFO_REGULAR_DESC("menu.card.info_regular.desc"),
    INFO_LOCKOUT_NAME("menu.card.info_lockout.name"),
    INFO_LOCKOUT_DESC("menu.card.info_lockout.desc"),
    INFO_COMPLETE_NAME("menu.card.info_complete.name"),
    INFO_COMPLETE_DESC("menu.card.info_complete.desc"),
    INFO_HOTSWAP_NAME("menu.card.info_hotswap.name"),
    INFO_HOTSWAP_DESC_EXPIRE("menu.card.info_hotswap.desc_expire"),
    INFO_HOTSWAP_DESC_SCORE("menu.card.info_hotswap.desc_score"),
    INFO_HOTSWAP_DESC_TIME("menu.card.info_hotswap.desc_time"),
    INFO_HOTSWAP_DESC_ANY("menu.card.info_hotswap.desc_any"),
    INFO_BLITZ_NAME("menu.card.info_blitz.name"),
    INFO_BLITZ_DESC("menu.card.info_blitz.desc"),
    SHOW_TEAM_CARD_TITLE("menu.card.show_team_card.title"),
    SHOW_TEAM_CARD_NAME("menu.card.show_team_card.name"),
    SHOW_TEAM_CARD_DESC("menu.card.show_team_card.desc"),
    OPTIONS_TITLE("menu.options.title"),
    OPTIONS_START("menu.options.start"),
    OPTIONS_END("menu.options.end"),
    OPTIONS_TEAM("menu.options.team"),
    OPTIONS_LEAVE("menu.options.leave"),
    OPTIONS_KIT("menu.options.kit"),
    OPTIONS_CARD("menu.options.card"),
    OPTIONS_GAMEMODE("menu.options.mode"),
    OPTIONS_EFFECTS("menu.options.effects"),
    OPTIONS_VOTE("menu.options.vote"),
    OPTIONS_CARDSIZE("menu.options.cardsize"),
    MODE_BINGO("menu.options.modes.regular"),
    MODE_LOCKOUT("menu.options.modes.lockout"),
    MODE_COMPLETE("menu.options.modes.complete"),
    MODE_HOTSWAP("menu.options.modes.hotswap"),
    MODE_BLITZ("menu.options.modes.blitz"),
    EFFECTS_ENABLE("menu.effects.enable"),
    EFFECTS_DISABLE("menu.effects.disable"),
    EFFECTS_ENABLED("menu.effects.enabled"),
    EFFECTS_DISABLED("menu.effects.disabled"),
    EFFECTS_NIGHT_VISION("menu.effects.night_vision"),
    EFFECTS_WATER_BREATH("menu.effects.water_breath"),
    EFFECTS_FIRE_RES("menu.effects.fire_res"),
    EFFECTS_NO_FALL_DMG("menu.effects.no_fall_dmg"),
    EFFECTS_SPEED("menu.effects.speed"),
    EFFECTS_NO_DURABILITY("menu.effects.no_durability"),
    EFFECTS_KEEP_INVENTORY("menu.effects.keep_inventory"),
    EFFECTS_ITEM_MAGNET("menu.effects.item_magnet"),
    EFFECTS_VEIN_MINER("menu.effects.vein_miner"),
    KIT_HARDCORE_NAME("menu.kits.hardcore.name"),
    KIT_HARDCORE_DESC("menu.kits.hardcore.desc"),
    KIT_NORMAL_NAME("menu.kits.normal.name"),
    KIT_NORMAL_DESC("menu.kits.normal.desc"),
    KIT_OVERPOWERED_NAME("menu.kits.overpowered.name"),
    KIT_OVERPOWERED_DESC("menu.kits.overpowered.desc"),
    KIT_RELOADED_NAME("menu.kits.reloaded.name"),
    KIT_RELOADED_DESC("menu.kits.reloaded.desc"),
    KIT_CUSTOM_NAME("menu.kits.custom"),
    SELECT_GAME_MENU("menu.select_game_menu"),
    TELEPORT_TO_START("game.player.teleport_to_start"),
    ITEM_CARD_NAME("items.card.name"),
    ITEM_CARD_DESC("items.card.desc"),
    ITEM_WAND_NAME("items.wand.name"),
    ITEM_WAND_DESC("items.wand.desc"),
    ITEM_VOTE_NAME("items.vote.name"),
    ITEM_VOTE_DESC("items.vote.desc"),
    ITEM_TEAM_NAME("items.team.name"),
    ITEM_TEAM_DESC("items.team.desc"),
    ITEM_POUCH_NAME("items.pouch.name"),
    ITEM_POUCH_DESC("items.pouch.desc"),
    ITEM_ENDLESS_PEARL_NAME("items.pearl.name"),
    ITEM_ENDLESS_PEARL_DESC("items.pearl.desc"),
    ITEM_TEAM_TELEPORTER_NAME("items.team_teleporter.name"),
    ITEM_TEAM_TELEPORTER_DESC("items.team_teleporter.desc"),
    TEAM_AUTO("teams.auto"),
    LIST_COUNT("creator.card_item.desc"),
    COUNT_MORE("menu.count_more"),
    LEADERBOARD_TITLE("menu.leaderboard.title"),
    LEADERBOARD_PROMPT("menu.leaderboard.prompt"),
    LEADERBOARD_CATEGORY("menu.leaderboard.category"),
    LEADERBOARD_KIT("menu.leaderboard.kit"),
    LEADERBOARD_CARD("menu.leaderboard.card"),
    LEADERBOARD_GAMES_PLAYED("menu.leaderboard.games_played"),
    LEADERBOARD_SETTINGS("menu.leaderboard.settings"),
    LEADERBOARD_SORT_TIME("menu.leaderboard.sort_by_time"),
    LEADERBOARD_SORT_SCORE("menu.leaderboard.sort_by_score"),
    LEADERBOARD_STATS("menu.leaderboard.stats"),
    STATS_WINS("menu.stats.wins"),
    STATS_LOSSES("menu.stats.losses"),
    STATS_GAMES_PLAYED("menu.stats.games_played"),
    STATS_TASKS_COMPLETED("menu.stats.tasks_completed"),
    STATS_TASKS_COMPLETED_RECORD("menu.stats.tasks_completed_record"),
    STATS_ITEM_USES("menu.stats.item_uses"),
    STATS_USES("menu.stats.uses"),
    ;

    private final String key;
    private String translation;

    private static final Pattern HEX_PATTERN = Pattern.compile("\\{#[a-fA-F0-9]{6}}");
    private static final Pattern SMALL_CAPS_PATTERN = Pattern.compile("\\{@.+}");
    private static final TagResolver SUBSTITUTE_RESOLVER = substituteResolver();
    private static final Pattern SUBSTITUTE_PATTERN = Pattern.compile("\\{\\$(?<key>[\\w.]+)(\\((?<args>.+)\\))?}");

    private static BingoMessagePreParser PRE_PARSER = new BingoMessagePreParser.PassthroughMessagePreParser();

    private static final Map<String, Component> cachedPhrases = new HashMap<>();

    BingoMessage(String key) {
        this.key = key;
        this.translation = key;
    }

	public static void setMessagePreParser(@NotNull BingoMessagePreParser preParser) {
		PRE_PARSER = preParser;
	}

    public static void setLanguage(BingoReloadedRuntime.LanguageData language) {
        DataAccessor text = language.selectedLanguage();
        DataAccessor fallbackText = language.selectedLanguage();
        for (BingoMessage value : BingoMessage.values()) {
            if (!text.contains(value.key)) {
                ConsoleMessenger.log(MessageParser.MINI_BUILDER.deserialize("The message '<yellow>" + value.key + "</yellow>' in translation file <blue>" + text.getLocation() + text.getFileExtension() + "</blue> has no translation, using fallback (<green>English</green>)"));
            }
            value.translation = text.getString(value.key, fallbackText.getString(value.key, value.translation));
        }
    }

    public String rawTranslation() {
        return translation;
    }

    public static String convertSmallCaps(String input) {
        String part = input;
        Matcher matcher = SMALL_CAPS_PATTERN.matcher(part);
        while (matcher.find()) {
            String match = matcher.group();
            String result = match.replace("{@", "").replace("}", "");
            part = part.replace(match, TinyCaps.toTinyCaps(result));
        }

        return part;
    }

    public static BingoMessage getByKey(String key) {
        for (BingoMessage value : values()) {
            if (value.key.equals(key))
                return value;
        }
        return null;
    }

    /**
     * Translate and parse this config string and then send it to the player.
     * This method supports minimessage, placeholders and bingo reloaded formatting.
     */
    public void sendToAudience(@NotNull Audience audience, @Nullable Style style, Component... withArguments) {
        //Untangle the mess before sending it.
        String translated = rawTranslation();


        audience.forEachAudience(innerAudience -> {
            //Translate and send in steps
            //1. Solve placeholders first (so they can be nested into arguments in the following formats).
            String playerMessage = translated;
            if (innerAudience instanceof PlayerHandle player) {
                playerMessage = BingoMessage.preParseString(player, playerMessage);
            }

            Component[] components = configStringAsMultiline(playerMessage, style, withArguments);

            for (Component c : components) {
                innerAudience.sendMessage(BingoMessage.MESSAGE_PREFIX.asPhrase().append(c));
            }
        });
    }

    public void sendToAudience(Audience audience, Component... withArguments) {
        sendToAudience(audience, (Style)null, withArguments);
    }

    public void sendToAudience(Audience audience, TextColor color, Component... withArguments) {
        sendToAudience(audience, Style.style(color), withArguments);
    }

    public static Component createHoverCommandMessage(Component prefix, Component hoverable, HoverEvent<?> hover, Component postfix, @NotNull String command) {
        return prefix.append(hoverable.clickEvent(ClickEvent.runCommand(command)).hoverEvent(hover)).append(postfix);
    }

    public static Component createHoverSuggestMessage(Component prefix, Component hoverable, HoverEvent<?> hover, Component postfix, @NotNull String command) {
        return prefix.append(hoverable.clickEvent(ClickEvent.suggestCommand(command)).hoverEvent(hover)).append(postfix);
    }

    public static Component createHoverableMessage(Component prefix, Component hoverable, HoverEvent<?> hover, Component postfix) {
        return prefix.append(hoverable.hoverEvent(hover)).append(postfix);
    }

    /**
     * @return translated multiline component, including placeholders
     */
    public Component[] convertForPlayer(PlayerHandle player, Component... withArguments) {
        String playerMessage = rawTranslation();
        return convertForPlayer(playerMessage, player, withArguments);
    }

    /**
     * @return multiline component from string input text, including placeholders
     */
    public static Component[] convertForPlayer(String input, PlayerHandle player, Component... withArguments) {
		input = BingoMessage.preParseString(player, input);

        return configStringAsMultiline(input, null, withArguments);
    }

    /**
     * Phrases are interpreted without context (player) so placeholders and tags relying on targets cannot be used. Their result is stored in a single line, stripped of \n
     *
     * @return the phrased version of the translation as a component.
     */
    public Component asPhrase(Component... arguments) {
        return asPhrase(false, arguments);
    }

    public Component asPhrase(boolean recursed, Component... arguments) {
        return BingoMessage.createPhrase(rawTranslation(), !recursed, arguments);
    }

    public static Component createPhrase(String input, boolean allowSubstitution, Component... arguments) {
        if (cachedPhrases.containsKey(input)) {
            return cachedPhrases.get(input);
        }

        String converted = String.join("", convertConfigStringToMini(input));
        Component phrase = MessageParser.createPhrase(converted, allowSubstitution ? List.of(SUBSTITUTE_RESOLVER) : List.of(), arguments);
        if (arguments.length == 0) {
            //caching only works without arguments
            cachedPhrases.put(input, phrase);
        }
        return phrase;
    }

	public static String preParseString(@Nullable PlayerHandle player, String message) {
		return PRE_PARSER.parse(player, message);
	}

    public static Component createPhrase(String input, Component... arguments) {
        return createPhrase(input, true, arguments);
    }

    public Component[] asMultiline(Style style, Component... arguments) {
        return configStringAsMultiline(rawTranslation(), style, arguments);
    }

    public Component[] asMultiline(TextColor color, Component... arguments) {
        return asMultiline(Style.style(color), arguments);
    }

    public static Component[] configStringAsMultiline(String input, Style style, Component... arguments) {
        List<Component> result = new ArrayList<>();

        for (String converted : convertConfigStringToMini(input)) {
            // create tag resolvers for each argument, which will appear as <0>, <1> etc... in the mini message string and be replaced by the correct components.
            List<TagResolver> resolvers = new ArrayList<>();
            for (int i = 0; i < arguments.length; i++) {
                resolvers.add(Placeholder.component(Integer.toString(i), arguments[i]));
            }
            resolvers.add(SUBSTITUTE_RESOLVER);
            Component c = MessageParser.MINI_BUILDER.deserialize(converted, resolvers.toArray(TagResolver[]::new));
            if (style != null) {
                result.add(c.style(style));
            } else {
                result.add(c);
            }
        }
        return result.toArray(Component[]::new);
    }

    public Component[] asMultiline(Component... arguments) {
        return asMultiline((Style)null, arguments);
    }

    /**
     * Splits strings on \n and converts them to mini message format.
     */
    private static List<String> convertConfigStringToMini(String message) {
        String[] messages = message.split("\\n");
        return Arrays.stream(messages).map(BingoMessage::convertConfigStringToSingleMini).toList();
    }

    public static String convertConfigStringToSingleMini(String message) {
        // replace colors
        message = replaceColors(message, color -> "<" + color + ">");

        //NOTE: small caps and substitution can also be done by replacing it into minimessage tags, but doing it directly is probably faster.
        message = convertSmallCaps(message);
        message = replaceSubstitutionTags(message);

        message = message.replace("{", "<").replace("}", ">");
        return message;
    }

    public static Component createInfoUrlComponent(Component hoverableText, String url) {
        return Component.empty().color(NamedTextColor.AQUA).decorate(TextDecoration.ITALIC).append(hoverableText)
                .hoverEvent(HoverEvent.showText(Component.text(url).color(NamedTextColor.BLUE)))
                .clickEvent(ClickEvent.openUrl(url));
    }

    public static Component createInfoUrlComponent(String url) {
        return createInfoUrlComponent(Component.text("(?)"), url);
    }


    /**
     * Replaces all instances of color formatted blocks by their converted values. (when using {#FFFFFF} for example)
     * The way the colors are replaced is determined by the converter function.
     *
     * @param input     input string containing possibly multiple instances of colors to be converted
     * @param converter function to covert each found color string to the target formatted string.
     *                  Where the input is the color in hex string format "#FFFFFF" configured by the user.
     * @return the converted string (or the input string if no colors were found).
     */
    public static String replaceColors(String input, Function<String, String> converter) {
        Matcher matcher = HEX_PATTERN.matcher(input);

        String result = input;
        while (matcher.find()) {
            String match = matcher.group();
            String hexColor = match.substring(1, match.length() - 1);
            result = result.replace(match, converter.apply(hexColor));
        }

        return result;
    }

    //FIXME: Fool proof this against infinite cycles (add new tag and preprocess existing tag into other one??)
    private static TagResolver substituteResolver() {
        return TagResolver.resolver(TagResolver.resolver("bingo_translate", (args, ctx) -> {
                    if (!args.hasNext()) {
                        return Tag.preProcessParsed("");
                    }

                    String key = args.pop().toString();
                    if (!args.hasNext()) {
                        return Tag.inserting(BingoMessage.getByKey(key).asPhrase(true));
                    }

                    String translateWith = args.pop().toString();
                    return Tag.inserting(BingoMessage.getByKey(key).asPhrase(true, Arrays.stream(translateWith
                                    .split(","))
                            .map(a -> MessageParser.MINI_BUILDER.deserialize(a, SUBSTITUTE_RESOLVER))
                            .toArray(Component[]::new)));
                }),
                TagResolver.resolver("bingo_translate_recurse", (args, ctx) -> {
                    return Tag.preProcessParsed("DD");
                }));
    }

    public static String replaceSubstitutionTags(String input) {
        Matcher matcher = SUBSTITUTE_PATTERN.matcher(input);

        while (matcher.find()) {
            String match = matcher.group();
            String key = matcher.group("key");
            String path = key.replace("{$", "").replace("}", "");
            String args = matcher.group("args");

            if (args == null || args.isEmpty()) {
                input = input.replace(match, "<bingo_translate:'" + path + "'>");
            } else {
                input = input.replace(match, "<bingo_translate:'" + path + "':'" + matcher.group("args") + "'>");
            }
        }
        return input;
    }
}
