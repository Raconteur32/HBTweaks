package vai.hbtweaks.context.client.config;

import com.terraformersmc.modmenu.api.ConfigScreenFactory;
import com.terraformersmc.modmenu.api.ModMenuApi;
import dev.isxander.yacl3.api.ConfigCategory;
import dev.isxander.yacl3.api.Option;
import dev.isxander.yacl3.api.OptionDescription;
import dev.isxander.yacl3.api.YetAnotherConfigLib;
import dev.isxander.yacl3.api.controller.EnumControllerBuilder;
import dev.isxander.yacl3.api.controller.TickBoxControllerBuilder;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import vai.hbtweaks.context.client.network.DoubleJumpPayloads;

public class ModMenuIntegration implements ModMenuApi {

    private static final Component title = Component.translatable("hbtweaks.context.config.title");

    private static final Component c_general = Component.translatable("hbtweaks.context.config.category.general");
    private static final Component o_menus = Component.translatable("hbtweaks.context.config.context_menus");
    private static final Component o_menus_tt = Component.translatable("hbtweaks.context.config.context_menus.tooltip");
    private static final Component o_hover = Component.translatable("hbtweaks.context.config.hover_location");
    private static final Component o_hover_tt = Component.translatable("hbtweaks.context.config.hover_location.tooltip");
    private static final Component o_box = Component.translatable("hbtweaks.context.config.box_position");
    private static final Component o_box_tt = Component.translatable("hbtweaks.context.config.box_position.tooltip");
    private static final Component o_plus = Component.translatable("hbtweaks.context.config.hide_plus");
    private static final Component o_plus_tt = Component.translatable("hbtweaks.context.config.hide_plus.tooltip");
    private static final Component o_menu_style = Component.translatable("hbtweaks.context.config.menu_style");
    private static final Component o_menu_style_tt = Component.translatable("hbtweaks.context.config.menu_style.tooltip");

    private static final Component o_lay =Component.translatable("hbtweaks.context.config.lay_assist");
    private static final Component o_lay_tt = Component.translatable("hbtweaks.context.config.lay_assist.tooltip");

    private static final Component o_double_jump = Component.translatable("hbtweaks.context.config.client_double_jump");
    private static final Component o_double_jump_tt = Component.translatable("hbtweaks.context.config.client_double_jump.tooltip");

    private static final Component v_lay_off = Component.translatable("hbtweaks.context.config.lay_assist.off");
    private static final Component v_lay_toggle = Component.translatable("hbtweaks.context.config.lay_assist.sneak_toggle");
    private static final Component v_lay_hold = Component.translatable("hbtweaks.context.config.lay_assist.sneak_hold");

    private static final Component v_style_normal = Component.translatable("hbtweaks.context.config.menu_style.normal");
    private static final Component v_style_minimal = Component.translatable("hbtweaks.context.config.menu_style.minimal");

    private static final Component v_top_left = Component.translatable("hbtweaks.context.config.pos.top_left");
    private static final Component v_top_right = Component.translatable("hbtweaks.context.config.pos.top_right");
    private static final Component v_bottom_right = Component.translatable("hbtweaks.context.config.pos.bottom_right");
    private static final Component v_mouse = Component.translatable("hbtweaks.context.config.pos.mouse");
    private static final Component v_disabled = Component.translatable("hbtweaks.context.config.pos.disabled");

    @Override
    public ConfigScreenFactory<?> getModConfigScreenFactory() {
        return ModMenuIntegration::createConfigScreen;
    }

