package com.hejvix.tanks;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.NinePatch;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.Skin;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.ui.TextButton;
import com.badlogic.gdx.scenes.scene2d.utils.ChangeListener;
import com.badlogic.gdx.scenes.scene2d.utils.NinePatchDrawable;
import com.badlogic.gdx.utils.viewport.ScreenViewport;

public class EndMenu {
    private final Stage stage;
    private final Label label;
    private boolean isVisible = false;
    private final Table table = new Table();

    EndMenu(MyGdxGame game, int hpPlayer, int numberOfEntities, int hpEntity) {
        stage = new Stage(new ScreenViewport());
        Skin skin = new Skin(Gdx.files.internal("Json//skin.json"));
        Skin skin2 = new Skin(Gdx.files.internal("Json//font2//uiskin.json"));
        table.setFillParent(true);
        Gdx.input.setInputProcessor(stage);

        TextButton again = new TextButton("Try again", skin);
        TextButton exit = new TextButton("Back to menu", skin);
        label = new Label("", skin2);
        label.setColor(Color.BLACK);

        onChange(again, () -> {
            game.setScreen(new PlayScreen(game, hpPlayer, numberOfEntities, hpEntity));
            stage.clear();
        });

        onChange(exit, () -> {
            game.setScreen(new Menu(game));
            stage.clear();
        });

        Texture texture = new Texture(Gdx.files.internal("background.png"));

        NinePatch ninePatch = new NinePatch(texture);
        NinePatchDrawable backgroundDrawable = new NinePatchDrawable(ninePatch);

        table.setBackground(backgroundDrawable);
        table.add(label).expandX().row();
        table.add(again).width(200).height(70).pad(30).row();
        table.add(exit).width(200).height(70).pad(30);
    }

    private void onChange(Actor actor, Runnable runnable) {
        actor.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent changeEvent, Actor actor) {
                runnable.run();
            }
        });
    }

    public void render() {
        if (isVisible) {
            stage.act();
            stage.draw();
        }
    }

    public void setVisible(boolean isVisible) {
        this.isVisible = isVisible;

        if (isVisible) {
            stage.addActor(table);
            Gdx.input.setInputProcessor(stage);
        } else {
            Gdx.input.setInputProcessor(null);
            table.remove();
        }
    }

    public void setLabel(String text) {
        label.setText(text);
    }

    public boolean getIsVisible() {
        return isVisible;
    }

    public Stage getStage() {
        return stage;
    }

}
