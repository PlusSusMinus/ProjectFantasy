package org.example.gdxcombat;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.scenes.scene2d.ui.*;
import com.badlogic.gdx.scenes.scene2d.utils.Drawable;
import com.badlogic.gdx.utils.Align;
import com.badlogic.gdx.utils.Scaling;
import org.example.combat.ActionId;
import org.example.combat.CombatantState;

import static org.example.content.ProvisionalCombatDefinitions.MAXIMUM_CALC;

/** Snapshot shown only during player input. Panel entries have no combat command handler. */
final class UnitInspection extends Table {
    final ScrollPane scroll;

    UnitInspection(BoardWidgets ui, CombatantState unit, Drawable portrait, Runnable dismiss) {
        background(ui.box(BoardWidgets.INK, Color.WHITE, 3));
        pad(20);
        Table header = new Table();
        if (portrait != null) header.add(new Image(portrait, Scaling.fit)).size(104, 78);
        else header.add(ui.label(unit.definition().name() + "\n" +
                AllyPreview.expression(unit.hp(), unit.definition().maximumHp()), 1.4f)).width(106);
        header.add(ui.label(unit.definition().name(), 2.1f)).growX().padLeft(12);
        header.add(ui.button("Close", BoardWidgets.MUTED, true, dismiss)).size(104, 55);
        add(header).growX().row();

        Table body = new Table();
        body.top().left();
        body.defaults().growX().pad(5, 2, 5, 12);
        body.add(meter(ui, "HP", unit.hp(), unit.definition().maximumHp(), Color.valueOf("B2DDD1"))).height(38).row();
        body.add(meter(ui, "SP", unit.sp(), unit.maximumSp(), Color.valueOf("B8CFE8"))).height(38).row();
        if (unit.hasCalcTalent()) body.add(ui.label("Calc    " + unit.calc() + " / " + MAXIMUM_CALC, 1.6f)).row();
        String status = unit.isShielding() ? "Shielding" : "";
        if (unit.igniteTicks() > 0) status += " Ignite (" + unit.igniteTicks() + ")";
        body.add(ui.label("Status    " + (status.isBlank() ? "None" : status.trim()), 1.6f)).row();
        body.add(ui.label("Skills", 1.9f)).row();
        for (ActionId action : unit.definition().actions().stream().sorted().toList()) {
            Label description = ui.label(action.description() + "\n" + SkillControls.effect(action), 1.6f);
            Container<Label> expansion = new Container<>();
            expansion.fillX();
            body.add(ui.button(action.displayName() + "    " + action.spCost() + " SP", BoardWidgets.MUTED, true,
                    () -> expansion.setActor(expansion.getActor() == null ? description : null))).height(54).row();
            body.add(expansion).padTop(0).padBottom(0).row();
        }
        body.add(ui.label("Lore", 1.9f)).row();
        String lore = switch (unit.definition().id()) {
            case "ifrit" -> "Ifrit brings a blade and burning Arts to the training ground.";
            case "saria" -> "Saria stands beside the wounded, ready to shield or tend to them.";
            case "astgenne" -> "Astgenne follows a quick opening strike with a heavier blow.";
            default -> "A practice opponent built to withstand the party’s drills.";
        };
        body.add(ui.label(lore, 1.6f)).row();
        var style = new ScrollPane.ScrollPaneStyle();
        style.vScroll = ui.box(Color.LIGHT_GRAY, Color.LIGHT_GRAY, 0);
        style.vScrollKnob = ui.box(BoardWidgets.MUTED, BoardWidgets.MUTED, 0);
        style.vScroll.setMinWidth(12);
        style.vScrollKnob.setMinHeight(26);
        scroll = new ScrollPane(body, style);
        scroll.setScrollingDisabled(true, false);
        scroll.setFadeScrollBars(false);
        add(scroll).grow().padTop(10);
    }

    private Stack meter(BoardWidgets ui, String name, int current, int max, Color fill) {
        Table track = new Table();
        track.background(ui.box(Color.LIGHT_GRAY, Color.LIGHT_GRAY, 0));
        track.add(new Image(ui.box(fill, fill, 0))).growY().width(Value.percentWidth((float) current / max, track));
        track.left();
        Label label = ui.label(name + "    " + current + " / " + max, 1.6f);
        label.setAlignment(Align.center);
        return new Stack(track, label);
    }
}