    public static Screen createConfigScreen(Screen parent) {
        HBConfig cfg = HBConfig.get();
        HBConfig def = HBConfig.HANDLER.defaults();

        ConfigCategory general = ConfigCategory.createBuilder()
                .name(c_general)
                .option(Option.<Boolean>createBuilder()
                        .name(o_menus)
                        .description(OptionDescription.of(o_menus_tt))
                        .binding(def.contextMenus, () -> cfg.contextMenus, v -> cfg.contextMenus = v)
                        .controller(TickBoxControllerBuilder::create)
                        .build())
                .option(Option.<HBConfig.HoverLocation>createBuilder()
                        .name(o_hover)
                        .description(OptionDescription.of(o_hover_tt))
                        .binding(def.hoverLocation, () -> cfg.hoverLocation, v -> cfg.hoverLocation = v)
                        .controller(opt -> EnumControllerBuilder.create(opt)
                                .enumClass(HBConfig.HoverLocation.class)
                                .formatValue(ModMenuIntegration::hoverLabel))
                        .build())
                .option(Option.<HBConfig.BoxPosition>createBuilder()
                        .name(o_box)
                        .description(OptionDescription.of(o_box_tt))
                        .binding(def.boxPosition, () -> cfg.boxPosition, v -> cfg.boxPosition = v)
                        .controller(opt -> EnumControllerBuilder.create(opt)
                                .enumClass(HBConfig.BoxPosition.class)
                                .formatValue(ModMenuIntegration::boxLabel))
                        .build())
                .option(Option.<Boolean>createBuilder()
                        .name(o_plus)
                        .description(OptionDescription.of(o_plus_tt))
                        .binding(def.hidePlusBox, () -> cfg.hidePlusBox, v -> cfg.hidePlusBox = v)
                        .controller(TickBoxControllerBuilder::create)
                        .build())
                .option(Option.<HBConfig.MenuStyle>createBuilder()
                        .name(o_menu_style)
                        .description(OptionDescription.of(o_menu_style_tt))
                        .binding(def.menuStyle, () -> cfg.menuStyle, v -> cfg.menuStyle = v)
                        .controller(opt -> EnumControllerBuilder.create(opt)
                                .enumClass(HBConfig.MenuStyle.class)
                                .formatValue(ModMenuIntegration::menuStyleLabel))
                        .build())
                .option(Option.<HBConfig.LayAssistMode>createBuilder()
                        .name(o_lay)
                        .description(OptionDescription.of(o_lay_tt))
                        .binding(def.layAssist, () -> cfg.layAssist, v -> cfg.layAssist = v)
                        .controller(opt -> EnumControllerBuilder.create(opt)
                                .enumClass(HBConfig.LayAssistMode.class)
                                .formatValue(ModMenuIntegration::layAssistLabel))
                        .build())
                .option(Option.<Boolean>createBuilder()
                        .name(o_double_jump)
                        .description(OptionDescription.of(o_double_jump_tt))
                        .binding(def.clientDoubleJump, () -> cfg.clientDoubleJump, v -> {
                            boolean changed = cfg.clientDoubleJump != v;
                            cfg.clientDoubleJump = v;
                            if (changed) DoubleJumpPayloads.onOptionChanged();
                        })
                        .controller(TickBoxControllerBuilder::create)
                        .build())
                .build();

        YetAnotherConfigLib yacl = YetAnotherConfigLib.createBuilder()
                .title(title)
                .save(HBConfig.HANDLER::save)
                .category(general)
                .build();

        return yacl.generateScreen(parent);
    }

    private static Component hoverLabel(HBConfig.HoverLocation loc) {
        return switch (loc) {
            case TOP_LEFT -> v_top_left;
            case TOP_RIGHT -> v_top_right;
            case BOTTOM_RIGHT -> v_bottom_right;
            case MOUSE -> v_mouse;
            case DISABLED -> v_disabled;
        };
    }

    private static Component menuStyleLabel(HBConfig.MenuStyle style) {
        return switch (style) {
            case NORMAL -> v_style_normal;
            case MINIMAL -> v_style_minimal;
        };
    }

    private static Component layAssistLabel(HBConfig.LayAssistMode mode) {
        return switch (mode) {
            case OFF -> v_lay_off;
            case SNEAK_TOGGLE -> v_lay_toggle;
            case SNEAK_HOLD -> v_lay_hold;
        };
    }

    private static Component boxLabel(HBConfig.BoxPosition pos) {
        return switch (pos) {
            case TOP_LEFT -> v_top_left;
            case TOP_RIGHT -> v_top_right;
            case BOTTOM_RIGHT -> v_bottom_right;
            case DISABLED -> v_disabled;
        };
    }
}
